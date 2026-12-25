package dev.convergence.nexus.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.GatherEffectScreenTooltipsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** What an enchantment or effect does, below its line in a tooltip, while Shift is held. */
public final class Descriptions {
    private Descriptions() {}

    private static final int WIDTH = 190;

    /** The text for "enchantment.…" or "effect.…", or null. Mods write their own under one of these two endings; Nexus has the rest. */
    public static String of(String key) {
        if (!key.startsWith("enchantment.") && !key.startsWith("effect.")) return null;
        for (String end : new String[]{".desc", ".description"}) if (I18n.exists(key + end)) return key + end;
        return null;
    }

    /** The enchantment or effect a line is about: its own text, or something put into it, such as in "Speed II (3:00)". */
    public static String find(Component c) {
        if (c.getContents() instanceof TranslatableContents t) {
            String d = of(t.getKey());
            if (d != null) return d;
            for (Object a : t.getArgs()) if (a instanceof Component n && find(n) instanceof String s) return s;
        }
        for (Component s : c.getSiblings()) if (find(s) instanceof String f) return f;
        return null;
    }

    public static List<Component> lines(String key) {
        List<Component> l = new ArrayList<>();
        for (var part : Minecraft.getInstance().font.getSplitter().splitLines(Component.translatable(key), WIDTH, Style.EMPTY))
            l.add(Component.literal(" " + part.getString()).withStyle(ChatFormatting.DARK_GRAY));
        return l;
    }

    private static void explain(List<Component> tip, int from) { explain(tip, from, Screen.hasShiftDown()); }

    public static void explain(List<Component> tip, int from, boolean shift) {
        boolean any = false;
        for (int i = tip.size() - 1; i >= from; i--) {
            String d = find(tip.get(i));
            if (d == null) continue;
            any = true;
            if (shift) tip.addAll(i + 1, lines(d));
        }
        if (any && !shift) tip.add(Component.translatable("nexus.describe.hint", Component.translatable("key.keyboard.left.shift")).withStyle(ChatFormatting.DARK_GRAY));
    }

    private static boolean off() { return !Minecraft.getInstance().isSameThread() || !ClientConfig.get(ClientConfig.DESCRIPTIONS); } // recipe viewers read tooltips on threads of their own, to search them

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void item(ItemTooltipEvent e) { if (!off()) explain(e.getToolTip(), 1); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void effect(GatherEffectScreenTooltipsEvent e) { if (!off()) explain(e.getTooltip(), 0); }

    /** For an effect that is drawn by Nexus itself. */
    static List<Component> with(List<Component> tip) {
        List<Component> l = new ArrayList<>(tip);
        if (!off()) explain(l, 0);
        return l;
    }
}
