package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.fluid.FluidTransactions;
import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * Block fluid-storage scenarios against each loader's sided test tank ({@code
 * GameTestSupport.fluidTank}), which exposes native storage on one face and reports its contents as
 * {@link StoredFluid}.
 */
final class BlockCapabilityScenarios {
    private static final BlockPos TARGET = new BlockPos(4, 2, 4);

    private BlockCapabilityScenarios() {}

    /**
     * No in-game form: needs a modded fluid tank. Guards that a player's Big Bucket used on a tank
     * drains exactly one unit, emits one fluid-pickup game event, and awards the item-use statistic
     * once.
      *
      * @param helper the game test helper
     */
    static void player_big_bucket_take_is_exact_observable_and_accounted(GameTestHelper helper) {
        GameTestSupport.SidedFluidBlockEntity tank =
                GameTestSupport.fluidTank(
                        helper, TARGET, Direction.UP, 4000, new StoredFluid(Fluids.WATER, 2000));
        ServerPlayer player = GameTestSupport.serverPlayer(helper, TARGET.above());
        ItemStack bucket = GameTestSupport.big8();
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        SharedGameTestSupport.EventRecorder recorder =
                new SharedGameTestSupport.EventRecorder(helper, TARGET);
        int statBefore = player.getStats().getValue(Stats.ITEM_USED.get(bucket.getItem()));

        boolean acted =
                recorder.during(() ->
                        bucket.useOn(
                                        new UseOnContext(
                                                player,
                                                InteractionHand.MAIN_HAND,
                                                GameTestSupport.hit(helper, TARGET, Direction.UP)))
                                .consumesAction());

        GameTestSupport.check(acted, "Big Bucket did not drain the sided tank");
        GameTestSupport.assertFluid(bucket, Fluids.WATER, 1000);
        assertTank(tank, Fluids.WATER, 1000);
        GameTestSupport.check(
                player.getStats().getValue(Stats.ITEM_USED.get(bucket.getItem())) == statBefore + 1,
                "Player tank drain did not award exactly one bucket-use stat");
        GameTestSupport.check(
                recorder.count(GameEvent.FLUID_PICKUP) == 1,
                "Tank drain did not emit exactly one fluid-pickup game event");
        helper.succeed();
    }

    /**
     * No in-game form: needs a modded fluid tank. Guards that a Source Bucket filling a tank adds
     * one unit without losing its assignment and, for automation, emits one fluid-place game event.
      *
      * @param helper the game test helper
     */
    static void source_bucket_place_uses_handler_infinity_and_automation_event(
            GameTestHelper helper) {
        GameTestSupport.SidedFluidBlockEntity tank =
                GameTestSupport.fluidTank(helper, TARGET, Direction.UP, 4000, StoredFluid.EMPTY);
        ItemStack source = GameTestSupport.fluid(GameTestSupport.source(), Fluids.LAVA, 1000);
        SharedGameTestSupport.EventRecorder recorder =
                new SharedGameTestSupport.EventRecorder(helper, TARGET);

        boolean acted =
                recorder.during(() ->
                        FluidTransactions.tryPlaceSource(
                                helper.getLevel(),
                                GameTestSupport.hit(helper, TARGET, Direction.UP),
                                source,
                                ProtectionContext.dispenser(
                                        BucketOperations.get().automationPlayer(helper.getLevel())),
                                false));

        GameTestSupport.check(acted, "Source Bucket did not fill the sided tank");
        GameTestSupport.assertFluid(source, Fluids.LAVA, 1000);
        assertTank(tank, Fluids.LAVA, 1000);
        GameTestSupport.check(
                recorder.count(GameEvent.FLUID_PLACE) == 1,
                "Automated tank fill did not emit exactly one fluid-place game event");
        helper.succeed();
    }

