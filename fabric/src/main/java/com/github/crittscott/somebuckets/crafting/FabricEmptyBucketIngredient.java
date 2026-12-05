package com.github.crittscott.somebuckets.crafting;

import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.github.crittscott.somebuckets.util.BucketState;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Fabric custom ingredient matching one specified Some Buckets item only while empty. */
public record FabricEmptyBucketIngredient(Item item) implements CustomIngredient {
    /** Serializer for the empty bucket ingredient. */
    public static final Serializer SERIALIZER = new Serializer();

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(item) && BucketState.isEmptyBucket(stack);
    }

    @Override
    public List<ItemStack> getMatchingStacks() {
        return List.of(new ItemStack(item));
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    /** Registers the empty bucket ingredient serializer. */
    public static void register() {
        CustomIngredientSerializer.register(SERIALIZER);
    }

    /** Serializes the empty bucket ingredient. */
    public static final class Serializer
            implements CustomIngredientSerializer<FabricEmptyBucketIngredient> {
        @Override
        public ResourceLocation getIdentifier() {
            return BucketDefinitions.EMPTY_BUCKET_INGREDIENT_ID;
        }

        @Override
        public FabricEmptyBucketIngredient read(JsonObject json) {
            return new FabricEmptyBucketIngredient(
                    readItem(
                            new ResourceLocation(
                                    GsonHelper.getAsString(
                                            json, BucketDefinitions.INGREDIENT_ITEM_KEY))));
        }

        @Override
        public void write(JsonObject json, FabricEmptyBucketIngredient ingredient) {
            json.addProperty(
                    BucketDefinitions.INGREDIENT_ITEM_KEY,
                    BuiltInRegistries.ITEM.getKey(ingredient.item()).toString());
        }

        @Override
        public FabricEmptyBucketIngredient read(FriendlyByteBuf buf) {
            return new FabricEmptyBucketIngredient(readItem(buf.readResourceLocation()));
        }

        @Override
        public void write(FriendlyByteBuf buf, FabricEmptyBucketIngredient ingredient) {
            buf.writeResourceLocation(BuiltInRegistries.ITEM.getKey(ingredient.item()));
        }

        private static Item readItem(ResourceLocation id) {
            if (!BuiltInRegistries.ITEM.containsKey(id))
                throw new JsonSyntaxException("Unknown item '" + id + "'");
            return BuiltInRegistries.ITEM.get(id);
        }
    }
}
