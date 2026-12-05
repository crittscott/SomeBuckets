package com.github.crittscott.somebuckets.interaction;

import com.github.crittscott.somebuckets.fluid.FluidTransactions;
import com.github.crittscott.somebuckets.item.BBItem;
import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.github.crittscott.somebuckets.item.FluidBucketItem;
import com.github.crittscott.somebuckets.item.SBItem;
import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.protection.Protections;
import com.github.crittscott.somebuckets.util.BucketState;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

import javax.annotation.Nullable;

/**
 * Vanilla water, lava, and powder-snow cauldron transitions for Big, Huge, and Source Buckets:
 * block-state changes, protection, sound, and cauldron-stat accounting. Bucket state is edited
 * through {@link BucketState} directly, since a vanilla cauldron is not modded fluid storage. A
 * finite Big or Huge Bucket is credited or debited one unit; a Source Bucket is left unchanged (an
 * empty one is assigned by {@code FluidTransactions}).
 *
 * <p>Every loader routes vanilla cauldrons here rather than through native block fluid storage: the
 * interaction maps are wired by {@link #register}, and the shared fluid logic and dispensers call
 * {@link #take}, {@link #place}, {@link #takePowder}, and {@link #placePowder}.
 *
 * <p>Each method simulates before checking protection and mutating, and returns whether the
 * transition happened. Mutation and side effects are skipped on the client. The item-use statistic
 * is awarded only by the interaction-map handlers, as vanilla's bucket cauldron interactions do; a
 * Source Bucket reaches a cauldron through its item {@code useOn}, whose success vanilla counts.
 */
public final class Cauldrons {
    /** A fluid that a vanilla cauldron holds as one bucket-volume. */
    // These final references select registered singleton fluids; the enum owns no mutable fluid
    // state.
    @SuppressWarnings("ImmutableEnumChecker")
    public enum CauldronFluid {
        /** A full water cauldron. */
        WATER(Fluids.WATER),
        /** A lava cauldron. */
        LAVA(Fluids.LAVA);

        private final Fluid fluid;

        CauldronFluid(Fluid fluid) {
            this.fluid = fluid;
        }

        /**
         * The vanilla fluid this cauldron content represents.
         *
         * @return the corresponding vanilla fluid
         */
        public Fluid fluid() {
            return fluid;
        }

        /**
         * The cauldron state that holds one bucket-volume of this content.
         *
         * @return the state of a full cauldron for this content
         */
        public BlockState fullState() {
            return this == WATER
                    ? fullLayeredState(Blocks.WATER_CAULDRON)
                    : Blocks.LAVA_CAULDRON.defaultBlockState();
        }

        /**
         * Maps a fluid to its cauldron content.
         *
         * @return the cauldron content, or {@code null} when no vanilla cauldron holds {@code
         *     fluid}
         * @param fluid the fluid involved in the transfer
         */
        @Nullable
        public static CauldronFluid of(Fluid fluid) {
            if (fluid == Fluids.WATER) return WATER;
            if (fluid == Fluids.LAVA) return LAVA;
            return null;
        }
    }

    private Cauldrons() {}

    /**
     * Reports which fluid a vanilla cauldron holds as one full bucket-volume.
     *
     * @return the content of a full water cauldron or a lava cauldron, or {@code null} for any
     *     other state, including a partly filled water cauldron
     * @param state the cauldron block state to inspect
     */
    @Nullable
    public static CauldronFluid fullFluidAt(BlockState state) {
        for (CauldronFluid fluid : CauldronFluid.values()) {
            if (state.equals(fluid.fullState())) return fluid;
        }
        return null;
    }

    /**
     * Whether {@code state} is an empty vanilla cauldron, the only cauldron a bucket fills.
     *
     * @param state the cauldron block state to inspect
     * @return whether the state is an empty vanilla cauldron
     */
    public static boolean isEmptyCauldron(BlockState state) {
        return state.is(Blocks.CAULDRON);
    }

