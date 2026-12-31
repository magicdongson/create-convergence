// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/** An item's picture as a body, whole or with bites taken out of it. Made when it is first drawn, from the picture as it is installed, and forgotten when the resource packs change.
 *  What is bitten off follows only from what the game says about the one who eats, at the moment of drawing. So nothing has to be put back when a meal ends early. */
public final class Body implements BakedModel {
    /** Steps a meal is drawn in. */
    static final int STEPS = 12;
    private static final Map<BakedModel, Body> FOODS = new IdentityHashMap<>(), FLATS = new IdentityHashMap<>(), ITEMS = new IdentityHashMap<>();
    /** Bodies made and faces in them so far, for the test. */
    public static int made; public static long faces;
    /** Pictures no body could be made of. They stay flat; the game goes on. */
    public static int failed;
    private static final java.util.Set<BakedModel> BROKEN = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
    /** Who holds what is drawn next, see applyTransform. */
    private static LivingEntity holder;

    static void forget() { FOODS.clear(); FLATS.clear(); ITEMS.clear(); BROKEN.clear(); }

    /** The model the game should draw instead of its own: called for every item it draws. */
    public static BakedModel instead(ItemStack s, BakedModel m, LivingEntity who) {
        if (s.isEmpty() || m instanceof Body || m.isCustomRenderer() || m.isGui3d() || BROKEN.contains(m)) return m;
        holder = who;
        try { return choose(s, m, who); }
        catch (RuntimeException x) { failed++; BROKEN.add(m); org.slf4j.LoggerFactory.getLogger("mealtime").error("No body for " + s.getItem(), x); return m; }
    }
    private static BakedModel choose(ItemStack s, BakedModel m, LivingEntity who) {
        Foods f = Mealtime.foods(); boolean food = Kind.edible(s);
        if (!food) {
            Forms.Look l = Forms.voxel(s.getItem());
            return l == null ? m : keep(ITEMS, m, s, l, false);
        }
        float eaten = who != null && who.isUsingItem() && Mealtime.bites() ? eaten(s, who) : 0;
        if (f == Foods.FLAT && eaten <= 0) return m;
        Forms.Look l = f == Foods.FLAT ? null : Forms.food(s, Food.of(s, m));
        if (l == null && eaten <= 0) return m;
        Body whole = l == null ? keep(FLATS, m, s, new Forms.Look(Shape.Form.SLAB, 0.5F), true) : keep(FOODS, m, s, l, true);
        return whole.food.solid() ? m : eaten <= 0 ? whole : whole.after(eaten, false);
    }
    private static Body keep(Map<BakedModel, Body> in, BakedModel m, ItemStack s, Forms.Look l, boolean food) {
        Body b = in.get(m);
        if (b == null) in.put(m, b = new Body(m, Food.of(s, m), l, food, null, 0, false));
        return b;
    }

    /** How much of it is gone, 0 to 1, in bites. */
    private static float eaten(ItemStack s, LivingEntity who) {
        ItemStack u = who.getUseItem();
        if (u != s) { // the server may have sent the stack anew; one like it in the other hand is not being eaten
            if (!ItemStack.isSameItemSameComponents(u, s)) return 0;
            boolean main = who.getUsedItemHand() == InteractionHand.MAIN_HAND;
            if (s == (main ? who.getOffhandItem() : who.getMainHandItem())) return 0;
        }
        int all = Math.max(1, u.getUseDuration(who));
        return bites((float) who.getTicksUsingItem() / all, all);
    }
    static float bites(float t, int length) {
        int n = Math.max(1, Math.round(length * 0.8F / 9));
        return Mth.clamp((int) (Mth.clamp((t - 0.05F) / 0.85F, 0, 1) * n + 0.5F) / (float) n, 0, 1);
    }

    /** For the meal in first person. */
    static Body of(ItemStack s, Food f) {
        Forms.Look l = Mealtime.foods() == Foods.FLAT ? null : Forms.food(s, f);
        return l == null ? keep(FLATS, f.model, s, new Forms.Look(Shape.Form.SLAB, 0.5F), true) : keep(FOODS, f.model, s, l, true);
    }

    final Food food;
    private final BakedModel flat;
    private final Forms.Look look;
    private final boolean edible, front;   // front: looks at the viewer as the picture did
    private final Body whole;
    private Body[] later;
    private final List<BakedQuad> all = new ArrayList<>();
    private final Gui gui;
    private final ItemTransforms transforms;

    private Body(BakedModel m, Food f, Forms.Look l, boolean edible, Body whole, float eaten, boolean straight) {
        flat = m; food = f; look = l; this.edible = edible; this.whole = whole == null ? this : whole;
        front = l.form() == Shape.Form.PUFF || l.form() == Shape.Form.SLAB;
        List<BakedQuad> seen = new ArrayList<>();
        if (!f.solid()) f.body(l, eaten, straight, (q, side) -> { all.add(q); if (side == Shape.FRONT || side == Shape.UP || side == Shape.EAST) seen.add(front ? q : Food.slot(q)); });
        gui = new Gui(seen);
        transforms = whole != null ? whole.transforms : transforms(m.getTransforms());
        made++; faces += all.size();
    }

    /** The same with some of it gone. */
    public Body after(float eaten, boolean straight) {
        if (eaten <= 0) return whole;
        if (whole.later == null) whole.later = new Body[2 * (STEPS + 1)];
        int i = Mth.clamp(Math.round(eaten * STEPS), 1, STEPS), at = i + (straight ? STEPS + 1 : 0);
        if (whole.later[at] == null) whole.later[at] = new Body(flat, food, look, edible, whole, i / (float) STEPS, straight);
        return whole.later[at];
    }
    List<BakedQuad> quads() { return all; }
    /** For the test: the form, and whether some of it is gone. */
    public String form() { return look.form() + " " + look.most(); }
    public boolean bitten() { return whole != this; }
    public boolean empties() { return look.form() == Shape.Form.DISH || food.empties(); }
    public int seen() { return gui.seen.size(); }

