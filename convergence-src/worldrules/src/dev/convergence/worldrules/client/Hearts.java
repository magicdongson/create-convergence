package dev.convergence.worldrules.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import sfiomn.legendarysurvivaloverhaul.api.health.HealthUtil;
import sfiomn.legendarysurvivaloverhaul.client.render.RenderHealthGui;
import sfiomn.legendarysurvivaloverhaul.config.Config;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/**
 * One order for every kind of heart: real, broken, temporary (absorption), shield. Legendary Survival counts its hearts from the end
 * of the health bar without looking at absorption, so a broken heart landed behind the golden ones and on top of them.
 * GuiHeartsMixin moves the game's golden hearts up and draws the others in their places. Only places change, never a number.
 */
public final class Hearts {
    private static final boolean ON = ModList.get().isLoaded("legendarysurvivaloverhaul");

    private Hearts() {}

    public static int broken(Player p) { return ON && Lso.on() ? Lso.broken(p) : 0; }
    public static int shield(Player p) { return ON && Lso.on() ? Mth.ceil(Lso.shield(p) / 2f) : 0; }

    /** @param real hearts of the health bar @param golden absorption hearts behind them */
    public static void draw(GuiGraphics g, Player p, int x, int y, int row, int real, int golden) {
        if (ON && Lso.on()) Lso.draw(g, p, x, y, row, real, golden);
    }

    /** Whether the hearts are drawn here, so Legendary Survival must not draw them again. */
    public static boolean here() { return Lso.on(); }

    private static final class Lso {
        /** Its own setting still decides: off, they stay in a row of their own. */
        static boolean on() { return Config.Baked.healthOverhaulEnabled && Config.Baked.appendBrokenShieldHeartsToHealthBar; }
        static int broken(Player p) { return Math.max(0, HealthUtil.getEffectiveBrokenHearts(p)); }
        static float shield(Player p) { var h = AttachmentUtil.getHealthAttachment(p); return h == null ? 0 : Math.max(0, h.getShieldHealth()); }

        static void draw(GuiGraphics g, Player p, int x, int y, int row, int real, int golden) {
            int broken = broken(p);
            float shield = shield(p);
            if (broken == 0 && shield <= 0) return;
            int blink = 0;
            if (Config.Baked.localizedBodyDamageEnabled) {
                var body = AttachmentUtil.getBodyDamageAttachment(p);
                int t = body == null ? 0 : body.getHealthBlinkTimer();
                if (t > 0) blink = t % 10 < 5 ? 45 : 9;
            }
            for (int i = 0; i < broken; i++) heart(g, RenderHealthGui.HeartType.BROKEN, x, y, row, real + i, blink, false);
            int n = Mth.ceil(shield / 2f), from = real + broken + golden;
            for (int i = 0; i < n; i++) {
                heart(g, RenderHealthGui.HeartType.CONTAINER, x, y, row, from + i, blink, false);
                heart(g, RenderHealthGui.HeartType.SHIELD, x, y, row, from + i, blink, i == n - 1 && shield < n * 2);
            }
        }

        private static void heart(GuiGraphics g, RenderHealthGui.HeartType type, int x, int y, int row, int at, int blink, boolean half) {
            RenderHealthGui.renderHeart(g, type, x + at % 10 * 8, y - at / 10 * row, blink, half);
        }
    }
}
