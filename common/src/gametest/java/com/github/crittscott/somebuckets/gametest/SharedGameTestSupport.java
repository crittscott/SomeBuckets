package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.util.BucketState;
import com.github.crittscott.somebuckets.util.StoredFluid;
import com.mojang.authlib.GameProfile;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.FilledBucketTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.annotation.Nullable;

/** Supplies vanilla and loader-neutral setup and assertions to both GameTest suites. */
abstract class SharedGameTestSupport {
    /**
     * Default timeout for short scenarios, in ticks.
     */
    static final int SHORT_TIMEOUT = 20;
    /**
     * Timeout for world-interaction scenarios, in ticks.
     */
    static final int WORLD_TIMEOUT = 40;

    /** Room for a brain sensor to scan at least once before a scenario checks the mob's memory. */
    static final int SENSOR_TIMEOUT = 80;

    /**
     * Creates shared GameTest support.
     */
    protected SharedGameTestSupport() {}

    /**
     * Fails the scenario when a condition is false.
     *
     * @param condition the condition to check
     * @param message the failure message
     */
    static void check(boolean condition, String message) {
        if (!condition) throw new GameTestAssertException(message);
    }

    private static final List<Class<?>> SCENARIO_CLASSES =
            List.of(
                    AutomationScenarios.class,
                    BBScenarios.class,
                    CauldronScenarios.class,
                    LootScenarios.class,
                    MBScenarios.class,
                    PresentationScenarios.class,
                    ProtectionScenarios.class,
                    RecipeScenarios.class,
                    SBScenarios.class,
                    StateScenarios.class,
                    StorageBucketScenarios.class,
                    TransferScenarios.class);

    /**
     * Fails unless every shared scenario is wrapped by a GameTest method of {@code
     * loaderTestClasses} or named in {@code exclusions}, and every exclusion names an unwrapped
     * shared scenario.
     *
     * @param exclusions {@link #scenarioId} values of scenarios this loader cannot run
     * @param loaderTestClasses the loader test classes to inspect
     */
    static void assertEveryScenarioWrapped(
            List<Class<?>> loaderTestClasses, Set<String> exclusions) {
        Set<String> wrapped = new HashSet<>();
        for (Class<?> tests : loaderTestClasses) {
            for (Method method : tests.getDeclaredMethods()) {
                if (method.isAnnotationPresent(GameTest.class)) wrapped.add(method.getName());
            }
        }
        List<String> missing = new ArrayList<>();
        Set<String> discovered = new HashSet<>();
        List<String> staleExclusions = new ArrayList<>();
        for (Class<?> scenarios : SCENARIO_CLASSES) {
            for (Method method : scenarios.getDeclaredMethods()) {
                int modifiers = method.getModifiers();
                boolean scenario =
                        Modifier.isStatic(modifiers)
                                && !Modifier.isPrivate(modifiers)
                                && !method.isSynthetic()
                                && method.getReturnType() == void.class
                                && method.getParameterCount() == 1
                                && method.getParameterTypes()[0] == GameTestHelper.class;
                if (!scenario) continue;
                String id = scenarioId(scenarios, method.getName());
                discovered.add(id);
                if (exclusions.contains(id)) {
                    if (wrapped.contains(method.getName()))
                        staleExclusions.add(id + " is also wrapped");
                } else if (!wrapped.contains(method.getName())) {
                    missing.add(id);
                }
            }
        }
        for (String exclusion : exclusions) {
            if (!discovered.contains(exclusion))
                staleExclusions.add(exclusion + " is not a shared scenario");
        }
        check(missing.isEmpty(), "Shared scenarios without a loader GameTest wrapper: " + missing);
        check(staleExclusions.isEmpty(), "Stale shared-scenario exclusions: " + staleExclusions);
    }

    /**
     * Forms a stable scenario identifier.
     *
     * @param scenarios the scenario class
     * @param methodName the scenario method name
     * @return the class and method identifier
     */
    static String scenarioId(Class<?> scenarios, String methodName) {
        return scenarios.getSimpleName() + "#" + methodName;
    }

    /**
     * Sets a bucket fixture to the given fluid.
     *
     * @param stack the bucket stack to update
     * @param fluid the fluid to store
     * @param amount the amount in millibuckets
     * @return the updated stack
     */
    static ItemStack fluid(ItemStack stack, Fluid fluid, int amount) {
        BucketState.setStoredFluid(stack, new StoredFluid(fluid, amount, null));
        return stack;
    }

    /**
     * Sets a bucket fixture to the given milk amount.
     *
     * @param stack the bucket stack to update
     * @param amount the amount in millibuckets
     * @return the updated stack
     */
    static ItemStack milk(ItemStack stack, int amount) {
        BucketState.setMilkAmount(stack, amount);
        return stack;
    }

