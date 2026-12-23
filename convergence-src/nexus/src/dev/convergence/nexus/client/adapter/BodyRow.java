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
    /** x, y, width, height of each part with its outline, then u, v, width, height on the player's skin.
        The figure is a mirror image: right is drawn on the right, as on the mod's own screen. */
    private static final int[][] AREA = new int[BodyPartEnum.values().length][];
    static {
        AREA[BodyPartEnum.HEAD.ordinal()] = new int[]{20, 0, 18, 18, 8, 8, 8, 8};
        AREA[BodyPartEnum.CHEST.ordinal()] = new int[]{20, 19, 18, 26, 20, 20, 8, 12};
        AREA[BodyPartEnum.LEFT_ARM.ordinal()] = new int[]{9, 19, 10, 26, 36, 52, 4, 12};
        AREA[BodyPartEnum.RIGHT_ARM.ordinal()] = new int[]{39, 19, 10, 26, 44, 20, 4, 12};
        AREA[BodyPartEnum.LEFT_LEG.ordinal()] = new int[]{18, 46, 10, 18, 20, 52, 4, 8};
        AREA[BodyPartEnum.RIGHT_LEG.ordinal()] = new int[]{30, 46, 10, 18, 4, 20, 4, 8};
        AREA[BodyPartEnum.LEFT_FOOT.ordinal()] = new int[]{18, 65, 10, 10, 20, 60, 4, 4};
        AREA[BodyPartEnum.RIGHT_FOOT.ordinal()] = new int[]{30, 65, 10, 10, 4, 28, 4, 4};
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

    @Override public int height() { return 82; }

    @Override
    public void draw(GuiGraphics g, Font f, int x, int y, int mx, int my, PageBuilder.Tip tip) {
        for (BodyPartEnum b : BodyPartEnum.values()) {
            int[] a = AREA[b.ordinal()];
            int ax = x + a[0], ay = y + 2 + a[1];
            float ratio = BodyDamageUtil.getHealthRatio(p, b), max = BodyDamageUtil.getMaxHealth(p, b), soon = BodyDamageUtil.getTotalRemainingHealing(p, b);
            boolean hover = Ui.in(mx, my, ax, ay, a[2], a[3]), on = parts.contains(b);
            g.fill(ax, ay, ax + a[2], ay + a[3], hover || on ? Ui.accent() : color(ratio));
            var skin = p.getSkin();
            int aw = a[6] == 4 && a[7] == 12 && skin.model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM ? 3 : a[6];
            int in = a[3] - 2, x0 = ax + 1, y0 = ay + 1, x1 = ax + a[2] - 1;
            g.blit(skin.texture(), x0, y0, a[2] - 2, in, a[4] + aw, a[5], -aw, a[7], 64, 64);
            if (b == BodyPartEnum.HEAD) {
                com.mojang.blaze3d.systems.RenderSystem.enableBlend();
                g.blit(skin.texture(), x0, y0, a[2] - 2, in, 48f, 8f, -8, 8, 64, 64); // hat layer
            }
            if (ratio < 0.995f) {
                int now = Math.round(in * Math.clamp(ratio, 0f, 1f)), later = Math.round(in * Math.clamp(ratio + (max > 0 ? soon / max : 0), 0f, 1f));
                g.fill(x0, y0, x1, y0 + in, color(ratio) & 0x66FFFFFF);
                g.fill(x0, y0, x1, y0 + in - now, 0xB0140808); // what is missing, from the top
                if (later > now) g.fill(x0, y0 + in - later, x1, y0 + in - now, 0x908FCB84);
            }
            if (!hover) continue;
            List<Component> l = new ArrayList<>(List.of(name(b), Component.literal(CoreAdapters.Attributes.num(ratio * max) + " / " + CoreAdapters.Attributes.num(max)).withStyle(ChatFormatting.GRAY)));
            if (soon > 0.05f) l.add(Kit.t("body.healing", CoreAdapters.Attributes.num(soon)).withStyle(ChatFormatting.GREEN));
            if (ratio < 1f && use != null && use.charges > 0) l.add(Kit.t(on ? "body.unpick" : "body.pick").withStyle(ChatFormatting.DARK_GRAY));
            tip.lines = l;
        }
        int ix = x + ITEMS_X;
        int iw = PageBuilder.WIDTH - ITEMS_X;
        List<BodyPartEnum> hurt = new ArrayList<>();
        for (BodyPartEnum b : BodyPartEnum.values()) if (SurvivalModule.hurt(p, b)) hurt.add(b);
        hurt.sort(java.util.Comparator.comparingDouble(b -> BodyDamageUtil.getHealthRatio(p, b)));
        Component state = hurt.isEmpty() ? Kit.t("body.fine") : hurt.size() == 1 ? Kit.t("body.injury") : Kit.t("body.injuries", hurt.size());
        Ui.label(g, state, ix, y + 1, iw, hurt.isEmpty() ? Ui.good() : Ui.bad());
        if (heals.isEmpty()) {
            int ly = y + 14;
            for (int i = 0; i < Math.min(4, hurt.size()); i++, ly += 10) {
                float r = BodyDamageUtil.getHealthRatio(p, hurt.get(i));
                String n = Math.round(r * 100) + "%";
                Ui.label(g, name(hurt.get(i)), ix, ly, iw - f.width(n) - 4, Ui.dim());
                g.drawString(f, n, ix + iw - f.width(n), ly, Ui.text(), Ui.glass());
            }
            var hint = f.split(Kit.t(hurt.isEmpty() ? "body.no_items" : "body.need_items"), iw);
            ly = Math.max(ly + 2, y + 78 - hint.size() * 10);
            for (int i = 0; i < hint.size() && ly + 8 <= y + 82; i++, ly += 10) g.drawString(f, hint.get(i), ix, ly, Ui.dim(), Ui.glass());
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
