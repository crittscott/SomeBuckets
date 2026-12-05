package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.loot.AddTableLootModifier;
import com.mojang.serialization.MapCodec;

import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registers the Forge global-loot-modifier codecs used by Some Buckets. */
public final class ForgeLootModifiers {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> TYPES =
            DeferredRegister.create(
                    ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, SomeBuckets.MODID);

    /** Codec registry object for the add-table global loot modifier. */
    public static final RegistryObject<MapCodec<AddTableLootModifier>> ADD_TABLE =
            TYPES.register("add_table", () -> AddTableLootModifier.CODEC);

    private ForgeLootModifiers() {}

    /**
     * Attaches global-loot-modifier codec registration to the mod event bus.
     *
     * @param eventBus mod bus group for loot-modifier codec registration
     */
    public static void register(BusGroup eventBus) {
        TYPES.register(eventBus);
    }
}
