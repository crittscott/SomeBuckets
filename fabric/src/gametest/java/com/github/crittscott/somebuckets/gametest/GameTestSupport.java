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
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Objects;

/**
 * Fabric adapter for shared GameTest fixtures, adding sided Transfer API storage used by the common
 * block-capability scenarios.
 */
final class GameTestSupport extends SharedGameTestSupport {
    /** Template. */
    static final String TEMPLATE = "somebuckets:empty_9x6x9";

    /** Droplets per mb. */
    static final long DROPLETS_PER_MB = FluidConstants.BUCKET / FluidBucketItem.BUCKET_VOLUME_MB;

    private GameTestSupport() {}

    /**
     * Fluid tank.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @param exposedFace the exposed face
     * @param capacityMb the capacity mb
     * @param contents the contents
     * @return the fluid tank block entity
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
     * @param capacityMb the capacity mb
     * @param contents the contents
     * @param exposedFace the exposed face
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @return the fluid tank block entity
     * @param executeLimitMb maximum fluid moved by an executed transfer, in millibuckets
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
     * @param stack the item stack
     * @return the single-slot container holding the stack
     */
    static SimpleContainer containerOf(ItemStack stack) {
        return new SimpleContainer(stack);
    }

    /**
     * The stack a recipe that consumes {@code stack} leaves in the crafting grid, as Fabric reports
     * it.
     *
     * @param stack the item stack
     * @return the stack left in the crafting grid
     */
    static ItemStack craftingRemainder(ItemStack stack) {
        return ((FabricItem) stack.getItem()).getRecipeRemainder(stack);
    }

    /**
     * Dispatches a player's right-click in air as the server does: Fabric's {@link
     * UseItemCallback}, then, when every listener passes, the held item's own {@code use}.
     *
     * @param hand the hand
     * @param player the player
     * @return the item interaction result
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
     * @param entity the entity involved in the interaction
     * @param hand the player's hand involved in the interaction
     * @param player the player performing or affected by the operation
     * @return the entity interaction result
     */
    static InteractionResult interactWithEntity(
            Player player, Entity entity, InteractionHand hand) {
        InteractionResult event =
                UseEntityCallback.EVENT
                        .invoker()
                        .interact(player, player.level(), hand, entity, null);
        return event != InteractionResult.PASS ? event : player.interactOn(entity, hand);
    }

    /**
     * Fluid storage.
     *
     * @param container the container
     * @return the fluid storage for the container
     */
    static Storage<FluidVariant> fluidStorage(SimpleContainer container) {
        ContainerItemContext context =
                ContainerItemContext.ofSingleSlot(InventoryStorage.of(container, null).getSlot(0));
        return Objects.requireNonNull(
                FluidStorage.ITEM.find(container.getItem(0), context),
                "Fixture item has no fluid storage");
    }

    /**
     * Inserts a fluid into a storage in a one-shot transaction.
     *
     * @param storage the storage to fill
     * @param variant the fluid variant to insert
     * @param amountDroplets the amount to insert, in droplets
     * @param execute whether to commit rather than only simulate
     * @return the droplets accepted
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
     * Extracts a fluid from a storage in a one-shot transaction.
     *
     * @param storage the storage to drain
     * @param variant the fluid variant to extract
     * @param amountDroplets the amount to extract, in droplets
     * @param execute whether to commit rather than only simulate
     * @return the droplets removed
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
     * Checks whether empty.
     *
     * @param storage the storage
     * @return whether empty
     */
    static boolean isEmpty(Storage<FluidVariant> storage) {
        for (var view : storage) {
            if (!view.isResourceBlank() && view.getAmount() > 0) return false;
        }
        return true;
    }

    /** Sided fluid block entity class. */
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
            super(BlockEntityType.STRUCTURE_BLOCK, pos, state);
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
         * Returns the fluid currently held by the fixture.
         *
         * @return the held fluid, or {@link StoredFluid#EMPTY}
         */
        StoredFluid contents() {
            FluidVariant variant = storage.getResource();
            if (variant.isBlank() || storage.getAmount() == 0) return StoredFluid.EMPTY;
            int amountMb = (int) (storage.getAmount() / DROPLETS_PER_MB);
            return new StoredFluid(variant.getFluid(), amountMb, variant.getComponents());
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
