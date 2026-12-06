package com.github.crittscott.somebuckets.item;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.resources.ResourceLocation;

/**
 * Defines the registry identities of the mod's items, their sound, and the custom recipe
 * ingredients the shared recipes name, plus bucket capacities.
 */
public final class BucketDefinitions {
    /** Registry id of the Big Bucket. */
    public static final ResourceLocation BIG_BUCKET_ID = id("big_bucket_8");

    /** Type id of the ingredient matching an empty bucket of a given item. */
    public static final ResourceLocation EMPTY_BUCKET_INGREDIENT_ID = id("empty_bucket");

    /** Registry id of the Huge Bucket. */
    public static final ResourceLocation HUGE_BUCKET_ID = id("big_bucket_64");

    /** Registry id of the Junk Bucket. */
    public static final ResourceLocation JUNK_BUCKET_ID = id("junk_bucket");

    /** Registry id of the Mob Bucket. */
    public static final ResourceLocation MOB_BUCKET_ID = id("mob_bucket");

    /** Registry id of the Source Bucket. */
    public static final ResourceLocation SOURCE_BUCKET_ID = id("source_bucket");

    /** Type id of the ingredient matching any spawn egg. */
    public static final ResourceLocation SPAWN_EGG_INGREDIENT_ID = id("spawn_egg");

    /** Sound event the Trash Bucket plays when it ejects an item. */
    public static final ResourceLocation TRASH_BUCKET_EJECT_SOUND_ID = id("tb_eject");

    /** Registry id of the Trash Bucket. */
    public static final ResourceLocation TRASH_BUCKET_ID = id("trash_bucket");

    /** JSON key naming the item in the empty-bucket ingredient. */
    public static final String INGREDIENT_ITEM_KEY = "item";

    /** Big Bucket capacity in bucket volumes. */
    public static final int BIG_BUCKET_CAPACITY_UNITS = 8;

    /** Huge Bucket capacity in bucket volumes. */
    public static final int HUGE_BUCKET_CAPACITY_UNITS = 64;

    /** Junk Bucket capacity in item stacks. */
    public static final int JUNK_BUCKET_CAPACITY_STACKS = 9;

    /** Trash Bucket capacity in item stacks. */
    public static final int TRASH_BUCKET_CAPACITY_STACKS = 1;

    private BucketDefinitions() {}

    private static ResourceLocation id(String path) {
        return new ResourceLocation(SomeBuckets.MODID, path);
    }
}
