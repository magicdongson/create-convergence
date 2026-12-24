package dev.convergence.title;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;

/** Looks like the quest book's banners; pressing it presses the button it stands for. */
final class MenuButton extends Button {
    private final Button of; private final boolean big; private float on; private long last = Util.getMillis();

    MenuButton(Button of, int x, int y, int w, int h, boolean big) {
        super(x, y, w, h, label(of), b -> of.onPress(), DEFAULT_NARRATION);
        this.of = of; this.big = big; active = of.active; setTooltip(of.getTooltip());
    }

    /** "Minecraft Realms" does not fit half a row. */
    private static Component label(Button of) { return of.getMessage().getContents() instanceof TranslatableContents t && t.getKey().equals("menu.online") ? Component.literal("Realms") : of.getMessage(); }
    private static int argb(int rgb, float a) { return Mth.clamp((int) (a * 255), 0, 255) << 24 | rgb; }
    private static int mix(int a, int b, float f) {
        int r = 0;
        for (int s = 0; s < 24; s += 8) r |= (int) Mth.lerp(f, a >> s & 255, b >> s & 255) << s;
        return r;
    }

    @Override protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        long now = Util.getMillis(); float d = (now - last) / 110f; last = now;
        on = Mth.clamp(on + (isHoveredOrFocused() && active ? d : -d), 0, 1);
        int x = getX(), y = getY(), r = x + getWidth(), b = y + getHeight();
        float a = alpha; if (a < .03f) return;
        int edge = mix(0x9C682B, 0xFFE08A, on);
        g.fill(x, y, r, b, argb(0x120B18, a * .9f));
        g.fillGradient(x + 2, y + 2, r - 2, b - 2, argb(mix(0x2B2028, 0x6A4522, on), a * .92f), argb(mix(0x1B141D, 0x3A2320, on), a * .92f));
        g.fill(x + 1, y + 1, r - 1, y + 2, argb(edge, a)); g.fill(x + 1, b - 2, r - 1, b - 1, argb(mix(0x6B431F, 0xC48C3A, on), a));
        g.fill(x + 1, y + 2, x + 2, b - 2, argb(edge, a)); g.fill(r - 2, y + 2, r - 1, b - 2, argb(mix(0x6B431F, 0xC48C3A, on), a));
        for (int cx : new int[]{x, r - 3}) for (int cy : new int[]{y, b - 3}) g.fill(cx, cy, cx + 3, cy + 3, argb(mix(0xD39A3E, 0xFFF0B8, on), a));
        var f = Minecraft.getInstance().font;
        int text = argb(!active ? 0x8A8088 : mix(0xF0E2C8, 0xFFFFFF, on), a), ty = y + (getHeight() - 8) / 2;
        if (big) {
            TitleArt.cog(g, x + 13, y + getHeight() / 2f, on, a);
            g.drawString(f, getMessage(), x + 26 + Math.round(on * 3), ty, text);
        } else renderScrollingString(g, f, 5, text);
    }
}
