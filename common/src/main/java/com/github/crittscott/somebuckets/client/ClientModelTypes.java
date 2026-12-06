package com.github.crittscott.somebuckets.client;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

/**
 * Ids of the item-definition types Some Buckets adds: the {@link FluidBucketModel} and {@link
 * MobBucketModel} item models, the {@link JunkContentsRenderer} special renderer, and the {@link
 * MobEggColors.Tint} tint source. Each loader registers them with their codecs before the first
 * client resource load.
 */
@Environment(EnvType.CLIENT)
public final class ClientModelTypes {
    /** Model type for fluid buckets. */
    public static final ResourceLocation FLUID_BUCKET = SomeBuckets.id("fluid_bucket");

    /** Model type for junk bucket contents. */
    public static final ResourceLocation JUNK_CONTENTS = SomeBuckets.id("junk_contents");

    /** Model type for mob buckets. */
    public static final ResourceLocation MOB_BUCKET = SomeBuckets.id("mob_bucket");

    /** Model type for mob eggs. */
    public static final ResourceLocation MOB_EGG = SomeBuckets.id("mob_egg");

    private ClientModelTypes() {}
}
