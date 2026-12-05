package com.github.crittscott.somebuckets.crafting;

import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collection;
import java.util.stream.Stream;

import javax.annotation.Nullable;

/** Matches every loaded item that participates in Minecraft's standard spawn-egg system. */
public final class ForgeSpawnEggIngredient extends AbstractIngredient {
    private ForgeSpawnEggIngredient() {
        super(Stream.of(SpawnEggValue.INSTANCE));
    }

    @Override
    public boolean test(@Nullable ItemStack input) {
        return input != null && input.getItem() instanceof SpawnEggItem;
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public JsonElement toJson() {
        return json();
    }

    private static JsonObject json() {
        JsonObject json = new JsonObject();
        json.addProperty("type", BucketDefinitions.SPAWN_EGG_INGREDIENT_ID.toString());
        return json;
    }

    private enum SpawnEggValue implements Ingredient.Value {
        INSTANCE;

        @Override
        public Collection<ItemStack> getItems() {
            return ForgeRegistries.ITEMS.getValues().stream()
                    .filter(SpawnEggItem.class::isInstance)
                    .map(ItemStack::new)
                    .toList();
        }

        @Override
        public JsonObject serialize() {
            return json();
        }
    }

    /** Serializes the spawn egg ingredient. */
    public static final class Serializer implements IIngredientSerializer<ForgeSpawnEggIngredient> {
        /** Shared serializer for the spawn egg ingredient. */
        public static final Serializer INSTANCE = new Serializer();

        private Serializer() {}

        @Override
        public ForgeSpawnEggIngredient parse(JsonObject json) {
            return new ForgeSpawnEggIngredient();
        }

        @Override
        public ForgeSpawnEggIngredient parse(FriendlyByteBuf buffer) {
            return new ForgeSpawnEggIngredient();
        }

        @Override
        public void write(FriendlyByteBuf buffer, ForgeSpawnEggIngredient ingredient) {}
    }

    /** Registers the spawn egg ingredient serializer. */
    public static void register() {
        CraftingHelper.register(BucketDefinitions.SPAWN_EGG_INGREDIENT_ID, Serializer.INSTANCE);
    }
}
