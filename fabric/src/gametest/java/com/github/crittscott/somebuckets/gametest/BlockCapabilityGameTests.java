package com.github.crittscott.somebuckets.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric fluid-storage block coverage, through a structure-block-backed tank fixture that exposes
 * {@code FluidStorage.SIDED} on one face, standing in for a modded tank.
 */
public final class BlockCapabilityGameTests {

    /** Creates a block capability game tests. */
    public BlockCapabilityGameTests() {}

    /**
     * In game: with a modded tank that exposes Fabric fluid storage on its top and holds two units
     * of water, and a sculk sensor nearby, right-click the tank's top with an empty Big Bucket; the
     * bucket takes exactly one unit, the tank keeps one, the sensor reacts to a fluid pickup, and
     * the bucket's "times used" statistic rises by one.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void player_big_bucket_take_is_exact_observable_and_accounted(GameTestHelper helper) {
        BlockCapabilityScenarios.player_big_bucket_take_is_exact_observable_and_accounted(helper);
    }

    /**
     * No in-game form: guards that an unowned automated Source Bucket placement into a
     * fluid-storage block (for example, any tank exposing Fabric's fluid storage) fills it with one
     * unit, keeps the Source Bucket assigned, and emits one fluid-place game event.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_bucket_place_uses_handler_infinity_and_automation_event(
            GameTestHelper helper) {
        BlockCapabilityScenarios.source_bucket_place_uses_handler_infinity_and_automation_event(
                helper);
    }

    /**
     * See {@link BlockCapabilityScenarios#block_capability_uses_contacted_side}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void block_capability_uses_contacted_side(GameTestHelper helper) {
        BlockCapabilityScenarios.block_capability_uses_contacted_side(helper);
    }

    /**
     * See {@link BlockCapabilityScenarios#partial_block_transactions_refuse_without_mutation}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void partial_block_transactions_refuse_without_mutation(GameTestHelper helper) {
        BlockCapabilityScenarios.partial_block_transactions_refuse_without_mutation(helper);
    }

    /**
     * See {@link BlockCapabilityScenarios#short_executed_block_transfers_move_what_actually_moved}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void short_executed_block_transfers_move_what_actually_moved(GameTestHelper helper) {
        BlockCapabilityScenarios.short_executed_block_transfers_move_what_actually_moved(helper);
    }

    /**
     * No in-game form: guards that a claim provider refusing interaction with a fluid-storage block
     * leaves both the block's contents and the Big Bucket unchanged.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void protection_denial_keeps_tank_and_bucket_atomic(GameTestHelper helper) {
        BlockCapabilityScenarios.protection_denial_keeps_tank_and_bucket_atomic(helper);
    }

    /**
     * In game: with a modded tank that exposes Fabric fluid storage on its west side, put a water
     * Source Bucket in a dispenser facing that side and power it; the tank gains one unit of water
     * and the Source Bucket stays in the dispenser, still assigned.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void dispenser_source_bucket_fills_sided_tank_without_consumption(
            GameTestHelper helper) {
        BlockCapabilityScenarios.dispenser_source_bucket_fills_sided_tank_without_consumption(
                helper);
    }

    /**
     * In game: with a modded tank holding two units of water and exposing Fabric fluid storage on
     * its west side, put a water Source Bucket in a dispenser facing that side and power it; the
     * tank drops to one unit and the Source Bucket is unchanged.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void dispenser_assigned_source_bucket_drains_matching_sided_tank(GameTestHelper helper) {
        BlockCapabilityScenarios.dispenser_assigned_source_bucket_drains_matching_sided_tank(
                helper);
    }
}
