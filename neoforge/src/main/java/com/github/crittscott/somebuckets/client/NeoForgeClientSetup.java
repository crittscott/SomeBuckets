package com.github.crittscott.somebuckets.client;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.fluid.NeoForgeFluidStacks;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Single client lifecycle bootstrap: registers the item-definition types from {@link
 * ClientModelTypes}, installs the {@link ClientPlatform} seam and the client {@code /sb} tree, and
 * reloads client colors on resource reload.
 */
@EventBusSubscriber(modid = SomeBuckets.MODID, value = Dist.CLIENT)
public final class NeoForgeClientSetup {
    private static final Identifier COLOR_CACHE_RELOADER = SomeBuckets.id("color_caches");

    private NeoForgeClientSetup() {}

    /**
     * Installs the client platform seam and the client {@code /sb} tree.
     *
     * @param event the client setup event
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ClientPlatform.install(
                NeoForgeClientSetup::fluidFacts, FMLPaths.CONFIGDIR.get(), "NeoForge");
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent commands) ->
                commands.getDispatcher()
                        .register(
                                ClientDiagnostics.commandTree(
                                        source -> line -> source.sendSuccess(() -> line, false))));
    }

    /**
     * Registers the fluid bucket and Junk Bucket item models.
     *
     * @param event the event used to register item model codecs
     */
    @SubscribeEvent
    public static void onRegisterItemModels(RegisterItemModelsEvent event) {
        event.register(ClientModelTypes.FLUID_BUCKET, FluidBucketModel.Unbaked.MAP_CODEC);
        event.register(ClientModelTypes.MOB_BUCKET, MobBucketModel.Unbaked.MAP_CODEC);
        event.register(ClientModelTypes.JUNK_CONTENTS, JunkContentsRenderer.Unbaked.MAP_CODEC);
    }

    /**
     * Registers the Mob Bucket spawn-egg tint.
     *
     * @param event the event used to register the tint source codec
     */
    @SubscribeEvent
    public static void onRegisterItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(ClientModelTypes.MOB_EGG, MobEggColors.Tint.MAP_CODEC);
    }

    /**
     * Reloads fluid and spawn-egg colors whenever client resources reload.
     *
     * @param event the event used to add the client reload listener
     */
    @SubscribeEvent
    public static void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(COLOR_CACHE_RELOADER, new ClientPlatform.ColorReloadListener());
    }

    private static ClientPlatform.FluidFacts fluidFacts(StoredFluid stored) {
        FluidStack stack = NeoForgeFluidStacks.of(stored);
        FluidModel model = ClientPlatform.fluidModel(stack.getFluid());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        FluidTintSource tintSource = model.fluidTintSource();
        int tint = tintSource == null ? 0xFFFFFFFF : tintSource.colorAsStack(stack);
        return new ClientPlatform.FluidFacts(
                sprite,
                sprite.contents().name(),
                tint,
                stack.getFluid().getFluidType().getLightLevel() > 0);
    }
}
