package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.register.ModDataComponentTypes;
import com.github.crittscott.somebuckets.util.BucketState;
import com.github.crittscott.somebuckets.util.StoredFluid;
import com.mojang.authlib.GameProfile;

import io.netty.channel.embedded.EmbeddedChannel;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.FilledBucketTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import javax.annotation.Nullable;

/** Supplies vanilla and loader-neutral setup and assertions to both GameTest suites. */
abstract class SharedGameTestSupport {
    /** Short timeout. */
    static final int SHORT_TIMEOUT = 20;

    /** A full stack of empty Some Buckets, the most a player can hold in one slot. */
    static final int STACKED_EMPTIES = 16;
    /** World timeout. */

    static final int WORLD_TIMEOUT = 40;
    /** Creates shared game test support. */

    protected SharedGameTestSupport() {}
    /**
     * Check.
     *
     * @param condition the condition
     * @param message the message
     */

    static void check(boolean condition, String message) {
        if (!condition) throw new GameTestAssertException(message);
    }
    /**
     * Fluid.
     *
     * @param stack the item stack
     * @param fluid the fluid
     * @param amount the amount
     * @return the stack with stored fluid
     */

    static ItemStack fluid(ItemStack stack, Fluid fluid, int amount) {
        BucketState.setStoredFluid(stack, new StoredFluid(fluid, amount, null));
        return stack;
    }
    /**
     * Milk.
     *
     * @param stack the item stack
     * @param amount the amount
     * @return the stack with stored milk
     */

    static ItemStack milk(ItemStack stack, int amount) {
        BucketState.setMilkAmount(stack, amount);
        return stack;
    }
    /**
     * Powder.
     *
     * @param stack the item stack
     * @param units the units
     * @return the stack with stored powder snow
     */

    static ItemStack powder(ItemStack stack, int units) {
        BucketState.setPowderUnits(stack, units);
        return stack;
    }
    /**
     * Checks empty.
     *
     * @param stack the item stack
     */

    static void assertEmpty(ItemStack stack) {
        check(BucketState.isEmptyBucket(stack), "Expected empty bucket, got " + stack);
        check(
                BucketState.getMode(stack) == BucketState.Mode.NONE,
                "Expected mode none, got " + BucketState.getMode(stack));
    }

    /** Asserts the stack carries no bucket-state component and reports as an empty bucket.
     *
     * @param context the protection context
     * @param stack the item stack
     */
    static void assertNoBucketState(ItemStack stack, String context) {
        check(BucketState.isEmptyBucket(stack), context + ": expected empty bucket, got " + stack);
        check(
                !stack.has(ModDataComponentTypes.FLUID_CONTENT)
                        && !stack.has(ModDataComponentTypes.MILK_AMOUNT)
                        && !stack.has(ModDataComponentTypes.POWDER_UNITS)
                        && !stack.has(ModDataComponentTypes.CAPTURED_MOBS)
                        && !stack.has(ModDataComponentTypes.JUNK_CONTENTS),
                context + ": a bucket-state component is still present on " + stack);
    }
    /**
     * Checks fluid.
     *
     * @param stack the item stack
     * @param fluid the fluid
     * @param amount the amount
     */

    static void assertFluid(ItemStack stack, Fluid fluid, int amount) {
        StoredFluid stored = BucketState.getStoredFluid(stack);
        check(
                BucketState.getMode(stack) == BucketState.Mode.FLUID,
                "Expected fluid mode, got " + BucketState.getMode(stack));
        check(!stored.isEmpty(), "Expected fluid, got empty StoredFluid");
        check(stored.fluid() == fluid, "Expected fluid " + fluid + ", got " + stored.fluid());
        check(stored.amount() == amount, "Expected " + amount + " mB, got " + stored.amount());
    }
    /**
     * Checks milk.
     *
     * @param stack the item stack
     * @param amount the amount
     */

    static void assertMilk(ItemStack stack, int amount) {
        check(
                BucketState.getMode(stack) == BucketState.Mode.MILK,
                "Expected milk mode, got " + BucketState.getMode(stack));
        check(
                BucketState.getAmount(stack) == amount,
                "Expected " + amount + " mB of milk, got " + BucketState.getAmount(stack));
    }
    /**
     * Checks powder.
     *
     * @param stack the item stack
     * @param units the units
     */

