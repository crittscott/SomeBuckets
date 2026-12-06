package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.item.JBItem;
import com.github.crittscott.somebuckets.protection.ProtectionContext;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

import java.util.List;
import java.util.function.Consumer;

/** NeoForge storage-bucket GameTests, including shared scenarios and pickup-event coverage. */
public final class StorageBucketGameTests {
    private static final BlockPos PICKUP_POS = new BlockPos(4, 2, 4);

    private StorageBucketGameTests() {}

    /**
     * In game: hold a Junk Bucket holding 20 apples, stand on 10 dropped apples, and right-click;
     * the dropped apples disappear and the bucket holds one stack of 30.
     *
     * @param helper the GameTest helper
     */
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
    public static void junk_bucket_world_collect_is_bounded_by_pickup_radius(
            GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_world_collect_is_bounded_by_pickup_radius(helper);
    }

    /**
     * See {@link StorageBucketScenarios#junk_bucket_honors_pickup_delay}.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_honors_pickup_delay(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_honors_pickup_delay(helper);
    }

    /**
     * See {@link StorageBucketScenarios#junk_bucket_respects_item_target_and_records_pickup}.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_respects_item_target_and_records_pickup(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_respects_item_target_and_records_pickup(helper);
    }

    /**
     * In game: right-click 32 dropped ender pearls with an empty Junk Bucket; it stores them as two
     * stacks of 16.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_splits_large_input_across_entries(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_splits_large_input_across_entries(helper);
    }

    /**
     * In game: fill every entry of a Junk Bucket, the first with 20 apples, then right-click 10
     * dropped apples; they still join the apple stack, making 30.
     *
     * @param helper the GameTest helper
     */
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
    public static void junk_bucket_world_ejection_is_fifo(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_world_ejection_is_fifo(helper);
    }

    /**
     * See {@link StorageBucketScenarios#junk_bucket_sneak_use_in_air_throws_oldest}.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_sneak_use_in_air_throws_oldest(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_sneak_use_in_air_throws_oldest(helper);
    }

    /**
     * In game: right-click a pig with a Junk Bucket holding three carrots; the pig shows hearts and
     * the bucket keeps two carrots.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_feeds_adult_animal(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_feeds_adult_animal(helper);
    }

    /**
     * In game: right-click a piglet with a Junk Bucket holding two carrots; the piglet grows a
     * little (green particles) and the bucket keeps one carrot.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_feeds_baby_animal(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_feeds_baby_animal(helper);
    }

    /**
     * See {@link StorageBucketScenarios#junk_bucket_heals_tamed_wolf_on_breeding_cooldown}.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_heals_tamed_wolf_on_breeding_cooldown(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_heals_tamed_wolf_on_breeding_cooldown(helper);
    }

    /**
     * In game: hold a Trash Bucket holding five diamonds next to 12 dropped dirt and right-click;
     * the dirt is taken and the diamonds are gone.
     *
     * @param helper the GameTest helper
     */
    public static void trash_bucket_replaces_incompatible_world_stack(GameTestHelper helper) {
        StorageBucketScenarios.trash_bucket_replaces_incompatible_world_stack(helper);
    }

    /**
     * Trash bucket compatible overflow replaces instead of partially merging.
     *
     * @param helper the GameTest helper
     */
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
    public static void trash_bucket_processes_only_one_world_entity_per_use(GameTestHelper helper) {
        StorageBucketScenarios.trash_bucket_processes_only_one_world_entity_per_use(helper);
    }

    /**
     * See {@link StorageBucketScenarios#junk_bucket_inventory_right_click_inserts_and_extracts}.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_inventory_right_click_inserts_and_extracts(
            GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_inventory_right_click_inserts_and_extracts(helper);
    }

    /**
     * See {@link StorageBucketScenarios#junk_bucket_inventory_prediction_is_deterministic}.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_inventory_prediction_is_deterministic(GameTestHelper helper) {
        StorageBucketScenarios.junk_bucket_inventory_prediction_is_deterministic(helper);
    }

    /**
     * No in-game form: guards the storage eligibility rule across item kinds no single gesture
     * reaches together (bundles, container components, Junk and Trash Buckets, every other bucket),
     * and that a dropped filled Big Bucket is collected with its contents.
     *
     * @param helper the GameTest helper
     */
    public static void storage_eligibility_rule_accepts_buckets_and_refuses_containers(
            GameTestHelper helper) {
        StorageBucketScenarios.storage_eligibility_rule_accepts_buckets_and_refuses_containers(
                helper);
    }

