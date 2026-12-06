package com.github.crittscott.somebuckets;

import com.github.crittscott.somebuckets.compat.ftbchunks.FtbChunksProtection;
import com.github.crittscott.somebuckets.config.SBPolicy;
import com.github.crittscott.somebuckets.config.ServerConfig;
import com.github.crittscott.somebuckets.crafting.EmptyBucketIngredient;
import com.github.crittscott.somebuckets.crafting.SpawnEggIngredient;
import com.github.crittscott.somebuckets.data.NeoForgeBucketLootModifierProvider;
import com.github.crittscott.somebuckets.diagnostic.DiagnosticsSupport;
import com.github.crittscott.somebuckets.diagnostic.EggDiagnostics;
import com.github.crittscott.somebuckets.diagnostic.NeoForgeDiagnosticsSupport;
import com.github.crittscott.somebuckets.fluid.FluidProvider;
import com.github.crittscott.somebuckets.interaction.Cauldrons;
import com.github.crittscott.somebuckets.interaction.Dispensers;
import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.platform.NeoForgeBucketOperations;
import com.github.crittscott.somebuckets.protection.AutomationPlayers;
import com.github.crittscott.somebuckets.register.ModCreativeTabs;
import com.github.crittscott.somebuckets.register.ModDataComponents;
import com.github.crittscott.somebuckets.register.ModItems;
import com.github.crittscott.somebuckets.register.ModLootModifiers;
import com.github.crittscott.somebuckets.register.ModSounds;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * NeoForge mod entry point. The constructor installs shared runtime services, registers the server
 * config and mod content on the mod event bus, and listens for config (re)load. {@link
 * #commonSetup} then registers dispenser behaviors and cauldron interactions once the mod bus
 * reaches the common-setup phase.
 */
@Mod(SomeBuckets.MODID)
public final class SomeBucketsNeoForge {
    private final String version;

    /**
     * Creates some buckets neo forge.
     *
     * @param modEventBus the mod event bus
     * @param modContainer the mod container
     */
    public SomeBucketsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        AutomationPlayers.install(
                level -> FakePlayerFactory.get(level, AutomationPlayers.DISPENSER_PROFILE));
        BucketOperations.install(new NeoForgeBucketOperations());
        DiagnosticsSupport.install(new NeoForgeDiagnosticsSupport());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                EggDiagnostics.registerCommand(event.getDispatcher()));

        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        modEventBus.addListener(this::configLoaded);
        modEventBus.addListener(this::configReloaded);

        ModDataComponents.register(modEventBus);
        ModItems.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModSounds.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        EmptyBucketIngredient.register(modEventBus);
        SpawnEggIngredient.register(modEventBus);
        FluidProvider.register(modEventBus);

        modEventBus.addListener(NeoForgeBucketLootModifierProvider::gatherData);
        modEventBus.addListener(this::commonSetup);

        if (ModList.get().isLoaded("ftbchunks")) {
            FtbChunksProtection.register();
        }

        version = modContainer.getModInfo().getVersion().toString();
    }

    private void configLoaded(final ModConfigEvent.Loading event) {
        refreshSourceBucketPolicy(event.getConfig(), false);
    }

    private void configReloaded(final ModConfigEvent.Reloading event) {
        refreshSourceBucketPolicy(event.getConfig(), true);
    }

    private static void refreshSourceBucketPolicy(ModConfig config, boolean reload) {
        if (config.getSpec() == ServerConfig.SPEC) {
            SBPolicy.refresh(
                    ServerConfig.SOURCE_BUCKET_ALLOWED_CONTENTS.get(),
                    config.getFileName(),
                    reload);
        }
    }

    // The loader owns scheduling of enqueued lifecycle work; joining inside the callback would
    // block setup.
    @SuppressWarnings("FutureReturnValueIgnored")
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Dispensers.register();

            // Register BB cauldron-map adapters; shared transitions also serve SB and dispensers.
            Cauldrons.register();

            SomeBuckets.logStarted("NeoForge", version);
        });
    }
}
