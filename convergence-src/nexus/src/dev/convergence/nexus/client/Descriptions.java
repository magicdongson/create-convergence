package dev.convergence.nexus.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.GatherEffectScreenTooltipsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** What an enchantment or effect does, below its line in a tooltip, while Shift is held. */
public final class Descriptions {
    private Descriptions() {}

    private static final int WIDTH = 190;

    /** The key of the text for "enchantment.…", "effect.…" or a Flavor Buffs infusion, or null. Texts under "nexus.describe." correct what another
     *  mod says; mods write their own under one of two endings, and Nexus has the rest. */
    public static String of(String key) {
        if (!key.startsWith("enchantment.") && !key.startsWith("effect.") && !key.startsWith("flavorbuffs.infusion.")) return null;
        for (String k : new String[]{"nexus.describe." + key, key + ".desc", key + ".description"}) if (I18n.exists(k)) return k;
        return null;
    }

    /** Text as it is written: many mods forget that a percent sign has to be doubled, and the game would show "Format error". */
    public static String text(String key) { return Language.getInstance().getOrDefault(key).replace("%%", "%"); }

    /** The keys of the enchantments, effects and infusions a line is about: its own text, or those put into it, such as in "Speed II (3:00)". */
    public static List<String> find(Component c) {
        Set<String> out = new LinkedHashSet<>();
        find(c, out);
        if (out.isEmpty() && written(c.getString()) instanceof String d) out.add(d);
        return List.copyOf(out);
    }

    private static void find(Component c, Set<String> out) {
        if (c.getContents() instanceof PlainTextContents p && p.text().equals("Infused: ")) return; // Flavor Buffs explains that one itself
        if (c.getContents() instanceof TranslatableContents t) {
            if (of(t.getKey()) != null) { out.add(t.getKey()); return; }
            for (Object a : t.getArgs()) if (a instanceof Component n) find(n, out);
        }
        for (Component s : c.getSiblings()) find(s, out);
    }

    /** Lines that mods write by hand: "Set bonus: Regeneration I", "Slowness 1", "Speed (0:30)". A bare name is not enough, it can be anything. */
    private static final Pattern BY_HAND = Pattern.compile("(?:§.)*\\s*((?:[\\w' ]*(?:bonus|effect)s?): ?)?(.+?)((?: (?:[IVX]+|\\d+))?(?: \\(\\d+:\\d\\d\\))?)\\s*", Pattern.CASE_INSENSITIVE);
    private static Language named;
    private static final Map<String, String> NAMES = new HashMap<>();

    private static String written(String line) {
        var m = BY_HAND.matcher(line);
        if (!m.matches() || m.group(1) == null && m.group(3).isEmpty()) return null;
        if (named != Language.getInstance()) {
            NAMES.clear();
            for (var e : BuiltInRegistries.MOB_EFFECT) if (of(e.getDescriptionId()) != null)
                NAMES.merge(I18n.get(e.getDescriptionId()), e.getDescriptionId(), (x, y) -> x.startsWith("effect.minecraft.") ? x : y);
            named = Language.getInstance();
        }
        return NAMES.get(m.group(2).equalsIgnoreCase("Dig Speed") ? I18n.get("effect.minecraft.haste") : m.group(2));
    }

    /** named: with the name in front, for a line that is about several. */
    private static List<Component> lines(String key, boolean named) {
        List<Component> l = new ArrayList<>();
        String text = (named ? I18n.get(key) + ": " : "") + text(of(key));
        for (var part : Minecraft.getInstance().font.getSplitter().splitLines(Component.literal(text), WIDTH, Style.EMPTY))
            l.add(Component.literal(" " + part.getString()).withStyle(ChatFormatting.DARK_GRAY));
        return l;
    }

    private static void explain(List<Component> tip, int from) { explain(tip, from, Screen.hasShiftDown()); }

    public static void explain(List<Component> tip, int from, boolean shift) {
        boolean any = false;
        for (int i = tip.size() - 1; i >= from; i--) {
            List<String> all = find(tip.get(i));
            if (all.isEmpty()) continue;
            if (all.size() == 1 && explained(tip, i + 1, all.get(0))) continue;
            any = true;
            if (!shift) continue;
            List<Component> add = new ArrayList<>();
            for (String k : all) add.addAll(lines(k, all.size() > 1));
            tip.addAll(i + 1, add);
        }
        if (any && !shift) tip.add(Component.translatable("nexus.describe.hint", Component.translatable("key.keyboard.left.shift")).withStyle(ChatFormatting.DARK_GRAY));
    }

    /**
     * Fight Club and L2Core write what an enchantment does below it all the time. It is the same text that Nexus would add, so it must not come twice: theirs stays where it is,
     * once, as Nexus writes it, and Nexus adds nothing. A text with numbers in it, which only that mod knows, is left as it is.
     */
    private static boolean explained(List<Component> tip, int at, String key) {
        boolean plain = false, own = false;
        List<Component> ours = lines(key, false);
        int n0 = 0; while (n0 < ours.size() && at + n0 < tip.size() && tip.get(at + n0).getString().equals(ours.get(n0).getString())) n0++;
        if (n0 == ours.size()) return true; // this tooltip has been here before
        while (at < tip.size()) {
            int n = says(tip.get(at), key);
            if (n < 0) break;
            if (n > 0) { own = true; at++; } else { plain = true; tip.remove(at); }
        }
        if (plain && !own) tip.addAll(at, ours);
        return plain || own;
    }

    /** How many values are in the line if it is this thing's description, or -1. */
    private static int says(Component c, String key) {
        if (c.getContents() instanceof TranslatableContents t && (t.getKey().equals(key + ".desc") || t.getKey().equals(key + ".description"))) return t.getArgs().length;
        for (Component s : c.getSiblings()) { int n = says(s, key); if (n >= 0) return n; }
        return -1;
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
