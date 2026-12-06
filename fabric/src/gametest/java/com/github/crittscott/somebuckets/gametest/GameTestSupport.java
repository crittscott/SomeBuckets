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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

/**
 * Fabric adapter for shared GameTest fixtures, adding sided Transfer API storage used by the common
 * block-capability scenarios.
 */
final class GameTestSupport extends SharedGameTestSupport {
    /** Id of the empty GameTest structure template. */
    static final String TEMPLATE = "somebuckets:empty_9x6x9";

    /** Transfer API droplets in one millibucket. */
    static final long DROPLETS_PER_MB = FluidConstants.BUCKET / FluidBucketItem.BUCKET_VOLUME_MB;

    private GameTestSupport() {}

    /**
     * A sided tank with no limit on executed fills and drains.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test structure
     * @param exposedFace the face that exposes the tank storage
     * @param capacityMb the tank capacity in millibuckets
     * @param contents the initial contents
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
     * @param helper the GameTest helper
     * @param relative the position relative to the test structure
     * @param exposedFace the face that exposes the tank storage
     * @param capacityMb the tank capacity in millibuckets
     * @param contents the initial contents
     * @param executeLimitMb the most each executed fill or drain moves, in millibuckets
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
     * @param stack the bucket stack to hold
     * @return the container holding the stack
     */
    static SimpleContainer containerOf(ItemStack stack) {
        return new SimpleContainer(stack);
    }

    /**
     * The stack a recipe that consumes {@code stack} leaves in the crafting grid, as Fabric reports
     * it.
     *
     * @param stack the stack the recipe consumes
     * @return the remainder stack, or empty when there is none
     */
    static ItemStack craftingRemainder(ItemStack stack) {
        ItemStackTemplate remainder = ((FabricItem) stack.getItem()).getCraftingRemainder(stack);
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }

    /**
     * Dispatches a player's right-click in air as the server does: Fabric's {@link
     * UseItemCallback}, then, when every listener passes, the held item's own {@code use}.
     *
     * @param player the clicking player
     * @param hand the hand holding the item
     * @return the interaction result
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
     * @param player the clicking player
     * @param entity the clicked entity
     * @param hand the hand holding the item
     * @return the interaction result
     */
    static InteractionResult interactWithEntity(
            Player player, Entity entity, InteractionHand hand) {
        InteractionResult event =
                UseEntityCallback.EVENT
                        .invoker()
                        .interact(player, player.level(), hand, entity, null);
        return event != InteractionResult.PASS ? event : player.interactOn(entity, hand, Vec3.ZERO);
    }

    /**
     * Looks up the fluid storage of the container's only item.
     *
     * @param container the single-slot container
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
     * Inserts into a storage within an outer transaction.
     *
     * @param storage the storage to insert into
     * @param variant the fluid variant to insert
     * @param amountDroplets the amount to insert in droplets
     * @param execute whether to commit rather than simulate
     * @return the amount moved in droplets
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
     * Extracts from a storage within an outer transaction.
     *
     * @param storage the storage to extract from
     * @param variant the fluid variant to extract
     * @param amountDroplets the amount to extract in droplets
     * @param execute whether to commit rather than simulate
     * @return the amount moved in droplets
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
     * Reports whether a storage holds no fluid.
     *
     * @param storage the storage to inspect
     * @return true when no view holds fluid
     */
    static boolean isEmpty(Storage<FluidVariant> storage) {
        for (var view : storage) {
            if (!view.isResourceBlank() && view.getAmount() > 0) return false;
        }
        return true;
    }

    /** A structure-block-backed block entity exposing fluid storage on one face. */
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
         * Reads the tank contents as a stored fluid.
         *
         * @return the stored fluid, or empty when the tank is empty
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
