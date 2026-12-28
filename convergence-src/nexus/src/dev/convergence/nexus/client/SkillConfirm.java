package dev.convergence.nexus.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tyzsskills.Settings;
import com.tyzsskills.api.Enums.SkillAction;
import com.tyzsskills.api.Enums.SkillType;
import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.records.Modifier;
import com.tyzsskills.api.records.ValueSet;
import com.tyzsskills.api.tools.FormatTools;
import com.tyzsskills.impl.client.Styles;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.impl.server.skills.SkillRules;
import com.tyzsskills.integration.ui.renderers.UIBackgroundRenderer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Asks before a skill of Tyz's Skills is bought or refunded. It lies on top of the screen that asked, which stays open. One
 * confirmation sends one request, and only for what the window showed: if the level or the points changed meanwhile, it shows the new numbers first.
 */
public final class SkillConfirm extends Screen {
    private static final int W = 196, BW = 84, BH = 18;
    /** The second click of a double click must not confirm. */
    private static final long WAIT = 350;
    private static boolean passing;

    /** What would happen: levels, points, and what was paid for the levels that are given back. */
    private record Deal(int from, int to, int before, int after, int paid) {}

    private final ISkill skill;
    private final SkillAction action;
    private final boolean buy, here;
    private long shown; // the first frame: clicks that piled up while the game hung do not count
    private Deal deal;
    private List<Component> stats = List.of();
    private int x, y, h;
    private boolean done;

    private SkillConfirm(ISkill skill, SkillAction action, Deal deal, boolean here) {
        super(Component.translatable(buys(action) ? "nexus.skills.confirm.buy" : "nexus.skills.confirm.refund"));
        this.skill = skill;
        this.action = action;
        this.buy = buys(action);
        this.here = here;
        this.deal = deal;
    }

    private static boolean buys(SkillAction a) { return a == SkillAction.PURCHASE || a == SkillAction.BULK_PURCHASE; }

