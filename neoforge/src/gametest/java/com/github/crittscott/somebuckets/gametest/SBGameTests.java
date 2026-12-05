package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.config.NeoForgeServerConfig;
import com.github.crittscott.somebuckets.config.SBPolicy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** NeoForge Source Bucket GameTests, including shared scenarios and server-policy coverage. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class SBGameTests {
    private static final BlockPos TARGET = new BlockPos(4, 2, 4);

    private SBGameTests() {}

    /**
     * See {@link SBScenarios#empty_source_acquires_world_fluid}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_source_acquires_world_fluid(GameTestHelper helper) {
        SBScenarios.empty_source_acquires_world_fluid(helper);
    }

    /**
     * See {@link
     * SBScenarios#player_source_world_pickup_awards_one_use_and_filled_bucket_criterion}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void player_source_world_pickup_awards_one_use_and_filled_bucket_criterion(
            GameTestHelper helper) {
        SBScenarios.player_source_world_pickup_awards_one_use_and_filled_bucket_criterion(helper);
    }

    /**
     * See {@link SBScenarios#waterlogged_block_assigns_source_and_survives}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void waterlogged_block_assigns_source_and_survives(GameTestHelper helper) {
        SBScenarios.waterlogged_block_assigns_source_and_survives(helper);
    }

    /**
     * See {@link SBScenarios#assigned_source_refuses_reassignment}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_refuses_reassignment(GameTestHelper helper) {
        SBScenarios.assigned_source_refuses_reassignment(helper);
    }

    /**
     * See {@link SBScenarios#assigned_source_sneak_right_click_takes_matching_world_source}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_sneak_right_click_takes_matching_world_source(
            GameTestHelper helper) {
        SBScenarios.assigned_source_sneak_right_click_takes_matching_world_source(helper);
    }

    /**
     * See {@link SBScenarios#assigned_source_sneak_right_click_ignores_different_world_fluid}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_sneak_right_click_ignores_different_world_fluid(
            GameTestHelper helper) {
        SBScenarios.assigned_source_sneak_right_click_ignores_different_world_fluid(helper);
    }

    /**
     * See {@link SBScenarios#assigned_source_normal_right_click_places_without_consumption}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_normal_right_click_places_without_consumption(
            GameTestHelper helper) {
        SBScenarios.assigned_source_normal_right_click_places_without_consumption(helper);
    }

    /**
     * See {@link SBScenarios#assigned_source_takes_matching_waterlogged_source}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_takes_matching_waterlogged_source(GameTestHelper helper) {
        SBScenarios.assigned_source_takes_matching_waterlogged_source(helper);
    }

    /**
     * See {@link SBScenarios#source_places_repeatedly_without_consumption}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_places_repeatedly_without_consumption(GameTestHelper helper) {
        SBScenarios.source_places_repeatedly_without_consumption(helper);
    }

    /**
     * See {@link SBScenarios#source_serves_cauldron_from_block_use}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_serves_cauldron_from_block_use(GameTestHelper helper) {
        SBScenarios.source_serves_cauldron_from_block_use(helper);
    }

    /**
     * See {@link SBScenarios#empty_source_acquires_full_water_cauldron}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_source_acquires_full_water_cauldron(GameTestHelper helper) {
        SBScenarios.empty_source_acquires_full_water_cauldron(helper);
    }

    /**
     * See {@link SBScenarios#source_fills_empty_cauldron_without_consumption}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_fills_empty_cauldron_without_consumption(GameTestHelper helper) {
        SBScenarios.source_fills_empty_cauldron_without_consumption(helper);
    }

    /**
     * See {@link SBScenarios#adult_cow_assigns_milk_but_baby_does_not}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void adult_cow_assigns_milk_but_baby_does_not(GameTestHelper helper) {
        SBScenarios.adult_cow_assigns_milk_but_baby_does_not(helper);
    }

    /**
     * See {@link SBScenarios#source_milk_is_not_consumed_by_drinking}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_milk_is_not_consumed_by_drinking(GameTestHelper helper) {
        SBScenarios.source_milk_is_not_consumed_by_drinking(helper);
    }

    /**
     * See {@link SBScenarios#normal_use_in_air_preserves_source_assignment}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void normal_use_in_air_preserves_source_assignment(GameTestHelper helper) {
        SBScenarios.normal_use_in_air_preserves_source_assignment(helper);
    }

    /**
     * See {@link SBScenarios#sneak_use_in_air_clears_source_assignment}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void sneak_use_in_air_clears_source_assignment(GameTestHelper helper) {
        SBScenarios.sneak_use_in_air_clears_source_assignment(helper);
    }

    /**
     * See {@link SBScenarios#sneak_use_in_air_clears_source_milk_assignment}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void sneak_use_in_air_clears_source_milk_assignment(GameTestHelper helper) {
        SBScenarios.sneak_use_in_air_clears_source_milk_assignment(helper);
    }

    /**
     * See {@link SBScenarios#normal_use_in_air_on_source_milk_preserves_assignment}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void normal_use_in_air_on_source_milk_preserves_assignment(
            GameTestHelper helper) {
        SBScenarios.normal_use_in_air_on_source_milk_preserves_assignment(helper);
    }

    /**
     * See {@link SBScenarios#source_does_not_support_powder_snow}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_does_not_support_powder_snow(GameTestHelper helper) {
        SBScenarios.source_does_not_support_powder_snow(helper);
    }

    /**
     * In game: set the world server config's Source Bucket allowlist to water only and run {@code
     * /reload}. An empty Source Bucket no longer takes lava from a pool or a lava cauldron; a lava
     * Source Bucket no longer places lava, fills a cauldron, supplies a pipe, or burns as furnace
     * fuel; a milk Big Bucket and a milk Source Bucket in the two hands no longer pour into each
     * other; Big Buckets still take lava and burn as lava-bucket fuel. Then set the list to lava,
     * an unknown id, and milk; nothing changes until the next {@code /reload}, after which lava and
     * milk are allowed and water is not. Automation: applies each resolved list directly and checks
     * every path in one scenario.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    // The 1.21.4 native fuel path reads the current level FuelValues, preserving datapack fuel
    // settings.
    @SuppressWarnings("deprecation")
    public static void source_allow_list_blocks_input_output_and_fuel_without_affecting_big_buckets(
            GameTestHelper helper) {
        List<? extends String> original =
                List.copyOf(NeoForgeServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get());
        NeoForgeServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.set(List.of("minecraft:water"));
        SBPolicy.refresh(
                NeoForgeServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get(), "SBGameTests", false);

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
            IFluidHandlerItem sourceHandler =
                    lavaSource.getCapability(Capabilities.FluidHandler.ITEM);
            if (sourceHandler == null) {
                throw new IllegalStateException("Source Bucket exposed no fluid capability");
            }
            FluidStack drained = sourceHandler.drain(1000, IFluidHandler.FluidAction.EXECUTE);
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
                    drained.isEmpty(), "Disabled Source Bucket supplied fluid capability output");
            GameTestSupport.check(
                    !placed.consumesAction(), "Disabled Source Bucket placed world fluid");
            GameTestSupport.check(
                    !filledCauldron.consumesAction(), "Disabled Source Bucket filled a cauldron");
            GameTestSupport.assertBlock(helper, placeTarget, Blocks.AIR);
            GameTestSupport.assertBlock(helper, cauldronTarget, Blocks.CAULDRON);
            GameTestSupport.check(
                    lavaSource.getBurnTime(RecipeType.SMELTING, helper.getLevel().fuelValues())
                            == 0,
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

            ItemStack big = GameTestSupport.big8();
            IFluidHandlerItem bigHandler = big.getCapability(Capabilities.FluidHandler.ITEM);
            if (bigHandler == null) {
                throw new IllegalStateException("Big Bucket exposed no fluid capability");
            }
            int filled =
                    bigHandler.fill(
                            new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE);

            GameTestSupport.check(filled == 1000, "Source allow list restricted a Big Bucket");
            GameTestSupport.check(
                    big.getBurnTime(RecipeType.SMELTING, helper.getLevel().fuelValues())
                            == helper.getLevel()
                                    .fuelValues()
                                    .burnDuration(new ItemStack(Items.LAVA_BUCKET)),
                    "Source allow list disabled Big Bucket lava fuel");

            NeoForgeServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.set(
                    List.of("minecraft:lava", "missingmod:removed_fluid", "somebuckets:milk"));
            GameTestSupport.check(
                    SBPolicy.allows(Fluids.WATER),
                    "Policy cache changed before an explicit config refresh");

            SBPolicy.refresh(
                    NeoForgeServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get(),
                    "SBGameTests",
                    false);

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
            NeoForgeServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.set(original);
            SBPolicy.refresh(
                    NeoForgeServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get(),
                    "SBGameTests cleanup",
                    false);
        }
    }

    /**
     * See {@link SBScenarios#empty_allow_list_disables_all_source_contents}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_allow_list_disables_all_source_contents(GameTestHelper helper) {
        SBScenarios.empty_allow_list_disables_all_source_contents(helper);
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
