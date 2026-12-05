package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.register.NeoForgeItems;

import net.minecraft.gametest.framework.GameTestHelper;

/** NeoForge GameTest wrappers for {@link PresentationScenarios}. */
public final class PresentationGameTests {
    private PresentationGameTests() {}

    /**
     * In game: hover over a Big or Huge Bucket holding water, lava, milk, or powder snow and over
     * assigned Source Buckets; each name names its contents, such as "Big Water Bucket".
     *
     *
     *
     * @param helper the GameTest helper
     */
    public static void dynamic_bucket_names_match_registered_identity_and_language(
            GameTestHelper helper) {
        PresentationScenarios.dynamic_bucket_names_match_registered_identity_and_language(
                helper,
                NeoForgeItems.BIG_BUCKET_8.get(),
                NeoForgeItems.BIG_BUCKET_64.get(),
                NeoForgeItems.SOURCE_BUCKET.get());
    }

    /** See {@link PresentationScenarios#item_definitions_match_bucket_state}.
     *
     * @param helper the GameTest helper
     */
    public static void item_definitions_match_bucket_state(GameTestHelper helper) {
        PresentationScenarios.item_definitions_match_bucket_state(
                helper, NeoForgeItems.BIG_BUCKET_8.get(), NeoForgeItems.MOB_BUCKET.get());
    }

    /**
     * In game: open the Some Buckets creative tab; it lists empty Big and Huge Buckets, then full
     * water, lava, milk, and powder snow variants, then empty and assigned Source Buckets, then the
     * Junk, Mob, and Trash Buckets.
     *
     *
     *
     * @param helper the GameTest helper
     */
    public static void creative_catalog_has_shared_order_and_full_variants(GameTestHelper helper) {
        PresentationScenarios.creative_catalog_has_shared_order_and_full_variants(
                helper,
                NeoForgeItems.BIG_BUCKET_8.get(),
                NeoForgeItems.BIG_BUCKET_64.get(),
                NeoForgeItems.SOURCE_BUCKET.get(),
                NeoForgeItems.JUNK_BUCKET.get(),
                NeoForgeItems.MOB_BUCKET.get(),
                NeoForgeItems.TRASH_BUCKET.get());
    }
}
