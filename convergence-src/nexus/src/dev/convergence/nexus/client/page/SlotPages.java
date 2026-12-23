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

    /** All Curios slots: worn ones first, then the cosmetic ones. */
    public static final class Accessories extends Page {
        public Accessories() { super("accessories"); }

        private int worn(NexusScreen s) { return rows(s.getMenu().group(NexusMenu.G_CURIOS)); }
        private int cosmetic(NexusScreen s) { return rows(s.getMenu().group(NexusMenu.G_CURIOS_COSMETIC)); }
        private static int rows(NexusMenu.Group g) { return g == null ? 0 : (g.size() + 8) / 9; }

        @Override protected int contentHeight(NexusScreen s) {
            int c = cosmetic(s);
            return worn(s) * 18 + (c > 0 ? 12 + c * 18 : 0);
        }

        @Override
        public void place(NexusScreen s) {
            s.grid(NexusMenu.G_CURIOS, 9, x, y - scroll, y, y + h);
            s.grid(NexusMenu.G_CURIOS_COSMETIC, 9, x, y - scroll + worn(s) * 18 + 12, y, y + h);
        }

        @Override
        public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
            int ly = y - scroll + worn(s) * 18 + 2;
            if (cosmetic(s) > 0 && ly >= y && ly < y + h - 8) Ui.label(g, t("nexus.cosmetic"), x, ly, w, Ui.dim());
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
