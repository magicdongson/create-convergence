package dev.convergence.title;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client only. The screen stays Minecraft's own TitleScreen, so what other mods add to it still works; this only moves and redraws. */
@Mod(value = ConvergenceTitle.ID, dist = Dist.CLIENT)
public final class ConvergenceTitle {
    public static final String ID = "convergencetitle";
    static final int GAP = 4;
    /** The buttons are as wide as the logo, within reason. */
    static int width(int width, int height) { return Math.clamp(TitleArt.logoWidth(width, height), 150, 210) / 2 * 2; }

    public ConvergenceTitle() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ScreenEvent.Init.Post.class, ConvergenceTitle::arrange);
    }

    /** Left edge of the logo and the buttons: near the middle on very wide windows. */
    public static int left(int width) { return Math.max(Math.min(24, width / 20), width / 2 - 540); }

    private static String key(AbstractWidget w) { return w.getMessage().getContents() instanceof TranslatableContents t ? t.getKey() : ""; }

    private static void arrange(ScreenEvent.Init.Post e) {
        Screen s = e.getScreen();
        if (s.getClass() != TitleScreen.class) return;
        Map<String, Button> main = new HashMap<>();
        List<AbstractWidget> small = new ArrayList<>(), wide = new ArrayList<>();
        for (GuiEventListener l : List.copyOf(e.getListenersList())) {
            if (!(l instanceof AbstractWidget w) || !w.visible) continue;
            String k = key(w);
            if (w instanceof Button b && List.of("menu.singleplayer", "menu.multiplayer", "menu.online", "fml.menu.mods", "menu.options", "menu.quit").contains(k)) main.put(k, b);
            else if (w.getY() >= s.height - 12) continue;                              // the copyright line stays where it is
            else if (w.getWidth() <= 24 && w.getHeight() <= 24) small.add(w);
            else wide.add(w);
        }
        if (!main.containsKey("menu.singleplayer")) return;                            // the demo, or a mod made its own menu
        int W = width(s.width, s.height), x = left(s.width), h = 20, step = h + GAP, half = (W - GAP) / 2;
        int rows = 4 + wide.size(), need = rows * step + 22;
        int y = Math.max(TitleArt.logoBottom(s.width, s.height) + 16, Math.min(s.height * 2 / 5, s.height - 46 - need));
        if (y + need > s.height - 4) { step = h + 1; }
        put(e, main.get("menu.singleplayer"), x, y, W, h, true); y += step;
        put(e, main.get("menu.multiplayer"), x, y, W, h, true); y += step;
        put(e, main.get("fml.menu.mods"), x, y, half, h, false); put(e, main.get("menu.options"), x + half + GAP, y, half, h, false); y += step;
        put(e, main.get("menu.online"), x, y, half, h, false); put(e, main.get("menu.quit"), x + half + GAP, y, half, h, false); y += step;
        for (AbstractWidget w : wide) { w.setPosition(x, y); w.setWidth(W); y += step; }   // buttons of mods we do not know
        for (AbstractWidget w : small) {
            if (x + w.getWidth() > left(s.width) + W) { x = left(s.width); y += step; }
            w.setPosition(x, y); x += w.getWidth() + GAP;
        }
    }

    private static void put(ScreenEvent.Init.Post e, Button of, int x, int y, int w, int h, boolean big) {
        if (of == null) return;
        e.removeListener(of); e.addListener(new MenuButton(of, x, y, w, h, big));
    }
}
