package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.protection.ProtectionAction;
import com.github.crittscott.somebuckets.protection.Protections;
import com.github.crittscott.somebuckets.util.BucketState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.material.Fluids;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** GameTest scenarios for automation. */
final class AutomationScenarios {
    private AutomationScenarios() {}

    private static final BlockPos DISPENSER = new BlockPos(2, 2, 4);
    private static final BlockPos FRONT = DISPENSER.east();

    /**
     * In game: power a dispenser holding an empty Big Bucket that faces a water source; the source
     * disappears and the Big Bucket, still in the dispenser, holds one unit of water.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_big_bucket_collects_world_source(GameTestHelper helper) {
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(
                        helper, DISPENSER, Direction.EAST, GameTestSupport.big8());
        helper.setBlock(FRONT, Blocks.WATER);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            dispenser.getItem(0).is(GameTestSupport.big8().getItem()),
                            "Registered BB behavior replaced the Big Bucket item");
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.WATER, 1000);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.AIR);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding an empty Huge Bucket that faces a water source; the source
     * disappears and the Huge Bucket, still in the dispenser, holds one unit of water.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_huge_bucket_collects_world_source(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.big64();
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        helper.setBlock(FRONT, Blocks.WATER);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            dispenser.getItem(0).is(GameTestSupport.big64().getItem()),
                            "Registered BB behavior replaced the Huge Bucket item");
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.WATER, 1000);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.AIR);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Big Bucket with two units of lava that faces air; lava
     * appears in front and the bucket keeps one unit.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_big_bucket_places_world_fluid_and_consumes_unit(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.LAVA, 2000);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.LAVA, 1000);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.LAVA);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Big Bucket of water with stone in front; no water
     * appears beyond the stone and the bucket keeps its water.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_fluid_does_not_fall_through_solid_front_block(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2000);
        ItemStack before = bucket.copy();
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        BlockPos beyond = FRONT.east();
        helper.setBlock(FRONT, Blocks.STONE);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertSameStack(
                            before,
                            dispenser.getItem(0),
                            "Blocked dispenser fluid placement drained bucket");
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.STONE);
                    GameTestSupport.assertBlock(helper, beyond, Blocks.AIR);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Big Bucket of powder snow with stone in front; no powder
     * snow appears beyond the stone and the bucket keeps both units.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_powder_does_not_fall_through_solid_front_block(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.powder(GameTestSupport.big8(), 2);
        ItemStack before = bucket.copy();
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        BlockPos beyond = FRONT.east();
        helper.setBlock(FRONT, Blocks.STONE);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertSameStack(
                            before,
                            dispenser.getItem(0),
                            "Blocked dispenser powder placement drained bucket");
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.STONE);
                    GameTestSupport.assertBlock(helper, beyond, Blocks.AIR);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a water Source Bucket with stone in front; no water
     * appears beyond the stone and the Source Bucket is unchanged.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_source_does_not_fall_through_solid_front_block(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.fluid(GameTestSupport.source(), Fluids.WATER, 1000);
        ItemStack before = bucket.copy();
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        BlockPos beyond = FRONT.east();
        helper.setBlock(FRONT, Blocks.STONE);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertSameStack(
                            before,
                            dispenser.getItem(0),
                            "Blocked Source Bucket placement changed assignment");
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.STONE);
                    GameTestSupport.assertBlock(helper, beyond, Blocks.AIR);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding an empty Big Bucket that faces a powder snow block; the
     * block goes into the bucket. Power it again; the powder snow is placed back and the bucket is
     * empty.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_big_bucket_round_trips_powder_snow(GameTestHelper helper) {
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(
                        helper, DISPENSER, Direction.EAST, GameTestSupport.big8());
        helper.setBlock(FRONT, Blocks.POWDER_SNOW);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertPowder(dispenser.getItem(0), 1);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.AIR);
                    GameTestSupport.triggerDispenser(helper, DISPENSER);
                });
        helper.runAfterDelay(
                16L,
                () -> {
                    GameTestSupport.assertEmpty(dispenser.getItem(0));
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.POWDER_SNOW);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding an empty Big Bucket that faces a full water cauldron; the
     * cauldron empties into the bucket. Power it again; the cauldron is full again and the bucket
     * empty.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_big_bucket_round_trips_full_cauldron(GameTestHelper helper) {
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(
                        helper, DISPENSER, Direction.EAST, GameTestSupport.big8());
        helper.setBlock(
                FRONT,
                Blocks.WATER_CAULDRON
                        .defaultBlockState()
                        .setValue(LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL));

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.WATER, 1000);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.CAULDRON);
                    GameTestSupport.triggerDispenser(helper, DISPENSER);
                });
        helper.runAfterDelay(
                16L,
                () -> {
                    GameTestSupport.assertEmpty(dispenser.getItem(0));
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.WATER_CAULDRON);
                    GameTestSupport.check(
                            helper.getBlockState(FRONT).getValue(LayeredCauldronBlock.LEVEL)
                                    == LayeredCauldronBlock.MAX_FILL_LEVEL,
                            "Dispenser did not refill the water cauldron completely");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding an empty Source Bucket that faces a lava cauldron; the
     * bucket becomes a lava Source Bucket and the cauldron empties. Power it again; the cauldron
     * fills with lava and the Source Bucket stays assigned to lava.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_source_round_trips_cauldron_without_consumption(GameTestHelper helper) {
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(
                        helper, DISPENSER, Direction.EAST, GameTestSupport.source());
        helper.setBlock(FRONT, Blocks.LAVA_CAULDRON);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.LAVA, 1000);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.CAULDRON);
                    GameTestSupport.triggerDispenser(helper, DISPENSER);
                });
        helper.runAfterDelay(
                16L,
                () -> {
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.LAVA, 1000);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.LAVA_CAULDRON);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding an empty Big Bucket that faces a full powder snow
     * cauldron; the powder snow goes into the bucket. Power it again; the bucket does not put it
     * back in the empty cauldron.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_collects_but_does_not_place_powder_cauldron(GameTestHelper helper) {
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(
                        helper, DISPENSER, Direction.EAST, GameTestSupport.big8());
        helper.setBlock(
                FRONT,
                Blocks.POWDER_SNOW_CAULDRON
                        .defaultBlockState()
                        .setValue(LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL));

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertPowder(dispenser.getItem(0), 1);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.CAULDRON);
                    GameTestSupport.triggerDispenser(helper, DISPENSER);
                });
        helper.runAfterDelay(
                16L,
                () -> {
                    GameTestSupport.assertPowder(dispenser.getItem(0), 1);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.CAULDRON);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a water Source Bucket that faces air; water appears.
     * Remove it and power again; water appears again and the Source Bucket is unchanged.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_source_places_repeatedly_without_consumption(GameTestHelper helper) {
        ItemStack source = GameTestSupport.fluid(GameTestSupport.source(), Fluids.WATER, 1000);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, source);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.WATER, 1000);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.WATER);
                    helper.setBlock(FRONT, Blocks.AIR);
                    GameTestSupport.triggerDispenser(helper, DISPENSER);
                });
        helper.runAfterDelay(
                16L,
                () -> {
                    GameTestSupport.assertFluid(dispenser.getItem(0), Fluids.WATER, 1000);
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.WATER);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a water Source Bucket that faces a water source; the
     * source disappears and the Source Bucket is unchanged.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_assigned_source_takes_matching_world_source(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.fluid(GameTestSupport.source(), Fluids.WATER, 1000);
        ItemStack before = bucket.copy();
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        helper.setBlock(FRONT, Blocks.WATER);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertSameStack(
                            before,
                            dispenser.getItem(0),
                            "Matching dispenser pickup changed Source Bucket assignment");
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.AIR);
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding an empty Source Bucket that faces an adult cow; the bucket
     * becomes a milk Source Bucket and the cow is unharmed.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_empty_source_milks_adult_cow(GameTestHelper helper) {
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(
                        helper, DISPENSER, Direction.EAST, GameTestSupport.source());
        Cow cow = GameTestSupport.spawn(helper, EntityType.COW, FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            dispenser.getItem(0).is(GameTestSupport.source().getItem()),
                            "Registered SB behavior replaced the Source Bucket item");
                    GameTestSupport.assertMilk(dispenser.getItem(0), 1000);
                    GameTestSupport.check(cow.isAlive(), "Dispenser milking removed cow");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding an empty Mob Bucket that faces a pig; the pig disappears
     * and the Mob Bucket in the dispenser holds one pig.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_empty_mob_bucket_captures_one_entity(GameTestHelper helper) {
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, GameTestSupport.mob());
        Pig pig = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            dispenser.getItem(0).is(GameTestSupport.mob().getItem()),
                            "Registered MB behavior replaced the Mob Bucket item");
                    GameTestSupport.check(!pig.isAlive(), "Dispenser-captured pig remained alive");
                    GameTestSupport.check(
                            BucketState.getEntityCount(dispenser.getItem(0)) == 1,
                            "Dispenser Mob Bucket did not store one entity");
                    GameTestSupport.check(
                            BucketState.getCurrentEntityType(dispenser.getItem(0))
                                    == EntityType.PIG,
                            "Dispenser Mob Bucket stored wrong entity type");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding two stacked empty Mob Buckets that faces a pig; the pig is
     * captured, one empty Mob Bucket stays, and the filled one goes to another slot. Power a
     * dispenser holding only that filled bucket; exactly one pig comes out. (The test pig has no AI
     * or gravity so it stays where it is observed.)
     *
     * @param helper the GameTest helper
     */
    static void dispenser_stacked_empty_mob_buckets_settle_one_result_and_release_it(
            GameTestHelper helper) {
        ItemStack buckets = GameTestSupport.mob();
        buckets.setCount(2);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, buckets);
        Pig captured = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);
        captured.setNoAi(true);
        captured.setNoGravity(true);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            !captured.isAlive(), "Stacked Mob Buckets did not capture a pig");
                    int emptyCount = 0;
                    int filledSlot = -1;
                    for (int slot = 0; slot < dispenser.getContainerSize(); slot++) {
                        ItemStack candidate = dispenser.getItem(slot);
                        if (!candidate.is(GameTestSupport.mob().getItem())) continue;
                        if (BucketState.getEntityCount(candidate) == 0) {
                            emptyCount += candidate.getCount();
                        } else {
                            GameTestSupport.check(
                                    candidate.getCount() == 1,
                                    "Dispenser created a multi-count filled Mob Bucket stack");
                            GameTestSupport.check(
                                    filledSlot < 0,
                                    "Dispenser created more than one filled Mob Bucket");
                            filledSlot = slot;
                        }
                    }
                    GameTestSupport.check(
                            emptyCount == 1,
                            "Dispenser did not preserve exactly one empty Mob Bucket");
                    GameTestSupport.check(
                            filledSlot >= 0,
                            "Dispenser did not settle the filled Mob Bucket into its inventory");

                    ItemStack filled = dispenser.removeItemNoUpdate(filledSlot);
                    dispenser.clearContent();
                    dispenser.setItem(0, filled);
                    GameTestSupport.triggerDispenser(helper, DISPENSER);
                });
        helper.runAfterDelay(
                16L,
                () -> {
                    GameTestSupport.assertEmpty(dispenser.getItem(0));
                    List<Pig> released = GameTestSupport.entities(helper, Pig.class, FRONT, 0.75D);
                    GameTestSupport.check(
                            released.size() == 1,
                            "Captured dispenser mob could not be released; got " + released.size());
                    helper.succeed();
                });
    }

    /**
     * In game: fill every dispenser slot with two empty Mob Buckets and power it toward a pig; the
     * pig is captured, the filled Mob Bucket is thrown out of the dispenser because no slot has
     * room, and seventeen empty buckets remain. (The test pig has no AI or gravity so it stays in
     * front.)
     *
     * @param helper the GameTest helper
     */
    static void dispenser_full_inventory_ejects_stacked_bucket_result(GameTestHelper helper) {
        ItemStack buckets = GameTestSupport.mob();
        buckets.setCount(2);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, buckets);
        for (int slot = 1; slot < dispenser.getContainerSize(); slot++) {
            dispenser.setItem(slot, buckets.copy());
        }
        Pig pig = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);
        pig.setNoAi(true);
        pig.setNoGravity(true);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            !pig.isAlive(), "Full dispenser did not capture the target pig");
                    int remainingCount = 0;
                    for (int slot = 0; slot < dispenser.getContainerSize(); slot++) {
                        ItemStack remaining = dispenser.getItem(slot);
                        GameTestSupport.check(
                                remaining.is(GameTestSupport.mob().getItem())
                                        && (remaining.getCount() == 1 || remaining.getCount() == 2)
                                        && BucketState.isEmptyBucket(remaining),
                                "Full dispenser changed an empty-bucket slot unexpectedly");
                        remainingCount += remaining.getCount();
                    }
                    GameTestSupport.check(
                            remainingCount == dispenser.getContainerSize() * 2 - 1,
                            "Full dispenser did not consume exactly one empty Mob Bucket");
                    List<ItemEntity> results =
                            GameTestSupport.entities(helper, ItemEntity.class, FRONT, 4.0D).stream()
                                    .filter(entity ->
                                            entity.getItem().is(GameTestSupport.mob().getItem())
                                                    && BucketState.getEntityCount(entity.getItem())
                                                            == 1)
                                    .toList();
                    GameTestSupport.check(
                            results.size() == 1,
                            "Full dispenser did not eject exactly one filled Mob Bucket");
                    helper.succeed();
                });
    }

    /**
     * In game: give dispensers two stacked empty Big, Huge, Source, Mob, Junk and Trash Buckets,
     * facing water, water, a cow, a pig, a diamond and an emerald; after one pulse each keeps one
     * empty bucket and one separate filled bucket.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_stacked_empty_buckets_settle_each_bucket_family(GameTestHelper helper) {
        BlockPos bigPos = new BlockPos(1, 2, 1);
        BlockPos hugePos = new BlockPos(4, 2, 1);
        BlockPos sourcePos = new BlockPos(7, 2, 1);
        BlockPos mobPos = new BlockPos(1, 2, 5);
        BlockPos junkPos = new BlockPos(4, 2, 5);
        BlockPos trashPos = new BlockPos(7, 2, 5);

        DispenserBlockEntity big =
                stackedDispenser(helper, bigPos, Direction.EAST, GameTestSupport.big8());
        DispenserBlockEntity huge =
                stackedDispenser(helper, hugePos, Direction.EAST, GameTestSupport.big64());
        DispenserBlockEntity source =
                stackedDispenser(helper, sourcePos, Direction.WEST, GameTestSupport.source());
        DispenserBlockEntity mob =
                stackedDispenser(helper, mobPos, Direction.EAST, GameTestSupport.mob());
        DispenserBlockEntity junk =
                stackedDispenser(helper, junkPos, Direction.EAST, GameTestSupport.junk());
        DispenserBlockEntity trash =
                stackedDispenser(helper, trashPos, Direction.WEST, GameTestSupport.trash());

        helper.setBlock(bigPos.east(), Blocks.WATER);
        helper.setBlock(hugePos.east(), Blocks.WATER);
        GameTestSupport.spawn(helper, EntityType.COW, sourcePos.west());
        GameTestSupport.spawn(helper, EntityType.PIG, mobPos.east());
        GameTestSupport.spawnItem(helper, new ItemStack(Items.DIAMOND), junkPos.east());
        GameTestSupport.spawnItem(helper, new ItemStack(Items.EMERALD), trashPos.west());

        GameTestSupport.triggerDispenser(helper, bigPos);
        GameTestSupport.triggerDispenser(helper, hugePos);
        GameTestSupport.triggerDispenser(helper, sourcePos);
        GameTestSupport.triggerDispenser(helper, mobPos);
        GameTestSupport.triggerDispenser(helper, junkPos);
        GameTestSupport.triggerDispenser(helper, trashPos);

        helper.runAfterDelay(
                8L,
                () -> {
                    assertOneEmptyAndOneFilled(big, GameTestSupport.big8().getItem(), "Big Bucket");
                    assertOneEmptyAndOneFilled(
                            huge, GameTestSupport.big64().getItem(), "Huge Bucket");
                    assertOneEmptyAndOneFilled(
                            source, GameTestSupport.source().getItem(), "Source Bucket");
                    assertOneEmptyAndOneFilled(mob, GameTestSupport.mob().getItem(), "Mob Bucket");
                    assertOneEmptyAndOneFilled(
                            junk, GameTestSupport.junk().getItem(), "Junk Bucket");
                    assertOneEmptyAndOneFilled(
                            trash, GameTestSupport.trash().getItem(), "Trash Bucket");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with one pig that faces another pig; the
     * second pig is captured and the bucket holds two.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_nonempty_mob_bucket_captures_matching_entity(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.mob();
        GameTestSupport.addSnapshot(bucket, helper.getLevel(), EntityType.PIG);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        Pig pig = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(!pig.isAlive(), "Compatible pig was not captured");
                    GameTestSupport.check(
                            BucketState.getEntityCount(dispenser.getItem(0)) == 2,
                            "Nonempty Mob Bucket did not accumulate a second pig");
                    GameTestSupport.check(
                            GameTestSupport.entities(helper, Pig.class, FRONT, 0.75D).isEmpty(),
                            "Dispenser released a pig instead of capturing the compatible target");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with eight pigs that faces a pig; nothing
     * happens: the pig stays and none is released.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_full_mob_bucket_does_nothing_when_matching_mob_occupies_front(
            GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.mob();
        for (int i = 0; i < 8; i++)
            GameTestSupport.addSnapshot(bucket, helper.getLevel(), EntityType.PIG);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        Pig pig = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            pig.isAlive(), "Full Mob Bucket removed the occupying pig");
                    GameTestSupport.check(
                            BucketState.getEntityCount(dispenser.getItem(0)) == 8,
                            "Full Mob Bucket released into an occupied block");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with one pig that faces empty space; the pig
     * is released in front and the bucket is empty.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_nonempty_mob_bucket_releases_entity(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.mob();
        GameTestSupport.addSnapshot(bucket, helper.getLevel(), EntityType.PIG);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertEmpty(dispenser.getItem(0));
                    List<Pig> pigs = GameTestSupport.entities(helper, Pig.class, FRONT, 0.75D);
                    GameTestSupport.check(
                            pigs.size() == 1,
                            "Expected one dispenser-released pig, got " + pigs.size());
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with one cod that faces air; a water source
     * appears in front with the cod in it, and the bucket is empty.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_mob_bucket_releases_aquatic_entity_with_water(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.mob();
        GameTestSupport.addSnapshot(bucket, helper.getLevel(), EntityType.COD);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertEmpty(dispenser.getItem(0));
                    GameTestSupport.assertBlock(helper, FRONT, Blocks.WATER);
                    List<Cod> cods = GameTestSupport.entities(helper, Cod.class, FRONT, 0.75D);
                    GameTestSupport.check(
                            cods.size() == 1,
                            "Expected one dispenser-released cod, got " + cods.size());
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with two cod that faces air; one cod is
     * released with its water. Remove that cod and power again; the second cod is released and the
     * bucket is empty.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_mob_bucket_releases_second_aquatic_entity_after_front_is_cleared(
            GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.mob();
        GameTestSupport.addSnapshot(bucket, helper.getLevel(), EntityType.COD);
        GameTestSupport.addSnapshot(bucket, helper.getLevel(), EntityType.COD);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            BucketState.getEntityCount(dispenser.getItem(0)) == 1,
                            "First dispenser release did not consume exactly one cod snapshot");
                    List<Cod> firstRelease =
                            GameTestSupport.entities(helper, Cod.class, FRONT, 0.75D);
                    GameTestSupport.check(
                            firstRelease.size() == 1,
                            "Expected one cod after first dispenser release, got "
                                    + firstRelease.size());
                    firstRelease.forEach(Cod::discard);
                    GameTestSupport.check(
                            GameTestSupport.entities(helper, Cod.class, FRONT, 0.75D).isEmpty(),
                            "First released cod did not clear from the dispenser target");

                    GameTestSupport.triggerDispenser(helper, DISPENSER);
                    helper.runAfterDelay(
                            8L,
                            () -> {
                                GameTestSupport.assertEmpty(dispenser.getItem(0));
                                List<Cod> secondRelease =
                                        GameTestSupport.entities(helper, Cod.class, FRONT, 0.75D);
                                GameTestSupport.check(
                                        secondRelease.size() == 1,
                                        "Expected one cod after second dispenser release, got "
                                                + secondRelease.size());
                                helper.succeed();
                            });
                });
    }

    /**
     * In game: power a dispenser holding a Mob Bucket with a pig that faces a cow; the cow is not
     * captured and no pig is released into the occupied space.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_nonempty_mob_bucket_does_not_capture_another_entity(
            GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.mob();
        GameTestSupport.addSnapshot(bucket, helper.getLevel(), EntityType.PIG);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        Cow cow = GameTestSupport.spawn(helper, EntityType.COW, FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(cow.isAlive(), "Incompatible cow was captured");
                    GameTestSupport.check(
                            BucketState.getEntityCount(dispenser.getItem(0)) == 1,
                            "Occupied front did not preserve stored pig");
                    List<Pig> pigs = GameTestSupport.entities(helper, Pig.class, FRONT, 0.75D);
                    GameTestSupport.check(
                            pigs.isEmpty(), "Dispenser released pig into a mob-occupied block");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with 20 apples that faces 10 dropped apples;
     * the dropped apples disappear and the bucket holds one stack of 30.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_junk_bucket_absorbs_and_merges_front_items(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.junk();
        BucketState.setStoredItems(bucket, List.of(new ItemStack(Items.APPLE, 20)));
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        ItemEntity input = GameTestSupport.spawnItem(helper, new ItemStack(Items.APPLE, 10), FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            dispenser.getItem(0).getItem() == bucket.getItem(),
                            "Dispenser ejected the Junk Bucket itself");
                    GameTestSupport.assertStored(
                            helper, dispenser.getItem(0), new ItemStack(Items.APPLE, 30));
                    GameTestSupport.check(!input.isAlive(), "Absorbed item entity remained alive");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Junk Bucket full of nine different stacks that faces a
     * dropped dirt block; the dirt stays, and the bucket throws nothing out.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_full_junk_bucket_does_not_eject_when_input_is_blocked(
            GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.junk();
        List<ItemStack> stored =
                List.of(
                        new ItemStack(Items.APPLE, 64),
                        new ItemStack(Items.DIAMOND, 64),
                        new ItemStack(Items.EMERALD, 64),
                        new ItemStack(Items.IRON_INGOT, 64),
                        new ItemStack(Items.GOLD_INGOT, 64),
                        new ItemStack(Items.COAL, 64),
                        new ItemStack(Items.REDSTONE, 64),
                        new ItemStack(Items.LAPIS_LAZULI, 64),
                        new ItemStack(Items.QUARTZ, 64));
        BucketState.setStoredItems(bucket, stored);
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        ItemEntity input = GameTestSupport.spawnItem(helper, new ItemStack(Items.DIRT), FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertStored(
                            helper, dispenser.getItem(0), stored.toArray(ItemStack[]::new));
                    GameTestSupport.check(
                            input.isAlive(), "Full Junk Bucket removed blocked input");
                    List<ItemEntity> nearbyItems =
                            GameTestSupport.entities(helper, ItemEntity.class, FRONT, 2.0D);
                    GameTestSupport.check(
                            nearbyItems.size() == 1 && nearbyItems.get(0) == input,
                            "Full Junk Bucket ejected a stored stack while input was blocked");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Trash Bucket with diamonds that faces two dropped stacks
     * of other items; exactly one of them is taken in and the bucket still holds one stack.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_trash_bucket_replaces_one_front_item(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.trash();
        BucketState.setStoredItems(bucket, List.of(new ItemStack(Items.DIAMOND, 5)));
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        ItemEntity first = GameTestSupport.spawnItem(helper, new ItemStack(Items.DIRT, 12), FRONT);
        ItemEntity second =
                GameTestSupport.spawnItem(helper, new ItemStack(Items.EMERALD, 3), FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            dispenser.getItem(0).is(GameTestSupport.trash().getItem()),
                            "Registered storage behavior replaced the Trash Bucket item");
                    List<ItemStack> contents = BucketState.getStoredItems(dispenser.getItem(0));
                    GameTestSupport.check(
                            contents.size() == 1, "Trash Bucket did not retain one stored stack");
                    int removed = (first.isAlive() ? 0 : 1) + (second.isAlive() ? 0 : 1);
                    GameTestSupport.check(
                            removed == 1, "Trash Bucket processed " + removed + " item entities");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with three carrots that faces an adult pig;
     * the pig enters love mode and the bucket keeps two carrots.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_junk_bucket_feeds_one_adult_animal(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.junk();
        BucketState.setStoredItems(bucket, List.of(new ItemStack(Items.CARROT, 3)));
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        Pig pig = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            pig.isInLove(), "Dispenser-fed adult pig did not enter love mode");
                    GameTestSupport.assertStored(
                            helper, dispenser.getItem(0), new ItemStack(Items.CARROT, 2));
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with carrots that faces an adult pig
     * standing on a dropped diamond; the pig is fed and the diamond stays on the ground.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_feeding_precedes_item_collection(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.junk();
        BucketState.setStoredItems(bucket, List.of(new ItemStack(Items.CARROT, 2)));
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        Pig pig = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);
        ItemEntity input = GameTestSupport.spawnItem(helper, new ItemStack(Items.DIAMOND), FRONT);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(pig.isInLove(), "Animal feeding did not take priority");
                    GameTestSupport.assertStored(
                            helper, dispenser.getItem(0), new ItemStack(Items.CARROT));
                    GameTestSupport.check(
                            input.isAlive(), "Item was collected before the animal was fed");
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with carrots that faces a baby pig; the
     * piglet grows a little and one carrot is used.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_junk_bucket_grows_one_baby_animal(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.junk();
        BucketState.setStoredItems(bucket, List.of(new ItemStack(Items.CARROT, 2)));
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        Pig pig = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);
        pig.setAge(-1000);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.check(
                            pig.getAge() > -950, "Dispenser-fed baby pig did not grow enough");
                    GameTestSupport.assertStored(
                            helper, dispenser.getItem(0), new ItemStack(Items.CARROT));
                    helper.succeed();
                });
    }

    /**
     * In game: power a dispenser holding a Junk Bucket with carrots that faces a pig that was just
     * bred; the pig is not fed, and the dispenser does not throw the carrots out instead.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_animal_blocks_junk_bucket_output_when_it_cannot_be_fed(
            GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.junk();
        ItemStack carrots = new ItemStack(Items.CARROT, 2);
        BucketState.setStoredItems(bucket, List.of(carrots));
        DispenserBlockEntity dispenser =
                GameTestSupport.dispenser(helper, DISPENSER, Direction.EAST, bucket);
        Pig pig = GameTestSupport.spawn(helper, EntityType.PIG, FRONT);
        pig.setAge(100);

        GameTestSupport.triggerDispenser(helper, DISPENSER);
        helper.runAfterDelay(
                8L,
                () -> {
                    GameTestSupport.assertStored(helper, dispenser.getItem(0), carrots);
                    GameTestSupport.check(
                            GameTestSupport.entities(helper, ItemEntity.class, FRONT, 4.0D)
                                    .isEmpty(),
                            "Junk Bucket ejected food beside an ineligible animal");
                    helper.succeed();
                });
    }

    /**
     * In game: inside a claim that denies automation, power dispensers that would pick up water,
     * empty a cauldron, feed a pig, throw out a stored diamond, capture a pig and release a pig;
     * none of them changes the world or its bucket.
     *
     * @param helper the GameTest helper
     */
    static void dispenser_claim_denial_preserves_every_automation_path(GameTestHelper helper) {
        BlockPos fluidDispenserPos = new BlockPos(1, 2, 1);
        BlockPos cauldronDispenserPos = new BlockPos(4, 2, 1);
        BlockPos feedingDispenserPos = new BlockPos(7, 2, 1);
        BlockPos ejectionDispenserPos = new BlockPos(1, 2, 5);
        BlockPos captureDispenserPos = new BlockPos(4, 2, 5);
        BlockPos releaseDispenserPos = new BlockPos(7, 2, 5);

        BlockPos fluidFront = fluidDispenserPos.east();
        BlockPos cauldronFront = cauldronDispenserPos.east();
        BlockPos feedingFront = feedingDispenserPos.west();
        BlockPos ejectionFront = ejectionDispenserPos.east();
        BlockPos captureFront = captureDispenserPos.east();
        BlockPos releaseFront = releaseDispenserPos.west();

        ItemStack fluidBucket = GameTestSupport.big8();
        ItemStack cauldronBucket = GameTestSupport.source();
        ItemStack feedingBucket = GameTestSupport.junk();
        BucketState.setStoredItems(feedingBucket, List.of(new ItemStack(Items.CARROT, 2)));
        ItemStack ejectionBucket = GameTestSupport.junk();
        BucketState.setStoredItems(ejectionBucket, List.of(new ItemStack(Items.DIAMOND, 2)));
        ItemStack captureBucket = GameTestSupport.mob();
        ItemStack releaseBucket = GameTestSupport.mob();
        GameTestSupport.addSnapshot(releaseBucket, helper.getLevel(), EntityType.PIG);

        ItemStack fluidBefore = fluidBucket.copy();
        ItemStack cauldronBefore = cauldronBucket.copy();
        ItemStack feedingBefore = feedingBucket.copy();
        ItemStack ejectionBefore = ejectionBucket.copy();
        ItemStack captureBefore = captureBucket.copy();
        ItemStack releaseBefore = releaseBucket.copy();

        DispenserBlockEntity fluidDispenser =
                GameTestSupport.dispenser(helper, fluidDispenserPos, Direction.EAST, fluidBucket);
        DispenserBlockEntity cauldronDispenser =
                GameTestSupport.dispenser(
                        helper, cauldronDispenserPos, Direction.EAST, cauldronBucket);
        DispenserBlockEntity feedingDispenser =
                GameTestSupport.dispenser(
                        helper, feedingDispenserPos, Direction.WEST, feedingBucket);
        DispenserBlockEntity ejectionDispenser =
                GameTestSupport.dispenser(
                        helper, ejectionDispenserPos, Direction.EAST, ejectionBucket);
        DispenserBlockEntity captureDispenser =
                GameTestSupport.dispenser(
                        helper, captureDispenserPos, Direction.EAST, captureBucket);
        DispenserBlockEntity releaseDispenser =
                GameTestSupport.dispenser(
                        helper, releaseDispenserPos, Direction.WEST, releaseBucket);

        helper.setBlock(fluidFront, Blocks.WATER);
        helper.setBlock(
                cauldronFront,
                Blocks.WATER_CAULDRON
                        .defaultBlockState()
                        .setValue(LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL));
        Pig feedingPig = GameTestSupport.spawn(helper, EntityType.PIG, feedingFront);
        Pig capturePig = GameTestSupport.spawn(helper, EntityType.PIG, captureFront);

        Map<BlockPos, BlockPos> expectedTargets =
                Map.of(
                        helper.absolutePos(fluidDispenserPos), helper.absolutePos(fluidFront),
                        helper.absolutePos(cauldronDispenserPos), helper.absolutePos(cauldronFront),
                        helper.absolutePos(feedingDispenserPos), helper.absolutePos(feedingFront),
                        helper.absolutePos(ejectionDispenserPos), helper.absolutePos(ejectionFront),
                        helper.absolutePos(captureDispenserPos), helper.absolutePos(captureFront),
                        helper.absolutePos(releaseDispenserPos), helper.absolutePos(releaseFront));
        Map<BlockPos, Direction> expectedFaces =
                Map.of(
                        helper.absolutePos(fluidDispenserPos), Direction.WEST,
                        helper.absolutePos(cauldronDispenserPos), Direction.WEST,
                        helper.absolutePos(feedingDispenserPos), Direction.EAST,
                        helper.absolutePos(ejectionDispenserPos), Direction.WEST,
                        helper.absolutePos(captureDispenserPos), Direction.WEST,
                        helper.absolutePos(releaseDispenserPos), Direction.EAST);
        Map<BlockPos, ProtectionAction> expectedActions =
                Map.of(
                        helper.absolutePos(fluidDispenserPos), ProtectionAction.FLUID_EDIT,
                        helper.absolutePos(cauldronDispenserPos), ProtectionAction.BLOCK_INTERACT,
                        helper.absolutePos(feedingDispenserPos), ProtectionAction.ENTITY_INTERACT,
                        helper.absolutePos(ejectionDispenserPos), ProtectionAction.ENTITY_RELEASE,
                        helper.absolutePos(captureDispenserPos), ProtectionAction.ENTITY_INTERACT,
                        helper.absolutePos(releaseDispenserPos), ProtectionAction.ENTITY_RELEASE);
        Set<BlockPos> observedSources = new HashSet<>();

        Protections.Registration registration =
                Protections.register((level, actor, action, target, face, held, entity) -> {
                    if (level != helper.getLevel()) return true;
                    BlockPos source = actor.automationSource();
                    if (source == null || !expectedTargets.containsKey(source)) return true;

                    GameTestSupport.check(
                            actor.isAutomation() && actor.player() == null,
                            "Dispenser mutation reached the provider as a player action");
                    GameTestSupport.check(
                            expectedTargets.get(source).equals(target),
                            "Dispenser protection used the wrong target for " + source);
                    GameTestSupport.check(
                            expectedFaces.get(source) == face,
                            "Dispenser protection used the outward face for " + source);
                    GameTestSupport.check(
                            expectedActions.get(source) == action,
                            "Dispenser protection used the wrong action for " + source);
                    observedSources.add(source);
                    return false;
                });

        GameTestSupport.triggerDispenser(helper, fluidDispenserPos);
        GameTestSupport.triggerDispenser(helper, cauldronDispenserPos);
        GameTestSupport.triggerDispenser(helper, feedingDispenserPos);
        GameTestSupport.triggerDispenser(helper, ejectionDispenserPos);
        GameTestSupport.triggerDispenser(helper, captureDispenserPos);
        GameTestSupport.triggerDispenser(helper, releaseDispenserPos);

        helper.runAfterDelay(
                8L,
                () -> {
                    try {
                        GameTestSupport.assertSameStack(
                                fluidBefore,
                                fluidDispenser.getItem(0),
                                "Claim-denied fluid pickup changed its bucket");
                        GameTestSupport.assertSameStack(
                                cauldronBefore,
                                cauldronDispenser.getItem(0),
                                "Claim-denied cauldron pickup changed its bucket");
                        GameTestSupport.assertSameStack(
                                feedingBefore,
                                feedingDispenser.getItem(0),
                                "Claim-denied feeding changed its bucket");
                        GameTestSupport.assertSameStack(
                                ejectionBefore,
                                ejectionDispenser.getItem(0),
                                "Claim-denied ejection changed its bucket");
                        GameTestSupport.assertSameStack(
                                captureBefore,
                                captureDispenser.getItem(0),
                                "Claim-denied capture changed its bucket");
                        GameTestSupport.assertSameStack(
                                releaseBefore,
                                releaseDispenser.getItem(0),
                                "Claim-denied release changed its bucket");

                        GameTestSupport.assertBlock(helper, fluidFront, Blocks.WATER);
                        GameTestSupport.assertBlock(helper, cauldronFront, Blocks.WATER_CAULDRON);
                        GameTestSupport.check(
                                feedingPig.isAlive() && !feedingPig.isInLove(),
                                "Claim-denied feeding changed its target animal");
                        GameTestSupport.check(
                                capturePig.isAlive(),
                                "Claim-denied capture removed its target mob");
                        GameTestSupport.check(
                                GameTestSupport.entities(helper, Pig.class, releaseFront, 0.75D)
                                        .isEmpty(),
                                "Claim-denied release created a mob");
                        GameTestSupport.check(
                                observedSources.equals(expectedTargets.keySet()),
                                "Not every dispenser path reached claim protection: "
                                        + observedSources);
                    } finally {
                        registration.close();
                    }
                    helper.succeed();
                });
    }

    private static DispenserBlockEntity stackedDispenser(
            GameTestHelper helper, BlockPos pos, Direction direction, ItemStack stack) {
        stack.setCount(2);
        return GameTestSupport.dispenser(helper, pos, direction, stack);
    }

    private static void assertOneEmptyAndOneFilled(
            DispenserBlockEntity dispenser, Item item, String description) {
        int emptyCount = 0;
        int filledCount = 0;
        for (int slot = 0; slot < dispenser.getContainerSize(); slot++) {
            ItemStack stack = dispenser.getItem(slot);
            if (!stack.is(item)) continue;
            if (BucketState.isEmptyBucket(stack)) {
                emptyCount += stack.getCount();
            } else {
                GameTestSupport.check(
                        stack.getCount() == 1,
                        description + " result was an illegal multi-count filled stack");
                filledCount++;
            }
        }
        GameTestSupport.check(
                emptyCount == 1, description + " did not leave exactly one empty bucket");
        GameTestSupport.check(
                filledCount == 1, description + " did not settle exactly one filled bucket");
    }
}
