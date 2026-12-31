package dev.convergence.packpolish;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.impl.renderer.VanillaModelEncoder;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.slf4j.LoggerFactory;

/**
 * Ores that show a little in the dark. Eclipse reads our masks (*_s.png) itself. Without a shader pack, this cuts the ore out of the
 * loaded texture, whoever drew it, and lays it darkened over each side that gets less light than that. A weak light of the game would
 * be warm and turn a diamond brown, so ours is white. In brighter light there is no second layer and nothing changes.
 */
public final class OreGlow {
    /** How much of its brightness an ore texture shows in the dark, and the blocks that use them. Written by tools/ore_glow.py. */
    private static final Map<ResourceLocation, Float> SHOWN = new HashMap<>();
    private static final Set<ResourceLocation> BLOCKS = new HashSet<>();
    private static final SpriteSourceType type = new SpriteSourceType(Cut.CODEC);

    static void init(IEventBus bus) {
        try (InputStream in = OreGlow.class.getResourceAsStream("/assets/packpolish/ore_glow.json")) {
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            o.getAsJsonObject("textures").entrySet().forEach(e -> SHOWN.put(ResourceLocation.parse(e.getKey()), e.getValue().getAsFloat()));
            o.getAsJsonArray("blocks").forEach(b -> BLOCKS.add(ResourceLocation.parse(b.getAsString())));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        bus.addListener((RegisterSpriteSourceTypesEvent e) -> e.register(ResourceLocation.parse("packpolish:ore_glow"), type));
        // last, so that the model of every other mod is inside ours
        bus.addListener(EventPriority.LOWEST, (ModelEvent.ModifyBakingResult e) -> {
            Map<TextureAtlasSprite, TextureAtlasSprite> glow = new HashMap<>();
            SHOWN.keySet().forEach(t -> {
                TextureAtlasSprite s = e.getTextureGetter().apply(new net.minecraft.client.resources.model.Material(TextureAtlas.LOCATION_BLOCKS, t));
                TextureAtlasSprite g = e.getTextureGetter().apply(new net.minecraft.client.resources.model.Material(TextureAtlas.LOCATION_BLOCKS, name(t)));
                if (g.contents().name().equals(name(t))) glow.put(s, g);
            });
            int[] n = {0};
            e.getModels().replaceAll((at, model) -> {
                if (at.getVariant().equals("inventory") || at.getVariant().equals("standalone") || !BLOCKS.contains(at.id())) return model;
                n[0]++;
                return new Model(model, glow);
            });
            LoggerFactory.getLogger("packpolish").info("{} ore textures and {} ore states glow", glow.size(), n[0]);
        });
    }

    private static ResourceLocation name(ResourceLocation texture) { return ResourceLocation.fromNamespaceAndPath("packpolish", "ore_glow/" + texture.getNamespace() + "/" + texture.getPath()); }

    /** Is this the light mask of one of our ores? */
    public static boolean isMask(ResourceLocation name) {
        String p = name.getPath();
        return OreMips.on && p.endsWith("_s") && SHOWN.containsKey(name.withPath(p.substring(0, p.length() - 2)));
    }

    /**
     * The Complementary packs do not read our masks: they light an ore's pixels where vanilla's texture is colourful, and may not be changed.
     * Ashen's are greyer, so these ores stayed dark there. For them alone the second layer is drawn with those packs too.
     */
    private static final Set<String> MISSED = Set.of("iron_ore", "deepslate_iron_ore", "redstone_ore", "deepslate_redstone_ore", "emerald_ore", "deepslate_emerald_ore", "coal_ore", "deepslate_coal_ore");

    private static boolean shaders() { return PackPolish.loaded("iris") && IrisApi.getInstance().isShaderPackInUse(); }
    private static boolean complementary() { String p = net.irisshaders.iris.Iris.getCurrentPackName(); return p != null && p.startsWith("Complementary"); }
    /** Is the second layer drawn for this block? */
    private static boolean layer(BlockState state) {
        if (!shaders()) return true;
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id.getNamespace().equals("minecraft") && MISSED.contains(id.getPath()) && complementary();
    }

    /** Adds the glow pictures to the block atlas: the loaded texture, darkened, where our mask says ore, nothing elsewhere. */
    private record Cut() implements SpriteSource {
        static final MapCodec<Cut> CODEC = MapCodec.unit(new Cut());

        @Override public SpriteSourceType type() { return type; }

        @Override public void run(ResourceManager files, Output out) {
            for (ResourceLocation t : SHOWN.keySet()) {
                var picture = files.getResource(TEXTURE_ID_CONVERTER.idToFile(t));
                var mask = files.getResource(TEXTURE_ID_CONVERTER.idToFile(t.withSuffix("_s")));
                if (picture.isPresent() && mask.isPresent()) out.add(name(t), loader -> cut(name(t), picture.get(), mask.get(), SHOWN.get(t)));
            }
        }

        private static SpriteContents cut(ResourceLocation id, Resource picture, Resource mask, float shown) {
            try (InputStream a = picture.open(); InputStream b = mask.open(); NativeImage m = NativeImage.read(b)) {
                NativeImage p = NativeImage.read(a);
                ResourceMetadata meta = picture.metadata();
                // a resource pack may bring a larger picture than the one the mask was made for
                for (int y = 0; y < p.getHeight(); y++) for (int x = 0; x < p.getWidth(); x++) {
                    int c = p.getPixelRGBA(x, y), dark = c & 0xFF000000;
                    for (int k = 0; k < 24; k += 8) dark |= Math.round((c >> k & 255) * shown) << k;
                    p.setPixelRGBA(x, y, m.getLuminanceOrAlpha(x * m.getWidth() / p.getWidth(), y * m.getHeight() / p.getHeight()) == 0 ? 0 : dark);
                }
                FrameSize size = meta.getSection(AnimationMetadataSection.SERIALIZER).map(s -> s.calculateFrameSize(p.getWidth(), p.getHeight())).orElse(new FrameSize(p.getWidth(), p.getHeight()));
                return new OreMips.Glow(id, size, p, meta);
            } catch (IOException e) {
                LoggerFactory.getLogger("packpolish").warn("no glow for {}: {}", id, e.toString());
                return null;
            }
        }
    }

    /** Continuity's model of the ore, and the glow as a second layer. */
    private static final class Model extends BakedModelWrapper<BakedModel> implements FabricBakedModel {
        private static final RenderType LAYER = RenderType.cutoutMipped();
        private final Map<TextureAtlasSprite, TextureAtlasSprite> glow;

        /** The light on each side of the block, 4 bits each, in the order of Direction. */
        private static final ModelProperty<Integer> LIGHT = new ModelProperty<>();

        Model(BakedModel model, Map<TextureAtlasSprite, TextureAtlasSprite> glow) { super(model); this.glow = glow; }

        @Override public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
            ModelData d = originalModel.getModelData(level, pos, state, data);
            if (!layer(state)) return d;
            int all = 0;
            for (Direction side : Direction.values()) {
                int l = LevelRenderer.getLightColor(level, pos.relative(side));
                all |= Math.min(15, Math.max(LightTexture.block(l), LightTexture.sky(l))) << 4 * side.ordinal();
            }
            return d.derive().with(LIGHT, all).build();
        }

        /** The game's own brightness of a light level, at normal brightness. */
        private static float bright(int light) { float f = light / 15F, b = f / (4 - 3 * f); return (b + 1 - (float) Math.pow(1 - b, 4)) / 2; }

        private ChunkRenderTypeSet own(BlockState state, ModelData data) { return originalModel.getRenderTypes(state, RandomSource.create(42), data); }

        @Override public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
            ChunkRenderTypeSet own = originalModel.getRenderTypes(state, rand, data);
            return !layer(state) ? own : ChunkRenderTypeSet.union(own, ChunkRenderTypeSet.of(LAYER));
        }

