package com.github.crittscott.somebuckets.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

/** NeoForge GameTest wrappers for {@link CauldronScenarios}. */
public final class CauldronGameTests {
    private CauldronGameTests() {}

    /**
     * No in-game form: guards that both Big Bucket tiers are registered in the empty, water, lava
     * and powder-snow cauldron interaction maps, so a click on any vanilla cauldron reaches the
     * bucket.
     *
     * @param helper the GameTest helper
     */
    public static void both_big_bucket_tiers_are_registered(GameTestHelper helper) {
        CauldronScenarios.both_big_bucket_tiers_are_registered(helper);
    }

    /**
     * In game: right-click a full water cauldron with an empty Big Bucket; the bucket holds one
     * unit of water and the cauldron is empty.
     *
     * @param helper the GameTest helper
     */
    public static void full_water_cauldron_fills_empty_big_bucket(GameTestHelper helper) {
        CauldronScenarios.full_water_cauldron_fills_empty_big_bucket(helper);
    }

    /**
     * In game: right-click a full water cauldron with a Big Bucket holding one unit of water; the
     * bucket takes the water (two units) instead of pouring, and the cauldron is empty.
     *
     * @param helper the GameTest helper
     */
    public static void partial_big_bucket_takes_from_full_water_cauldron_first(
            GameTestHelper helper) {
        CauldronScenarios.partial_big_bucket_takes_from_full_water_cauldron_first(helper);
    }

    /**
     * In game: right-click a two-thirds full water cauldron with an empty Big Bucket; nothing
     * happens.
     *
     * @param helper the GameTest helper
     */
    public static void partial_water_cauldron_is_not_collected(GameTestHelper helper) {
        CauldronScenarios.partial_water_cauldron_is_not_collected(helper);
    }

    /**
     * See {@link CauldronScenarios#big_bucket_use_on_partial_water_cauldron_places_nothing}.
     *
     * @param helper the GameTest helper
     */
    public static void big_bucket_use_on_partial_water_cauldron_places_nothing(
            GameTestHelper helper) {
        CauldronScenarios.big_bucket_use_on_partial_water_cauldron_places_nothing(helper);
    }

    /**
     * See {@link CauldronScenarios#sneaking_big_bucket_use_on_partial_water_cauldron_places_above}.
     *
     * @param helper the GameTest helper
     */
    public static void sneaking_big_bucket_use_on_partial_water_cauldron_places_above(
            GameTestHelper helper) {
        CauldronScenarios.sneaking_big_bucket_use_on_partial_water_cauldron_places_above(helper);
    }

    /**
     * See {@link CauldronScenarios#powder_big_bucket_on_water_cauldron_places_nothing}.
     *
     * @param helper the GameTest helper
     */
    public static void powder_big_bucket_on_water_cauldron_places_nothing(GameTestHelper helper) {
        CauldronScenarios.powder_big_bucket_on_water_cauldron_places_nothing(helper);
    }

    /**
     * See {@link CauldronScenarios#big_bucket_fills_empty_water_cauldron_and_consumes_one_unit}.
     *
     * @param helper the GameTest helper
     */
    public static void big_bucket_fills_empty_water_cauldron_and_consumes_one_unit(
            GameTestHelper helper) {
        CauldronScenarios.big_bucket_fills_empty_water_cauldron_and_consumes_one_unit(helper);
    }

    /**
     * See {@link CauldronScenarios#lava_cauldron_round_trip_normalizes_final_unit}.
     *
     * @param helper the GameTest helper
     */
    public static void lava_cauldron_round_trip_normalizes_final_unit(GameTestHelper helper) {
        CauldronScenarios.lava_cauldron_round_trip_normalizes_final_unit(helper);
    }

    /**
     * See {@link CauldronScenarios#powder_cauldron_round_trip_normalizes_final_unit}.
     *
     * @param helper the GameTest helper
     */
    public static void powder_cauldron_round_trip_normalizes_final_unit(GameTestHelper helper) {
        CauldronScenarios.powder_cauldron_round_trip_normalizes_final_unit(helper);
    }

    /**
     * See {@link CauldronScenarios#milk_does_not_fill_empty_cauldron}.
     *
     * @param helper the GameTest helper
     */
    public static void milk_does_not_fill_empty_cauldron(GameTestHelper helper) {
        CauldronScenarios.milk_does_not_fill_empty_cauldron(helper);
    }

    /**
     * See {@link CauldronScenarios#player_big_bucket_cauldron_round_trip_has_vanilla_accounting}.
     *
     * @param helper the GameTest helper
     */
    public static void player_big_bucket_cauldron_round_trip_has_vanilla_accounting(
            GameTestHelper helper) {
        CauldronScenarios.player_big_bucket_cauldron_round_trip_has_vanilla_accounting(helper);
    }

    /**
     * See {@link CauldronScenarios#player_source_cauldron_round_trip_assigns_and_remains_infinite}.
     *
     * @param helper the GameTest helper
     */
    public static void player_source_cauldron_round_trip_assigns_and_remains_infinite(
            GameTestHelper helper) {
        CauldronScenarios.player_source_cauldron_round_trip_assigns_and_remains_infinite(helper);
    }
}
