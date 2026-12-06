package com.github.crittscott.somebuckets.util;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.item.BBItem;
import com.github.crittscott.somebuckets.item.FluidBucketItem;
import com.github.crittscott.somebuckets.item.JBItem;
import com.github.crittscott.somebuckets.item.MBItem;
import com.github.crittscott.somebuckets.item.SBItem;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import javax.annotation.Nullable;

/**
 * The sole reader and writer of every bucket family's persistent state, kept in the stack's NBT.
 * Mutators edit the supplied stack in place, preserve unrelated root NBT, canonicalize empty state,
 * and keep content kinds exclusive. They trust their callers to have checked that each payload sits
 * on an item that can hold it and fits that item's capacity; load admission checks saved state.
 *
 * <p>When a stack is loaded from saved NBT, {@link #admitLoadedTag} sets aside Junk and Trash
 * Bucket entries that no longer load (for example, items from a removed mod), restores set-aside
 * entries that load again while the bucket has room, and logs and removes malformed state.
 */
public final class BucketState {

    /** Identifies which mutually exclusive payload family a bucket's root NBT contains. */
    public enum Mode {
        /** No mode marker, or an unrecognized serialized marker. */
        NONE("none"),
        /** A finite or source fluid payload stored in {@link BucketState#FLUID_STACK}. */
        FLUID("fluid"),
        /** A milk amount stored in {@link BucketState#AMOUNT}. */
        MILK("milk"),
        /** A powder-snow block count stored in {@link BucketState#POWDER_UNITS}. */
        POWDER_SNOW("powder_snow"),
        /** One or more captured entity snapshots stored in {@link BucketState#ENTITIES}. */
        ENTITY("entity");

        private final String serializedName;

        Mode(String serializedName) {
            this.serializedName = serializedName;
        }

        private String toNbt() {
            return serializedName;
        }

        /**
         * Returns the matching mode, or {@link #NONE} when the serialized value is unknown.
         *
         * @param value the serialized mode name
         * @return the matching mode, or NONE for an unknown name
         */
        public static Mode fromNbt(String value) {
            for (Mode mode : values()) {
                if (mode.serializedName.equals(value)) return mode;
            }
            return NONE;
        }
    }

    /** NBT key for the content mode. */
    public static final String MODE = "Mode";

    /** NBT key for the stored content amount. */
    public static final String AMOUNT = "Amount";

    /** NBT key for the fluid stack. */
    public static final String FLUID_STACK = "FluidStack";

    /** NBT key for the powder-snow block count. */
    public static final String POWDER_UNITS = "Powder";

    /** NBT key for the stored entity type. */
    public static final String ENTITY_TYPE = "EntityType";

    /** NBT key for stored entity snapshots. */
    public static final String ENTITIES = "Entities";

    /** NBT key for stored junk items. */
    public static final String JUNK_ITEMS = "JunkItems";

    /**
     * Saved Junk and Trash Bucket entries that do not currently load, kept verbatim, oldest first.
     */
    public static final String JUNK_SET_ASIDE = "JunkSetAside";

    private static final String JUNK_LAYOUT_SEED = "JunkLayoutSeed";

    // Loader-neutral fluid payloads use the same field layout as Forge FluidStack compounds.
    private static final String FLUID_NAME = "FluidName";
    private static final String FLUID_AMOUNT = "Amount";
    private static final String FLUID_TAG = "Tag";

    /**
     * Most decoded junk lists kept for {@link #storedItemsView}; a few per held or rendered bucket.
     */
    private static final int STORED_ITEMS_VIEW_CACHE_SIZE = 256;

    // Declared after its size. Weak keys compare by identity and let an entry go with its list.
    private static final Cache<ListTag, List<ItemStack>> STORED_ITEMS_VIEWS =
            CacheBuilder.newBuilder().weakKeys().maximumSize(STORED_ITEMS_VIEW_CACHE_SIZE).build();

    private BucketState() {}

    /**
     * Returns the stored payload mode; missing or unrecognized state is treated as {@link
     * Mode#NONE}.
     *
     * @param stack the bucket stack whose state is read or changed
     * @return the stored mode, or NONE when missing or unrecognized
     */
    public static Mode getMode(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? Mode.NONE : Mode.fromNbt(tag.getString(MODE));
    }

