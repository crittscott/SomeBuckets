package com.github.crittscott.somebuckets.fluid;

import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.protection.Protections;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.function.BooleanSupplier;

/** NeoForge-native arbitrary-fluid world placement for Some Buckets containers. */
public final class NeoForgeFluidPlacement {
    private NeoForgeFluidPlacement() {}

    /**
     * Resolves the same direct-or-neighbor target later passed to {@link FluidUtil}.
     *
     * @param allowFaceOffset whether an unusable clicked position may resolve to the neighbor along
     *     the hit face
     * @param level the level containing the target
     * @param hit the clicked block and face
     * @param stack the bucket stack driving placement
     * @param player the player placing the fluid
     * @param hand the hand used for placement
     * @param stored the fluid held by the bucket
     * @return the clicked position, or the neighbor when it is allowed and the clicked position
     *     cannot be targeted
     */
    public static BlockPos resolveTarget(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            Player player,
            InteractionHand hand,
            FluidStack stored,
            boolean allowFaceOffset) {
        FluidStack unit = unit(stored);
        BlockPos clicked = hit.getBlockPos();
        if (canTargetAt(level, clicked, stack, player, hand, unit, false) || !allowFaceOffset)
            return clicked;

        BlockPos neighbor = clicked.relative(hit.getDirection());
        return canTargetAt(level, neighbor, stack, player, hand, unit, false) ? neighbor : clicked;
    }

    /**
     * Places exactly one bucket-volume through NeoForge's fluid type and placement helper, under
     * {@link FluidTransactions#placeFluidChecked} unless it vaporizes, then drains it from the
     * bucket. The helper places the resource without touching its source. The source extraction
     * remains uncommitted until placement stands, including the loader's protection checks.
     *
     * @param stack the bucket stack driving the placement
     * @param source item fluid handler drained for the placed unit
     * @param context authorization identity
     * @param stored the bucket's current fluid, at least one bucket volume; exactly one is placed
     * @param allowFaceOffset whether an unusable clicked position may resolve to the neighbor
     * @param level the level in which fluid is placed
     * @param hit the clicked block and face used to resolve the target
     * @return {@code true} for an accepted client prediction or a completed server placement;
     *     {@code false} leaves the world unchanged
     */
    public static boolean place(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            ResourceHandler<FluidResource> source,
            ProtectionContext context,
            FluidStack stored,
            boolean allowFaceOffset) {
        FluidStack unit = unit(stored);

        Player player = context.actor();
        InteractionHand hand = context.interactionHand();
        BlockPos target = resolveTarget(level, hit, stack, player, hand, unit, allowFaceOffset);
        if (!canTargetAt(level, target, stack, player, hand, unit, true)) return false;
        if (!Protections.mayModify(level, context, target, hit.getDirection(), stack)) return false;

        boolean vaporizes =
                unit.getFluid().getFluidType().isVaporizedOnPlacement(level, target, unit);

        if (level.isClientSide()) {
            if (vaporizes) {
                unit.getFluid().getFluidType().onVaporize(player, level, target, unit);
            }
            return true;
        }
        FluidResource resource = FluidResource.of(unit);
        try (Transaction transaction = Transaction.open(null)) {
            if (source == null
                    || source.extract(resource, FluidType.BUCKET_VOLUME, transaction)
                            != FluidType.BUCKET_VOLUME) return false;
            BooleanSupplier placement =
                    () ->
                            FluidUtil.tryPlaceFluid(
                                    resource, player, level, target, /* validatePlaced= */ false);
            boolean placed =
                    vaporizes
                            ? placement.getAsBoolean()
                            : FluidTransactions.placeFluidChecked(
                                    level,
                                    context,
                                    target,
                                    hit.getDirection(),
                                    unit.getFluid(),
                                    placement);
            if (!placed) return false;
            transaction.commit();
        }
        if (!vaporizes) {
            BucketOperations.get()
                    .emptySound(NeoForgeFluidStacks.stored(unit))
                    .ifPresent(sound -> FluidTransactions.notifyActor(context.player(), sound));
        }
        return true;
    }

    /*
     * Reports whether pos is a bucket-like placement target: empty, replaceable, or a compatible
     * liquid container. Final placement also accepts any non-solid block; FluidUtil performs its
     * broader final admission check.
     */
    // The fixed 26.2 placement rule uses the existing material liquid/solidity predicate.
    @SuppressWarnings("deprecation")
    private static boolean canTargetAt(
            Level level,
            BlockPos pos,
            ItemStack stack,
            Player player,
            InteractionHand hand,
            FluidStack resource,
            boolean acceptNonSolid) {
        Fluid fluid = resource.getFluid();
        if (fluid == Fluids.EMPTY || !fluid.getFluidType().canBePlacedInLevel(level, pos, resource))
            return false;

        BlockPlaceContext context =
                FluidTransactions.placementContext(
                        level,
                        player,
                        hand,
                        stack,
                        new BlockHitResult(Vec3.ZERO, Direction.UP, pos, false));
        BlockState state = level.getBlockState(pos);
        return level.isEmptyBlock(pos)
                || (acceptNonSolid && !state.isSolid())
                || state.canBeReplaced(context)
                || state.getBlock() instanceof LiquidBlockContainer liquidContainer
                        && liquidContainer.canPlaceLiquid(player, level, pos, state, fluid);
    }

    private static FluidStack unit(FluidStack stored) {
        if (stored.isEmpty() || stored.getAmount() < FluidType.BUCKET_VOLUME)
            return FluidStack.EMPTY;
        return stored.copyWithAmount(FluidType.BUCKET_VOLUME);
    }
}
