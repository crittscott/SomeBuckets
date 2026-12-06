package com.github.crittscott.somebuckets.client;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;

/**
 * Ids of the item-definition types Some Buckets adds: the {@link FluidBucketModel} and {@link
 * MobBucketModel} item models, the {@link JunkContentsRenderer} special renderer, and the {@link
 * MobEggColors.Tint} tint source. Each loader registers them with their codecs before the first
 * client resource load.
 */
@Environment(EnvType.CLIENT)
public final class ClientModelTypes {
    /** Identifier for the fluid bucket item model. */
    public static final Identifier FLUID_BUCKET = SomeBuckets.id("fluid_bucket");

    /** Identifier for the junk bucket contents model. */
    public static final Identifier JUNK_CONTENTS = SomeBuckets.id("junk_contents");

    /** Identifier for the mob bucket item model. */
    public static final Identifier MOB_BUCKET = SomeBuckets.id("mob_bucket");

    /** Identifier for the mob egg item model. */
    public static final Identifier MOB_EGG = SomeBuckets.id("mob_egg");

    private ClientModelTypes() {}
}