    /**
     * Returns whether the stack has no mode-based payload, no stored junk items, and no set-aside
     * junk entries.
     *
     * @param stack the bucket stack whose state is read or changed
     * @return whether the bucket has no stored contents or set-aside entries
     */
    public static boolean isEmptyBucket(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return getMode(stack) == Mode.NONE
                && (tag == null
                        || (tag.getList(JUNK_ITEMS, Tag.TAG_COMPOUND).isEmpty()
                                && tag.getList(JUNK_SET_ASIDE, Tag.TAG_COMPOUND).isEmpty()));
    }

    private static void setMode(ItemStack stack, Mode mode) {
        stack.getOrCreateTag().putString(MODE, mode.toNbt());
    }

    /**
     * Returns the finite fluid amount for fluid mode, otherwise the root {@link #AMOUNT} value.
     * Amounts use millibuckets.
     *
     * @param stack the bucket stack whose state is read or changed
     * @return the stored amount in millibuckets
     */
    public static int getAmount(ItemStack stack) {
        if (getMode(stack) == Mode.FLUID) return getStoredFluid(stack).amount();
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt(AMOUNT);
    }

    /**
     * Reads a detached loader-neutral fluid value. Missing, empty, malformed, or unregistered fluid
     * state returns {@link StoredFluid#EMPTY}.
     *
     * @param stack the bucket stack whose state is read or changed
     * @return the stored fluid, or EMPTY for invalid or missing state
     */
    public static StoredFluid getStoredFluid(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(FLUID_STACK, Tag.TAG_COMPOUND)) return StoredFluid.EMPTY;

        CompoundTag fluidTag = root.getCompound(FLUID_STACK);
        ResourceLocation id = ResourceLocation.tryParse(fluidTag.getString(FLUID_NAME));
        if (id == null || !BuiltInRegistries.FLUID.containsKey(id)) return StoredFluid.EMPTY;

