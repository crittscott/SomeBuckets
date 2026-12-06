package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.function.Consumer;

/** Forge GameTests for held transfer behavior. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class TransferGameTests {
    private static final BlockPos TARGET = new BlockPos(4, 2, 4);

    private TransferGameTests() {}

    /**
     * Runs {@link
     * TransferScenarios#big_bucket_assigns_source_and_final_unit_normalizes(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_assigns_source_and_final_unit_normalizes(GameTestHelper helper) {
        TransferScenarios.big_bucket_assigns_source_and_final_unit_normalizes(helper);
    }

    /**
     * Runs {@link
     * TransferScenarios#big_bucket_drains_into_compatible_assigned_source(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_drains_into_compatible_assigned_source(GameTestHelper helper) {
        TransferScenarios.big_bucket_drains_into_compatible_assigned_source(helper);
    }

    /**
     * Runs {@link
     * TransferScenarios#big_bucket_fills_empty_vanilla_bucket_and_loses_one_unit(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_fills_empty_vanilla_bucket_and_loses_one_unit(
            GameTestHelper helper) {
        TransferScenarios.big_bucket_fills_empty_vanilla_bucket_and_loses_one_unit(helper);
    }

    /**
     * Runs {@link TransferScenarios#big_bucket_refuses_filled_vanilla_destination(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_refuses_filled_vanilla_destination(GameTestHelper helper) {
        TransferScenarios.big_bucket_refuses_filled_vanilla_destination(helper);
    }

    /**
     * No in-game form: a mod listening to Forge's item right-click event at a higher priority
     * cancels it with a failure for a player holding an empty bucket in the main hand and a Big
     * Bucket of water in the off hand. Guards that the held transfer skips the canceled event and
     * keeps the earlier listener's result, so neither bucket, the world, nor the ground changes.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(
            template = GameTestSupport.TEMPLATE,
            timeoutTicks = GameTestSupport.SHORT_TIMEOUT,
            batch = "transfer_event_veto",
            setupTicks = 4L)
    public static void earlier_listener_can_veto_foreign_main_hand_transfer(GameTestHelper helper) {
        Player player = airClickPlayer(helper);
        ItemStack vanilla = new ItemStack(Items.BUCKET);
        ItemStack big = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2000);
        ItemStack vanillaBefore = vanilla.copy();
        ItemStack bigBefore = big.copy();
        BlockState blockBefore = helper.getBlockState(TARGET);
        setHands(player, vanilla, big);

        Consumer<PlayerInteractEvent.RightClickItem> listener =
                event -> {
                    if (event.getEntity() == player) {
                        event.setCancellationResult(InteractionResult.FAIL);
                        event.setCanceled(true);
                    }
                };
        PlayerInteractEvent.RightClickItem event =
                new PlayerInteractEvent.RightClickItem(player, InteractionHand.MAIN_HAND);
        MinecraftForge.EVENT_BUS.addListener(
                EventPriority.HIGH, false, PlayerInteractEvent.RightClickItem.class, listener);
        try {
            MinecraftForge.EVENT_BUS.post(event);
        } finally {
            MinecraftForge.EVENT_BUS.unregister(listener);
        }

        GameTestSupport.check(
                event.isCanceled(), "Earlier listener did not cancel the interaction");
        GameTestSupport.check(
                event.getCancellationResult() == InteractionResult.FAIL,
                "Later transfer handling replaced the earlier cancellation result");
        GameTestSupport.assertSameStack(
                vanillaBefore,
                player.getMainHandItem(),
                "Canceled interaction mutated the foreign main-hand bucket");
        GameTestSupport.assertSameStack(
                bigBefore,
                player.getOffhandItem(),
                "Canceled interaction mutated the offhand Big Bucket");
        GameTestSupport.check(
                helper.getBlockState(TARGET).equals(blockBefore),
                "Canceled interaction changed the world block");
        GameTestSupport.check(
                GameTestSupport.entities(helper, ItemEntity.class, TARGET, 3.0D).isEmpty(),
                "Canceled interaction dropped an item into the world");
        helper.succeed();
    }

    /**
     * Runs {@link
     * TransferScenarios#empty_vanilla_main_hand_accepts_big_bucket_offhand_transfer(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_vanilla_main_hand_accepts_big_bucket_offhand_transfer(
            GameTestHelper helper) {
        TransferScenarios.empty_vanilla_main_hand_accepts_big_bucket_offhand_transfer(helper);
    }

    /**
     * Runs {@link
     * TransferScenarios#incompatible_big_and_source_buckets_do_not_transfer(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void incompatible_big_and_source_buckets_do_not_transfer(GameTestHelper helper) {
        TransferScenarios.incompatible_big_and_source_buckets_do_not_transfer(helper);
    }

    /**
     * No in-game form: posts Forge's item right-click event for a player holding an empty bucket in
     * the main hand and a Big Bucket of water in the off hand, facing open air. Guards that the
     * lowest-priority listener runs the transfer and reports it as a consumed, canceled event.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(
            template = GameTestSupport.TEMPLATE,
            timeoutTicks = GameTestSupport.SHORT_TIMEOUT,
            batch = "transfer_event_success",
            setupTicks = 4L)
    public static void lowest_priority_foreign_main_hand_transfer_still_succeeds(
            GameTestHelper helper) {
        Player player = airClickPlayer(helper);
        ItemStack vanilla = new ItemStack(Items.BUCKET);
        ItemStack big = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2000);
        setHands(player, vanilla, big);

        PlayerInteractEvent.RightClickItem event =
                new PlayerInteractEvent.RightClickItem(player, InteractionHand.MAIN_HAND);
        MinecraftForge.EVENT_BUS.post(event);

        GameTestSupport.check(
                event.isCanceled(),
                "Successful foreign-main-hand transfer did not consume the event");
        GameTestSupport.check(
                event.getCancellationResult().consumesAction(),
                "Successful foreign-main-hand transfer did not report a consuming result");
        GameTestSupport.check(
                player.getMainHandItem().is(Items.WATER_BUCKET),
                "Event-bus transfer did not fill the foreign main-hand bucket");
        GameTestSupport.assertFluid(player.getOffhandItem(), Fluids.WATER, 1000);
        helper.succeed();
    }

    /**
     * Runs {@link
     * TransferScenarios#settlement_overflow_fills_inventory_before_dropping(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void settlement_overflow_fills_inventory_before_dropping(GameTestHelper helper) {
        TransferScenarios.settlement_overflow_fills_inventory_before_dropping(helper);
    }

    /**
     * Runs {@link TransferScenarios#source_bucket_fills_big_bucket_to_capacity(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_bucket_fills_big_bucket_to_capacity(GameTestHelper helper) {
        TransferScenarios.source_bucket_fills_big_bucket_to_capacity(helper);
    }

    /**
     * Runs {@link
     * TransferScenarios#source_bucket_fills_vanilla_bucket_without_consumption(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_bucket_fills_vanilla_bucket_without_consumption(
            GameTestHelper helper) {
        TransferScenarios.source_bucket_fills_vanilla_bucket_without_consumption(helper);
    }

    /**
     * Runs {@link TransferScenarios#vanilla_bucket_assigns_source_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void vanilla_bucket_assigns_source_bucket(GameTestHelper helper) {
        TransferScenarios.vanilla_bucket_assigns_source_bucket(helper);
    }

    /**
     * Runs {@link
     * TransferScenarios#vanilla_fluid_refuses_full_big_bucket_without_mutation(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void vanilla_fluid_refuses_full_big_bucket_without_mutation(
            GameTestHelper helper) {
        TransferScenarios.vanilla_fluid_refuses_full_big_bucket_without_mutation(helper);
    }

    /**
     * Runs {@link TransferScenarios#vanilla_milk_adds_to_compatible_big_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void vanilla_milk_adds_to_compatible_big_bucket(GameTestHelper helper) {
        TransferScenarios.vanilla_milk_adds_to_compatible_big_bucket(helper);
    }

    /**
     * Runs {@link TransferScenarios#vanilla_water_fills_empty_big_bucket(GameTestHelper)}.
     *
     * @param helper the GameTest context for the scenario
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void vanilla_water_fills_empty_big_bucket(GameTestHelper helper) {
        TransferScenarios.vanilla_water_fills_empty_big_bucket(helper);
    }

    private static Player airClickPlayer(GameTestHelper helper) {
        Player player = GameTestSupport.survivalPlayer(helper, new BlockPos(2, 2, 2));
        for (int z = 3; z <= 7; z++) {
            helper.setBlock(new BlockPos(2, 3, z), Blocks.AIR);
            helper.setBlock(new BlockPos(2, 4, z), Blocks.AIR);
        }
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        GameTestSupport.check(
                player.pick(player.getBlockReach(), 1.0F, false).getType() == HitResult.Type.MISS,
                "Air-click transfer fixture raytrace did not miss");
        return player;
    }

    private static void setHands(Player player, ItemStack main, ItemStack off) {
        player.setItemInHand(InteractionHand.MAIN_HAND, main);
        player.setItemInHand(InteractionHand.OFF_HAND, off);
    }
}
