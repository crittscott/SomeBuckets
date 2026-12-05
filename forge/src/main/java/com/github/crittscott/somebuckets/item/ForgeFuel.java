package com.github.crittscott.somebuckets.item;

import net.minecraft.world.item.ItemStack;

/**
 * Forge-only fuel policy for fluid buckets; Forge's item hook provides no current fuel-values
 * context.
 */
public final class ForgeFuel {
    /** Burn time in ticks assigned to eligible lava bucket fuel. */
    public static final int LAVA_BUCKET_BURN_TIME_TICKS = 20_000;

    private ForgeFuel() {}

    /**
     * Determines the burn time for a bucket stack.
     *
     * @param stack stack to check for lava fuel eligibility
     * @return the lava bucket burn time in ticks when eligible, otherwise zero
     */
    public static int burnTime(ItemStack stack) {
        return FluidBucketItem.isLavaFuel(stack) ? LAVA_BUCKET_BURN_TIME_TICKS : 0;
    }
}
