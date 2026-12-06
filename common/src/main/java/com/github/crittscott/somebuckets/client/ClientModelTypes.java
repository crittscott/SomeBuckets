package com.github.crittscott.somebuckets.client;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;

/**
 * Ids of the item-definition types Some Buckets adds: the {@link FluidBucketModel} and {@link
 * MobBucketModel} item models, the {@link JunkContentsRenderer} item model, and the {@link
 * MobEggColors.Tint} tint source. Each loader registers them with their codecs before the first
 * client resource load.
 */
@Environment(EnvType.CLIENT)
public final class ClientModelTypes {
    /** Id of the fluid bucket item model type. */
    public static final Identifier FLUID_BUCKET = SomeBuckets.id("fluid_bucket");

    /** Id of the junk contents item model type. */
    public static final Identifier JUNK_CONTENTS = SomeBuckets.id("junk_contents");

    /** Id of the mob bucket item model type. */
    public static final Identifier MOB_BUCKET = SomeBuckets.id("mob_bucket");

    /** Id of the mob egg tint source type. */
    public static final Identifier MOB_EGG = SomeBuckets.id("mob_egg");

    private ClientModelTypes() {}
}
