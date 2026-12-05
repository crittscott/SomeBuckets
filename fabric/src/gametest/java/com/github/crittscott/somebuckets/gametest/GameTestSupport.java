package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.item.FluidBucketItem;
import com.github.crittscott.somebuckets.register.FabricItems;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Objects;

/**
 * Loader-specific fixtures and dispatch helpers for GameTests.
 */
final class GameTestSupport extends SharedGameTestSupport {
    /**
     * Number of Fabric droplets in one millibucket.
     */
    static final long DROPLETS_PER_MB = FluidConstants.BUCKET / FluidBucketItem.BUCKET_VOLUME_MB;

    /**
     * Whether this loader's Big, Huge and Source Bucket item models list a model override for
     * stored fluid.
     */
    static final boolean EXPLICIT_FLUID_MODEL_OVERRIDES = true;

    /**
     * Identifier of the empty GameTest structure.
     */
    static final String TEMPLATE = "somebuckets:empty_9x6x9";

    private static boolean protectionListenersInstalled;

    private GameTestSupport() {}

    /**
     * Dispatches a player's right-click on an entity as the server does: Fabric's callback, then
     * vanilla.
     * @param player the player performing the interaction
     * @param entity the target entity
     * @param hand the hand used for the interaction
     * @return the loader callback or entity interaction result
     */
    static InteractionResult interactWithEntity(
            Player player, Entity entity, InteractionHand hand) {
        InteractionResult callback =
                UseEntityCallback.EVENT
                        .invoker()
                        .interact(player, player.level(), hand, entity, null);
        return callback != InteractionResult.PASS ? callback : player.interactOn(entity, hand);
    }

    /**
     * The crafting remainder Fabric hands a recipe that consumes {@code stack}.
     *
     * @param stack the ingredient stack
     * @return the crafting remainder
     */
    static ItemStack craftingRemainder(ItemStack stack) {
        return stack.getRecipeRemainder();
    }

    /**
     * Dispatches a player's right-click in air as the server does: Fabric's callback, then the
     * item.
     * @param player the player using the item
     * @param hand the hand holding the item
     * @return the loader callback or item-use result
     */
    static InteractionResult useItem(Player player, InteractionHand hand) {
        InteractionResult callback =
                UseItemCallback.EVENT.invoker().interact(player, player.level(), hand).getResult();
        if (callback != InteractionResult.PASS) return callback;
        ItemStack stack = player.getItemInHand(hand);
        InteractionResultHolder<ItemStack> result = stack.use(player.level(), player, hand);
        if (result.getObject() != stack) player.setItemInHand(hand, result.getObject());
        return result.getResult();
    }

