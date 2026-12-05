package com.github.crittscott.somebuckets.register;

import com.github.crittscott.somebuckets.item.BBItem;
import com.github.crittscott.somebuckets.item.BucketDefinitions;
import com.github.crittscott.somebuckets.item.FluidBucketItem;
import com.github.crittscott.somebuckets.util.BucketState;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.function.Consumer;

/** Defines the ordered contents of the Some Buckets creative tab. */
public final class CreativeBucketCatalog {
    private CreativeBucketCatalog() {}

    /**
     * Emits the creative tab's stacks in order. Called after item registration.
     *
     * @param output receives the item stacks for the tab
     */
    public static void populate(Consumer<ItemStack> output) {
        Item big = BuiltInRegistries.ITEM.get(BucketDefinitions.BIG_BUCKET_ID);
        Item huge = BuiltInRegistries.ITEM.get(BucketDefinitions.HUGE_BUCKET_ID);
        Item source = BuiltInRegistries.ITEM.get(BucketDefinitions.SOURCE_BUCKET_ID);
        output.accept(new ItemStack(big));
        output.accept(new ItemStack(huge));
        addFluidPair(output, big, huge, Fluids.WATER);
        addFluidPair(output, big, huge, Fluids.LAVA);
        addMilkPair(output, big, huge);
        addPowderPair(output, big, huge);

        output.accept(new ItemStack(source));
        output.accept(fluid(source, Fluids.WATER, FluidBucketItem.BUCKET_VOLUME_MB));
        output.accept(fluid(source, Fluids.LAVA, FluidBucketItem.BUCKET_VOLUME_MB));
        ItemStack sourceMilk = new ItemStack(source);
        BucketState.setMilkAmount(sourceMilk, FluidBucketItem.BUCKET_VOLUME_MB);
        output.accept(sourceMilk);

        output.accept(new ItemStack(BuiltInRegistries.ITEM.get(BucketDefinitions.JUNK_BUCKET_ID)));
        output.accept(new ItemStack(BuiltInRegistries.ITEM.get(BucketDefinitions.MOB_BUCKET_ID)));
        output.accept(new ItemStack(BuiltInRegistries.ITEM.get(BucketDefinitions.TRASH_BUCKET_ID)));
    }

    private static void addFluidPair(Consumer<ItemStack> output, Item big, Item huge, Fluid fluid) {
        output.accept(fluid(big, fluid, capacityMb(big)));
        output.accept(fluid(huge, fluid, capacityMb(huge)));
    }

    private static void addMilkPair(Consumer<ItemStack> output, Item big, Item huge) {
        output.accept(milk(big));
        output.accept(milk(huge));
    }

    private static void addPowderPair(Consumer<ItemStack> output, Item big, Item huge) {
        output.accept(powder(big));
        output.accept(powder(huge));
    }

    private static ItemStack fluid(Item item, Fluid fluid, int amount) {
        ItemStack stack = new ItemStack(item);
        BucketState.setStoredFluid(stack, new StoredFluid(fluid, amount, null));
        return stack;
    }

    private static ItemStack milk(Item item) {
        ItemStack stack = new ItemStack(item);
        BucketState.setMilkAmount(stack, capacityMb(item));
        return stack;
    }

    private static ItemStack powder(Item item) {
        ItemStack stack = new ItemStack(item);
        BucketState.setPowderUnits(stack, ((BBItem) item).getCapacityUnits());
        return stack;
    }

    private static int capacityMb(Item item) {
        return ((BBItem) item).getCapacityMb();
    }
}
