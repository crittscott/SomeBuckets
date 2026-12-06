package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** GameTests for bb. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class BBGameTests {
    private BBGameTests() {}

    /**
     * In game: right-click a water source with an empty Big Bucket; the source disappears and the
     * bucket holds one unit of water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_bucket_collects_source(GameTestHelper helper) {
        BBScenarios.empty_bucket_collects_source(helper);
    }

    /**
     * In game: right-click a water source with an empty Big Bucket; it counts as filling a bucket
     * for advancements, and the Big Bucket's "used" statistic rises by exactly one.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void player_big_world_pickup_awards_one_use_and_filled_bucket_criterion(
            GameTestHelper helper) {
        BBScenarios.player_big_world_pickup_awards_one_use_and_filled_bucket_criterion(helper);
    }

    /**
     * In game: right-click a water source with a Big Bucket holding one unit of water; it collects
     * the source and holds two units instead of placing.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void partial_bucket_collects_matching_source(GameTestHelper helper) {
        BBScenarios.partial_bucket_collects_matching_source(helper);
    }

    /**
     * No in-game form: guards the take rule alone, that a Big Bucket of water never collects lava.
     * A player's right-click on lava goes on to place water instead, and a dispenser takes the same
     * rule before placing.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void bucket_refuses_different_source_without_mutation(GameTestHelper helper) {
        BBScenarios.bucket_refuses_different_source_without_mutation(helper);
    }

    /**
     * No in-game form: guards the take rule alone, that a full Big Bucket collects nothing more. A
     * player's right-click on water with a full bucket places instead.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void full_bucket_refuses_another_source(GameTestHelper helper) {
        BBScenarios.full_bucket_refuses_another_source(helper);
    }

    /**
     * In game: right-click a waterlogged fence with an empty Big Bucket; the fence stays, loses its
     * water, and the bucket holds one unit of water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void waterlogged_block_gives_up_only_its_water(GameTestHelper helper) {
        BBScenarios.waterlogged_block_gives_up_only_its_water(helper);
    }

    /**
     * In game: right-click flowing water (not a source) with an empty Big Bucket; nothing is
     * collected.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void flowing_fluid_is_not_collected(GameTestHelper helper) {
        BBScenarios.flowing_fluid_is_not_collected(helper);
    }

    /**
     * In game: right-click the top of a stone block with a Big Bucket holding one unit of water;
     * water appears on top and the bucket is empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void placement_consumes_one_unit_and_final_unit_normalizes(
            GameTestHelper helper) {
        BBScenarios.placement_consumes_one_unit_and_final_unit_normalizes(helper);
    }

    /**
     * In game: right-click the side of a stone block with a Big Bucket holding two units of water;
     * water appears beside the stone, on the face you clicked, and the bucket has one unit left.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void placement_falls_through_solid_clicked_block(GameTestHelper helper) {
        BBScenarios.placement_falls_through_solid_clicked_block(helper);
    }

    /**
     * In game: right-click an oak fence with a Big Bucket holding two units of water; the fence
     * becomes waterlogged and the bucket has one unit left.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void placement_waterlogs_liquid_container(GameTestHelper helper) {
        BBScenarios.placement_waterlogs_liquid_container(helper);
    }

    /**
     * In game: right-click a powder snow block with an empty Big Bucket; the block is collected.
     * Right-click the stone beneath where it stood; the powder snow is put back and the bucket is
     * empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void powder_snow_collects_and_places_one_block(GameTestHelper helper) {
        BBScenarios.powder_snow_collects_and_places_one_block(helper);
    }

    /**
     * In game: with a claim mod that forbids you from building there, right-click the side of a
     * stone block with a Big Bucket of powder snow; no powder snow appears beside the stone and the
     * bucket keeps its unit. The claim is asked about the block beside the stone.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void powder_snow_protection_denial_precedes_native_placement(
            GameTestHelper helper) {
        BBScenarios.powder_snow_protection_denial_precedes_native_placement(helper);
    }

    /**
     * In game: right-click the floor with a Big Bucket holding two powder snow; a powder snow block
     * appears, the bucket keeps one unit, the Big Bucket's "used" statistic rises by one, a nearby
     * sculk sensor hears a block being placed (not a fluid), and placed-block advancements fire.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void powder_snow_player_placement_emits_native_observability(
            GameTestHelper helper) {
        BBScenarios.powder_snow_player_placement_emits_native_observability(helper);
    }

    /**
     * In game: right-click the top of a powder snow block with a Big Bucket already holding eight
     * powder snow; the bucket cannot take more, so it builds a powder snow block on top, as a
     * vanilla powder snow bucket does, and holds seven.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void powder_snow_capacity_is_enforced(GameTestHelper helper) {
        BBScenarios.powder_snow_capacity_is_enforced(helper);
    }

    /**
     * In game: hold a Big Bucket with some powder snow, sneak, and right-click the top of a powder
     * snow block; a new powder snow block appears on top instead of the bucket collecting the one
     * you aimed at. Right-click that new block without sneaking; the bucket collects it.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void powder_snow_sneak_use_places_on_existing_block(GameTestHelper helper) {
        BBScenarios.powder_snow_sneak_use_places_on_existing_block(helper);
    }

    /**
     * In game: right-click an adult cow with an empty Big Bucket; it holds one unit of milk.
     * Right-click a calf; nothing happens.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void adult_cow_adds_milk_but_baby_does_not(GameTestHelper helper) {
        BBScenarios.adult_cow_adds_milk_but_baby_does_not(helper);
    }

    /**
     * In game: while poisoned, drink from a Big Bucket holding two units of milk; the poison ends
     * and the bucket has one unit left.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void drinking_milk_removes_effect_and_consumes_one_unit(GameTestHelper helper) {
        BBScenarios.drinking_milk_removes_effect_and_consumes_one_unit(helper);
    }

    /**
     * In game: hold a Big Bucket with three units of lava, sneak, look at the sky, and right-click;
     * the bucket is emptied.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void shift_use_in_air_discards_contents(GameTestHelper helper) {
        BBScenarios.shift_use_in_air_discards_contents(helper);
    }

    /**
     * A refused cauldron interaction does not pour beside the cauldron. In game: hold a Big Bucket
     * with two buckets of water and right-click a two-thirds full water cauldron without sneaking:
     * nothing is poured and the bucket keeps its water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_use_on_partial_water_cauldron_pours_nothing(
            GameTestHelper helper) {
        BBScenarios.big_bucket_use_on_partial_water_cauldron_pours_nothing(helper);
    }

    /**
     * A fluid Big Bucket does not pour beside a powder-snow cauldron it cannot use. In game: hold a
     * Big Bucket with two buckets of water and right-click a full powder snow cauldron without
     * sneaking: nothing is poured and the bucket keeps its water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_use_on_powder_snow_cauldron_pours_nothing(GameTestHelper helper) {
        BBScenarios.big_bucket_use_on_powder_snow_cauldron_pours_nothing(helper);
    }

    /**
     * A powder-snow Big Bucket does not build on a cauldron it cannot use. In game: hold a Big
     * Bucket with two powder snow and right-click a full water cauldron without sneaking: no powder
     * snow appears on top and the bucket keeps both units.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void powder_big_bucket_use_on_water_cauldron_places_nothing(
            GameTestHelper helper) {
        BBScenarios.powder_big_bucket_use_on_water_cauldron_places_nothing(helper);
    }

    /**
     * In game: hold a stack of 16 empty Big Buckets and right-click a water source; the source
     * disappears, 15 empty Big Buckets stay in hand, and one Big Bucket holding one unit of water
     * appears in the inventory.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stacked_empty_big_buckets_fill_one_from_source(GameTestHelper helper) {
        BBScenarios.stacked_empty_big_buckets_fill_one_from_source(helper);
    }

    /**
     * In game: hold a stack of 16 empty Big Buckets and right-click an adult cow; 15 empty Big
     * Buckets stay in hand and one Big Bucket holding one unit of milk appears in the inventory.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stacked_empty_big_buckets_milk_one_from_cow(GameTestHelper helper) {
        BBScenarios.stacked_empty_big_buckets_milk_one_from_cow(helper);
    }

    /**
     * In game: hold a stack of 16 empty Big Buckets and right-click a full powder snow cauldron;
     * the cauldron empties, 15 empty Big Buckets stay in hand, and one Big Bucket holding one
     * powder snow appears in the inventory.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stacked_empty_big_buckets_take_one_powder_from_cauldron(
            GameTestHelper helper) {
        BBScenarios.stacked_empty_big_buckets_take_one_powder_from_cauldron(helper);
    }
}