    /** @return true if the player is asked first, so nothing may be sent now */
    public static boolean asks(ISkill skill, SkillAction a) {
        boolean spends = buys(a) || a == SkillAction.REFUND || a == SkillAction.BULK_REFUND;
        if (passing || !spends || !ClientConfig.get(ClientConfig.CONFIRM_SKILLS)) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof SkillConfirm) return true;
        Deal d = deal(skill, a);
        if (d == null || mc.screen == null) return false; // not possible: the mod says no by itself
        mc.pushGuiLayer(new SkillConfirm(skill, a, d, mc.screen instanceof NexusScreen));
        return true;
    }

    private static Deal deal(ISkill skill, SkillAction a) {
        ClientCache c = ClientCache.get();
        String id = skill.getId();
        int lvl = c.SKILLS.getSkillLevel(id), sp = c.METADATA.getSp();
        var sc = c.SKILLS.getSkillContext(id);
        var pc = c.getPlayerContext();
        boolean buying = Settings.Server.PURCHASE_SYSTEM.get(), refunding = Settings.Server.REFUND_SYSTEM.get();
        float rate = Settings.Server.REFUND_PERCENTAGE.get();
        switch (a) {
            case PURCHASE -> {
                if (!SkillRules.canBuy(sc, pc, buying)) return null;
                return new Deal(lvl, lvl + 1, sp, sp - skill.getPrices().get(lvl), 0);
            }
            case BULK_PURCHASE -> {
                var r = SkillRules.checkBulkBuy(sc, pc, buying);
                return r.levelToAdd() < 1 ? null : new Deal(lvl, lvl + r.levelToAdd(), sp, sp - r.spToWithdraw(), 0);
            }
            case REFUND -> {
                if (!SkillRules.canRefund(sc, pc, refunding)) return null;
                int price = skill.getPrices().get(lvl - 1);
                return new Deal(lvl, lvl - 1, sp, sp + (price > 0 ? Math.round(price * (rate / 100f)) : 0), price);
            }
            case BULK_REFUND -> {
                var r = SkillRules.checkBulkRefund(sc, pc, rate, refunding);
                if (r.levelToRemove() < 1) return null;
                int paid = 0;
                for (int i = lvl - r.levelToRemove(); i < lvl; i++) if (i < skill.getPrices().size()) paid += skill.getPrices().get(i);
                return new Deal(lvl, lvl - r.levelToRemove(), sp, sp + r.spToRefund(), paid);
            }
            default -> { return null; }
        }
    }

    @Override
    protected void init() {
        List<Component> l = new ArrayList<>();
        if (skill.getType() == SkillType.IMMUTABLE) for (ValueSet v : skill.getValues().values()) stat(l, v.getValue(deal.from), v.getValue(deal.to), v.unit());
        else for (Modifier m : skill.getModifiers()) stat(l, m.getValue(deal.from), m.getValue(deal.to), m.unit());
        stats = l;
        h = 116 + 11 * stats.size() + (loses() ? 11 : 0);
        x = (width - W) / 2;
        y = (height - h) / 2;
    }

    private boolean loses() { return !buy && deal.after - deal.before < deal.paid; }

    private static void stat(List<Component> l, float a, float b, String unit) {
        if (a == b || l.size() >= 5) return;
        l.add(change(FormatTools.defaultFloat(a), FormatTools.defaultFloat(b), b > a).append(" ").append(Component.translatable(unit)));
    }

    /** "3 → 5 ▲", green when it goes up and red when it goes down. */
    private static MutableComponent change(String a, String b, boolean up) {
        return Component.empty().append(Component.literal(a).withStyle(ChatFormatting.GRAY)).append(Component.literal(" \u2192 ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(b + (up ? " \u25B2" : " \u25BC")).withStyle(up ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    private static MutableComponent t(String k, Object... a) { return Component.translatable("nexus.skills.confirm." + k, a); }

    private int text() { return here ? Ui.text() : 0xFFFFFFFF; }
    private int dim() { return here ? Ui.dim() : 0xFFAAAAAA; }

    private void line(GuiGraphics g, Component name, Component value, int at) {
        g.drawString(font, name, x + 12, at, dim(), !here);
        g.drawString(font, value, x + W - 12 - font.width(value), at, text(), true);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) { if (shown == 0) shown = Util.getMillis();
        g.fill(0, 0, width, height, 0x90000000);
        if (here) Ui.sprite(g, "panel", x, y, W, h);
        else UIBackgroundRenderer.render(g, x, y, W, h, Styles.TOOLTIP);
        g.drawString(font, title, x + (W - font.width(title)) / 2, y + 9, text(), !here);
        g.fill(x + 10, y + 21, x + W - 10, y + 22, 0x40FFFFFF);
        g.pose().pushPose();
        g.pose().translate(x + 12, y + 27, 0);
        g.blit(skill.getIcon(), 0, 0, 0, 0, 16, 16, 16, 16);
        g.pose().popPose();
        Ui.label(g, Component.translatable(skill.getDisplayName()).withStyle(ChatFormatting.GOLD), x + 34, y + 31, W - 46, 0xFFFFFFFF);
        int at = y + 49;
        line(g, t("level"), change("" + deal.from, "" + deal.to, buy), at);
        for (Component s : stats) { at += 11; g.drawString(font, s, x + W - 12 - font.width(s), at, text(), true); }
        at += 14;
        int d = deal.after - deal.before;
        line(g, t(buy ? "cost" : "back"), Component.literal((d > 0 ? "+" : "") + d).withStyle(d > 0 ? ChatFormatting.GREEN : d < 0 ? ChatFormatting.RED : ChatFormatting.GRAY), at);
        if (loses()) { at += 11; line(g, t("paid"), Component.literal("" + deal.paid).withStyle(ChatFormatting.GRAY), at); }
        at += 11;
        line(g, Component.translatable("nexus.skills.points"), d == 0 ? Component.literal("" + deal.before) : change("" + deal.before, "" + deal.after, d > 0), at);
        button(g, x + 10, t(buy ? "yes_buy" : "yes_refund"), ready(), mx, my);
        button(g, x + W - 10 - BW, Component.translatable("gui.cancel"), true, mx, my);
    }

    private int by() { return y + h - 10 - BH; }

    private void button(GuiGraphics g, int bx, Component c, boolean on, int mx, int my) {
        boolean hover = on && Ui.in(mx, my, bx, by(), BW, BH);
        if (here) Ui.button(g, bx, by(), BW, BH, false, hover);
        else {
            g.fill(bx, by(), bx + BW, by() + BH, hover ? 0xFFFFFFFF : 0xFF8A8A8A);
            g.fill(bx + 1, by() + 1, bx + BW - 1, by() + BH - 1, hover ? 0xFF3A3A3A : 0xFF202020);
        }
        g.drawString(font, c, bx + (BW - font.width(c)) / 2, by() + 5, !on ? dim() : hover && here ? Ui.accent() : text(), !here);
    }

    private boolean ready() { return !done && shown != 0 && Util.getMillis() - shown >= WAIT; }

    private void confirm() {
        if (!ready()) return;
        Deal now = deal(skill, action);
        if (now == null) { onClose(); return; }
        if (!now.equals(deal)) { deal = now; init(); return; }
        done = true;
        passing = true;
        try {
            if (ClientCache.get().SKILLS.triggerAction(skill, action)) Ui.click();
        } finally {
            passing = false;
        }
        onClose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return true;
        if (Ui.in(mx, my, x + 10, by(), BW, BH)) confirm();
        else if (Ui.in(mx, my, x + W - 10 - BW, by(), BW, BH)) { Ui.click(); onClose(); }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) { confirm(); return true; }
        if (key == InputConstants.KEY_ESCAPE) { onClose(); return true; }
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public Component getNarrationMessage() { return Component.empty().append(title).append(" ").append(Component.translatable(skill.getDisplayName())); }
}
