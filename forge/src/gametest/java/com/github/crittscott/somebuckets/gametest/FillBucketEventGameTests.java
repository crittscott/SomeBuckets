package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.item.BBItem;
import com.github.crittscott.somebuckets.item.SBItem;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.player.FillBucketEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Coverage for the player world-use {@code FillBucketEvent} contract: fires exactly once per
 * supported world/cauldron interaction, at the position that will actually be mutated, with only
 * cancellation honored. Capability transactions and native powder-block output do not post it. See
 * {@code ForgeBucketOperations.beforeWorldBucketUse}.
 */
public final class FillBucketEventGameTests {
    private static final BlockPos TARGET = new BlockPos(4, 2, 4);

    private FillBucketEventGameTests() {}

    /** Registers {@code listener}, runs {@code action}, and always unregisters it afterward. */
    private static void withFillBucketListener(
            Predicate<FillBucketEvent> listener, Runnable action) {
        var registration = FillBucketEvent.BUS.addListener(listener);
        try {
            action.run();
        } finally {
            FillBucketEvent.BUS.removeListener(registration);
        }
    }

    private static boolean cancelling(FillBucketEvent event) {
        return true;
    }

    private static Predicate<FillBucketEvent> allowing(ItemStack result) {
        return event -> {
            event.setFilledBucket(result);
            event.setResult(Result.ALLOW);
            return false;
        };
    }

    private static boolean denying(FillBucketEvent event) {
        event.setResult(Result.DENY);
        return false;
    }

    private static Predicate<FillBucketEvent> capturing(List<BlockPos> captured) {
        return event -> {
            if (event.getTarget() instanceof BlockHitResult bhr) captured.add(bhr.getBlockPos());
            return false;
        };
    }

    /**
     * No in-game form: only a mod listening to Forge's FillBucketEvent can observe it. Guards that
     * a listener canceling the event stops an empty Big Bucket used on a water source: the bucket
     * stays empty and the water stays.
     *
     * @param helper the GameTest helper
     */
    public static void cancelled_event_prevents_big_bucket_take(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.big8();
        BBItem item = (BBItem) bucket.getItem();
        helper.setBlock(TARGET, Blocks.WATER);
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);

