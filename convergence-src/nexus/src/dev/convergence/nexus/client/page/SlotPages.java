package dev.convergence.nexus.client.page;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.adapter.PackUi;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The pages that hold real slots. */
public final class SlotPages {
    private SlotPages() {}

    private static Component t(String k, Object... a) { return Component.translatable(k, a); }

    /** Armor, cosmetic armor, offhand and worn backpacks. */
    public static final class Equipment extends Page {
        public Equipment() { super("equipment"); }

        @Override
        public void place(NexusScreen s) {
            s.row(NexusMenu.G_ARMOR, 0, x, y + 10);
            s.row(NexusMenu.G_COSMETIC, 0, x + 5 * 18, y + 10);
            s.row(NexusMenu.G_OFFHAND, 0, x, y + 41);
            NexusMenu.Group packs = s.getMenu().group(NexusMenu.G_PACK_EQUIP);
            if (packs != null) for (int i = 0; i < Math.min(6, packs.size()); i++) s.pos(packs.start() + i, x + 54 + i * 18, y + 41);
        }

        @Override
        public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
            Ui.label(g, t("nexus.armor"), x, y, 72, Ui.dim());
            if (s.getMenu().group(NexusMenu.G_COSMETIC) != null) Ui.label(g, t("nexus.cosmetic"), x + 90, y, 72, Ui.dim());
            Ui.label(g, t("nexus.offhand"), x, y + 31, 52, Ui.dim());
            if (s.getMenu().group(NexusMenu.G_PACK_EQUIP) != null) Ui.label(g, t("nexus.tab.backpacks"), x + 54, y + 31, 108, Ui.dim());
            Player p = s.getMenu().player;
            int ty = y + 64;
            stat(g, x, ty, "nexus.stat.armor", p.getArmorValue());
            stat(g, x + 84, ty, "nexus.stat.toughness", p.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
            stat(g, x, ty + 11, "nexus.stat.damage", p.getAttributeValue(Attributes.ATTACK_DAMAGE));
            stat(g, x + 84, ty + 11, "nexus.stat.speed", p.getAttributeValue(Attributes.ATTACK_SPEED));
        }

        private static void stat(GuiGraphics g, int x, int y, String key, double v) {
            String n = v == Math.rint(v) ? Integer.toString((int) v) : String.format(java.util.Locale.ROOT, "%.1f", v);
            int w = Minecraft.getInstance().font.width(n);
            Ui.label(g, t(key), x, y, 74 - w, Ui.dim());
            g.drawString(Minecraft.getInstance().font, n, x + 78 - w, y, Ui.text(), Ui.glass());
        }
    }

    /** All Curios slots: worn ones, the tools with their overlay switches, the cosmetic ones, then what the tools read. */
    public static final class Accessories extends Page {
        private static final int LABEL = 12;
        private PageBuilder readings = new PageBuilder();

        public Accessories() { super("accessories"); }

        private static int rows(NexusScreen s, String id) { NexusMenu.Group g = s.getMenu().group(id); return g == null ? 0 : (g.size() + 8) / 9; }
        private int tools(NexusScreen s) { return rows(s, NexusMenu.G_CURIOS) * 18; }
        private int cosmetic(NexusScreen s) { int t = rows(s, NexusMenu.G_TOOLS); return tools(s) + (t > 0 ? LABEL + t * 18 : 0); }
        private int text(NexusScreen s) { int c = rows(s, NexusMenu.G_CURIOS_COSMETIC); return cosmetic(s) + (c > 0 ? LABEL + c * 18 : 0) + 3; }

        @Override protected int contentHeight(NexusScreen s) { return text(s) + readings.height(); }

        @Override
        public void place(NexusScreen s) {
            collect();
            int top = y - scroll;
            s.grid(NexusMenu.G_CURIOS, 9, x, top, y, y + h);
            s.grid(NexusMenu.G_TOOLS, 9, x, top + tools(s) + LABEL, y, y + h);
            s.grid(NexusMenu.G_CURIOS_COSMETIC, 9, x, top + cosmetic(s) + LABEL, y, y + h);
        }

        @Override public void tick(NexusScreen s) { collect(); }

        private void collect() { readings = dev.convergence.nexus.client.tools.Readings.page(); }

        private boolean shown(int ly) { return ly >= y && ly < y + h - 8; }

