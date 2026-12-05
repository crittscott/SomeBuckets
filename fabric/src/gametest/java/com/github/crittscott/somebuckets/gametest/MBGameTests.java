package com.github.crittscott.somebuckets.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Fabric GameTest wrappers for {@link MBScenarios}. */
public final class MBGameTests {
    /** Creates the GameTest holder. */
    public MBGameTests() {}

    /**
     * See {@link MBScenarios#eligible_mob_capture_stores_snapshot_and_discards_entity}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void eligible_mob_capture_stores_snapshot_and_discards_entity(GameTestHelper helper) {
        MBScenarios.eligible_mob_capture_stores_snapshot_and_discards_entity(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_capture_uses_native_water_pickup_observability}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void aquatic_capture_uses_native_water_pickup_observability(GameTestHelper helper) {
        MBScenarios.aquatic_capture_uses_native_water_pickup_observability(helper);
    }

    /**
     * See {@link MBScenarios#player_capture_fires_filled_bucket_criterion_but_automation_does_not}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void player_capture_fires_filled_bucket_criterion_but_automation_does_not(
            GameTestHelper helper) {
        MBScenarios.player_capture_fires_filled_bucket_criterion_but_automation_does_not(helper);
    }

    /**
     * See {@link MBScenarios#blacklisted_boss_is_not_capturable}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void blacklisted_boss_is_not_capturable(GameTestHelper helper) {
        MBScenarios.blacklisted_boss_is_not_capturable(helper);
    }

    /**
     * See {@link MBScenarios#passenger_and_vehicle_are_not_capturable}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void passenger_and_vehicle_are_not_capturable(GameTestHelper helper) {
        MBScenarios.passenger_and_vehicle_are_not_capturable(helper);
    }

    /**
     * See {@link MBScenarios#mob_bucket_refuses_leashed_mob}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void mob_bucket_refuses_leashed_mob(GameTestHelper helper) {
        MBScenarios.mob_bucket_refuses_leashed_mob(helper);
    }

    /**
     * See {@link MBScenarios#bucket_accepts_eight_same_type_and_rejects_ninth}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void bucket_accepts_eight_same_type_and_rejects_ninth(GameTestHelper helper) {
        MBScenarios.bucket_accepts_eight_same_type_and_rejects_ninth(helper);
    }

    /**
     * See {@link MBScenarios#bucket_rejects_different_entity_type}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void bucket_rejects_different_entity_type(GameTestHelper helper) {
        MBScenarios.bucket_rejects_different_entity_type(helper);
    }

    /**
     * See {@link MBScenarios#release_restores_state_and_uuid_and_normalizes}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void release_restores_state_and_uuid_and_normalizes(GameTestHelper helper) {
        MBScenarios.release_restores_state_and_uuid_and_normalizes(helper);
    }

    /**
     * See {@link MBScenarios#player_release_stat_is_awarded_only_after_success}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void player_release_stat_is_awarded_only_after_success(GameTestHelper helper) {
        MBScenarios.player_release_stat_is_awarded_only_after_success(helper);
    }

    /**
     * See {@link MBScenarios#release_replaces_uuid_that_is_already_in_use}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void release_replaces_uuid_that_is_already_in_use(GameTestHelper helper) {
        MBScenarios.release_replaces_uuid_that_is_already_in_use(helper);
    }

    /**
     * See {@link MBScenarios#failed_collision_preserves_snapshot_and_fifo_order}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void failed_collision_preserves_snapshot_and_fifo_order(GameTestHelper helper) {
        MBScenarios.failed_collision_preserves_snapshot_and_fifo_order(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_release_creates_water}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void aquatic_release_creates_water(GameTestHelper helper) {
        MBScenarios.aquatic_release_creates_water(helper);
    }

    /**
     * See {@link MBScenarios#automation_aquatic_release_water_has_no_source_entity}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void automation_aquatic_release_water_has_no_source_entity(GameTestHelper helper) {
        MBScenarios.automation_aquatic_release_water_has_no_source_entity(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_collision_failure_precedes_water_placement}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void aquatic_collision_failure_precedes_water_placement(GameTestHelper helper) {
        MBScenarios.aquatic_collision_failure_precedes_water_placement(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_release_waterlogs_native_liquid_container}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void aquatic_release_waterlogs_native_liquid_container(GameTestHelper helper) {
        MBScenarios.aquatic_release_waterlogs_native_liquid_container(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_release_into_existing_water_emits_no_fluid_event}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void aquatic_release_into_existing_water_emits_no_fluid_event(GameTestHelper helper) {
        MBScenarios.aquatic_release_into_existing_water_emits_no_fluid_event(helper);
    }

    /**
     * See {@link MBScenarios#stacked_empty_capture_moves_one_filled_bucket_to_inventory}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void stacked_empty_capture_moves_one_filled_bucket_to_inventory(GameTestHelper helper) {
        MBScenarios.stacked_empty_capture_moves_one_filled_bucket_to_inventory(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_capture_fails_when_water_pickup_is_refused}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void aquatic_capture_fails_when_water_pickup_is_refused(GameTestHelper helper) {
        MBScenarios.aquatic_capture_fails_when_water_pickup_is_refused(helper);
    }

    /**
     * See {@link MBScenarios#release_with_unresolved_entity_type_keeps_entry}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void release_with_unresolved_entity_type_keeps_entry(GameTestHelper helper) {
        MBScenarios.release_with_unresolved_entity_type_keeps_entry(helper);
    }

    /**
     * See {@link MBScenarios#release_of_blacklisted_stored_type_is_refused}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void release_of_blacklisted_stored_type_is_refused(GameTestHelper helper) {
        MBScenarios.release_of_blacklisted_stored_type_is_refused(helper);
    }

    /**
     * See {@link MBScenarios#players_and_non_mob_entities_are_not_capturable}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void players_and_non_mob_entities_are_not_capturable(GameTestHelper helper) {
        MBScenarios.players_and_non_mob_entities_are_not_capturable(helper);
    }

    /**
     * See {@link MBScenarios#sulfur_cube_round_trips_on_dry_land_with_absorbed_block}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(
            structure = GameTestSupport.TEMPLATE,
            maxTicks = GameTestSupport.WORLD_TIMEOUT,
            skyAccess = true)
    public void sulfur_cube_round_trips_on_dry_land_with_absorbed_block(GameTestHelper helper) {
        MBScenarios.sulfur_cube_round_trips_on_dry_land_with_absorbed_block(helper);
    }

    /**
     * See {@link MBScenarios#primed_sulfur_cube_refuses_player_and_dispenser_capture}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(
            structure = GameTestSupport.TEMPLATE,
            maxTicks = GameTestSupport.WORLD_TIMEOUT,
            skyAccess = true)
    public void primed_sulfur_cube_refuses_player_and_dispenser_capture(GameTestHelper helper) {
        MBScenarios.primed_sulfur_cube_refuses_player_and_dispenser_capture(helper);
    }

    /**
     * See {@link MBScenarios#happy_ghast_survives_bucket_persistence_and_release}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(
            structure = GameTestSupport.TEMPLATE,
            maxTicks = GameTestSupport.WORLD_TIMEOUT,
            skyAccess = true)
    public void happy_ghast_survives_bucket_persistence_and_release(GameTestHelper helper) {
        MBScenarios.happy_ghast_survives_bucket_persistence_and_release(helper);
    }

    /**
     * See {@link MBScenarios#ridden_happy_ghast_capture_preserves_ghast_rider_and_bucket}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(
            structure = GameTestSupport.TEMPLATE,
            maxTicks = GameTestSupport.WORLD_TIMEOUT,
            skyAccess = true)
    public void ridden_happy_ghast_capture_preserves_ghast_rider_and_bucket(GameTestHelper helper) {
        MBScenarios.ridden_happy_ghast_capture_preserves_ghast_rider_and_bucket(helper);
    }

    /**
     * See {@link MBScenarios#entity_load_error_preserves_snapshot_and_destination}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void entity_load_error_preserves_snapshot_and_destination(GameTestHelper helper) {
        MBScenarios.entity_load_error_preserves_snapshot_and_destination(helper);
    }

    /**
     * See {@link MBScenarios#mob_bucket_palette_preserves_visible_colors_and_opacity}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void mob_bucket_palette_preserves_visible_colors_and_opacity(GameTestHelper helper) {
        MBScenarios.mob_bucket_palette_preserves_visible_colors_and_opacity(helper);
    }

    /**
     * See {@link MBScenarios#mob_bucket_palette_accepts_neutrals_and_rejects_empty_images}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void mob_bucket_palette_accepts_neutrals_and_rejects_empty_images(
            GameTestHelper helper) {
        MBScenarios.mob_bucket_palette_accepts_neutrals_and_rejects_empty_images(helper);
    }

    /**
     * See {@link MBScenarios#released_zombie_does_not_despawn}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void released_zombie_does_not_despawn(GameTestHelper helper) {
        MBScenarios.released_zombie_does_not_despawn(helper);
    }

    /**
     * See {@link MBScenarios#oversized_mob_is_not_captured}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void oversized_mob_is_not_captured(GameTestHelper helper) {
        MBScenarios.oversized_mob_is_not_captured(helper);
    }

    /**
     * See {@link MBScenarios#lightly_loaded_mob_is_captured}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void lightly_loaded_mob_is_captured(GameTestHelper helper) {
        MBScenarios.lightly_loaded_mob_is_captured(helper);
    }

    /**
     * See {@link MBScenarios#villager_capture_precedes_trading}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void villager_capture_precedes_trading(GameTestHelper helper) {
        MBScenarios.villager_capture_precedes_trading(helper);
    }

    /**
     * See {@link MBScenarios#owned_pet_capture_precedes_sitting}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void owned_pet_capture_precedes_sitting(GameTestHelper helper) {
        MBScenarios.owned_pet_capture_precedes_sitting(helper);
    }

    /**
     * See {@link MBScenarios#spectator_mob_bucket_does_not_capture}.
     *
     * @param helper the GameTest harness
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void spectator_mob_bucket_does_not_capture(GameTestHelper helper) {
        MBScenarios.spectator_mob_bucket_does_not_capture(helper);
    }
}
