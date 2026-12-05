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
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import java.util.function.BooleanSupplier;

/** Forge-native arbitrary-fluid world placement for Some Buckets containers. */
public final class ForgeFluidPlacement {
    private ForgeFluidPlacement() {}

    /**
     * Resolves the same direct-or-neighbor target later passed to {@link FluidUtil}.
     *
     * @param allowFaceOffset whether an unusable clicked position may resolve to the neighbor along
     *     the hit face
     * @param hand the hand used for the action
     * @param hit the targeted block hit
     * @param level the level containing the target
     * @param player the acting player
     * @param stack the bucket stack involved in the operation
     * @param stored the fluid to place
     * @return the candidate target position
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
     * Places exactly one bucket-volume through Forge's fluid type and placement helper, under
     * {@link FluidTransactions#placeFluidChecked} unless it vaporizes, then drains it from the
     * bucket. The helper places from a scratch tank holding that unit, so the bucket is untouched
     * until the placement stands; the item handler determines whether the drain is finite or
     * infinite.
     *
     * @param source item fluid handler drained for the placed unit
     * @param stored the bucket's current fluid, at least one bucket volume; exactly one is placed
     * @return {@code true} for an accepted client prediction or a completed server placement;
     *     {@code false} leaves the world unchanged
     * @param allowFaceOffset whether the target may resolve to the neighboring block
     * @param context the authorization context for the placement
     * @param hit the targeted block hit
     * @param level the level containing the target
     * @param stack the bucket stack involved in the operation
     */
    public static boolean place(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            IFluidHandlerItem source,
            ProtectionContext context,
            FluidStack stored,
            boolean allowFaceOffset) {
        FluidStack unit = unit(stored);
        if (unit.isEmpty()) return false;

        Player player = context.actor();
        InteractionHand hand = context.interactionHand();
        BlockPos target = resolveTarget(level, hit, stack, player, hand, unit, allowFaceOffset);
        if (!canTargetAt(level, target, stack, player, hand, unit, true)) return false;
        if (!Protections.mayModify(level, context, target, hit.getDirection(), stack)) return false;

        boolean vaporizes =
                unit.getFluid().getFluidType().isVaporizedOnPlacement(level, target, unit);

        if (level.isClientSide) {
            // The server's vaporization excludes the acting player from its sound and cannot show
            // particles, so the client predicts both, as a vanilla bucket does.
            if (vaporizes) unit.getFluid().getFluidType().onVaporize(player, level, target, unit);
            return true;
        }
        FluidTank unitSource = new FluidTank(FluidType.BUCKET_VOLUME);
        unitSource.fill(unit, IFluidHandler.FluidAction.EXECUTE);
        BooleanSupplier placement =
                () -> FluidUtil.tryPlaceFluid(player, level, hand, target, unitSource, unit);
        boolean placed =
                vaporizes
                        ? placement.getAsBoolean()
                        : FluidTransactions.placeFluidChecked(
                                level,
                                context,
                                stack,
                                target,
                                hit.getDirection(),
                                unit.getFluid(),
                                placement);
        if (!placed) return false;
        source.drain(unit, IFluidHandler.FluidAction.EXECUTE);
        if (!vaporizes) {
            BucketOperations.get()
                    .emptySound(ForgeFluidStacks.stored(unit))
                    .ifPresent(sound -> FluidTransactions.notifyActor(context.player(), sound));
        }
        level.gameEvent(context.player(), GameEvent.FLUID_PLACE, target);
        return true;
    }

    /*
     * Whether pos is a bucket-like placement target: empty, replaceable, or a compatible liquid
     * container. Final placement also accepts any non-solid block; FluidUtil performs its broader
     * final admission check.
     */
    // The 1.20.1 bucket-placement rule uses material solidity rather than collision or
    // waterlogging.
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
                new BlockPlaceContext(
                        level,
                        player,
                        hand,
                        stack,
                        new BlockHitResult(Vec3.ZERO, Direction.UP, pos, false));
        BlockState state = level.getBlockState(pos);
        return level.isEmptyBlock(pos)
                || (acceptNonSolid && !state.isSolid())
                || state.canBeReplaced(context)
                || (state.getBlock() instanceof LiquidBlockContainer liquidContainer
                        && liquidContainer.canPlaceLiquid(level, pos, state, fluid));
    }

    private static FluidStack unit(FluidStack stored) {
        if (stored.isEmpty() || stored.getAmount() < FluidType.BUCKET_VOLUME)
            return FluidStack.EMPTY;
        return ForgeFluidStacks.resized(stored, FluidType.BUCKET_VOLUME);
    }
}
