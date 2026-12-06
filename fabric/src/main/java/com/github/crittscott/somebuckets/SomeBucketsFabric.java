package com.github.crittscott.somebuckets;

import com.github.crittscott.somebuckets.compat.ftbchunks.FtbChunksProtection;
import com.github.crittscott.somebuckets.config.FabricServerConfig;
import com.github.crittscott.somebuckets.crafting.FabricEmptyBucketIngredient;
import com.github.crittscott.somebuckets.crafting.FabricSpawnEggIngredient;
import com.github.crittscott.somebuckets.diagnostic.DiagnosticsSupport;
import com.github.crittscott.somebuckets.diagnostic.EggDiagnostics;
import com.github.crittscott.somebuckets.diagnostic.FabricDiagnosticsSupport;
import com.github.crittscott.somebuckets.fluid.FabricFluidStorages;
import com.github.crittscott.somebuckets.interaction.FabricCauldronInteractions;
import com.github.crittscott.somebuckets.interaction.FabricFluidDispensers;
import com.github.crittscott.somebuckets.interaction.FabricHeldTransferEvents;
import com.github.crittscott.somebuckets.interaction.NonFluidDispensers;
import com.github.crittscott.somebuckets.loot.FabricBucketLoot;
import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.platform.FabricBucketOperations;
import com.github.crittscott.somebuckets.protection.AutomationPlayers;
import com.github.crittscott.somebuckets.register.FabricCreativeTabs;
import com.github.crittscott.somebuckets.register.FabricDataComponents;
import com.github.crittscott.somebuckets.register.FabricItems;
import com.github.crittscott.somebuckets.register.FabricSounds;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Fabric common entry point. Loader-specific adapters are installed before shared item behavior is
 * registered so every runtime interaction observes a complete platform environment.
 */
public final class SomeBucketsFabric implements ModInitializer {

    /** Creates a some buckets fabric. */
    public SomeBucketsFabric() {}

    @Override
    public void onInitialize() {
        AutomationPlayers.install(
                level -> FakePlayer.get(level, AutomationPlayers.DISPENSER_PROFILE));
        FabricBucketOperations bucketOperations = new FabricBucketOperations();
        BucketOperations.install(bucketOperations);
        DiagnosticsSupport.install(new FabricDiagnosticsSupport());
        // On a physical client the whole /sb tree is a client command (see
        // SomeBucketsFabricClient); a server-side /sb of the same name would shadow it entirely on
        // Fabric, so only a dedicated server registers the server-side /sb eggs.
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER) {
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                    EggDiagnostics.registerCommand(dispatcher));
        }
        FabricEmptyBucketIngredient.register();
        FabricSpawnEggIngredient.register();
        FabricDataComponents.register();
        FabricSounds.register();
        FabricItems.register();
        FabricBucketLoot.register();
        FabricFluidStorages.register();
        FabricCreativeTabs.register();
        NonFluidDispensers.register();
        FabricFluidDispensers.register(
                FabricItems.BIG_BUCKET_8, FabricItems.BIG_BUCKET_64, FabricItems.SOURCE_BUCKET);
        FabricCauldronInteractions.register(FabricItems.BIG_BUCKET_8, FabricItems.BIG_BUCKET_64);
        FabricHeldTransferEvents.register();
        if (FabricLoader.getInstance().isModLoaded("ftbchunks")) {
            FtbChunksProtection.register();
        }
        // Each server start is an initial load: every registry is populated by then.
        ServerLifecycleEvents.SERVER_STARTING.register(server -> FabricServerConfig.load(false));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(
                (server, resourceManager, success) -> FabricServerConfig.load(true));

        SomeBuckets.logStarted(
                "Fabric",
                FabricLoader.getInstance()
                        .getModContainer(SomeBuckets.MODID)
                        .orElseThrow()
                        .getMetadata()
                        .getVersion()
                        .getFriendlyString());
    }
}
