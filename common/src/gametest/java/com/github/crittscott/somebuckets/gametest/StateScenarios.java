package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.item.BBItem;
import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.github.crittscott.somebuckets.item.MBItem;
import com.github.crittscott.somebuckets.item.SomeBucketItem;
import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.register.ModDataComponentTypes;
import com.github.crittscott.somebuckets.util.BucketState;
import com.github.crittscott.somebuckets.util.BucketStateMigration;
import com.github.crittscott.somebuckets.util.StoredFluid;
import com.mojang.serialization.JsonOps;

import io.netty.buffer.Unpooled;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Cross-loader bucket-state scenarios; each loader wraps every method as a GameTest. */
final class StateScenarios {
    private StateScenarios() {}

    /**
     * No in-game form: asks the loader for water and lava bucket sounds and verifies each reports
     * the vanilla bucket's own fill and empty sound.
     *
     * @param helper the GameTest harness
     */
    static void vanilla_fluids_report_their_bucket_sounds(GameTestHelper helper) {
        StoredFluid water = new StoredFluid(Fluids.WATER, 1000);
        StoredFluid lava = new StoredFluid(Fluids.LAVA, 1000);
        BucketOperations operations = BucketOperations.get();
        GameTestSupport.check(
                operations.fillSound(water).orElse(null) == SoundEvents.BUCKET_FILL,
                "Water did not report the vanilla fill sound");
        GameTestSupport.check(
                operations.emptySound(water).orElse(null) == SoundEvents.BUCKET_EMPTY,
                "Water did not report the vanilla empty sound");
        GameTestSupport.check(
                operations.fillSound(lava).orElse(null) == SoundEvents.BUCKET_FILL_LAVA,
                "Lava did not report the vanilla lava fill sound");
        GameTestSupport.check(
                operations.emptySound(lava).orElse(null) == SoundEvents.BUCKET_EMPTY_LAVA,
                "Lava did not report the vanilla lava empty sound");
        helper.succeed();
    }

    /**
     * No in-game form: reads every bucket-state accessor on pristine stacks and verifies no
     * component is attached.
     *
     * @param helper the GameTest harness
     */
    static void pristine_bucket_reads_do_not_attach_components(GameTestHelper helper) {
        ItemStack stack = GameTestSupport.big8();

        GameTestSupport.assertNoBucketState(stack, "Pristine bucket");
        GameTestSupport.check(
                BucketState.getMode(stack) == BucketState.Mode.NONE,
                "Pristine bucket had a content mode");
        GameTestSupport.check(BucketState.getAmount(stack) == 0, "Pristine bucket had an amount");
        GameTestSupport.check(
                BucketState.getStoredFluid(stack).isEmpty(), "Pristine bucket had fluid");
        GameTestSupport.check(
                BucketState.getPowderUnits(stack) == 0, "Pristine bucket had powder snow");
        GameTestSupport.check(
                BucketState.getEntityCount(stack) == 0, "Pristine bucket had entities");
        GameTestSupport.check(
                BucketState.getCurrentEntityType(stack) == null,
                "Pristine bucket had an entity type");
        GameTestSupport.check(
                BucketState.getStoredItems(stack).isEmpty(), "Pristine bucket had stored items");
        GameTestSupport.assertNoBucketState(stack, "Pristine bucket after reads");
        helper.succeed();
    }

    /**
     * No in-game form: clears bucket content and verifies all owned components disappear while
     * unrelated components survive.
     *
     * @param helper the GameTest harness
     */
    static void clear_removes_all_content_and_preserves_unrelated_components(
            GameTestHelper helper) {
        ItemStack stack = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2000);
        GameTestSupport.updateCustomData(stack, tag -> tag.putString("Unrelated", "preserve-me"));

        BucketState.clearBucket(stack);

