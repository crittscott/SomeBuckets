package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.config.SBPolicy;
import com.github.crittscott.somebuckets.config.ServerConfig;
import com.github.crittscott.somebuckets.fluid.SBFluidLogic;
import com.github.crittscott.somebuckets.item.FluidBucketItem;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.util.BucketState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.List;

/** GameTests for sb. */
@GameTestHolder(SomeBuckets.MODID)
public final class SBGameTests {
    private static final BlockPos TARGET = new BlockPos(4, 2, 4);

    private SBGameTests() {}

    /**
     * In game: right-click a lava source with an empty Source Bucket; the lava disappears and the
     * bucket becomes a lava Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_source_acquires_world_fluid(GameTestHelper helper) {
        SBScenarios.empty_source_acquires_world_fluid(helper);
    }

    /**
     * In game: right-click a lava source with an empty Source Bucket; it counts as filling a bucket
     * for advancements, and the Source Bucket's "used" statistic rises by exactly one.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void player_source_world_pickup_awards_one_use_and_filled_bucket_criterion(
            GameTestHelper helper) {
        SBScenarios.player_source_world_pickup_awards_one_use_and_filled_bucket_criterion(helper);
    }

    /**
     * In game: right-click a waterlogged fence with an empty Source Bucket; the fence stays, loses
     * its water, and the bucket becomes a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void waterlogged_block_assigns_source_and_survives(GameTestHelper helper) {
        SBScenarios.waterlogged_block_assigns_source_and_survives(helper);
    }

    /**
     * No in-game form: guards the take rule alone, that a water Source Bucket never takes lava. A
     * player's sneak-use on lava is covered by {@link
     * #assigned_source_sneak_right_click_ignores_different_world_fluid}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_refuses_reassignment(GameTestHelper helper) {
        SBScenarios.assigned_source_refuses_reassignment(helper);
    }

    /**
     * In game: sneak and right-click a water source with a water Source Bucket; the source
     * disappears and the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_sneak_right_click_takes_matching_world_source(
            GameTestHelper helper) {
        SBScenarios.assigned_source_sneak_right_click_takes_matching_world_source(helper);
    }

    /**
     * In game: sneak and right-click a lava source with a water Source Bucket; the lava stays and
     * the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_sneak_right_click_ignores_different_world_fluid(
            GameTestHelper helper) {
        SBScenarios.assigned_source_sneak_right_click_ignores_different_world_fluid(helper);
    }

    /**
     * In game: right-click the side of a stone block with a water Source Bucket; water appears
     * beside the stone and the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_normal_right_click_places_without_consumption(
            GameTestHelper helper) {
        SBScenarios.assigned_source_normal_right_click_places_without_consumption(helper);
    }

    /**
     * In game: sneak and right-click a waterlogged fence with a water Source Bucket; the fence
     * loses its water and the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void assigned_source_takes_matching_waterlogged_source(GameTestHelper helper) {
        SBScenarios.assigned_source_takes_matching_waterlogged_source(helper);
    }

    /**
     * In game: right-click the floor in two places with a water Source Bucket; water appears in
     * both and the bucket stays a water Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_places_repeatedly_without_consumption(GameTestHelper helper) {
        SBScenarios.source_places_repeatedly_without_consumption(helper);
    }

    /**
     * No in-game form: guards the Source Bucket's cauldron take rule that player clicks and
     * dispensers share: a full water cauldron empties and assigns water. Each loader's {@code
     * CauldronGameTests} clicks a cauldron as a player.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_source_acquires_full_water_cauldron(GameTestHelper helper) {
        SBScenarios.empty_source_acquires_full_water_cauldron(helper);
    }

    /**
     * No in-game form: guards the Source Bucket's cauldron fill rule that player clicks and
     * dispensers share: an empty cauldron becomes a lava cauldron and the bucket keeps its lava.
     * Each loader's {@code CauldronGameTests} clicks a cauldron as a player.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_fills_empty_cauldron_without_consumption(GameTestHelper helper) {
        SBScenarios.source_fills_empty_cauldron_without_consumption(helper);
    }

    /**
     * In game: right-click an adult cow with an empty Source Bucket; it becomes a milk Source
     * Bucket. Right-click a calf; nothing happens.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void adult_cow_assigns_milk_but_baby_does_not(GameTestHelper helper) {
        SBScenarios.adult_cow_assigns_milk_but_baby_does_not(helper);
    }

    /**
     * In game: while poisoned, drink from a milk Source Bucket; the poison ends and the bucket is
     * still a milk Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_milk_is_not_consumed_by_drinking(GameTestHelper helper) {
        SBScenarios.source_milk_is_not_consumed_by_drinking(helper);
    }

    /**
     * In game: look at the sky and right-click with a lava Source Bucket; it stays a lava Source
     * Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void normal_use_in_air_preserves_source_assignment(GameTestHelper helper) {
        SBScenarios.normal_use_in_air_preserves_source_assignment(helper);
    }

    /**
     * In game: sneak, look at the sky, and right-click with a lava Source Bucket; it becomes an
     * empty Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void sneak_use_in_air_clears_source_assignment(GameTestHelper helper) {
        SBScenarios.sneak_use_in_air_clears_source_assignment(helper);
    }

    /**
     * In game: sneak, look at the sky, and right-click with a milk Source Bucket; it becomes an
     * empty Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void sneak_use_in_air_clears_source_milk_assignment(GameTestHelper helper) {
        SBScenarios.sneak_use_in_air_clears_source_milk_assignment(helper);
    }

    /**
     * In game: look at the sky and right-click with a milk Source Bucket without sneaking; you
     * start drinking and it stays a milk Source Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void normal_use_in_air_on_source_milk_preserves_assignment(
            GameTestHelper helper) {
        SBScenarios.normal_use_in_air_on_source_milk_preserves_assignment(helper);
    }

    /**
     * In game: right-click a powder snow block with an empty Source Bucket; nothing is collected.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_does_not_support_powder_snow(GameTestHelper helper) {
        SBScenarios.source_does_not_support_powder_snow(helper);
    }

    /**
     * In game: set the server's Source Bucket allowlist to water only. Right-clicking lava with an
     * empty Source Bucket, or the side of a block with a lava Source Bucket, does nothing; a Big
     * Bucket of milk held opposite a milk Source Bucket pours nothing into it; a lava Source Bucket
     * gives no fluid to a pipe and is no furnace fuel, while a Big Bucket still fills with lava and
     * burns. After the list is changed to lava and milk and reloaded, lava and milk are allowed and
     * water is not. The cauldron refusals run as unowned automation (a dispenser's view).
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_allow_list_blocks_input_output_and_fuel_without_affecting_big_buckets(
            GameTestHelper helper) {
        List<? extends String> original =
                List.copyOf(ServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get());
        ServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.set(List.of("minecraft:water"));
        SBPolicy.refresh(ServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get(), "SBGameTests", true);

        try {
            ItemStack emptySource = GameTestSupport.source();
            helper.setBlock(TARGET, Blocks.LAVA);
            Player taker = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above());
            taker.setItemInHand(InteractionHand.MAIN_HAND, emptySource);
            boolean tookLava =
                    GameTestSupport.useItem(taker, InteractionHand.MAIN_HAND).consumesAction();

            GameTestSupport.check(!tookLava, "Disabled lava assigned an empty Source Bucket");
            GameTestSupport.assertEmpty(emptySource);
            GameTestSupport.assertBlock(helper, TARGET, Blocks.LAVA);

            helper.setBlock(TARGET, Blocks.LAVA_CAULDRON);
            boolean tookLavaCauldron =
                    SBFluidLogic.tryTakeWithContext(
                            helper.getLevel(),
                            GameTestSupport.hit(helper, TARGET, Direction.UP),
                            emptySource,
                            ProtectionContext.unownedAutomation());

            GameTestSupport.check(
                    !tookLavaCauldron,
                    "Disabled lava assigned an empty Source Bucket from a cauldron");
            GameTestSupport.assertEmpty(emptySource);
            GameTestSupport.assertBlock(helper, TARGET, Blocks.LAVA_CAULDRON);

            ItemStack lavaSource =
                    GameTestSupport.fluid(GameTestSupport.source(), Fluids.LAVA, 1000);
            IFluidHandlerItem sourceHandler =
                    lavaSource
                            .getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM)
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Source Bucket exposed no fluid capability"));
            FluidStack drained = sourceHandler.drain(1000, IFluidHandler.FluidAction.EXECUTE);
            BlockPos wall = TARGET.offset(2, 0, 0);
            BlockPos placeTarget = wall.north();
            helper.setBlock(wall, Blocks.STONE);
            helper.setBlock(placeTarget, Blocks.AIR);
            helper.setBlock(wall.north(2), Blocks.AIR);
            Player placer = GameTestSupport.survivalPlayerLookingAt(helper, wall.north(3), wall);
            placer.setItemInHand(InteractionHand.MAIN_HAND, lavaSource);
            boolean placed =
                    GameTestSupport.useItem(placer, InteractionHand.MAIN_HAND).consumesAction();
            BlockPos cauldronTarget = TARGET.offset(-2, 0, 0);
            helper.setBlock(cauldronTarget, Blocks.CAULDRON);
            boolean filledCauldron =
                    SBFluidLogic.tryPlace(
                            helper.getLevel(),
                            GameTestSupport.hit(helper, cauldronTarget, Direction.UP),
                            lavaSource,
                            ProtectionContext.unownedAutomation(),
                            true);

            GameTestSupport.check(
                    drained.isEmpty(), "Disabled Source Bucket supplied fluid capability output");
            GameTestSupport.check(!placed, "Disabled Source Bucket placed world fluid");
            GameTestSupport.check(!filledCauldron, "Disabled Source Bucket filled a cauldron");
            GameTestSupport.assertBlock(helper, placeTarget, Blocks.AIR);
            GameTestSupport.assertBlock(helper, cauldronTarget, Blocks.CAULDRON);
            GameTestSupport.check(
                    ForgeHooks.getBurnTime(lavaSource, RecipeType.SMELTING) == 0,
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
            boolean sankMilk = BucketState.getAmount(player.getMainHandItem()) != 1000;

            GameTestSupport.check(
                    !sankMilk, "Disabled milk Source Bucket remained an infinite sink");
            GameTestSupport.assertMilk(player.getMainHandItem(), 1000);
            GameTestSupport.assertMilk(player.getOffhandItem(), 1000);

            ItemStack big = GameTestSupport.big8();
            IFluidHandlerItem bigHandler =
                    big.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM)
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Big Bucket exposed no fluid capability"));
            int filled =
                    bigHandler.fill(
                            new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE);

            GameTestSupport.check(filled == 1000, "Source allow list restricted a Big Bucket");
            GameTestSupport.check(
                    ForgeHooks.getBurnTime(big, RecipeType.SMELTING)
                            == FluidBucketItem.LAVA_BUCKET_BURN_TIME_TICKS,
                    "Source allow list disabled Big Bucket lava fuel");

            ServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.set(
                    List.of("minecraft:lava", "missingmod:removed_fluid", "somebuckets:milk"));
            GameTestSupport.check(
                    SBPolicy.allows(Fluids.WATER),
                    "Policy cache changed before an explicit config refresh");

            SBPolicy.refresh(
                    ServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get(), "SBGameTests", true);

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
            ServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.set(original);
            SBPolicy.refresh(
                    ServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get(), "SBGameTests cleanup", true);
        }
    }

    /**
     * No in-game form: guards that a server config whose Source Bucket allowlist is empty allows no
     * fluid and no milk.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_allow_list_disables_all_source_contents(GameTestHelper helper) {
        SBScenarios.empty_allow_list_disables_all_source_contents(helper);
    }

    /**
     * In game: hold a stack of 16 empty Source Buckets and right-click a lava source; the lava
     * disappears, 15 empty Source Buckets stay in hand, and one lava Source Bucket appears in the
     * inventory.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stacked_empty_source_buckets_assign_one(GameTestHelper helper) {
        SBScenarios.stacked_empty_source_buckets_assign_one(helper);
    }
}
