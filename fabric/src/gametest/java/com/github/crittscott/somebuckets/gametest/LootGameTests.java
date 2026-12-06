package com.github.crittscott.somebuckets.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** GameTests for loot. */
public final class LootGameTests {

    /** Creates a loot game tests. */
    public LootGameTests() {}

    /**
     * No in-game form: guards the structure-loot manifest: which chests can hold which bucket, with
     * village chests offering only the Junk Bucket and the bonus chest offering none.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void loot_manifest_has_intended_targets_and_overlaps(GameTestHelper helper) {
        LootScenarios.loot_manifest_has_intended_targets_and_overlaps(helper);
    }

    /**
     * In game: open many stronghold library chests in new worlds; Big, Trash, and Mob Buckets turn
     * up among the loot. Rolls the server-resolved tables repeatedly, as the loader's loot
     * injection leaves them, and requires every reward the manifest names for each chest to appear.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.WORLD_TIMEOUT)
    public void loot_injection_reaches_target_tables(GameTestHelper helper) {
        LootScenarios.loot_injection_reaches_target_tables(helper);
    }
}
