package com.github.crittscott.somebuckets.client;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.util.BucketState;
import com.github.crittscott.somebuckets.util.StoredFluid;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import org.joml.Matrix4fc;
import org.joml.Vector3fc;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

/**
 * Item model for Big, Huge, and Source Buckets, registered as {@code somebuckets:fluid_bucket}. It
 * renders the vessel model, then, when the bucket holds a fluid, a second, opaque layer: the quads
 * of the generated content mask model {@code somebuckets:item/fluid_mask}, retextured with the
 * fluid's still sprite and tinted per stack. Fluid layers are built once per sprite and discarded
 * with the model on resource reload.
 */
@Environment(EnvType.CLIENT)
public final class FluidBucketModel implements ItemModel {
    private static final int FLUID_TINT_INDEX = 0;
    private static final int CACHE_LIMIT = 256;
    private static final int EMISSIVE_LIGHT = 15;
    private static final Identifier MASK_MODEL = SomeBuckets.id("item/fluid_mask");

    private final Geometry vessel;
    private final ModelRenderProperties properties;
    private final Matrix4fc transform;
    private final List<BakedQuad> mask;
    private final Map<LayerKey, Geometry> fluidLayers = new ConcurrentHashMap<>();

    private FluidBucketModel(
            List<BakedQuad> vessel,
            ModelRenderProperties properties,
            Matrix4fc transform,
            List<BakedQuad> mask) {
        this.vessel = new Geometry(vessel);
        this.properties = properties;
        this.transform = transform;
        this.mask = mask;
    }

    /**
     * The fluid layer's still sprite, stack-aware ARGB tint, and emissiveness.
     *
     * @param sprite the fluid texture sprite
     * @param tint the tint color
     * @param emissive whether the fluid layer renders full bright
     */
    public record Look(TextureAtlasSprite sprite, int tint, boolean emissive) {}

    @Override
    public void update(
            ItemStackRenderState renderState,
            ItemStack stack,
            ItemModelResolver resolver,
            ItemDisplayContext displayContext,
            @Nullable ClientLevel level,
            @Nullable ItemOwner entity,
            int seed) {
        renderState.appendModelIdentityElement(this);
        renderState.appendModelIdentityElement(stack.hasFoil());
        if (vessel.animated() || stack.hasFoil()) renderState.setAnimated();
        ItemStackRenderState.LayerRenderState vesselLayer = renderState.newLayer();
        if (stack.hasFoil()) vesselLayer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
        applyGeometry(vesselLayer, vessel, displayContext);

        StoredFluid stored = BucketState.getStoredFluid(stack);
        if (stored.isEmpty()) return;
        Look look = ClientPlatform.look(stored);
        if (look == null) return;
        renderState.appendModelIdentityElement(look);
        if (look.sprite().contents().isAnimated()) renderState.setAnimated();

        if (fluidLayers.size() >= CACHE_LIMIT) fluidLayers.clear();
        Geometry fluid =
                fluidLayers.computeIfAbsent(
                        new LayerKey(look.sprite(), look.emissive()), this::bakeFluidLayer);
        // Cutout draws the fluid opaque over the vessel, as vanilla's filled-bucket art does. A
        // translucent fluid layer would be depth-sorted against the vessel and, when drawn first,
        // would hide the vessel behind it and leave the bucket see-through.
        ItemStackRenderState.LayerRenderState fluidLayer = renderState.newLayer();
        applyGeometry(fluidLayer, fluid, displayContext);
        fluidLayer.tintLayers().add(look.tint());
    }

    private Geometry bakeFluidLayer(LayerKey key) {
        int emission = key.emissive() ? EMISSIVE_LIGHT : 0;
        BakedQuad.MaterialInfo material =
                new BakedQuad.MaterialInfo(
                        key.sprite(),
                        ChunkSectionLayer.CUTOUT,
                        Sheets.cutoutBlockItemSheet(),
                        Sheets.cutoutBlockItemGlintSheet(),
                        Sheets.cutoutBlockItemGlintSpecialSheet(),
                        FLUID_TINT_INDEX,
                        null,
                        emission);
        List<BakedQuad> quads =
                mask.stream().map(quad -> FluidMaskGeometry.retexture(quad, material)).toList();
        return new Geometry(quads);
    }

    /* Sprites compare by identity, which is stable until the atlas is rebuilt with this model. */
    private record LayerKey(TextureAtlasSprite sprite, boolean emissive) {}

    private void applyGeometry(
            ItemStackRenderState.LayerRenderState layer,
            Geometry geometry,
            ItemDisplayContext displayContext) {
        layer.setExtents(geometry::extents);
        properties.applyToLayer(layer, displayContext);
        layer.setLocalTransform(transform);
        layer.setQuads(geometry.quads());
    }

    private record Geometry(ItemQuads quads, Vector3fc[] extents, boolean animated) {
        private Geometry(List<BakedQuad> quads) {
            this(
                    ItemQuads.split(quads),
                    CuboidItemModelWrapper.computeExtents(quads),
                    quads.stream()
                            .anyMatch(
                                    quad -> quad.materialInfo().sprite().contents().isAnimated()));
        }
    }

    /**
     * Item-definition form: {@code {"type": "somebuckets:fluid_bucket", "model": <vessel model>}}.
     *
     * @param model the identifier of the wrapped item model
     */
    public record Unbaked(Identifier model) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC =
                RecordCodecBuilder.mapCodec(instance ->
                        instance.group(Identifier.CODEC.fieldOf("model").forGetter(Unbaked::model))
                                .apply(instance, Unbaked::new));

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(model);
            resolver.markDependency(MASK_MODEL);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(model);
            TextureSlots textures = resolved.getTopTextureSlots();
            List<BakedQuad> quads =
                    resolved.bakeTopGeometry(textures, baker, BlockModelRotation.IDENTITY).getAll();
            ResolvedModel mask = baker.getModel(MASK_MODEL);
            List<BakedQuad> maskQuads =
                    mask.bakeTopGeometry(
                                    mask.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY)
                            .getAll();
            return new FluidBucketModel(
                    quads,
                    ModelRenderProperties.fromResolvedModel(baker, resolved, textures),
                    transform,
                    List.copyOf(maskQuads));
        }
    }
}
