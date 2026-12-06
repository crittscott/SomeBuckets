package com.github.crittscott.somebuckets.crafting;

import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.github.crittscott.somebuckets.util.BucketState;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.stream.Stream;

/**
 * Fabric custom ingredient matching one specified Some Buckets item only while empty.
 *
 * @param item the item accepted by the ingredient
 */
public record FabricEmptyBucketIngredient(Item item) implements CustomIngredient {
    /** Fabric serializer for empty-bucket ingredients. */
    public static final Serializer SERIALIZER = new Serializer();

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(item) && BucketState.isEmptyBucket(stack);
    }

    @Override
    // This 1.21.4 ingredient uses the registered item holder and native ingredient
    // stream/serialization contract.
    @SuppressWarnings("deprecation")
    public Stream<Holder<Item>> getMatchingItems() {
        return Stream.of(item.builtInRegistryHolder());
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    /** Registers the custom ingredient serializer with Fabric API. */
    public static void register() {
        CustomIngredientSerializer.register(SERIALIZER);
    }

    /** Serializer for an empty-bucket ingredient's configured item. */
    public static final class Serializer
            implements CustomIngredientSerializer<FabricEmptyBucketIngredient> {

        /** Creates the ingredient serializer. */
        public Serializer() {}

        private static final MapCodec<FabricEmptyBucketIngredient> CODEC =
                RecordCodecBuilder.mapCodec(instance ->
                        instance.group(
                                        BuiltInRegistries.ITEM
                                                .byNameCodec()
                                                .fieldOf(BucketDefinitions.INGREDIENT_ITEM_KEY)
                                                .forGetter(FabricEmptyBucketIngredient::item))
                                .apply(instance, FabricEmptyBucketIngredient::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, FabricEmptyBucketIngredient>
                PACKET_CODEC =
                        ByteBufCodecs.registry(Registries.ITEM)
                                .map(
                                        FabricEmptyBucketIngredient::new,
                                        FabricEmptyBucketIngredient::item);

        @Override
        public ResourceLocation getIdentifier() {
            return BucketDefinitions.EMPTY_BUCKET_INGREDIENT_ID;
        }

        @Override
        public MapCodec<FabricEmptyBucketIngredient> getCodec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FabricEmptyBucketIngredient> getPacketCodec() {
            return PACKET_CODEC;
        }
    }
}