        @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType layer) {
            if (layer != LAYER || state == null) return originalModel.getQuads(state, side, rand, data, layer);
            // the layer that is only ours has the glow alone
            boolean both = own(state, data).contains(LAYER);
            List<BakedQuad> under = both ? originalModel.getQuads(state, side, rand, data, layer) : List.of();
            if (!layer(state)) return under;
            List<BakedQuad> out = new ArrayList<>(under);
            glow(both ? under : originalModel.getQuads(state, side, rand, data, null), data, out);
            return out;
        }

        List<BakedQuad> only(BlockState state, Direction side, RandomSource rand, ModelData data) {
            List<BakedQuad> out = new ArrayList<>();
            glow(originalModel.getQuads(state, side, rand, data, own(state, data).contains(LAYER) ? LAYER : null), data, out);
            return out;
        }

        private void glow(List<BakedQuad> ore, ModelData data, List<BakedQuad> out) {
            Integer light = data.get(LIGHT);
            if (light == null) return;   // not a block in the world: Voxy asks once for all far ones, and they would carry the dark layer by day
            for (BakedQuad q : ore) {
                TextureAtlasSprite from = q.getSprite(), to = glow.get(from);
                if (to == null) continue;
                float shown = SHOWN.getOrDefault(from.contents().name(), .15F);
                if (bright(light >> 4 * q.getDirection().ordinal() & 15) >= shown) continue;
                int[] v = q.getVertices().clone();
                for (int i = 0; i < 4; i++) {
                    v[i * 8 + 4] = Float.floatToRawIntBits(to.getU(from.getUOffset(Float.intBitsToFloat(v[i * 8 + 4]))));
                    v[i * 8 + 5] = Float.floatToRawIntBits(to.getV(from.getVOffset(Float.intBitsToFloat(v[i * 8 + 5]))));
                }
                BakedQuad lit = new BakedQuad(v, q.getTintIndex(), q.getDirection(), to, !OreMips.on && q.isShade(), !OreMips.on && q.hasAmbientOcclusion());   // its own light: no side and no corner is darker
                out.add(QuadTransformers.applyingLightmap(15, 0).process(lit));
            }
        }

        // Continuity joins textures through Fabric's renderer calls, so its model has to be asked in the same way
        @Override public boolean isVanillaAdapter() { return ((FabricBakedModel) originalModel).isVanillaAdapter(); }

        @Override public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> rand, RenderContext ctx) {
            boolean ours = ctx.getRenderType() == LAYER;
            if (!ours || own(state, ctx.getModelData()).contains(LAYER)) ((FabricBakedModel) originalModel).emitBlockQuads(level, state, pos, rand, ctx);
            if (ours && layer(state)) VanillaModelEncoder.emitBlockQuads(new Glow(this), state, rand, ctx);
        }
    }

    /** Only the second layer. */
    private static final class Glow extends BakedModelWrapper<Model> {
        Glow(Model model) { super(model); }

        @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType layer) {
            return originalModel.only(state, side, rand, data);
        }
    }
}