    /**
     * Whether {@code state} is one of the four vanilla cauldron blocks handled by this class.
     *
     * @param state the cauldron block state to inspect
     * @return whether the state is one of the handled cauldron blocks
     */
    public static boolean isVanillaCauldron(BlockState state) {
        return state.is(Blocks.CAULDRON)
                || state.is(Blocks.WATER_CAULDRON)
                || state.is(Blocks.LAVA_CAULDRON)
                || state.is(Blocks.POWDER_SNOW_CAULDRON);
    }

    /**
     * Wires Big and Huge Bucket entries into the vanilla empty, water, lava, and powder-snow
     * cauldron interaction maps. Called once during mod setup.
     */
    public static void register() {
        for (ResourceLocation id :
                List.of(BucketDefinitions.BIG_BUCKET_ID, BucketDefinitions.HUGE_BUCKET_ID)) {
            Item item = BuiltInRegistries.ITEM.get(id);
            CauldronInteraction.EMPTY.put(item, Cauldrons::onEmptyCauldron);
            CauldronInteraction.WATER.put(item, Cauldrons::onWaterCauldron);
            CauldronInteraction.LAVA.put(item, Cauldrons::onLavaCauldron);
            CauldronInteraction.POWDER_SNOW.put(item, Cauldrons::onPowderSnowCauldron);
        }
    }

    /**
     * Drains one bucket-volume of {@code fluid} from a full cauldron at {@code pos} into the
     * bucket, emptying the cauldron. Checks {@link Protections#mayInteractWithBlock}, plays the
     * fill sound, and on server success credits a finite bucket while leaving a Source Bucket
     * unchanged.
     *
     * @return {@code true} when the transition happened
     * @param context the authorization context for the action
     * @param face the face used for the interaction
     * @param fluid the fluid involved in the transfer
     * @param level the level in which the interaction takes place
     * @param pos the target block position
     * @param stack the bucket stack used in the interaction
     */
    public static boolean take(
            Level level,
            BlockPos pos,
            Direction face,
            ItemStack stack,
            CauldronFluid fluid,
            ProtectionContext context) {
        return takeFluid(level, pos, face, stack, context, fluid.fluid(), fluid.fullState());
    }

    /**
     * Fills an empty cauldron at {@code pos} to a full {@code fluid} cauldron from the bucket.
     * Checks {@link Protections#mayInteractWithBlock}, plays the empty sound, and on server success
     * debits a finite bucket while leaving a Source Bucket unchanged. A Source Bucket at an already
     * full cauldron of {@code fluid} reports success without changing either side.
     *
     * @return {@code true} when the transition happened
     * @param context the authorization context for the action
     * @param face the face used for the interaction
     * @param fluid the fluid involved in the transfer
     * @param level the level in which the interaction takes place
     * @param pos the target block position
     * @param stack the bucket stack used in the interaction
     */
    public static boolean place(
            Level level,
            BlockPos pos,
            Direction face,
            ItemStack stack,
            CauldronFluid fluid,
            ProtectionContext context) {
        if (isEmptyCauldron(level.getBlockState(pos))) {
            return placeFluid(level, pos, face, stack, context, fluid.fluid(), fluid.fullState());
        }
        return placeOntoFullCauldron(level, pos, face, stack, fluid, context);
    }

    /*
     * Source Bucket only: a full cauldron of the assigned fluid accepts nothing, but a normal place
     * gesture still reports success with the empty sound, matching placement onto an existing source
     * block.
     */
    private static boolean placeOntoFullCauldron(
            Level level,
            BlockPos pos,
            Direction face,
            ItemStack stack,
            CauldronFluid fluid,
            ProtectionContext context) {
        if (!(stack.getItem() instanceof SBItem) || fullFluidAt(level.getBlockState(pos)) != fluid)
            return false;
        if (!Protections.mayInteractWithBlock(level, context, pos, face, stack)) return false;
        if (!level.isClientSide) {
            BucketOperations.get()
                    .emptySound(BucketState.getStoredFluid(stack))
                    .ifPresent(sound -> FluidTransactions.playBucketSound(level, pos, sound));
            level.gameEvent(context.player(), GameEvent.FLUID_PLACE, pos);
        }
        return true;
    }

