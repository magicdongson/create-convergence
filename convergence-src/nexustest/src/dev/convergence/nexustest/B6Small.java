package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.content.fluids.spout.FillingBySpout;
import dev.convergence.nexus.client.Descriptions;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.fluids.FluidStack;

/** Brief 6, parts 5 and 13: every description of an enchantment once, and an ingot from every molten metal. */
final class B6Small {
    static void main() {
        if (mc.player == null) create(); close();
        try { tips(); } catch (RuntimeException e) { check("tips: " + e, false); e.printStackTrace(); }
        cast();
    }

    private static String bare(String s) { return s.replaceAll("§.", "").toLowerCase().replaceAll("[^a-z0-9]+", " ").trim(); }

    static void tips() {
        var twice = new TreeSet<String>(); var none = new TreeSet<String>(); int[] n = {0, 0};
        run(() -> {
            var all = mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            for (var h : all.holders().toList()) for (boolean book : new boolean[]{true, false}) {
                ItemStack s = book ? EnchantedBookItem.createForEnchantment(new EnchantmentInstance(h, h.value().getMaxLevel())) : ItemStack.EMPTY;
                if (!book) { var on = h.value().definition().supportedItems(); if (on.size() == 0) continue; s = new ItemStack(on.get(0)); s.enchant(h, h.value().getMaxLevel()); }
                for (boolean shift : new boolean[]{false, true}) {
                    List<Component> tip = new ArrayList<>(s.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.NORMAL));
                    if (shift) Descriptions.explain(tip, 1, true);
                    String text = bare(String.join(" ", tip.stream().map(Component::getString).toList())), id = h.key().location().toString();
                    String key = h.value().description().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t ? t.getKey() : ""; n[0]++;
                    int found = 0; var texts = new TreeSet<String>();
                    for (String k : new String[]{"nexus.describe." + key, key + ".desc", key + ".description"}) if (I18n.exists(k)) { String b = bare(Descriptions.text(k)); b = b.length() > 24 ? b.substring(0, 24) : b; if (b.length() > 6) texts.add(b); }
                    for (String b : texts) for (int i = text.indexOf(b); i >= 0; i = text.indexOf(b, i + 1)) found++;
                    if (found > 1) twice.add(id + (book ? " book" : " item") + (shift ? " shift " : " ") + found);
                    if (shift && found == 0) none.add(id + (texts.isEmpty() ? " has no text" : " is not explained"));
                    if (id.contains("skewer")) log("SKEWER " + (book ? "book" : BuiltInRegistries.ITEM.getKey(s.getItem())) + " shift " + shift + ": " + tip.stream().map(Component::getString).toList());
                }
            }
        });
        log("TIPS " + n[0] + " tooltips; not explained " + none.size() + ": " + none);
        check("no enchantment is explained twice: " + twice, twice.isEmpty());
        // as the player sees it
        srv(p -> { p.getInventory().clearContent(); var e = p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().filter(h -> h.key().location().getPath().contains("skewer")).findFirst().orElse(null);
            if (e != null) { var t = item("minecraft:trident", 1); t.enchant(e, 3); p.getInventory().setItem(9, t); } });
        open(); sleep(800); int[] at = client(() -> { var s = menu().slots.get(dev.convergence.nexus.NexusMenu.MAIN); return new int[]{nexus().getGuiLeft() + s.x + 8, nexus().getGuiTop() + s.y + 8}; }); hover(at[0], at[1]); sleep(700); shot("b6_skewer"); close();
    }

    static void cast() {
        var bad = new ArrayList<String>(); var good = new ArrayList<String>();
        srv(p -> {
            for (var h : BuiltInRegistries.FLUID.getTagOrEmpty(TagKey.create(Registries.FLUID, ResourceLocation.parse("firebox:molten_metals")))) {
                var id = h.unwrapKey().orElseThrow().location(); if (id.getPath().startsWith("flowing")) continue;
                ItemStack pattern = item("create_wt:ingot_pattern", 1); var fluid = new FluidStack(h, 1000);
                int need = FillingBySpout.canItemBeFilled(p.level(), pattern) ? FillingBySpout.getRequiredAmountForItem(p.level(), pattern, fluid) : -1;
                ItemStack out = need > 0 ? FillingBySpout.fillItem(p.level(), need, pattern, fluid) : ItemStack.EMPTY;
                if (need != 100 || out.getCount() != 1 || !BuiltInRegistries.ITEM.getKey(out.getItem()).getPath().contains("ingot")) bad.add(id + " " + need + " " + out); else good.add(id.getPath() + ">" + BuiltInRegistries.ITEM.getKey(out.getItem()));
                if (fluid.getAmount() != 900 && need > 0) bad.add(id + " left " + fluid.getAmount());
            }
        });
        log("CAST " + good);
        check("a spout makes one ingot of 100 mB of every molten metal, " + good.size() + " of them; not " + bad, bad.isEmpty() && good.size() >= 26);
    }
}
