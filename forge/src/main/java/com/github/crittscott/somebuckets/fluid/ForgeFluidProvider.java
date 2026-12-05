package com.github.crittscott.somebuckets.fluid;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.item.ForgeBBItem;
import com.github.crittscott.somebuckets.item.ForgeSBItem;

import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullSupplier;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Capability provider handing Forge a bucket's {@link IFluidHandlerItem}. The wrapped {@link
 * LazyOptional} defers construction: {@code handlerFactory} is not invoked until the capability is
 * first requested.
 */
public final class ForgeFluidProvider implements ICapabilityProvider {
    private static final Identifier ID = SomeBuckets.id("fluid_handler");

    private final LazyOptional<IFluidHandlerItem> opt;

    /**
     * Creates a lazily initialized fluid-capability provider.
     *
     * @param handlerFactory supplier used to initialize the item fluid handler
     */
    public ForgeFluidProvider(NonNullSupplier<IFluidHandlerItem> handlerFactory) {
        this.opt = LazyOptional.of(handlerFactory);
    }

    /** Subscribes {@link #attach} to Forge's item-stack capability event. */
    public static void register() {
        AttachCapabilitiesEvent.ItemStacks.BUS.addListener(ForgeFluidProvider::attach);
    }

    /** Attaches one stack-bound handler to each fluid-capable Some Buckets item stack. */
    private static void attach(AttachCapabilitiesEvent.ItemStacks event) {
        ItemStack stack = event.getObject();
        if (!(stack.getItem() instanceof ForgeBBItem)
                && !(stack.getItem() instanceof ForgeSBItem)) {
            return;
        }
        NonNullSupplier<IFluidHandlerItem> factory = () -> new ForgeBucketFluidHandler(stack);

        ForgeFluidProvider provider = new ForgeFluidProvider(factory);
        event.addCapability(ID, provider);
        event.addListener(provider::invalidate);
    }

    private void invalidate() {
        opt.invalidate();
    }

    /**
     * @return the fluid handler capability cast to {@code T}, or empty for any other capability
     */
    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER_ITEM) return opt.cast();
        return LazyOptional.empty();
    }
}
