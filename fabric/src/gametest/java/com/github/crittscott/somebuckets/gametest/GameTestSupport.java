package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.fluid.FabricFluidVariants;
import com.github.crittscott.somebuckets.item.FluidBucketItem;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

/**
 * Fabric adapter for shared GameTest fixtures, adding sided Transfer API storage used by the common
 * block-capability scenarios.
 */
final class GameTestSupport extends SharedGameTestSupport {
    /** Identifier of the empty GameTest structure template. */
    static final String TEMPLATE = "somebuckets:empty_9x6x9";

    /** Number of Fabric fluid droplets per millibucket. */
    static final long DROPLETS_PER_MB = FluidConstants.BUCKET / FluidBucketItem.BUCKET_VOLUME_MB;

    private GameTestSupport() {}

    /**
     * Installs a sided fluid tank fixture at a test-relative position.
     *
     * @param helper GameTest harness
     * @param relative test-relative position for the tank
     * @param exposedFace face exposing the tank storage
     * @param capacityMb tank capacity in millibuckets
     * @param contents initial stored fluid
     * @return the installed tank block entity
     */
    static SidedFluidBlockEntity fluidTank(
            GameTestHelper helper,
            BlockPos relative,
            Direction exposedFace,
            int capacityMb,
            StoredFluid contents) {
        return fluidTank(helper, relative, exposedFace, capacityMb, contents, Integer.MAX_VALUE);
    }

