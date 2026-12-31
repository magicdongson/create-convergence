// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.irisshaders.iris.pathways.HandRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** What is being eaten now, and how the hands move. Everything follows from the time the game has counted, so nothing takes longer than before.
 *  Positions are in blocks from the eye: x to the right, y up, -z forward. Written for the right hand and mirrored for the left. */
public final class Meal {
    static Meal now;
    /** Pictures drawn so far, for the test. */
    public static long drawn;

    final ItemStack stack;
    final InteractionHand hand;
    final int length;
    public final Kind kind;
    private final Food food;
    private final boolean boxed;      // something is left over, such as a bowl: that is never eaten
    private final int bites;
    private final Object dish;        // the author's own animation for this dish

    private Meal(ItemStack s, InteractionHand h, int length) {
        stack = s.copy(); hand = h; this.length = Math.max(1, length);
        kind = Kind.of(s); food = Food.of(s); boxed = Kind.left(s) != Items.AIR;
        bites = Math.max(1, Math.round(this.length * 0.8F / 9));
        dish = Mealtime.GECKO ? DishRenderer.of(s, this.length) : null;
    }

    public static Meal current() { return now; }
    public boolean original() { return dish != null; }
    static void clear() { now = null; }

    static void update() {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null || !p.isUsingItem() || !mc.options.getCameraType().isFirstPerson() || p.isScoping() || Station.open() || !Kind.edible(p.getUseItem())) { now = null; return; }
        ItemStack s = p.getUseItem();
        if (now == null || now.hand != p.getUsedItemHand() || !ItemStack.isSameItemSameComponents(now.stack, s)) now = new Meal(s, p.getUsedItemHand(), s.getUseDuration(p));
    }

    static void draw(RenderHandEvent e) {
        update();
        if (now == null || e.isCanceled()) return;
        e.setCanceled(true);
        if (e.getHand() != now.hand) return;
        if (Mealtime.IRIS && Shaders.secondPass()) return; // with shaders the hand is drawn twice, solid and see-through
        var p = Minecraft.getInstance().player;
        float t = Mth.clamp((p.getTicksUsingItem() + e.getPartialTick()) / now.length, 0, 1);
        PoseStack ps = e.getPoseStack();
        ps.pushPose();
        now.pose(ps, e.getMultiBufferSource(), e.getPackedLight(), t);
        ps.popPose();
        drawn++;
    }
    /** Apart, so that it is loaded only with Iris. */
    private static final class Shaders { static boolean secondPass() { return HandRenderer.INSTANCE.isActive() && !HandRenderer.INSTANCE.isRenderingSolid(); } }

    private static float ease(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

    private PoseStack ps;
    private MultiBufferSource buf;
    private int light, side;
    private final Matrix4f base = new Matrix4f(); // where the eye is

    private void pose(PoseStack ps, MultiBufferSource buf, int light, float t) {
        var p = Minecraft.getInstance().player;
        this.ps = ps; this.buf = buf; this.light = light;
        side = (p.getMainArm() == HumanoidArm.RIGHT) == (hand == InteractionHand.MAIN_HAND) ? 1 : -1;
        float up = ease(t / 0.12F) * (1 - 0.6F * ease((t - 0.93F) / 0.07F));
        ps.translate(0, -0.55F * (1 - up), 0);
        if (dish != null) { DishRenderer.draw(dish, ps, buf, light); return; }

        ps.translate(0, 0.11F, 0); // above the hotbar
        base.set(ps.last().pose());
        float c = Mth.clamp((t - 0.1F) / 0.82F, 0, 0.9999F) * bites, f = c - (int) c;
        float near = ease(1 - Math.abs(f - 0.5F) * 2.4F);            // 1 when it is at the mouth
        float eaten = ((int) c + ease((f - 0.42F) / 0.12F)) / bites; // of a vessel only its content, see Food.body
        switch (kind) {
            case BITE -> {
                boolean both = food.solid() || food.share() > 0.42F && !food.flip;
                place(Mth.lerp(near, both ? 0.02F : 0.12F, 0.03F), Mth.lerp(near, -0.27F, -0.25F), Mth.lerp(near, -0.72F, -0.5F), 10 + 35 * near, -12, 6 * near, 0.42F);
                hold(eaten, false, true);
                Vector3f a = grip(), b = both ? at(-0.36F, -0.36F) : null;
                ps.popPose();
                arm(side, a, 0.5F, -1.0F);
                if (b != null) arm(-side, b, 0.5F, -1.0F);
            }
            case NIBBLE -> {
                place(Mth.lerp(near, 0.2F, 0.03F), Mth.lerp(near, -0.34F, -0.24F), Mth.lerp(near, -0.7F, -0.46F), 10 + 30 * near, -10, 12 * near, 0.25F);
                if (f < 0.5F || f > 0.85F || boxed) hold(0, false, true);
                Vector3f a = grip();
                ps.popPose();
                arm(side, a, 0.5F, -1.0F);
                arm(-side, new Vector3f(-0.14F * side, -0.42F, -0.66F), 0.55F, -0.9F);
            }
            case SKEWER -> {
                place(Mth.lerp(near, 0.16F, 0.14F) - 0.14F * eaten, Mth.lerp(near, -0.3F, -0.24F), Mth.lerp(near, -0.72F, -0.48F), 8, -14 - 10 * near, 38, 0.48F);
                hold(eaten, true, true);
                Vector3f a = grip();
                ps.popPose();
                arm(side, a, 0.6F, -0.9F);
            }
            case SPOON, FORK, CHOPSTICKS -> {
                place(-0.12F, -0.33F, -0.74F, -14, 8, 0, 0.44F);
                hold(eaten, true, false);
                Vector3f b = at(-0.3F, -0.34F), dip = at(0.06F, 0.12F), rest = at(0.34F, 0.2F);
                ps.popPose();
                arm(-side, b, 0.5F, -1.0F);
                // from the dish to the mouth and back
                float in = ease(f / 0.2F), lift = ease((f - 0.25F) / 0.25F), back = ease((f - 0.65F) / 0.3F);
                dip.z += 0.04F;
                Vector3f tip = rest.lerp(dip, in, new Vector3f()).lerp(new Vector3f(0.02F * side, -0.2F, -0.36F), lift).lerp(rest, back);
                Vector3f fist = new Vector3f(tip).add(Mth.lerp(lift * (1 - back), 0.17F, 0.24F) * side, Mth.lerp(lift * (1 - back), 0.06F, -0.14F), Mth.lerp(lift * (1 - back), 0.08F, -0.06F));
                tool(fist, tip, f > 0.2F && f < 0.55F);
                arm(side, fist, 0.55F, -0.95F);
            }
            case SIP -> {
                place(0, Mth.lerp(near, -0.32F, -0.24F), Mth.lerp(near, -0.72F, -0.46F), 5 + (20 + 20 * t) * near, 0, 0, 0.42F);
                hold(eaten, true, false);
                Vector3f a = at(0.36F, -0.18F), b = at(-0.36F, -0.18F);
                ps.popPose();
                arm(side, a, 0.45F, -1.0F);
                arm(-side, b, 0.45F, -1.0F);
            }
            case GULP -> {
                float tip = ease((t - 0.1F) / 0.25F), gulp = Mth.sin(c * Mth.TWO_PI) * 0.012F * tip;
                place(Mth.lerp(tip, 0.14F, 0.03F), Mth.lerp(tip, -0.32F, -0.2F) + gulp, Mth.lerp(tip, -0.74F, -0.5F), 5 + tip * (18 + 26 * t), -8 * (1 - tip), 8 + 14 * tip, 0.42F);
                hold(eaten, true, false);
                Vector3f a = at(0.2F, -0.2F);
                ps.popPose();
                arm(side, a, 0.5F, -1.0F);
            }
        }
    }

    /** Starts the place of the food: position, turns in degrees, size. The caller ends it with popPose. */
    private void place(float x, float y, float z, float rx, float ry, float rz, float size) {
        ps.pushPose();
        ps.translate(x * side, y, z);
        ps.mulPose(Axis.XP.rotationDegrees(rx));
        ps.mulPose(Axis.YP.rotationDegrees(ry * side));
        ps.mulPose(Axis.ZP.rotationDegrees(rz * side));
        ps.scale(size, size, size);
    }
    /** Draws the food there. By the handle: its thin corner goes to the hand that eats. */
    private void hold(float eaten, boolean straight, boolean handle) {
        ps.pushPose();
        if (!food.solid() && (handle ? side < 0 : food.flip)) ps.mulPose(Axis.YP.rotationDegrees(180));
        food.draw(ps, buf, stack, light, eaten, straight);
        ps.popPose();
    }
    /** A point of the food, seen from the eye. */
    private Vector3f at(float x, float y) { return new Matrix4f(base).invert().mul(ps.last().pose()).transformPosition(new Vector3f(x * side, y, 0)); }
    private Vector3f grip() { return food.solid() ? at(0.32F, -0.32F) : at(food.holdX - 0.03F, food.holdY + 0.03F); }
    /** An arm of the player with its fist at that point. The elbow is out of the picture. */
    private void arm(int s, Vector3f fist, float ex, float ey) {
        var mc = Minecraft.getInstance();
        if (mc.player.isInvisible()) return;
        ps.pushPose();
        ps.translate(fist.x, fist.y, fist.z);
        Vector3f way = new Vector3f(fist).sub(ex * s, ey, -0.1F).normalize();
        ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), way));
        ps.mulPose(Axis.YP.rotationDegrees(s * 25));
        ps.scale(0.62F, 0.62F, 0.62F);
        ps.translate(s * 6 / 16F, -11 / 16F, 0);
        var r = (PlayerRenderer) mc.getEntityRenderDispatcher().getRenderer(mc.player);
        if (s > 0) r.renderRightHand(ps, buf, light, mc.player); else r.renderLeftHand(ps, buf, light, mc.player);
        ps.popPose();
    }

    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    private static final int METAL = 0xFFC9CED6, WOOD = 0xFFB07A45;

    private void tool(Vector3f from, Vector3f to, boolean full) {
        ps.pushPose();
        ps.translate(to.x, to.y, to.z);
        ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(to).sub(from).normalize()));
        float l = from.distance(to), w = 0.008F;
        switch (kind) {
            case SPOON -> { box(-w, -l, -w, w, -0.05F, w, METAL); box(-0.028F, -0.06F, -0.01F, 0.028F, 0.012F, 0.004F, METAL); if (full) box(-0.02F, -0.05F, -0.005F, 0.02F, 0.004F, 0.02F, food.color); }
            case FORK -> {
                box(-w, -l, -w, w, -0.05F, w, METAL); box(-0.026F, -0.055F, -0.005F, 0.026F, -0.042F, 0.005F, METAL);
                for (int i = -1; i <= 1; i++) box(i * 0.02F - 0.005F, -0.045F, -0.005F, i * 0.02F + 0.005F, 0.01F, 0.005F, METAL);
                if (full) box(-0.024F, -0.02F, -0.02F, 0.024F, 0.024F, 0.022F, food.color);
            }
            default -> { box(-0.024F, -l, -0.006F, -0.012F, 0.02F, 0.006F, WOOD); box(0.012F, -l, -0.006F, 0.024F, 0.02F, 0.006F, WOOD); if (full) box(-0.022F, -0.02F, -0.018F, 0.022F, 0.028F, 0.02F, food.color); }
        }
        ps.popPose();
    }
    private void box(float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        var v = buf.getBuffer(RenderType.entityCutout(WHITE));
        var p = ps.last();
        Food.quad(v, p, color, light, 0, 0, 1, x0, y0, z1, 0, 1, x1, y0, z1, 1, 1, x1, y1, z1, 1, 0, x0, y1, z1, 0, 0);
        Food.quad(v, p, color, light, 0, 0, -1, x1, y0, z0, 0, 1, x0, y0, z0, 1, 1, x0, y1, z0, 1, 0, x1, y1, z0, 0, 0);
        Food.quad(v, p, color, light, -1, 0, 0, x0, y0, z0, 0, 1, x0, y0, z1, 1, 1, x0, y1, z1, 1, 0, x0, y1, z0, 0, 0);
        Food.quad(v, p, color, light, 1, 0, 0, x1, y0, z1, 0, 1, x1, y0, z0, 1, 1, x1, y1, z0, 1, 0, x1, y1, z1, 0, 0);
        Food.quad(v, p, color, light, 0, 1, 0, x0, y1, z1, 0, 1, x1, y1, z1, 1, 1, x1, y1, z0, 1, 0, x0, y1, z0, 0, 0);
        Food.quad(v, p, color, light, 0, -1, 0, x0, y0, z0, 0, 1, x1, y0, z0, 1, 1, x1, y0, z1, 1, 0, x0, y0, z1, 0, 0);
    }
}
