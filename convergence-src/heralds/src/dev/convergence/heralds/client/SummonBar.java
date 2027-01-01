package dev.convergence.heralds.client;

import io.redspace.ironsspellbooks.config.ClientConfigs;
import io.redspace.ironsspellbooks.gui.overlays.RecastOverlay;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.neoforged.fml.ModList;
import snownee.jade.overlay.OverlayRenderer;

/** Iron's Spells' bar of summons and repeated casts, right below Jade's box. Both sit at the top in the middle and lay over each other. All in Jade's own measures of this moment, so it fits every size of window and GUI. */
public final class SummonBar {
    private static final boolean JADE = ModList.get().isLoaded("jade");
    /** Iron's bar starts this far down, its pictures stand a little above that, and each row is this high. */
    private static final int FIRST = 6, ABOVE = 5, ROW = 18, GAP = 3;
    /** Jade's box is only there while something is looked at. The bar waits this long before it goes up again, or it would jump with every glance at the sky. */
    private static final long WAIT = 2500;

    private static float down, side;
    private static long last, seen;
    private static int bottom;
    private static long bottomAt;

    /** Where the bar ends now, 0 without one. */
    static int bottom() { return Util.getMillis() - bottomAt < 250 ? bottom : 0; }

    /** How far to move the bar in this frame, x and y. */
    public static float[] move(GuiGraphics g, int bossBars) {
        long now = Util.getMillis();
        int rows = ClientMagicData.getRecasts().hasRecastsActive() ? ClientMagicData.getRecasts().getActiveRecasts().size() : 0;
        boolean ours = ClientConfig.BAR.get() && ClientConfigs.RECAST_ANCHOR.get() == RecastOverlay.Anchor.TopCenter;
        if (rows == 0) { last = 0; return new float[2]; }
        int top = FIRST + bossBars - ABOVE;
        float toY = 0, toX = 0;
        boolean box = false;
        if (ours && JADE) {
            int[] r = Box.now();
            int end = r == null ? 0 : r[1] + r[3];
            // no room below it: a player who moved Jade to the lower edge keeps Iron's place
            if (r != null && end + GAP + rows * ROW < g.guiHeight() * 0.7F) {
                box = true;
                toY = Math.max(0, end + GAP - top);
                // Jade in a corner: the bar follows, but stays on the screen
                float half = Math.min(g.guiWidth() / 2F, 70);
                toX = Mth.clamp(r[0] + r[2] / 2F, half, g.guiWidth() - half) - g.guiWidth() / 2F;
            }
        }
        if (box) seen = now;
        if (last == 0 || now - last > 1000) { down = toY; side = toX; }
        else if (box || !ours || now - seen > WAIT) {
            // down at once, so that nothing is ever covered; up slowly
            float step = Math.min(1, (now - last) / 120F);
            down = toY > down ? toY : Mth.lerp(step, down, toY);
            side = box && Math.abs(toX - side) > 1 ? toX : Mth.lerp(step, side, toX);
        }
        last = now;
        bottom = Math.round(top + down) + rows * ROW;
        bottomAt = now;
        return new float[]{side, down};
    }

    private static final class Box {
        /** x, y, width and height as Jade draws it, or null. */
        static int[] now() {
            if (OverlayRenderer.alpha < 0.1F) return null;
            var r = OverlayRenderer.rect.rect;
            return r.getWidth() <= 0 || r.getHeight() <= 0 ? null : new int[]{r.getX(), r.getY(), r.getWidth(), r.getHeight()};
        }
    }

    private SummonBar() {}
}