        GameTestSupport.assertNoBucketState(stack, "after clearBucket");
        CompoundTag remaining = GameTestSupport.copyCustomData(stack);
        GameTestSupport.check(
                remaining != null && "preserve-me".equals(remaining.getStringOr("Unrelated", "")),
                "clearBucket removed unrelated custom data");
        helper.succeed();
    }

    /**
     * No in-game form: writes zero-valued fluid, milk, powder, and entity state and requires
     * canonical component-free emptiness.
     *
     * @param helper the GameTest harness
     */
    static void zero_content_mutators_leave_canonical_empty_state(GameTestHelper helper) {
        ItemStack milk = GameTestSupport.milk(GameTestSupport.big8(), 0);
        ItemStack powder = GameTestSupport.powder(GameTestSupport.big8(), 0);
        ItemStack fluid = GameTestSupport.big8();
        BucketState.setStoredFluid(fluid, StoredFluid.EMPTY);

        GameTestSupport.assertNoBucketState(milk, "zero milk setter");
        GameTestSupport.assertNoBucketState(powder, "zero powder setter");
        GameTestSupport.assertNoBucketState(fluid, "empty fluid setter");
        helper.succeed();
    }

    /**
     * No in-game form: serializes and reads stored item entries and verifies order, counts, and
     * component data round-trip.
     *
     * @param helper the GameTest harness
     */
    static void stored_items_round_trip_with_order_counts_and_tags(GameTestHelper helper) {
        ItemStack first = new ItemStack(Items.DIAMOND, 3);
        GameTestSupport.updateCustomData(first, tag -> tag.putString("Marker", "first"));
        ItemStack second = new ItemStack(Items.APPLE, 7);
        ItemStack bucket = GameTestSupport.junk();

        BucketState.setStoredItems(bucket, List.of(first, ItemStack.EMPTY, second));

        GameTestSupport.assertStored(helper, bucket, first, second);
        helper.succeed();
    }

    /**
     * No in-game form: a partial Big Bucket holding one fluid variant accepts that variant, refuses
     * the same fluid with different or no variant data, and keeps its variant through item
     * persistence.
     *
     * @param helper the GameTest harness
     */
    static void partial_bucket_refuses_different_fluid_variant(GameTestHelper helper) {
        StoredFluid variantA = new StoredFluid(Fluids.WATER, 1_000, variantPatch("a"));
        StoredFluid variantB = new StoredFluid(Fluids.WATER, 1_000, variantPatch("b"));
        StoredFluid plain = new StoredFluid(Fluids.WATER, 1_000);
        ItemStack bucket = GameTestSupport.big8();
        BucketState.setStoredFluid(bucket, variantA.withAmount(2_000));

        GameTestSupport.check(
                BBItem.canAcceptFluidUnit(bucket, variantA),
                "Partial bucket refused its own fluid variant");
        GameTestSupport.check(
                !BBItem.canAcceptFluidUnit(bucket, variantB),
                "Partial bucket accepted the same fluid with different variant data");
        GameTestSupport.check(
                !BBItem.canAcceptFluidUnit(bucket, plain),
                "Partial bucket accepted the same fluid without its variant data");

        ItemStack reloaded =
                GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, bucket));
        StoredFluid restored = BucketState.getStoredFluid(reloaded);
        GameTestSupport.check(
                restored.isSameVariant(variantA) && restored.amount() == 2_000,
                "Fluid variant data did not survive item persistence: " + restored);
        helper.succeed();
    }

    /**
     * No in-game form: mutates returned stored-item copies and writes empties to verify reads are
     * detached and empty state is removed.
     *
     * @param helper the GameTest harness
     */
    static void stored_item_reads_are_detached_and_empty_writes_clean_components(
            GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.junk();
        GameTestSupport.updateCustomData(bucket, tag -> tag.putString("Unrelated", "preserve-me"));
        BucketState.setStoredItems(bucket, List.of(new ItemStack(Items.APPLE, 4)));

        List<ItemStack> detached = BucketState.getStoredItems(bucket);
        detached.get(0).grow(10);
        detached.clear();

        GameTestSupport.assertStored(helper, bucket, new ItemStack(Items.APPLE, 4));
        BucketState.setStoredItems(bucket, List.of(ItemStack.EMPTY));
        GameTestSupport.assertStored(helper, bucket);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(bucket),
                                                "Required custom-data fixture is absent")
                                        .getStringOr("Unrelated", "")),
                "Clearing stored items removed unrelated custom data");

        ItemStack cleanBucket = GameTestSupport.junk();
        BucketState.setStoredItems(cleanBucket, List.of(new ItemStack(Items.DIAMOND)));
        BucketState.setStoredItems(cleanBucket, List.of());
        GameTestSupport.assertNoBucketState(
                cleanBucket, "after clearing the only stored-item state");
        helper.succeed();
    }

    /**
     * No in-game form: a Big Bucket whose stored amount is at the integer limit and a Mob Bucket
     * holding eight mobs both report no room, so capacity arithmetic cannot overflow into room.
     *
     * @param helper the GameTest harness
     */
    static void full_buckets_report_no_room(GameTestHelper helper) {
        ItemStack overflowProbe = GameTestSupport.big8();
        overflowProbe.set(
                ModDataComponentTypes.FLUID_CONTENT,
                new StoredFluid(Fluids.WATER, Integer.MAX_VALUE, DataComponentPatch.EMPTY));
        GameTestSupport.check(
                !BBItem.canAcceptFluidUnit(overflowProbe, new StoredFluid(Fluids.WATER, 1_000)),
                "Overflowing fluid arithmetic reported room in a full bucket");

        ItemStack mob = GameTestSupport.mob();
        for (int i = 0; i < BucketDefinitions.MOB_BUCKET_CAPACITY_MOBS; i++) {
            BucketState.addEntitySnapshot(mob, "minecraft:pig", new CompoundTag());
        }
        GameTestSupport.check(
                !MBItem.canAccept(mob, EntityTypes.PIG),
                "A full Mob Bucket reported room for another mob");
        helper.succeed();
    }

    /**
     * No in-game form: every enclosing-item invariant is enforced again when untrusted stack data
     * loads.
     *
     * @param helper the GameTest harness
     */
    static void load_time_admission_discards_invalid_state(GameTestHelper helper) {
        ItemStack multipleKinds = GameTestSupport.big8();
        multipleKinds.set(
                ModDataComponentTypes.FLUID_CONTENT, new StoredFluid(Fluids.WATER, 1_000));
        multipleKinds.set(ModDataComponentTypes.MILK_AMOUNT, 1_000);
        assertRejectedAfterLoad(helper, multipleKinds, "multiple exclusive content components");
        assertRejectedAfterNetworkDecode(helper, multipleKinds);

        ItemStack incompatibleFluid = GameTestSupport.junk();
        incompatibleFluid.set(
                ModDataComponentTypes.FLUID_CONTENT, new StoredFluid(Fluids.WATER, 1_000));
        assertRejectedAfterLoad(helper, incompatibleFluid, "fluid on an incompatible bucket");

        ItemStack excessiveFluid = GameTestSupport.big8();
        excessiveFluid.set(
                ModDataComponentTypes.FLUID_CONTENT, new StoredFluid(Fluids.WATER, 9_000));
        assertRejectedAfterLoad(helper, excessiveFluid, "fluid above Big Bucket capacity");

        ItemStack excessiveSourceFluid = GameTestSupport.source();
        excessiveSourceFluid.set(
                ModDataComponentTypes.FLUID_CONTENT, new StoredFluid(Fluids.WATER, 2_000));
        assertRejectedAfterLoad(helper, excessiveSourceFluid, "multi-unit Source fluid");

        ItemStack incompatibleMilk = GameTestSupport.mob();
        incompatibleMilk.set(ModDataComponentTypes.MILK_AMOUNT, 1_000);
        assertRejectedAfterLoad(helper, incompatibleMilk, "milk on an incompatible bucket");

        ItemStack excessiveMilk = GameTestSupport.big8();
        excessiveMilk.set(ModDataComponentTypes.MILK_AMOUNT, 9_000);
        assertRejectedAfterLoad(helper, excessiveMilk, "milk above Big Bucket capacity");

        ItemStack excessiveSourceMilk = GameTestSupport.source();
        excessiveSourceMilk.set(ModDataComponentTypes.MILK_AMOUNT, 2_000);
        assertRejectedAfterLoad(helper, excessiveSourceMilk, "multi-unit Source milk");

        ItemStack incompatiblePowder = GameTestSupport.source();
        incompatiblePowder.set(ModDataComponentTypes.POWDER_UNITS, 1);
        assertRejectedAfterLoad(
                helper, incompatiblePowder, "powder snow on an incompatible bucket");

        ItemStack excessivePowder = GameTestSupport.big8();
        excessivePowder.set(ModDataComponentTypes.POWDER_UNITS, 9);
        assertRejectedAfterLoad(helper, excessivePowder, "powder snow above Big Bucket capacity");

        ItemStack incompatibleMobs = GameTestSupport.big8();
        incompatibleMobs.set(
                ModDataComponentTypes.CAPTURED_MOBS,
                new ModDataComponentTypes.CapturedMobs(
                        Identifier.parse("minecraft:pig"), List.of(new CompoundTag())));
        assertRejectedAfterLoad(
                helper, incompatibleMobs, "captured mobs on an incompatible bucket");

        ItemStack emptyJunk = GameTestSupport.junk();
        emptyJunk.set(
                ModDataComponentTypes.JUNK_CONTENTS,
                new ModDataComponentTypes.JunkContents(List.of(), 0L, List.of()));
        assertRejectedAfterLoad(helper, emptyJunk, "empty junk component");

        List<ModDataComponentTypes.SetAside> tooManySetAside = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            CompoundTag removedItem = new CompoundTag();
            removedItem.putString("id", "missingmod:removed_item_" + i);
            removedItem.putInt("count", 1);
            tooManySetAside.add(new ModDataComponentTypes.SetAside.Raw(removedItem));
        }
        ItemStack excessiveSetAside = GameTestSupport.junk();
        excessiveSetAside.set(
                ModDataComponentTypes.JUNK_CONTENTS,
                new ModDataComponentTypes.JunkContents(List.of(), 0L, tooManySetAside));
        assertRejectedAfterLoad(helper, excessiveSetAside, "too many set-aside junk entries");

        ItemStack incompatibleJunk = GameTestSupport.big8();
        incompatibleJunk.set(
                ModDataComponentTypes.JUNK_CONTENTS,
                new ModDataComponentTypes.JunkContents(
                        List.of(new ItemStack(Items.APPLE)), 0L, List.of()));
        assertRejectedAfterLoad(
                helper, incompatibleJunk, "junk contents on an incompatible bucket");

        ItemStack excessiveJunk = GameTestSupport.trash();
        excessiveJunk.set(
                ModDataComponentTypes.JUNK_CONTENTS,
                new ModDataComponentTypes.JunkContents(
                        List.of(new ItemStack(Items.APPLE), new ItemStack(Items.DIAMOND)),
                        0L,
                        List.of()));
        assertRejectedAfterLoad(helper, excessiveJunk, "too many Trash Bucket entries");

        ItemStack nestedJunk = GameTestSupport.junk();
        nestedJunk.set(
                ModDataComponentTypes.JUNK_CONTENTS,
                new ModDataComponentTypes.JunkContents(
                        List.of(GameTestSupport.trash()), 0L, List.of()));
        assertRejectedByVerification(nestedJunk, "nested storage bucket");

        ItemStack oversizedStack = GameTestSupport.junk();
        oversizedStack.set(
                ModDataComponentTypes.JUNK_CONTENTS,
                new ModDataComponentTypes.JunkContents(
                        List.of(new ItemStack(Items.APPLE, 65)), 0L, List.of()));
        assertRejectedByVerification(oversizedStack, "stored stack above its item limit");
        helper.succeed();
    }

    /**
     * In game: install a resource pack that translates the Big, Junk, and Mob Bucket tooltip keys,
     * switch to that language, and inspect filled examples; all three lines and the stored mob name
     * use the translated text.
     *
     * @param helper the GameTest harness
     */
    static void bucket_tooltips_preserve_translatable_components(GameTestHelper helper) {
        ItemStack big = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2000);
        ItemStack junk = GameTestSupport.junk();
        ItemStack mob = GameTestSupport.mob();
        BucketState.addEntitySnapshot(mob, "minecraft:pig", new CompoundTag());

        String bigTooltip = firstTooltipJson(helper, big);
        String junkTooltip = firstTooltipJson(helper, junk);
        String mobTooltip = firstTooltipJson(helper, mob);

        GameTestSupport.check(
                bigTooltip.contains("\"translate\":\"tooltip.somebuckets.big_bucket.fluid\""),
                "Big Bucket tooltip is not translatable: " + bigTooltip);
        GameTestSupport.check(
                junkTooltip.contains("\"translate\":\"tooltip.somebuckets.storage_bucket.stacks\""),
                "Storage Bucket tooltip is not translatable: " + junkTooltip);
        GameTestSupport.check(
                mobTooltip.contains("\"translate\":\"tooltip.somebuckets.mob_bucket.contents\""),
                "Mob Bucket tooltip is not translatable: " + mobTooltip);
        GameTestSupport.check(
                mobTooltip.contains("\"translate\":\"entity.minecraft.pig\""),
                "Mob Bucket tooltip flattened the entity name: " + mobTooltip);
        helper.succeed();
    }

    /**
     * No in-game form: appends and removes entity snapshots, verifying FIFO order and canonical
     * empty state after the final removal.
     *
     * @param helper the GameTest harness
     */
    static void entity_snapshots_are_fifo_and_final_removal_is_canonical(GameTestHelper helper) {
        ItemStack bucket = GameTestSupport.mob();
        CompoundTag first = new CompoundTag();
        first.putString("Marker", "first");
        CompoundTag second = new CompoundTag();
        second.putString("Marker", "second");
        GameTestSupport.updateCustomData(bucket, tag -> tag.putString("Unrelated", "preserve-me"));
        BucketState.addEntitySnapshot(bucket, "minecraft:pig", first);
        BucketState.addEntitySnapshot(bucket, "minecraft:pig", second);

        GameTestSupport.check(
                "first"
                        .equals(
                                BucketState.copyFirstEntitySnapshot(bucket)
                                        .getStringOr("Marker", "")),
                "First entity snapshot was not first");
        BucketState.removeFirstEntitySnapshot(bucket);
        GameTestSupport.check(
                "second"
                        .equals(
                                BucketState.copyFirstEntitySnapshot(bucket)
                                        .getStringOr("Marker", "")),
                "Second entity snapshot was not first after one removal");
        BucketState.removeFirstEntitySnapshot(bucket);

        GameTestSupport.assertEmpty(bucket);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(bucket),
                                                "Required custom-data fixture is absent")
                                        .getStringOr("Unrelated", "")),
                "Final entity removal discarded unrelated components");
        helper.succeed();
    }

    /**
     * No in-game form: round-trips Mob Bucket state through its network codec.
     *
     * @param helper the GameTest harness
     */
    // The 26.2 network codec fixture retains its explicit registry-aware buffer context.
    @SuppressWarnings("deprecation")
    static void entity_snapshot_network_sync_preserves_payloads(GameTestHelper helper) {
        CompoundTag first = new CompoundTag();
        first.putString("Marker", "first");
        CompoundTag second = new CompoundTag();
        second.putInt("HealthMarker", 17);
        ModDataComponentTypes.CapturedMobs original =
                new ModDataComponentTypes.CapturedMobs(
                        Identifier.parse("minecraft:pig"), List.of(first, second));
        RegistryFriendlyByteBuf buffer =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            ModDataComponentTypes.CapturedMobs.STREAM_CODEC.encode(buffer, original);
            ModDataComponentTypes.CapturedMobs decoded =
                    ModDataComponentTypes.CapturedMobs.STREAM_CODEC.decode(buffer);
            GameTestSupport.check(
                    decoded.equals(original),
                    "Mob Bucket network round-trip changed the stored snapshots");
        } finally {
            buffer.release();
        }
        helper.succeed();
    }

    /**
     * No in-game form: round-trips variant-bearing fluid state and rejects an empty fluid identity.
     *
     * @param helper the GameTest harness
     */
    // The 26.2 network codec fixture retains its explicit registry-aware buffer context.
    @SuppressWarnings("deprecation")
    static void fluid_content_network_sync_preserves_variant_and_rejects_empty(
            GameTestHelper helper) {
        StoredFluid original = new StoredFluid(Fluids.WATER, 2_000, variantPatch("network"));
        RegistryFriendlyByteBuf buffer =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            ModDataComponentTypes.FLUID_CONTENT_STREAM_CODEC.encode(buffer, original);
            StoredFluid decoded = ModDataComponentTypes.FLUID_CONTENT_STREAM_CODEC.decode(buffer);
            GameTestSupport.check(
                    decoded.equals(original),
                    "Fluid-content network round-trip changed identity, amount, or variant components");
        } finally {
            buffer.release();
        }

        RegistryFriendlyByteBuf emptyFluid =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            ModDataComponentTypes.FLUID_CONTENT_STREAM_CODEC.encode(
                    emptyFluid, new StoredFluid(Fluids.EMPTY, 1_000));
            expectRuntimeException(
                    () -> ModDataComponentTypes.FLUID_CONTENT_STREAM_CODEC.decode(emptyFluid),
                    "Fluid-content network codec accepted the empty fluid identity");
        } finally {
            emptyFluid.release();
        }
        helper.succeed();
    }

    /**
     * No in-game form: round-trips complete Junk state and rejects a tenth set-aside entry.
     *
     * @param helper the GameTest harness
     */
    // The 26.2 network codec fixture retains its explicit registry-aware buffer context.
    @SuppressWarnings("deprecation")
    static void junk_contents_network_sync_bounds_set_aside_entries(GameTestHelper helper) {
        ItemStack stored = new ItemStack(Items.APPLE, 3);
        GameTestSupport.updateCustomData(stored, tag -> tag.putString("Marker", "stored"));
        CompoundTag raw = new CompoundTag();
        raw.putString("id", "missingmod:removed_item");
        raw.putInt("count", 1);
        ModDataComponentTypes.JunkContents original =
                new ModDataComponentTypes.JunkContents(
                        List.of(stored),
                        0xD1B54A32D192ED03L,
                        List.of(
                                new ModDataComponentTypes.SetAside.Restorable(
                                        new ItemStack(Items.DIAMOND, 2)),
                                new ModDataComponentTypes.SetAside.Raw(raw)));
        RegistryFriendlyByteBuf buffer =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            ModDataComponentTypes.JunkContents.STREAM_CODEC.encode(buffer, original);
            ModDataComponentTypes.JunkContents decoded =
                    ModDataComponentTypes.JunkContents.STREAM_CODEC.decode(buffer);
            GameTestSupport.check(
                    decoded.equals(original),
                    "Junk Bucket network round-trip changed items, layout seed, or set-aside entries");
        } finally {
            buffer.release();
        }

        RegistryFriendlyByteBuf oversizedSetAside =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            ItemStack.STREAM_CODEC
                    .apply(ByteBufCodecs.list(9))
                    .encode(oversizedSetAside, List.of());
            ByteBufCodecs.LONG.encode(oversizedSetAside, 0L);
            oversizedSetAside.writeVarInt(10);
            for (int i = 0; i < 10; i++) {
                ModDataComponentTypes.SetAside.STREAM_CODEC.encode(
                        oversizedSetAside,
                        new ModDataComponentTypes.SetAside.Restorable(new ItemStack(Items.APPLE)));
            }
            expectRuntimeException(
                    () -> ModDataComponentTypes.JunkContents.STREAM_CODEC.decode(oversizedSetAside),
                    "Junk Bucket network codec accepted ten set-aside entries");
        } finally {
            oversizedSetAside.release();
        }

        helper.succeed();
    }

    /**
     * No in-game form: guards the crafting remainder a modded recipe that consumes a Big Bucket
     * holding two units of water, milk or powder snow would receive: the bucket with one unit left,
     * while the consumed stack itself is unchanged.
     *
     * @param helper the GameTest harness
     */
    static void finite_crafting_remainders_consume_one_unit(GameTestHelper helper) {
        ItemStack fluid = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2000);
        ItemStack milk = GameTestSupport.milk(GameTestSupport.big8(), 2000);
        ItemStack powder = GameTestSupport.powder(GameTestSupport.big8(), 2);

        GameTestSupport.assertFluid(GameTestSupport.craftingRemainder(fluid), Fluids.WATER, 1000);
        GameTestSupport.assertMilk(GameTestSupport.craftingRemainder(milk), 1000);
        GameTestSupport.assertPowder(GameTestSupport.craftingRemainder(powder), 1);
        GameTestSupport.assertFluid(fluid, Fluids.WATER, 2000);
        GameTestSupport.assertMilk(milk, 2000);
        GameTestSupport.assertPowder(powder, 2);
        helper.succeed();
    }

    /**
     * No in-game form: guards the crafting remainder a modded recipe that consumes a Big Bucket
     * holding its last unit of water, milk or powder snow would receive: a canonical empty Big
     * Bucket.
     *
     * @param helper the GameTest harness
     */
    static void final_finite_crafting_remainder_is_empty(GameTestHelper helper) {
        ItemStack fluid = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 1000);
        ItemStack milk = GameTestSupport.milk(GameTestSupport.big8(), 1000);
        ItemStack powder = GameTestSupport.powder(GameTestSupport.big8(), 1);

        for (ItemStack filled : List.of(fluid, milk, powder)) {
            ItemStack remainder = GameTestSupport.craftingRemainder(filled);
            GameTestSupport.check(
                    remainder.is(filled.getItem()),
                    "Final-unit crafting remainder was not the Big Bucket: " + remainder);
            GameTestSupport.assertEmpty(remainder);
        }
        helper.succeed();
    }

    /**
     * No in-game form: guards that a modded recipe consuming an empty Big Bucket or an unassigned
     * Source Bucket receives no crafting remainder.
     *
     * @param helper the GameTest harness
     */
    static void empty_finite_and_source_buckets_have_no_crafting_remainder(GameTestHelper helper) {
        GameTestSupport.check(
                GameTestSupport.craftingRemainder(GameTestSupport.big8()).isEmpty(),
                "Empty Big Bucket had a crafting remainder");
        GameTestSupport.check(
                GameTestSupport.craftingRemainder(GameTestSupport.source()).isEmpty(),
                "Unassigned Source Bucket had a crafting remainder");
        helper.succeed();
    }

    /**
     * In game: on 1.21.1, save a world holding a Big Bucket of water (on Forge, a modded fluid with
     * variant data), a Mob Bucket of pigs, and a Junk Bucket holding items and a filled Big Bucket;
     * open it on this version and confirm every content survives. Automated with hand-built 1.21.1
     * component data, including vanilla data that the data fixer must upgrade.
     *
     * @param helper the GameTest harness
     */
    static void released_bucket_state_loads_in_current_form(GameTestHelper helper) {
        CompoundTag probe = new CompoundTag();
        probe.putString("sb_variant_probe", "released");
        CompoundTag variant;
        if (BucketOperations.get().releasedFluidVariantIsRawTag()) {
            variant = probe;
        } else {
            variant = new CompoundTag();
            variant.put("minecraft:custom_data", probe);
        }
        CompoundTag fluid = releasedFluid("minecraft:water", 2_000);
        fluid.put("variant", variant);
        ItemStack big =
                GameTestSupport.loadStack(
                        helper,
                        savedStack(
                                GameTestSupport.big8(),
                                ModDataComponentTypes.FLUID_CONTENT_ID,
                                fluid));
        GameTestSupport.assertFluid(big, Fluids.WATER, 2_000);
        GameTestSupport.check(
                BucketState.getStoredFluid(big).components().equals(variantPatch("released")),
                "Released fluid variant did not load as custom-data variant components");

        CompoundTag attribute = new CompoundTag();
        attribute.putString("id", "minecraft:generic.movement_speed");
        attribute.putDouble("base", 0.25D);
        ListTag attributes = new ListTag();
        attributes.add(attribute);
        CompoundTag pig = new CompoundTag();
        pig.put("attributes", attributes);
        ListTag entities = new ListTag();
        entities.add(pig);
        CompoundTag mobs = new CompoundTag();
        mobs.putString("entity_type", "minecraft:pig");
        mobs.put("entities", entities);
        ItemStack mobBucket =
                GameTestSupport.loadStack(
                        helper,
                        savedStack(
                                GameTestSupport.mob(),
                                ModDataComponentTypes.CAPTURED_MOBS_ID,
                                mobs));
        CompoundTag snapshot = BucketState.copyFirstEntitySnapshot(mobBucket);
        GameTestSupport.check(
                BucketState.getCurrentEntityType(mobBucket) == EntityTypes.PIG
                        && "minecraft:movement_speed"
                                .equals(
                                        snapshot.getListOrEmpty("attributes")
                                                .getCompoundOrEmpty(0)
                                                .getStringOr("id", ""))
                        && !snapshot.contains("id"),
                "Released mob snapshot was not data-fixed to the current version: " + snapshot);

        CompoundTag fireproof = new CompoundTag();
        fireproof.put("minecraft:fire_resistant", new CompoundTag());
        CompoundTag diamond = new CompoundTag();
        diamond.putString("id", "minecraft:diamond");
        diamond.putInt("count", 2);
        diamond.put("components", fireproof);
        ListTag items = new ListTag();
        items.add(diamond);
        items.add(
                savedStack(
                        GameTestSupport.big8(),
                        ModDataComponentTypes.FLUID_CONTENT_ID,
                        releasedFluid("minecraft:water", 1_000)));
        items.add(savedItem("minecraft:chain", 3));
        CompoundTag junkContents = new CompoundTag();
        junkContents.put("items", items);
        junkContents.putLong("layout_seed", 42L);
        ItemStack junk =
                GameTestSupport.loadStack(
                        helper,
                        savedStack(
                                GameTestSupport.junk(),
                                ModDataComponentTypes.JUNK_CONTENTS_ID,
                                junkContents));
        List<ItemStack> stored = BucketState.getStoredItems(junk);
        GameTestSupport.check(
                stored.size() == 3
                        && stored.get(0).is(Items.DIAMOND)
                        && stored.get(0).getCount() == 2
                        && stored.get(0).has(DataComponents.DAMAGE_RESISTANT),
                "Released junk item was not data-fixed to the current version: " + stored);
        GameTestSupport.assertFluid(stored.get(1), Fluids.WATER, 1_000);
        GameTestSupport.check(
                stored.get(2).is(Items.IRON_CHAIN) && stored.get(2).getCount() == 3,
                "Stored chain item was not migrated to iron_chain");
        GameTestSupport.check(
                BucketState.getJunkLayoutSeed(junk) == 42L
                        && BucketState.getSetAsideCount(junk) == 0,
                "Released junk layout seed was lost or an entry was set aside");

        CompoundTag saved =
                GameTestSupport.saveStack(helper, junk)
                        .getCompound("components")
                        .orElseThrow()
                        .getCompound(ModDataComponentTypes.JUNK_CONTENTS_ID.toString())
                        .orElseThrow();
        GameTestSupport.check(
                saved.getInt(BucketStateMigration.SCHEMA).orElseThrow() == 1
                        && saved.getInt(BucketStateMigration.DATA_VERSION).orElseThrow()
                                == SharedConstants.getCurrentVersion().dataVersion().version(),
                "Loaded junk contents were not saved with current stamps: " + saved);
        GameTestSupport.assertSameStack(
                junk,
                GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, junk)),
                "Current junk contents changed across a save and load");
        GameTestSupport.assertSameStack(
                big,
                GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, big)),
                "Current fluid content changed across a save and load");
        GameTestSupport.assertSameStack(
                mobBucket,
                GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, mobBucket)),
                "Current captured mobs changed across a save and load");
        helper.succeed();
    }

    /**
     * In game: put an item from another mod into a Junk Bucket, remove that mod, and reload; the
     * rest of the bucket loads, its tooltip reports the entry set aside, and restoring the mod and
     * reloading returns the item to the bucket when there is room.
     *
     * @param helper the GameTest harness
     */
    static void unreadable_storage_entries_are_set_aside_and_restored(GameTestHelper helper) {
        ListTag items = new ListTag();
        items.add(savedItem("missingmod:gem", 1));
        items.add(savedItem("minecraft:apple", 5));
        CompoundTag junkContents = new CompoundTag();
        junkContents.put("items", items);
        junkContents.putLong("layout_seed", 7L);
        ItemStack junk =
                GameTestSupport.loadStack(
                        helper,
                        savedStack(
                                GameTestSupport.junk(),
                                ModDataComponentTypes.JUNK_CONTENTS_ID,
                                junkContents));
        List<ItemStack> stored = BucketState.getStoredItems(junk);
        GameTestSupport.check(
                stored.size() == 1
                        && stored.get(0).is(Items.APPLE)
                        && BucketState.getSetAsideCount(junk) == 1,
                "Unreadable junk entry was not set aside beside the readable one: " + stored);

        BucketState.setStoredItems(junk, List.of());
        GameTestSupport.check(
                !BucketState.isEmptyBucket(junk) && BucketState.getSetAsideCount(junk) == 1,
                "Emptying the stored items dropped the set-aside entry or made the bucket empty");
        ItemStack reloaded =
                GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, junk));
        ModDataComponentTypes.JunkContents contents = BucketState.getStoredItemsComponent(reloaded);
        GameTestSupport.check(
                contents != null
                        && contents.setAside().size() == 1
                        && contents.setAside().get(0)
                                instanceof ModDataComponentTypes.SetAside.Raw raw
                        && raw.data() instanceof CompoundTag data
                        && "missingmod:gem".equals(data.getStringOr("id", "")),
                "Set-aside entry did not survive a save and load unchanged");

        GameTestSupport.check(
                restoredCount(helper, GameTestSupport.junk()) == 2,
                "Readable set-aside entry was not restored to a Junk Bucket with room");
        GameTestSupport.check(
                restoredCount(helper, GameTestSupport.trash()) == 1,
                "Readable set-aside entry was restored past the Trash Bucket's capacity");
        helper.succeed();
    }

    private static int restoredCount(GameTestHelper helper, ItemStack bucket) {
        ListTag items = new ListTag();
        items.add(savedItem("minecraft:apple", 1));
        ListTag setAside = new ListTag();
        setAside.add(savedItem("minecraft:diamond", 1));
        CompoundTag junkContents = new CompoundTag();
        junkContents.putInt(BucketStateMigration.SCHEMA, 1);
        junkContents.putInt(
                BucketStateMigration.DATA_VERSION,
                SharedConstants.getCurrentVersion().dataVersion().version());
        junkContents.put("items", items);
        junkContents.putLong("layout_seed", 0L);
        junkContents.put("set_aside", setAside);
        ItemStack loaded =
                GameTestSupport.loadStack(
                        helper,
                        savedStack(bucket, ModDataComponentTypes.JUNK_CONTENTS_ID, junkContents));
        GameTestSupport.check(
                BucketState.getStoredItemCount(loaded) + BucketState.getSetAsideCount(loaded) == 2,
                "A storage-bucket entry was lost while restoring set-aside entries");
        return BucketState.getStoredItemCount(loaded);
    }

    /**
     * In game: put sixteen empty Big Buckets, Huge Buckets, Source Buckets, Junk Buckets, Trash
     * Buckets or Mob Buckets in one slot; a seventeenth starts a new stack. Once a bucket holds
     * something it no longer stacks: picking up a second Big Bucket of water, holding the same
     * amount as the one in your hand, puts it in another slot.
     *
     * @param helper the GameTest harness
     */
    static void variable_stack_size_tracks_fill_state(GameTestHelper helper) {
        for (ItemStack bucket :
                List.of(
                        GameTestSupport.big8(),
                        GameTestSupport.big64(),
                        GameTestSupport.source())) {
            assertMaxStackSize(bucket, 16, "empty");
            ItemStack filled = GameTestSupport.fluid(bucket.copy(), Fluids.WATER, 1000);
            assertMaxStackSize(filled, 1, "water-filled");
            BucketState.clearBucket(filled);
            assertMaxStackSize(filled, 16, "emptied");
        }
        for (ItemStack bucket : List.of(GameTestSupport.junk(), GameTestSupport.trash())) {
            assertMaxStackSize(bucket, 16, "empty");
            ItemStack stored = bucket.copy();
            BucketState.setStoredItems(stored, List.of(new ItemStack(Items.APPLE)));
            assertMaxStackSize(stored, 1, "item-holding");
        }
        assertMaxStackSize(GameTestSupport.mob(), 16, "empty");
        assertMaxStackSize(
                GameTestSupport.storedMob(helper.getLevel(), EntityTypes.PIG, null),
                1,
                "mob-holding");

        ServerPlayer player = GameTestSupport.serverPlayer(helper, new BlockPos(4, 2, 4));
        player.getInventory().setSelectedSlot(0);
        player.setItemInHand(
                InteractionHand.MAIN_HAND,
                GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 1000));
        GameTestSupport.check(
                player.getInventory()
                        .add(GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 1000)),
                "Second water Big Bucket did not fit in the inventory");
        GameTestSupport.check(
                player.getInventory().getItem(0).getCount() == 1,
                "Two water Big Buckets stacked in one slot");
        List<ItemStack> waterBuckets =
                GameTestSupport.inventoryStacks(
                        player, stack -> stack.is(GameTestSupport.big8().getItem()));
        GameTestSupport.check(
                waterBuckets.size() == 2
                        && waterBuckets.stream().allMatch(stack -> stack.getCount() == 1),
                "Expected two separate water Big Buckets in the inventory, got " + waterBuckets);
        helper.succeed();
    }

    private static void assertMaxStackSize(ItemStack stack, int expected, String state) {
        GameTestSupport.check(
                stack.getMaxStackSize() == expected,
                "Max stack size of " + state + " " + stack + " was " + stack.getMaxStackSize());
    }

    // The 26.2 item tooltip override and its fixture use this target tooltip signature.
    @SuppressWarnings("deprecation")
    private static String firstTooltipJson(GameTestHelper helper, ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        stack.getItem()
                .appendHoverText(
                        stack,
                        Item.TooltipContext.of(helper.getLevel()),
                        TooltipDisplay.DEFAULT,
                        tooltip::add,
                        TooltipFlag.Default.NORMAL);
        if (tooltip.isEmpty()) {
            throw new GameTestAssertException(Component.literal("Bucket produced no tooltip"), 0);
        }
        return ComponentSerialization.CODEC
                .encodeStart(
                        helper.getLevel()
                                .registryAccess()
                                .createSerializationContext(JsonOps.INSTANCE),
                        tooltip.get(0))
                .getOrThrow()
                .toString();
    }

    private static DataComponentPatch variantPatch(String marker) {
        CompoundTag tag = new CompoundTag();
        tag.putString("sb_variant_probe", marker);
        return DataComponentPatch.builder()
                .set(DataComponents.CUSTOM_DATA, CustomData.of(tag))
                .build();
    }

    /**
     * No in-game form: drains finite milk in partial and final steps and verifies exact arithmetic
     * and canonical empty state.
     *
     * @param helper the GameTest harness
     */
    static void finite_content_drain_handles_partial_and_final_milk(GameTestHelper helper) {
        ItemStack stack = GameTestSupport.milk(GameTestSupport.big8(), 3000);
        GameTestSupport.updateCustomData(stack, tag -> tag.putString("Unrelated", "preserve-me"));

        int partial = BucketState.drainFiniteContent(stack, 1000);

        GameTestSupport.check(partial == 1000, "Partial milk drain reported " + partial + " mB");
        GameTestSupport.assertMilk(stack, 2000);

        int finalDrain = BucketState.drainFiniteContent(stack, 2000);

        GameTestSupport.check(
                finalDrain == 2000, "Final milk drain reported " + finalDrain + " mB");
        GameTestSupport.assertEmpty(stack);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(stack),
                                                "Required custom-data fixture is absent")
                                        .getStringOr("Unrelated", "")),
                "Milk drain removed unrelated components");
        helper.succeed();
    }

    private static CompoundTag savedItem(String id, int count) {
        CompoundTag item = new CompoundTag();
        item.putString("id", id);
        item.putInt("count", count);
        return item;
    }

    private static CompoundTag savedStack(
            ItemStack bucket, Identifier componentId, CompoundTag component) {
        CompoundTag item = savedItem(BuiltInRegistries.ITEM.getKey(bucket.getItem()).toString(), 1);
        CompoundTag components = new CompoundTag();
        components.put(componentId.toString(), component);
        item.put("components", components);
        return item;
    }

    private static void assertRejectedAfterLoad(
            GameTestHelper helper, ItemStack stack, String description) {
        ItemStack loaded =
                GameTestSupport.loadStack(helper, GameTestSupport.saveStack(helper, stack));
        GameTestSupport.assertNoBucketState(loaded, "load-time admission of " + description);
    }

    // The 26.2 network codec fixture retains its explicit registry-aware buffer context.
    @SuppressWarnings("deprecation")
    private static void assertRejectedAfterNetworkDecode(GameTestHelper helper, ItemStack stack) {
        RegistryFriendlyByteBuf buffer =
                new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            ItemStack.STREAM_CODEC.encode(buffer, stack);
            ItemStack decoded = ItemStack.STREAM_CODEC.decode(buffer);
            GameTestSupport.assertNoBucketState(
                    decoded, "network admission of mutually exclusive components");
        } finally {
            buffer.release();
        }
    }

    private static void assertRejectedByVerification(ItemStack stack, String description) {
        SomeBucketItem.admit(stack);
        GameTestSupport.assertNoBucketState(stack, "decode-time admission of " + description);
    }

    private static CompoundTag releasedFluid(String fluidId, int amount) {
        CompoundTag fluid = new CompoundTag();
        fluid.putString("id", fluidId);
        fluid.putInt("amount", amount);
        return fluid;
    }

    private static void expectRuntimeException(Runnable action, String failureMessage) {
        try {
            action.run();
        } catch (RuntimeException expected) {
            return;
        }
        throw new GameTestAssertException(Component.literal(failureMessage), 0);
    }
}