    /**
     * No in-game form: needs a modded tank with sided storage. Guards that a bucket reaches a
     * tank's storage only through the face that exposes it.
      *
      * @param helper the game test helper
     */
    static void block_capability_uses_contacted_side(GameTestHelper helper) {
        GameTestSupport.SidedFluidBlockEntity tank =
                GameTestSupport.fluidTank(
                        helper, TARGET, Direction.NORTH, 4000, new StoredFluid(Fluids.WATER, 2000));
        ItemStack bucket = GameTestSupport.big8();

        boolean wrongSide =
                FluidTransactions.tryTakeFinite(
                        helper.getLevel(),
                        GameTestSupport.hit(helper, TARGET, Direction.UP),
                        bucket,
                        ProtectionContext.dispenser(
                                BucketOperations.get().automationPlayer(helper.getLevel())));

        GameTestSupport.check(!wrongSide, "Tank capability was discovered through the wrong side");
        GameTestSupport.assertEmpty(bucket);
        assertTank(tank, Fluids.WATER, 2000);

        boolean correctSide =
                FluidTransactions.tryTakeFinite(
                        helper.getLevel(),
                        GameTestSupport.hit(helper, TARGET, Direction.NORTH),
                        bucket,
                        ProtectionContext.dispenser(
                                BucketOperations.get().automationPlayer(helper.getLevel())));

        GameTestSupport.check(
                correctSide, "Tank capability was not discovered through its exposed side");
        GameTestSupport.assertFluid(bucket, Fluids.WATER, 1000);
        assertTank(tank, Fluids.WATER, 1000);
        helper.succeed();
    }

    /**
     * No in-game form: needs a modded fluid tank. Guards that a tank able to give up or accept less
     * than one whole unit is refused outright, leaving tank and bucket unchanged.
      *
      * @param helper the game test helper
     */
    static void partial_block_transactions_refuse_without_mutation(GameTestHelper helper) {
        GameTestSupport.SidedFluidBlockEntity sourceTank =
                GameTestSupport.fluidTank(
                        helper, TARGET, Direction.UP, 500, new StoredFluid(Fluids.WATER, 500));
        ItemStack emptyBucket = GameTestSupport.big8();

        boolean took =
                FluidTransactions.tryTakeFinite(
                        helper.getLevel(),
                        GameTestSupport.hit(helper, TARGET, Direction.UP),
                        emptyBucket,
                        ProtectionContext.dispenser(
                                BucketOperations.get().automationPlayer(helper.getLevel())));

        GameTestSupport.check(!took, "Partial tank drain was accepted");
        GameTestSupport.assertEmpty(emptyBucket);
        assertTank(sourceTank, Fluids.WATER, 500);

        BlockPos destinationPos = TARGET.east(2);
        GameTestSupport.SidedFluidBlockEntity destinationTank =
                GameTestSupport.fluidTank(
                        helper, destinationPos, Direction.UP, 500, StoredFluid.EMPTY);
        ItemStack filledBucket = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 1000);

        boolean placed =
                FluidTransactions.tryPlaceFinite(
                        helper.getLevel(),
                        GameTestSupport.hit(helper, destinationPos, Direction.UP),
                        filledBucket,
                        ProtectionContext.dispenser(
                                BucketOperations.get().automationPlayer(helper.getLevel())),
                        false);

