package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

/** Enters the shared bucket-state {@link DataComponentType}s into the game registry on Forge. */
public final class ForgeDataComponents {
    /** Deferred register containing all shared bucket-state component types. */
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, SomeBuckets.MODID);

    static {
        ModDataComponentTypes.forEach((id, type) -> COMPONENTS.register(id.getPath(), () -> type));
    }

    private ForgeDataComponents() {}

    /**
     * Attaches data-component registration to the mod event bus.
     *
     * @param eventBus mod bus group for data-component registration
     */
    public static void register(BusGroup eventBus) {
        COMPONENTS.register(eventBus);
    }
}
