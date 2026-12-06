package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.loot.BucketLootTables;
import com.github.crittscott.somebuckets.loot.BucketLootTables.Reward;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** NeoForge structure-loot GameTests, including shared scenarios and loader resource validation. */
public final class LootGameTests {
    private static final String DATA_ROOT = "/data/";

    private LootGameTests() {}

    /**
     * No in-game form: guards the structure-loot manifest: which chests can hold which bucket, with
     * village chests offering only the Junk Bucket and the bonus chest offering none.
     *
     * @param helper the GameTest helper
     */
    public static void loot_manifest_has_intended_targets_and_overlaps(GameTestHelper helper) {
        LootScenarios.loot_manifest_has_intended_targets_and_overlaps(helper);
    }

    /**
     * In game: open many stronghold library chests in new worlds; Big, Trash, and Mob Buckets turn
     * up among the loot. Rolls the server-resolved tables repeatedly, as the loader's loot
     * injection leaves them, and requires every reward the manifest names for each chest to appear.
     *
     * @param helper the GameTest helper
     */
    public static void loot_injection_reaches_target_tables(GameTestHelper helper) {
        LootScenarios.loot_injection_reaches_target_tables(helper);
    }

    /**
     * No in-game form: guards that the checked-in NeoForge global loot modifiers and their entry
     * list match the shared reward manifest, so regenerated data cannot drift from it. In game the
     * rewards show only statistically in structure chests.
     *
     * @param helper the GameTest helper
     */
    public static void neoforge_loot_modifier_resources_match_shared_manifest(
            GameTestHelper helper) {
        for (Reward reward : BucketLootTables.rewards()) assertModifier(reward);

        JsonArray entries =
                readJson("neoforge/loot_modifiers/global_loot_modifiers.json")
                        .getAsJsonArray("entries");
        List<String> actualEntries = new ArrayList<>();
        for (JsonElement entry : entries) actualEntries.add(entry.getAsString());
        List<String> expectedEntries =
                BucketLootTables.rewards().stream()
                        .map(reward -> SomeBuckets.MODID + ":" + reward.id())
                        .toList();
        GameTestSupport.check(
                actualEntries.stream()
                        .sorted()
                        .toList()
                        .equals(expectedEntries.stream().sorted().toList()),
                "Global loot modifier entries were "
                        + actualEntries
                        + " instead of "
                        + expectedEntries);
        helper.succeed();
    }

    private static void assertModifier(Reward reward) {
        String name = reward.id();
        JsonObject modifier = readJson("somebuckets/loot_modifiers/" + name + ".json");
        GameTestSupport.check(
                "neoforge:add_table".equals(modifier.get("type").getAsString()),
                name + " used the wrong modifier type");
        GameTestSupport.check(
                reward.injectTable()
                        .location()
                        .toString()
                        .equals(modifier.get("table").getAsString()),
                name + " referenced the wrong inject table");

        JsonArray conditions = modifier.getAsJsonArray("conditions");
        GameTestSupport.check(conditions.size() == 1, name + " carried extra conditions");
        JsonArray terms = conditions.get(0).getAsJsonObject().getAsJsonArray("terms");
        Set<ResourceLocation> actualTargets = new LinkedHashSet<>();
        for (JsonElement term : terms) {
            actualTargets.add(
                    ResourceLocation.parse(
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
                throw new GameTestAssertException(
                        Component.literal("Missing resource " + resourcePath), 0);
            try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException exception) {
            throw new GameTestAssertException(
                    Component.literal(
                            "Could not read " + resourcePath + ": " + exception.getMessage()),
                    0);
        }
    }
}