        Fluid fluid = BuiltInRegistries.FLUID.get(id);
        int amount = fluidTag.getInt(FLUID_AMOUNT);
        if (fluid == Fluids.EMPTY || amount <= 0) return StoredFluid.EMPTY;
        CompoundTag variant =
                fluidTag.contains(FLUID_TAG, Tag.TAG_COMPOUND)
                        ? fluidTag.getCompound(FLUID_TAG)
                        : null;
        return new StoredFluid(fluid, amount, variant);
    }

    /**
     * Selects fluid mode and replaces the serialized fluid payload, or clears empty content. The
     * caller has checked that the stack can hold the fluid.
     *
     * @param fluid the fluid and amount to store
     * @param stack the bucket stack whose state is read or changed
     */
    public static void setStoredFluid(ItemStack stack, StoredFluid fluid) {
        clearBucket(stack);
        if (fluid.isEmpty()) return;

        setMode(stack, Mode.FLUID);
        CompoundTag root = stack.getOrCreateTag();
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid.fluid());
        CompoundTag fluidTag = new CompoundTag();
        fluidTag.putString(FLUID_NAME, id.toString());
        fluidTag.putInt(FLUID_AMOUNT, fluid.amount());
        CompoundTag variant = fluid.variantTag();
        if (variant != null && !variant.isEmpty()) fluidTag.put(FLUID_TAG, variant);
        root.put(FLUID_STACK, fluidTag);
    }

    /**
     * Selects milk mode and writes its positive amount in millibuckets, or clears zero content. The
     * caller has checked that the stack can hold the amount.
     *
     * @param mb the milk amount in millibuckets
     * @param stack the bucket stack whose state is read or changed
     */
    public static void setMilkAmount(ItemStack stack, int mb) {
        clearBucket(stack);
        if (mb == 0) return;
        setMode(stack, Mode.MILK);
        stack.getOrCreateTag().putInt(AMOUNT, mb);
    }

    /**
     * Reads the stored powder-snow block count.
     *
     * @param stack the bucket stack to inspect
     * @return the stored block count, or zero if absent
     */
    public static int getPowderUnits(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt(POWDER_UNITS);
    }

    /**
     * Selects powder-snow mode and writes its positive block count, or clears zero content. The
     * caller has checked that the stack can hold the count.
     *
     * @param stack the bucket stack whose state is read or changed
     * @param units the powder-snow block count to store
     */
    public static void setPowderUnits(ItemStack stack, int units) {
        clearBucket(stack);
        if (units == 0) return;
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(MODE, Mode.POWDER_SNOW.toNbt());
        tag.putInt(POWDER_UNITS, units);
    }

    /**
     * Removes up to {@code requestedAmount} millibuckets from fluid or milk mode.
     *
     * <p>Other modes and nonpositive requests return zero without mutation. Removing the final
     * amount clears the mode-based payload while preserving unrelated and stored-item NBT.
     *
     * @return the amount actually removed, in millibuckets
     * @param requestedAmount the maximum amount to drain in millibuckets
     * @param stack the bucket stack whose state is read or changed
     */
    public static int drainFiniteContent(ItemStack stack, int requestedAmount) {
        if (requestedAmount <= 0) return 0;

        Mode mode = getMode(stack);
        int currentAmount;
        if (mode == Mode.FLUID) {
            StoredFluid current = getStoredFluid(stack);
            if (current.isEmpty()) return 0;
            currentAmount = current.amount();
        } else if (mode == Mode.MILK) {
            currentAmount = getAmount(stack);
        } else {
            return 0;
        }

        int removedAmount = Math.min(currentAmount, requestedAmount);
        int remainingAmount = currentAmount - removedAmount;
        if (mode == Mode.FLUID) {
            setStoredFluid(stack, getStoredFluid(stack).withAmount(remainingAmount));
        } else {
            setMilkAmount(stack, remainingAmount);
        }
        return removedAmount;
    }

    /**
     * Counts stored entity snapshots.
     *
     * @param stack the bucket stack to inspect
     * @return the number of stored snapshots
     */
    public static int getEntityCount(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getList(ENTITIES, Tag.TAG_COMPOUND).size();
    }

    /**
     * Selects entity mode and appends one bucket-format entity snapshot. The supplied compound is
     * stored directly rather than copied. The caller has checked that the Mob Bucket has room.
     *
     * @param bucketTag the entity snapshot to store
     * @param entityTypeId the serialized entity type identifier
     * @param stack the bucket stack whose state is read or changed
     */
    public static void addEntitySnapshot(
            ItemStack stack, String entityTypeId, CompoundTag bucketTag) {
        ListTag list = stack.getOrCreateTag().getList(ENTITIES, Tag.TAG_COMPOUND);
        clearBucket(stack);
        setMode(stack, Mode.ENTITY);
        CompoundTag root = stack.getOrCreateTag();
        root.putString(ENTITY_TYPE, entityTypeId);
        list.add(bucketTag);
        root.put(ENTITIES, list);
    }

    /**
     * Returns a detached copy of the first entity snapshot without changing the stack.
     *
     * @return the snapshot, or an empty compound when none is stored
     * @param stack the bucket stack whose state is read or changed
     */
    public static CompoundTag copyFirstEntitySnapshot(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return new CompoundTag();
        ListTag list = tag.getList(ENTITIES, Tag.TAG_COMPOUND);
        return list.isEmpty() ? new CompoundTag() : list.getCompound(0).copy();
    }

    /**
     * Removes the first entity snapshot, if any. Removing the final snapshot also clears entity
     * mode and its header.
     *
     * @param stack the bucket stack whose state is read or changed
     */
    public static void removeFirstEntitySnapshot(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return;
        ListTag list = tag.getList(ENTITIES, Tag.TAG_COMPOUND);
        if (list.isEmpty()) return;
        list.remove(0);
        if (list.isEmpty()) {
            clearBucket(stack);
        } else {
            tag.put(ENTITIES, list);
        }
    }

    /**
     * Resolves the recorded entity type.
     *
     * @return the registered type, or {@code null} when the header is absent, malformed, or unknown
     * @param stack the bucket stack whose state is read or changed
     */
    @Nullable
    public static EntityType<?> getCurrentEntityType(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return null;
        ResourceLocation id = ResourceLocation.tryParse(tag.getString(ENTITY_TYPE));
        return id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    /**
     * Returns stored junk contents as a detached, mutable list of detached stacks, for code that
     * changes them. Set-aside entries are not included.
     *
     * @param container the storage bucket stack
     * @return a detached mutable list of detached stored stacks
     */
    public static List<ItemStack> getStoredItems(ItemStack container) {
        List<ItemStack> view = storedItemsView(container);
        List<ItemStack> result = new ArrayList<>(view.size());
        for (ItemStack stack : view) result.add(stack.copy());
        return result;
    }

    /**
     * Returns stored junk contents, oldest first, decoded once per content change and shared by
     * every caller: an immutable list whose stacks must never be modified. Set-aside entries are
     * not included. Use it to read contents, for example on a tick or render path; use {@link
     * #getStoredItems} to change them.
     *
     * <p>The decoded list is cached by the identity of the stack's {@link #JUNK_ITEMS} list. This
     * is valid because every writer here replaces that list rather than editing it, and a copied or
     * received stack has its own list. Code that edits the list in place would leave this view
     * stale until the list is replaced.
     *
     * @param container the storage bucket stack
     * @return the read-only view of stored stacks
     */
    public static List<ItemStack> storedItemsView(ItemStack container) {
        CompoundTag tag = container.getTag();
        if (tag == null) return List.of();
        ListTag entries = tag.getList(JUNK_ITEMS, Tag.TAG_COMPOUND);
        if (entries.isEmpty()) return List.of();
        List<ItemStack> view = STORED_ITEMS_VIEWS.getIfPresent(entries);
        if (view == null) {
            view = decodeStoredItems(entries);
            STORED_ITEMS_VIEWS.put(entries, view);
        }
        return view;
    }

    private static List<ItemStack> decodeStoredItems(ListTag entries) {
        List<ItemStack> decoded = new ArrayList<>(entries.size());
        for (int i = 0; i < entries.size(); i++) {
            ItemStack stack = ItemStack.of(entries.getCompound(i));
            if (!stack.isEmpty()) decoded.add(stack);
        }
        return List.copyOf(decoded);
    }

    /**
     * Returns the number of occupied junk entries, not counting set-aside entries.
     *
     * @param container the storage bucket stack
     * @return the number of occupied stored-item entries
     */
    public static int getStoredItemCount(ItemStack container) {
        CompoundTag tag = container.getTag();
        return tag == null ? 0 : tag.getList(JUNK_ITEMS, Tag.TAG_COMPOUND).size();
    }

    /**
     * Returns the number of saved junk entries set aside because they do not currently load.
     *
     * @param container the storage bucket stack
     * @return the number of set-aside entries
     */
    public static int getSetAsideCount(ItemStack container) {
        CompoundTag tag = container.getTag();
        return tag == null ? 0 : tag.getList(JUNK_SET_ASIDE, Tag.TAG_COMPOUND).size();
    }

    /**
     * Replaces stored junk contents with the nonempty entries in {@code items}, keeping set-aside
     * entries. If no entries remain, the stored-item list and layout seed are removed. Unrelated
     * and mode-based NBT is preserved. The caller has checked that the entries are storable and fit
     * the bucket. A new list always replaces the old one, which {@link #storedItemsView} relies on.
     *
     * @param container the storage bucket stack
     * @param items the item stacks to store
     */
    public static void setStoredItems(ItemStack container, List<ItemStack> items) {
        ListTag out = new ListTag();
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) out.add(stack.save(new CompoundTag()));
        }
        if (out.isEmpty()) {
            CompoundTag tag = container.getTag();
            if (tag != null) {
                tag.remove(JUNK_ITEMS);
                tag.remove(JUNK_LAYOUT_SEED);
                removeTagIfEmpty(container, tag);
            }
        } else {
            container.getOrCreateTag().put(JUNK_ITEMS, out);
        }
    }

    /**
     * Returns the stored junk-layout seed, or zero when the stack has no seed.
     *
     * @param container the storage bucket stack
     * @return the layout seed, or zero when absent
     */
    public static long getJunkLayoutSeed(ItemStack container) {
        CompoundTag tag = container.getTag();
        return tag == null ? 0L : tag.getLong(JUNK_LAYOUT_SEED);
    }

    /**
     * Replaces the junk-layout seed without changing stored items.
     *
     * @param container the storage bucket stack
     */
    public static void rerollJunkLayout(ItemStack container) {
        container
                .getOrCreateTag()
                .putLong(JUNK_LAYOUT_SEED, ThreadLocalRandom.current().nextLong());
    }

    /**
     * Clears fluid, milk, powder-snow, and entity state while preserving stored junk items, their
     * layout seed, set-aside entries, and unrelated NBT.
     *
     * @param stack the bucket stack whose state is read or changed
     */
    public static void clearBucket(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return;
        clearContent(tag);
        removeTagIfEmpty(stack, tag);
    }

    // ---- Load-time admission ----

    /**
     * Admits the NBT of a {@code item} stack as it is loaded from saved data. Junk entries that do
     * not load move to {@link #JUNK_SET_ASIDE}, logged once as they move; set-aside entries that
     * load again return, oldest first, while the bucket has room; entries beyond capacity are set
     * aside rather than lost. Malformed mode-based state is logged with its full payload and
     * removed. Unresolved fluid and entity ids are left in place, so removing another mod does not
     * destroy them. Mutates {@code tag} in place.
     *
     * @param item the item whose loaded state is being admitted
     * @param tag the loaded tag to validate and update
     */
    public static void admitLoadedTag(Item item, CompoundTag tag) {
        Optional<String> contentError = contentError(item, tag);
        if (contentError.isPresent()) {
            SomeBuckets.LOGGER.warn(
                    "Removing malformed {} state ({}): {}",
                    BuiltInRegistries.ITEM.getKey(item),
                    contentError.get(),
                    tag);
            clearContent(tag);
        }

        boolean hasJunk = tag.contains(JUNK_ITEMS) || tag.contains(JUNK_SET_ASIDE);
        if (!hasJunk) return;
        if (!(item instanceof JBItem bucket)) {
            SomeBuckets.LOGGER.warn(
                    "Removing stored items from incompatible item {}: {}",
                    BuiltInRegistries.ITEM.getKey(item),
                    tag);
            tag.remove(JUNK_ITEMS);
            tag.remove(JUNK_SET_ASIDE);
            tag.remove(JUNK_LAYOUT_SEED);
            return;
        }

        ListTag entries = tag.getList(JUNK_ITEMS, Tag.TAG_COMPOUND);
        ListTag setAside = tag.getList(JUNK_SET_ASIDE, Tag.TAG_COMPOUND);
        ListTag kept = new ListTag();
        ListTag aside = new ListTag();
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            if (kept.size() < bucket.getCapacity() && loadsAsStorable(entry)) {
                kept.add(entry);
            } else {
                SomeBuckets.LOGGER.warn(
                        "Setting aside {} entry that cannot be stored: {}",
                        BuiltInRegistries.ITEM.getKey(item),
                        entry);
                aside.add(entry);
            }
        }
        boolean restored = false;
        for (int i = 0; i < setAside.size(); i++) {
            CompoundTag entry = setAside.getCompound(i);
            if (kept.size() < bucket.getCapacity() && loadsAsStorable(entry)) {
                kept.add(entry);
                restored = true;
            } else {
                aside.add(entry);
            }
        }
        if (restored) {
            SomeBuckets.LOGGER.info(
                    "Restored set-aside {} entries that load again",
                    BuiltInRegistries.ITEM.getKey(item));
        }

        if (kept.isEmpty()) {
            tag.remove(JUNK_ITEMS);
            tag.remove(JUNK_LAYOUT_SEED);
        } else {
            tag.put(JUNK_ITEMS, kept);
        }
        if (aside.isEmpty()) {
            tag.remove(JUNK_SET_ASIDE);
        } else {
            tag.put(JUNK_SET_ASIDE, aside);
        }
    }

    private static boolean loadsAsStorable(CompoundTag entry) {
        return JBItem.isStorableEntry(ItemStack.of(entry));
    }

    // ---- Invariants ----

    /*
     * Checks mode-based state against the item holding it: exactly one recognized payload, on an
     * item that can hold it, within that item's capacity. Unregistered fluid and entity ids are
     * accepted.
     */
    private static Optional<String> contentError(Item item, CompoundTag tag) {
        Mode mode = Mode.fromNbt(tag.getString(MODE));
        if (mode == Mode.NONE) {
            boolean stray =
                    tag.contains(MODE)
                            || tag.contains(AMOUNT)
                            || tag.contains(FLUID_STACK)
                            || tag.contains(POWDER_UNITS)
                            || tag.contains(ENTITY_TYPE)
                            || tag.contains(ENTITIES);
            return stray ? Optional.of("content without a recognized mode") : Optional.empty();
        }
        return switch (mode) {
            case FLUID -> {
                CompoundTag fluid = tag.getCompound(FLUID_STACK);
                yield fluid.getInt(FLUID_AMOUNT) <= 0
                        ? Optional.of("fluid mode without fluid")
                        : fluidError(item, fluid.getInt(FLUID_AMOUNT));
            }
            case MILK ->
                    tag.getInt(AMOUNT) <= 0
                            ? Optional.of("milk mode without milk")
                            : milkError(item, tag.getInt(AMOUNT));
            case POWDER_SNOW ->
                    tag.getInt(POWDER_UNITS) <= 0
                            ? Optional.of("powder-snow mode without powder")
                            : powderError(item, tag.getInt(POWDER_UNITS));
            case ENTITY -> {
                int count = tag.getList(ENTITIES, Tag.TAG_COMPOUND).size();
                yield count == 0
                        ? Optional.of("entity mode without entities")
                        : entitiesError(item, count);
            }
            case NONE -> Optional.empty();
        };
    }

    private static Optional<String> fluidError(Item item, int amount) {
        if (item instanceof BBItem bucket) {
            return amount > bucket.getCapacityMb()
                    ? Optional.of("fluid amount exceeds the bucket capacity")
                    : Optional.empty();
        }
        if (item instanceof SBItem) {
            return amount != FluidBucketItem.BUCKET_VOLUME_MB
                    ? Optional.of("Source Bucket fluid amount is not exactly one bucket")
                    : Optional.empty();
        }
        return Optional.of("fluid on an incompatible item");
    }

    private static Optional<String> milkError(Item item, int amount) {
        if (item instanceof BBItem bucket) {
            return amount > bucket.getCapacityMb()
                    ? Optional.of("milk amount exceeds the bucket capacity")
                    : Optional.empty();
        }
        if (item instanceof SBItem) {
            return amount != FluidBucketItem.BUCKET_VOLUME_MB
                    ? Optional.of("Source Bucket milk amount is not exactly one bucket")
                    : Optional.empty();
        }
        return Optional.of("milk on an incompatible item");
    }

    private static Optional<String> powderError(Item item, int units) {
        if (!(item instanceof BBItem bucket))
            return Optional.of("powder snow on an incompatible item");
        return units > bucket.getCapacityUnits()
                ? Optional.of("powder-snow amount exceeds the bucket capacity")
                : Optional.empty();
    }

    private static Optional<String> entitiesError(Item item, int count) {
        if (!(item instanceof MBItem)) return Optional.of("captured mobs on an incompatible item");
        return count > MBItem.MAX_MOBS
                ? Optional.of("captured-mob count exceeds the bucket capacity")
                : Optional.empty();
    }

    private static void clearContent(CompoundTag tag) {
        tag.remove(MODE);
        tag.remove(AMOUNT);
        tag.remove(FLUID_STACK);
        tag.remove(POWDER_UNITS);
        tag.remove(ENTITY_TYPE);
        tag.remove(ENTITIES);
    }

    private static void removeTagIfEmpty(ItemStack stack, CompoundTag tag) {
        if (tag.isEmpty()) stack.setTag(null);
    }
}
