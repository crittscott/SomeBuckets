package com.github.crittscott.somebuckets.item;

import com.github.crittscott.somebuckets.interaction.HeldTransfers;
import com.github.crittscott.somebuckets.mixin.common.ItemEntityAccessor;
import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.protection.Protections;
import com.github.crittscott.somebuckets.util.BucketState;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import javax.annotation.Nullable;

/**
 * FIFO storage for item-stack entries and the shared interaction base for Junk and Trash Buckets.
 * Contents live on the bucket stack. Every intake path, from item entities, dispensers, and
 * inventory clicks, applies {@link #canStore(ItemStack)} and then this bucket's {@link #intake}
 * rule; the Junk Bucket's rule merges into compatible entries before allocating new ones.
 */
public class JBItem extends SomeBucketItem {
    private static final double PICKUP_RADIUS = 1.5D;
    // BundleItem's contents key is private.
    private static final String BUNDLE_ITEMS = "Items";
    // A container block entity's inventory key, written through ContainerHelper, which has no
    // public constant.
    private static final String CONTAINER_ITEMS = "Items";

    private final int capacity;
    private final double pickupRadius;
    private final int entityLimit;

    /**
     * Creates a Junk Bucket that collects every eligible item entity within its pickup radius.
     *
     * @param capacity the maximum number of stored stack entries
     * @param properties the item properties
     */
    public JBItem(Properties properties, int capacity) {
        this(properties, capacity, PICKUP_RADIUS, Integer.MAX_VALUE);
    }

    /**
     * Creates an item-storage bucket.
     *
     * @param capacity maximum number of stored stack entries
     * @param pickupRadius how far around the player a use collects item entities
     * @param entityLimit most item entities one use or dispenser pulse processes
     * @param properties the item properties
     */
    protected JBItem(Properties properties, int capacity, double pickupRadius, int entityLimit) {
        super(properties);
        this.capacity = capacity;
        this.pickupRadius = pickupRadius;
        this.entityLimit = entityLimit;
    }

    /**
     * Reads the maximum number of stored stack entries.
     *
     * @return the storage capacity in stack entries
     */
    public int getCapacity() {
        return capacity;
    }

    /** Keeps these buckets out of bundles, shulker boxes, and each other. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    /**
     * The single gate on what these buckets accept. Content is not inspected: a container item is
     * refused whether it is empty or full, so storage never recurses, and portable containers from
     * other mods stay out even when they leave the vanilla nesting flag set.
     *
     * @return {@code false} when {@link #canStoreByVanillaRules} refuses the stack or it exposes a
     *     loader item-inventory handler
     * @param stack the item stack to inspect
     */
    public static boolean canStore(ItemStack stack) {
        return canStoreByVanillaRules(stack) && !BucketOperations.get().carriesItemContainer(stack);
    }

