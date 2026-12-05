package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** NeoForge GameTest wrappers for {@link MBScenarios}. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class MBGameTests {
    private MBGameTests() {}

    /**
     * See {@link MBScenarios#eligible_mob_capture_stores_snapshot_and_discards_entity}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void eligible_mob_capture_stores_snapshot_and_discards_entity(
            GameTestHelper helper) {
        MBScenarios.eligible_mob_capture_stores_snapshot_and_discards_entity(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_capture_uses_native_water_pickup_observability}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_capture_uses_native_water_pickup_observability(
            GameTestHelper helper) {
        MBScenarios.aquatic_capture_uses_native_water_pickup_observability(helper);
    }

    /**
     * See {@link MBScenarios#player_capture_fires_filled_bucket_criterion_but_automation_does_not}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void player_capture_fires_filled_bucket_criterion_but_automation_does_not(
            GameTestHelper helper) {
        MBScenarios.player_capture_fires_filled_bucket_criterion_but_automation_does_not(helper);
    }

    /**
     * See {@link MBScenarios#blacklisted_boss_is_not_capturable}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void blacklisted_boss_is_not_capturable(GameTestHelper helper) {
        MBScenarios.blacklisted_boss_is_not_capturable(helper);
    }

    /**
     * See {@link MBScenarios#passenger_and_vehicle_are_not_capturable}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void passenger_and_vehicle_are_not_capturable(GameTestHelper helper) {
        MBScenarios.passenger_and_vehicle_are_not_capturable(helper);
    }

    /**
     * See {@link MBScenarios#mob_bucket_refuses_leashed_mob}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void mob_bucket_refuses_leashed_mob(GameTestHelper helper) {
        MBScenarios.mob_bucket_refuses_leashed_mob(helper);
    }

    /**
     * See {@link MBScenarios#bucket_accepts_eight_same_type_and_rejects_ninth}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void bucket_accepts_eight_same_type_and_rejects_ninth(GameTestHelper helper) {
        MBScenarios.bucket_accepts_eight_same_type_and_rejects_ninth(helper);
    }

    /**
     * See {@link MBScenarios#bucket_rejects_different_entity_type}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void bucket_rejects_different_entity_type(GameTestHelper helper) {
        MBScenarios.bucket_rejects_different_entity_type(helper);
    }

    /**
     * See {@link MBScenarios#release_restores_state_and_uuid_and_normalizes}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void release_restores_state_and_uuid_and_normalizes(GameTestHelper helper) {
        MBScenarios.release_restores_state_and_uuid_and_normalizes(helper);
    }

    /**
     * See {@link MBScenarios#player_release_stat_is_awarded_only_after_success}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void player_release_stat_is_awarded_only_after_success(GameTestHelper helper) {
        MBScenarios.player_release_stat_is_awarded_only_after_success(helper);
    }

    /**
     * See {@link MBScenarios#release_replaces_uuid_that_is_already_in_use}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void release_replaces_uuid_that_is_already_in_use(GameTestHelper helper) {
        MBScenarios.release_replaces_uuid_that_is_already_in_use(helper);
    }

    /**
     * See {@link MBScenarios#failed_collision_preserves_snapshot_and_fifo_order}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void failed_collision_preserves_snapshot_and_fifo_order(GameTestHelper helper) {
        MBScenarios.failed_collision_preserves_snapshot_and_fifo_order(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_release_creates_water}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_release_creates_water(GameTestHelper helper) {
        MBScenarios.aquatic_release_creates_water(helper);
    }

    /**
     * See {@link MBScenarios#automation_aquatic_release_water_has_no_source_entity}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void automation_aquatic_release_water_has_no_source_entity(
            GameTestHelper helper) {
        MBScenarios.automation_aquatic_release_water_has_no_source_entity(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_collision_failure_precedes_water_placement}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void aquatic_collision_failure_precedes_water_placement(GameTestHelper helper) {
        MBScenarios.aquatic_collision_failure_precedes_water_placement(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_release_waterlogs_native_liquid_container}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_release_waterlogs_native_liquid_container(GameTestHelper helper) {
        MBScenarios.aquatic_release_waterlogs_native_liquid_container(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_release_into_existing_water_emits_no_fluid_event}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void aquatic_release_into_existing_water_emits_no_fluid_event(
            GameTestHelper helper) {
        MBScenarios.aquatic_release_into_existing_water_emits_no_fluid_event(helper);
    }

    /**
     * See {@link MBScenarios#stacked_empty_capture_moves_one_filled_bucket_to_inventory}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stacked_empty_capture_moves_one_filled_bucket_to_inventory(
            GameTestHelper helper) {
        MBScenarios.stacked_empty_capture_moves_one_filled_bucket_to_inventory(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_capture_fails_when_water_pickup_is_refused}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void aquatic_capture_fails_when_water_pickup_is_refused(GameTestHelper helper) {
        MBScenarios.aquatic_capture_fails_when_water_pickup_is_refused(helper);
    }

    /**
     * See {@link MBScenarios#release_with_unresolved_entity_type_keeps_entry}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void release_with_unresolved_entity_type_keeps_entry(GameTestHelper helper) {
        MBScenarios.release_with_unresolved_entity_type_keeps_entry(helper);
    }

    /**
     * See {@link MBScenarios#release_of_blacklisted_stored_type_is_refused}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void release_of_blacklisted_stored_type_is_refused(GameTestHelper helper) {
        MBScenarios.release_of_blacklisted_stored_type_is_refused(helper);
    }

    /**
     * See {@link MBScenarios#players_and_non_mob_entities_are_not_capturable}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void players_and_non_mob_entities_are_not_capturable(GameTestHelper helper) {
        MBScenarios.players_and_non_mob_entities_are_not_capturable(helper);
    }

    /**
     * See {@link MBScenarios#released_zombie_does_not_despawn}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void released_zombie_does_not_despawn(GameTestHelper helper) {
        MBScenarios.released_zombie_does_not_despawn(helper);
    }

    /**
     * See {@link MBScenarios#oversized_mob_is_not_captured}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void oversized_mob_is_not_captured(GameTestHelper helper) {
        MBScenarios.oversized_mob_is_not_captured(helper);
    }

    /**
     * See {@link MBScenarios#lightly_loaded_mob_is_captured}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void lightly_loaded_mob_is_captured(GameTestHelper helper) {
        MBScenarios.lightly_loaded_mob_is_captured(helper);
    }

    /**
     * See {@link MBScenarios#villager_capture_precedes_trading}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void villager_capture_precedes_trading(GameTestHelper helper) {
        MBScenarios.villager_capture_precedes_trading(helper);
    }

    /**
     * See {@link MBScenarios#owned_pet_capture_precedes_sitting}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void owned_pet_capture_precedes_sitting(GameTestHelper helper) {
        MBScenarios.owned_pet_capture_precedes_sitting(helper);
    }

    /**
     * See {@link MBScenarios#spectator_mob_bucket_does_not_capture}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void spectator_mob_bucket_does_not_capture(GameTestHelper helper) {
        MBScenarios.spectator_mob_bucket_does_not_capture(helper);
    }
}
