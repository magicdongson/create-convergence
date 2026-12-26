package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.client.Descriptions;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

/** Every item's tooltip: each line that names an effect or enchantment has its description. Writes effects.tsv and tips.tsv to look over. */
final class Tips {
    static void main() throws Exception {
        create();
        close();
        sleep(3000);
        List<String> effects = new ArrayList<>(), lines = new ArrayList<>();
        Map<String, String> names = new HashMap<>();
        run(() -> {
            for (var e : BuiltInRegistries.MOB_EFFECT) {
                String k = e.getDescriptionId(), d = Descriptions.of(k);
                names.put(I18n.get(k), k);
                var mods = new ArrayList<String>();
                e.createModifiers(0, (a, m) -> mods.add(a.getRegisteredName() + " " + m.operation().getSerializedName() + " " + m.amount()));
                effects.add(String.join("\t", "effect", BuiltInRegistries.MOB_EFFECT.getKey(e).toString(), k, I18n.get(k), e.getCategory().name(), e.getClass().getName(), mods.toString(), d == null ? "MISSING" : d, d == null ? "" : Descriptions.text(d).replace("\n", " ")));
            }
            var r = mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            for (var h : r) {
                String k = h.description().getContents() instanceof TranslatableContents t ? t.getKey() : h.description().getString(), d = Descriptions.of(k);
                names.put(h.description().getString(), k);
                effects.add(String.join("\t", "enchantment", r.getKey(h).toString(), k, h.description().getString(), "max " + h.getMaxLevel(), "", h.effects().keySet().toString(), d == null ? "MISSING" : d, d == null ? "" : Descriptions.text(d).replace("\n", " ")));
            }
        });
        Files.write(Path.of("effects.tsv"), effects);
        if ("effects".equals(System.getProperty("nexustest.part"))) return; // just the list
        check("none is cut off or broken", effects.stream().noneMatch(x -> x.contains("Format error") || x.contains("...") || x.contains("%%")));
        check("all " + effects.size() + " effects and enchantments have a description", effects.stream().noneMatch(x -> x.contains("MISSING") || x.endsWith("\t")));

        List<ItemStack> all = new ArrayList<>();
        run(() -> {
            CreativeModeTabs.tryRebuildTabContents(mc.level.enabledFeatures(), true, mc.level.registryAccess());
            all.addAll(CreativeModeTabs.searchTab().getSearchTabDisplayItems());
            for (var i : BuiltInRegistries.ITEM) all.add(new ItemStack(i));
        });
        var alt = new ArrayList<>(names.keySet());
        alt.removeIf(String::isBlank);
        alt.sort(Comparator.comparingInt(String::length).reversed());
        var named = Pattern.compile("(?i)(?<![\\w'])(" + String.join("|", alt.stream().map(Pattern::quote).toList()) + ")(?![\\w'])");
        int[] n = new int[4];
        Set<String> seen = new HashSet<>();
        Map<String, String> bad = new TreeMap<>(), broken = new TreeMap<>();
        for (int from = 0; from < all.size(); from += 200) {
            var part = all.subList(from, Math.min(all.size(), from + 200));
            run(() -> {
                for (ItemStack s : part) {
                    String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
                    List<Component> tip;
                    try { tip = Screen.getTooltipFromItem(mc, s); } catch (Throwable t) { broken.put(id, t.toString()); continue; }
                    n[0]++;
                    boolean hint = tip.stream().anyMatch(x -> x.getContents() instanceof TranslatableContents t && t.getKey().equals("nexus.describe.hint"));
                    if (hint) n[1]++;
                    boolean any = false;
                    for (int i = 1; i < tip.size(); i++) {
                        String text = tip.get(i).getString().strip();
                        boolean d = !Descriptions.find(tip.get(i)).isEmpty();
                        if (d) { any = true; n[2]++; }
                        else if (named.matcher(text).find() && seen.add(text)) { n[3]++; lines.add(id + "\t" + text); }
                    }
                    if (any != hint) bad.put(id, tip.stream().map(Component::getString).toList().toString());
                }
            });
        }
        Files.write(Path.of("tips.tsv"), lines);
        log("tooltips " + n[0] + ", with the Shift line " + n[1] + ", explained lines " + n[2] + ", lines that only mention a name " + n[3] + ", tooltips that fail " + broken.size() + " " + broken.entrySet().stream().limit(5).toList());
        check("every tooltip with a named effect offers its description; not: " + bad.entrySet().stream().limit(6).toList() + " " + bad.size(), bad.isEmpty() && n[1] > 0);
        for (String id : List.of("wildorchard:lemon_slice", "ars_nouveau:bombegranate_pod", "flavorbuffs:washed_redstone", "minecraft:blaze_powder", "betterend:crystalite_helmet")) {
            var it = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id));
            if (it == net.minecraft.world.item.Items.AIR) { log("no " + id); continue; }
            var plain = client(() -> Screen.getTooltipFromItem(mc, new ItemStack(it)));
            run(() -> { var l = new ArrayList<>(plain); l.removeIf(x -> x.getString().contains("What it does")); Descriptions.explain(l, 1, true); log(id + " with Shift " + l.stream().map(Component::getString).toList()); });
            check(id + " offers its descriptions", plain.stream().anyMatch(x -> x.getString().contains("What it does")));
        }
    }
}
