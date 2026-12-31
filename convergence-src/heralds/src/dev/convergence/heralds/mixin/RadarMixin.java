package dev.convergence.heralds.mixin;

import dev.convergence.heralds.Rank;
import dev.convergence.heralds.client.ClientConfig;
import dev.convergence.heralds.client.Marks;
import dev.convergence.heralds.client.Portraits;
import dev.diorama.Settings;
import dev.diorama.render.IconBatch;
import dev.diorama.render.MapViewport;
import dev.diorama.render.Radar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Bosses and minibosses on Diorama's map: larger, on top of the others, in a frame of their own, never as a harmless animal; and a boss just outside the small map at its edge. */
@Mixin(value = Radar.class, remap = false)
abstract class RadarMixin {
    /** Diorama goes by the class of the creature, and several bosses are not of the class of monsters. */
    @Inject(method = "kind", at = @At("RETURN"), cancellable = true)
    private static void heralds$kind(Entity e, CallbackInfoReturnable<Radar.Kind> cir) {
        Radar.Kind k = cir.getReturnValue();
        if ((k == null || k == Radar.Kind.PASSIVE || k == Radar.Kind.NEUTRAL) && Marks.of(e) != Rank.NONE) cir.setReturnValue(Radar.Kind.HOSTILE);
        else if (k == Radar.Kind.NEUTRAL && ClientConfig.MAP.get()) { // the class does not say what it is up to
            if (e instanceof net.minecraft.world.entity.Mob m && m.isAggressive()) cir.setReturnValue(Radar.Kind.HOSTILE);
            else if (e instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame()) cir.setReturnValue(Radar.Kind.PASSIVE);
        }
    }

    @Inject(method = "hidden", at = @At("RETURN"), cancellable = true)
    private static void heralds$hidden(Entity e, Player p, CallbackInfoReturnable<Boolean> cir) { if (!cir.getReturnValueZ() && e.getType().is(Rank.HIDDEN)) cir.setReturnValue(true); }

    @Inject(method = "collect", at = @At("RETURN"), cancellable = true)
    private static void heralds$collect(MapViewport.View view, float partial, boolean screen, CallbackInfoReturnable<List<Radar.Blip>> cir) {
        List<Radar.Blip> all = cir.getReturnValue(), out = null, marked = null;
        if (all == null || !ClientConfig.MAP.get()) return;
        for (Radar.Blip b : all) if (Marks.of(b.entity()) != Rank.NONE) { if (marked == null) marked = new ArrayList<>(); marked.add(b); }
        if (marked != null) {
            out = new ArrayList<>(all);
            out.removeAll(marked);
            marked.sort(java.util.Comparator.comparing(b -> Marks.of(b.entity())));
            for (Radar.Blip b : marked) out.add(new Radar.Blip(b.entity(), b.kind(), b.x(), b.y(), b.dy(), b.size() * (Marks.of(b.entity()) == Rank.BOSS ? 1.5F : 1.25F), b.named()));
        }
        if (!screen && ClientConfig.EDGE.get()) out = heralds$edge(view, partial, all, out);
        if (out != null) cir.setReturnValue(out);
    }

