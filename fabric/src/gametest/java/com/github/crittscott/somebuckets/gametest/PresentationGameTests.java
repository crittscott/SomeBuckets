package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.register.FabricItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** GameTests for presentation. */
public final class PresentationGameTests {

    /** Creates a presentation game tests. */
    public PresentationGameTests() {}
    /**
     * In game: hover over a Big or Huge Bucket holding water, lava, milk, or powder snow and over
     * assigned Source Buckets; each name names its contents, such as "Big Water Bucket".
     *
     *
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void dynamic_bucket_names_match_registered_identity_and_language(GameTestHelper helper) {
        PresentationScenarios.dynamic_bucket_names_match_registered_identity_and_language(
                helper,
                FabricItems.BIG_BUCKET_8,
                FabricItems.BIG_BUCKET_64,
                FabricItems.SOURCE_BUCKET);
    }

    /** See {@link PresentationScenarios#item_definitions_match_bucket_state}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void item_definitions_match_bucket_state(GameTestHelper helper) {
        PresentationScenarios.item_definitions_match_bucket_state(
                helper, FabricItems.BIG_BUCKET_8, FabricItems.MOB_BUCKET);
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
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void creative_catalog_has_shared_order_and_full_variants(GameTestHelper helper) {
        PresentationScenarios.creative_catalog_has_shared_order_and_full_variants(
                helper,
                FabricItems.BIG_BUCKET_8,
                FabricItems.BIG_BUCKET_64,
                FabricItems.SOURCE_BUCKET,
                FabricItems.JUNK_BUCKET,
                FabricItems.MOB_BUCKET,
                FabricItems.TRASH_BUCKET);
    }
}
