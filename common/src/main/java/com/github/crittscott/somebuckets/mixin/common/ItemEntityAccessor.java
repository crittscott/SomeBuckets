package com.github.crittscott.somebuckets.mixin.common;

import net.minecraft.world.entity.item.ItemEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.UUID;

import javax.annotation.Nullable;

/** Reads the player an item entity was dropped for, which vanilla pickup alone may collect. */
@Mixin(ItemEntity.class)
public interface ItemEntityAccessor {
    /**
     * Reads the player targeted by the item entity.
     *
     * @return the target player UUID, or null if untargeted
     */
    @Nullable
    @Accessor("target")
    UUID somebuckets$getTarget();
}
