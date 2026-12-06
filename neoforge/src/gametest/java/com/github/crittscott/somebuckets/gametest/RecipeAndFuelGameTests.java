package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** GameTests for recipe and fuel. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class RecipeAndFuelGameTests {
    private RecipeAndFuelGameTests() {}

    /**
     * In game: open the recipe book; each of the six buckets has a crafting recipe that makes an
     * empty bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void all_shipped_recipe_ids_load(GameTestHelper helper) {
        RecipeScenarios.all_shipped_recipe_ids_load(helper);
    }

    /**
     * In game: try the Huge Bucket recipe with a Big Bucket of water in place of an empty one; no
     * result appears. With empty Big Buckets it crafts.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void huge_bucket_recipe_accepts_only_empty_big_buckets(GameTestHelper helper) {
        RecipeScenarios.huge_bucket_recipe_accepts_only_empty_big_buckets(helper);
    }

    /**
     * In game: the Mob Bucket recipe crafts from an empty Source Bucket and a pig spawn egg, but
     * not from a water Source Bucket or with a porkchop in place of the egg.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void mob_bucket_recipe_accepts_empty_source_and_standard_spawn_egg(
            GameTestHelper helper) {
        RecipeScenarios.mob_bucket_recipe_accepts_empty_source_and_standard_spawn_egg(helper);
    }

    /**
     * In game: the Trash Bucket recipe crafts from an empty Junk Bucket but not from one holding an
     * apple.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void trash_bucket_recipe_accepts_only_empty_junk_buckets(GameTestHelper helper) {
        RecipeScenarios.trash_bucket_recipe_accepts_only_empty_junk_buckets(helper);
    }

    /**
     * In game: the Source Bucket recipe crafts from an empty Trash Bucket but not from one holding
     * an apple.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_bucket_recipe_accepts_only_empty_trash_buckets(
            GameTestHelper helper) {
        RecipeScenarios.source_bucket_recipe_accepts_only_empty_trash_buckets(helper);
    }

    /**
     * In game: put cobblestone in a furnace and a Big Bucket holding two units of lava in the fuel
     * slot; the furnace lights and the fuel slot keeps the Big Bucket with one unit left. With one
     * unit of lava, the fuel slot keeps an empty Big Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void lava_big_bucket_burns_one_unit_in_furnace(GameTestHelper helper) {
        StateScenarios.lava_big_bucket_burns_one_unit_in_furnace(helper);
    }

    /**
     * In game: put cobblestone in a furnace and a lava Source Bucket in the fuel slot; the furnace
     * lights and the fuel slot keeps the same lava Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void lava_source_bucket_is_permanent_furnace_fuel(GameTestHelper helper) {
        StateScenarios.lava_source_bucket_is_permanent_furnace_fuel(helper);
    }

    /**
     * In game: put cobblestone in three furnaces, with a Big Bucket holding less than a unit of
     * lava, a full Big Bucket of water, and a full Big Bucket of milk in the fuel slots; none
     * lights and each fuel slot keeps its bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void non_lava_buckets_do_not_fuel_a_furnace(GameTestHelper helper) {
        StateScenarios.non_lava_buckets_do_not_fuel_a_furnace(helper);
    }
}