    /**
     * Registers the Fabric API listeners behind {@link #refuseProtection}, once per game. Fabric
     * API has no block-place or item-pickup event, so those refusals cannot be observed here.
     */
    static synchronized void installProtectionListeners() {
        if (protectionListenersInstalled) return;
        protectionListenersInstalled = true;
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) ->
                !refuses(ProtectionEvent.BREAK, player, pos));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (refuses(ProtectionEvent.BLOCK_INTERACT, player, hit.getBlockPos()))
                return InteractionResult.FAIL;
            // Another mod acting on the click itself answers SUCCESS rather than refusing it.
            return refuses(ProtectionEvent.BLOCK_INTERACT_HANDLED, player, hit.getBlockPos())
                    ? InteractionResult.SUCCESS
                    : InteractionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
                refuses(ProtectionEvent.ENTITY_INTERACT, player, entity.blockPosition())
                        ? InteractionResult.FAIL
                        : InteractionResult.PASS);
    }

    /**
     * Creates a Big Bucket fixture.
     *
     * @return a new Big Bucket stack
     */
    static ItemStack big8() {
        return new ItemStack(FabricItems.BIG_BUCKET_8);
    }

    /**
     * Creates a Huge Bucket fixture.
     *
     * @return a new Huge Bucket stack
     */
    static ItemStack big64() {
        return new ItemStack(FabricItems.BIG_BUCKET_64);
    }

    /**
     * Creates a Source Bucket fixture.
     *
     * @return a new Source Bucket stack
     */
    static ItemStack source() {
        return new ItemStack(FabricItems.SOURCE_BUCKET);
    }

    /**
     * Creates a Junk Bucket fixture.
     *
     * @return a new Junk Bucket stack
     */
    static ItemStack junk() {
        return new ItemStack(FabricItems.JUNK_BUCKET);
    }

    /**
     * Creates a Trash Bucket fixture.
     *
     * @return a new Trash Bucket stack
     */
    static ItemStack trash() {
        return new ItemStack(FabricItems.TRASH_BUCKET);
    }

    /**
     * Creates a Mob Bucket fixture.
     *
     * @return a new Mob Bucket stack
     */
    static ItemStack mob() {
        return new ItemStack(FabricItems.MOB_BUCKET);
    }

    /**
     * Installs a sided fluid tank fixture in the test structure.
     *
     * @param helper the GameTest context
     * @param relative the position relative to the test structure
     * @param exposedFace the face exposing fluid storage
     * @param capacityMb the tank capacity in millibuckets
     * @param contents the initial fluid contents
     * @return the installed block entity
     */
    static SidedFluidBlockEntity fluidTank(
            GameTestHelper helper,
            BlockPos relative,
            Direction exposedFace,
            int capacityMb,
            StoredFluid contents) {
        helper.setBlock(relative, Blocks.STRUCTURE_BLOCK);
        BlockPos absolute = helper.absolutePos(relative);
        SidedFluidBlockEntity blockEntity =
                new SidedFluidBlockEntity(
                        absolute,
                        helper.getBlockState(relative),
                        exposedFace,
                        capacityMb,
                        contents);
        helper.getLevel().setBlockEntity(blockEntity);
        check(
                helper.getLevel().getBlockEntity(absolute) == blockEntity,
                "Test fluid block entity was not installed");
        return blockEntity;
    }

    /**
     * A single-slot container holding one bucket stack, standing in for a player inventory slot so
     * a bare {@link ItemStack} can expose its {@code FluidStorage.ITEM} the way production code
     * only ever does through a real container context.
     * @param stack the bucket stack to place in the container
     * @return the single-slot container
     */
    static SimpleContainer containerOf(ItemStack stack) {
        return new SimpleContainer(stack);
    }

    /**
     * Finds the fluid storage of the container's first slot.
     *
     * @param container the single-slot container
     * @return the item fluid storage
     */
    static Storage<FluidVariant> fluidStorage(SimpleContainer container) {
        ContainerItemContext context =
                ContainerItemContext.ofSingleSlot(InventoryStorage.of(container, null).getSlot(0));
        return Objects.requireNonNull(
                FluidStorage.ITEM.find(container.getItem(0), context),
                "Fixture item has no fluid storage");
    }

    /**
     * Inserts fluid into a storage fixture, optionally committing the transaction.
     *
     * @param storage the fluid storage
     * @param variant the fluid variant to transfer
     * @param amountDroplets the maximum amount in droplets
     * @param execute whether to commit the transaction
     * @return the amount transferred in droplets
     */
    static long insert(
            Storage<FluidVariant> storage,
            FluidVariant variant,
            long amountDroplets,
            boolean execute) {
        try (Transaction transaction = Transaction.openOuter()) {
            long moved = storage.insert(variant, amountDroplets, transaction);
            if (execute) transaction.commit();
            return moved;
        }
    }

    /**
     * Extracts fluid from a storage fixture, optionally committing the transaction.
     *
     * @param storage the fluid storage
     * @param variant the fluid variant to transfer
     * @param amountDroplets the maximum amount in droplets
     * @param execute whether to commit the transaction
     * @return the amount transferred in droplets
     */
    static long extract(
            Storage<FluidVariant> storage,
            FluidVariant variant,
            long amountDroplets,
            boolean execute) {
        try (Transaction transaction = Transaction.openOuter()) {
            long moved = storage.extract(variant, amountDroplets, transaction);
            if (execute) transaction.commit();
            return moved;
        }
    }

    /**
     * Checks whether a fluid storage has any nonempty view.
     *
     * @param storage the storage to inspect
     * @return whether no view contains fluid
     */
    static boolean isEmpty(Storage<FluidVariant> storage) {
        for (var view : storage) {
            if (!view.isResourceBlank() && view.getAmount() > 0) return false;
        }
        return true;
    }

    /**
     * Test block entity exposing fluid storage on one face.
     */
    static final class SidedFluidBlockEntity extends BlockEntity {
        private static volatile boolean registered = false;

        private final Direction exposedFace;
        private final SingleFluidStorage storage;

        private SidedFluidBlockEntity(
                BlockPos pos,
                BlockState state,
                Direction exposedFace,
                int capacityMb,
                StoredFluid contents) {
            super(BlockEntityType.STRUCTURE_BLOCK, pos, state);
            ensureRegistered();
            this.exposedFace = exposedFace;
            long capacityDroplets = (long) capacityMb * DROPLETS_PER_MB;
            this.storage = SingleFluidStorage.withFixedCapacity(capacityDroplets, () -> {});
            if (!contents.isEmpty()) {
                FluidVariant variant = FluidVariant.of(contents.fluid(), contents.variantTag());
                long amountDroplets = (long) contents.amount() * DROPLETS_PER_MB;
                try (Transaction transaction = Transaction.openOuter()) {
                    storage.insert(variant, amountDroplets, transaction);
                    transaction.commit();
                }
            }
        }

        /**
         * Reads the tank contents.
         *
         * @return the current fluid and amount
         */
        StoredFluid contents() {
            FluidVariant variant = storage.getResource();
            if (variant.isBlank() || storage.getAmount() == 0) return StoredFluid.EMPTY;
            int amountMb = (int) (storage.getAmount() / DROPLETS_PER_MB);
            return new StoredFluid(variant.getFluid(), amountMb, variant.copyNbt());
        }

        /**
         * {@code registerForBlockEntity} binds its provider's parameter type to the passed {@link
         * BlockEntityType}'s own declared Java type ({@code StructureBlockEntity} for {@link
         * BlockEntityType#STRUCTURE_BLOCK}), which this fixture doesn't extend. A fallback provider
         * takes a plain {@link BlockEntity} instead, matching how Fabric API itself wires {@code
         * SidedStorageBlockEntity} support in {@code FluidStorage}'s own static initializer.
         */
        private static synchronized void ensureRegistered() {
            if (registered) return;
            registered = true;
            FluidStorage.SIDED.registerFallback((level, pos, state, blockEntity, direction) -> {
                if (blockEntity instanceof SidedFluidBlockEntity sided
                        && direction == sided.exposedFace) {
                    return sided.storage;
                }
                return null;
            });
        }
    }
}
