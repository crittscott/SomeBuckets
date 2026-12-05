package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.item.BucketDefinitions;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registers the mod's custom sound events. */
public final class ForgeSounds {
    /** Deferred register for the mod's sound events. */
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SomeBuckets.MODID);

    /** Creates an instance. */
    public ForgeSounds() {}

    static {
        SOUNDS.register(
                BucketDefinitions.TB_EJECT_SOUND_ID.getPath(),
                () -> BucketDefinitions.TB_EJECT_SOUND);
    }

    /**
     * Attaches sound-event registration to the mod event bus.
     *
     * @param eventBus the mod event bus group
     */
    public static void register(BusGroup eventBus) {
        SOUNDS.register(eventBus);
    }
}
