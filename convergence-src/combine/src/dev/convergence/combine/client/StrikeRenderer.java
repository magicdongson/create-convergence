package dev.convergence.combine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.convergence.combine.Strike;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

final class StrikeRenderer extends EntityRenderer<Strike> {
    private final ItemRenderer items;
    StrikeRenderer(EntityRendererProvider.Context c) { super(c); items = c.getItemRenderer(); }

    @Override
    public void render(Strike s, float yaw, float part, PoseStack pose, MultiBufferSource buffers, int light) {
        Vec3 here = new Vec3(Mth.lerp(part, s.xo, s.getX()), Mth.lerp(part, s.yo, s.getY()), Mth.lerp(part, s.zo, s.getZ()));
        Vec3 eye = Mesh.camera().subtract(here);
        float yr = Mth.rotLerp(part, s.yRotO, s.getYRot()) * Mth.DEG_TO_RAD, xr = Mth.lerp(part, s.xRotO, s.getXRot()) * Mth.DEG_TO_RAD, size = s.size();
        Vec3 dir = new Vec3(Mth.sin(yr) * Mth.cos(xr), Mth.sin(xr), Mth.cos(yr) * Mth.cos(xr));
        var m = pose.last().pose();
        var b = buffers.getBuffer(RenderType.lightning());
        switch (s.look()) {
            case Strike.WAVE -> {
                Vec3 side = dir.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(dir);
                double roll = s.roll() * Mth.DEG_TO_RAD;
                Vec3 x = side.scale(Math.cos(roll)).add(up.scale(Math.sin(roll)));
                float in = Math.min(1, (s.tickCount + part) / 3);
                double r = size * (0.6 + 0.4 * in);
                Mesh.crescent(b, m, dir.scale(-r * 0.75), x, dir, r, r * 0.42, 1.25, s.color(), 0.95F * in);
                // a hard bright edge in front, and a few streaks torn off behind it
                Mesh.crescent(b, m, dir.scale(-r * 0.75 + 0.05), x, dir, r * 1.01, r * 0.1, 1.3, Mesh.white(s.color(), 0.6F), in);
                for (int i = 0; i < 7; i++) {
                    double a = (i / 6.0 - 0.5) * 2.1, len = r * (0.5 + 0.35 * Math.sin(i * 2.4 + (s.tickCount + part) * 0.9));
                    Vec3 q = dir.scale(-r * 0.75).add(x.scale(Math.sin(a) * r * 0.95)).add(dir.scale(Math.cos(a) * r * 0.95));
                    Mesh.band(b, m, q, q.subtract(dir.scale(len)), eye, 0.05 * size, 0, s.color(), 0.6F * in, 0);
                }
                for (int i = 1; i < 4; i++) Mesh.crescent(b, m, dir.scale(-r * 0.75 - i * 0.3), x, dir, r * (1 - i * 0.05), r * 0.3, 1.2 - i * 0.12, s.color(), (0.32F - i * 0.08F) * in);
            }
            case Strike.BLADE -> {
                trail(s, here, eye, m, b, 0.24 * size, 0.6F);
                trail(s, here, eye, m, b, 0.08 * size, 0.8F);
                if (s.item().isEmpty()) break;
                pose.pushPose();
                pose.mulPose(Axis.YP.rotation(yr));
                pose.mulPose(Axis.XP.rotation(-xr));
                pose.mulPose(Axis.YP.rotationDegrees(-90));
                pose.mulPose(Axis.ZP.rotationDegrees(-45));
                float in = Math.min(1, (s.tickCount + part) / 4);
                pose.scale(size * in, size * in, size * in);
                items.renderStatic(s.item(), ItemDisplayContext.NONE, LightTexture.pack(8, 15), OverlayTexture.NO_OVERLAY, pose, buffers, s.level(), s.getId());
                pose.popPose();
            }
            case Strike.ORB -> {
                trail(s, here, eye, m, b, 0.45 * size, 0.8F);
                float spin = (s.tickCount + part) * 0.4F;
                for (int i = 0; i < 4; i++) {
                    Vec3 d = new Vec3(Math.cos(spin + i * 1.57), Math.sin(spin * 0.7 + i), Math.sin(spin + i * 1.57)).normalize().scale(0.42 * size);
                    Mesh.ray(b, m, d, d.scale(-1), eye, 0.3 * size, s.color(), 0.8F);
                }
            }
            default -> {
                trail(s, here, eye, m, b, 0.1 * size + 0.02, 0.7F);
                Mesh.band(b, m, dir.scale(-0.75 * size), Vec3.ZERO, eye, 0, 0.16 * size, s.color(), 0, 0.95F);
                Mesh.band(b, m, Vec3.ZERO, dir.scale(0.4 * size), eye, 0.16 * size, 0, s.color(), 0.95F, 0.3F);
                Mesh.band(b, m, dir.scale(-0.45 * size), dir.scale(0.3 * size), eye, 0.05 * size, 0.02, Mesh.white(s.color(), 0.5F), 0.7F, 1);
            }
        }
    }
    /** A fading band along the way it came. */
    private static void trail(Strike s, Vec3 here, Vec3 eye, org.joml.Matrix4f m, com.mojang.blaze3d.vertex.VertexConsumer b, double w, float a) {
        Vec3 last = Vec3.ZERO;
        int n = s.trail.length;
        for (int i = 1; i < n; i++) {
            if (s.trail[i] == null) break;
            Vec3 q = s.trail[i].subtract(here);
            if (q.distanceToSqr(last) > 16) break;
            float f = 1 - (i - 1F) / (n - 1), g = 1 - i / (n - 1F);
            Mesh.band(b, m, last, q, eye, w * f, w * g, s.color(), a * f * f, a * g * g);
            last = q;
        }
    }
    @Override public ResourceLocation getTextureLocation(Strike s) { return TextureAtlas.LOCATION_BLOCKS; }
}
