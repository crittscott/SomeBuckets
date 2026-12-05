package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.fluid.BBFluidLogic;
import com.github.crittscott.somebuckets.fluid.SBFluidLogic;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * NeoForge counterpart of the Forge {@code GameTestSupport}. The vanilla and loader-neutral helpers
 * come from {@link SharedGameTestSupport}; this class adds NeoForge item accessors, the common
 * fluid-logic context entry points, and a NeoForge {@link Capabilities.FluidHandler#BLOCK}-backed
 * sided tank fixture.
 */
final class GameTestSupport extends SharedGameTestSupport {
    /**
     * Bare structure name. The NeoForge GameTest registry prefixes this with the
     * {@code @GameTestHolder} namespace (and, unless {@code @PrefixGameTestTemplate(false)} is
     * present, the class name), so the effective template is {@code somebuckets:empty_9x6x9}.
     */
    static final String TEMPLATE = "empty_9x6x9";

    private GameTestSupport() {}
    /**
     * Big8.
     *
     * @return a Big Bucket stack
     */

    static ItemStack big8() {
        return new ItemStack(ModItems.BIG_BUCKET_8.get());
    }
    /**
     * Big64.
     *
     * @return a Huge Bucket stack
     */

    static ItemStack big64() {
        return new ItemStack(ModItems.BIG_BUCKET_64.get());
    }
    /**
     * Source.
     *
     * @return a Source Bucket stack
     */

    static ItemStack source() {
        return new ItemStack(ModItems.SOURCE_BUCKET.get());
    }
    /**
     * Junk.
     *
     * @return a Junk Bucket stack
     */

    static ItemStack junk() {
        return new ItemStack(ModItems.JUNK_BUCKET.get());
    }
    /**
     * Trash.
     *
     * @return a Trash Bucket stack
     */

    static ItemStack trash() {
        return new ItemStack(ModItems.TRASH_BUCKET.get());
    }
    /**
     * Mob.
     *
     * @return a Mob Bucket stack
     */

    static ItemStack mob() {
        return new ItemStack(ModItems.MOB_BUCKET.get());
    }

    /**
     * The stack a recipe that consumes {@code stack} leaves in the crafting grid, as the loader
     * reports it.
      *
      * @param stack the item stack
      * @return the result of crafting remainder
     */
    static ItemStack craftingRemainder(ItemStack stack) {
        return stack.getCraftingRemainingItem();
    }

    /**
     * Dispatches a player's right-click in air as the server does: NeoForge's {@link
     * PlayerInteractEvent.RightClickItem}, whose cancellation result answers the click, then the
     * held item's own {@code use}.
      *
      * @param hand the hand
      * @param player the player
      * @return the result of use item
     */
    static InteractionResult useItem(Player player, InteractionHand hand) {
        PlayerInteractEvent.RightClickItem event =
                new PlayerInteractEvent.RightClickItem(player, hand);
        NeoForge.EVENT_BUS.post(event);
        return event.isCanceled() ? event.getCancellationResult() : useHeldItem(player, hand);
    }
    /**
     * Try big take with context.
     *
     * @param level the world
     * @param hit the block hit result
     * @param stack the item stack
     * @param context the protection context
     * @return whether the operation succeeded
     */

    static boolean tryBigTakeWithContext(
            ServerLevel level, BlockHitResult hit, ItemStack stack, ProtectionContext context) {
        return BBFluidLogic.tryTakeWithContext(level, hit, stack, context);
    }
    /**
     * Try source take with context.
     *
     * @param level the world
     * @param hit the block hit result
     * @param stack the item stack
     * @param context the protection context
     * @return whether the operation succeeded
     */

    static boolean trySourceTakeWithContext(
            ServerLevel level, BlockHitResult hit, ItemStack stack, ProtectionContext context) {
        return SBFluidLogic.tryTakeWithContext(level, hit, stack, context);
    }
    /**
     * Try source place with context.
     *
     * @param level the world
     * @param hit the block hit result
     * @param stack the item stack
     * @param context the protection context
     * @param allowFaceOffset the allow face offset
     * @return whether the operation succeeded
     */

    static boolean trySourcePlaceWithContext(
            ServerLevel level,
            BlockHitResult hit,
            ItemStack stack,
            ProtectionContext context,
            boolean allowFaceOffset) {
        return SBFluidLogic.tryPlace(level, hit, stack, context, allowFaceOffset);
    }

    /**
     * Attaches the sided-tank fixture's fluid handler to every {@link Blocks#STRUCTURE_BLOCK}
     * position; the provider returns {@code null} unless a {@link SidedFluidBlockEntity} is
     * installed there and the queried side matches its exposed face. Wired from {@link
     * SomeBucketsGameTestMod}.
      *
      * @param event the event
     */
    static void registerTestCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlock(
                Capabilities.FluidHandler.BLOCK,
                (level, pos, state, blockEntity, side) ->
                        blockEntity instanceof SidedFluidBlockEntity sided
                                        && side == sided.exposedFace
                                ? sided.handler
                                : null,
                Blocks.STRUCTURE_BLOCK);
    }
    /**
     * Fluid tank.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @param exposedFace the exposed face
     * @param capacity the capacity
     * @param contents the contents
     * @return the fluid tank block entity
     */

    static SidedFluidBlockEntity fluidTank(
            GameTestHelper helper,
            BlockPos relative,
            Direction exposedFace,
            int capacity,
            FluidStack contents) {
        helper.setBlock(relative, Blocks.STRUCTURE_BLOCK);
        BlockPos absolute = helper.absolutePos(relative);
        SidedFluidBlockEntity blockEntity =
                new SidedFluidBlockEntity(
                        absolute, helper.getBlockState(relative), exposedFace, capacity, contents);
        helper.getLevel().setBlockEntity(blockEntity);
        check(
                helper.getLevel().getBlockEntity(absolute) == blockEntity,
                "Test fluid block entity was not installed");
        return blockEntity;
    }

    /**
     * A structure-block-typed block entity exposing a single {@link FluidTank} through one face.
     * The NeoForge fluid-handler block capability is bound to it by {@link
     * #registerTestCapabilities} rather than a per-instance override.
     */
    static final class SidedFluidBlockEntity extends BlockEntity {
        /** Exposed face. */
        final Direction exposedFace;
        /** Handler. */
        final IFluidHandler handler;
        private final FluidTank tank;

        private SidedFluidBlockEntity(
                BlockPos pos,
                BlockState state,
                Direction exposedFace,
                int capacity,
                FluidStack contents) {
            super(BlockEntityType.STRUCTURE_BLOCK, pos, state);
            this.exposedFace = exposedFace;
            this.tank = new FluidTank(capacity);
            this.tank.setFluid(contents.copy());
            this.handler = tank;
        }
        /**
         * Contents.
         *
         * @return the stored fluid contents
         */

        FluidStack contents() {
            return tank.getFluid().copy();
        }
    }
}