        GameTestSupport.check(!placed, "Partial tank fill was accepted");
        GameTestSupport.assertFluid(filledBucket, Fluids.WATER, 1000);
        GameTestSupport.check(
                destinationTank.contents().isEmpty(),
                "Refused partial fill mutated the destination tank");
        helper.succeed();
    }

    /**
     * No in-game form: uses a test tank whose executed transfers move less than its simulations
     * promised, and verifies the bucket is credited with what the tank actually gave up and debited
     * a whole unit for any fill, so no fluid is duplicated. Needs a misbehaving modded tank to see
     * in-game.
      *
      * @param helper the game test helper
     */
    static void short_executed_block_transfers_move_what_actually_moved(GameTestHelper helper) {
        GameTestSupport.SidedFluidBlockEntity sourceTank =
                GameTestSupport.fluidTank(
                        helper,
                        TARGET,
                        Direction.UP,
                        4000,
                        new StoredFluid(Fluids.WATER, 2000),
                        400);
        ItemStack emptyBucket = GameTestSupport.big8();

        boolean took =
                FluidTransactions.tryTakeFinite(
                        helper.getLevel(),
                        GameTestSupport.hit(helper, TARGET, Direction.UP),
                        emptyBucket,
                        ProtectionContext.dispenser(
                                BucketOperations.get().automationPlayer(helper.getLevel())));

        GameTestSupport.check(took, "Short tank drain was not accepted");
        GameTestSupport.assertFluid(emptyBucket, Fluids.WATER, 400);
        assertTank(sourceTank, Fluids.WATER, 1600);

        BlockPos destinationPos = TARGET.east(2);
        GameTestSupport.SidedFluidBlockEntity destinationTank =
                GameTestSupport.fluidTank(
                        helper, destinationPos, Direction.UP, 4000, StoredFluid.EMPTY, 400);
        ItemStack filledBucket = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2000);

        boolean placed =
                FluidTransactions.tryPlaceFinite(
                        helper.getLevel(),
                        GameTestSupport.hit(helper, destinationPos, Direction.UP),
                        filledBucket,
                        ProtectionContext.dispenser(
                                BucketOperations.get().automationPlayer(helper.getLevel())),
                        false);

        GameTestSupport.check(placed, "Short tank fill was not accepted");
        GameTestSupport.assertFluid(filledBucket, Fluids.WATER, 1000);
        assertTank(destinationTank, Fluids.WATER, 400);
        helper.succeed();
    }

    /**
     * No in-game form: needs a modded fluid tank. Guards that a protection refusal of a tank
     * transfer leaves tank and bucket exactly as they were.
      *
      * @param helper the game test helper
     */
    static void protection_denial_keeps_tank_and_bucket_atomic(GameTestHelper helper) {
        GameTestSupport.SidedFluidBlockEntity tank =
                GameTestSupport.fluidTank(
                        helper, TARGET, Direction.UP, 4000, new StoredFluid(Fluids.WATER, 2000));
        ItemStack bucket = GameTestSupport.big8();
        ProtectionContext context =
                ProtectionContext.dispenser(
                        BucketOperations.get().automationPlayer(helper.getLevel()));

        boolean acted =
                ProtectionScenarios.outsideWorldBorder(
                        helper,
                        () ->
                                FluidTransactions.tryTakeFinite(
                                        helper.getLevel(),
                                        GameTestSupport.hit(helper, TARGET, Direction.UP),
                                        bucket,
                                        context));

        GameTestSupport.check(!acted, "Protected tank transaction succeeded");
        GameTestSupport.assertEmpty(bucket);
        assertTank(tank, Fluids.WATER, 2000);
        helper.succeed();
    }

    /**
     * No in-game form: needs a modded fluid tank. Guards that a dispenser's Source Bucket fills the
     * tank it faces by one unit and keeps its assignment.
      *
      * @param helper the game test helper
     */
    static void dispenser_source_bucket_fills_sided_tank_without_consumption(
            GameTestHelper helper) {
        BlockPos dispenserPos = TARGET.west();
        GameTestSupport.SidedFluidBlockEntity tank =
                GameTestSupport.fluidTank(helper, TARGET, Direction.WEST, 4000, StoredFluid.EMPTY);
        ItemStack source = GameTestSupport.fluid(GameTestSupport.source(), Fluids.WATER, 1000);
        var dispenser = GameTestSupport.dispenser(helper, dispenserPos, Direction.EAST, source);

        GameTestSupport.triggerDispenser(helper, dispenserPos);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.WATER, 1000);
                    assertTank(tank, Fluids.WATER, 1000);
                    helper.succeed();
                });
    }

    /**
     * No in-game form: needs a modded fluid tank. Guards that a dispenser's assigned Source Bucket
     * drains one unit of matching fluid from the tank it faces and keeps its assignment.
      *
      * @param helper the game test helper
     */
    static void dispenser_assigned_source_bucket_drains_matching_sided_tank(GameTestHelper helper) {
        BlockPos dispenserPos = TARGET.west();
        GameTestSupport.SidedFluidBlockEntity tank =
                GameTestSupport.fluidTank(
                        helper, TARGET, Direction.WEST, 4000, new StoredFluid(Fluids.WATER, 2000));
        ItemStack source = GameTestSupport.fluid(GameTestSupport.source(), Fluids.WATER, 1000);
        ItemStack before = source.copy();
        var dispenser = GameTestSupport.dispenser(helper, dispenserPos, Direction.EAST, source);

        GameTestSupport.triggerDispenser(helper, dispenserPos);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertSameStack(
                            before,
                            dispenser.getItem(0),
                            "Matching tank drain changed Source Bucket assignment");
                    assertTank(tank, Fluids.WATER, 1000);
                    helper.succeed();
                });
    }

    private static void assertTank(
            GameTestSupport.SidedFluidBlockEntity tank, Fluid fluid, int amount) {
        StoredFluid contents = tank.contents();
        GameTestSupport.check(
                contents.fluid() == fluid && contents.amount() == amount,
                "Expected tank to contain " + amount + " mB of " + fluid + ", got " + contents);
    }
}
