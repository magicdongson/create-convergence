package dev.convergence.shaderfixes;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;

/**
 * The puddles of Create Atmospherics were one stamp for each block: a patch of them looked like a grid of blots. Here a puddle and the
 * puddles beside it share one surface. How wet a point is, is mixed from the blocks around it; where that falls under a half, there is
 * the shore. The wetness lies on u of a texture that is clear on the left, so the shore is smooth and needs no outline.
 */
final class PuddleModel extends BakedModelWrapper<BakedModel> {
    private static final ResourceLocation BLOCK = ResourceLocation.fromNamespaceAndPath("aeronauticswinds", "puddle");
    private static final ModelProperty<Near> NEAR = new ModelProperty<>();
    private static final int CUTS = 4;                      // pieces along a side
    private static final float[] WET = {.68F, .8F, 1F};     // by size
    private static final int AROUND = 9;

    /** How wet the 3 x 3 blocks around a puddle are (0: no puddle), and where it lies, for the shape of its shore. */
    private record Near(float[] wet, int x, int z) {}

    private final TextureAtlasSprite sprite;
    private final float height;

    private PuddleModel(BakedModel old, TextureAtlasSprite sprite, float height) {
        super(old);
        this.sprite = sprite;
        this.height = height;
    }

    static void replace(ModelEvent.ModifyBakingResult event) {
        Block block = BuiltInRegistries.BLOCK.get(BLOCK);
        if (!BuiltInRegistries.BLOCK.containsKey(BLOCK)) return;
        for (BlockState s : block.getStateDefinition().getPossibleStates()) {
            boolean frozen = flag(s, "frozen"), low = flag(s, "low");
            var sprite = event.getTextureGetter().apply(new net.minecraft.client.resources.model.Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.fromNamespaceAndPath("shaderfixes", frozen ? "block/puddle_ice" : "block/puddle")));
            event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(s), (k, old) -> new PuddleModel(old, sprite, low ? -.6F / 16 : .4F / 16));
        }
    }

    private static boolean flag(BlockState s, String name) {
        return s.getBlock().getStateDefinition().getProperty(name) instanceof BooleanProperty p && s.getValue(p);
    }

    // water takes the colour of its biome, ice is ice everywhere
    private static int getTint(BlockState s) { return flag(s, "frozen") ? -1 : 0; }

    private static float wet(BlockState s) {
        return s.getBlock().getStateDefinition().getProperty("size") instanceof IntegerProperty p ? WET[Mth.clamp(s.getValue(p), 0, 2)] : 1;
    }

    @Override public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        float[] wet = new float[AROUND];
        for (int i = 0; i < AROUND; i++) {
            BlockState s = level.getBlockState(pos.offset(i % 3 - 1, 0, i / 3 - 1));
            // a puddle on a path lies lower: water does not run on over that step
            wet[i] = s.is(state.getBlock()) && flag(s, "low") == flag(state, "low") ? wet(s) : 0;
        }
        return data.derive().with(NEAR, new Near(wet, pos.getX(), pos.getZ())).build();
    }

    /** x z: 0 to 1 in this block. */
    private static float field(Near near, float x, float z) {
        int bx = x < .5F ? 0 : 1, bz = z < .5F ? 0 : 1;
        float fx = x + .5F - bx, fz = z + .5F - bz;
        float a = near.wet[bz * 3 + bx], b = near.wet[bz * 3 + bx + 1], c = near.wet[bz * 3 + 3 + bx], d = near.wet[bz * 3 + 4 + bx];
        float f = Mth.lerp(fz, Mth.lerp(fx, a, b), Mth.lerp(fx, c, d));
        f += .16F * (noise(near.x + x, near.z + z) - .5F);
        // where the next block is dry nothing draws its half of the shore: end before it
        float edge = 1;
        if (near.wet[3] == 0) edge = Math.min(edge, x);
        if (near.wet[5] == 0) edge = Math.min(edge, 1 - x);
        if (near.wet[1] == 0) edge = Math.min(edge, z);
        if (near.wet[7] == 0) edge = Math.min(edge, 1 - z);
        for (int i = 0; i < 4; i++) if (near.wet[(i / 2) * 6 + (i % 2) * 2] == 0) edge = Math.min(edge, Mth.sqrt(Mth.square(x - i % 2) + Mth.square(z - i / 2)));
        return Mth.clamp(Math.min(f, .44F + 1.1F * edge), .01F, .99F);
    }

    private static float noise(float x, float z) {
        x *= 1.7F; z *= 1.7F;
        int x0 = Mth.floor(x), z0 = Mth.floor(z);
        float fx = (float) Mth.smoothstep(x - x0), fz = (float) Mth.smoothstep(z - z0);
        return Mth.lerp(fz, Mth.lerp(fx, hash(x0, z0), hash(x0 + 1, z0)), Mth.lerp(fx, hash(x0, z0 + 1), hash(x0 + 1, z0 + 1)));
    }

    private static float hash(int x, int z) { return (Mth.getSeed(x, 71, z) >>> 16 & 1023) / 1023F; }

    @Override public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType type) {
        if (side != null || type != null && type != RenderType.translucent()) return List.of();
        Near near = data.get(NEAR);
        if (near == null) return super.getQuads(state, side, random, data, type);
        List<BakedQuad> quads = new ArrayList<>(CUTS * CUTS);
        for (int i = 0; i < CUTS * CUTS; i++) {
            float x0 = (i % CUTS) / (float) CUTS, z0 = (i / CUTS) / (float) CUTS, x1 = x0 + 1F / CUTS, z1 = z0 + 1F / CUTS;
            float a = field(near, x0, z0), b = field(near, x0, z1), c = field(near, x1, z1), d = field(near, x1, z0);
            if (Math.max(Math.max(a, b), Math.max(c, d)) < .5F) continue;
            var out = new QuadBakingVertexConsumer();
            out.setSprite(sprite);
            out.setDirection(Direction.UP);
            out.setTintIndex(getTint(state));
            out.setShade(false);
            out.setHasAmbientOcclusion(false);
            // the seam between the two halves of a piece runs along the shore, not across it
            if (Math.abs(a - c) <= Math.abs(b - d)) { put(out, x0, z0, a, near); put(out, x0, z1, b, near); put(out, x1, z1, c, near); put(out, x1, z0, d, near); }
            else { put(out, x0, z1, b, near); put(out, x1, z1, c, near); put(out, x1, z0, d, near); put(out, x0, z0, a, near); }
            quads.add(out.bakeQuad());
        }
        return quads;
    }

    private void put(QuadBakingVertexConsumer out, float x, float z, float wet, Near near) {
        out.addVertex(x, height, z).setColor(-1).setUv(sprite.getU(wet), sprite.getV(.1F + .8F * z)).setUv1(0, 10).setUv2(0, 0).setNormal(0, 1, 0);
    }

    @Override public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) { return ChunkRenderTypeSet.of(RenderType.translucent()); }
    @Override public TextureAtlasSprite getParticleIcon(ModelData data) { return originalModel.getParticleIcon(data); }
    @Override public boolean useAmbientOcclusion() { return false; }
    @Override public ItemOverrides getOverrides() { return originalModel.getOverrides(); }
}