    /**
     * {@link #canStore} without the loader item-inventory lookup: refuses an empty stack, an item
     * that opts out of container nesting via {@link Item#canFitInsideContainerItems()} (as shulker
     * boxes do), and a stack carrying vanilla inventory data (bundle contents, or a block entity's
     * items or loot table).
     *
     * @param stack the item stack to inspect
     * @return whether the stack satisfies vanilla container rules
     */
    public static boolean canStoreByVanillaRules(ItemStack stack) {
        if (stack.isEmpty() || !stack.getItem().canFitInsideContainerItems()) return false;
        CompoundTag tag = stack.getTag();
        if (tag == null) return true;
        if (tag.contains(BUNDLE_ITEMS)) return false;
        CompoundTag blockEntity = BlockItem.getBlockEntityData(stack);
        return blockEntity == null
                || (!blockEntity.contains(CONTAINER_ITEMS)
                        && !blockEntity.contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG));
    }

    /**
     * Whether {@code stack} may be held as one stored entry under vanilla rules: {@link
     * #canStoreByVanillaRules} and within its own stack limit. Load-time admission relies on this
     * alone, since the loader item-inventory lookup is not consulted while a stack loads.
     *
     * @param stack the item stack to inspect
     * @return whether the stack is a valid stored entry
     */
    public static boolean isStorableEntry(ItemStack stack) {
        return canStoreByVanillaRules(stack) && stack.getCount() <= stack.getMaxStackSize();
    }

    // ----- UI bar -----
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return BucketState.getStoredItemCount(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(BucketState.getStoredItemCount(stack), capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return DEFAULT_BUCKET_BAR_COLOR;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable(
                        "tooltip.somebuckets.storage_bucket.stacks",
                        BucketState.getStoredItemCount(stack),
                        capacity));
        int setAside = BucketState.getSetAsideCount(stack);
        if (setAside > 0) {
            tooltip.add(
                    Component.translatable(
                            "tooltip.somebuckets.storage_bucket.set_aside", setAside));
        }
    }

    // ----- Sound feedback -----

    /**
     * Plays this bucket's intake feedback at the acting player's position. Called unconditionally
     * on both sides so the acting player hears their own client-predicted result, matching the
     * pattern fluid pickup and placement use; the server broadcasts to everyone else.
     *
     * @param level the level in which the action takes place
     * @param player the player performing the action
     */
    protected void playIntakeSound(Level level, Player player) {
        level.playSound(
                player,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.BUNDLE_INSERT,
                SoundSource.PLAYERS,
                0.8F,
                1.0F);
    }

    /**
     * Plays this bucket's ejection feedback at {@code pos}, with the same dual-side call pattern.
     *
     * @param level the level in which the action takes place
     * @param player the player performing the action
     * @param pos the position for the feedback sound
     */
    protected void playEjectSound(Level level, Player player, Vec3 pos) {
        level.playSound(
                player,
                pos.x,
                pos.y,
                pos.z,
                SoundEvents.BUNDLE_REMOVE_ONE,
                SoundSource.PLAYERS,
                0.8F,
                1.0F);
    }

    // ----- World interactions -----

    /**
     * Collects nearby eligible item entities into the bucket, or throws the oldest stored stack
     * from the player when sneaking. Runs on both sides so the acting player hears predicted
     * feedback; the server performs the authorized mutation. A stack of empty buckets fills one.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack bucket = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) return trySneakEject(level, player, bucket);

        List<ItemEntity> items =
                findIntakeCandidates(level, player.getBoundingBox().inflate(pickupRadius));
        if (items.isEmpty()) return InteractionResultHolder.pass(bucket);

        if (level.isClientSide) {
            List<ItemStack> stored = BucketState.getStoredItems(bucket);
            boolean canAbsorb =
                    items.stream().anyMatch(entity -> canIntakeCandidate(stored, entity.getItem()));
            if (!canAbsorb) return InteractionResultHolder.pass(bucket);
            playIntakeSound(level, player);
            return InteractionResultHolder.success(bucket);
        }

        ProtectionContext context = ProtectionContext.player(player, hand);
        boolean absorbedAny =
                HeldTransfers.fillFromHand(
                        level,
                        player,
                        hand,
                        bucket,
                        working -> absorbItemEntities(level, working, items, context));

        if (absorbedAny) {
            playIntakeSound(level, player);
            return InteractionResultHolder.consume(player.getItemInHand(hand));
        }
        return InteractionResultHolder.pass(bucket);
    }

    /**
     * Throws the oldest stored stack the way vanilla's drop-item key throws a held item, so a
     * sneaking player can eject without a block to target. A cancelled toss leaves the stack
     * stored.
     *
     * @param bucket the storage bucket stack
     * @param level the level in which the action takes place
     * @param player the player performing the action
     * @return the ejection result and bucket stack
     */
    protected final InteractionResultHolder<ItemStack> trySneakEject(
            Level level, Player player, ItemStack bucket) {
        List<ItemStack> stored = BucketState.getStoredItems(bucket);
        if (stored.isEmpty()) return InteractionResultHolder.pass(bucket);

        Vec3 pos = player.position();

        if (level.isClientSide) {
            playEjectSound(level, player, pos);
            return InteractionResultHolder.success(bucket);
        }

        if (!BucketOperations.get().tossFromPlayer(player, stored.get(0).copy())) {
            return InteractionResultHolder.pass(bucket);
        }
        removeOldest(bucket);
        playEjectSound(level, player, pos);
        return InteractionResultHolder.consume(bucket);
    }

    /**
     * On a sneak-use against a block, ejects the oldest stored stack into the space adjacent to the
     * clicked face. A non-sneaking use passes so the block's own interaction still runs.
     * Client-side play is prediction; the server authorizes the release and adds the dropped item.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        Level level = context.getLevel();
        ItemStack bucket = context.getItemInHand();

        // World ejection requires a deliberate alternate-use gesture.
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;

        List<ItemStack> stored = BucketState.getStoredItems(bucket);
        if (stored.isEmpty()) return InteractionResult.PASS;

        BlockPos dropPos = context.getClickedPos().relative(context.getClickedFace());
        Vec3 v = Vec3.atCenterOf(dropPos);

        if (level.isClientSide) {
            playEjectSound(level, player, v);
            return InteractionResult.SUCCESS;
        }

        ProtectionContext protectionContext = ProtectionContext.player(player, context.getHand());
        if (!Protections.mayInteractWithBlock(
                level, protectionContext, dropPos, context.getClickedFace(), bucket)) {
            return InteractionResult.PASS;
        }

        ItemStack popped = removeOldest(bucket);
        ItemEntity drop = new ItemEntity(level, v.x, v.y + 0.1D, v.z, popped);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        level.gameEvent(player, GameEvent.ITEM_INTERACT_FINISH, dropPos);
        playEjectSound(level, player, v);

        return InteractionResult.CONSUME;
    }

    /**
     * Feeds a target animal from stored food. The client swaps a one-count probe of the stored food
     * into the hand so vanilla interaction predicts the feedback without touching bucket contents;
     * the server runs the authorized feeding and consumes one stored item when the interaction
     * takes it.
     */
    @Override
    public InteractionResult interactLivingEntity(
            ItemStack bucket, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Animal animal)) return InteractionResult.PASS;
        if (!canFeed(bucket, animal)) return InteractionResult.PASS;

        Level level = player.level();
        if (level.isClientSide) {
            FoodProbe food = buildFoodProbe(bucket, animal);
            if (food != null) {
                HeldTransfers.interactHolding(player, hand, food.stack(), animal);
            }
            return InteractionResult.SUCCESS;
        }

        ProtectionContext context = ProtectionContext.player(player, hand);
        if (feedAnimal(bucket, animal, player, hand, context)) {
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /**
     * Whether an item entity is a legal, currently collectible storage-bucket input.
     *
     * @param entity the entity to inspect
     * @return whether the entity is eligible for collection
     */
    public static boolean isIntakeCandidate(ItemEntity entity) {
        return entity.isAlive() && !entity.hasPickUpDelay() && canStore(entity.getItem());
    }

    /**
     * Finds the eligible item entities in {@code box} that one use or dispenser pulse processes, at
     * most this bucket's entity limit, in iteration order.
     *
     * @param box the area to search
     * @param level the level in which the action takes place
     * @return the eligible item entities, limited by this bucket's entity limit
     */
    public List<ItemEntity> findIntakeCandidates(Level level, AABB box) {
        List<ItemEntity> result = new ArrayList<>();
        level.getEntities(
                EntityTypeTest.forClass(ItemEntity.class),
                box,
                JBItem::isIntakeCandidate,
                result,
                entityLimit);
        return result;
    }

    /**
     * Applies vanilla's player pickup rules to intake by a real player: an item dropped for another
     * player stays theirs. Automation, like a hopper, ignores an item's intended recipient.
     */
    static boolean playerMayCollect(ItemEntity entity, @Nullable Player player) {
        if (player == null) return true;
        UUID target = ((ItemEntityAccessor) entity).somebuckets$getTarget();
        return target == null || target.equals(player.getUUID());
    }

    /**
     * Records a real player's intake the way {@code ItemEntity#playerTouch} records a pickup: the
     * loader's post-pickup event, the pickup animation, the picked-up statistic, and the pickup
     * criterion. Runs after the entity's stack has been shrunk and before the entity is discarded,
     * so the animation can find it.
     */
    static void completePlayerCollect(
            ItemEntity entity, @Nullable Player player, ItemStack original, int count) {
        if (player == null) return;
        BucketOperations.get().afterItemPickup(player, entity, original, count);
        player.take(entity, count);
        player.awardStat(Stats.ITEM_PICKED_UP.get(original.getItem()), count);
        player.onItemPickup(entity);
    }

    /**
     * Absorbs from {@code entities}, the result of {@link #findIntakeCandidates}, through this
     * bucket's intake rule. Each entity is authorized immediately before that entity and the bucket
     * are changed; protected or incompatible entities remain untouched.
     *
     * @return {@code true} iff at least one item count moved into the bucket
     * @param bucket the storage bucket stack
     * @param context the authorization context for the action
     * @param entities the item entities offered for collection
     * @param level the level in which the action takes place
     */
    public boolean absorbItemEntities(
            Level level, ItemStack bucket, List<ItemEntity> entities, ProtectionContext context) {
        List<ItemStack> stored = BucketState.getStoredItems(bucket);
        boolean absorbedAny = false;
        for (ItemEntity entity : entities) {
            if (!canIntakeAnything(stored)) break;
            if (absorbItemEntity(level, bucket, stored, entity, context)) absorbedAny = true;
        }
        if (absorbedAny) {
            BucketState.setStoredItems(bucket, stored);
            BucketState.rerollJunkLayout(bucket);
        }
        return absorbedAny;
    }

    /*
     * Applies one authorized item-entity intake to the detached stored list. Returns true iff at
     * least one item count moved; on failure neither input changes.
     */
    private boolean absorbItemEntity(
            Level level,
            ItemStack bucket,
            List<ItemStack> stored,
            ItemEntity entity,
            ProtectionContext context) {
        if (!canIntakeCandidate(stored, entity.getItem())) return false;
        if (!playerMayCollect(entity, context.player())
                || !Protections.mayPickUp(level, context, entity, bucket)) {
            return false;
        }

        ItemStack entityStack = entity.getItem();
        // A pickup listener may have replaced the entity's stack while authorizing it.
        if (!isIntakeCandidate(entity) || !canIntakeCandidate(stored, entityStack)) return false;
        ItemStack original = entityStack.copy();
        int moved = intake(stored, entityStack);
        if (moved <= 0) return false;
        entityStack.shrink(moved);
        completePlayerCollect(entity, context.player(), original, moved);

        if (entityStack.isEmpty()) {
            entity.discard();
        } else {
            entity.setItem(entityStack);
        }
        level.gameEvent(context.player(), GameEvent.ITEM_INTERACT_FINISH, entity.blockPosition());
        return true;
    }

    /**
     * Reports whether the bucket holds food the animal eats. Whether the animal takes it now is
     * left to the animal's own interaction.
     *
     * @param animal the animal to inspect or feed
     * @param bucket the storage bucket stack
     * @return whether the bucket contains food accepted by the animal
     */
    public boolean canFeed(ItemStack bucket, Animal animal) {
        return findFoodIndex(animal, BucketState.storedItemsView(bucket)) >= 0;
    }

    /**
     * Whether {@code holder} carries a Junk or Trash Bucket in either hand with a stored stack that
     * {@code wanted} accepts. Tempting mobs use this to react to stored food as to held food.
     *
     * @param holder the entity whose hands are checked
     * @param wanted the predicate used to match stored items
     * @return whether either hand holds a bucket containing a matching stack
     */
    public static boolean holdsStoredMatch(LivingEntity holder, Predicate<ItemStack> wanted) {
        return storesMatch(holder.getMainHandItem(), wanted)
                || storesMatch(holder.getOffhandItem(), wanted);
    }

    private static boolean storesMatch(ItemStack bucket, Predicate<ItemStack> wanted) {
        if (!(bucket.getItem() instanceof JBItem)) return false;
        for (ItemStack stored : BucketState.storedItemsView(bucket)) {
            if (wanted.test(stored)) return true;
        }
        return false;
    }

    /* The animal's matching stored food and its one-count interaction probe, or null when none is stored. */
    @Nullable
    private static FoodProbe buildFoodProbe(ItemStack bucket, Animal animal) {
        List<ItemStack> stored = BucketState.getStoredItems(bucket);
        int foodIdx = findFoodIndex(animal, stored);
        if (foodIdx < 0) return null;
        return new FoodProbe(stored, foodIdx, stored.get(foodIdx).copyWithCount(1));
    }

    private record FoodProbe(List<ItemStack> stored, int index, ItemStack stack) {}

    /**
     * Attempts one authorized feeding action with matching stored food. The feeder, a real player
     * or a dispenser's automation player, presents one stored food item to the animal's own
     * interaction, so vanilla or modded behavior decides the outcome and item consumption. Stored
     * food is removed only when the interaction consumes the probe, so creative feeding may succeed
     * without reducing storage.
     *
     * @return {@code true} iff the animal interaction consumed the action, not merely because a
     *     food candidate existed
     * @param animal the animal to inspect or feed
     * @param bucket the storage bucket stack
     * @param context the authorization context for the action
     * @param feeder the player feeding the animal
     * @param hand the hand used for the interaction
     */
    public boolean feedAnimal(
            ItemStack bucket,
            Animal animal,
            Player feeder,
            InteractionHand hand,
            ProtectionContext context) {
        FoodProbe food = buildFoodProbe(bucket, animal);
        if (food == null) return false;
        if (context.isAutomation() && !automationMayFeed(animal)) return false;
        if (!Protections.mayInteractWithEntity(animal.level(), context, animal, bucket))
            return false;

        HeldTransfers.HeldInteraction interaction =
                HeldTransfers.interactHolding(feeder, hand, food.stack(), animal);
        if (!interaction.result().consumesAction()) return false;

        if (interaction.remaining().isEmpty()) {
            ItemStack stored = food.stored().get(food.index());
            stored.shrink(1);
            if (stored.isEmpty()) food.stored().remove(food.index());
            BucketState.setStoredItems(bucket, food.stored());
        }
        return true;
    }

    /**
     * Reports whether automation may feed the animal. An untamed {@link TamableAnimal} is refused,
     * since its food can tame it, and automation must not become an animal's owner.
     *
     * @param animal the animal to inspect or feed
     * @return whether automation may feed the animal
     */
    public static boolean automationMayFeed(Animal animal) {
        return !(animal instanceof TamableAnimal tamable) || tamable.isTame();
    }

    /**
     * Removes and returns the oldest stored stack, or an empty stack when there is none.
     *
     * @param bucket the storage bucket stack
     * @return the oldest stored stack, or an empty stack
     */
    public static ItemStack removeOldest(ItemStack bucket) {
        List<ItemStack> list = BucketState.getStoredItems(bucket);
        if (list.isEmpty()) return ItemStack.EMPTY;
        ItemStack popped = list.remove(0);
        BucketState.setStoredItems(bucket, list);
        return popped;
    }

    // ----- Inventory stack-on overrides -----

    /**
     * On a secondary click with the bucket on the cursor, moves as much as possible from {@code
     * other} into storage. Items leave the slot through {@link Slot#safeTake}, as with a bundle, so
     * the slot's pickup rules and take handling (crafting, trading, smelting rewards) apply; a slot
     * that refuses the take leaves both stacks unchanged. A stack of empty buckets must be split to
     * one first.
     *
     * @return {@code true} iff at least one item moved
     */
    @Override
    public boolean overrideStackedOnOther(
            ItemStack mine, Slot other, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) return false;
        if (mine.getCount() > 1) return false;
        if (!other.hasItem()) return false;

        ItemStack otherStack = other.getItem();
        int fit = accept(BucketState.getStoredItems(mine), otherStack.copy());
        if (fit <= 0) return false;

        ItemStack taken = other.safeTake(otherStack.getCount(), fit, player);
        if (taken.isEmpty()) return false;
        addStack(mine, taken);
        playIntakeSound(player.level(), player);
        return true;
    }

    /**
     * On a secondary click with the bucket in a slot, inserts from a nonempty cursor or extracts
     * the oldest stored entry to an empty cursor. A slot that does not allow modification, such as
     * a result slot, and a stack of more than one bucket are left alone.
     *
     * @return {@code true} iff an insertion moved items or an extraction was accepted
     */
    @Override
    public boolean overrideOtherStackedOnMe(
            ItemStack mine,
            ItemStack other,
            Slot slot,
            ClickAction action,
            Player player,
            SlotAccess access) {
        if (action != ClickAction.SECONDARY) return false;
        if (mine.getCount() > 1) return false;
        if (!slot.allowModification(player)) return false;

        if (other.isEmpty()) {
            ItemStack out = removeOldest(mine);
            if (out.isEmpty()) return false;

            access.set(out);
            slot.setChanged();
            playEjectSound(player.level(), player, player.position());
            return true;
        }

        int moved = addStack(mine, other);
        if (moved > 0) {
            slot.setChanged();
            playIntakeSound(player.level(), player);
            return true;
        }
        return false;
    }

    // ----- storage helpers -----

    /**
     * This bucket's intake rule: applies {@code incoming} to the detached {@code stored} list
     * without changing {@code incoming}. The Junk Bucket merges into compatible entries, then
     * allocates new entries while capacity remains. Called only with a storable, non-empty stack.
     *
     * @return number of items accepted from {@code incoming}; zero leaves {@code stored} unchanged
     * @param incoming the incoming item stack
     * @param stored the list of stored item stacks
     */
    protected int intake(List<ItemStack> stored, ItemStack incoming) {
        int remaining = incoming.getCount();

        // Merge into existing compatible stacks
        for (ItemStack entry : stored) {
            if (remaining <= 0) break;
            if (ItemStack.isSameItemSameTags(entry, incoming)) {
                int canAdd = Math.min(remaining, entry.getMaxStackSize() - entry.getCount());
                if (canAdd > 0) {
                    entry.grow(canAdd);
                    remaining -= canAdd;
                }
            }
        }

        // Create new stacks if there is free stack capacity
        while (remaining > 0 && stored.size() < capacity) {
            int toAdd = Math.min(remaining, incoming.getMaxStackSize());
            stored.add(incoming.copyWithCount(toAdd));
            remaining -= toAdd;
        }

        return incoming.getCount() - remaining;
    }

    /* The intake rule behind the single storability gate. */
    private int accept(List<ItemStack> stored, ItemStack incoming) {
        return canStore(incoming) ? intake(stored, incoming) : 0;
    }

    /**
     * Whether this already-storable candidate can contribute anything without changing storage.
     *
     * @param incoming the incoming item stack
     * @param stored the list of stored item stacks
     * @return whether the incoming stack could contribute to storage
     */
    protected boolean canIntakeCandidate(List<ItemStack> stored, ItemStack incoming) {
        if (stored.size() < capacity) return true;
        for (ItemStack entry : stored) {
            if (ItemStack.isSameItemSameTags(entry, incoming)
                    && entry.getCount() < entry.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether some possible storable input could still contribute to the current contents.
     *
     * @param stored the list of stored item stacks
     * @return whether any storable input could contribute
     */
    protected boolean canIntakeAnything(List<ItemStack> stored) {
        if (stored.size() < capacity) return true;
        for (ItemStack entry : stored) {
            if (entry.getCount() < entry.getMaxStackSize()) return true;
        }
        return false;
    }

    /*
     * Applies the intake rule to incoming, persisting the new bucket contents and shrinking incoming
     * by the number of items accepted. Returns the number moved; zero means neither stack changed.
     */
    private int addStack(ItemStack bucket, ItemStack incoming) {
        List<ItemStack> list = BucketState.getStoredItems(bucket);
        int moved = accept(list, incoming);
        if (moved > 0) {
            BucketState.setStoredItems(bucket, list);
            BucketState.rerollJunkLayout(bucket);
            incoming.shrink(moved);
        }
        return moved;
    }

    private static int findFoodIndex(Animal animal, List<ItemStack> list) {
        for (int i = 0; i < list.size(); i++) {
            if (animal.isFood(list.get(i))) return i;
        }
        return -1;
    }
}
