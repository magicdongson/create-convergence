// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Vector3f;

/** A thing that is a flat picture in the hand but a solid body where it is placed, such as a repeater, a hopper or a cauldron: here it is that body, drawn from the block's own model.
 *  Its picture as a thick cutout said nothing about it. Slots and item frames keep the picture. */
final class Stand implements BakedModel {
    private static final float PX = 1 / 16F;
    private final BakedModel flat;
    private final List<BakedQuad> all;
    private final List<RenderType> types;
    private final ItemTransforms transforms;

    /** The block as it stands, or null if it has no body: plants, rails, panes, doors, whatever draws itself, whatever takes its colour from the place. */
    static Stand of(Item i, BakedModel flat) {
        if (!(i instanceof BlockItem b) || i instanceof ItemNameBlockItem || b.getBlock() instanceof BushBlock) return null;
        BlockState s = b.getBlock().defaultBlockState();
        if (s.getRenderShape() != RenderShape.MODEL || s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || s.hasProperty(BlockStateProperties.BED_PART)) return null;
        BakedModel m = Minecraft.getInstance().getBlockRenderer().getBlockModel(s);
        if (m.isCustomRenderer()) return null;
        var r = RandomSource.create(42);
        List<BakedQuad> l = new ArrayList<>();
        for (int d = -1; d < 6; d++) l.addAll(m.getQuads(s, d < 0 ? null : Direction.from3DDataValue(d), r, ModelData.EMPTY, null));
        if (l.size() < 6) return null;
        float[] lo = {9, 9, 9}, hi = {-9, -9, -9};
        int straight = 0; boolean top = false;
        for (BakedQuad q : l) {
            if (q.isTinted()) return null;
            float[] a = {9, 9, 9}, z = {-9, -9, -9};
            for (int k = 0; k < 4; k++) for (int c = 0; c < 3; c++) { float v = at(q, k, c); a[c] = Math.min(a[c], v); z[c] = Math.max(z[c], v); }
            for (int c = 0; c < 3; c++) { lo[c] = Math.min(lo[c], a[c]); hi[c] = Math.max(hi[c], z[c]); }
            for (int c = 0; c < 3; c++) if (z[c] - a[c] < 0.01F) { straight++; top |= c == 1 && q.getDirection() == Direction.UP; break; }
        }
        float x = hi[0] - lo[0], y = hi[1] - lo[1], z = hi[2] - lo[2], most = Math.max(x, Math.max(y, z));
        if (!top || straight < l.size() * 0.75F || x < 5.9F * PX || z < 5.9F * PX || y < 1.5F * PX || most > 1.6F) return null;
        boolean clear = m.getRenderTypes(s, r, ModelData.EMPTY).contains(RenderType.translucent());
        List<BakedQuad> mid = new ArrayList<>();
        for (BakedQuad q : l) mid.add(moved(q, 0.5F - (lo[0] + hi[0]) / 2, 0.5F - (lo[1] + hi[1]) / 2, 0.5F - (lo[2] + hi[2]) / 2));
        return new Stand(flat, mid, clear ? Sheets.translucentCullBlockSheet() : Sheets.cutoutBlockSheet(), Math.clamp(0.9F / most, 0.8F, 1.5F));
    }
    private static float at(BakedQuad q, int corner, int axis) { int[] v = q.getVertices(); return Float.intBitsToFloat(v[corner * (v.length / 4) + axis]); }
    private static BakedQuad moved(BakedQuad q, float x, float y, float z) {
        int[] v = Arrays.copyOf(q.getVertices(), q.getVertices().length);
        for (int k = 0, n = v.length / 4; k < 4; k++) { float[] by = {x, y, z}; for (int c = 0; c < 3; c++) v[k * n + c] = Float.floatToRawIntBits(Float.intBitsToFloat(v[k * n + c]) + by[c]); }
        return new BakedQuad(v, q.getTintIndex(), q.getDirection(), q.getSprite(), q.isShade(), q.hasAmbientOcclusion());
    }

    private Stand(BakedModel flat, List<BakedQuad> all, RenderType type, float big) {
        this.flat = flat; this.all = all; types = List.of(type);
        ItemTransform hand = t(75, 45, 2.5F, 0.375F * big), eye = t(0, 45, 1, 0.4F * big), eyeLeft = t(0, 225, 1, 0.4F * big);
        ItemTransforms o = flat.getTransforms();
        transforms = new ItemTransforms(hand, hand, eyeLeft, eye, o.head, o.gui, t(0, 0, 3, 0.25F * big), o.fixed, o.moddedTransforms);
    }
    /** As the game holds its blocks. */
    private static ItemTransform t(float rx, float ry, float y, float s) { return new ItemTransform(new Vector3f(rx, ry, 0), new Vector3f(0, y * PX, 0), new Vector3f(s, s, s)); }

    @Override public BakedModel applyTransform(ItemDisplayContext c, PoseStack pose, boolean left) {
        if (c == ItemDisplayContext.GUI || c == ItemDisplayContext.FIXED || c == ItemDisplayContext.HEAD || c == ItemDisplayContext.NONE || Crowd.flat(c, pose, all.size())) return flat.applyTransform(c, pose, left);
        transforms.getTransform(c).apply(left, pose);
        return this;
    }
    @Override public List<BakedQuad> getQuads(BlockState b, Direction side, RandomSource r) { return side == null ? all : List.of(); }
    @Override public List<RenderType> getRenderTypes(ItemStack s, boolean fabulous) { return types; }
    @Override public boolean useAmbientOcclusion() { return false; }
    @Override public boolean isGui3d() { return true; }
    @Override public boolean usesBlockLight() { return true; }
    @Override public boolean isCustomRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleIcon() { return flat.getParticleIcon(); }
    @Override public ItemTransforms getTransforms() { return transforms; }
    @Override public ItemOverrides getOverrides() { return flat.getOverrides(); }
}
