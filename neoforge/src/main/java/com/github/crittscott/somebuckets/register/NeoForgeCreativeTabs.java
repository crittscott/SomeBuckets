package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers the mod's creative tab, populated with representative empty and filled bucket variants.
 */
public final class NeoForgeCreativeTabs {
    /** Deferred register for the mod's creative tabs. */
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SomeBuckets.MODID);

    /** Creative tab containing the bucket items and representative filled variants. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BB_TAB =
            TABS.register(
                    SomeBuckets.MODID,
                    () ->
                            CreativeModeTab.builder()
                                    .title(
                                            Component.translatable(
                                                    CreativeBucketCatalog.TAB_TITLE_KEY))
                                    .icon(() -> new ItemStack(NeoForgeItems.BIG_BUCKET_8.get()))
                                    .displayItems((params, output) ->
                                            CreativeBucketCatalog.populate(output::accept))
                                    .build());

    private NeoForgeCreativeTabs() {}

    /**
     * Attaches creative-tab registration to the mod event bus.
     *
     * @param bus the mod event bus receiving creative-tab registration
     */
    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
