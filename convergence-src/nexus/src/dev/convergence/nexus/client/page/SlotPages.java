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

    /** The locked slot of a backpack group under the mouse, or null. */
    private static Slot lockedAt(NexusScreen s, String group, double mx, double my) {
        for (Slot slot : s.getMenu().slotsOf(group))
            if (slot.x > -1000 && !slot.isActive() && Ui.in(mx, my, s.getGuiLeft() + slot.x, s.getGuiTop() + slot.y, 16, 16)) return slot;
        return null;
    }

    private static void drawLocked(NexusScreen s, GuiGraphics g, String group, int mx, int my, PageBuilder.Tip tip) {
        Slot slot = lockedAt(s, group, mx, my);
        if (slot == null) return;
        int sx = s.getGuiLeft() + slot.x, sy = s.getGuiTop() + slot.y;
        g.fill(sx, sy, sx + 16, sy + 16, 0x30FFFFFF);
        tip.lines = PackUi.unlockTip(slot);
    }

    private static boolean clickLocked(NexusScreen s, String group, double mx, double my, int button) {
        Slot slot = button == 0 ? lockedAt(s, group, mx, my) : null;
        if (slot == null) return false;
        if (PackUi.unlock(slot)) Ui.click();
        return true;
    }

    /** Armor, cosmetic armor, offhand and worn backpacks. */
    public static final class Equipment extends Page {
        public Equipment() { super("equipment"); }

        /** A small window or a large GUI scale leaves four rows: everything moves up a little. */
        private boolean tight() { return h < 84; }
        private int second() { return y + (tight() ? 37 : 41); }
        private int belt() { return second() + 30 - scroll; }
        private static boolean hasBelt(NexusScreen s) { return !s.getMenu().slotsOf(NexusMenu.G_BELT).isEmpty(); }
        private boolean shown(int ly, int height) { return ly >= y && ly + height <= y + h; }
        private void label(GuiGraphics g, String key, int lx, int ly, int width) { if (shown(ly - scroll, 8)) Ui.label(g, t(key), lx, ly - scroll, width, Ui.dim()); }

        /** Only a page of four rows is too low for the tools and has to scroll. */
        @Override protected int contentHeight(NexusScreen s) { return hasBelt(s) ? second() - y + 48 : 0; }

        @Override
        public void place(NexusScreen s) {
            int top = y - scroll, below = y + h;
            s.grid(NexusMenu.G_ARMOR, 4, x, top + 10, y, below);
            s.grid(NexusMenu.G_COSMETIC, 4, x + 5 * 18, top + 10, y, below);
            s.grid(NexusMenu.G_OFFHAND, 1, x, second() - scroll, y, below);
            s.grid(NexusMenu.G_BELT, 6, x, belt(), y, below);
            NexusMenu.Group packs = s.getMenu().group(NexusMenu.G_PACK_EQUIP);
            if (packs != null && shown(second() - scroll, 18)) for (int i = 0; i < Math.min(6, packs.size()); i++) s.pos(packs.start() + i, x + 54 + i * 18, second() - scroll);
        }

        @Override
        public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
            label(g, "nexus.armor", x, y, 72);
            if (s.getMenu().group(NexusMenu.G_COSMETIC) != null) label(g, "nexus.cosmetic", x + 90, y, 72);
            label(g, "nexus.offhand", x, second() - 10, 52);
            if (s.getMenu().group(NexusMenu.G_PACK_EQUIP) != null) label(g, "nexus.tab.backpacks", x + 54, second() - 10, 108);
            drawLocked(s, g, NexusMenu.G_PACK_EQUIP, mx, my, tip);
            Player p = s.getMenu().player;
            if (hasBelt(s)) { // the tools take most of the width, so the numbers stand beside them and the rest is in the tooltip
                label(g, "nexus.belt", x, second() + 20, 108);
                int sx = x + 114, sy = second() + 20 - scroll;
                if (shown(sy, 8)) stat(g, sx, sy, 48, "nexus.stat.armor", p.getArmorValue());
                if (shown(sy + 10, 8)) stat(g, sx, sy + 10, 48, "nexus.stat.damage", p.getAttributeValue(Attributes.ATTACK_DAMAGE));
                if (shown(sy + 20, 8)) stat(g, sx, sy + 20, 48, "nexus.stat.speed.short", p.getAttributeValue(Attributes.ATTACK_SPEED));
                if (Ui.in(mx, my, sx, Math.max(y, sy), 48, Math.min(28, y + h - sy))) tip.lines = List.of(
                        line("nexus.stat.armor", p.getArmorValue()), line("nexus.stat.toughness", p.getAttributeValue(Attributes.ARMOR_TOUGHNESS)),
                        line("nexus.stat.damage", p.getAttributeValue(Attributes.ATTACK_DAMAGE)), line("nexus.stat.speed", p.getAttributeValue(Attributes.ATTACK_SPEED)));
                return;
            }
            int ty = second() + (tight() ? 18 : 23), step = tight() ? 9 : 11;
            stat(g, x, ty, "nexus.stat.armor", p.getArmorValue());
            stat(g, x + 84, ty, "nexus.stat.toughness", p.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
            stat(g, x, ty + step, "nexus.stat.damage", p.getAttributeValue(Attributes.ATTACK_DAMAGE));
            stat(g, x + 84, ty + step, "nexus.stat.speed", p.getAttributeValue(Attributes.ATTACK_SPEED));
        }

        @Override public boolean click(NexusScreen s, double mx, double my, int button) { return clickLocked(s, NexusMenu.G_PACK_EQUIP, mx, my, button); }

        private static String number(double v) { return v == Math.rint(v) ? Integer.toString((int) v) : String.format(java.util.Locale.ROOT, "%.1f", v); }
        private static Component line(String key, double v) { return t(key).copy().append(": " + number(v)); }
        private static void stat(GuiGraphics g, int x, int y, String key, double v) { stat(g, x, y, 78, key, v); }

        private static void stat(GuiGraphics g, int x, int y, int width, String key, double v) {
            String n = number(v);
            int w = Minecraft.getInstance().font.width(n);
            Ui.label(g, t(key), x, y, width - 4 - w, Ui.dim());
            g.drawString(Minecraft.getInstance().font, n, x + width - w, y, Ui.text(), Ui.glass());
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

    /** One slot for every mod's guide book, with its name beside it. A click on the name reads the book without taking it out. */
    public static final class Books extends Page {
        private static final int COL = 82;
        /** Books of the installed mods, in the order of their slots. */
        private final List<ItemStack> samples = dev.convergence.nexus.Books.ALL.stream().filter(dev.convergence.nexus.Books.Book::exists).map(dev.convergence.nexus.Books.Book::sample).toList();

        public Books() { super("books"); }

        private static List<Slot> slots(NexusScreen s) { return s.getMenu().slotsOf(NexusMenu.G_BOOKS); }
        private int sx(int i) { return x + i % 2 * COL; }
        private int sy(int i) { return y - scroll + i / 2 * 18; }
        private boolean shown(int i) { return sy(i) >= y && sy(i) + 18 <= y + h; }

        @Override protected int contentHeight(NexusScreen s) { return (slots(s).size() + 1) / 2 * 18; }

        @Override
        public void place(NexusScreen s) {
            var g = s.getMenu().group(NexusMenu.G_BOOKS);
            if (g != null) for (int i = 0; i < g.size(); i++) if (shown(i)) s.pos(g.start() + i, sx(i), sy(i));
        }

        @Override
        public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
            List<Slot> l = slots(s);
            for (int i = 0; i < l.size(); i++) {
                if (!shown(i)) continue;
                ItemStack in = l.get(i).getItem(), sample = i < samples.size() ? samples.get(i) : ItemStack.EMPTY;
                boolean hover = over(i, mx, my);
                if (in.isEmpty()) {
                    g.renderItem(sample, sx(i) + 1, sy(i) + 1);
                    g.pose().pushPose();
                    g.pose().translate(0, 0, 200);
                    g.fill(sx(i) + 1, sy(i) + 1, sx(i) + 17, sy(i) + 17, Ui.dark() ? 0xB0202022 : 0xB08B8B8B);
                    g.pose().popPose();
                }
                Ui.label(g, (in.isEmpty() ? sample : in).getHoverName(), sx(i) + 21, sy(i) + 5, COL - 24, in.isEmpty() ? Ui.dim() : hover ? Ui.accent() : Ui.text());
                if (hover) tip.lines = List.of((in.isEmpty() ? sample : in).getHoverName(), from(i), t(in.isEmpty() ? "nexus.books.empty" : "nexus.books.read").copy().withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }

        /** The mod the book is about; two of them are only called "Guide Book" and "Tattered Tome". */
        private Component from(int i) {
            var b = dev.convergence.nexus.Books.ALL.stream().filter(dev.convergence.nexus.Books.Book::exists).skip(i).findFirst().orElse(null);
            String mod = b == null ? "" : b.value() == null ? b.item().getNamespace() : net.minecraft.resources.ResourceLocation.parse(b.value()).getNamespace();
            return Component.literal(net.neoforged.fml.ModList.get().getModContainerById(mod.replace('-', '_')).map(c -> c.getModInfo().getDisplayName()).orElse(mod)).withStyle(net.minecraft.ChatFormatting.BLUE);
        }

        private boolean over(int i, double mx, double my) { return shown(i) && Ui.in(mx, my, sx(i) + 19, sy(i), COL - 20, 18); }

        @Override
        public boolean click(NexusScreen s, double mx, double my, int button) {
            List<Slot> l = slots(s);
            for (int i = 0; i < l.size(); i++) {
                boolean name = button == 0 && over(i, mx, my), slot = button == 1 && shown(i) && Ui.in(mx, my, sx(i), sy(i), 18, 18);
                if (!name && !slot || !l.get(i).hasItem() || !s.getMenu().getCarried().isEmpty()) continue;
                Ui.click();
                dev.convergence.nexus.client.NexusClient.read(s.getMenu().containerId, i, l.get(i).getItem());
                return true;
            }
            return false;
        }
    }

    /** The animal whose inventory was opened: what it wears, how it does, and its bags. */
    public static final class Mount extends Page {
        private static final int BOX = 58, PER_ROW = 5;
        private final NexusMenu menu;

        public Mount(NexusMenu menu) { super(NexusMenu.G_MOUNT); this.menu = menu; }

        public net.minecraft.world.entity.Entity animal() { var l = Minecraft.getInstance().level; return l == null ? null : l.getEntity(menu.mount); }
        private int bags() { return menu.slotsOf(NexusMenu.G_MOUNT).size() - menu.mountGear; }
        private int gearH() { return (menu.mountGear + PER_ROW - 1) / PER_ROW * 18; }
        /** Height of everything above the bags. Without bags the picture gets the whole page. */
        private int head() {
            int info = dev.convergence.nexus.compat.HorseCompat.bond(animal()) >= 0 ? 44 : 34;
            return bags() == 0 ? Math.max(h, info + gearH()) : Math.max(54, info + gearH());
        }

        @Override public String view() { return id; }
        @Override public Component title() { var e = animal(); return e == null ? t("nexus.tab.mount") : e.getDisplayName(); }
        @Override protected int contentHeight(NexusScreen s) { return head() + (bags() + 8) / 9 * 18; }

        @Override
        public void place(NexusScreen s) {
            NexusMenu.Group g = menu.group(id);
            if (g == null) return;
            for (int i = 0; i < g.size(); i++) {
                int n = i - menu.mountGear;
                int sx = n < 0 ? x + BOX + 6 + i % PER_ROW * 18 : x + n % 9 * 18;
                int sy = y - scroll + (n < 0 ? 10 + i / PER_ROW * 18 : head() + n / 9 * 18);
                if (sy >= y && sy + 18 <= y + h) s.pos(g.start() + i, sx, sy);
            }
        }

        @Override
        public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
            int top = y - scroll, tx = x + BOX + 6, tw = w - BOX - 6;
            var e = animal();
            g.enableScissor(x, y, x + w, y + h);
            Ui.label(g, title(), x, top, w, Ui.text());
            if (e instanceof net.minecraft.world.entity.LivingEntity a) {
                int boxH = head() - 14;
                g.fill(x, top + 10, x + BOX, top + 10 + boxH, 0x50000000);
                int size = (int) Math.max(4, Math.min(BOX * 0.5f / a.getBbWidth(), boxH * 0.72f / a.getBbHeight()));
                net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(g, x, top + 10, x + BOX, top + 10 + boxH, size, 0.0625f, mx, my, a);
                int ty = top + 13 + gearH();
                stat(g, tx, ty, tw, "nexus.mount.health", number(a.getHealth()) + " / " + number(a.getMaxHealth()));
                String speed = a.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ? number(a.getAttributeValue(Attributes.MOVEMENT_SPEED) * 43.17) : "";
                if (a instanceof net.minecraft.world.entity.animal.horse.AbstractHorse) {
                    double j = a.getAttributeValue(Attributes.JUMP_STRENGTH);
                    String jump = number(Math.max(0, -0.1817584952 * j * j * j + 3.689713992 * j * j + 2.128599134 * j - 0.343930367));
                    stat(g, tx, ty + 10, tw / 2 - 3, "nexus.mount.speed", speed);
                    stat(g, tx + tw / 2 + 3, ty + 10, tw / 2 - 3, "nexus.mount.jump", jump);
                    if (Ui.in(mx, my, tx + tw / 2 + 3, ty + 9, tw / 2 - 3, 10)) tip.lines = List.of(t("nexus.mount.jump.tip", jump));
                    int bond = dev.convergence.nexus.compat.HorseCompat.bond(a);
                    if (bond >= 0) stat(g, tx, ty + 20, tw / 2 - 3, "nexus.mount.bond", Integer.toString(bond));
                } else if (!speed.isEmpty()) stat(g, tx, ty + 10, tw / 2 - 3, "nexus.mount.speed", speed);
                if (!speed.isEmpty() && Ui.in(mx, my, tx, ty + 9, tw / 2 - 3, 10)) tip.lines = List.of(t("nexus.mount.speed.tip", speed));
            }
            g.disableScissor();
            NexusMenu.Group gr = menu.group(id);
            if (gr == null) return;
            for (int i = gr.start(); i < gr.start() + menu.mountGear; i++) {
                Slot slot = menu.slots.get(i);
                if (slot.x < -1000 || slot.hasItem() || !(slot instanceof dev.convergence.nexus.module.MountModule.Shown m) || m.hint.isEmpty()) continue;
                int sx = s.getGuiLeft() + slot.x, sy = s.getGuiTop() + slot.y;
                g.renderItem(m.hint, sx, sy);
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.fill(sx, sy, sx + 16, sy + 16, Ui.dark() ? 0xB0202022 : 0xB08B8B8B);
                g.pose().popPose();
            }
        }

        private static String number(double v) { return v >= 100 || v == Math.rint(v) ? Long.toString(Math.round(v)) : String.format(java.util.Locale.ROOT, "%.1f", v); }

        private static void stat(GuiGraphics g, int x, int y, int w, String key, String n) {
            int nw = Minecraft.getInstance().font.width(n);
            Ui.label(g, t(key), x, y, w - nw - 3, Ui.dim());
            g.drawString(Minecraft.getInstance().font, n, x + w - nw, y, Ui.text(), Ui.glass());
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
            drawLocked(s, g, id, mx, my, tip);
        }

        @Override
        public boolean click(NexusScreen s, double mx, double my, int button) {
            return clickLocked(s, id, mx, my, button);
        }
    }

    /** The chest, barrel, crate or other storage that was opened. */
    public static final class Store extends Page {
        public static final int HEAD = 11;
        private final NexusMenu menu;

        public Store(NexusMenu menu) { super(NexusMenu.G_STORE); this.menu = menu; }

        public static int rows(NexusMenu menu) { return (menu.slotsOf(NexusMenu.G_STORE).size() + menu.storeCols - 1) / menu.storeCols; }

        @Override public String view() { return id; }
        @Override public String icon() { return "storage"; }
        @Override public Component title() { return dev.convergence.nexus.client.NexusClient.storageTitle(); }
        @Override protected int contentHeight(NexusScreen s) { return HEAD + rows(menu) * 18; }
        @Override public void place(NexusScreen s) { s.grid(id, menu.storeCols, x + (w - menu.storeCols * 18) / 2, y + HEAD - scroll, y + HEAD, y + h); }
        @Override public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) { Ui.label(g, title(), x, y, w, Ui.text()); }
    }
}