    /**
     * Moves one powder-snow block from a full powder-snow cauldron at {@code pos} into {@code
     * stack}, leaving an empty cauldron. On the server it credits the bucket, awards the
     * cauldron-use stat for a player, and emits {@link GameEvent#FLUID_PICKUP}; the fill sound
     * plays on both sides.
     *
     * @return {@code true} when the transfer ran; {@code false} without mutation unless the
     *     cauldron is full, the bucket can take a powder-snow unit ({@link
     *     BBItem#canTakePowderUnit}), and protection allows the interaction
     * @param context the authorization context for the action
     * @param face the face used for the interaction
     * @param level the level in which the interaction takes place
     * @param pos the target block position
     * @param stack the bucket stack used in the interaction
     */
    public static boolean takePowder(
            Level level, BlockPos pos, Direction face, ItemStack stack, ProtectionContext context) {
        if (!level.getBlockState(pos).equals(fullLayeredState(Blocks.POWDER_SNOW_CAULDRON)))
            return false;
        if (!(stack.getItem() instanceof BBItem bucket) || !bucket.canTakePowderUnit(stack))
            return false;
        if (!Protections.mayInteractWithBlock(level, context, pos, face, stack)) return false;

        if (!level.isClientSide) {
            bucket.addPowderUnit(stack);
            complete(level, pos, context, Blocks.CAULDRON.defaultBlockState(), true);
        }
        level.playSound(
                context.player(),
                pos,
                SoundEvents.BUCKET_FILL_POWDER_SNOW,
                SoundSource.BLOCKS,
                1.0F,
                1.0F);
        return true;
    }

    /**
     * Moves one powder-snow block from {@code stack} into an empty cauldron at {@code pos}, filling
     * it to a full powder-snow cauldron. On the server it debits the bucket, sets the cauldron,
     * awards the cauldron-fill stat for a player, and emits {@link GameEvent#FLUID_PLACE}; the
     * empty sound plays on both sides.
     *
     * @return {@code true} when the transfer ran; {@code false} without mutation unless the target
     *     is an empty cauldron, the bucket is in powder-snow mode, and protection allows the
     *     interaction
     * @param context the authorization context for the action
     * @param face the face used for the interaction
     * @param level the level in which the interaction takes place
     * @param pos the target block position
     * @param stack the bucket stack used in the interaction
     */
    public static boolean placePowder(
            Level level, BlockPos pos, Direction face, ItemStack stack, ProtectionContext context) {
        if (!level.getBlockState(pos).is(Blocks.CAULDRON)) return false;
        if (BucketState.getMode(stack) != BucketState.Mode.POWDER_SNOW) return false;
        if (!Protections.mayInteractWithBlock(level, context, pos, face, stack)) return false;

        if (!level.isClientSide) {
            BucketState.setPowderUnits(stack, BucketState.getPowderUnits(stack) - 1);
            complete(level, pos, context, fullLayeredState(Blocks.POWDER_SNOW_CAULDRON), false);
        }
        level.playSound(
                context.player(),
                pos,
                SoundEvents.BUCKET_EMPTY_POWDER_SNOW,
                SoundSource.BLOCKS,
                1.0F,
                1.0F);
        return true;
    }

    private static InteractionResult onEmptyCauldron(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        ProtectionContext context = ProtectionContext.player(player, hand);
        BucketState.Mode mode = BucketState.getMode(stack);
        boolean acted;
        if (mode == BucketState.Mode.FLUID) {
            CauldronFluid fluid = CauldronFluid.of(BucketState.getStoredFluid(stack).fluid());
            acted = fluid != null && place(level, pos, Direction.UP, stack, fluid, context);
        } else {
            acted =
                    mode == BucketState.Mode.POWDER_SNOW
                            && placePowder(level, pos, Direction.UP, stack, context);
        }
        return result(level, player, stack, acted);
    }

    private static InteractionResult onWaterCauldron(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        ProtectionContext context = ProtectionContext.player(player, hand);
        return result(
                level,
                player,
                stack,
                HeldTransfers.fillFromHand(
                        level,
                        player,
                        hand,
                        stack,
                        bucket ->
                                take(
                                        level,
                                        pos,
                                        Direction.UP,
                                        bucket,
                                        CauldronFluid.WATER,
                                        context)));
    }

