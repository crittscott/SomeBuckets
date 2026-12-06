package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** GameTests for storage bucket. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class StorageBucketGameTests {
    private StorageBucketGameTests() {}

    /**
     * In game: hold a Junk Bucket holding 20 apples, stand on 10 dropped apples, and right-click;
     * the dropped apples disappear and the bucket holds one stack of 30.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_absorbs_and_merges_nearby_items(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_absorbs_and_merges_nearby_items(helper);
    }

    /**
     * In game: hold a Junk Bucket holding 50 apples next to two dropped piles of 20 and 10 apples,
     * and right-click once; both piles are taken, filling one stack to 64 and starting another of
     * 16.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_absorbs_multiple_entities_in_one_activation(
            GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_absorbs_multiple_entities_in_one_activation(helper);
    }

    /**
     * In game: drop a diamond one block away and an emerald three blocks away, then right-click
     * with an empty Junk Bucket; only the diamond is collected.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_world_collect_is_bounded_by_pickup_radius(
            GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_world_collect_is_bounded_by_pickup_radius(helper);
    }

    /**
     * In game: throw two diamonds with Q and immediately right-click with an empty Junk Bucket; the
     * diamonds are not collected until they could be picked up by walking over them.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_skips_pickup_delay(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_skips_pickup_delay(helper);
    }

    /**
     * In game: right-click 32 dropped ender pearls with an empty Junk Bucket; it stores them as two
     * stacks of 16.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_splits_large_input_across_entries(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_splits_large_input_across_entries(helper);
    }

    /**
     * In game: fill every entry of a Junk Bucket, the first with 20 apples, then right-click 10
     * dropped apples; they still join the apple stack, making 30.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void full_junk_bucket_still_merges_compatible_partial_entry(
            GameTestHelper helper) {
        StorageBucketScenarios.full_junk_bucket_still_merges_compatible_partial_entry(helper);
    }

    /**
     * In game: store two diamonds and then three apples in a Junk Bucket, sneak, and right-click
     * the top of a block; the diamonds drop on top of it and the apples stay.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_world_ejection_is_fifo(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_world_ejection_is_fifo(helper);
    }

    /**
     * In game: right-click a pig with a Junk Bucket holding three carrots; the pig shows hearts and
     * the bucket keeps two carrots.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_feeds_adult_animal(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_feeds_adult_animal(helper);
    }

    /**
     * In game: right-click a piglet with a Junk Bucket holding two carrots; the piglet grows a
     * little (green particles) and the bucket keeps one carrot.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_feeds_baby_animal(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_feeds_baby_animal(helper);
    }

    /**
     * In game: hold a Trash Bucket holding five diamonds next to 12 dropped dirt and right-click;
     * the dirt is taken and the diamonds are gone.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void trash_bucket_replaces_incompatible_world_stack(GameTestHelper helper) {
        StorageBucketScenarios.trash_bucket_replaces_incompatible_world_stack(helper);
    }

    /**
     * Trash bucket compatible overflow replaces instead of partially merging.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void trash_bucket_compatible_overflow_replaces_instead_of_partially_merging(
            GameTestHelper helper) {
        StorageBucketScenarios
                .trash_bucket_compatible_overflow_replaces_instead_of_partially_merging(helper);
    }

    /**
     * In game: with a Trash Bucket holding 60 apples, take in 10 more apples three ways (carry the
     * bucket and right-click a slot of apples, right-click the bucket's slot with apples on the
     * cursor, or right-click dropped apples); each time it ends up holding just the 10 new apples.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void trash_bucket_overflow_rule_matches_slot_cursor_and_world_intake(
            GameTestHelper helper) {
        StorageBucketScenarios.trash_bucket_overflow_rule_matches_slot_cursor_and_world_intake(
                helper);
    }

    /**
     * In game: right-click 32 dropped ender pearls with an empty Trash Bucket; it takes 16 and the
     * other 16 stay on the ground.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void trash_bucket_world_intake_preserves_excess_entity_items(
            GameTestHelper helper) {
        StorageBucketScenarios.trash_bucket_world_intake_preserves_excess_entity_items(helper);
    }

    /**
     * In game: drop a diamond and an emerald together and right-click once with an empty Trash
     * Bucket; only one of them is taken.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void trash_bucket_processes_only_one_world_entity_per_use(GameTestHelper helper) {
        StorageBucketScenarios.trash_bucket_processes_only_one_world_entity_per_use(helper);
    }

    /**
     * In game, in your inventory: carry an empty Junk Bucket and right-click a slot of 40 apples,
     * and the apples go into the bucket (a left-click just swaps the two); right-click a Junk
     * Bucket in a slot with 3 diamonds on the cursor, and the diamonds go in after its coal;
     * right-click a Junk Bucket holding coal then diamonds with an empty cursor, and the coal comes
     * out on the cursor.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_screen_insert_and_fifo_extract(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_screen_insert_and_fifo_extract(helper);
    }

    /**
     * No in-game form: guards the storage eligibility rule across item kinds no single gesture
     * reaches together (bundles, container components, Junk and Trash Buckets, every other bucket),
     * and that a dropped filled Big Bucket is collected with its contents.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void storage_eligibility_rule_accepts_buckets_and_refuses_containers(
            GameTestHelper helper) {
        StorageBucketScenarios.storage_eligibility_rule_accepts_buckets_and_refuses_containers(
                helper);
    }

    /**
     * In game: store two diamonds and then three apples in a Junk Bucket, sneak, look at the sky,
     * and right-click; the two diamonds are thrown from you as if dropped with Q, and the apples
     * stay.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void sneak_use_in_air_throws_oldest_stack(GameTestHelper helper) {
        StorageBucketScenarios.sneak_use_in_air_throws_oldest_stack(helper);
    }

    /**
     * In game: drop a chest that still holds a diamond (picked with its contents) and a shulker
     * box, and right-click with an empty Junk Bucket; neither is collected, so storage never nests.
     * A dropped empty chest is collected.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void junk_bucket_refuses_items_carrying_an_inventory(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_refuses_items_carrying_an_inventory(helper);
    }

    /**
     * In game: hold a stack of 16 empty Junk Buckets, stand on 10 dropped apples, and right-click;
     * the apples disappear, 15 empty Junk Buckets stay in hand, and one Junk Bucket holding the 10
     * apples appears in the inventory.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stacked_empty_junk_buckets_absorb_into_one(GameTestHelper helper) {
        StorageBucketScenarios.stacked_empty_junk_buckets_absorb_into_one(helper);
    }
}
