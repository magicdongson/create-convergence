package dev.convergence.worldrules.client;

import dev.convergence.worldrules.LimitedUses;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;

/** An upright bar at the left edge of an item that can be used a few times: one step per use, from the bottom. The usual bar below stays for wear. */
public final class UseBar implements IItemDecorator {
    private static final int HEIGHT = 13;

    public static void register(RegisterItemDecorationsEvent e) {
        UseBar bar = new UseBar();
        BuiltInRegistries.ITEM.stream().filter(LimitedUses::has).forEach(i -> e.register(i, bar));
    }

    @Override public boolean render(GuiGraphics g, Font font, ItemStack s, int x, int y) {
        var u = LimitedUses.of(s);
        if (u == null) return false;
        int color = 0xFF000000 | Mth.hsvToRgb((float) u.left() / u.most() / 3f, 1f, 1f), top = y + 1, bottom = top + HEIGHT;
        g.fill(RenderType.guiOverlay(), x, top, x + 2, bottom, 190, 0xFF000000);
        if (u.most() > 6) { // too many for steps
            g.fill(RenderType.guiOverlay(), x, bottom - Math.max(1, Math.round((float) HEIGHT * u.left() / u.most())), x + 1, bottom, 190, color);
            return false;
        }
        for (int i = 0; i < u.left(); i++) {
            int from = bottom - Math.round((float) (HEIGHT + 1) * (i + 1) / u.most()) + 1, to = bottom - Math.round((float) (HEIGHT + 1) * i / u.most());
            g.fill(RenderType.guiOverlay(), x, from, x + 1, to, 190, color);
        }
        return false;
    }
}
