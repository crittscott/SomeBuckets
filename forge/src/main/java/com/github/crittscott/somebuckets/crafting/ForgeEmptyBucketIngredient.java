package com.github.crittscott.somebuckets.crafting;

import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.github.crittscott.somebuckets.util.BucketState;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.Nullable;

/**
 * Matches one of this mod's buckets only while it is empty.
 *
 * <p>A bucket holding content returns itself as a crafting remainder, so a recipe that consumes a
 * bucket as material must reject filled ones or the ingredient would survive the craft.
 */
public final class ForgeEmptyBucketIngredient extends AbstractIngredient {
    private final Item item;

    private ForgeEmptyBucketIngredient(Item item) {
        super(Stream.of(new EmptyBucketValue(item)));
        this.item = item;
    }

    @Override
    public boolean test(@Nullable ItemStack input) {
        return input != null && input.is(this.item) && BucketState.isEmptyBucket(input);
    }

    /**
     * NBT-sensitive, so the recipe system must call {@link #test} rather than match by item id
     * alone.
     */
    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public JsonElement toJson() {
        return toJson(this.item);
    }

    // readItem rejects unknown ids, so every ingredient retains its registered item and key.
    @SuppressWarnings("NullAway")
    private static JsonObject toJson(Item item) {
        JsonObject json = new JsonObject();
        json.addProperty("type", BucketDefinitions.EMPTY_BUCKET_INGREDIENT_ID.toString());
        json.addProperty(
                BucketDefinitions.INGREDIENT_ITEM_KEY,
                ForgeRegistries.ITEMS.getKey(item).toString());
        return json;
    }

    private record EmptyBucketValue(Item item) implements Ingredient.Value {
        @Override
        public Collection<ItemStack> getItems() {
            return List.of(new ItemStack(item));
        }

        @Override
        public JsonObject serialize() {
            return toJson(item);
        }
    }

    /** Serializes the empty bucket ingredient. */
    public static final class Serializer
            implements IIngredientSerializer<ForgeEmptyBucketIngredient> {
        /** Shared serializer for the empty bucket ingredient. */
        public static final Serializer INSTANCE = new Serializer();

        private Serializer() {}

        @Override
        // Forge marks the 1.20.1 ResourceLocation constructor for future porting; this parser
        // targets 1.20.1.
        @SuppressWarnings("removal")
        public ForgeEmptyBucketIngredient parse(JsonObject json) {
            return new ForgeEmptyBucketIngredient(
                    readItem(
                            new ResourceLocation(
                                    GsonHelper.getAsString(
                                            json, BucketDefinitions.INGREDIENT_ITEM_KEY))));
        }

        @Override
        public ForgeEmptyBucketIngredient parse(FriendlyByteBuf buffer) {
            return new ForgeEmptyBucketIngredient(readItem(buffer.readResourceLocation()));
        }

        @Override
        public void write(FriendlyByteBuf buffer, ForgeEmptyBucketIngredient ingredient) {
            buffer.writeResourceLocation(ForgeRegistries.ITEMS.getKey(ingredient.item));
        }

        private static Item readItem(ResourceLocation id) {
            Item item = ForgeRegistries.ITEMS.getValue(id);
            if (item == null) throw new JsonSyntaxException("Unknown item '" + id + "'");
            return item;
        }
    }

    /** Registers the empty bucket ingredient serializer. */
    public static void register() {
        CraftingHelper.register(BucketDefinitions.EMPTY_BUCKET_INGREDIENT_ID, Serializer.INSTANCE);
    }
}
