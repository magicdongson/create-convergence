package dev.convergence.nexus.client.adapter;

import dev.convergence.nexus.Locks;
import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.module.SurvivalModule;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum;

/** A figure with one clickable area per body part, the healing items the player carries, and the button that uses one. */
final class BodyRow implements PageBuilder.Row {
    /** x, y, width, height of each part. Right is drawn on the right, as on the mod's own screen. */
    private static final int[][] AREA = new int[BodyPartEnum.values().length][];
    static {
        AREA[BodyPartEnum.HEAD.ordinal()] = new int[]{21, 0, 16, 16};
        AREA[BodyPartEnum.CHEST.ordinal()] = new int[]{19, 17, 20, 26};
        AREA[BodyPartEnum.LEFT_ARM.ordinal()] = new int[]{8, 17, 10, 26};
        AREA[BodyPartEnum.RIGHT_ARM.ordinal()] = new int[]{40, 17, 10, 26};
        AREA[BodyPartEnum.LEFT_LEG.ordinal()] = new int[]{18, 44, 10, 24};
        AREA[BodyPartEnum.RIGHT_LEG.ordinal()] = new int[]{30, 44, 10, 24};
        AREA[BodyPartEnum.LEFT_FOOT.ordinal()] = new int[]{16, 69, 12, 9};
        AREA[BodyPartEnum.RIGHT_FOOT.ordinal()] = new int[]{30, 69, 12, 9};
    }
    private static final int ITEMS_X = 66, COLS = 4;

    /** Choices survive the regular rebuild of the page. */
    private static Item chosen;
    private static final Set<BodyPartEnum> parts = EnumSet.noneOf(BodyPartEnum.class);

    private record Heal(ItemStack stack, int slot, int count, int charges, float value, int time) {}

    private final LocalPlayer p;
    private final NexusScreen screen;
    private final List<Heal> heals = new ArrayList<>();
    private final Heal use;

    BodyRow(LocalPlayer p, NexusScreen screen) {
        this.p = p;
        this.screen = screen;
        for (int i = 0; i < 41; i++) {
            if (i > 35 && i < 40 || Locks.locked(p, i)) continue;
            ItemStack s = p.getInventory().getItem(i);
            var h = SurvivalModule.healing(s);
            if (h == null) continue;
            int at = -1;
            for (int k = 0; k < heals.size(); k++) if (heals.get(k).stack.is(s.getItem())) at = k;
            if (at < 0) heals.add(new Heal(s, i, s.getCount(), h.healingCharges, h.healingValue, h.healingTime));
            else { Heal o = heals.get(at); heals.set(at, new Heal(o.stack, o.slot, o.count + s.getCount(), o.charges, o.value, o.time)); }
        }
        Heal u = null;
        for (Heal h : heals) if (h.stack.is(chosen == null ? h.stack.getItem() : chosen)) { u = h; break; }
        if (u == null) chosen = null;
        use = u;
        parts.removeIf(b -> !SurvivalModule.hurt(p, b));
        if (use == null || use.charges <= 0) parts.clear();
        while (use != null && parts.size() > use.charges) parts.remove(parts.iterator().next());
    }

    private static int color(float f) { return f > 0.66f ? 0xFF7FA36A : f > 0.33f ? 0xFFD79244 : f > 0f ? 0xFFC7472F : 0xFF5A2A24; }
    private static Component name(BodyPartEnum b) { return Kit.t("body." + b.name().toLowerCase(java.util.Locale.ROOT)); }

    private boolean ready() {
        if (use == null || p.getCooldowns().isOnCooldown(use.stack.getItem())) return false;
        if (use.charges > 0) return !parts.isEmpty();
        for (BodyPartEnum b : BodyPartEnum.values()) if (SurvivalModule.hurt(p, b)) return true;
        return p.getHealth() < p.getMaxHealth();
    }

    @Override public int height() { return 84; }

