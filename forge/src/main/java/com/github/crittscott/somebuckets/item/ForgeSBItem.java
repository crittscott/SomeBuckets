package com.github.crittscott.somebuckets.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;

/**
 * Forge Source Bucket item shell providing stack-aware crafting remainder hooks and the lava-fuel
 * burn time.
 */
public final class ForgeSBItem extends SBItem {
    /**
     * Creates a Forge Source Bucket.
     *
     * @param properties the base item properties
     */
    public ForgeSBItem(Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public ItemStackTemplate getCraftingRemainder(ItemStack stack) {
        return unitRemainderTemplate(stack);
    }

    // There is no vanilla furnace-fuel entry for this item to fall back to, so 0 is the correct
    // non-lava case.
    @Override
    public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
        return ForgeFuel.burnTime(itemStack);
    }
}
