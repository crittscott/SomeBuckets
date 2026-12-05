package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.item.BucketDefinitions;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registers the mod's custom sound events. */
public class ForgeSounds {
    /** Deferred sound-event registry. */
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SomeBuckets.MODID);

    /** Trash Bucket ejection sound. */
    public static final RegistryObject<SoundEvent> TB_EJECT =
            SOUNDS.register(
                    BucketDefinitions.TRASH_BUCKET_EJECT_SOUND_ID.getPath(),
                    () ->
                            SoundEvent.createVariableRangeEvent(
                                    BucketDefinitions.TRASH_BUCKET_EJECT_SOUND_ID));

    /**
     * Registers the sounds.
     *
     * @param eventBus the mod event bus
     */
    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
