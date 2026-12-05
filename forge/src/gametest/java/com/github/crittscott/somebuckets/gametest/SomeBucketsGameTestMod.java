package com.github.crittscott.somebuckets.gametest;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Registers the Forge GameTest functions. */
@Mod("somebuckets_gametest")
public final class SomeBucketsGameTestMod {
    /**
     * Registers the Forge GameTest functions on the mod bus.
     *
     * @param context mod loading context supplying the bus group
     */
    public SomeBucketsGameTestMod(FMLJavaModLoadingContext context) {
        GameTestFunctions.register(context.getModBusGroup());
    }
}
