package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Consumer;

/** Registers this loader's test functions for the test-instance data pack. */
final class GameTestFunctions {
    private GameTestFunctions() {}

    /**
     * Registers every test function on the given bus.
     *
     * @param bus the mod event bus group
     */
    static void register(BusGroup bus) {
        DeferredRegister<Consumer<GameTestHelper>> tests =
                DeferredRegister.create(Registries.TEST_FUNCTION, SomeBuckets.MODID);
        tests.register(
                "dispenser_big_bucket_collects_world_source",
                () -> AutomationGameTests::dispenser_big_bucket_collects_world_source);
        tests.register(
                "dispenser_big_bucket_places_world_fluid_and_consumes_unit",
                () ->
                        AutomationGameTests
                                ::dispenser_big_bucket_places_world_fluid_and_consumes_unit);
        tests.register(
                "dispensers_do_not_fall_through_solid_front_block",
                () -> AutomationGameTests::dispensers_do_not_fall_through_solid_front_block);
        tests.register(
                "dispenser_big_bucket_round_trips_powder_snow",
                () -> AutomationGameTests::dispenser_big_bucket_round_trips_powder_snow);
        tests.register(
                "dispenser_big_bucket_round_trips_full_cauldron",
                () -> AutomationGameTests::dispenser_big_bucket_round_trips_full_cauldron);
        tests.register(
                "dispenser_source_round_trips_cauldron_without_consumption",
                () ->
                        AutomationGameTests
                                ::dispenser_source_round_trips_cauldron_without_consumption);
        tests.register(
                "dispenser_collects_but_does_not_place_powder_cauldron",
                () -> AutomationGameTests::dispenser_collects_but_does_not_place_powder_cauldron);
        tests.register(
                "dispenser_source_places_repeatedly_without_consumption",
                () -> AutomationGameTests::dispenser_source_places_repeatedly_without_consumption);
        tests.register(
                "dispenser_assigned_source_takes_matching_world_source",
                () -> AutomationGameTests::dispenser_assigned_source_takes_matching_world_source);
        tests.register(
                "dispenser_source_places_into_different_world_fluid",
                () -> AutomationGameTests::dispenser_source_places_into_different_world_fluid);
        tests.register(
                "dispenser_empty_source_milks_adult_cow",
                () -> AutomationGameTests::dispenser_empty_source_milks_adult_cow);
        tests.register(
                "dispenser_empty_mob_bucket_captures_one_entity",
                () -> AutomationGameTests::dispenser_empty_mob_bucket_captures_one_entity);
        tests.register(
                "dispenser_stacked_empty_buckets_settle_each_bucket_family",
                () ->
                        AutomationGameTests
                                ::dispenser_stacked_empty_buckets_settle_each_bucket_family);
        tests.register(
                "dispenser_nonempty_mob_bucket_captures_matching_entity",
                () -> AutomationGameTests::dispenser_nonempty_mob_bucket_captures_matching_entity);
        tests.register(
                "dispenser_full_mob_bucket_does_nothing_when_matching_mob_occupies_front",
                () ->
                        AutomationGameTests
                                ::dispenser_full_mob_bucket_does_nothing_when_matching_mob_occupies_front);
        tests.register(
                "dispenser_nonempty_mob_bucket_releases_entity",
                () -> AutomationGameTests::dispenser_nonempty_mob_bucket_releases_entity);
        tests.register(
                "dispenser_mob_bucket_releases_aquatic_entity_with_water",
                () -> AutomationGameTests::dispenser_mob_bucket_releases_aquatic_entity_with_water);
        tests.register(
                "dispenser_mob_bucket_releases_second_aquatic_entity_after_front_is_cleared",
                () ->
                        AutomationGameTests
                                ::dispenser_mob_bucket_releases_second_aquatic_entity_after_front_is_cleared);
        tests.register(
                "dispenser_nonempty_mob_bucket_does_not_capture_another_entity",
                () ->
                        AutomationGameTests
                                ::dispenser_nonempty_mob_bucket_does_not_capture_another_entity);
        tests.register(
                "dispenser_junk_bucket_absorbs_and_merges_front_items",
                () -> AutomationGameTests::dispenser_junk_bucket_absorbs_and_merges_front_items);
        tests.register(
                "dispenser_full_junk_bucket_does_not_eject_when_input_is_blocked",
                () ->
                        AutomationGameTests
                                ::dispenser_full_junk_bucket_does_not_eject_when_input_is_blocked);
        tests.register(
                "dispenser_junk_bucket_ejects_oldest_stack",
                () -> AutomationGameTests::dispenser_junk_bucket_ejects_oldest_stack);
        tests.register(
                "dispenser_trash_bucket_replaces_one_front_item",
                () -> AutomationGameTests::dispenser_trash_bucket_replaces_one_front_item);
        tests.register(
                "dispenser_junk_bucket_feeds_one_adult_animal",
                () -> AutomationGameTests::dispenser_junk_bucket_feeds_one_adult_animal);
        tests.register(
                "dispenser_feeding_precedes_item_collection",
                () -> AutomationGameTests::dispenser_feeding_precedes_item_collection);
        tests.register(
                "dispenser_junk_bucket_grows_one_baby_animal",
                () -> AutomationGameTests::dispenser_junk_bucket_grows_one_baby_animal);
        tests.register(
                "dispenser_animal_blocks_junk_bucket_output_when_it_cannot_be_fed",
                () ->
                        AutomationGameTests
                                ::dispenser_animal_blocks_junk_bucket_output_when_it_cannot_be_fed);
        tests.register(
                "dispenser_partial_big_bucket_takes_from_full_water_cauldron",
                () ->
                        AutomationGameTests
                                ::dispenser_partial_big_bucket_takes_from_full_water_cauldron);
        tests.register(
                "empty_bucket_collects_source", () -> BBGameTests::empty_bucket_collects_source);
        tests.register(
                "player_big_world_pickup_awards_one_use_and_filled_bucket_criterion",
                () ->
                        BBGameTests
                                ::player_big_world_pickup_awards_one_use_and_filled_bucket_criterion);
        tests.register(
                "partial_bucket_collects_matching_source",
                () -> BBGameTests::partial_bucket_collects_matching_source);
        tests.register(
                "bucket_refuses_different_source_without_mutation",
                () -> BBGameTests::bucket_refuses_different_source_without_mutation);
        tests.register(
                "full_bucket_refuses_another_source",
                () -> BBGameTests::full_bucket_refuses_another_source);
        tests.register(
                "waterlogged_block_gives_up_only_its_water",
                () -> BBGameTests::waterlogged_block_gives_up_only_its_water);
        tests.register(
                "flowing_fluid_is_not_collected",
                () -> BBGameTests::flowing_fluid_is_not_collected);
        tests.register(
                "placement_consumes_one_unit_and_final_unit_normalizes",
                () -> BBGameTests::placement_consumes_one_unit_and_final_unit_normalizes);
        tests.register(
                "placement_falls_through_solid_clicked_block",
                () -> BBGameTests::placement_falls_through_solid_clicked_block);
        tests.register(
                "placement_waterlogs_liquid_container",
                () -> BBGameTests::placement_waterlogs_liquid_container);
        tests.register(
                "powder_snow_collects_and_places_one_block",
                () -> BBGameTests::powder_snow_collects_and_places_one_block);
        tests.register(
                "failed_powder_snow_placement_is_atomic",
                () -> BBGameTests::failed_powder_snow_placement_is_atomic);
        tests.register(
                "powder_snow_protection_denial_precedes_native_placement",
                () -> BBGameTests::powder_snow_protection_denial_precedes_native_placement);
        tests.register(
                "powder_snow_player_placement_emits_native_observability",
                () -> BBGameTests::powder_snow_player_placement_emits_native_observability);
        tests.register(
                "fluid_player_placement_emits_native_observability",
                () -> BBGameTests::fluid_player_placement_emits_native_observability);
        tests.register(
                "powder_snow_capacity_is_enforced",
                () -> BBGameTests::powder_snow_capacity_is_enforced);
        tests.register(
                "powder_snow_sneak_use_places_on_existing_block",
                () -> BBGameTests::powder_snow_sneak_use_places_on_existing_block);
        tests.register(
                "adult_cow_adds_milk_but_baby_does_not",
                () -> BBGameTests::adult_cow_adds_milk_but_baby_does_not);
        tests.register(
                "drinking_milk_removes_effect_and_consumes_one_unit",
                () -> BBGameTests::drinking_milk_removes_effect_and_consumes_one_unit);
        tests.register(
                "shift_use_in_air_discards_contents",
                () -> BBGameTests::shift_use_in_air_discards_contents);
        tests.register(
                "stacked_empty_pickup_moves_one_filled_bucket_to_inventory",
                () -> BBGameTests::stacked_empty_pickup_moves_one_filled_bucket_to_inventory);
        tests.register(
                "stacked_empty_pickup_drops_filled_bucket_when_inventory_is_full",
                () -> BBGameTests::stacked_empty_pickup_drops_filled_bucket_when_inventory_is_full);
        tests.register(
                "stacked_empty_milking_moves_one_filled_bucket_to_inventory",
                () -> BBGameTests::stacked_empty_milking_moves_one_filled_bucket_to_inventory);
        tests.register(
                "creative_stacked_empty_pickup_keeps_empties",
                () -> BBGameTests::creative_stacked_empty_pickup_keeps_empties);
        tests.register(
                "full_bucket_use_places_one_unit",
                () -> BBGameTests::full_bucket_use_places_one_unit);
        tests.register(
                "partial_bucket_use_collects_before_placing",
                () -> BBGameTests::partial_bucket_use_collects_before_placing);
        tests.register(
                "partial_bucket_use_places_when_nothing_to_collect",
                () -> BBGameTests::partial_bucket_use_places_when_nothing_to_collect);
        tests.register(
                "empty_bucket_use_collects_powder_snow",
                () -> BBGameTests::empty_bucket_use_collects_powder_snow);
        tests.register(
                "partial_powder_bucket_use_collects_powder_snow",
                () -> BBGameTests::partial_powder_bucket_use_collects_powder_snow);
        tests.register(
                "player_big_bucket_take_is_exact_observable_and_accounted",
                () ->
                        BlockCapabilityGameTests
                                ::player_big_bucket_take_is_exact_observable_and_accounted);
        tests.register(
                "source_bucket_place_uses_handler_infinity_and_automation_event",
                () ->
                        BlockCapabilityGameTests
                                ::source_bucket_place_uses_handler_infinity_and_automation_event);
        tests.register(
                "block_capability_uses_contacted_side",
                () -> BlockCapabilityGameTests::block_capability_uses_contacted_side);
        tests.register(
                "partial_block_transactions_refuse_without_mutation",
                () -> BlockCapabilityGameTests::partial_block_transactions_refuse_without_mutation);
        tests.register(
                "short_executed_block_transfers_move_what_actually_moved",
                () ->
                        BlockCapabilityGameTests
                                ::short_executed_block_transfers_move_what_actually_moved);
        tests.register(
                "protection_denial_keeps_tank_and_bucket_atomic",
                () -> BlockCapabilityGameTests::protection_denial_keeps_tank_and_bucket_atomic);
        tests.register(
                "dispenser_source_bucket_fills_sided_tank_without_consumption",
                () ->
                        BlockCapabilityGameTests
                                ::dispenser_source_bucket_fills_sided_tank_without_consumption);
        tests.register(
                "dispenser_assigned_source_bucket_drains_matching_sided_tank",
                () ->
                        BlockCapabilityGameTests
                                ::dispenser_assigned_source_bucket_drains_matching_sided_tank);
        tests.register(
                "both_big_bucket_tiers_are_registered",
                () -> CauldronGameTests::both_big_bucket_tiers_are_registered);
        tests.register(
                "full_water_cauldron_fills_empty_big_bucket",
                () -> CauldronGameTests::full_water_cauldron_fills_empty_big_bucket);
        tests.register(
                "partial_big_bucket_takes_from_full_water_cauldron_first",
                () -> CauldronGameTests::partial_big_bucket_takes_from_full_water_cauldron_first);
        tests.register(
                "partial_water_cauldron_is_not_collected",
                () -> CauldronGameTests::partial_water_cauldron_is_not_collected);
        tests.register(
                "big_bucket_fills_empty_water_cauldron_and_consumes_one_unit",
                () ->
                        CauldronGameTests
                                ::big_bucket_fills_empty_water_cauldron_and_consumes_one_unit);
        tests.register(
                "lava_cauldron_round_trip_normalizes_final_unit",
                () -> CauldronGameTests::lava_cauldron_round_trip_normalizes_final_unit);
        tests.register(
                "powder_cauldron_round_trip_normalizes_final_unit",
                () -> CauldronGameTests::powder_cauldron_round_trip_normalizes_final_unit);
        tests.register(
                "milk_does_not_fill_empty_cauldron",
                () -> CauldronGameTests::milk_does_not_fill_empty_cauldron);
        tests.register(
                "player_big_bucket_cauldron_round_trip_has_vanilla_accounting",
                () ->
                        CauldronGameTests
                                ::player_big_bucket_cauldron_round_trip_has_vanilla_accounting);
        tests.register(
                "player_source_cauldron_round_trip_assigns_and_remains_infinite",
                () ->
                        CauldronGameTests
                                ::player_source_cauldron_round_trip_assigns_and_remains_infinite);
        tests.register(
                "big_bucket_use_on_partial_water_cauldron_places_nothing",
                () -> CauldronGameTests::big_bucket_use_on_partial_water_cauldron_places_nothing);
        tests.register(
                "sneaking_big_bucket_use_on_partial_water_cauldron_places_above",
                () ->
                        CauldronGameTests
                                ::sneaking_big_bucket_use_on_partial_water_cauldron_places_above);
        tests.register(
                "powder_big_bucket_on_water_cauldron_places_nothing",
                () -> CauldronGameTests::powder_big_bucket_on_water_cauldron_places_nothing);
        tests.register(
                "cancelled_event_prevents_big_bucket_take",
                () -> FillBucketEventGameTests::cancelled_event_prevents_big_bucket_take);
        tests.register(
                "cancelled_event_prevents_source_bucket_place",
                () -> FillBucketEventGameTests::cancelled_event_prevents_source_bucket_place);
        tests.register(
                "allow_result_uses_normal_bucket_dispatch",
                () -> FillBucketEventGameTests::allow_result_uses_normal_bucket_dispatch);
        tests.register(
                "non_canceling_deny_uses_normal_bucket_dispatch",
                () -> FillBucketEventGameTests::non_canceling_deny_uses_normal_bucket_dispatch);
        tests.register(
                "partial_bucket_posts_event_at_place_target_when_take_impossible",
                () ->
                        FillBucketEventGameTests
                                ::partial_bucket_posts_event_at_place_target_when_take_impossible);
        tests.register(
                "full_bucket_placement_posts_event_at_fallthrough_neighbor",
                () ->
                        FillBucketEventGameTests
                                ::full_bucket_placement_posts_event_at_fallthrough_neighbor);
        tests.register(
                "source_bucket_block_interaction_posts_event_through_use",
                () ->
                        FillBucketEventGameTests
                                ::source_bucket_block_interaction_posts_event_through_use);
        tests.register(
                "capability_drain_runs_from_use_on_without_fill_bucket_event",
                () ->
                        FillBucketEventGameTests
                                ::capability_drain_runs_from_use_on_without_fill_bucket_event);
        tests.register(
                "powder_snow_output_uses_block_place_event_instead_of_fill_bucket_event",
                () ->
                        FillBucketEventGameTests
                                ::powder_snow_output_uses_block_place_event_instead_of_fill_bucket_event);
        tests.register(
                "fluid_tag_survives_round_trip",
                () -> ForgeFluidStacksGameTests::fluid_tag_survives_round_trip);
        tests.register(
                "lava_big_bucket_is_furnace_fuel_at_one_unit_or_more",
                () -> RecipeAndFuelGameTests::lava_big_bucket_is_furnace_fuel_at_one_unit_or_more);
        tests.register(
                "subunit_lava_and_nonlava_buckets_are_not_fuel",
                () -> RecipeAndFuelGameTests::subunit_lava_and_nonlava_buckets_are_not_fuel);
        tests.register(
                "lava_source_bucket_is_permanent_fuel",
                () -> RecipeAndFuelGameTests::lava_source_bucket_is_permanent_fuel);
        tests.register(
                "powder_snow_place_event_cancellation_is_atomic",
                () -> ForgeOnlyBBGameTests::powder_snow_place_event_cancellation_is_atomic);
        tests.register(
                "powder_snow_automation_posts_no_player_place_event",
                () -> ForgeOnlyBBGameTests::powder_snow_automation_posts_no_player_place_event);
        tests.register(
                "item_fluid_handler_refuses_a_stack_of_empties",
                () -> ForgeOnlyBBGameTests::item_fluid_handler_refuses_a_stack_of_empties);
        tests.register(
                "rejected_aquatic_spawn_preserves_committed_water_and_snapshot",
                () ->
                        ForgeOnlyMBGameTests
                                ::rejected_aquatic_spawn_preserves_committed_water_and_snapshot);
        tests.register(
                "cancelled_place_check_keeps_aquatic_mob_in_bucket",
                () -> ForgeOnlyMBGameTests::cancelled_place_check_keeps_aquatic_mob_in_bucket);
        tests.register(
                "loot_manifest_has_intended_targets_and_overlaps",
                () -> LootGameTests::loot_manifest_has_intended_targets_and_overlaps);
        tests.register(
                "loot_injection_reaches_target_tables",
                () -> LootGameTests::loot_injection_reaches_target_tables);
        tests.register(
                "forge_loot_modifier_resources_match_shared_manifest",
                () -> LootGameTests::forge_loot_modifier_resources_match_shared_manifest);
        tests.register(
                "sulfur_cube_round_trips_on_dry_land_with_absorbed_block",
                () -> MBGameTests::sulfur_cube_round_trips_on_dry_land_with_absorbed_block);
        tests.register(
                "primed_sulfur_cube_refuses_player_and_dispenser_capture",
                () -> MBGameTests::primed_sulfur_cube_refuses_player_and_dispenser_capture);
        tests.register(
                "happy_ghast_survives_bucket_persistence_and_release",
                () -> MBGameTests::happy_ghast_survives_bucket_persistence_and_release);
        tests.register(
                "ridden_happy_ghast_capture_preserves_ghast_rider_and_bucket",
                () -> MBGameTests::ridden_happy_ghast_capture_preserves_ghast_rider_and_bucket);
        tests.register(
                "entity_load_error_preserves_snapshot_and_destination",
                () -> MBGameTests::entity_load_error_preserves_snapshot_and_destination);
        tests.register(
                "eligible_mob_capture_stores_snapshot_and_discards_entity",
                () -> MBGameTests::eligible_mob_capture_stores_snapshot_and_discards_entity);
        tests.register(
                "mob_bucket_palette_preserves_visible_colors_and_opacity",
                () -> MBGameTests::mob_bucket_palette_preserves_visible_colors_and_opacity);
        tests.register(
                "mob_bucket_palette_accepts_neutrals_and_rejects_empty_images",
                () -> MBGameTests::mob_bucket_palette_accepts_neutrals_and_rejects_empty_images);
        tests.register(
                "aquatic_capture_uses_native_water_pickup_observability",
                () -> MBGameTests::aquatic_capture_uses_native_water_pickup_observability);
        tests.register(
                "player_capture_fires_filled_bucket_criterion_but_automation_does_not",
                () ->
                        MBGameTests
                                ::player_capture_fires_filled_bucket_criterion_but_automation_does_not);
        tests.register(
                "blacklisted_boss_is_not_capturable",
                () -> MBGameTests::blacklisted_boss_is_not_capturable);
        tests.register(
                "passenger_and_vehicle_are_not_capturable",
                () -> MBGameTests::passenger_and_vehicle_are_not_capturable);
        tests.register(
                "bucket_accepts_eight_same_type_and_rejects_ninth",
                () -> MBGameTests::bucket_accepts_eight_same_type_and_rejects_ninth);
        tests.register(
                "bucket_rejects_different_entity_type",
                () -> MBGameTests::bucket_rejects_different_entity_type);
        tests.register(
                "release_restores_state_and_uuid_and_normalizes",
                () -> MBGameTests::release_restores_state_and_uuid_and_normalizes);
        tests.register(
                "player_release_stat_is_awarded_only_after_success",
                () -> MBGameTests::player_release_stat_is_awarded_only_after_success);
        tests.register(
                "release_replaces_uuid_that_is_already_in_use",
                () -> MBGameTests::release_replaces_uuid_that_is_already_in_use);
        tests.register(
                "failed_collision_preserves_snapshot_and_fifo_order",
                () -> MBGameTests::failed_collision_preserves_snapshot_and_fifo_order);
        tests.register(
                "aquatic_release_creates_water", () -> MBGameTests::aquatic_release_creates_water);
        tests.register(
                "automation_aquatic_release_water_has_no_source_entity",
                () -> MBGameTests::automation_aquatic_release_water_has_no_source_entity);
        tests.register(
                "aquatic_collision_failure_precedes_water_placement",
                () -> MBGameTests::aquatic_collision_failure_precedes_water_placement);
        tests.register(
                "aquatic_release_waterlogs_native_liquid_container",
                () -> MBGameTests::aquatic_release_waterlogs_native_liquid_container);
        tests.register(
                "aquatic_release_into_existing_water_emits_no_fluid_event",
                () -> MBGameTests::aquatic_release_into_existing_water_emits_no_fluid_event);
        tests.register(
                "stacked_empty_capture_moves_one_filled_bucket_to_inventory",
                () -> MBGameTests::stacked_empty_capture_moves_one_filled_bucket_to_inventory);
        tests.register(
                "aquatic_capture_fails_when_water_pickup_is_refused",
                () -> MBGameTests::aquatic_capture_fails_when_water_pickup_is_refused);
        tests.register(
                "release_with_unresolved_entity_type_keeps_entry",
                () -> MBGameTests::release_with_unresolved_entity_type_keeps_entry);
        tests.register(
                "release_of_blacklisted_stored_type_is_refused",
                () -> MBGameTests::release_of_blacklisted_stored_type_is_refused);
        tests.register(
                "players_and_non_mob_entities_are_not_capturable",
                () -> MBGameTests::players_and_non_mob_entities_are_not_capturable);
        tests.register(
                "mob_bucket_refuses_leashed_mob",
                () -> MBGameTests::mob_bucket_refuses_leashed_mob);
        tests.register(
                "released_zombie_does_not_despawn",
                () -> MBGameTests::released_zombie_does_not_despawn);
        tests.register(
                "oversized_mob_is_not_captured", () -> MBGameTests::oversized_mob_is_not_captured);
        tests.register(
                "lightly_loaded_mob_is_captured",
                () -> MBGameTests::lightly_loaded_mob_is_captured);
        tests.register(
                "villager_capture_precedes_trading",
                () -> MBGameTests::villager_capture_precedes_trading);
        tests.register(
                "owned_pet_capture_precedes_sitting",
                () -> MBGameTests::owned_pet_capture_precedes_sitting);
        tests.register(
                "spectator_mob_bucket_does_not_capture",
                () -> MBGameTests::spectator_mob_bucket_does_not_capture);
        tests.register(
                "dynamic_bucket_names_match_registered_identity_and_language",
                () ->
                        PresentationGameTests
                                ::dynamic_bucket_names_match_registered_identity_and_language);
        tests.register(
                "item_definitions_match_bucket_state",
                () -> PresentationGameTests::item_definitions_match_bucket_state);
        tests.register(
                "creative_catalog_has_shared_order_and_full_variants",
                () -> PresentationGameTests::creative_catalog_has_shared_order_and_full_variants);
        tests.register(
                "automation_outside_world_border_cannot_take_fluid",
                () -> ProtectionGameTests::automation_outside_world_border_cannot_take_fluid);
        tests.register(
                "automation_outside_world_border_cannot_use_cauldron",
                () -> ProtectionGameTests::automation_outside_world_border_cannot_use_cauldron);
        tests.register(
                "automation_outside_world_border_cannot_release",
                () -> ProtectionGameTests::automation_outside_world_border_cannot_release);
        tests.register(
                "player_without_build_permission_cannot_place_fluid",
                () -> ProtectionGameTests::player_without_build_permission_cannot_place_fluid);
        tests.register(
                "player_without_build_permission_cannot_eject",
                () -> ProtectionGameTests::player_without_build_permission_cannot_eject);
        tests.register(
                "dispenser_acts_as_stable_automation_player",
                () -> ProtectionGameTests::dispenser_acts_as_stable_automation_player);
        tests.register(
                "adventure_player_without_placement_permission_cannot_collect",
                () ->
                        ProtectionGameTests
                                ::adventure_player_without_placement_permission_cannot_collect);
        tests.register(
                "player_outside_world_border_cannot_capture_mob",
                () -> ProtectionGameTests::player_outside_world_border_cannot_capture_mob);
        tests.register(
                "player_outside_world_border_cannot_milk",
                () -> ProtectionGameTests::player_outside_world_border_cannot_milk);
        tests.register(
                "automation_outside_world_border_cannot_milk",
                () -> ProtectionGameTests::automation_outside_world_border_cannot_milk);
        tests.register(
                "player_outside_world_border_cannot_vacuum_items",
                () -> ProtectionGameTests::player_outside_world_border_cannot_vacuum_items);
        tests.register(
                "player_outside_world_border_cannot_feed_animal",
                () -> ProtectionGameTests::player_outside_world_border_cannot_feed_animal);
        tests.register(
                "automation_ignores_build_permission",
                () -> ProtectionGameTests::automation_ignores_build_permission);
        tests.register(
                "player_cannot_capture_another_players_pet",
                () -> ProtectionGameTests::player_cannot_capture_another_players_pet);
        tests.register(
                "automation_cannot_capture_owned_pet",
                () -> ProtectionGameTests::automation_cannot_capture_owned_pet);
        tests.register(
                "automation_does_not_feed_untamed_cat",
                () -> ProtectionGameTests::automation_does_not_feed_untamed_cat);
        tests.register(
                "cancelled_break_check_denies_player_but_not_automation",
                () -> ProtectionGameTests::cancelled_break_check_denies_player_but_not_automation);
        tests.register(
                "cancelled_place_check_denies_player_fluid_place",
                () -> ProtectionGameTests::cancelled_place_check_denies_player_fluid_place);
        tests.register(
                "cancelled_place_check_restores_replaced_plant_without_drops",
                () ->
                        ProtectionGameTests
                                ::cancelled_place_check_restores_replaced_plant_without_drops);
        tests.register(
                "source_bucket_stack_on_cauldron_is_block_use_not_placement",
                () ->
                        ProtectionGameTests
                                ::source_bucket_stack_on_cauldron_is_block_use_not_placement);
        tests.register(
                "all_shipped_recipe_ids_load",
                () -> RecipeAndFuelGameTests::all_shipped_recipe_ids_load);
        tests.register(
                "huge_bucket_recipe_accepts_only_empty_big_buckets",
                () -> RecipeAndFuelGameTests::huge_bucket_recipe_accepts_only_empty_big_buckets);
        tests.register(
                "mob_bucket_recipe_accepts_empty_source_and_standard_spawn_egg",
                () ->
                        RecipeAndFuelGameTests
                                ::mob_bucket_recipe_accepts_empty_source_and_standard_spawn_egg);
        tests.register(
                "trash_bucket_recipe_accepts_only_empty_junk_buckets",
                () -> RecipeAndFuelGameTests::trash_bucket_recipe_accepts_only_empty_junk_buckets);
        tests.register(
                "source_bucket_recipe_accepts_only_empty_trash_buckets",
                () ->
                        RecipeAndFuelGameTests
                                ::source_bucket_recipe_accepts_only_empty_trash_buckets);
        tests.register(
                "furnace_burns_one_lava_unit_and_returns_the_big_bucket",
                () ->
                        RecipeAndFuelGameTests
                                ::furnace_burns_one_lava_unit_and_returns_the_big_bucket);
        tests.register(
                "empty_source_acquires_world_fluid",
                () -> SBGameTests::empty_source_acquires_world_fluid);
        tests.register(
                "player_source_world_pickup_awards_one_use_and_filled_bucket_criterion",
                () ->
                        SBGameTests
                                ::player_source_world_pickup_awards_one_use_and_filled_bucket_criterion);
        tests.register(
                "waterlogged_block_assigns_source_and_survives",
                () -> SBGameTests::waterlogged_block_assigns_source_and_survives);
        tests.register(
                "assigned_source_refuses_reassignment",
                () -> SBGameTests::assigned_source_refuses_reassignment);
        tests.register(
                "assigned_source_sneak_right_click_takes_matching_world_source",
                () -> SBGameTests::assigned_source_sneak_right_click_takes_matching_world_source);
        tests.register(
                "assigned_source_sneak_right_click_ignores_different_world_fluid",
                () -> SBGameTests::assigned_source_sneak_right_click_ignores_different_world_fluid);
        tests.register(
                "assigned_source_normal_right_click_places_without_consumption",
                () -> SBGameTests::assigned_source_normal_right_click_places_without_consumption);
        tests.register(
                "assigned_source_takes_matching_waterlogged_source",
                () -> SBGameTests::assigned_source_takes_matching_waterlogged_source);
        tests.register(
                "source_places_repeatedly_without_consumption",
                () -> SBGameTests::source_places_repeatedly_without_consumption);
        tests.register(
                "source_serves_cauldron_from_block_use",
                () -> SBGameTests::source_serves_cauldron_from_block_use);
        tests.register(
                "empty_source_acquires_full_water_cauldron",
                () -> SBGameTests::empty_source_acquires_full_water_cauldron);
        tests.register(
                "source_fills_empty_cauldron_without_consumption",
                () -> SBGameTests::source_fills_empty_cauldron_without_consumption);
        tests.register(
                "adult_cow_assigns_milk_but_baby_does_not",
                () -> SBGameTests::adult_cow_assigns_milk_but_baby_does_not);
        tests.register(
                "source_milk_is_not_consumed_by_drinking",
                () -> SBGameTests::source_milk_is_not_consumed_by_drinking);
        tests.register(
                "normal_use_in_air_preserves_source_assignment",
                () -> SBGameTests::normal_use_in_air_preserves_source_assignment);
        tests.register(
                "sneak_use_in_air_clears_source_assignment",
                () -> SBGameTests::sneak_use_in_air_clears_source_assignment);
        tests.register(
                "sneak_use_in_air_clears_source_milk_assignment",
                () -> SBGameTests::sneak_use_in_air_clears_source_milk_assignment);
        tests.register(
                "normal_use_in_air_on_source_milk_preserves_assignment",
                () -> SBGameTests::normal_use_in_air_on_source_milk_preserves_assignment);
        tests.register(
                "source_does_not_support_powder_snow",
                () -> SBGameTests::source_does_not_support_powder_snow);
        tests.register(
                "empty_allow_list_disables_all_source_contents",
                () -> SBGameTests::empty_allow_list_disables_all_source_contents);
        tests.register(
                "source_allow_list_blocks_input_output_and_fuel_without_affecting_big_buckets",
                () ->
                        SBGameTests
                                ::source_allow_list_blocks_input_output_and_fuel_without_affecting_big_buckets);
        tests.register(
                "vanilla_fluids_report_their_bucket_sounds",
                () -> StateGameTests::vanilla_fluids_report_their_bucket_sounds);
        tests.register(
                "pristine_bucket_reads_do_not_attach_components",
                () -> StateGameTests::pristine_bucket_reads_do_not_attach_components);
        tests.register(
                "clear_removes_all_content_and_preserves_unrelated_components",
                () -> StateGameTests::clear_removes_all_content_and_preserves_unrelated_components);
        tests.register(
                "zero_content_mutators_leave_canonical_empty_state",
                () -> StateGameTests::zero_content_mutators_leave_canonical_empty_state);
        tests.register(
                "stored_items_round_trip_with_order_counts_and_tags",
                () -> StateGameTests::stored_items_round_trip_with_order_counts_and_tags);
        tests.register(
                "partial_bucket_refuses_different_fluid_variant",
                () -> StateGameTests::partial_bucket_refuses_different_fluid_variant);
        tests.register(
                "stored_item_reads_are_detached_and_empty_writes_clean_components",
                () ->
                        StateGameTests
                                ::stored_item_reads_are_detached_and_empty_writes_clean_components);
        tests.register(
                "load_time_admission_discards_invalid_state",
                () -> StateGameTests::load_time_admission_discards_invalid_state);
        tests.register(
                "bucket_tooltips_preserve_translatable_components",
                () -> StateGameTests::bucket_tooltips_preserve_translatable_components);
        tests.register(
                "entity_snapshots_are_fifo_and_final_removal_is_canonical",
                () -> StateGameTests::entity_snapshots_are_fifo_and_final_removal_is_canonical);
        tests.register(
                "entity_snapshot_network_sync_preserves_payloads",
                () -> StateGameTests::entity_snapshot_network_sync_preserves_payloads);
        tests.register(
                "fluid_content_network_sync_preserves_variant_and_rejects_empty",
                () ->
                        StateGameTests
                                ::fluid_content_network_sync_preserves_variant_and_rejects_empty);
        tests.register(
                "junk_contents_network_sync_bounds_set_aside_entries",
                () -> StateGameTests::junk_contents_network_sync_bounds_set_aside_entries);
        tests.register(
                "finite_crafting_remainders_consume_one_unit",
                () -> StateGameTests::finite_crafting_remainders_consume_one_unit);
        tests.register(
                "final_finite_crafting_remainder_is_empty",
                () -> StateGameTests::final_finite_crafting_remainder_is_empty);
        tests.register(
                "empty_finite_and_source_buckets_have_no_crafting_remainder",
                () -> StateGameTests::empty_finite_and_source_buckets_have_no_crafting_remainder);
        tests.register(
                "released_bucket_state_loads_in_current_form",
                () -> StateGameTests::released_bucket_state_loads_in_current_form);
        tests.register(
                "unreadable_storage_entries_are_set_aside_and_restored",
                () -> StateGameTests::unreadable_storage_entries_are_set_aside_and_restored);
        tests.register(
                "big_bucket_capability_simulation_does_not_mutate",
                () -> StateGameTests::big_bucket_capability_simulation_does_not_mutate);
        tests.register(
                "big_bucket_capability_partial_drain_and_simulation_preserve_state",
                () ->
                        StateGameTests
                                ::big_bucket_capability_partial_drain_and_simulation_preserve_state);
        tests.register(
                "big_bucket_capability_honors_capacity_and_clears_on_final_drain",
                () ->
                        StateGameTests
                                ::big_bucket_capability_honors_capacity_and_clears_on_final_drain);
        tests.register(
                "finite_content_drain_handles_partial_and_final_milk",
                () -> StateGameTests::finite_content_drain_handles_partial_and_final_milk);
        tests.register(
                "big_bucket_capability_rejects_incompatible_fluid",
                () -> StateGameTests::big_bucket_capability_rejects_incompatible_fluid);
        tests.register(
                "powder_snow_is_hidden_from_fluid_capability",
                () -> StateGameTests::powder_snow_is_hidden_from_fluid_capability);
        tests.register(
                "milk_is_exchanged_as_the_loader_milk_fluid",
                () -> StateGameTests::milk_is_exchanged_as_the_loader_milk_fluid);
        tests.register(
                "source_capability_is_an_infinite_source_and_sink",
                () -> StateGameTests::source_capability_is_an_infinite_source_and_sink);
        tests.register(
                "variable_stack_size_tracks_fill_state",
                () -> StateGameTests::variable_stack_size_tracks_fill_state);
        tests.register(
                "every_shared_scenario_has_a_loader_wrapper",
                () -> StateGameTests::every_shared_scenario_has_a_loader_wrapper);
        tests.register(
                "full_buckets_report_no_room", () -> StateGameTests::full_buckets_report_no_room);
        tests.register(
                "junk_bucket_absorbs_and_merges_nearby_items",
                () -> StorageBucketGameTests::junk_bucket_absorbs_and_merges_nearby_items);
        tests.register(
                "junk_bucket_absorbs_multiple_entities_in_one_activation",
                () ->
                        StorageBucketGameTests
                                ::junk_bucket_absorbs_multiple_entities_in_one_activation);
        tests.register(
                "junk_bucket_world_collect_is_bounded_by_pickup_radius",
                () ->
                        StorageBucketGameTests
                                ::junk_bucket_world_collect_is_bounded_by_pickup_radius);
        tests.register(
                "junk_bucket_honors_pickup_delay",
                () -> StorageBucketGameTests::junk_bucket_honors_pickup_delay);
        tests.register(
                "junk_bucket_respects_item_target_and_records_pickup",
                () -> StorageBucketGameTests::junk_bucket_respects_item_target_and_records_pickup);
        tests.register(
                "junk_bucket_splits_large_input_across_entries",
                () -> StorageBucketGameTests::junk_bucket_splits_large_input_across_entries);
        tests.register(
                "full_junk_bucket_still_merges_compatible_partial_entry",
                () ->
                        StorageBucketGameTests
                                ::full_junk_bucket_still_merges_compatible_partial_entry);
        tests.register(
                "junk_bucket_world_ejection_is_fifo",
                () -> StorageBucketGameTests::junk_bucket_world_ejection_is_fifo);
        tests.register(
                "junk_bucket_sneak_use_in_air_throws_oldest",
                () -> StorageBucketGameTests::junk_bucket_sneak_use_in_air_throws_oldest);
        tests.register(
                "junk_bucket_feeds_adult_animal",
                () -> StorageBucketGameTests::junk_bucket_feeds_adult_animal);
        tests.register(
                "junk_bucket_feeds_baby_animal",
                () -> StorageBucketGameTests::junk_bucket_feeds_baby_animal);
        tests.register(
                "junk_bucket_heals_tamed_wolf_on_breeding_cooldown",
                () -> StorageBucketGameTests::junk_bucket_heals_tamed_wolf_on_breeding_cooldown);
        tests.register(
                "trash_bucket_replaces_incompatible_world_stack",
                () -> StorageBucketGameTests::trash_bucket_replaces_incompatible_world_stack);
        tests.register(
                "trash_bucket_compatible_overflow_replaces_instead_of_partially_merging",
                () ->
                        StorageBucketGameTests
                                ::trash_bucket_compatible_overflow_replaces_instead_of_partially_merging);
        tests.register(
                "trash_bucket_overflow_rule_matches_slot_cursor_and_world_intake",
                () ->
                        StorageBucketGameTests
                                ::trash_bucket_overflow_rule_matches_slot_cursor_and_world_intake);
        tests.register(
                "trash_bucket_world_intake_preserves_excess_entity_items",
                () ->
                        StorageBucketGameTests
                                ::trash_bucket_world_intake_preserves_excess_entity_items);
        tests.register(
                "trash_bucket_processes_only_one_world_entity_per_use",
                () -> StorageBucketGameTests::trash_bucket_processes_only_one_world_entity_per_use);
        tests.register(
                "junk_bucket_inventory_prediction_is_deterministic",
                () -> StorageBucketGameTests::junk_bucket_inventory_prediction_is_deterministic);
        tests.register(
                "storage_eligibility_rule_accepts_buckets_and_refuses_containers",
                () ->
                        StorageBucketGameTests
                                ::storage_eligibility_rule_accepts_buckets_and_refuses_containers);
        tests.register(
                "stacked_storage_buckets_refuse_inventory_gestures",
                () -> StorageBucketGameTests::stacked_storage_buckets_refuse_inventory_gestures);
        tests.register(
                "storage_buckets_honor_slot_take_rules",
                () -> StorageBucketGameTests::storage_buckets_honor_slot_take_rules);
        tests.register(
                "stacked_empty_junk_vacuum_moves_one_filled_bucket_to_inventory",
                () ->
                        StorageBucketGameTests
                                ::stacked_empty_junk_vacuum_moves_one_filled_bucket_to_inventory);
        tests.register(
                "junk_bucket_honors_item_pickup_veto",
                () -> StorageBucketGameTests::junk_bucket_honors_item_pickup_veto);
        tests.register(
                "junk_bucket_inventory_right_click_inserts_and_extracts",
                () ->
                        StorageBucketGameTests
                                ::junk_bucket_inventory_right_click_inserts_and_extracts);
        tests.register(
                "storage_bucket_with_stored_food_tempts_animal",
                () -> StorageBucketGameTests::storage_bucket_with_stored_food_tempts_animal);
        tests.register(
                "storage_bucket_tempting_follows_content_changes",
                () -> StorageBucketGameTests::storage_bucket_tempting_follows_content_changes);
        tests.register(
                "storage_bucket_with_stored_wheat_tempts_goat",
                () -> StorageBucketGameTests::storage_bucket_with_stored_wheat_tempts_goat);
        tests.register(
                "empty_storage_bucket_does_not_tempt_goat",
                () -> StorageBucketGameTests::empty_storage_bucket_does_not_tempt_goat);
        tests.register(
                "vanilla_water_fills_empty_big_bucket",
                () -> TransferGameTests::vanilla_water_fills_empty_big_bucket);
        tests.register(
                "vanilla_milk_adds_to_compatible_big_bucket",
                () -> TransferGameTests::vanilla_milk_adds_to_compatible_big_bucket);
        tests.register(
                "vanilla_fluid_refuses_full_big_bucket_without_mutation",
                () -> TransferGameTests::vanilla_fluid_refuses_full_big_bucket_without_mutation);
        tests.register(
                "vanilla_bucket_assigns_source_bucket",
                () -> TransferGameTests::vanilla_bucket_assigns_source_bucket);
        tests.register(
                "big_bucket_fills_empty_vanilla_bucket_and_loses_one_unit",
                () -> TransferGameTests::big_bucket_fills_empty_vanilla_bucket_and_loses_one_unit);
        tests.register(
                "empty_vanilla_main_hand_accepts_big_bucket_offhand_transfer",
                () ->
                        TransferGameTests
                                ::empty_vanilla_main_hand_accepts_big_bucket_offhand_transfer);
        tests.register(
                "big_bucket_refuses_filled_vanilla_destination",
                () -> TransferGameTests::big_bucket_refuses_filled_vanilla_destination);
        tests.register(
                "big_bucket_assigns_source_and_final_unit_normalizes",
                () -> TransferGameTests::big_bucket_assigns_source_and_final_unit_normalizes);
        tests.register(
                "big_bucket_drains_into_compatible_assigned_source",
                () -> TransferGameTests::big_bucket_drains_into_compatible_assigned_source);
        tests.register(
                "source_bucket_fills_big_bucket_to_capacity",
                () -> TransferGameTests::source_bucket_fills_big_bucket_to_capacity);
        tests.register(
                "finite_bucket_transfers_to_finite_bucket",
                () -> TransferGameTests::finite_bucket_transfers_to_finite_bucket);
        tests.register(
                "held_transfer_tries_bucket_to_other_first",
                () -> TransferGameTests::held_transfer_tries_bucket_to_other_first);
        tests.register(
                "source_bucket_fills_vanilla_bucket_without_consumption",
                () -> TransferGameTests::source_bucket_fills_vanilla_bucket_without_consumption);
        tests.register(
                "incompatible_big_and_source_buckets_do_not_transfer",
                () -> TransferGameTests::incompatible_big_and_source_buckets_do_not_transfer);
        tests.register(
                "milk_big_bucket_refuses_incompatible_destination",
                () -> TransferGameTests::milk_big_bucket_refuses_incompatible_destination);
        tests.register(
                "earlier_listener_can_veto_foreign_main_hand_transfer",
                () -> TransferGameTests::earlier_listener_can_veto_foreign_main_hand_transfer);
        tests.register(
                "lowest_priority_foreign_main_hand_transfer_still_succeeds",
                () -> TransferGameTests::lowest_priority_foreign_main_hand_transfer_still_succeeds);
        tests.register(
                "offhand_held_transfer_yields_to_targeted_block",
                () -> TransferGameTests::offhand_held_transfer_yields_to_targeted_block);
        tests.register(
                "settlement_overflow_fills_inventory_before_dropping",
                () -> TransferGameTests::settlement_overflow_fills_inventory_before_dropping);
        tests.register(
                "milk_into_stacked_empty_big_buckets_fills_one",
                () -> TransferGameTests::milk_into_stacked_empty_big_buckets_fills_one);
        tests.register(
                "milk_source_into_stacked_empty_source_buckets_fills_one",
                () -> TransferGameTests::milk_source_into_stacked_empty_source_buckets_fills_one);
        tests.register(bus);
    }
}