    /**
     * Sets a bucket fixture to the given powder-snow count.
     *
     * @param stack the bucket stack to update
     * @param units the number of powder-snow blocks
     * @return the updated stack
     */
    static ItemStack powder(ItemStack stack, int units) {
        BucketState.setPowderUnits(stack, units);
        return stack;
    }

    /**
     * Asserts that a bucket has no contents.
     *
     * @param stack the bucket stack to check
     */
    static void assertEmpty(ItemStack stack) {
        check(BucketState.isEmptyBucket(stack), "Expected empty bucket, got " + stack.getTag());
        check(
                BucketState.getMode(stack) == BucketState.Mode.NONE,
                "Expected mode none, got " + BucketState.getMode(stack));
    }

    /**
     * Asserts the fluid identity and amount stored in a bucket.
     *
     * @param stack the bucket stack to check
     * @param fluid the expected fluid
     * @param amount the expected amount in millibuckets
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
     * Asserts the amount of milk stored in a bucket.
     *
     * @param stack the bucket stack to check
     * @param amount the expected amount in millibuckets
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
     * Asserts the powder-snow count stored in a bucket.
     *
     * @param stack the bucket stack to check
     * @param units the expected block count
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
     * Asserts that two stacks have the same item, count, and tag.
     *
     * @param expected the expected stack
     * @param actual the stack to check
     * @param message the failure message
     */
    static void assertSameStack(ItemStack expected, ItemStack actual, String message) {
        boolean same =
                expected.getItem() == actual.getItem()
                        && expected.getCount() == actual.getCount()
                        && Objects.equals(expected.getTag(), actual.getTag());
        check(
                same,
                message
                        + "; expected="
                        + expected
                        + " "
                        + expected.getTag()
                        + ", actual="
                        + actual
                        + " "
                        + actual.getTag());
    }

