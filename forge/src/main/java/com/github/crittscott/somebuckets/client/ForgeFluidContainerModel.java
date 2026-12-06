package com.github.crittscott.somebuckets.client;

import com.github.crittscott.somebuckets.fluid.ForgeFluidStacks;
import com.github.crittscott.somebuckets.item.FluidBucketItem;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.DynamicFluidContainerModel;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import javax.annotation.Nullable;

/**
 * A fluid container item model that colors its fluid layer from the held stack rather than from the
 * fluid alone.
 *
 * <p>{@code forge:fluid_container} bakes one model per fluid and takes its color from the
 * stack-independent {@link IClientFluidTypeExtensions#getTintColor()}. Fluids that carry their
 * identity in the {@link FluidStack} tag rather than in the registry entry — a potion fluid, a dyed
 * or mixed fluid — override only {@link IClientFluidTypeExtensions#getTintColor(FluidStack)}, so
 * every variant renders identically in the untinted still texture.
 *
 * <p>This geometry delegates to {@code forge:fluid_container} for the shape and sprite, then
 * multiplies the fluid layer by the stack-aware tint when the model is resolved for an item. Only
 * quads drawn with the fluid's still sprite are touched; the vessel and any cover layer are left
 * alone. Recolored quads carry no tint index, so an item color handler cannot tint them a second
 * time.
 */
@OnlyIn(Dist.CLIENT)
public final class ForgeFluidContainerModel implements IUnbakedGeometry<ForgeFluidContainerModel> {
    private final IUnbakedGeometry<?> delegate;

    private ForgeFluidContainerModel(IUnbakedGeometry<?> delegate) {
        this.delegate = delegate;
    }

    @Override
    public BakedModel bake(
            IGeometryBakingContext context,
            ModelBaker baker,
            Function<Material, TextureAtlasSprite> spriteGetter,
            ModelState modelState,
            ItemOverrides overrides,
            ResourceLocation modelLocation) {
        BakedModel baked =
                delegate.bake(context, baker, spriteGetter, modelState, overrides, modelLocation);
        return new OverrideSwap(baked, new StackTintOverrides(baked.getOverrides()));
    }

    /** Loads the fluid container geometry. */
    public static final class Loader implements IGeometryLoader<ForgeFluidContainerModel> {
        /** Shared geometry loader instance. */
        public static final Loader INSTANCE = new Loader();

        /** Geometry loader registration name. */
        public static final String NAME = "nbt_fluid_container";

        private Loader() {}

        @Override
        public ForgeFluidContainerModel read(
                JsonObject modelContents, JsonDeserializationContext context) {
            JsonObject delegateContents = modelContents.deepCopy();
            // The stack tint is applied per resolved model below, so the stack-independent tint
            // must not also be baked into the quads.
            delegateContents.addProperty("apply_tint", false);
            return new ForgeFluidContainerModel(
                    DynamicFluidContainerModel.Loader.INSTANCE.read(delegateContents, context));
        }
    }

    // Carry the delegate's geometry with a different override handler in front of it.
    private static final class OverrideSwap extends BakedModelWrapper<BakedModel> {
        private final ItemOverrides overrides;

        private OverrideSwap(BakedModel originalModel, ItemOverrides overrides) {
            super(originalModel);
            this.overrides = overrides;
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }
    }

    /*
     * Resolve the delegate's model first so its fluid and JSON overrides are honored, then wrap the
     * result when the stack supplies a tint unavailable at bake time.
     */
    private static final class StackTintOverrides extends ItemOverrides {
        // Bound the cache against a fluid whose tint varies continuously with its tag.
        private static final int CACHE_LIMIT = 256;

        private final ItemOverrides nested;
        private final Map<TintKey, BakedModel> models = new ConcurrentHashMap<>();

        private StackTintOverrides(ItemOverrides nested) {
            this.nested = nested;
        }

        @Nullable
        @Override
        public BakedModel resolve(
                BakedModel model,
                ItemStack stack,
                @Nullable ClientLevel level,
                @Nullable LivingEntity entity,
                int seed) {
            BakedModel resolved = nested.resolve(model, stack, level, entity, seed);
            if (resolved == null) return null;

            // Read through the item's own drain rule, which is what the fluid capability reports,
            // rather than FluidUtil.getFluidContained, which copies the stack on every resolve.
            FluidStack contents =
                    ForgeFluidStacks.of(
                            ((FluidBucketItem) stack.getItem())
                                    .extractable(stack, Integer.MAX_VALUE));
            if (contents.isEmpty()) return resolved;

            IClientFluidTypeExtensions extensions =
                    IClientFluidTypeExtensions.of(contents.getFluid());
            ResourceLocation stillTexture = extensions.getStillTexture(contents);
            if (stillTexture == null) return resolved;

            int tint = extensions.getTintColor(contents) & 0xFFFFFF;
            if (tint == 0xFFFFFF) return resolved;

            if (models.size() >= CACHE_LIMIT) models.clear();
            return models.computeIfAbsent(
                    new TintKey(resolved, stillTexture, tint),
                    key -> new TintedFluidLayer(key.model(), key.stillTexture(), key.tint()));
        }
    }

