package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.config.FabricServerConfig;
import com.github.crittscott.somebuckets.config.SBPolicy;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** GameTests for sb. */
public final class SBGameTests {

    /** Creates a s b game tests. */
    public SBGameTests() {}

    private static final BlockPos TARGET = new BlockPos(4, 2, 4);

    /**
     * In game: right-click a lava source with an empty Source Bucket; the lava disappears and the
     * bucket becomes a lava Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void empty_source_acquires_world_fluid(GameTestHelper helper) {
        SBScenarios.empty_source_acquires_world_fluid(helper);
    }

    /**
     * In game: right-click a lava source with an empty Source Bucket; it counts as filling a bucket
     * for advancements, and the Source Bucket's "used" statistic rises by exactly one.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void player_source_world_pickup_awards_one_use_and_filled_bucket_criterion(
            GameTestHelper helper) {
        SBScenarios.player_source_world_pickup_awards_one_use_and_filled_bucket_criterion(helper);
    }

    /**
     * In game: right-click a waterlogged fence with an empty Source Bucket; the fence stays, loses
     * its water, and the bucket becomes a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void waterlogged_block_assigns_source_and_survives(GameTestHelper helper) {
        SBScenarios.waterlogged_block_assigns_source_and_survives(helper);
    }

    /**
     * No in-game form: guards the take rule alone, that a water Source Bucket never takes lava. A
     * player's sneak-use on lava is covered by {@link
     * #assigned_source_sneak_right_click_ignores_different_world_fluid}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void assigned_source_refuses_reassignment(GameTestHelper helper) {
        SBScenarios.assigned_source_refuses_reassignment(helper);
    }

    /**
     * In game: sneak and right-click a water source with a water Source Bucket; the source
     * disappears and the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void assigned_source_sneak_right_click_takes_matching_world_source(
            GameTestHelper helper) {
        SBScenarios.assigned_source_sneak_right_click_takes_matching_world_source(helper);
    }

    /**
     * In game: sneak and right-click a lava source with a water Source Bucket; the lava stays and
     * the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void assigned_source_sneak_right_click_ignores_different_world_fluid(
            GameTestHelper helper) {
        SBScenarios.assigned_source_sneak_right_click_ignores_different_world_fluid(helper);
    }

    /**
     * In game: right-click the side of a stone block with a water Source Bucket; water appears
     * beside the stone and the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void assigned_source_normal_right_click_places_without_consumption(
            GameTestHelper helper) {
        SBScenarios.assigned_source_normal_right_click_places_without_consumption(helper);
    }

    /**
     * In game: sneak and right-click a waterlogged fence with a water Source Bucket; the fence
     * loses its water and the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void assigned_source_takes_matching_waterlogged_source(GameTestHelper helper) {
        SBScenarios.assigned_source_takes_matching_waterlogged_source(helper);
    }

    /**
     * In game: right-click the floor in two places with a water Source Bucket; water appears in
     * both and the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_places_repeatedly_without_consumption(GameTestHelper helper) {
        SBScenarios.source_places_repeatedly_without_consumption(helper);
    }

    /**
     * See {@link SBScenarios#source_serves_cauldron_from_block_use}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_serves_cauldron_from_block_use(GameTestHelper helper) {
        SBScenarios.source_serves_cauldron_from_block_use(helper);
    }

    /**
     * No in-game form: guards the Source Bucket's cauldron take rule that player clicks and
     * dispensers share: a full water cauldron empties and assigns water. Each loader's {@code
     * CauldronGameTests} clicks a cauldron as a player.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void empty_source_acquires_full_water_cauldron(GameTestHelper helper) {
        SBScenarios.empty_source_acquires_full_water_cauldron(helper);
    }

    /**
     * No in-game form: guards the Source Bucket's cauldron fill rule that player clicks and
     * dispensers share: an empty cauldron becomes a lava cauldron and the bucket keeps its lava.
     * Each loader's {@code CauldronGameTests} clicks a cauldron as a player.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_fills_empty_cauldron_without_consumption(GameTestHelper helper) {
        SBScenarios.source_fills_empty_cauldron_without_consumption(helper);
    }

    /**
     * In game: right-click an adult cow with an empty Source Bucket; it becomes a milk Source
     * Bucket. Right-click a calf; nothing happens.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void adult_cow_assigns_milk_but_baby_does_not(GameTestHelper helper) {
        SBScenarios.adult_cow_assigns_milk_but_baby_does_not(helper);
    }

    /**
     * In game: while poisoned, drink from a milk Source Bucket; the poison ends and the bucket is
     * still a milk Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_milk_is_not_consumed_by_drinking(GameTestHelper helper) {
        SBScenarios.source_milk_is_not_consumed_by_drinking(helper);
    }

    /**
     * In game: look at the sky and right-click with a lava Source Bucket; it stays a lava Source
     * Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void normal_use_in_air_preserves_source_assignment(GameTestHelper helper) {
        SBScenarios.normal_use_in_air_preserves_source_assignment(helper);
    }

    /**
     * In game: sneak, look at the sky, and right-click with a lava Source Bucket; it becomes an
     * empty Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void sneak_use_in_air_clears_source_assignment(GameTestHelper helper) {
        SBScenarios.sneak_use_in_air_clears_source_assignment(helper);
    }

    /**
     * In game: sneak, look at the sky, and right-click with a milk Source Bucket; it becomes an
     * empty Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void sneak_use_in_air_clears_source_milk_assignment(GameTestHelper helper) {
        SBScenarios.sneak_use_in_air_clears_source_milk_assignment(helper);
    }

    /**
     * In game: look at the sky and right-click with a milk Source Bucket without sneaking; you
     * start drinking and it stays a milk Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void normal_use_in_air_on_source_milk_preserves_assignment(GameTestHelper helper) {
        SBScenarios.normal_use_in_air_on_source_milk_preserves_assignment(helper);
    }

    /**
     * In game: right-click a powder snow block with an empty Source Bucket; nothing is collected.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_does_not_support_powder_snow(GameTestHelper helper) {
        SBScenarios.source_does_not_support_powder_snow(helper);
    }

    /**
     * In game: set the server config's Source Bucket allowed contents to water only and reload. An
     * empty Source Bucket no longer takes lava from a source block or a lava cauldron; a lava
     * Source Bucket neither places lava, fills an empty cauldron, nor gives lava to a pipe; a Big
     * Bucket of milk cannot pour into a milk Source Bucket; a Big Bucket still holds lava. Setting
     * the list to lava and milk, plus an unknown fluid id, and reloading allows lava and milk but
     * not water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_allow_list_blocks_input_and_output_without_affecting_big_buckets(
            GameTestHelper helper) {
        Runnable restorePolicy = GameTestSupport.sourcePolicyRestorer();
        SBPolicy.refresh(List.of("minecraft:water"), "SBGameTests", false);

        try {
            helper.setBlock(TARGET, Blocks.LAVA);
            Player taker = playerAbove(helper, TARGET, GameTestSupport.source());
            InteractionResult tookLava = GameTestSupport.useItem(taker, InteractionHand.MAIN_HAND);

            GameTestSupport.check(
                    !tookLava.consumesAction(), "Disabled lava assigned an empty Source Bucket");
            GameTestSupport.assertEmpty(taker.getMainHandItem());
            GameTestSupport.assertBlock(helper, TARGET, Blocks.LAVA);

            helper.setBlock(TARGET, Blocks.LAVA_CAULDRON);
            InteractionResult tookLavaCauldron =
                    GameTestSupport.clickBlock(
                            taker,
                            InteractionHand.MAIN_HAND,
                            GameTestSupport.hit(helper, TARGET, Direction.UP));

            GameTestSupport.check(
                    !tookLavaCauldron.consumesAction(),
                    "Disabled lava assigned an empty Source Bucket from a cauldron");
            GameTestSupport.assertEmpty(taker.getMainHandItem());
            GameTestSupport.assertBlock(helper, TARGET, Blocks.LAVA_CAULDRON);

            ItemStack lavaSource =
                    GameTestSupport.fluid(GameTestSupport.source(), Fluids.LAVA, 1000);
            long drained =
                    GameTestSupport.extract(
                            GameTestSupport.fluidStorage(GameTestSupport.containerOf(lavaSource)),
                            FluidVariant.of(Fluids.LAVA),
                            1000L * GameTestSupport.DROPLETS_PER_MB,
                            true);
            BlockPos placeTarget = TARGET.offset(1, 0, 0);
            helper.setBlock(placeTarget.below(), Blocks.STONE);
            InteractionResult placed =
                    GameTestSupport.clickBlock(
                            playerAbove(helper, placeTarget, lavaSource),
                            InteractionHand.MAIN_HAND,
                            GameTestSupport.hit(helper, placeTarget.below(), Direction.UP));
            BlockPos cauldronTarget = TARGET.offset(2, 0, 0);
            helper.setBlock(cauldronTarget, Blocks.CAULDRON);
            InteractionResult filledCauldron =
                    GameTestSupport.clickBlock(
                            playerAbove(helper, cauldronTarget, lavaSource),
                            InteractionHand.MAIN_HAND,
                            GameTestSupport.hit(helper, cauldronTarget, Direction.UP));

            GameTestSupport.check(
                    drained == 0, "Disabled Source Bucket supplied fluid storage output");
            GameTestSupport.check(
                    !placed.consumesAction(), "Disabled Source Bucket placed world fluid");
            GameTestSupport.check(
                    !filledCauldron.consumesAction(), "Disabled Source Bucket filled a cauldron");
            GameTestSupport.assertBlock(helper, placeTarget, Blocks.AIR);
            GameTestSupport.assertBlock(helper, cauldronTarget, Blocks.CAULDRON);
            GameTestSupport.check(
                    !helper.getLevel().fuelValues().isFuel(lavaSource),
                    "Disabled lava Source Bucket remained furnace fuel");
            GameTestSupport.check(!SBPolicy.allowsMilk(), "Milk remained allowed after removal");
            GameTestSupport.assertFluid(lavaSource, Fluids.LAVA, 1000);

            ItemStack bigMilk = GameTestSupport.milk(GameTestSupport.big8(), 1000);
            ItemStack sourceMilk = GameTestSupport.milk(GameTestSupport.source(), 1000);
            Player player =
                    GameTestSupport.survivalPlayerLookingAtAir(helper, new BlockPos(2, 2, 2));
            player.setItemInHand(InteractionHand.MAIN_HAND, bigMilk);
            player.setItemInHand(InteractionHand.OFF_HAND, sourceMilk);
            GameTestSupport.useItem(player, InteractionHand.MAIN_HAND);

            GameTestSupport.assertMilk(player.getMainHandItem(), 1000);
            GameTestSupport.assertMilk(player.getOffhandItem(), 1000);

            SimpleContainer bigContainer = GameTestSupport.containerOf(GameTestSupport.big8());
            long filled =
                    GameTestSupport.insert(
                            GameTestSupport.fluidStorage(bigContainer),
                            FluidVariant.of(Fluids.LAVA),
                            1000L * GameTestSupport.DROPLETS_PER_MB,
                            true);

            GameTestSupport.check(
                    filled == 1000L * GameTestSupport.DROPLETS_PER_MB,
                    "Source allow list restricted a Big Bucket");

            List<String> reloaded =
                    List.of("minecraft:lava", "missingmod:removed_fluid", "somebuckets:milk");
            SBPolicy.refresh(reloaded, "SBGameTests", false);

            GameTestSupport.check(
                    SBPolicy.allows(Fluids.LAVA),
                    "Reloaded policy did not allow its registered fluid");
            GameTestSupport.check(
                    !SBPolicy.allows(Fluids.WATER), "Reloaded policy retained a removed fluid");
            GameTestSupport.check(
                    SBPolicy.allowsMilk(),
                    "Reloaded policy did not allow milk alongside an unknown fluid");
            helper.succeed();
        } finally {
            restorePolicy.run();
        }
    }

    /**
     * No in-game form: guards that a server config whose Source Bucket allowlist is empty allows no
     * fluid and no milk.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void empty_allow_list_disables_all_source_contents(GameTestHelper helper) {
        SBScenarios.empty_allow_list_disables_all_source_contents(helper);
    }

    /**
     * In game: stop the server, add lava, an unknown id, and malformed entries to {@code
     * config/somebuckets-server.json}, restart, and verify only lava is allowed; then stop the
     * server, delete the file, restart, and verify it is recreated with the shipped defaults.
     * Automation: restores the original file and resolved policy after exercising both loads.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void server_config_file_loads_entries_and_recreates_defaults(GameTestHelper helper) {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("somebuckets-server.json");
        Runnable restorePolicy = GameTestSupport.sourcePolicyRestorer();
        try {
            byte[] original = Files.exists(path) ? Files.readAllBytes(path) : null;
            try {
                Files.writeString(
                        path,
                        """
                        {"allowedContents": ["minecraft:lava", "missingmod:removed_fluid", "Not A Valid Id", 7]}
                        """);
                FabricServerConfig.load(true);

                GameTestSupport.check(
                        SBPolicy.allows(Fluids.LAVA), "Configured lava was not allowed");
                GameTestSupport.check(
                        !SBPolicy.allows(Fluids.WATER), "Unconfigured water was allowed");
                GameTestSupport.check(!SBPolicy.allowsMilk(), "Unconfigured milk was allowed");
                GameTestSupport.check(
                        !FabricServerConfig.load(true),
                        "Reloading an unchanged effective policy reported a change");

                Files.writeString(
                        path,
                        """
                        {"allowedContents": ["minecraft:lava", "missingmod:another_removed_fluid"]}
                        """);
                GameTestSupport.check(
                        !FabricServerConfig.load(true),
                        "Changing only an unknown id reported an effective policy change");

                Files.writeString(
                        path,
                        """
                        {"allowedContents": ["minecraft:water", "minecraft:lava", "somebuckets:milk"]}
                        """);
                GameTestSupport.check(
                        FabricServerConfig.load(true),
                        "Changing the effective policy did not report a change");

                Files.writeString(
                        path,
                        """
                        {"allowedContents": ["somebuckets:milk", "minecraft:lava", "minecraft:water"]}
                        """);
                GameTestSupport.check(
                        !FabricServerConfig.load(true),
                        "Reordering the effective policy reported a change");

                Files.delete(path);
                FabricServerConfig.load(false);

                GameTestSupport.check(
                        Files.exists(path), "Loading without a config file did not create one");
                JsonArray written =
                        JsonParser.parseString(Files.readString(path))
                                .getAsJsonObject()
                                .getAsJsonArray(SBPolicy.ALLOWED_CONTENTS_KEY);
                List<String> writtenIds = new ArrayList<>();
                written.forEach(element -> writtenIds.add(element.getAsString()));
                GameTestSupport.check(
                        writtenIds.equals(SBPolicy.DEFAULT_ALLOWED_CONTENT_IDS),
                        "Recreated config did not hold the shipped defaults: " + writtenIds);
                GameTestSupport.check(
                        SBPolicy.allows(Fluids.WATER)
                                && SBPolicy.allows(Fluids.LAVA)
                                && SBPolicy.allowsMilk(),
                        "Recreated config did not resolve to the shipped policy");
                helper.succeed();
            } finally {
                if (original == null) {
                    Files.deleteIfExists(path);
                } else {
                    Files.write(path, original);
                }
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        } finally {
            restorePolicy.run();
        }
    }

    /**
     * A survival player standing on the block above {@code target}, looking down, holding {@code
     * bucket}.
     */
    private static Player playerAbove(GameTestHelper helper, BlockPos target, ItemStack bucket) {
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, target.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        return player;
    }
}