    @Override
    public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, PageBuilder.Tip tip) {
        for (BodyPartEnum b : BodyPartEnum.values()) {
            int[] a = AREA[b.ordinal()];
            int ax = x + a[0], ay = y + 2 + a[1];
            float ratio = BodyDamageUtil.getHealthRatio(p, b), max = BodyDamageUtil.getMaxHealth(p, b), soon = BodyDamageUtil.getTotalRemainingHealing(p, b);
            boolean hover = Ui.in(mx, my, ax, ay, a[2], a[3]), on = parts.contains(b);
            g.fill(ax, ay, ax + a[2], ay + a[3], hover || on ? Ui.accent() : 0xFF08080A);
            g.fill(ax + 1, ay + 1, ax + a[2] - 1, ay + a[3] - 1, 0xFF2A2826);
            int in = a[3] - 2, now = Math.round(in * Math.clamp(ratio, 0f, 1f)), later = Math.round(in * Math.clamp(ratio + (max > 0 ? soon / max : 0), 0f, 1f));
            g.fill(ax + 1, ay + 1 + in - later, ax + a[2] - 1, ay + 1 + in, color(ratio) & 0x70FFFFFF);
            g.fill(ax + 1, ay + 1 + in - now, ax + a[2] - 1, ay + 1 + in, color(ratio));
            if (!hover) continue;
            List<Component> l = new ArrayList<>(List.of(name(b), Component.literal(CoreAdapters.Attributes.num(ratio * max) + " / " + CoreAdapters.Attributes.num(max)).withStyle(ChatFormatting.GRAY)));
            if (soon > 0.05f) l.add(Kit.t("body.healing", CoreAdapters.Attributes.num(soon)).withStyle(ChatFormatting.GREEN));
            if (ratio < 1f && use != null && use.charges > 0) l.add(Kit.t(on ? "body.unpick" : "body.pick").withStyle(ChatFormatting.DARK_GRAY));
            tip.lines = l;
        }
        int ix = x + ITEMS_X;
        Ui.label(g, Kit.t("body.items"), ix, y + 1, PageBuilder.WIDTH - ITEMS_X, Ui.dim());
        if (heals.isEmpty()) {
            g.drawWordWrap(f, Kit.t("body.no_items"), ix, y + 14, PageBuilder.WIDTH - ITEMS_X, Ui.dim());
            return;
        }
        for (int i = 0; i < Math.min(heals.size(), 8); i++) {
            Heal h = heals.get(i);
            int cx = ix + i % COLS * 21, cy = y + 12 + i / COLS * 20;
            Ui.slot(g, cx, cy);
            if (h == use) g.renderOutline(cx, cy, 18, 18, Ui.accent());
            g.renderItem(h.stack, cx + 1, cy + 1);
            if (h.count > 1) Ui.corner(g, Ui.shortCount(h.count), cx + 17, cy + 17, 0xFFFFFFFF);
            if (Ui.in(mx, my, cx, cy, 18, 18)) {
                tip.item = h.stack;
                tip.lines = List.of(h.charges > 0 ? Kit.t("body.charges", h.charges).withStyle(ChatFormatting.GOLD) : Kit.t("body.whole").withStyle(ChatFormatting.GOLD));
            }
        }
        boolean ok = ready(), hover = Ui.in(mx, my, ix, y + 60, PageBuilder.WIDTH - ITEMS_X, 18);
        Component label = use.charges > 0 ? Kit.t("body.treat_n", parts.size(), use.charges) : Kit.t("body.treat");
        Ui.button(g, ix, y + 60, PageBuilder.WIDTH - ITEMS_X, 18, false, ok && hover);
        int w = PageBuilder.WIDTH - ITEMS_X, tw = Math.min(f.width(label), w - 8);
        Ui.label(g, label, ix + (w - tw) / 2, y + 65, w - 8, ok ? Ui.text() : Ui.dim() & 0x90FFFFFF);
        if (hover && !ok) tip.lines = List.of(Kit.t(use.charges > 0 ? "body.pick_first" : "body.healthy"));
    }

    @Override
    public boolean click(int x, int y, double mx, double my, int button) {
        if (button != 0) return false;
        for (BodyPartEnum b : BodyPartEnum.values()) {
            int[] a = AREA[b.ordinal()];
            if (!Ui.in(mx, my, x + a[0], y + 2 + a[1], a[2], a[3])) continue;
            if (use == null || use.charges <= 0 || !SurvivalModule.hurt(p, b)) return true;
            if (!parts.remove(b)) {
                if (parts.size() >= use.charges) parts.remove(parts.iterator().next());
                parts.add(b);
            }
            Ui.click();
            return true;
        }
        int ix = x + ITEMS_X;
        for (int i = 0; i < Math.min(heals.size(), 8); i++) {
            if (!Ui.in(mx, my, ix + i % COLS * 21, y + 12 + i / COLS * 20, 18, 18)) continue;
            chosen = heals.get(i).stack.getItem();
            Ui.click();
            return true;
        }
        if (!Ui.in(mx, my, ix, y + 60, PageBuilder.WIDTH - ITEMS_X, 18) || !ready()) return false;
        CompoundTag d = new CompoundTag();
        d.putInt("slot", use.slot);
        d.putIntArray("parts", parts.stream().map(Enum::ordinal).toList());
        PacketDistributor.sendToServer(new Net.Data(screen.getMenu().containerId, "body_heal", NexusMenu.G_MAIN, d));
        parts.clear();
        Ui.click();
        return true;
    }
}
