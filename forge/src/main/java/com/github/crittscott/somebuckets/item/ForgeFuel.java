package com.github.crittscott.somebuckets.item;

import net.minecraft.world.item.ItemStack;

/**
 * Forge-only fuel policy for fluid buckets; Forge's item hook provides no current fuel-values
 * context.
 */
public final class ForgeFuel {
    /** Burn time in ticks for a bucket-volume of lava. */
    public static final int LAVA_BUCKET_BURN_TIME_TICKS = 20_000;

    private ForgeFuel() {}

    /**
     * Returns the burn time of a stack as fuel.
     *
     * @param stack the stack being burned
     * @return the burn time in ticks, or 0 when it is not fuel
     */
    public static int burnTime(ItemStack stack) {
        return FluidBucketItem.isLavaFuel(stack) ? LAVA_BUCKET_BURN_TIME_TICKS : 0;
    }
}
