package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Forge GameTests for cauldron interaction behavior. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class CauldronGameTests {
    /**
     * Runs {@link CauldronScenarios#both_big_bucket_tiers_are_registered(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void both_big_bucket_tiers_are_registered(GameTestHelper helper) {
        CauldronScenarios.both_big_bucket_tiers_are_registered(helper);
    }

    /**
     * Runs {@link CauldronScenarios#full_water_cauldron_fills_empty_big_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void full_water_cauldron_fills_empty_big_bucket(GameTestHelper helper) {
        CauldronScenarios.full_water_cauldron_fills_empty_big_bucket(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#partial_big_bucket_takes_from_full_water_cauldron_first(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void partial_big_bucket_takes_from_full_water_cauldron_first(
            GameTestHelper helper) {
        CauldronScenarios.partial_big_bucket_takes_from_full_water_cauldron_first(helper);
    }

    /**
     * Runs {@link CauldronScenarios#partial_water_cauldron_is_not_collected(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void partial_water_cauldron_is_not_collected(GameTestHelper helper) {
        CauldronScenarios.partial_water_cauldron_is_not_collected(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#big_bucket_fills_empty_water_cauldron_and_consumes_one_unit(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_fills_empty_water_cauldron_and_consumes_one_unit(
            GameTestHelper helper) {
        CauldronScenarios.big_bucket_fills_empty_water_cauldron_and_consumes_one_unit(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#lava_cauldron_round_trip_normalizes_final_unit(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void lava_cauldron_round_trip_normalizes_final_unit(GameTestHelper helper) {
        CauldronScenarios.lava_cauldron_round_trip_normalizes_final_unit(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#powder_cauldron_round_trip_normalizes_final_unit(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void powder_cauldron_round_trip_normalizes_final_unit(GameTestHelper helper) {
        CauldronScenarios.powder_cauldron_round_trip_normalizes_final_unit(helper);
    }

    /**
     * Runs {@link CauldronScenarios#milk_does_not_fill_empty_cauldron(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void milk_does_not_fill_empty_cauldron(GameTestHelper helper) {
        CauldronScenarios.milk_does_not_fill_empty_cauldron(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#big_bucket_use_on_partial_water_cauldron_places_nothing(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_use_on_partial_water_cauldron_places_nothing(
            GameTestHelper helper) {
        CauldronScenarios.big_bucket_use_on_partial_water_cauldron_places_nothing(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#sneaking_big_bucket_use_on_partial_water_cauldron_pours_beside_it(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void sneaking_big_bucket_use_on_partial_water_cauldron_pours_beside_it(
            GameTestHelper helper) {
        CauldronScenarios.sneaking_big_bucket_use_on_partial_water_cauldron_pours_beside_it(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#powder_big_bucket_use_on_water_cauldron_places_nothing(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void powder_big_bucket_use_on_water_cauldron_places_nothing(
            GameTestHelper helper) {
        CauldronScenarios.powder_big_bucket_use_on_water_cauldron_places_nothing(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#player_big_bucket_cauldron_round_trip_has_vanilla_accounting(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void player_big_bucket_cauldron_round_trip_has_vanilla_accounting(
            GameTestHelper helper) {
        CauldronScenarios.player_big_bucket_cauldron_round_trip_has_vanilla_accounting(helper);
    }

    /**
     * Runs {@link
     * CauldronScenarios#player_source_cauldron_round_trip_assigns_and_remains_infinite(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void player_source_cauldron_round_trip_assigns_and_remains_infinite(
            GameTestHelper helper) {
        CauldronScenarios.player_source_cauldron_round_trip_assigns_and_remains_infinite(helper);
    }
}
