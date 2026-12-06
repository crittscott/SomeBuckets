package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Forge GameTests for dispenser automation behavior. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class AutomationGameTests {
    private AutomationGameTests() {}

    /**
     * Runs {@link AutomationScenarios#dispenser_big_bucket_collects_world_source(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_big_bucket_collects_world_source(GameTestHelper helper) {
        AutomationScenarios.dispenser_big_bucket_collects_world_source(helper);
    }

    /**
     * Runs {@link AutomationScenarios#dispenser_huge_bucket_collects_world_source(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_huge_bucket_collects_world_source(GameTestHelper helper) {
        AutomationScenarios.dispenser_huge_bucket_collects_world_source(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_big_bucket_places_world_fluid_and_consumes_unit(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_big_bucket_places_world_fluid_and_consumes_unit(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_big_bucket_places_world_fluid_and_consumes_unit(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_fluid_does_not_fall_through_solid_front_block(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_fluid_does_not_fall_through_solid_front_block(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_fluid_does_not_fall_through_solid_front_block(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_powder_does_not_fall_through_solid_front_block(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_powder_does_not_fall_through_solid_front_block(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_powder_does_not_fall_through_solid_front_block(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_source_does_not_fall_through_solid_front_block(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_source_does_not_fall_through_solid_front_block(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_source_does_not_fall_through_solid_front_block(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_big_bucket_round_trips_powder_snow(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_big_bucket_round_trips_powder_snow(GameTestHelper helper) {
        AutomationScenarios.dispenser_big_bucket_round_trips_powder_snow(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_big_bucket_round_trips_full_cauldron(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_big_bucket_round_trips_full_cauldron(GameTestHelper helper) {
        AutomationScenarios.dispenser_big_bucket_round_trips_full_cauldron(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_source_round_trips_cauldron_without_consumption(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_source_round_trips_cauldron_without_consumption(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_source_round_trips_cauldron_without_consumption(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_collects_and_refills_powder_cauldron(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_collects_and_refills_powder_cauldron(GameTestHelper helper) {
        AutomationScenarios.dispenser_collects_and_refills_powder_cauldron(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_source_places_repeatedly_without_consumption(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_source_places_repeatedly_without_consumption(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_source_places_repeatedly_without_consumption(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_assigned_source_takes_matching_world_source(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_assigned_source_takes_matching_world_source(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_assigned_source_takes_matching_world_source(helper);
    }

    /**
     * Runs {@link AutomationScenarios#dispenser_empty_source_milks_adult_cow(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_empty_source_milks_adult_cow(GameTestHelper helper) {
        AutomationScenarios.dispenser_empty_source_milks_adult_cow(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_empty_mob_bucket_captures_one_entity(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_empty_mob_bucket_captures_one_entity(GameTestHelper helper) {
        AutomationScenarios.dispenser_empty_mob_bucket_captures_one_entity(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_nonempty_mob_bucket_captures_matching_entity(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_nonempty_mob_bucket_captures_matching_entity(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_nonempty_mob_bucket_captures_matching_entity(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_full_mob_bucket_does_nothing_when_matching_mob_occupies_front(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_full_mob_bucket_does_nothing_when_matching_mob_occupies_front(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_full_mob_bucket_does_nothing_when_matching_mob_occupies_front(
                helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_nonempty_mob_bucket_releases_entity(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_nonempty_mob_bucket_releases_entity(GameTestHelper helper) {
        AutomationScenarios.dispenser_nonempty_mob_bucket_releases_entity(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_mob_bucket_releases_aquatic_entity_with_water(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_mob_bucket_releases_aquatic_entity_with_water(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_mob_bucket_releases_aquatic_entity_with_water(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_mob_bucket_releases_second_aquatic_entity_after_front_is_cleared(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_mob_bucket_releases_second_aquatic_entity_after_front_is_cleared(
            GameTestHelper helper) {
        AutomationScenarios
                .dispenser_mob_bucket_releases_second_aquatic_entity_after_front_is_cleared(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_nonempty_mob_bucket_does_not_capture_another_entity(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_nonempty_mob_bucket_does_not_capture_another_entity(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_nonempty_mob_bucket_does_not_capture_another_entity(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_junk_bucket_absorbs_and_merges_front_items(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_junk_bucket_absorbs_and_merges_front_items(GameTestHelper helper) {
        AutomationScenarios.dispenser_junk_bucket_absorbs_and_merges_front_items(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_full_junk_bucket_does_not_eject_when_input_is_blocked(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_full_junk_bucket_does_not_eject_when_input_is_blocked(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_full_junk_bucket_does_not_eject_when_input_is_blocked(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_trash_bucket_replaces_one_front_item(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_trash_bucket_replaces_one_front_item(GameTestHelper helper) {
        AutomationScenarios.dispenser_trash_bucket_replaces_one_front_item(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_junk_bucket_feeds_one_adult_animal(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_junk_bucket_feeds_one_adult_animal(GameTestHelper helper) {
        AutomationScenarios.dispenser_junk_bucket_feeds_one_adult_animal(helper);
    }

    /**
     * Runs {@link AutomationScenarios#dispenser_feeding_precedes_item_collection(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_feeding_precedes_item_collection(GameTestHelper helper) {
        AutomationScenarios.dispenser_feeding_precedes_item_collection(helper);
    }

    /**
     * Runs {@link AutomationScenarios#dispenser_junk_bucket_grows_one_baby_animal(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_junk_bucket_grows_one_baby_animal(GameTestHelper helper) {
        AutomationScenarios.dispenser_junk_bucket_grows_one_baby_animal(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_animal_blocks_junk_bucket_output_when_it_cannot_be_fed(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_animal_blocks_junk_bucket_output_when_it_cannot_be_fed(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_animal_blocks_junk_bucket_output_when_it_cannot_be_fed(
                helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_protection_refusal_preserves_every_automation_path(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_protection_refusal_preserves_every_automation_path(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_protection_refusal_preserves_every_automation_path(helper);
    }

    /**
     * Runs {@link AutomationScenarios#dispenser_stack_of_empty_buckets_fills_one(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_stack_of_empty_buckets_fills_one(GameTestHelper helper) {
        AutomationScenarios.dispenser_stack_of_empty_buckets_fills_one(helper);
    }

    /**
     * Runs {@link
     * AutomationScenarios#dispenser_does_not_feed_untamed_tamable_animal(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_does_not_feed_untamed_tamable_animal(GameTestHelper helper) {
        AutomationScenarios.dispenser_does_not_feed_untamed_tamable_animal(helper);
    }

    /**
     * Runs {@link AutomationScenarios#dispenser_does_not_capture_owned_mob(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_does_not_capture_owned_mob(GameTestHelper helper) {
        AutomationScenarios.dispenser_does_not_capture_owned_mob(helper);
    }
}
