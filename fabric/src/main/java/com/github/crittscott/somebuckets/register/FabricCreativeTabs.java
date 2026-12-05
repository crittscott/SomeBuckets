package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Registers and populates the Fabric creative tab. */
public final class FabricCreativeTabs {
    private FabricCreativeTabs() {}

    /**
     * Registers the creative tab.
     */
    public static void register() {
        ResourceLocation id = new ResourceLocation(SomeBuckets.MODID, SomeBuckets.MODID);
        CreativeModeTab tab =
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.somebuckets"))
                        .icon(() -> new ItemStack(FabricItems.BIG_BUCKET_8))
                        .displayItems((parameters, output) ->
                                CreativeBucketCatalog.populate(output::accept))
                        .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab);
    }
}
