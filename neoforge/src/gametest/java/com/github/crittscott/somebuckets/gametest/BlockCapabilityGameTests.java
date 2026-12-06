package com.github.crittscott.somebuckets.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

/** NeoForge GameTest wrappers for {@link BlockCapabilityScenarios}. */
public final class BlockCapabilityGameTests {
    private BlockCapabilityGameTests() {}

    /**
     * In game: look down at the top of a modded tank (for example, any tank exposing NeoForge's
     * fluid-handler capability) holding two buckets of water and right-click it with an empty Big
     * Bucket; the bucket takes exactly one unit, the tank keeps one, and the Big Bucket use
     * statistic rises by one. The test also checks that one fluid-pickup game event is emitted at
     * the tank.
     *
     * @param helper the GameTest helper
     */
    public static void player_big_bucket_take_is_exact_observable_and_accounted(
            GameTestHelper helper) {
        BlockCapabilityScenarios.player_big_bucket_take_is_exact_observable_and_accounted(helper);
    }

    /**
     * No in-game form: calls the Source Bucket place transaction directly as unowned automation.
     * Guards that it fills an empty tank with one unit through its fluid handler, stays assigned,
     * and emits one fluid-place game event at the tank; the in-game dispenser form is {@code
     * dispenser_source_bucket_fills_sided_tank_without_consumption}.
     *
     * @param helper the GameTest helper
     */
    public static void source_bucket_place_uses_handler_infinity_and_automation_event(
            GameTestHelper helper) {
        BlockCapabilityScenarios.source_bucket_place_uses_handler_infinity_and_automation_event(
                helper);
    }

    /**
     * See {@link BlockCapabilityScenarios#block_capability_uses_contacted_side}.
     *
     * @param helper the GameTest helper
     */
    public static void block_capability_uses_contacted_side(GameTestHelper helper) {
        BlockCapabilityScenarios.block_capability_uses_contacted_side(helper);
    }

    /**
     * See {@link BlockCapabilityScenarios#partial_block_transactions_refuse_without_mutation}.
     *
     * @param helper the GameTest helper
     */
    public static void partial_block_transactions_refuse_without_mutation(GameTestHelper helper) {
        BlockCapabilityScenarios.partial_block_transactions_refuse_without_mutation(helper);
    }

    /**
     * See {@link BlockCapabilityScenarios#short_executed_block_transfers_move_what_actually_moved}.
     *
     * @param helper the GameTest helper
     */
    public static void short_executed_block_transfers_move_what_actually_moved(
            GameTestHelper helper) {
        BlockCapabilityScenarios.short_executed_block_transfers_move_what_actually_moved(helper);
    }

    /**
     * No in-game form: calls the Big Bucket take transaction directly as unowned automation while a
     * registered protection provider refuses block interaction at the tank, standing in for a claim
     * mod. Guards that the refusal leaves tank and bucket unchanged.
     *
     * @param helper the GameTest helper
     */
    public static void protection_denial_keeps_tank_and_bucket_atomic(GameTestHelper helper) {
        BlockCapabilityScenarios.protection_denial_keeps_tank_and_bucket_atomic(helper);
    }

    /**
     * In game: put a water Source Bucket in a dispenser facing a modded tank (for example, any tank
     * exposing NeoForge's fluid-handler capability) and pulse it; the tank gains one bucket of
     * water and the Source Bucket stays assigned to water.
     *
     * @param helper the GameTest helper
     */
    public static void dispenser_source_bucket_fills_sided_tank_without_consumption(
            GameTestHelper helper) {
        BlockCapabilityScenarios.dispenser_source_bucket_fills_sided_tank_without_consumption(
                helper);
    }

    /**
     * In game: put a water Source Bucket in a dispenser facing a modded tank (for example, any tank
     * exposing NeoForge's fluid-handler capability) holding two buckets of water and pulse it; the
     * tank loses one bucket and the Source Bucket stays assigned to water.
     *
     * @param helper the GameTest helper
     */
    public static void dispenser_assigned_source_bucket_drains_matching_sided_tank(
            GameTestHelper helper) {
        BlockCapabilityScenarios.dispenser_assigned_source_bucket_drains_matching_sided_tank(
                helper);
    }
}
