package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** GameTests for automation. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class AutomationGameTests {
    private AutomationGameTests() {}

    /**
     * In game: power a dispenser holding an empty Big Bucket that faces a water source; the source
     * disappears and the Big Bucket, still in the dispenser, holds one unit of water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_big_bucket_collects_world_source(GameTestHelper helper) {
        AutomationScenarios.dispenser_big_bucket_collects_world_source(helper);
    }

    /**
     * In game: power a dispenser holding an empty Huge Bucket that faces a water source; the source
     * disappears and the Huge Bucket, still in the dispenser, holds one unit of water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_huge_bucket_collects_world_source(GameTestHelper helper) {
        AutomationScenarios.dispenser_huge_bucket_collects_world_source(helper);
    }

    /**
     * In game: power a dispenser holding a Big Bucket with two units of lava that faces air; lava
     * appears in front and the bucket keeps one unit.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_big_bucket_places_world_fluid_and_consumes_unit(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_big_bucket_places_world_fluid_and_consumes_unit(helper);
    }

    /**
     * In game: power a dispenser holding a Big Bucket of water with stone in front; no water
     * appears beyond the stone and the bucket keeps its water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_fluid_does_not_fall_through_solid_front_block(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_fluid_does_not_fall_through_solid_front_block(helper);
    }

    /**
     * In game: power a dispenser holding a Big Bucket of powder snow with stone in front; no powder
     * snow appears beyond the stone and the bucket keeps both units.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_powder_does_not_fall_through_solid_front_block(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_powder_does_not_fall_through_solid_front_block(helper);
    }

    /**
     * In game: power a dispenser holding a water Source Bucket with stone in front; no water
     * appears beyond the stone and the Source Bucket is unchanged.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_source_does_not_fall_through_solid_front_block(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_source_does_not_fall_through_solid_front_block(helper);
    }

    /**
     * In game: power a dispenser holding an empty Big Bucket that faces a powder snow block; the
     * block goes into the bucket. Power it again; the powder snow is placed back and the bucket is
     * empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_big_bucket_round_trips_powder_snow(GameTestHelper helper) {
        AutomationScenarios.dispenser_big_bucket_round_trips_powder_snow(helper);
    }

    /**
     * In game: power a dispenser holding an empty Big Bucket that faces a full water cauldron; the
     * cauldron empties into the bucket. Power it again; the cauldron is full again and the bucket
     * empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_big_bucket_round_trips_full_cauldron(GameTestHelper helper) {
        AutomationScenarios.dispenser_big_bucket_round_trips_full_cauldron(helper);
    }

    /**
     * In game: power a dispenser holding an empty Source Bucket that faces a lava cauldron; the
     * bucket becomes a lava Source Bucket and the cauldron empties. Power it again; the cauldron
     * fills with lava and the Source Bucket stays assigned to lava.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_source_round_trips_cauldron_without_consumption(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_source_round_trips_cauldron_without_consumption(helper);
    }

    /**
     * In game: power a dispenser holding an empty Big Bucket that faces a full powder snow
     * cauldron; the powder snow goes into the bucket. Power it again; the bucket does not put it
     * back in the empty cauldron.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_collects_but_does_not_place_powder_cauldron(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_collects_but_does_not_place_powder_cauldron(helper);
    }

    /**
     * In game: power a dispenser holding a water Source Bucket that faces air; water appears.
     * Remove it and power again; water appears again and the Source Bucket is unchanged.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_source_places_repeatedly_without_consumption(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_source_places_repeatedly_without_consumption(helper);
    }

    /**
     * In game: power a dispenser holding a water Source Bucket that faces a water source; the
     * source disappears and the Source Bucket is unchanged.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_assigned_source_takes_matching_world_source(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_assigned_source_takes_matching_world_source(helper);
    }

    /**
     * In game: power a dispenser holding an empty Source Bucket that faces an adult cow; the bucket
     * becomes a milk Source Bucket and the cow is unharmed.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_empty_source_milks_adult_cow(GameTestHelper helper) {
        AutomationScenarios.dispenser_empty_source_milks_adult_cow(helper);
    }

    /**
     * In game: power a dispenser holding an empty Mob Bucket that faces a pig; the pig disappears
     * and the Mob Bucket in the dispenser holds one pig.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_empty_mob_bucket_captures_one_entity(GameTestHelper helper) {
        AutomationScenarios.dispenser_empty_mob_bucket_captures_one_entity(helper);
    }

    /**
     * In game: power a dispenser holding two stacked empty Mob Buckets that faces a pig; the pig is
     * captured, one empty Mob Bucket stays, and the filled one goes to another slot. Power a
     * dispenser holding only that filled bucket; exactly one pig comes out. (The test pig has no AI
     * or gravity so it stays where it is observed.)
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_stacked_empty_mob_buckets_settle_one_result_and_release_it(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_stacked_empty_mob_buckets_settle_one_result_and_release_it(
                helper);
    }

    /**
     * In game: give dispensers two stacked empty Big, Huge, Source, Mob, Junk and Trash Buckets,
     * facing water, water, a cow, a pig, a diamond and an emerald; after one pulse each keeps one
     * empty bucket and one separate filled bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_stacked_empty_buckets_settle_each_bucket_family(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_stacked_empty_buckets_settle_each_bucket_family(helper);
    }

    /**
     * In game: fill every dispenser slot with two empty Mob Buckets and power it toward a pig; the
     * pig is captured, the filled Mob Bucket is thrown out of the dispenser because no slot has
     * room, and seventeen empty buckets remain. (The test pig has no AI or gravity so it stays in
     * front.)
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_full_inventory_ejects_stacked_bucket_result(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_full_inventory_ejects_stacked_bucket_result(helper);
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with one pig that faces another pig; the
     * second pig is captured and the bucket holds two.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_nonempty_mob_bucket_captures_matching_entity(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_nonempty_mob_bucket_captures_matching_entity(helper);
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with eight pigs that faces a pig; nothing
     * happens: the pig stays and none is released.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_full_mob_bucket_does_nothing_when_matching_mob_occupies_front(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_full_mob_bucket_does_nothing_when_matching_mob_occupies_front(
                helper);
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with one pig that faces empty space; the pig
     * is released in front and the bucket is empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_nonempty_mob_bucket_releases_entity(GameTestHelper helper) {
        AutomationScenarios.dispenser_nonempty_mob_bucket_releases_entity(helper);
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with one cod that faces air; a water source
     * appears in front with the cod in it, and the bucket is empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_mob_bucket_releases_aquatic_entity_with_water(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_mob_bucket_releases_aquatic_entity_with_water(helper);
    }

    /**
     * Dispenser mob bucket releases second aquatic entity after front is cleared.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_mob_bucket_releases_second_aquatic_entity_after_front_is_cleared(
            GameTestHelper helper) {
        AutomationScenarios
                .dispenser_mob_bucket_releases_second_aquatic_entity_after_front_is_cleared(helper);
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with a pig that faces a cow; the cow is not
     * captured and no pig is released into the occupied space.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_nonempty_mob_bucket_does_not_capture_another_entity(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_nonempty_mob_bucket_does_not_capture_another_entity(helper);
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with 20 apples that faces 10 dropped apples;
     * the dropped apples disappear and the bucket holds one stack of 30.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_junk_bucket_absorbs_and_merges_front_items(GameTestHelper helper) {
        AutomationScenarios.dispenser_junk_bucket_absorbs_and_merges_front_items(helper);
    }

    /**
     * In game: power a dispenser holding a Junk Bucket full of nine different stacks that faces a
     * dropped dirt block; the dirt stays, and the bucket throws nothing out.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_full_junk_bucket_does_not_eject_when_input_is_blocked(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_full_junk_bucket_does_not_eject_when_input_is_blocked(helper);
    }

    /**
     * In game: power a dispenser holding a Trash Bucket with diamonds that faces two dropped stacks
     * of other items; exactly one of them is taken in and the bucket still holds one stack.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_trash_bucket_replaces_one_front_item(GameTestHelper helper) {
        AutomationScenarios.dispenser_trash_bucket_replaces_one_front_item(helper);
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with three carrots that faces an adult pig;
     * the pig enters love mode and the bucket keeps two carrots.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_junk_bucket_feeds_one_adult_animal(GameTestHelper helper) {
        AutomationScenarios.dispenser_junk_bucket_feeds_one_adult_animal(helper);
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with carrots that faces an adult pig
     * standing on a dropped diamond; the pig is fed and the diamond stays on the ground.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_feeding_precedes_item_collection(GameTestHelper helper) {
        AutomationScenarios.dispenser_feeding_precedes_item_collection(helper);
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with carrots that faces a baby pig; the
     * piglet grows a little and one carrot is used.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_junk_bucket_grows_one_baby_animal(GameTestHelper helper) {
        AutomationScenarios.dispenser_junk_bucket_grows_one_baby_animal(helper);
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with carrots that faces a pig that was just
     * bred; the pig is not fed, and the dispenser does not throw the carrots out instead.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_animal_blocks_junk_bucket_output_when_it_cannot_be_fed(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_animal_blocks_junk_bucket_output_when_it_cannot_be_fed(
                helper);
    }

    /**
     * In game: inside a claim that denies automation, power dispensers that would pick up water,
     * empty a cauldron, feed a pig, throw out a stored diamond, capture a pig and release a pig;
     * none of them changes the world or its bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public static void dispenser_claim_denial_preserves_every_automation_path(
            GameTestHelper helper) {
        AutomationScenarios.dispenser_claim_denial_preserves_every_automation_path(helper);
    }
}
