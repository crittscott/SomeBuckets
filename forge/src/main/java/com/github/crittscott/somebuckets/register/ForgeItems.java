package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.github.crittscott.somebuckets.item.ForgeBBItem;
import com.github.crittscott.somebuckets.item.ForgeJBItem;
import com.github.crittscott.somebuckets.item.ForgeMBItem;
import com.github.crittscott.somebuckets.item.ForgeSBItem;
import com.github.crittscott.somebuckets.item.ForgeTBItem;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registers the mod's six bucket items. */
public class ForgeItems {
    /** Deferred item registry. */
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SomeBuckets.MODID);

    // Items
    /** Huge Bucket item. */
    public static final RegistryObject<Item> BIG_BUCKET_64 =
            ITEMS.register(
                    BucketDefinitions.HUGE_BUCKET_ID.getPath(),
                    () ->
                            new ForgeBBItem(
                                    new Item.Properties(),
                                    BucketDefinitions.HUGE_BUCKET_CAPACITY_UNITS));

    /** Big Bucket item. */
    public static final RegistryObject<Item> BIG_BUCKET_8 =
            ITEMS.register(
                    BucketDefinitions.BIG_BUCKET_ID.getPath(),
                    () ->
                            new ForgeBBItem(
                                    new Item.Properties(),
                                    BucketDefinitions.BIG_BUCKET_CAPACITY_UNITS));

    /** Junk Bucket item. */
    public static final RegistryObject<Item> JUNK_BUCKET =
            ITEMS.register(
                    BucketDefinitions.JUNK_BUCKET_ID.getPath(),
                    () ->
                            new ForgeJBItem(
                                    new Item.Properties(),
                                    BucketDefinitions.JUNK_BUCKET_CAPACITY_STACKS));

    /** Mob Bucket item. */
    public static final RegistryObject<Item> MOB_BUCKET =
            ITEMS.register(
                    BucketDefinitions.MOB_BUCKET_ID.getPath(),
                    () -> new ForgeMBItem(new Item.Properties()));

    /** Source Bucket item. */
    public static final RegistryObject<Item> SOURCE_BUCKET =
            ITEMS.register(
                    BucketDefinitions.SOURCE_BUCKET_ID.getPath(),
                    () -> new ForgeSBItem(new Item.Properties()));

    /** Trash Bucket item. */
    public static final RegistryObject<Item> TRASH_BUCKET =
            ITEMS.register(
                    BucketDefinitions.TRASH_BUCKET_ID.getPath(),
                    () -> new ForgeTBItem(new Item.Properties()));

    /**
     * Registers the items.
     *
     * @param eventBus the mod event bus
     */
    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
