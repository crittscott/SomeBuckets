package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Forge GameTests for Mob Bucket behavior. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class MBGameTests {
    private MBGameTests() {}

    /**
     * Runs {@link
     * MBScenarios#eligible_mob_capture_stores_snapshot_and_discards_entity(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void eligible_mob_capture_stores_snapshot_and_discards_entity(
            GameTestHelper helper) {
        MBScenarios.eligible_mob_capture_stores_snapshot_and_discards_entity(helper);
    }

    /**
     * Runs {@link
     * MBScenarios#aquatic_capture_uses_native_water_pickup_observability(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_capture_uses_native_water_pickup_observability(
            GameTestHelper helper) {
        MBScenarios.aquatic_capture_uses_native_water_pickup_observability(helper);
    }

    /**
     * Runs {@link
     * MBScenarios#player_capture_fires_filled_bucket_criterion_but_automation_does_not(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void player_capture_fires_filled_bucket_criterion_but_automation_does_not(
            GameTestHelper helper) {
        MBScenarios.player_capture_fires_filled_bucket_criterion_but_automation_does_not(helper);
    }

    /**
     * Runs {@link MBScenarios#villager_capture_precedes_trading(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void villager_capture_precedes_trading(GameTestHelper helper) {
        MBScenarios.villager_capture_precedes_trading(helper);
    }

    /**
     * Runs {@link MBScenarios#spectator_mob_bucket_does_not_capture(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void spectator_mob_bucket_does_not_capture(GameTestHelper helper) {
        MBScenarios.spectator_mob_bucket_does_not_capture(helper);
    }

    /**
     * Runs {@link MBScenarios#tagged_boss_is_not_capturable(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void tagged_boss_is_not_capturable(GameTestHelper helper) {
        MBScenarios.tagged_boss_is_not_capturable(helper);
    }

    /**
     * Runs {@link MBScenarios#passenger_and_vehicle_are_not_capturable(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void passenger_and_vehicle_are_not_capturable(GameTestHelper helper) {
        MBScenarios.passenger_and_vehicle_are_not_capturable(helper);
    }

    /**
     * Runs {@link MBScenarios#bucket_accepts_eight_same_type_and_rejects_ninth(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void bucket_accepts_eight_same_type_and_rejects_ninth(GameTestHelper helper) {
        MBScenarios.bucket_accepts_eight_same_type_and_rejects_ninth(helper);
    }

    /**
     * Runs {@link MBScenarios#bucket_rejects_different_entity_type(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void bucket_rejects_different_entity_type(GameTestHelper helper) {
        MBScenarios.bucket_rejects_different_entity_type(helper);
    }

    /**
     * Runs {@link MBScenarios#release_restores_state_and_uuid_and_normalizes(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void release_restores_state_and_uuid_and_normalizes(GameTestHelper helper) {
        MBScenarios.release_restores_state_and_uuid_and_normalizes(helper);
    }

    /**
     * Runs {@link MBScenarios#player_release_stat_is_awarded_only_after_success(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void player_release_stat_is_awarded_only_after_success(GameTestHelper helper) {
        MBScenarios.player_release_stat_is_awarded_only_after_success(helper);
    }

    /**
     * Runs {@link MBScenarios#blocked_player_release_reports_no_room(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void blocked_player_release_reports_no_room(GameTestHelper helper) {
        MBScenarios.blocked_player_release_reports_no_room(helper);
    }

    /**
     * Runs {@link MBScenarios#release_replaces_uuid_that_is_already_in_use(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void release_replaces_uuid_that_is_already_in_use(GameTestHelper helper) {
        MBScenarios.release_replaces_uuid_that_is_already_in_use(helper);
    }

    /**
     * Runs {@link MBScenarios#failed_collision_preserves_snapshot_and_fifo_order(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void failed_collision_preserves_snapshot_and_fifo_order(GameTestHelper helper) {
        MBScenarios.failed_collision_preserves_snapshot_and_fifo_order(helper);
    }

    /**
     * Runs {@link MBScenarios#aquatic_release_creates_water(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_release_creates_water(GameTestHelper helper) {
        MBScenarios.aquatic_release_creates_water(helper);
    }

    /**
     * Runs {@link MBScenarios#aquatic_collision_failure_precedes_water_placement(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void aquatic_collision_failure_precedes_water_placement(GameTestHelper helper) {
        MBScenarios.aquatic_collision_failure_precedes_water_placement(helper);
    }

    /**
     * Runs {@link MBScenarios#aquatic_release_waterlogs_native_liquid_container(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_release_waterlogs_native_liquid_container(GameTestHelper helper) {
        MBScenarios.aquatic_release_waterlogs_native_liquid_container(helper);
    }

    /**
     * Runs {@link
     * MBScenarios#aquatic_release_into_existing_water_emits_no_fluid_event(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_release_into_existing_water_emits_no_fluid_event(
            GameTestHelper helper) {
        MBScenarios.aquatic_release_into_existing_water_emits_no_fluid_event(helper);
    }

    /**
     * Runs {@link MBScenarios#aquatic_release_activates_sculk_sensor(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_release_activates_sculk_sensor(GameTestHelper helper) {
        MBScenarios.aquatic_release_activates_sculk_sensor(helper);
    }

    /**
     * Runs {@link MBScenarios#land_release_activates_sculk_sensor(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void land_release_activates_sculk_sensor(GameTestHelper helper) {
        MBScenarios.land_release_activates_sculk_sensor(helper);
    }

    /**
     * Runs {@link MBScenarios#vanilla_mob_bucket_empties_into_mob_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void vanilla_mob_bucket_empties_into_mob_bucket(GameTestHelper helper) {
        MBScenarios.vanilla_mob_bucket_empties_into_mob_bucket(helper);
    }

    /**
     * Runs {@link MBScenarios#released_non_bucketable_mob_does_not_despawn(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void released_non_bucketable_mob_does_not_despawn(GameTestHelper helper) {
        MBScenarios.released_non_bucketable_mob_does_not_despawn(helper);
    }

    /**
     * Runs {@link MBScenarios#oversized_mob_is_not_captured(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void oversized_mob_is_not_captured(GameTestHelper helper) {
        MBScenarios.oversized_mob_is_not_captured(helper);
    }

    /**
     * Runs {@link MBScenarios#lightly_loaded_chested_donkey_is_captured(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void lightly_loaded_chested_donkey_is_captured(GameTestHelper helper) {
        MBScenarios.lightly_loaded_chested_donkey_is_captured(helper);
    }

    /**
     * Runs {@link
     * MBScenarios#tropical_fish_bucket_variant_survives_intake_and_release(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void tropical_fish_bucket_variant_survives_intake_and_release(
            GameTestHelper helper) {
        MBScenarios.tropical_fish_bucket_variant_survives_intake_and_release(helper);
    }

    /**
     * Runs {@link MBScenarios#mob_bucket_fills_water_bucket_with_oldest_mob(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void mob_bucket_fills_water_bucket_with_oldest_mob(GameTestHelper helper) {
        MBScenarios.mob_bucket_fills_water_bucket_with_oldest_mob(helper);
    }

    /**
     * Runs {@link MBScenarios#mob_bucket_gives_oldest_mob_to_other_mob_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void mob_bucket_gives_oldest_mob_to_other_mob_bucket(GameTestHelper helper) {
        MBScenarios.mob_bucket_gives_oldest_mob_to_other_mob_bucket(helper);
    }

    /**
     * Runs {@link MBScenarios#empty_mob_bucket_takes_mob_from_other_mob_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_mob_bucket_takes_mob_from_other_mob_bucket(GameTestHelper helper) {
        MBScenarios.empty_mob_bucket_takes_mob_from_other_mob_bucket(helper);
    }

    /**
     * Runs {@link
     * MBScenarios#mob_bucket_gives_into_one_of_stacked_empty_mob_buckets(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void mob_bucket_gives_into_one_of_stacked_empty_mob_buckets(
            GameTestHelper helper) {
        MBScenarios.mob_bucket_gives_into_one_of_stacked_empty_mob_buckets(helper);
    }

    /**
     * Runs {@link MBScenarios#mob_bucket_held_exchange_refuses_incompatible_pairs(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void mob_bucket_held_exchange_refuses_incompatible_pairs(GameTestHelper helper) {
        MBScenarios.mob_bucket_held_exchange_refuses_incompatible_pairs(helper);
    }

    /**
     * Runs {@link MBScenarios#leashed_mob_is_not_capturable(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void leashed_mob_is_not_capturable(GameTestHelper helper) {
        MBScenarios.leashed_mob_is_not_capturable(helper);
    }

    /**
     * Runs {@link MBScenarios#owned_mob_is_capturable_only_by_its_owner(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void owned_mob_is_capturable_only_by_its_owner(GameTestHelper helper) {
        MBScenarios.owned_mob_is_capturable_only_by_its_owner(helper);
    }

    /**
     * Runs {@link MBScenarios#stack_of_empty_mob_buckets_fills_one(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stack_of_empty_mob_buckets_fills_one(GameTestHelper helper) {
        MBScenarios.stack_of_empty_mob_buckets_fills_one(helper);
    }
}
