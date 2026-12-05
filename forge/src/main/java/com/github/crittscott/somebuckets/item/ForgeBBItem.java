package com.github.crittscott.somebuckets.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;

/**
 * Forge finite-bucket item shell providing stack-aware crafting remainder hooks and the lava-fuel
 * burn time.
 */
public final class ForgeBBItem extends BBItem {
    /**
     * Creates a Forge finite bucket with the given whole-bucket capacity.
     *
     * @param properties item properties
     * @param capacityUnits capacity in whole bucket volumes
     */
    public ForgeBBItem(Properties properties, int capacityUnits) {
        super(properties, capacityUnits);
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