    private static List<Radar.Blip> heralds$edge(MapViewport.View view, float partial, List<Radar.Blip> all, List<Radar.Blip> out) {
        Minecraft mc = Minecraft.getInstance();
        float cx = view.x() + view.width() / 2F, cy = view.y() + view.height() / 2F, r = Math.min(view.width(), view.height()) / 2F - 7;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof net.minecraft.world.entity.LivingEntity) || Marks.of(e) != Rank.BOSS || !e.isAlive() || e.isInvisible()) continue;
            var at = e.getPosition(partial);
            double u = dev.diorama.Projection.u(at.x, at.z), v = dev.diorama.Projection.v(at.x, at.y, at.z);
            float x = view.screenX(u, v), y = view.screenY(u, v), dx = x - cx, dy = y - cy;
            float over = view.round() ? (float) Math.sqrt(dx * dx + dy * dy) : Math.max(Math.abs(dx), Math.abs(dy));
            if (over <= r) continue;
            if (out == null) out = new ArrayList<>(all);
            out.removeIf(b -> b.entity() == e);
            out.add(new Radar.Blip(e, Radar.Kind.HOSTILE, cx + dx * r / over, cy + dy * r / over, 0, 8, false));
        }
        return out;
    }

    @Inject(method = "pixelHead", at = @At("HEAD"), cancellable = true)
    private static void heralds$portrait(IconBatch g, Radar.Blip b, int alpha, boolean outline, CallbackInfo ci) { if (heralds$drawPortrait(g, b, alpha, outline)) ci.cancel(); }

    @Inject(method = "framed", at = @At("HEAD"), cancellable = true)
    private static void heralds$framedPortrait(IconBatch g, Radar.Blip b, int alpha, CallbackInfo ci) { if (heralds$drawPortrait(g, b, alpha, true)) ci.cancel(); }

    private static boolean heralds$drawPortrait(IconBatch g, Radar.Blip b, int alpha, boolean outline) {
        if (b.kind() == Radar.Kind.PLAYER || b.kind() == Radar.Kind.ITEM || !ClientConfig.PORTRAITS.get()) return false;
        Entity e = b.entity();
        if (!(e instanceof net.minecraft.world.entity.LivingEntity) || dev.diorama.render.XaeroRadarIcons.describe(e) != null || dev.diorama.render.MobFaces.has(e)) return false;
        var picture = Portraits.of(e);
        if (picture == null) return false;
        float h = b.size() * 0.6F, x = b.x(), y = b.y();
        if (outline) g.fill(x - h - 1, y - h - 1, x + h + 1, y + h + 1, alpha << 24 | heralds$color(b.kind()));
        g.fill(x - h, y - h, x + h, y + h, alpha << 24 | 0x2A2622);
        var pose = g.graphics().pose();
        pose.pushPose();
        pose.translate(x - h, y - h, 0);
        pose.scale(2 * h / Portraits.SIZE, 2 * h / Portraits.SIZE, 1);
        g.blit(picture, 0, 0, 0, 0, Portraits.SIZE, Portraits.SIZE, Portraits.SIZE, Portraits.SIZE, alpha << 24 | 0xFFFFFF);
        pose.popPose();
        return true;
    }

    @Inject(method = "icon", at = @At("TAIL"))
    private static void heralds$frame(IconBatch g, Radar.Blip b, int alpha, Settings s, CallbackInfo ci) {
        if (!ClientConfig.MAP.get()) return;
        Rank rank = Marks.of(b.entity());
        if (rank == Rank.NONE) return;
        float h = b.size() / 2 + 1.5F, x = b.x(), y = b.y();
        int color = alpha << 24 | (rank == Rank.BOSS ? 0xFF6A3D : 0xF0B84A), dark = alpha << 24 | 0x17130F;
        float arm = rank == Rank.BOSS ? h : Math.max(2, h * 0.55F);
        for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) {
            float px = x + sx * h, py = y + sy * h;
            heralds$box(g, px, py, px - sx * arm, py - sy, dark, 0.5F);
            heralds$box(g, px, py, px - sx, py - sy * arm, dark, 0.5F);
            heralds$box(g, px, py, px - sx * arm, py - sy, color, 0);
            heralds$box(g, px, py, px - sx, py - sy * arm, color, 0);
        }
        if (rank == Rank.BOSS) for (int i = -1; i <= 1; i++) { // three points on top: a crown
            heralds$box(g, x + i * h * 0.75F - 0.75F, y - h, x + i * h * 0.75F + 0.75F, y - h - (i == 0 ? 2.5F : 2), color, 0);
        }
    }

    /** Diorama's own colours, which it does not hand out. */
    private static int heralds$color(Radar.Kind k) { return (k == Radar.Kind.HOSTILE ? -1094837 : k == Radar.Kind.NEUTRAL ? -868018 : -10299029) & 0xFFFFFF; }

    private static void heralds$box(IconBatch g, float x0, float y0, float x1, float y1, int color, float more) {
        g.fill(Math.min(x0, x1) - more, Math.min(y0, y1) - more, Math.max(x0, x1) + more, Math.max(y0, y1) + more, color);
    }
}