    /**
     * Asserts the ordered item stacks stored in a bucket.
     *
     * @param bucket the storage bucket
     * @param expected the expected stacks
     */
    static void assertStored(ItemStack bucket, ItemStack... expected) {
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
     * An automation context acting as the level's automation player wherever it last stood.
     *
     * @param helper the GameTest context
     * @return the automation protection context
     */
    static ProtectionContext automation(GameTestHelper helper) {
        return ProtectionContext.dispenser(
                BucketOperations.get().automationPlayer(helper.getLevel()));
    }

    /**
     * An automation context acting as the level's automation player standing at {@code absolute}.
      *
      * @param helper the GameTest context for the scenario
     * @param absolute the absolute dispenser position
     * @return an automation context positioned at the dispenser
     */
    static ProtectionContext dispenserAt(GameTestHelper helper, BlockPos absolute) {
        ServerPlayer actor = BucketOperations.get().automationPlayer(helper.getLevel());
        Vec3 center = Vec3.atCenterOf(absolute);
        actor.moveTo(center.x, center.y, center.z, 0.0F, 0.0F);
        return ProtectionContext.dispenser(actor);
    }

    /**
     * Builds a block hit at a position relative to the test structure.
     *
     * @param helper the GameTest context
     * @param relative the position relative to the test structure
     * @param face the hit face
     * @return the corresponding block hit
     */
    static BlockHitResult hit(GameTestHelper helper, BlockPos relative, Direction face) {
        BlockPos absolute = helper.absolutePos(relative);
        return new BlockHitResult(Vec3.atCenterOf(absolute), face, absolute, false);
    }

    /**
     * Dispatches a player's right-click on a block as vanilla does for a player whose block use is
     * skipped (sneaking with an item in hand, or a block that does nothing on use): the held item's
     * {@code useOn}, then, when that passes, {@link GameTestSupport#useItem}. The loader's
     * block-use event and {@code Block.use} do not run.
     * @param player the player using the item
     * @param hand the hand holding the item
     * @param hit the targeted block hit
     * @return the result of block use or fallback item use
     */
    static InteractionResult clickBlock(Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result =
                player.getItemInHand(hand).useOn(new UseOnContext(player, hand, hit));
        return result != InteractionResult.PASS ? result : GameTestSupport.useItem(player, hand);
    }

    /**
     * Runs {@code action} with a filled-bucket criterion listening on {@code player}, and reports
     * whether the action completed it.
     * @param player the player whose advancement is observed
     * @param action the action to execute
     * @return whether the filled-bucket criterion fired
     */
    // This 1.20.1 fixture resolves the criterion id with the target version ResourceLocation
    // constructor.
    @SuppressWarnings("removal")
    static boolean firesFilledBucket(ServerPlayer player, Runnable action) {
        FilledBucketTrigger.TriggerInstance criterion =
                FilledBucketTrigger.TriggerInstance.filledBucket(ItemPredicate.ANY);
        Advancement advancement =
                Advancement.Builder.advancement()
                        .addCriterion("filled", criterion)
                        .build(new ResourceLocation(SomeBuckets.MODID, "gametest/filled_bucket"));
        CriterionTrigger.Listener<FilledBucketTrigger.TriggerInstance> listener =
                new CriterionTrigger.Listener<>(criterion, advancement, "filled");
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
     * @param level the level used to create the entity
     * @param type the entity type
     * @param marker the optional custom-name marker
     * @return the serialized mob snapshot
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

    /**
     * Stores one freshly created {@code type} mob in {@code bucket}.
     *
     * @param bucket the Mob Bucket fixture
     * @param level the level used to create the entity
     * @param type the entity type to store
     */
    static void addSnapshot(ItemStack bucket, Level level, EntityType<?> type) {
        BucketState.addEntitySnapshot(
                bucket, EntityType.getKey(type).toString(), mobSnapshot(level, type, null));
    }

    /**
     * A Mob Bucket holding one freshly created {@code type} mob, tagged as {@link #mobSnapshot}
     * does.
     * @param level the level used to create the entity
     * @param type the entity type to store
     * @param marker the optional custom-name marker
     * @return the Mob Bucket holding the snapshot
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
        private final List<GameEvent> events = new ArrayList<>();

        /**
         * Creates a recorder for events at a test-relative target.
         *
         * @param helper the GameTest context
         * @param relativeTarget the target relative to the test structure
         */
        GameEventRecorder(GameTestHelper helper, BlockPos relativeTarget) {
            absoluteTarget = helper.absolutePos(relativeTarget);
            dynamicListener = new DynamicGameEventListener<>(this);
        }

        /**
         * Registers the event listener with the level.
         *
         * @param level the level to listen in
         */
        void add(ServerLevel level) {
            dynamicListener.add(level);
        }

        /**
         * Whether any recorded {@code event} carried an affected state of {@code block}.
         *
         * @param event the recorded event to find
         * @param block the affected block to match
         * @return whether a matching event was recorded
         */
        boolean affected(GameEvent event, Block block) {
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

        /**
         * Counts recorded instances of an event.
         *
         * @param event the event to count
         * @return the number recorded
         */
        long count(GameEvent event) {
            return events.stream().filter(observed -> observed == event).count();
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
                ServerLevel level, GameEvent event, GameEvent.Context context, Vec3 position) {
            if (BlockPos.containing(position).equals(absoluteTarget)) {
                events.add(event);
                contexts.add(context);
            }
            return true;
        }

        /**
         * Unregisters the event listener from the level.
         *
         * @param level the level being observed
         */
        void remove(ServerLevel level) {
            dynamicListener.remove(level);
        }
    }

    /**
     * Creates a mock survival player at a test-relative position.
     *
     * @param helper the GameTest context
     * @param relative the position relative to the test structure
     * @return the positioned player
     */
    static Player survivalPlayer(GameTestHelper helper, BlockPos relative) {
        Player player = helper.makeMockSurvivalPlayer();
        Vec3 position = Vec3.atCenterOf(helper.absolutePos(relative));
        player.setPos(position.x, position.y, position.z);
        return player;
    }

    /**
     * Creates a recording server player at a test-relative position.
     *
     * @param helper the GameTest context
     * @param relative the position relative to the test structure
     * @return the positioned player
     */
    static RecordingServerPlayer serverPlayer(GameTestHelper helper, BlockPos relative) {
        ServerLevel level = helper.getLevel();
        RecordingServerPlayer player = new RecordingServerPlayer(level);
        Vec3 position = Vec3.atCenterOf(helper.absolutePos(relative));
        player.setPos(position.x, position.y, position.z);
        return player;
    }

    /**
     * A server player outside the player list that records the messages the server would display to
     * it. Its game connection has no network channel, so packets sent to it, such as inventory slot
     * updates, are queued and never delivered.
     */
    static final class RecordingServerPlayer extends ServerPlayer {
        /**
         * Action-bar messages received by this player.
         */
        final List<Component> actionBarMessages = new ArrayList<>();
        /**
         * Chat messages received by this player.
         */
        final List<Component> chatMessages = new ArrayList<>();

        private RecordingServerPlayer(ServerLevel level) {
            super(level.getServer(), level, new GameProfile(UUID.randomUUID(), "sb-gametest"));
            // The listener installs itself as this player's connection.
            new ServerGamePacketListenerImpl(
                    level.getServer(), new Connection(PacketFlow.SERVERBOUND), this);
        }

        @Override
        public void displayClientMessage(Component message, boolean actionBar) {
            (actionBar ? actionBarMessages : chatMessages).add(message);
        }
    }

    /**
     * A survival player at {@code aboveTarget} looking straight down.
     *
     * @param helper the GameTest context
     * @param aboveTarget the player position relative to the test structure
     * @return the positioned player looking down
     */
    static Player survivalPlayerLookingDown(GameTestHelper helper, BlockPos aboveTarget) {
        Player player = survivalPlayer(helper, aboveTarget);
        player.setXRot(90.0F);
        return player;
    }

    /**
     * Creates and spawns an entity at a test-relative position.
     *
     * @param <T> the entity type
     * @param helper the GameTest context
     * @param type the entity type to create
     * @param relative the position relative to the test structure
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
     * Spawns an item entity at a test-relative position.
     *
     * @param helper the GameTest context
     * @param stack the item stack to spawn
     * @param relative the position relative to the test structure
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
     * Finds entities of a class near a test-relative position.
     *
     * @param <T> the entity type
     * @param helper the GameTest context
     * @param type the entity class
     * @param relative the position relative to the test structure
     * @param radius the search radius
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
     * Places a dispenser and fills its first slot.
     *
     * @param helper the GameTest context
     * @param relative the position relative to the test structure
     * @param facing the dispenser facing
     * @param stack the stack to place inside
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
     * Pulses redstone above a test dispenser.
     *
     * @param helper the GameTest context
     * @param relative the dispenser position relative to the test structure
     */
    static void triggerDispenser(GameTestHelper helper, BlockPos relative) {
        helper.pulseRedstone(relative.above(), 2L);
    }

    /**
     * Asserts the block at a test-relative position.
     *
     * @param helper the GameTest context
     * @param relative the position relative to the test structure
     * @param block the expected block
     */
    static void assertBlock(GameTestHelper helper, BlockPos relative, Block block) {
        Block actual = helper.getBlockState(relative).getBlock();
        check(actual == block, "Expected " + block + " at " + relative + ", got " + actual);
    }

    /**
     * A loader protection event that a test listener can refuse, standing in for a claim mod.
     * {@code BLOCK_INTERACT_HANDLED} stands in instead for a mod that takes a block click itself,
     * answering it with success rather than refusal.
     */
    enum ProtectionEvent {
        /**
         * A block-break check.
         */
        BREAK,
        /**
         * A block-placement check.
         */
        PLACE,
        /**
         * A block-interaction check.
         */
        BLOCK_INTERACT,
        /**
         * A handled block-interaction check.
         */
        BLOCK_INTERACT_HANDLED,
        /**
         * An entity-interaction check.
         */
        ENTITY_INTERACT,
        /**
         * An item-pickup check.
         */
        PICKUP
    }

    /** Decides whether the test listener refuses one protection event. */
    @FunctionalInterface
    interface ProtectionRefusal {
        /**
         * Decides whether to refuse a protection event.
         *
         * @param event the observed event
         * @param actor the acting player
         * @param pos the target position
         * @return whether to refuse the event
         */
        boolean refuses(ProtectionEvent event, Player actor, BlockPos pos);
    }

    /** Scope of an installed {@link ProtectionRefusal}; closing it stops refusing. */
    interface RefusalScope extends AutoCloseable {
        @Override
        void close();
    }

    private static final List<ProtectionRefusal> PROTECTION_REFUSALS = new CopyOnWriteArrayList<>();

    /**
     * Refuses the loader protection events {@code refusal} selects until the returned scope closes.
     * Each loader's test listeners, registered once on its event buses, consult every open scope,
     * since tests in a batch run concurrently and a scope may stay open across ticks.
     * @param refusal the predicate deciding which events to refuse
     * @return a scope that removes the refusal when closed
     */
    static RefusalScope refuseProtection(ProtectionRefusal refusal) {
        GameTestSupport.installProtectionListeners();
        PROTECTION_REFUSALS.add(refusal);
        return () -> PROTECTION_REFUSALS.remove(refusal);
    }

    /**
     * Called by the loader test listeners for every protection event they observe.
     *
     * @param event the observed protection event
     * @param actor the acting player, or null
     * @param pos the target position
     * @return whether a registered refusal rejects the event
     */
    static boolean refuses(ProtectionEvent event, @Nullable Player actor, BlockPos pos) {
        if (actor == null) return false;
        for (ProtectionRefusal refusal : PROTECTION_REFUSALS) {
            if (refusal.refuses(event, actor, pos)) return true;
        }
        return false;
    }

    /**
     * Whether {@code actor} is the dispenser automation player, standing at {@code source}.
     *
     * @param actor the player to inspect
     * @param source the expected dispenser position
     * @return whether the actor is the dispenser automation player at that position
     */
    static boolean isDispenserActor(Player actor, BlockPos source) {
        return "[SomeBuckets]".equals(actor.getGameProfile().getName())
                && BlockPos.containing(actor.position()).equals(source);
    }
}