        @Override
        public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
            int ly = y - scroll + cosmetic(s) + 2;
            if (rows(s, NexusMenu.G_CURIOS_COSMETIC) > 0 && shown(ly)) Ui.label(g, t("nexus.cosmetic"), x, ly, w, Ui.dim());
            ly = y - scroll + tools(s) + 2;
            if (rows(s, NexusMenu.G_TOOLS) > 0 && shown(ly)) {
                Ui.label(g, t("nexus.tab.tools"), x, ly, 60, Ui.dim());
                Component c = all();
                int cw = Minecraft.getInstance().font.width(c);
                boolean hover = Ui.in(mx, my, x + w - cw, ly - 1, cw, 10);
                g.drawString(Minecraft.getInstance().font, c, x + w - cw, ly, hover ? Ui.accent() : on() ? Ui.good() : Ui.bad(), Ui.glass());
                if (hover) tip.lines = java.util.List.of(t("nexus.overlays.all.tip"), t("nexus.overlays.key", dev.convergence.nexus.client.NexusClient.OVERLAYS.getTranslatedKeyMessage()));
            }
            g.enableScissor(x, y, x + w, y + h);
            readings.draw(g, x + 2, y - scroll + text(s), y, y + h, mx, my, tip);
            g.disableScissor();
        }

        private static boolean on() { return dev.convergence.nexus.client.ClientConfig.get(dev.convergence.nexus.client.ClientConfig.OVERLAYS); }
        private static Component all() { return t(on() ? "nexus.overlays.on" : "nexus.overlays.off"); }

        @Override
        public boolean click(NexusScreen s, double mx, double my, int button) {
            int ly = y - scroll + tools(s) + 2, cw = Minecraft.getInstance().font.width(all());
            if (button != 0 || rows(s, NexusMenu.G_TOOLS) == 0 || !shown(ly) || !Ui.in(mx, my, x + w - cw, ly - 1, cw, 10)) return false;
            dev.convergence.nexus.client.tools.ToolHud.toggleAll();
            Ui.click();
            return true;
        }
    }

    /** One equipped backpack. */
    public static final class Pack extends Page {
        public final int index;
        private final int number;

        private final NexusMenu menu;

        public Pack(NexusMenu menu, int index, int number) { super(NexusMenu.G_PACK + index); this.menu = menu; this.index = index; this.number = number; }

        @Override public String label() { return Integer.toString(number); }
        @Override public String view() { return id; }
        @Override public ItemStack stack() { 
            var worn = menu.slotsOf(NexusMenu.G_PACK_EQUIP); // Backpacked itself does not tell the client what is worn
            return index < worn.size() ? worn.get(index).getItem() : ItemStack.EMPTY;
        }
        @Override public Component title() { ItemStack s = stack(); return s.isEmpty() ? t("nexus.tab.backpacks") : s.getHoverName(); }

        @Override protected int contentHeight(NexusScreen s) {
            NexusMenu.Group g = s.getMenu().group(id);
            return g == null ? 0 : (g.size() + 8) / 9 * 18;
        }

        @Override public void place(NexusScreen s) { s.grid(id, 9, x, y - scroll, y, y + h); }

        @Override
        public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
            NexusMenu.Group gr = s.getMenu().group(id);
            if (gr == null) return;
            for (int i = gr.start(); i < gr.end(); i++) {
                Slot slot = s.getMenu().slots.get(i);
                if (slot.x < -1000 || slot.isActive()) continue;
                int sx = s.getGuiLeft() + slot.x, sy = s.getGuiTop() + slot.y;
                if (!Ui.in(mx, my, sx, sy, 16, 16)) continue;
                g.fill(sx, sy, sx + 16, sy + 16, 0x30FFFFFF);
                tip.lines = PackUi.unlockTip(slot);
            }
        }

        @Override
        public boolean click(NexusScreen s, double mx, double my, int button) {
            NexusMenu.Group gr = s.getMenu().group(id);
            if (gr == null || button != 0) return false;
            for (int i = gr.start(); i < gr.end(); i++) {
                Slot slot = s.getMenu().slots.get(i);
                if (slot.x < -1000 || slot.isActive() || !Ui.in(mx, my, s.getGuiLeft() + slot.x, s.getGuiTop() + slot.y, 16, 16)) continue;
                if (PackUi.unlock(slot)) Ui.click();
                return true;
            }
            return false;
        }
    }

}