        withFillBucketListener(
                FillBucketEventGameTests::cancelling,
                () -> item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND));

        GameTestSupport.assertEmpty(bucket);
        GameTestSupport.assertBlock(helper, TARGET, Blocks.WATER);
        helper.succeed();
    }

    /**
     * No in-game form: only a mod listening to Forge's FillBucketEvent can observe it. Guards that
     * a listener canceling the event stops a water Source Bucket used on a fence: the fence is not
     * waterlogged and the bucket is unchanged.
     *
     * @param helper the GameTest helper
     */
    public static void cancelled_event_prevents_source_bucket_place(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.fluid(GameTestSupport.source(), Fluids.WATER, 1000);
        ItemStack before = bucket.copy();
        SBItem item = (SBItem) bucket.getItem();
        helper.setBlock(TARGET, Blocks.OAK_FENCE);
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);

        withFillBucketListener(
                FillBucketEventGameTests::cancelling,
                () -> item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND));

        GameTestSupport.assertSameStack(
                before, bucket, "Cancelled placement mutated the Source Bucket");
        GameTestSupport.assertBlock(helper, TARGET, Blocks.OAK_FENCE);
        GameTestSupport.check(
                helper.getBlockState(TARGET).getFluidState().isEmpty(),
                "Cancelled placement waterlogged the fence anyway");
        helper.succeed();
    }

    /**
     * No in-game form: returns an ALLOW result with a listener-supplied bucket and verifies it is
     * ignored, so normal Some Buckets dispatch still decides the interaction.
     *
     * @param helper the GameTest helper
     */
    public static void allow_result_uses_normal_bucket_dispatch(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.big8();
        BBItem item = (BBItem) bucket.getItem();
        helper.setBlock(TARGET, Blocks.WATER);
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);

        withFillBucketListener(
                allowing(new ItemStack(Items.WATER_BUCKET)),
                () -> item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND));

        GameTestSupport.check(
                player.getItemInHand(InteractionHand.MAIN_HAND) == bucket,
                "ALLOW result replaced the held Big Bucket");
        GameTestSupport.assertFluid(bucket, Fluids.WATER, 1000);
        GameTestSupport.check(
                !player.getInventory().contains(new ItemStack(Items.WATER_BUCKET)),
                "ALLOW result's listener-supplied bucket reached the inventory");
        GameTestSupport.assertBlock(helper, TARGET, Blocks.AIR);
        helper.succeed();
    }

    /**
     * No in-game form: only a mod listening to Forge's FillBucketEvent can observe it. Guards that
     * a DENY result without cancellation leaves the use to proceed normally: an empty Big Bucket
     * still takes the water source.
     *
     * @param helper the GameTest helper
     */
    public static void non_canceling_deny_uses_normal_bucket_dispatch(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.big8();
        BBItem item = (BBItem) bucket.getItem();
        helper.setBlock(TARGET, Blocks.WATER);
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);

        withFillBucketListener(
                FillBucketEventGameTests::denying,
                () -> item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND));

        GameTestSupport.assertFluid(bucket, Fluids.WATER, 1000);
        GameTestSupport.assertBlock(helper, TARGET, Blocks.AIR);
        helper.succeed();
    }

    /**
     * No in-game form: only a mod listening to Forge's FillBucketEvent can observe it. Guards that
     * a Big Bucket holding four units of water aimed at lava, which it cannot take, posts exactly
     * one event at the position it then places into (the fence below, which ends waterlogged)
     * rather than at the lava.
     *
     * @param helper the GameTest helper
     */
    public static void partial_bucket_posts_event_at_place_target_when_take_impossible(
            GameTestHelper helper) {
        BlockPos fallback = TARGET.below();
        ItemStack bucket = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 4000);
        BBItem item = (BBItem) bucket.getItem();
        helper.setBlock(TARGET, Blocks.LAVA);
        helper.setBlock(fallback, Blocks.OAK_FENCE);
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        List<BlockPos> captured = new ArrayList<>();

        withFillBucketListener(
                capturing(captured),
                () -> item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND));

        GameTestSupport.check(
                captured.size() == 1,
                "Expected exactly one FillBucketEvent, got " + captured.size());
        GameTestSupport.check(
                captured.get(0).equals(helper.absolutePos(fallback)),
                "Event posted at "
                        + captured.get(0)
                        + " instead of the actual place target "
                        + fallback);
        GameTestSupport.assertBlock(helper, TARGET, Blocks.LAVA);
        GameTestSupport.assertBlock(helper, fallback, Blocks.OAK_FENCE);
        GameTestSupport.check(
                helper.getBlockState(fallback).getFluidState().isSource(),
                "Fence below the unreachable lava was not waterlogged by the fallback placement");
        GameTestSupport.assertFluid(bucket, Fluids.WATER, 3000);
        helper.succeed();
    }

    /**
     * No in-game form: only a mod listening to Forge's FillBucketEvent can observe it. Guards that
     * a full Big Bucket aimed at the side of a stone block posts exactly one event at the air block
     * in front of that face, where the water is placed.
     *
     * @param helper the GameTest helper
     */
    public static void full_bucket_placement_posts_event_at_fallthrough_neighbor(
            GameTestHelper helper) {
        BlockPos neighbor = TARGET.north();
        ItemStack bucket = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 8000);
        BBItem item = (BBItem) bucket.getItem();
        helper.setBlock(TARGET, Blocks.STONE);
        helper.setBlock(neighbor, Blocks.AIR);
        helper.setBlock(TARGET.north(2), Blocks.AIR);
        Player player = GameTestSupport.survivalPlayerLookingAt(helper, TARGET.north(3), TARGET);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        List<BlockPos> captured = new ArrayList<>();

        withFillBucketListener(
                capturing(captured),
                () -> item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND));

        GameTestSupport.check(
                captured.size() == 1,
                "Expected exactly one FillBucketEvent, got " + captured.size());
        GameTestSupport.check(
                captured.get(0).equals(helper.absolutePos(neighbor)),
                "Event posted at "
                        + captured.get(0)
                        + " instead of the fall-through neighbor "
                        + neighbor);
        GameTestSupport.assertBlock(helper, TARGET, Blocks.STONE);
        GameTestSupport.assertBlock(helper, neighbor, Blocks.WATER);
        GameTestSupport.assertFluid(bucket, Fluids.WATER, 7000);
        helper.succeed();
    }

    /**
     * No in-game form: only a mod listening to Forge's FillBucketEvent can observe it. Guards that
     * placing powder snow from a Big Bucket on top of a stone block posts no fill-bucket event,
     * since powder output is a block placement with its own events.
     *
     * @param helper the GameTest helper
     */
    public static void powder_snow_output_uses_block_place_event_instead_of_fill_bucket_event(
            GameTestHelper helper) {
        BlockPos placeTarget = TARGET.above();
        ItemStack bucket = GameTestSupport.powder(GameTestSupport.big8(), 1);
        helper.setBlock(TARGET, Blocks.STONE);
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above(2));
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        List<BlockPos> captured = new ArrayList<>();

        withFillBucketListener(
                capturing(captured),
                () ->
                        bucket.useOn(
                                new UseOnContext(
                                        player,
                                        InteractionHand.MAIN_HAND,
                                        GameTestSupport.hit(helper, TARGET, Direction.UP))));

        GameTestSupport.check(
                captured.isEmpty(),
                "Powder-snow block output posted FillBucketEvent instead of using block placement hooks");
        GameTestSupport.assertBlock(helper, TARGET, Blocks.STONE);
        GameTestSupport.assertBlock(helper, placeTarget, Blocks.POWDER_SNOW);
        GameTestSupport.assertEmpty(bucket);
        helper.succeed();
    }

    /**
     * No in-game form: only a mod listening to Forge's FillBucketEvent can observe it. Guards that
     * an empty Source Bucket used on a lava source posts exactly one event at the source, then
     * assigns itself to lava and removes the source.
     *
     * @param helper the GameTest helper
     */
    public static void source_bucket_block_interaction_posts_event_through_use(
            GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.source();
        SBItem item = (SBItem) bucket.getItem();
        helper.setBlock(TARGET, Blocks.LAVA);
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        List<BlockPos> captured = new ArrayList<>();

        withFillBucketListener(
                capturing(captured),
                () -> item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND));

        GameTestSupport.check(
                captured.size() == 1,
                "Source Bucket block interaction did not post FillBucketEvent through use()");
        GameTestSupport.check(
                captured.get(0).equals(helper.absolutePos(TARGET)),
                "Event posted at " + captured.get(0) + " instead of " + TARGET);
        GameTestSupport.assertFluid(bucket, Fluids.LAVA, 1000);
        GameTestSupport.assertBlock(helper, TARGET, Blocks.AIR);
        helper.succeed();
    }

    /**
     * No in-game form: drains a block fluid capability and verifies {@code use()} leaves the tank
     * to {@code useOn}, which drains it without posting Forge FillBucketEvent.
     *
     * @param helper the GameTest helper
     */
    public static void capability_drain_runs_from_use_on_without_fill_bucket_event(
            GameTestHelper helper) {
        GameTestSupport.SidedFluidBlockEntity tank =
                GameTestSupport.fluidTank(
                        helper, TARGET, Direction.UP, 4000, new StoredFluid(Fluids.WATER, 2000));
        ItemStack bucket = GameTestSupport.big8();
        BBItem item = (BBItem) bucket.getItem();
        Player player = GameTestSupport.survivalPlayerLookingDown(helper, TARGET.above());
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        List<BlockPos> captured = new ArrayList<>();

        withFillBucketListener(
                capturing(captured),
                () -> {
                    item.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
                    GameTestSupport.assertEmpty(bucket);
                    item.useOn(
                            new UseOnContext(
                                    player,
                                    InteractionHand.MAIN_HAND,
                                    GameTestSupport.hit(helper, TARGET, Direction.UP)));
                });

        GameTestSupport.check(
                captured.isEmpty(), "Capability-mediated drain posted FillBucketEvent");
        GameTestSupport.assertFluid(bucket, Fluids.WATER, 1000);
        GameTestSupport.check(
                tank.contents().amount() == 1000,
                "Capability drain did not remove exactly one bucket volume");
        helper.succeed();
    }
}
