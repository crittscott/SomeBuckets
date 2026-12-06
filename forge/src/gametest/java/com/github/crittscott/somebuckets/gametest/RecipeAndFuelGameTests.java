package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Forge GameTests for recipe and fuel behavior. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class RecipeAndFuelGameTests {
    private RecipeAndFuelGameTests() {}

    /**
     * Runs {@link RecipeScenarios#all_shipped_recipe_ids_load(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void all_shipped_recipe_ids_load(GameTestHelper helper) {
        RecipeScenarios.all_shipped_recipe_ids_load(helper);
    }

    /**
     * Runs {@link
     * RecipeScenarios#huge_bucket_recipe_accepts_only_empty_big_buckets(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void huge_bucket_recipe_accepts_only_empty_big_buckets(GameTestHelper helper) {
        RecipeScenarios.huge_bucket_recipe_accepts_only_empty_big_buckets(helper);
    }

    /**
     * Runs {@link StateScenarios#lava_big_bucket_burns_one_unit_in_furnace(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void lava_big_bucket_burns_one_unit_in_furnace(GameTestHelper helper) {
        StateScenarios.lava_big_bucket_burns_one_unit_in_furnace(helper);
    }

    /**
     * Runs {@link StateScenarios#lava_source_bucket_is_permanent_furnace_fuel(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void lava_source_bucket_is_permanent_furnace_fuel(GameTestHelper helper) {
        StateScenarios.lava_source_bucket_is_permanent_furnace_fuel(helper);
    }

    /**
     * Runs {@link
     * RecipeScenarios#mob_bucket_recipe_accepts_empty_source_and_standard_spawn_egg(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void mob_bucket_recipe_accepts_empty_source_and_standard_spawn_egg(
            GameTestHelper helper) {
        RecipeScenarios.mob_bucket_recipe_accepts_empty_source_and_standard_spawn_egg(helper);
    }

    /**
     * Runs {@link StateScenarios#non_lava_buckets_do_not_fuel_a_furnace(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void non_lava_buckets_do_not_fuel_a_furnace(GameTestHelper helper) {
        StateScenarios.non_lava_buckets_do_not_fuel_a_furnace(helper);
    }

    /**
     * Runs {@link
     * RecipeScenarios#source_bucket_recipe_accepts_only_empty_trash_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_bucket_recipe_accepts_only_empty_trash_bucket(GameTestHelper helper) {
        RecipeScenarios.source_bucket_recipe_accepts_only_empty_trash_bucket(helper);
    }

    /**
     * Runs {@link
     * RecipeScenarios#trash_bucket_recipe_accepts_only_empty_junk_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void trash_bucket_recipe_accepts_only_empty_junk_bucket(GameTestHelper helper) {
        RecipeScenarios.trash_bucket_recipe_accepts_only_empty_junk_bucket(helper);
    }
}
