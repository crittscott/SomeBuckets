package com.github.crittscott.somebuckets.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** GameTests for mb. */
public final class MBGameTests {

    /** Creates a m b game tests. */
    public MBGameTests() {}

    /**
     * In game: right-click a named, injured pig with an empty Mob Bucket; the pig disappears and
     * the bucket holds one pig.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void eligible_mob_capture_stores_snapshot_and_discards_entity(GameTestHelper helper) {
        MBScenarios.eligible_mob_capture_stores_snapshot_and_discards_entity(helper);
    }

    /**
     * In game: right-click a cod swimming in a one-block water source with an empty Mob Bucket; the
     * cod and its water source are both taken, as a vanilla bucket takes them, and a nearby sculk
     * sensor hears one fluid pickup.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void aquatic_capture_uses_native_water_pickup_observability(GameTestHelper helper) {
        MBScenarios.aquatic_capture_uses_native_water_pickup_observability(helper);
    }

    /**
     * In game: capturing a pig with a Mob Bucket counts as filling a bucket for advancements that
     * track it, and a failed capture (a cow offered to a Mob Bucket holding a pig) does not. The
     * automation half has no in-game form: it guards that a dispenser capture credits no player.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void player_capture_fires_filled_bucket_criterion_but_automation_does_not(
            GameTestHelper helper) {
        MBScenarios.player_capture_fires_filled_bucket_criterion_but_automation_does_not(helper);
    }

    /**
     * In game: right-click a Wither with an empty Mob Bucket; nothing happens and the Wither stays,
     * because it is in the {@code somebuckets:mb_blacklist} entity tag.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void blacklisted_boss_is_not_capturable(GameTestHelper helper) {
        MBScenarios.blacklisted_boss_is_not_capturable(helper);
    }

    /**
     * In game: with a pig riding a cow (summoned with /summon and a Passengers tag), right-click
     * either one with an empty Mob Bucket; neither is captured.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void passenger_and_vehicle_are_not_capturable(GameTestHelper helper) {
        MBScenarios.passenger_and_vehicle_are_not_capturable(helper);
    }

    /**
     * See {@link MBScenarios#mob_bucket_refuses_leashed_mob}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void mob_bucket_refuses_leashed_mob(GameTestHelper helper) {
        MBScenarios.mob_bucket_refuses_leashed_mob(helper);
    }

    /**
     * In game: right-click eight pigs in turn with one Mob Bucket; each is captured. A ninth pig is
     * not, and stays in the world.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void bucket_accepts_eight_same_type_and_rejects_ninth(GameTestHelper helper) {
        MBScenarios.bucket_accepts_eight_same_type_and_rejects_ninth(helper);
    }

    /**
     * In game: capture a pig with a Mob Bucket, then right-click a cow with it; the cow stays and
     * the bucket still holds only the pig.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void bucket_rejects_different_entity_type(GameTestHelper helper) {
        MBScenarios.bucket_rejects_different_entity_type(helper);
    }

    /**
     * In game: capture a pig named "Remember Me" that has lost some health, then sneak-use the Mob
     * Bucket on the side of a block; the same pig, with its name and health, appears in front of
     * that face, and the bucket is empty again.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void release_restores_state_and_uuid_and_normalizes(GameTestHelper helper) {
        MBScenarios.release_restores_state_and_uuid_and_normalizes(helper);
    }

    /**
     * In game: with statistics open, sneak-use a Mob Bucket holding a pig on the side of a block;
     * its "Times Used" rises by one. A release blocked by a solid block in front, or refused by a
     * claim, releases nothing and does not count.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void player_release_stat_is_awarded_only_after_success(GameTestHelper helper) {
        MBScenarios.player_release_stat_is_awarded_only_after_success(helper);
    }

    /**
     * No in-game form: a player cannot copy a stored mob while its original is still in the world.
     * Guards that releasing a snapshot whose UUID is already in use gives the released mob a new
     * UUID and leaves the existing mob alone.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void release_replaces_uuid_that_is_already_in_use(GameTestHelper helper) {
        MBScenarios.release_replaces_uuid_that_is_already_in_use(helper);
    }

    /**
     * In game: capture two pigs, then sneak-use the Mob Bucket against a block with another solid
     * block in front of the clicked face; nothing is released, and a later release still gives the
     * first pig captured.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void failed_collision_preserves_snapshot_and_fifo_order(GameTestHelper helper) {
        MBScenarios.failed_collision_preserves_snapshot_and_fifo_order(helper);
    }

    /**
     * In game: sneak-use a Mob Bucket holding a cod on the side of a block with air in front; a
     * water source appears there with the cod in it, and the bucket is empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void aquatic_release_creates_water(GameTestHelper helper) {
        MBScenarios.aquatic_release_creates_water(helper);
    }

    /**
     * See {@link MBScenarios#automation_aquatic_release_water_has_no_source_entity}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void automation_aquatic_release_water_has_no_source_entity(GameTestHelper helper) {
        MBScenarios.automation_aquatic_release_water_has_no_source_entity(helper);
    }

    /**
     * In game: sneak-use a Mob Bucket holding a cod on the side of a block with another solid block
     * in front of the clicked face; no water is placed and the cod stays in the bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void aquatic_collision_failure_precedes_water_placement(GameTestHelper helper) {
        MBScenarios.aquatic_collision_failure_precedes_water_placement(helper);
    }

    /**
     * In game: sneak-use a Mob Bucket holding a cod on the side of a block with a bottom slab in
     * front of the clicked face; the slab becomes waterlogged and the cod swims in it.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void aquatic_release_waterlogs_native_liquid_container(GameTestHelper helper) {
        MBScenarios.aquatic_release_waterlogs_native_liquid_container(helper);
    }

    /**
     * In game: sneak-use a Mob Bucket holding a cod on the side of a block with water already in
     * front of the clicked face; the cod is released into that water, and a sculk sensor hears an
     * entity placement but no fluid placement.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void aquatic_release_into_existing_water_emits_no_fluid_event(GameTestHelper helper) {
        MBScenarios.aquatic_release_into_existing_water_emits_no_fluid_event(helper);
    }

    /**
     * See {@link MBScenarios#stacked_empty_capture_moves_one_filled_bucket_to_inventory}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void stacked_empty_capture_moves_one_filled_bucket_to_inventory(GameTestHelper helper) {
        MBScenarios.stacked_empty_capture_moves_one_filled_bucket_to_inventory(helper);
    }

    /**
     * See {@link MBScenarios#aquatic_capture_fails_when_water_pickup_is_refused}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void aquatic_capture_fails_when_water_pickup_is_refused(GameTestHelper helper) {
        MBScenarios.aquatic_capture_fails_when_water_pickup_is_refused(helper);
    }

    /**
     * See {@link MBScenarios#release_with_unresolved_entity_type_keeps_entry}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void release_with_unresolved_entity_type_keeps_entry(GameTestHelper helper) {
        MBScenarios.release_with_unresolved_entity_type_keeps_entry(helper);
    }

    /**
     * See {@link MBScenarios#release_of_blacklisted_stored_type_is_refused}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void release_of_blacklisted_stored_type_is_refused(GameTestHelper helper) {
        MBScenarios.release_of_blacklisted_stored_type_is_refused(helper);
    }

    /**
     * See {@link MBScenarios#players_and_non_mob_entities_are_not_capturable}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void players_and_non_mob_entities_are_not_capturable(GameTestHelper helper) {
        MBScenarios.players_and_non_mob_entities_are_not_capturable(helper);
    }

    /**
     * See {@link MBScenarios#happy_ghast_survives_bucket_persistence_and_release}.
     *
     * @param helper the GameTest helper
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
     * @param helper the GameTest helper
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
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void entity_load_error_preserves_snapshot_and_destination(GameTestHelper helper) {
        MBScenarios.entity_load_error_preserves_snapshot_and_destination(helper);
    }

    /**
     * See {@link MBScenarios#mob_bucket_palette_preserves_visible_colors_and_opacity}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void mob_bucket_palette_preserves_visible_colors_and_opacity(GameTestHelper helper) {
        MBScenarios.mob_bucket_palette_preserves_visible_colors_and_opacity(helper);
    }

    /**
     * See {@link MBScenarios#mob_bucket_palette_accepts_neutrals_and_rejects_empty_images}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void mob_bucket_palette_accepts_neutrals_and_rejects_empty_images(
            GameTestHelper helper) {
        MBScenarios.mob_bucket_palette_accepts_neutrals_and_rejects_empty_images(helper);
    }

    /**
     * See {@link MBScenarios#released_zombie_does_not_despawn}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.WORLD_TIMEOUT)
    public void released_zombie_does_not_despawn(GameTestHelper helper) {
        MBScenarios.released_zombie_does_not_despawn(helper);
    }

    /**
     * A mob whose saved data is too large for clients to receive in an item is not captured; the
     * fixture weighs a pig down with one heavy held item in place of a loaded inventory. In game:
     * load a chested donkey with stacks of long written books and try to bucket it: the action bar
     * says it carries too much and the donkey stays.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void oversized_mob_is_not_captured(GameTestHelper helper) {
        MBScenarios.oversized_mob_is_not_captured(helper);
    }

    /**
     * Control for {@link #oversized_mob_is_not_captured}: a pig holding an ordinary item is
     * captured. In game: a chested donkey carrying a few stacks of dirt goes into a Mob Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void lightly_loaded_mob_is_captured(GameTestHelper helper) {
        MBScenarios.lightly_loaded_mob_is_captured(helper);
    }

    /**
     * See {@link MBScenarios#villager_capture_precedes_trading}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void villager_capture_precedes_trading(GameTestHelper helper) {
        MBScenarios.villager_capture_precedes_trading(helper);
    }

    /**
     * See {@link MBScenarios#owned_pet_capture_precedes_sitting}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void owned_pet_capture_precedes_sitting(GameTestHelper helper) {
        MBScenarios.owned_pet_capture_precedes_sitting(helper);
    }

    /**
     * See {@link MBScenarios#spectator_mob_bucket_does_not_capture}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void spectator_mob_bucket_does_not_capture(GameTestHelper helper) {
        MBScenarios.spectator_mob_bucket_does_not_capture(helper);
    }
}