    static void assertPowder(ItemStack stack, int units) {
        check(
                BucketState.getMode(stack) == BucketState.Mode.POWDER_SNOW,
                "Expected powder_snow mode, got " + BucketState.getMode(stack));
        check(
                BucketState.getPowderUnits(stack) == units,
                "Expected " + units + " powder units, got " + BucketState.getPowderUnits(stack));
    }
    /**
     * Checks same stack.
     *
     * @param expected the expected
     * @param actual the actual
     * @param message the message
     */

    static void assertSameStack(ItemStack expected, ItemStack actual, String message) {
        boolean same =
                expected.getCount() == actual.getCount()
                        && ItemStack.isSameItemSameComponents(expected, actual);
        check(same, message + "; expected=" + expected + ", actual=" + actual);
    }
    /**
     * Copies custom data.
     *
     * @param stack the item stack
     * @return a copy of the custom data, or null when absent
     */

    @Nullable
    static CompoundTag copyCustomData(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }
    /**
     * Updates custom data.
     *
     * @param stack the item stack
     * @param updater the updater
     */

    static void updateCustomData(ItemStack stack, Consumer<CompoundTag> updater) {
        CompoundTag tag = copyCustomData(stack);
        if (tag == null) tag = new CompoundTag();
        updater.accept(tag);
        if (tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }

    /**
     * Asserts that the stack of {@link #STACKED_EMPTIES} empty {@code item} buckets the player held
     * in {@code hand} filled exactly one: the hand keeps the other empties, and the inventory holds
     * exactly one {@code item} with content, a single bucket, which is returned.
      *
      * @param hand the hand
      * @param item the item
      * @param player the player
      * @return the result of assert one filled from stack
     */
    static ItemStack assertOneFilledFromStack(Player player, InteractionHand hand, Item item) {
        ItemStack held = player.getItemInHand(hand);
        check(
                held.is(item)
                        && BucketState.isEmptyBucket(held)
                        && held.getCount() == STACKED_EMPTIES - 1,
                "Expected "
                        + (STACKED_EMPTIES - 1)
                        + " empty "
                        + item
                        + " left in hand, got "
                        + held);
        ItemStack filled = ItemStack.EMPTY;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack candidate = inventory.getItem(slot);
            if (!candidate.is(item) || BucketState.isEmptyBucket(candidate)) continue;
            check(
                    filled.isEmpty(),
                    "More than one filled " + item + " in inventory: " + filled + ", " + candidate);
            filled = candidate;
        }
        check(
                filled.getCount() == 1,
                "Expected one filled " + item + " in inventory, got " + filled);
        return filled;
    }
    /**
     * Checks stored.
     *
     * @param helper the GameTest helper
     * @param bucket the bucket
     * @param expected the expected
     */

    static void assertStored(GameTestHelper helper, ItemStack bucket, ItemStack... expected) {
        List<ItemStack> actual = BucketState.getStoredItems(bucket);
        check(
                actual.size() == expected.length,
                "Expected "
                        + expected.length
                        + " stored stacks, got "
                        + actual.size()
                        + ": "
                        + actual);
        for (int i = 0; i < expected.length; i++) {
            assertSameStack(expected[i], actual.get(i), "Stored stack mismatch at index " + i);
        }
    }
    /**
     * Hit.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @param face the targeted face
     * @return the block hit result
     */

    static BlockHitResult hit(GameTestHelper helper, BlockPos relative, Direction face) {
        BlockPos absolute = helper.absolutePos(relative);
        return new BlockHitResult(Vec3.atCenterOf(absolute), face, absolute, false);
    }
    /**
     * Survival player.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @return the player
     */

    static Player survivalPlayer(GameTestHelper helper, BlockPos relative) {
        return serverPlayer(helper, relative);
    }
    /**
     * Server player.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @return the server player
     */

