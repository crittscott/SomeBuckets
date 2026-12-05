package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.register.ModItems;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
/** GameTests for presentation. */

@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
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

    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void dynamic_bucket_names_match_registered_identity_and_language(
            GameTestHelper helper) {
        PresentationScenarios.dynamic_bucket_names_match_registered_identity_and_language(
                helper,
                ModItems.BIG_BUCKET_8.get(),
                ModItems.BIG_BUCKET_64.get(),
                ModItems.SOURCE_BUCKET.get());
    }
    /**
    * Every mod sound event declares a subtitle whose key the language file translates. In game:
    * turn on subtitles, put an item in a Trash Bucket, pick up a different item with it, and see
    * "Trash Bucket ejects item".
    *
    * @param helper the GameTest helper
     */

    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void every_sound_event_has_a_translated_subtitle(GameTestHelper helper) {
        PresentationScenarios.every_sound_event_has_a_translated_subtitle(helper);
    }
    /**
     * In game: an empty, water, milk, and powder snow Big Bucket and an empty and filled Mob Bucket
     * each show their own model. Guards that the item-model predicate values the code reports match
     * the overrides in the shipped model files.
     *
     *
     *
     * @param helper the GameTest helper
     */

    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void model_predicates_match_java_protocol(GameTestHelper helper) {
        PresentationScenarios.model_predicates_match_java_protocol(
                helper, ModItems.BIG_BUCKET_8.get(), ModItems.MOB_BUCKET.get(), false);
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

    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void creative_catalog_has_shared_order_and_full_variants(GameTestHelper helper) {
        PresentationScenarios.creative_catalog_has_shared_order_and_full_variants(
                helper,
                ModItems.BIG_BUCKET_8.get(),
                ModItems.BIG_BUCKET_64.get(),
                ModItems.SOURCE_BUCKET.get(),
                ModItems.JUNK_BUCKET.get(),
                ModItems.MOB_BUCKET.get(),
                ModItems.TRASH_BUCKET.get());
    }
}