    /**
     * See {@link StorageBucketScenarios#stacked_storage_buckets_refuse_inventory_gestures}.
     *
     * @param helper the GameTest helper
     */
    public static void stacked_storage_buckets_refuse_inventory_gestures(GameTestHelper helper) {
        StorageBucketScenarios.stacked_storage_buckets_refuse_inventory_gestures(helper);
    }

    /**
     * See {@link StorageBucketScenarios#storage_buckets_honor_slot_take_rules}.
     *
     * @param helper the GameTest helper
     */
    public static void storage_buckets_honor_slot_take_rules(GameTestHelper helper) {
        StorageBucketScenarios.storage_buckets_honor_slot_take_rules(helper);
    }

    /**
     * See {@link
     * StorageBucketScenarios#stacked_empty_junk_vacuum_moves_one_filled_bucket_to_inventory}.
     *
     * @param helper the GameTest helper
     */
    public static void stacked_empty_junk_vacuum_moves_one_filled_bucket_to_inventory(
            GameTestHelper helper) {
        StorageBucketScenarios.stacked_empty_junk_vacuum_moves_one_filled_bucket_to_inventory(
                helper);
    }

    /**
     * See {@link StorageBucketScenarios#storage_bucket_with_stored_food_tempts_animal}.
     *
     * @param helper the GameTest helper
     */
    public static void storage_bucket_with_stored_food_tempts_animal(GameTestHelper helper) {
        StorageBucketScenarios.storage_bucket_with_stored_food_tempts_animal(helper);
    }

    /**
     * See {@link StorageBucketScenarios#storage_bucket_tempting_follows_content_changes}.
     *
     * @param helper the GameTest helper
     */
    public static void storage_bucket_tempting_follows_content_changes(GameTestHelper helper) {
        StorageBucketScenarios.storage_bucket_tempting_follows_content_changes(helper);
    }

    /**
     * See {@link StorageBucketScenarios#storage_bucket_with_stored_wheat_tempts_goat}.
     *
     * @param helper the GameTest helper
     */
    public static void storage_bucket_with_stored_wheat_tempts_goat(GameTestHelper helper) {
        StorageBucketScenarios.storage_bucket_with_stored_wheat_tempts_goat(helper);
    }

    /**
     * See {@link StorageBucketScenarios#empty_storage_bucket_does_not_tempt_goat}.
     *
     * @param helper the GameTest helper
     */
    public static void empty_storage_bucket_does_not_tempt_goat(GameTestHelper helper) {
        StorageBucketScenarios.empty_storage_bucket_does_not_tempt_goat(helper);
    }

    /**
     * No in-game form: vetoes {@code ItemEntityPickupEvent.Pre} and verifies a Junk Bucket leaves
     * the item in the world, then collects it once the veto is removed.
     *
     * @param helper the GameTest helper
     */
    public static void junk_bucket_honors_item_pickup_veto(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.junk();
        Player player = GameTestSupport.survivalPlayer(helper, PICKUP_POS);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        ItemEntity entity =
                GameTestSupport.spawnItem(helper, new ItemStack(Items.DIAMOND, 2), PICKUP_POS);
        ProtectionContext context = ProtectionContext.player(player, InteractionHand.MAIN_HAND);
        JBItem item = (JBItem) bucket.getItem();

        Consumer<ItemEntityPickupEvent.Pre> veto = event -> event.setCanPickup(TriState.FALSE);
        NeoForge.EVENT_BUS.addListener(ItemEntityPickupEvent.Pre.class, veto);
        boolean vetoed;
        try {
            vetoed = item.absorbItemEntities(helper.getLevel(), bucket, List.of(entity), context);
        } finally {
            NeoForge.EVENT_BUS.unregister(veto);
        }

        GameTestSupport.check(!vetoed, "Junk Bucket collected an item whose pickup was vetoed");
        GameTestSupport.check(
                entity.isAlive() && entity.getItem().getCount() == 2,
                "Vetoed pickup changed the item entity");
        GameTestSupport.assertStored(helper, bucket);
        GameTestSupport.check(
                item.absorbItemEntities(helper.getLevel(), bucket, List.of(entity), context),
                "Junk Bucket could not collect the item once the veto was removed");
        helper.succeed();
    }
}
