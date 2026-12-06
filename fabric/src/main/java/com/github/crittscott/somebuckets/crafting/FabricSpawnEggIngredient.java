package com.github.crittscott.somebuckets.crafting;

import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.mojang.serialization.MapCodec;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

import java.util.stream.Stream;

/** Fabric custom ingredient matching every loaded vanilla-style spawn egg. */
public final class FabricSpawnEggIngredient implements CustomIngredient {
    /** Stateless ingredient instance shared by every recipe. */
    public static final FabricSpawnEggIngredient INSTANCE = new FabricSpawnEggIngredient();

    /** Fabric serializer for spawn-egg ingredients. */
    public static final Serializer SERIALIZER = new Serializer();

    private FabricSpawnEggIngredient() {}

    @Override
    public boolean test(ItemStack stack) {
        return stack.getItem() instanceof SpawnEggItem;
    }

    @Override
    // This 1.21.4 ingredient uses the registered item holder and native ingredient
    // stream/serialization contract.
    @SuppressWarnings("deprecation")
    public Stream<Holder<Item>> getMatchingItems() {
        return BuiltInRegistries.ITEM.stream()
                .filter(SpawnEggItem.class::isInstance)
                .map(Item::builtInRegistryHolder);
    }

    @Override
    public boolean requiresTesting() {
        return false;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    /** Registers the custom ingredient serializer with Fabric API. */
    public static void register() {
        CustomIngredientSerializer.register(SERIALIZER);
    }

    /** Serializer for the stateless spawn-egg ingredient. */
    public static final class Serializer
            implements CustomIngredientSerializer<FabricSpawnEggIngredient> {

        /** Creates the ingredient serializer. */
        public Serializer() {}

        private static final MapCodec<FabricSpawnEggIngredient> CODEC = MapCodec.unit(INSTANCE);
        private static final StreamCodec<RegistryFriendlyByteBuf, FabricSpawnEggIngredient>
                PACKET_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public ResourceLocation getIdentifier() {
            return BucketDefinitions.SPAWN_EGG_INGREDIENT_ID;
        }

        @Override
        public MapCodec<FabricSpawnEggIngredient> getCodec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FabricSpawnEggIngredient> getPacketCodec() {
            return PACKET_CODEC;
        }
    }
}