    private static ItemTransform t(float rx, float ry, float rz, float x, float y, float z, float s) { return new ItemTransform(new Vector3f(rx, ry, rz), new Vector3f(x / 16, y / 16, z / 16), new Vector3f(s, s, s)); }
    /** A thing that stands upright, such as a bowl, is held upright. The others stay where the picture was held. In a slot both turn a little, so that their depth can be seen. */
    private ItemTransforms transforms(ItemTransforms o) {
        boolean thin = look.most() <= 0.5F, still = !o.gui.rotation.equals(0, 0, 0);
        ItemTransform slot = thin || still ? o.gui : front ? turn(o.gui, 10, -20, 0.95F) : look.form() == Shape.Form.DISH ? turn(o.gui, 20, -20, 0.95F) : turn(o.gui, 12, -20, 0.95F);
        if (front) return new ItemTransforms(o.thirdPersonLeftHand, o.thirdPersonRightHand, o.firstPersonLeftHand, o.firstPersonRightHand, o.head, slot, o.ground, out(o.fixed), o.moddedTransforms);
        ItemTransform hand = t(75, 45, 0, 0, 2.5F, 0.5F, 0.45F), eye = t(4, 40, 0, 1.13F, 2.6F, 1.13F, 0.55F);
        return new ItemTransforms(hand, hand, eye, eye, o.head, slot, o.ground, out(turn(o.fixed, 25, 0, 0.9F)), o.moddedTransforms);
    }
    /** The own hand in first person, drawn by a mod as if a body held it (Punchy does): the arm points forward there and does not hang, so what stands upright has to be turned back. */
    private static final ItemTransform AHEAD = t(8, 40, 0, 0, 3, 0.5F, 0.4F);
    private boolean ahead(ItemDisplayContext c) {
        if (front || c != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND && c != ItemDisplayContext.THIRD_PERSON_LEFT_HAND) return false;
        var mc = net.minecraft.client.Minecraft.getInstance();
        return mc.screen == null && mc.options.getCameraType().isFirstPerson() && (holder == null || holder == mc.player);
    }
    private static ItemTransform turn(ItemTransform o, float x, float y, float s) { return new ItemTransform(new Vector3f(o.rotation).add(x, y, 0), o.translation, new Vector3f(o.scale).mul(s), o.rightRotation); }
    /** In a frame it lies on the frame, not in it. */
    private ItemTransform out(ItemTransform o) {
        float deep = 0;
        for (BakedQuad q : all) for (int i = 0; i < 4; i++) deep = Math.max(deep, Float.intBitsToFloat(q.getVertices()[i * 8 + 2]) - 0.5F);
        return deep <= 1 / 16F ? o : new ItemTransform(o.rotation, new Vector3f(o.translation).add(0, 0, -(deep - 0.5F / 16) * o.scale.z), o.scale, o.rightRotation);
    }

    @Override public BakedModel applyTransform(ItemDisplayContext c, PoseStack pose, boolean left) {
        if (c == ItemDisplayContext.GUI && edible && Mealtime.foods() != Foods.ALL) return flat.applyTransform(c, pose, left);
        if (Crowd.flat(c, pose, all.size())) return flat.applyTransform(c, pose, left);
        (ahead(c) ? AHEAD : transforms.getTransform(c)).apply(left, pose);
        return c == ItemDisplayContext.GUI ? whole.gui : this; // in a slot it is always whole: the stack is not smaller yet
    }
    @Override public List<BakedQuad> getQuads(BlockState b, Direction side, RandomSource r) { return side == null ? all : List.of(); }
    @Override public List<RenderType> getRenderTypes(ItemStack s, boolean fabulous) { return flat.getRenderTypes(s, fabulous); }
    @Override public boolean useAmbientOcclusion() { return false; }
    @Override public boolean isGui3d() { return !front; }
    /** The light of flat items: it falls on the front, so the colours stay those of the picture. */
    @Override public boolean usesBlockLight() { return flat.usesBlockLight(); }
    @Override public boolean isCustomRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleIcon() { return flat.getParticleIcon(); }
    @Override public ItemTransforms getTransforms() { return transforms; }
    @Override public ItemOverrides getOverrides() { return flat.getOverrides(); }

    /** In a slot only three sides can be seen, so only those are drawn. */
    private final class Gui implements BakedModel {
        private final List<BakedQuad> seen;
        private Gui(List<BakedQuad> seen) { this.seen = seen; }
        @Override public List<BakedQuad> getQuads(BlockState b, Direction side, RandomSource r) { return side == null ? seen : List.of(); }
        @Override public List<RenderType> getRenderTypes(ItemStack s, boolean fabulous) { return flat.getRenderTypes(s, fabulous); }
        @Override public boolean useAmbientOcclusion() { return false; }
        @Override public boolean isGui3d() { return Body.this.isGui3d(); }
        @Override public boolean usesBlockLight() { return Body.this.usesBlockLight(); }
        @Override public boolean isCustomRenderer() { return false; }
        @Override public TextureAtlasSprite getParticleIcon() { return flat.getParticleIcon(); }
        @Override public ItemTransforms getTransforms() { return transforms; }
        @Override public ItemOverrides getOverrides() { return ItemOverrides.EMPTY; }
    }
}