    private record TintKey(BakedModel model, ResourceLocation stillTexture, int tint) {}

    // Keep nullable render inputs and the two quad overloads distinct in the cache.
    private record QuadKey(
            @Nullable Direction side, @Nullable RenderType renderType, boolean withModelData) {}

    /*
     * Multiply only quads drawn with the still texture. Wrap every render pass and cache its
     * per-face, per-render-type results so recolored geometry is not rebuilt every frame.
     */
    private static final class TintedFluidLayer extends BakedModelWrapper<BakedModel> {
        private final ResourceLocation stillTexture;
        private final int tint;
        private final Map<QuadKey, List<BakedQuad>> quads = new ConcurrentHashMap<>();
        private final Map<Boolean, List<BakedModel>> passes = new ConcurrentHashMap<>();

        private TintedFluidLayer(
                BakedModel originalModel, ResourceLocation stillTexture, int tint) {
            super(originalModel);
            this.stillTexture = stillTexture;
            this.tint = tint;
        }

        // Apply the delegate's transform but retain this wrapper for subsequent passes and quads.
        @Override
        public BakedModel applyTransform(
                ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
            originalModel.applyTransform(context, poseStack, leftHand);
            return this;
        }

        // The delegate's pass list depends only on fabulous, so only that keys the cache.
        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            return passes.computeIfAbsent(
                    fabulous,
                    key -> {
                        List<BakedModel> original = originalModel.getRenderPasses(stack, key);
                        List<BakedModel> wrapped = new ArrayList<>(original.size());
                        for (BakedModel pass : original) {
                            // A model that reports itself as its only pass becomes this wrapper,
                            // which already delegates its quads.
                            wrapped.add(
                                    pass == originalModel
                                            ? this
                                            : new TintedFluidLayer(pass, stillTexture, tint));
                        }
                        return List.copyOf(wrapped);
                    });
        }

        // Item rendering uses this overload; state and random do not vary item geometry.
        @Override
        // This 1.20.1 BakedModel override delegates the vanilla item-quad path; it is still
        // required by that model interface.
        @SuppressWarnings("deprecation")
        public List<BakedQuad> getQuads(
                @Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return quads.computeIfAbsent(
                    new QuadKey(side, null, false),
                    key -> recolor(originalModel.getQuads(state, key.side(), rand)));
        }

        @Override
        public List<BakedQuad> getQuads(
                @Nullable BlockState state,
                @Nullable Direction side,
                RandomSource rand,
                ModelData data,
                @Nullable RenderType renderType) {
            return quads.computeIfAbsent(
                    new QuadKey(side, renderType, true),
                    key ->
                            recolor(
                                    originalModel.getQuads(
                                            state, key.side(), rand, data, key.renderType())));
        }

        @Override
        public ItemOverrides getOverrides() {
            return ItemOverrides.EMPTY;
        }

        private List<BakedQuad> recolor(List<BakedQuad> source) {
            List<BakedQuad> out = new ArrayList<>(source.size());
            for (BakedQuad quad : source) {
                if (!stillTexture.equals(quad.getSprite().contents().name())) {
                    out.add(quad);
                    continue;
                }
                int[] vertices = quad.getVertices().clone();
                for (int vertex = 0; vertex < vertices.length; vertex += IQuadTransformer.STRIDE) {
                    int index = vertex + IQuadTransformer.COLOR;
                    vertices[index] = multiply(vertices[index], tint);
                }
                out.add(
                        new BakedQuad(
                                vertices,
                                -1,
                                quad.getDirection(),
                                quad.getSprite(),
                                quad.isShade()));
            }
            return List.copyOf(out);
        }

        // Multiply packed ABGR by RGB while preserving the mask sprite's shape-defining alpha.
        private static int multiply(int packedAbgr, int rgb) {
            int red = (packedAbgr & 0xFF) * ((rgb >>> 16) & 0xFF) / 255;
            int green = ((packedAbgr >>> 8) & 0xFF) * ((rgb >>> 8) & 0xFF) / 255;
            int blue = ((packedAbgr >>> 16) & 0xFF) * (rgb & 0xFF) / 255;
            return (packedAbgr & 0xFF000000) | (blue << 16) | (green << 8) | red;
        }
    }
}
