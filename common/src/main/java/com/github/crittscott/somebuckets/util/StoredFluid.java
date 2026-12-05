package com.github.crittscott.somebuckets.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import javax.annotation.Nullable;

/**
 * Immutable loader-neutral fluid identity, amount in millibuckets, and optional variant payload.
 * Variant NBT is defensively copied on construction and access.
 */
public record StoredFluid(Fluid fluid, int amount, @Nullable CompoundTag variantTag) {
    /**
     * The empty stored-fluid value.
     */
    public static final StoredFluid EMPTY = new StoredFluid(Fluids.EMPTY, 0, null);

    /**
     * Creates a stored-fluid value and detaches its variant payload from the caller.
     *
     * @param amount the fluid amount in millibuckets
     * @param fluid the fluid to inspect or store
     * @param variantTag the optional fluid variant data
     */
    public StoredFluid {
        variantTag = variantTag == null ? null : variantTag.copy();
    }

    /**
     * Creates a stored-fluid value without a variant payload.
     *
     * @param amount the fluid amount in millibuckets
     * @param fluid the fluid to inspect or store
     */
    public StoredFluid(Fluid fluid, int amount) {
        this(fluid, amount, null);
    }

    /**
     * Returns the variant payload without sharing mutable NBT with callers.
     *
     * @return a detached copy of the variant NBT, or {@code null} when no variant is stored
     */
    @Nullable
    @Override
    public CompoundTag variantTag() {
        return variantTag == null ? null : variantTag.copy();
    }

    /**
     * Returns whether this value has no usable fluid identity or positive amount.
     *
     * @return whether the fluid identity or amount is empty
     */
    public boolean isEmpty() {
        return fluid == Fluids.EMPTY || amount <= 0;
    }

    /**
     * Compares fluid identity and variant NBT while ignoring amount. Fluid aliases recognized by
     * {@link Fluid#isSame} compare as the same fluid.
     * @param other the stored fluid to compare
     * @return whether fluid identity and variant data match
     */
    public boolean isSameVariant(StoredFluid other) {
        return fluid.isSame(other.fluid) && java.util.Objects.equals(variantTag, other.variantTag);
    }

    /**
     * Returns this fluid identity with a replacement amount.
     *
     * @return {@link #EMPTY} for zero or negative amounts; otherwise a new defensively copied value
     * @param newAmount the new amount in millibuckets
     */
    public StoredFluid withAmount(int newAmount) {
        return newAmount <= 0 ? EMPTY : new StoredFluid(fluid, newAmount, variantTag);
    }
}
