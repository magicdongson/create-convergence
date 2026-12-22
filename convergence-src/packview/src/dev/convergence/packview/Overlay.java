package dev.convergence.packview;

import com.mojang.logging.LogUtils;
import dev.convergence.packview.panel.Panel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.slf4j.Logger;

/** Lays the panels out in columns to the left of the inventory and routes clicks to them. */
public final class Overlay {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int HEADER = 12, GAP = 3;
    private static final String[][] SOURCES = {
            {"curios", "curios", "dev.convergence.packview.panel.CuriosPanel"},
            {"backpack", "backpacked", "dev.convergence.packview.panel.BackpackPanel"},
            {"skills", "tyzs_skills", "dev.convergence.packview.panel.SkillsPanel"},
            {"irons", "irons_spellbooks", "dev.convergence.packview.panel.IronsPanel"},
            {"ars", "ars_nouveau", "dev.convergence.packview.panel.ArsPanel"},
    };

    private static List<Panel> panels;
    private static final List<Placed> placed = new ArrayList<>();
    private static final List<Rect2i> areas = new ArrayList<>();
    private static Screen areaScreen;

    private record Placed(Panel panel, int x, int y, int h, boolean open) {}

    private Overlay() {}

    private static List<Panel> panels() {
        if (panels == null) {
            panels = new ArrayList<>();
            for (String[] s : SOURCES) {
                if (!ModList.get().isLoaded(s[1])) continue;
                try {
                    panels.add((Panel) Class.forName(s[2]).getConstructor().newInstance());
                } catch (Throwable t) {
                    LOG.warn("packview: {} panel disabled: {}", s[0], t.toString());
                }
            }
        }
        return panels;
    }

    private static InventoryScreen target(Screen s) {
        if (!(s instanceof InventoryScreen inv) || !PackView.enabled()) return null;
        if (inv.getRecipeBookComponent().isVisible()) return null; // the recipe book uses the same space
        return inv;
    }

    /** Exclusion areas for JEI; empty unless the inventory with panels is the current screen. */
    public static List<Rect2i> areas() {
        Screen cur = Minecraft.getInstance().screen;
        return cur != null && cur == areaScreen ? List.copyOf(areas) : List.of();
    }

    private static void layout(InventoryScreen inv, Player p) {
        placed.clear();
        areas.clear();
        areaScreen = inv;
        int colX = inv.getGuiLeft() - Panel.WIDTH - 4;
        int top = inv.getGuiTop(), y = top, bottom = inv.height - 4;
        for (Panel panel : panels()) {
            if (!PackView.shown(panel.id)) continue;
            boolean show;
            try {
                show = panel.refresh(p);
            } catch (Throwable t) {
                LOG.warn("packview: {} panel failed, hiding it: {}", panel.id, t.toString());
                panels.remove(panel);
                return;
            }
            if (!show) continue;
            boolean open = !PackView.collapsed(panel.id);
            int h = HEADER + (open ? panel.bodyHeight() + 4 : 0);
            if (y + h > bottom && y > top) { // next column further left
                colX -= Panel.WIDTH + GAP;
                y = top;
            }
            if (colX < 2) break;
            placed.add(new Placed(panel, colX, y, h, open));
            areas.add(new Rect2i(colX, y, Panel.WIDTH, h));
            y += h + GAP;
        }
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post e) {
        InventoryScreen inv = target(e.getScreen());
        Minecraft mc = Minecraft.getInstance();
        if (inv == null || mc.player == null) { areas.clear(); areaScreen = null; return; }
        layout(inv, mc.player);
        GuiGraphics g = e.getGuiGraphics();
        Font f = mc.font;
        int mx = e.getMouseX(), my = e.getMouseY();
        Panel.Tip tip = new Panel.Tip();
        g.pose().pushPose();
        g.pose().translate(0, 0, 100);
        for (Placed pl : placed) {
            int x = pl.x, y = pl.y, w = Panel.WIDTH;
            g.fill(x, y, x + w, y + pl.h, Panel.EDGE_LO);
            g.fill(x + 1, y + 1, x + w - 1, y + pl.h - 1, Panel.BG);
            g.fill(x + 1, y + 1, x + w - 1, y + 2, Panel.EDGE_HI);
            g.fill(x + 1, y + 2, x + w - 1, y + HEADER, Panel.HEADER);
            boolean hover = Panel.in(mx, my, x, y, w, HEADER);
            g.drawString(f, pl.panel.title(), x + 4, y + 3, hover ? Panel.ACCENT : Panel.TEXT, false);
            g.drawString(f, pl.open ? "-" : "+", x + w - 9, y + 3, Panel.TEXT_DIM, false);
            if (pl.open) {
                try {
                    pl.panel.renderBody(g, f, x + 3, y + HEADER + 2, mx, my, tip);
                } catch (Throwable t) {
                    LOG.warn("packview: {} panel render failed, hiding it: {}", pl.panel.id, t.toString());
                    panels.remove(pl.panel);
                }
            }
        }
        g.pose().popPose();
        if (tip.lines != null) {
            List<Component> lines = new ArrayList<>();
            if (!tip.stack.isEmpty()) lines.addAll(Screen.getTooltipFromItem(mc, tip.stack));
            lines.addAll(tip.lines);
            if (!lines.isEmpty()) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.renderComponentTooltip(f, lines, mx, my);
                g.pose().popPose();
            }
        }
    }

    @SubscribeEvent
    public static void onClick(ScreenEvent.MouseButtonPressed.Pre e) {
        if (target(e.getScreen()) == null || e.getButton() != 0) return;
        double mx = e.getMouseX(), my = e.getMouseY();
        for (Placed pl : List.copyOf(placed)) {
            if (Panel.in(mx, my, pl.x, pl.y, Panel.WIDTH, HEADER)) {
                PackView.toggle(pl.panel.id);
                Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance
                        .forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                e.setCanceled(true);
                return;
            }
            if (pl.open && Panel.in(mx, my, pl.x, pl.y, Panel.WIDTH, pl.h)) {
                try {
                    pl.panel.click(pl.x + 3, pl.y + HEADER + 2, mx, my);
                } catch (Throwable t) {
                    LOG.warn("packview: {} click failed: {}", pl.panel.id, t.toString());
                }
                e.setCanceled(true); // never let a click on a panel drop the carried item
                return;
            }
        }
    }
}
