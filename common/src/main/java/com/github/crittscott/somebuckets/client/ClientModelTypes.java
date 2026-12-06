package com.github.crittscott.somebuckets.client;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

/**
 * Ids of the item-definition types Some Buckets adds: the {@link FluidBucketModel} item model, the
 * {@link JunkContentsRenderer} special renderer, and the {@link MobEggColors.Tint} tint source.
 * Each loader registers them with their codecs before the first client resource load.
 */
@Environment(EnvType.CLIENT)
public final class ClientModelTypes {
    /** Identifier for the fluid bucket item model. */
    public static final ResourceLocation FLUID_BUCKET = SomeBuckets.id("fluid_bucket");

    /** Identifier for the junk contents special renderer. */
    public static final ResourceLocation JUNK_CONTENTS = SomeBuckets.id("junk_contents");

    /** Identifier for the mob egg item tint. */
    public static final ResourceLocation MOB_EGG = SomeBuckets.id("mob_egg");

    private ClientModelTypes() {}
}
