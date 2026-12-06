package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** GameTests for protection. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class ProtectionGameTests {
    private ProtectionGameTests() {}

    /**
     * No in-game form: guards the protection rule itself, that automation with no claim mod
     * installed may act inside the world border and a dispenser may not edit outside it.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void unowned_automation_is_permitted_without_providers(GameTestHelper helper) {
        ProtectionScenarios.unowned_automation_is_permitted_without_providers(helper);
    }

    /**
     * In game: in a claim you may not edit, hold an empty Big Bucket in each hand, look down at a
     * water source, and right-click; neither bucket collects the water, and the claim mod is asked
     * once for each hand.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void player_fluid_context_preserves_main_and_offhand(GameTestHelper helper) {
        ProtectionScenarios.player_fluid_context_preserves_main_and_offhand(helper);
    }

    /**
     * In game: in a claim where the dispenser's owner may not interact with entities, power a
     * dispenser holding an empty Junk Bucket with two diamonds lying in front of it; the diamonds
     * stay on the ground and the bucket stays empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void registered_provider_denies_storage_absorption_without_mutation(
            GameTestHelper helper) {
        ProtectionScenarios.registered_provider_denies_storage_absorption_without_mutation(helper);
    }

    /**
     * In game: in a claim where the dispenser's owner may not place fluids, power a dispenser
     * holding a Mob Bucket with a cod facing open air; no cod and no water appear, and the cod
     * stays in the bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void aquatic_release_requires_entity_and_fluid_permissions(
            GameTestHelper helper) {
        ProtectionScenarios.aquatic_release_requires_entity_and_fluid_permissions(helper);
    }

    /**
     * In game: in a claim where the dispenser's owner may not break or place blocks, power a
     * dispenser holding a Mob Bucket with a cod facing short grass; the grass stays, and the cod
     * stays in the bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void blockedit_denial_stops_replaceable_fluid_destruction(GameTestHelper helper) {
        ProtectionScenarios.blockedit_denial_stops_replaceable_fluid_destruction(helper);
    }

    /**
     * In game: in a claim where you may not break or place blocks, hold a full Big Bucket of water
     * and right-click short grass; the grass stays and the bucket stays full.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void blockedit_denial_stops_arbitrary_fluid_placement(GameTestHelper helper) {
        ProtectionScenarios.blockedit_denial_stops_arbitrary_fluid_placement(helper);
    }

    /**
     * No in-game form: guards that the loader installed the fake player dispensers act as, which
     * the FTB Chunks claim check asks about. Wrapped only on loaders with that integration.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void automation_player_provider_is_installed(GameTestHelper helper) {
        ProtectionScenarios.automation_player_provider_is_installed(helper);
    }

    /**
     * In game: in adventure mode, hold an empty Big Bucket and right-click a water source; the
     * bucket stays empty and the water stays, as with a vanilla bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void adventure_player_without_placement_permission_cannot_collect(
            GameTestHelper helper) {
        ProtectionScenarios.adventure_player_without_placement_permission_cannot_collect(helper);
    }

    /**
     * In game: stand outside a claim and, with a Big Bucket of water, right-click the side of a
     * stone block whose neighbor on that side is inside a claim you may not edit; no water appears
     * there and the bucket keeps its water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void fallthrough_neighbor_requires_its_own_permission(GameTestHelper helper) {
        ProtectionScenarios.fallthrough_neighbor_requires_its_own_permission(helper);
    }

    /**
     * In game: in a claim where you may not pick up items, hold an empty Junk Bucket next to two
     * dropped diamonds and right-click; the diamonds stay on the ground.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void registered_provider_denies_player_storage_absorption_without_mutation(
            GameTestHelper helper) {
        ProtectionScenarios.registered_provider_denies_player_storage_absorption_without_mutation(
                helper);
    }

    /**
     * In game: in a claim where you may not pick up items, hold an empty Trash Bucket next to five
     * dropped dirt and right-click; the dirt stays on the ground.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void registered_provider_denies_player_trash_absorption_without_mutation(
            GameTestHelper helper) {
        ProtectionScenarios.registered_provider_denies_player_trash_absorption_without_mutation(
                helper);
    }

    /**
     * In game: in a claim where you may not drop items, sneak and right-click the side of a block
     * with a Junk Bucket holding carrots; no carrots come out. The claim mod is asked first about
     * the space beside the clicked face.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void registered_provider_denies_player_ejection_at_drop_pos(
            GameTestHelper helper) {
        ProtectionScenarios.registered_provider_denies_player_ejection_at_drop_pos(helper);
    }

    /**
     * In game: in a claim where you may not interact with animals, right-click a pig with a Junk
     * Bucket holding carrots; the pig is not fed and the carrots stay in the bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void registered_provider_denies_player_feeding_without_mutation(
            GameTestHelper helper) {
        ProtectionScenarios.registered_provider_denies_player_feeding_without_mutation(helper);
    }
}
