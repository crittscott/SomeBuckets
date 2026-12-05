package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.loot.BucketLootTables.Reward;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Forge GameTests for loot behavior. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class LootGameTests {
    private static final String DATA_ROOT = "/data/";

    private LootGameTests() {}

    /**
     * Runs {@link LootScenarios#loot_manifest_has_intended_targets_and_overlaps(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void loot_manifest_has_intended_targets_and_overlaps(GameTestHelper helper) {
        LootScenarios.loot_manifest_has_intended_targets_and_overlaps(helper);
    }

    /**
     * Runs {@link LootScenarios#every_reward_has_an_inject_table(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void every_reward_has_an_inject_table(GameTestHelper helper) {
        LootScenarios.every_reward_has_an_inject_table(helper);
    }

    /**
     * No in-game form: guards that the checked-in Forge global loot modifiers (one
     * somebuckets:add_table modifier per reward, rolling its inject table under exactly its
     * manifest targets, and the global entry list) match the shared reward manifest, so regenerated
     * data cannot drift from it. In game the rewards show only statistically in structure chests.
      *
      * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void forge_loot_modifier_resources_match_shared_manifest(GameTestHelper helper) {
        for (Reward reward : Reward.values()) assertModifier(reward);

        JsonArray entries =
                readJson("forge/loot_modifiers/global_loot_modifiers.json")
                        .getAsJsonArray("entries");
        List<String> actualEntries = new ArrayList<>();
        for (JsonElement entry : entries) actualEntries.add(entry.getAsString());
        List<String> expectedEntries =
                Arrays.stream(Reward.values())
                        .map(reward -> SomeBuckets.MODID + ":" + reward.id())
                        .toList();
        GameTestSupport.check(
                actualEntries.size() == expectedEntries.size()
                        && new LinkedHashSet<>(actualEntries)
                                .equals(new LinkedHashSet<>(expectedEntries)),
                "Global loot modifier entries were "
                        + actualEntries
                        + " instead of "
                        + expectedEntries);
        helper.succeed();
    }

    // The 1.20.1 loot fixture uses the target version ResourceLocation constructor, marked for
    // future porting by Forge.
    @SuppressWarnings("removal")
    private static void assertModifier(Reward reward) {
        String name = reward.id();
        JsonObject modifier = readJson("somebuckets/loot_modifiers/" + name + ".json");
        GameTestSupport.check(
                "somebuckets:add_table".equals(modifier.get("type").getAsString()),
                name + " used the wrong modifier type");
        GameTestSupport.check(
                reward.injectTable().toString().equals(modifier.get("table").getAsString()),
                name + " rolled the wrong table");

        JsonArray conditions = modifier.getAsJsonArray("conditions");
        GameTestSupport.check(
                conditions.size() == 1, name + " carried conditions beyond its targets");
        JsonArray terms = conditions.get(0).getAsJsonObject().getAsJsonArray("terms");
        Set<ResourceLocation> actualTargets = new LinkedHashSet<>();
        for (JsonElement term : terms) {
            actualTargets.add(
                    new ResourceLocation(
                            term.getAsJsonObject().get("loot_table_id").getAsString()));
        }
        GameTestSupport.check(
                actualTargets.equals(reward.targets()),
                name + " target mismatch: " + actualTargets);
    }

    private static JsonObject readJson(String path) {
        String resourcePath = DATA_ROOT + path;
        try (InputStream input = SomeBuckets.class.getResourceAsStream(resourcePath)) {
            if (input == null)
                throw new GameTestAssertException("Missing resource " + resourcePath);
            try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException exception) {
            throw new GameTestAssertException(
                    "Could not read " + resourcePath + ": " + exception.getMessage());
        }
    }
}
