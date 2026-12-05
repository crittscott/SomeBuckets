package com.github.crittscott.somebuckets.fluid;

import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraftforge.fluids.FluidStack;

/** Converts between Forge's fluid value and the loader-neutral {@link StoredFluid}. */
public final class ForgeFluidStacks {
    private ForgeFluidStacks() {}

    /**
     * Converts stored fluid to a Forge fluid stack.
     *
     * @param fluid the stored fluid
     * @return the Forge stack, or {@link FluidStack#EMPTY} for empty content
     */
    public static FluidStack of(StoredFluid fluid) {
        return fluid.isEmpty()
                ? FluidStack.EMPTY
                : new FluidStack(fluid.fluid(), fluid.amount(), fluid.variantTag());
    }

    /**
     * The loader-neutral value of {@code stack}, or {@link StoredFluid#EMPTY} for an empty stack.
     *
     * @param stack the Forge fluid stack
     * @return the corresponding stored fluid, or empty for an empty stack
     */
    public static StoredFluid stored(FluidStack stack) {
        return stack.isEmpty()
                ? StoredFluid.EMPTY
                : new StoredFluid(stack.getFluid(), stack.getAmount(), stack.getTag());
    }

    /**
     * Creates a copy of {@code stack} holding {@code amount} millibuckets.
     *
     * @param stack the source fluid stack
     * @param amount the amount in millibuckets for the copy
     * @return the resized fluid stack
     */
    public static FluidStack resized(FluidStack stack, int amount) {
        return new FluidStack(stack.getFluid(), amount, stack.getTag());
    }
}