    /**
     * A sided tank whose executed fills and drains move at most {@code executeLimitMb}, while its
     * simulations promise the full amount. A Transfer API storage cannot tell a simulation from an
     * execution, so this one honors its first insert or extract in full and caps every later one,
     * matching one simulate-then-execute block-store transfer.
     *
     * @param helper GameTest harness
     * @param relative test-relative position for the tank
     * @param exposedFace face exposing the tank storage
     * @param capacityMb tank capacity in millibuckets
     * @param contents initial stored fluid
     * @param executeLimitMb maximum later insert or extract amount in millibuckets
     * @return the installed tank block entity
     */
    static SidedFluidBlockEntity fluidTank(
            GameTestHelper helper,
            BlockPos relative,
            Direction exposedFace,
            int capacityMb,
            StoredFluid contents,
            int executeLimitMb) {
        helper.setBlock(relative, Blocks.STRUCTURE_BLOCK);
        BlockPos absolute = helper.absolutePos(relative);
        SidedFluidBlockEntity blockEntity =
                new SidedFluidBlockEntity(
                        absolute,
                        helper.getBlockState(relative),
                        exposedFace,
                        capacityMb,
                        contents,
                        executeLimitMb);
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
     *
     * @param stack bucket stack to put in the container
     * @return a single-slot container holding the stack
     */
    static SimpleContainer containerOf(ItemStack stack) {
        return new SimpleContainer(stack);
    }

    /**
     * The stack a recipe that consumes {@code stack} leaves in the crafting grid, as Fabric reports
     * it.
     *
     * @param stack ingredient stack whose remainder is requested
     * @return the crafting remainder, or an empty stack if none is reported
     */
    static ItemStack craftingRemainder(ItemStack stack) {
        ItemStackTemplate remainder = ((FabricItem) stack.getItem()).getCraftingRemainder(stack);
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }

    /**
     * Dispatches a player's right-click in air as the server does: Fabric's {@link
     * UseItemCallback}, then, when every listener passes, the held item's own {@code use}.
     *
     * @param player player performing the interaction
     * @param hand hand holding the item
     * @return the callback result, or the held item's use result if the callback passes
     */
    static InteractionResult useItem(Player player, InteractionHand hand) {
        InteractionResult event =
                UseItemCallback.EVENT.invoker().interact(player, player.level(), hand);
        return event != InteractionResult.PASS ? event : useHeldItem(player, hand);
    }

    /**
     * Dispatches a player's right-click on an entity as the server does: Fabric's {@link
     * UseEntityCallback}, then, when every listener passes, vanilla's {@link Player#interactOn}.
     *
     * @param player player performing the interaction
     * @param entity entity being interacted with
     * @param hand hand used for the interaction
     * @return the callback result, or the player interaction result if the callback passes
     */
    static InteractionResult interactWithEntity(
            Player player, Entity entity, InteractionHand hand) {
        InteractionResult event =
                UseEntityCallback.EVENT
                        .invoker()
                        .interact(
                                player,
                                player.level(),
                                hand,
                                entity,
                                new EntityHitResult(entity, entity.position()));
        return event != InteractionResult.PASS ? event : player.interactOn(entity, hand, Vec3.ZERO);
    }

    /**
     * Finds the fluid storage exposed by the first container slot.
     *
     * @param container container holding the fixture item in slot zero
     * @return the item's fluid storage
     */
    static Storage<FluidVariant> fluidStorage(SimpleContainer container) {
        ContainerItemContext context =
                ContainerItemContext.ofSingleSlot(ContainerStorage.of(container, null).getSlot(0));
        return Objects.requireNonNull(
                FluidStorage.ITEM.find(container.getItem(0), context),
                "Fixture item has no fluid storage");
    }

    /**
     * Inserts fluid in a transaction, committing only when execution is requested.
     *
     * @param storage fluid storage receiving the insertion
     * @param variant fluid variant to insert
     * @param amountDroplets maximum amount to insert in droplets
     * @param execute whether to commit the transaction
     * @return the amount inserted in droplets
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
     * Extracts fluid in a transaction, committing only when execution is requested.
     *
     * @param storage fluid storage supplying the extraction
     * @param variant fluid variant to extract
     * @param amountDroplets maximum amount to extract in droplets
     * @param execute whether to commit the transaction
     * @return the amount extracted in droplets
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
     * Checks whether a fluid storage has any nonblank, positive-amount view.
     *
     * @param storage fluid storage to inspect
     * @return true if no view has both a nonblank resource and a positive amount
     */
    static boolean isEmpty(Storage<FluidVariant> storage) {
        for (var view : storage) {
            if (!view.isResourceBlank() && view.getAmount() > 0) return false;
        }
        return true;
    }

    /** GameTest block entity with sided, single-fluid storage. */
    static final class SidedFluidBlockEntity extends BlockEntity {
        private static volatile boolean registered = false;

        private final Direction exposedFace;
        private final SingleFluidStorage storage;

        private SidedFluidBlockEntity(
                BlockPos pos,
                BlockState state,
                Direction exposedFace,
                int capacityMb,
                StoredFluid contents,
                int executeLimitMb) {
            super(BlockEntityTypes.STRUCTURE_BLOCK, pos, state);
            ensureRegistered();
            this.exposedFace = exposedFace;
            long capacityDroplets = (long) capacityMb * DROPLETS_PER_MB;
            long limitDroplets =
                    executeLimitMb == Integer.MAX_VALUE
                            ? Long.MAX_VALUE
                            : (long) executeLimitMb * DROPLETS_PER_MB;
            this.storage =
                    new SingleFluidStorage() {
                        private boolean promised;

                        @Override
                        protected long getCapacity(FluidVariant variant) {
                            return capacityDroplets;
                        }

                        @Override
                        public long insert(
                                FluidVariant variant,
                                long maxAmount,
                                TransactionContext transaction) {
                            return super.insert(variant, limit(maxAmount), transaction);
                        }

                        @Override
                        public long extract(
                                FluidVariant variant,
                                long maxAmount,
                                TransactionContext transaction) {
                            return super.extract(variant, limit(maxAmount), transaction);
                        }

                        private long limit(long maxAmount) {
                            if (!promised) {
                                promised = true;
                                return maxAmount;
                            }
                            return Math.min(maxAmount, limitDroplets);
                        }
                    };
            // Set directly rather than inserted, so the initial contents neither use nor meet the
            // limit.
            if (!contents.isEmpty()) {
                storage.variant = FabricFluidVariants.toVariant(contents);
                storage.amount = (long) contents.amount() * DROPLETS_PER_MB;
            }
        }

        /**
         * Reads the fixture tank's current fluid contents.
         *
         * @return the stored fluid with its amount in millibuckets, or empty for a blank or
         *     zero-amount storage
         */
        StoredFluid contents() {
            FluidVariant variant = storage.getResource();
            if (variant.isBlank() || storage.getAmount() == 0) return StoredFluid.EMPTY;
            int amountMb = (int) (storage.getAmount() / DROPLETS_PER_MB);
            return new StoredFluid(variant.getFluid(), amountMb, variant.getComponentsPatch());
        }

        /**
         * {@code registerForBlockEntity} binds its provider's parameter type to the passed {@link
         * BlockEntityType}'s own declared Java type ({@code StructureBlockEntity} for {@link
         * BlockEntityTypes#STRUCTURE_BLOCK}), which this fixture doesn't extend. A fallback
         * provider takes a plain {@link BlockEntity} instead, matching how Fabric API itself wires
         * {@code SidedStorageBlockEntity} support in {@code FluidStorage}'s own static initializer.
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
