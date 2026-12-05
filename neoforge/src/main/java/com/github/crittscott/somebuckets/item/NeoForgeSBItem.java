package com.github.crittscott.somebuckets.item;

import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.FuelValues;

import javax.annotation.Nullable;

/**
 * NeoForge Source Bucket item shell providing stack-aware crafting remainder hooks and the
 * lava-fuel burn time. An allowed-lava Source Bucket burns without depletion because its crafting
 * remainder is the unchanged bucket.
 */
public final class NeoForgeSBItem extends SBItem {
    /**
     * Creates a NeoForge Source Bucket.
     *
     * @param properties the base item properties
     */
    public NeoForgeSBItem(Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        return unitRemainderTemplate(instance);
    }

    // NeoForge's item burn-time hook must return a non-negative value; 0 means "not fuel". There is
    // no vanilla furnace-fuel entry for this item to fall back to, so 0 is the correct non-lava
    // case. Lava burns as long as the current fuel values say a vanilla lava bucket does.
    @Override
    // The 26.1 native fuel path reads the current level FuelValues, preserving datapack fuel
    // settings.
    @SuppressWarnings("deprecation")
    public int getBurnTime(
            ItemStack itemStack, @Nullable RecipeType<?> recipeType, FuelValues fuelValues) {
        return FluidBucketItem.isLavaFuel(itemStack)
                ? fuelValues.burnDuration(new ItemStack(Items.LAVA_BUCKET))
                : 0;
    }
}