    private static InteractionResult onLavaCauldron(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        ProtectionContext context = ProtectionContext.player(player, hand);
        return result(
                level,
                player,
                stack,
                HeldTransfers.fillFromHand(
                        level,
                        player,
                        hand,
                        stack,
                        bucket ->
                                take(
                                        level,
                                        pos,
                                        Direction.UP,
                                        bucket,
                                        CauldronFluid.LAVA,
                                        context)));
    }

    private static InteractionResult onPowderSnowCauldron(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        ProtectionContext context = ProtectionContext.player(player, hand);
        return result(
                level,
                player,
                stack,
                HeldTransfers.fillFromHand(
                        level,
                        player,
                        hand,
                        stack,
                        bucket -> takePowder(level, pos, Direction.UP, bucket, context)));
    }

    /* Block interactions bypass the item's useOn, so the handler awards the item-use statistic itself. */
    private static InteractionResult result(
            Level level, Player player, ItemStack stack, boolean acted) {
        if (!acted) return InteractionResult.PASS;
        if (!level.isClientSide) player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean takeFluid(
            Level level,
            BlockPos pos,
            Direction face,
            ItemStack stack,
            ProtectionContext context,
            Fluid fluid,
            BlockState fullState) {
        if (!level.getBlockState(pos).equals(fullState)) return false;
        if (stack.getItem() instanceof BBItem && !BBItem.canAcceptFluidUnit(stack, unit(fluid)))
            return false;
        if (!Protections.mayInteractWithBlock(level, context, pos, face, stack)) return false;

        if (!level.isClientSide) {
            if (stack.getItem() instanceof BBItem big)
                big.insert(stack, unit(fluid), FluidBucketItem.BUCKET_VOLUME_MB);
            complete(level, pos, context, Blocks.CAULDRON.defaultBlockState(), true);
            BucketOperations.get()
                    .fillSound(unit(fluid))
                    .ifPresent(sound -> FluidTransactions.playBucketSound(level, pos, sound));
        }
        return true;
    }

    private static boolean placeFluid(
            Level level,
            BlockPos pos,
            Direction face,
            ItemStack stack,
            ProtectionContext context,
            Fluid fluid,
            BlockState fullState) {
        if (!level.getBlockState(pos).is(Blocks.CAULDRON)) return false;
        if (stack.getItem() instanceof BBItem && !holdsPlaceableUnit(stack, fluid)) return false;
        if (stack.getItem() instanceof SBItem
                && !BucketState.getStoredFluid(stack).fluid().isSame(fluid)) return false;
        if (!Protections.mayInteractWithBlock(level, context, pos, face, stack)) return false;

        if (!level.isClientSide) {
            if (stack.getItem() instanceof BBItem big)
                big.extract(stack, FluidBucketItem.BUCKET_VOLUME_MB);
            complete(level, pos, context, fullState, false);
            BucketOperations.get()
                    .emptySound(unit(fluid))
                    .ifPresent(sound -> FluidTransactions.playBucketSound(level, pos, sound));
        }
        return true;
    }

    private static boolean holdsPlaceableUnit(ItemStack stack, Fluid fluid) {
        StoredFluid unit =
                ((BBItem) stack.getItem()).extractable(stack, FluidBucketItem.BUCKET_VOLUME_MB);
        return unit.amount() == FluidBucketItem.BUCKET_VOLUME_MB && unit.fluid().isSame(fluid);
    }

    private static StoredFluid unit(Fluid fluid) {
        return new StoredFluid(fluid, FluidBucketItem.BUCKET_VOLUME_MB);
    }

    private static void complete(
            Level level,
            BlockPos pos,
            ProtectionContext context,
            BlockState resultState,
            boolean pickup) {
        level.setBlock(pos, resultState, Block.UPDATE_ALL);
        Player player = context.player();
        if (player != null) {
            player.awardStat(pickup ? Stats.USE_CAULDRON : Stats.FILL_CAULDRON);
        }
        level.gameEvent(player, pickup ? GameEvent.FLUID_PICKUP : GameEvent.FLUID_PLACE, pos);
    }

    private static BlockState fullLayeredState(Block block) {
        return block.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL);
    }
}