    static ServerPlayer serverPlayer(GameTestHelper helper, BlockPos relative) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player =
                new ServerPlayer(
                        level.getServer(),
                        level,
                        new GameProfile(UUID.randomUUID(), "sb-gametest"),
                        ClientInformation.createDefault());
        // Feet on the block floor, as a standing player; centered vertically, a player two blocks
        // above the floor of the test area would have its eye inside the barrier ceiling.
        Vec3 position = Vec3.atBottomCenterOf(helper.absolutePos(relative));
        player.setPos(position.x, position.y, position.z);
        return player;
    }

    /**
     * Creates a synthetic player with the minimal packet connection needed by effect synchronization.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @return the connected synthetic player
     */
    // This 1.21.1 registry-aware packet fixture preserves the registry context required by its
    // component codec.
    @SuppressWarnings("deprecation")
    static ServerPlayer connectedServerPlayer(GameTestHelper helper, BlockPos relative) {
        ServerLevel level = helper.getLevel();
        CommonListenerCookie cookie =
                CommonListenerCookie.createInitial(
                        new GameProfile(UUID.randomUUID(), "sb-connected-gametest"), false);
        ServerPlayer player =
                new ServerPlayer(
                        level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());

        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        ServerGamePacketListenerImpl listener =
                new ServerGamePacketListenerImpl(level.getServer(), connection, player, cookie);
        connection.setupInboundProtocol(
                GameProtocols.SERVERBOUND_TEMPLATE.bind(
                        RegistryFriendlyByteBuf.decorator(level.getServer().registryAccess())),
                listener);

        Vec3 position = Vec3.atBottomCenterOf(helper.absolutePos(relative));
        player.setPos(position.x, position.y, position.z);
        return player;
    }

    /** A survival player at {@code aboveTarget} looking straight down.
     *
     * @param aboveTarget the above target
     * @return the result of survival player looking down
      *
      * @param helper the GameTest helper
     */
    static Player survivalPlayerLookingDown(GameTestHelper helper, BlockPos aboveTarget) {
        Player player = survivalPlayer(helper, aboveTarget);
        player.setXRot(90.0F);
        return player;
    }

    /** A synthetic player aimed at a known block, with the resulting ray trace checked up front.
     *
     * @param playerPosition the player position
     * @param target the target
     * @return the result of survival player looking at
      *
      * @param helper the GameTest helper
     */
    static Player survivalPlayerLookingAt(
            GameTestHelper helper, BlockPos playerPosition, BlockPos target) {
        Player player = survivalPlayer(helper, playerPosition);
        BlockPos absoluteTarget = helper.absolutePos(target);
        aimAt(player, Vec3.atCenterOf(absoluteTarget));
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        check(
                hit instanceof BlockHitResult blockHit
                        && blockHit.getBlockPos().equals(absoluteTarget),
                "Player ray trace hit " + describe(player, hit) + " instead of " + absoluteTarget);
        return player;
    }

    /** A synthetic player aimed through a cleared vertical column, guaranteeing an air use.
     *
     * @param playerPosition the player position
     * @return the result of survival player looking at air
      *
      * @param helper the GameTest helper
     */
    static Player survivalPlayerLookingAtAir(GameTestHelper helper, BlockPos playerPosition) {
        for (int offset = 0; offset <= 8; offset++) {
            helper.setBlock(playerPosition.above(offset), Blocks.AIR);
        }
        Player player = survivalPlayer(helper, playerPosition);
        aimAt(player, Vec3.atCenterOf(helper.absolutePos(playerPosition.above(8))));
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        check(
                hit.getType() == HitResult.Type.MISS,
                "Air-use player ray trace unexpectedly hit " + hit);
        return player;
    }

    private static String describe(Player player, HitResult hit) {
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() == HitResult.Type.MISS)
            return hit.getType().toString();
        return player.level().getBlockState(blockHit.getBlockPos())
                + " at "
                + blockHit.getBlockPos()
                + " face "
                + blockHit.getDirection();
    }

    private static void aimAt(Player player, Vec3 target) {
        Vec3 eye = player.getEyePosition();
        double deltaX = target.x - eye.x;
        double deltaY = target.y - eye.y;
        double deltaZ = target.z - eye.z;
        double horizontal = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        double degrees = 180.0D / Math.PI;
        float yaw = (float) (Math.atan2(deltaZ, deltaX) * degrees) - 90.0F;
        player.setYRot(yaw);
        // A living entity's view ray follows its head yaw, not its body yaw.
        player.setYHeadRot(yaw);
        player.setXRot((float) -(Math.atan2(deltaY, horizontal) * degrees));
    }
    /**
     * Spawn.
     *
     * @param <T> the entity type
     * @param helper the GameTest helper
     * @param type the type
     * @param relative the position relative to the test
     * @return the spawned entity
     */

    static <T extends Entity> T spawn(
            GameTestHelper helper, EntityType<T> type, BlockPos relative) {
        ServerLevel level = helper.getLevel();
        T entity = Objects.requireNonNull(type.create(level), "Could not create entity " + type);
        Vec3 position = Vec3.atCenterOf(helper.absolutePos(relative));
        entity.moveTo(position.x, position.y, position.z, 0.0F, 0.0F);
        check(level.addFreshEntity(entity), "Could not add entity " + type);
        return entity;
    }
    /**
     * Spawn item.
     *
     * @param helper the GameTest helper
     * @param stack the item stack
     * @param relative the position relative to the test
     * @return the spawned item entity
     */

    static ItemEntity spawnItem(GameTestHelper helper, ItemStack stack, BlockPos relative) {
        Vec3 position = Vec3.atCenterOf(helper.absolutePos(relative));
        ItemEntity entity =
                new ItemEntity(helper.getLevel(), position.x, position.y, position.z, stack);
        check(helper.getLevel().addFreshEntity(entity), "Could not add item entity " + stack);
        return entity;
    }
    /**
     * Entities.
     *
     * @param <T> the entity type
     * @param helper the GameTest helper
     * @param type the type
     * @param relative the position relative to the test
     * @param radius the radius
     * @return the matching entities
     */

    static <T extends Entity> List<T> entities(
            GameTestHelper helper, Class<T> type, BlockPos relative, double radius) {
        Vec3 center = Vec3.atCenterOf(helper.absolutePos(relative));
        return helper.getLevel()
                .getEntitiesOfClass(
                        type, new AABB(center, center).inflate(radius), Entity::isAlive);
    }
    /**
     * Dispenser.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @param facing the facing
     * @param stack the item stack
     * @return the dispenser block entity
     */

    static DispenserBlockEntity dispenser(
            GameTestHelper helper, BlockPos relative, Direction facing, ItemStack stack) {
        helper.setBlock(
                relative,
                Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, facing));
        DispenserBlockEntity dispenser =
                Objects.requireNonNull(
                        (DispenserBlockEntity) helper.getBlockEntity(relative),
                        "Dispenser block entity was not created");
        dispenser.setItem(0, stack);
        return dispenser;
    }
    /**
     * Trigger dispenser.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     */

    static void triggerDispenser(GameTestHelper helper, BlockPos relative) {
        helper.pulseRedstone(relative.above(), 2L);
    }
    /**
     * Checks block.
     *
     * @param helper the GameTest helper
     * @param relative the position relative to the test
     * @param block the block
     */

    static void assertBlock(GameTestHelper helper, BlockPos relative, Block block) {
        Block actual = helper.getBlockState(relative).getBlock();
        check(actual == block, "Expected " + block + " at " + relative + ", got " + actual);
    }

    /**
     * Runs the held item's own {@code use} as the server does once the loader's item-use event has
     * passed: a stack the use returns in place of the held one replaces it in the hand.
      *
      * @param hand the hand
      * @param player the player
      * @return the result of use held item
     */
    static InteractionResult useHeldItem(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        InteractionResultHolder<ItemStack> result = held.use(player.level(), player, hand);
        if (result.getObject() != held) player.setItemInHand(hand, result.getObject());
        return result.getResult();
    }

    /**
     * Dispatches a player's right-click on a block as vanilla does for a player whose block use is
     * skipped (sneaking with an item in hand, or a block that does nothing on use): the held item's
     * {@code useOn}, then, when that passes, {@link GameTestSupport#useItem}. The loader's
     * block-use event and the block's own use do not run.
      *
      * @param hand the hand
      * @param hit the block hit result
      * @param player the player
      * @return the result of click block
     */
    static InteractionResult clickBlock(Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result =
                player.getItemInHand(hand).useOn(new UseOnContext(player, hand, hit));
        return result != InteractionResult.PASS ? result : GameTestSupport.useItem(player, hand);
    }

    /**
     * Runs {@code action} with a filled-bucket criterion listening on {@code player}, and reports
     * whether the action completed it.
      *
      * @param action the action
      * @param player the player
      * @return whether the filled bucket criterion fires
     */
    static boolean firesFilledBucket(ServerPlayer player, Runnable action) {
        Criterion<FilledBucketTrigger.TriggerInstance> criterion =
                FilledBucketTrigger.TriggerInstance.filledBucket(ItemPredicate.Builder.item());
        AdvancementHolder advancement =
                Advancement.Builder.advancement()
                        .addCriterion("filled", criterion)
                        .build(
                                ResourceLocation.fromNamespaceAndPath(
                                        SomeBuckets.MODID, "gametest/filled_bucket"));
        CriterionTrigger.Listener<FilledBucketTrigger.TriggerInstance> listener =
                new CriterionTrigger.Listener<>(criterion.triggerInstance(), advancement, "filled");
        CriteriaTriggers.FILLED_BUCKET.addPlayerListener(player.getAdvancements(), listener);
        try {
            action.run();
        } finally {
            CriteriaTriggers.FILLED_BUCKET.removePlayerListener(player.getAdvancements(), listener);
        }
        return player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    /**
     * A freshly created {@code type} mob's saved data, tagged {@code TestMarker} when {@code
     * marker} is given.
      *
      * @param level the world
      * @param marker the marker
      * @param type the type
      * @return the result of mob snapshot
     */
    static CompoundTag mobSnapshot(Level level, EntityType<?> type, @Nullable String marker) {
        Entity entity =
                Objects.requireNonNull(
                        type.create(level), "Could not create " + type + " snapshot fixture");
        CompoundTag snapshot = new CompoundTag();
        entity.saveWithoutId(snapshot);
        if (marker != null) snapshot.putString("TestMarker", marker);
        return snapshot;
    }

    /** Stores one freshly created {@code type} mob in {@code bucket}.
     *
     * @param bucket the bucket
     * @param level the world
     * @param type the type
     */
    static void addSnapshot(ItemStack bucket, Level level, EntityType<?> type) {
        BucketState.addEntitySnapshot(
                bucket, EntityType.getKey(type).toString(), mobSnapshot(level, type, null));
    }

    /**
     * A Mob Bucket holding one freshly created {@code type} mob, tagged as {@link #mobSnapshot}
     * does.
      *
      * @param level the world
      * @param marker the marker
      * @param type the type
      * @return the result of stored mob
     */
    static ItemStack storedMob(Level level, EntityType<?> type, @Nullable String marker) {
        ItemStack bucket = GameTestSupport.mob();
        BucketState.addEntitySnapshot(
                bucket, EntityType.getKey(type).toString(), mobSnapshot(level, type, marker));
        return bucket;
    }

    /**
     * Records the game events emitted at one block position, with their contexts, between {@link
     * #add} and {@link #remove}.
     */
    static final class GameEventRecorder implements GameEventListener {
        private final BlockPos absoluteTarget;
        private final List<GameEvent.Context> contexts = new ArrayList<>();
        private final DynamicGameEventListener<GameEventRecorder> dynamicListener;
        private final List<Holder<GameEvent>> events = new ArrayList<>();
        /**
         * Creates game event recorder.
         *
         * @param helper the GameTest helper
         * @param relativeTarget the relative target
         */

        GameEventRecorder(GameTestHelper helper, BlockPos relativeTarget) {
            absoluteTarget = helper.absolutePos(relativeTarget);
            dynamicListener = new DynamicGameEventListener<>(this);
        }
        /**
         * Add.
         *
         * @param level the world
         */

        void add(ServerLevel level) {
            dynamicListener.add(level);
        }
        /**
         * Remove.
         *
         * @param level the world
         */

        void remove(ServerLevel level) {
            dynamicListener.remove(level);
        }
        /**
         * Count.
         *
         * @param event the event
         * @return the number of recorded events
         */

        long count(Holder<GameEvent> event) {
            return events.stream().filter(observed -> observed == event).count();
        }

        /** Whether any recorded {@code event} carried an affected state of {@code block}.
         *
         * @param block the block
         * @param event the event
         * @return whether the event affected the block
         */
        boolean affected(Holder<GameEvent> event, Block block) {
            for (int i = 0; i < events.size(); i++) {
                GameEvent.Context context = contexts.get(i);
                if (events.get(i) == event
                        && context.affectedState() != null
                        && context.affectedState().is(block)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public BlockPositionSource getListenerSource() {
            return new BlockPositionSource(absoluteTarget);
        }

        @Override
        public int getListenerRadius() {
            return 16;
        }

        @Override
        public boolean handleGameEvent(
                ServerLevel level,
                Holder<GameEvent> event,
                GameEvent.Context context,
                Vec3 position) {
            if (BlockPos.containing(position).equals(absoluteTarget)) {
                events.add(event);
                contexts.add(context);
            }
            return true;
        }
    }
}
