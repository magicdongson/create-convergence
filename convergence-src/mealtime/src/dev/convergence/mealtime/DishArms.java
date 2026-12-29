// SPDX-License-Identifier: GPL-3.0-only
// Adapted from VanillaArmRenderer.java of "Kaleidoscope: ImmersiveEating", Copyright (C) XianYue, https://github.com/MemoryToame/ImmersiveEating.
// Changed 2026-12-29: shortened, never mirrored.
package dev.convergence.mealtime;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;

/** The player's own arms in the place of the arms of the model. */
final class DishArms {
    record Arm(boolean right, Matrix4f pose) {}

    private static String name(GeoBone b) { return b.getName().replace("_", "").replace(" ", "").toLowerCase(Locale.ROOT); }
    private static boolean anchor(GeoBone b) { String n = name(b); return n.equals("lefthandpos") || n.equals("righthandpos"); }
    static boolean isArm(GeoBone b) {
        if (anchor(b)) return true;
        String n = name(b);
        return (n.equals("rightarm") || n.equals("leftarm")) && b.getChildBones().stream().noneMatch(DishArms::anchor);
    }

    static Arm of(PoseStack ps, GeoBone b) {
        if (b.getCubes().isEmpty()) return null;
        GeoCube c = b.getCubes().get(0);
        Vector3f lo = new Vector3f(Float.POSITIVE_INFINITY), hi = new Vector3f(Float.NEGATIVE_INFINITY);
        for (var q : c.quads()) if (q != null) for (var v : q.vertices()) { lo.min(v.position()); hi.max(v.position()); }
        if (lo.x > hi.x) return null;
        boolean right = name(b).startsWith("right");
        float px = (float) c.pivot().x() / 16, py = (float) c.pivot().y() / 16, pz = (float) c.pivot().z() / 16;
        float rx = (float) c.rotation().x(), ry = (float) c.rotation().y(), rz = (float) c.rotation().z();
        Vector3f middle = new Matrix4f().translate(px, py, pz).rotateZ(rz).rotateY(ry).rotateX(rx).translate(-px, -py, -pz).transformPosition(new Vector3f(lo).add(hi).mul(0.5F));
        Matrix4f m = new Matrix4f(ps.last().pose()).translate(middle).rotateZ(rz).rotateY(ry).rotateX(rx).rotateZ((float) Math.PI)
                .scale(size(c.size().x(), 4), size(c.size().y(), 12), size(c.size().z(), 4)).translate((right ? 6 : -6) / 16F, -6 / 16F, 0);
        return new Arm(right, m);
    }
    private static float size(double is, float vanilla) { return is > 0 ? (float) is / vanilla : 1; }

    static void draw(Arm a, MultiBufferSource buf, int light) {
        var mc = Minecraft.getInstance();
        if (mc.player.isInvisible()) return;
        PoseStack ps = new PoseStack();
        ps.last().pose().set(a.pose);
        ps.last().normal().set(new Matrix3f(a.pose).invert().transpose());
        var r = (PlayerRenderer) mc.getEntityRenderDispatcher().getRenderer(mc.player);
        if (a.right) r.renderRightHand(ps, buf, light, mc.player); else r.renderLeftHand(ps, buf, light, mc.player);
    }
}
