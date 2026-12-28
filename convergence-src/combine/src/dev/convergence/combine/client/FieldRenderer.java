package dev.convergence.combine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.convergence.combine.Field;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

final class FieldRenderer extends EntityRenderer<Field> {
    private final ItemRenderer items;
    FieldRenderer(EntityRendererProvider.Context c) { super(c); items = c.getItemRenderer(); }

    @Override public boolean shouldRender(Field f, Frustum view, double x, double y, double z) { return view.isVisible(f.getBoundingBox().inflate(f.radius() + 1)); }

    @Override
    public void render(Field f, float yaw, float part, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = f.tickCount + part, in = Math.min(1, age / 8) * Mth.clamp((f.life() - age) / 6, 0, 1), r = f.radius();
        if (in <= 0) return;
        Vec3 here = f.getPosition(part);
        Vec3 shift = Vec3.ZERO;
        if (f.look() == Field.ORBIT) {
            Entity o = f.ownerEntity(); // stays with the player without the lag of the network
            if (o != null) { shift = o.getPosition(part).subtract(here); }
            pose.pushPose();
            pose.translate(shift.x, shift.y + 1.0, shift.z);
            Vec3 eye = Mesh.camera().subtract(here.add(shift).add(0, 1, 0));
            int n = Math.max(1, f.count());
            var b = buffers.getBuffer(RenderType.lightning());
            var m = pose.last().pose();
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n + age * 0.21;
                Vec3 last = null;
                for (int k = 0; k < 7; k++) {
                    double c = a - k * 0.12;
                    Vec3 q = new Vec3(Math.cos(c) * r * in, Math.sin(age * 0.1 + i) * 0.15, Math.sin(c) * r * in);
                    if (last != null) Mesh.band(b, m, last, q, eye, 0.2 * (1 - (k - 1) / 6.0), 0.2 * (1 - k / 6.0), f.color(), 0.5F * (1 - (k - 1) / 6F) * in, 0.5F * (1 - k / 6F) * in);
                    last = q;
                }
            }
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n + age * 0.21;
                pose.pushPose();
                pose.translate(Math.cos(a) * r * in, Math.sin(age * 0.1 + i) * 0.15, Math.sin(a) * r * in);
                pose.mulPose(Axis.YP.rotation((float) -a)); // now +X points outward
                pose.mulPose(Axis.YP.rotationDegrees(-90)); // and here along the circle
                pose.mulPose(Axis.XP.rotationDegrees(65));
                pose.mulPose(Axis.ZP.rotationDegrees(-45));
                float s = 0.95F * in;
                pose.scale(s, s, s);
                items.renderStatic(f.item(), ItemDisplayContext.NONE, LightTexture.pack(8, 15), OverlayTexture.NO_OVERLAY, pose, buffers, f.level(), f.getId() + i);
                pose.popPose();
            }
            pose.popPose();
            return;
        }
        var b = buffers.getBuffer(RenderType.lightning());
        var m = pose.last().pose();
        Vec3 eye = Mesh.camera().subtract(here);
        // arms that wind upwards and inwards, over a flat whirl on the ground
        for (int i = 0; i < 9; i++) {
            Vec3 last = null;
            double tall = 2.2 + (i % 3) * 0.7;
            for (int k = 0; k <= 14; k++) {
                double u = k / 14.0, a = i * 0.698 + age * (0.22 + (i % 3) * 0.05) - u * 3.4, d = r * in * (1 - 0.68 * u) * (0.75 + (i % 3) * 0.12);
                Vec3 q = new Vec3(Math.cos(a) * d, 0.1 + u * u * tall, Math.sin(a) * d);
                if (last != null) {
                    float x = (float) Math.sin((u - 0.5 / 14) * Math.PI) * 0.5F * in, y = (float) Math.sin(u * Math.PI) * 0.5F * in;
                    Mesh.band(b, m, last, q, eye, 0.2, 0.2, f.color(), x, y);
                }
                last = q;
            }
        }
        for (int i = 0; i < 3; i++) {
            double d = r * in * (1 - ((age * 0.05 + i / 3.0) % 1));
            Mesh.ring(b, m, new Vec3(0, 0.12 + i * 0.02, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), Math.max(0, d - 0.6), d, f.color(), 0.35F * in * (float) (d / r));
        }
    }
    @Override public ResourceLocation getTextureLocation(Field f) { return TextureAtlas.LOCATION_BLOCKS; }
}
