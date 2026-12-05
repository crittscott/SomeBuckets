package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.loot.AddTableLootModifier;
import com.mojang.serialization.Codec;

import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registers the Forge global-loot-modifier codecs used by Some Buckets. */
public final class ForgeLootModifiers {
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> TYPES =
            DeferredRegister.create(
                    ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, SomeBuckets.MODID);

    /** Loot modifier codec registry entry. */
    public static final RegistryObject<Codec<AddTableLootModifier>> ADD_TABLE =
            TYPES.register("add_table", () -> AddTableLootModifier.CODEC);

    private ForgeLootModifiers() {}

    /**
     * Registers the loot modifiers.
     *
     * @param eventBus the mod event bus
     */
    public static void register(IEventBus eventBus) {
        TYPES.register(eventBus);
    }
}
