package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.item.BucketDefinitions;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the mod's custom sound events. */
public final class ModSounds {
    /** Sounds. */
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, SomeBuckets.MODID);

    /** Tb eject. */
    public static final DeferredHolder<SoundEvent, SoundEvent> TB_EJECT =
            SOUNDS.register(
                    BucketDefinitions.TRASH_BUCKET_EJECT_SOUND_ID.getPath(),
                    () ->
                            SoundEvent.createVariableRangeEvent(
                                    BucketDefinitions.TRASH_BUCKET_EJECT_SOUND_ID));

    private ModSounds() {}

    /**
     * Register.
     *
     * @param eventBus the event bus
     */
    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
