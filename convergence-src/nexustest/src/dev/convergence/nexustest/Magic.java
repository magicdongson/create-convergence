package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.leclowndu93150.thaumaturge.content.casters.CasterManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Armor of one magic mod helps the other two, and alchemy needs brass to make brass. */
final class Magic {
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static double value(ServerPlayer p, String id) { return p.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(id)).orElseThrow()); }

    private static double[] now() {
        return server(p -> new double[]{value(p, "irons_spellbooks:max_mana"), value(p, "irons_spellbooks:spell_power"), CasterManager.getTotalVisDiscount(p), value(p, "irons_spellbooks:mana_regen")});
    }

    /** Everything that moves the three numbers of a mage right now. */
    private static String why() {
        return server(p -> {
            var out = new StringBuilder();
            for (String id : new String[] {"irons_spellbooks:max_mana", "irons_spellbooks:mana_regen", "irons_spellbooks:spell_power", "throwback:mana_regeneration_speed"}) BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(id)).map(p::getAttribute).ifPresent(a -> {
                out.append(id.split(":")[1]).append(' ').append(a.getBaseValue()).append(" -> ").append(a.getValue()).append(' ');
                for (var m : a.getModifiers()) out.append('[').append(m.id()).append(' ').append(m.operation().getSerializedName()).append(' ').append(Math.round(m.amount() * 1000) / 1000.0).append("] ");
            });
            return out + "effects " + p.getActiveEffects().stream().map(x -> x.getEffect().getRegisteredName()).toList();
        });
    }

    private static void wear(String... ids) {
        srv(p -> { for (int i = 0; i < 4; i++) p.setItemSlot(WORN[i], i < ids.length && ids[i] != null ? item(ids[i], 1) : ItemStack.EMPTY); });
        sleep(400);
    }

    private static void set(String what, double mana, double power, double vis, double regen, String... ids) {
        wear();
        double[] a = now();
        wear(ids);
        double[] b = now();
        log(what + ": " + why());
        String got = String.format("%.0f mana, %.2f power, %.2f vis, %.2f regen", b[0] - a[0], b[1] - a[1], b[2] - a[2], b[3] - a[3]);
        check(what + " gives " + got, Math.abs(b[0] - a[0] - mana) < 1 && Math.abs(b[1] - a[1] - power) < 0.002 && Math.abs(b[2] - a[2] - vis) < 0.002 && Math.abs(b[3] - a[3] - regen) < (regen > 0.9 ? 0.1 : 0.002)); // the endgame set brings Ars effects with a little of their own
    }

    static void main() throws Exception {
        create();
        close();
        String t = "thaumaturge:", i = "irons_spellbooks:", c = "supergear:convergence_";
        set("the Thaumaturge's robe", 225, 0.0612, 0.08, 0.12, null, t + "cloth_chest", t + "cloth_legs", t + "cloth_boots");
        set("the void robe", 525, 0.36, 0.15, 0.30, t + "void_robe_helm", t + "void_robe_chest", t + "void_robe_legs");
        String boots = t + "traveller_boots";
        set("the traveller boots", 150, 0.08, 0.03, 0.08, null, null, null, boots);
        set("the void robe with them", 675, 0.44, 0.18, 0.38, t + "void_robe_helm", t + "void_robe_chest", t + "void_robe_legs", boots);
        for (String s : new String[] {"crimson_robe_", "fortress_"}) {
            wear(t + s + "helm", t + s + "chest", t + s + "legs");
            double[] bare = now();
            wear(t + s + "helm", t + s + "chest", t + s + "legs", boots);
            double[] with = now();
            check("they add to " + s + ": " + java.util.Arrays.toString(bare) + " to " + java.util.Arrays.toString(with), Math.abs(with[0] - bare[0] - 150) < 1 && Math.abs(with[1] - bare[1] - 0.08) < 0.002 && Math.abs(with[2] - bare[2] - 0.03) < 0.002);
        }
        check("the boots stay the same item for recipes and combining", server(p -> p.getItemBySlot(EquipmentSlot.FEET).is(item(boots, 1).getItem()) && item(boots, 1).getComponentsPatch().isEmpty()));
        wear(null, null, null, boots);
        check("their tooltip names all three: ", client(() -> { String s = String.join("|", item(boots, 1).getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(x -> x.getString()).toList()); log("tooltip: " + s); return s.contains("Mana") && s.contains("Spell Power") && s.toLowerCase().contains("vis"); }));
        set("the netherite battlemage set", 600, 0.36, 0.16, 0.28, i + "netherite_mage_helmet", i + "netherite_mage_chestplate", i + "netherite_mage_leggings", i + "netherite_mage_boots");
        set("the convergence set", 1000, 0.80, 0.20, 0.98, c + "helmet", c + "chestplate", c + "leggings", c + "boots");
        set("the pyromancer set", 400, 0.16, 0.12, 0.20, i + "pyromancer_helmet", i + "pyromancer_chestplate", i + "pyromancer_leggings", i + "pyromancer_boots");
        wear(i + "pyromancer_helmet", i + "pyromancer_chestplate", i + "pyromancer_leggings", i + "pyromancer_boots");
        double fire = server(p -> value(p, "irons_spellbooks:fire_spell_power"));
        check("the pyromancer set gives 28% fire power: " + fire, Math.abs(fire - 1.28) < 0.002);
        set("the fortress armor", 375, 0.15, 0, 0.21, t + "fortress_helm", t + "fortress_chest", t + "fortress_legs");
        set("the paladin chestplate", 200, 0.14, 0.04, 0.12, null, i + "paladin_chestplate");
        set("the boots of speed", 200, 0.14, 0, 0.12, null, null, null, i + "speed_boots");
        for (String id : new String[] {t + "void_robe_chest", t + "cloth_chest", t + "goggles_revealing", t + "fortress_chest", i + "pyromancer_chestplate", i + "speed_boots", i + "tarnished_helmet", c + "chestplate", c + "helmet", "betterend:crystalite_chestplate"}) {
            var lines = client(() -> item(id, 1).getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(x -> x.getString()).filter(x -> !x.startsWith("Set bonus")).filter(x -> x.toLowerCase().contains("regen") || x.toLowerCase().contains("max mana") || x.toLowerCase().contains("spell power")).toList());
            check("no stat is listed twice on " + id + " " + lines, lines.stream().anyMatch(x -> x.toLowerCase().contains("regen")) && lines.stream().map(x -> x.replaceAll("[-+0-9.,% ]+", " ")).distinct().count() == lines.size());
        }
        // what really flows back: two seconds from empty, next to what the numbers promise
        for (int k = 0; k < 2; k++) {
            if (k == 0) wear(); else wear(t + "void_robe_helm", t + "void_robe_chest", t + "void_robe_legs", boots);
            double[] v = now();
            srv(p -> io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p).setMana(10)); // below 5 Create: Wizardry slows it
            int from = server(p -> p.server.getTickCount());
            for (int x = 0; x < 6; x++) { sleep(1000); int at = x + 1; log("second " + at + " has " + server(p -> io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p).getMana()) + " " + why()); }
            double[] got = server(p -> new double[] {io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p).getMana(), p.server.getTickCount()});
            double want = v[0] * v[3] * 0.001 * (got[1] - from);
            check(String.format("mana comes back: %.0f in %.0f ticks, promised %.0f (%.0f mana, %.2f regen)", got[0], got[1] - from, want, v[0], v[3]), Math.abs(got[0] - 10 - want) < want * 0.15 + 2);
        }
        String w = i + "wandering_magician_", h = i + "pumpkin_", g = "farmers_spell:gluttony_chef_", o = "throwback:wizard_set_", cult = t + "crimson_";
        set("the wandering magician", 160, 0.04, 0.04, 0.08, w + "helmet", w + "chestplate", w + "leggings", w + "boots");
        set("the scarecrow", 300, 0.08, 0.08, 0.16, h + "helmet", h + "chestplate", h + "leggings", h + "boots");
        set("the thaumaturge with goggles", 300, 0.0824, 0.13, 0.16, t + "goggles_revealing", t + "cloth_chest", t + "cloth_legs", t + "cloth_boots");
        set("the shabby wizard", 240, 0.1255, 0.08, 0.16, o + "helmet", o + "chestplate", o + "leggings", o + "boots");
        set("the crimson cult", 400, 0.16, 0.04, 0.20, cult + "robe_helm", cult + "robe_chest", cult + "robe_legs", cult + "boots");
        set("the gluttonous chef", 400, 0.16, 0.12, 0.20, g + "hat", g + "apron", g + "leggings", g + "boots");
        double glutton = server(p -> value(p, "farmers_spell:gluttony_spell_power"));
        check("the chef gives 28% gluttony power and 15 armor: " + glutton + " " + server(p -> p.getArmorValue()), Math.abs(glutton - 1.28) < 0.002 && server(p -> p.getArmorValue()) == 15);
        String y = "betterend:crystalite_";
        set("the crystalite set", 740, 0.5073, 0.16, 0.44, y + "helmet", y + "chestplate", y + "leggings", y + "boots");
        set("the tarnished crown", 175, 0, 0.04, 0.25, i + "tarnished_helmet");
        set("the wizard robes", 400, 0.16, 0.12, 0.16, i + "wizard_helmet", i + "wizard_chestplate", i + "wizard_leggings", i + "wizard_boots");
        wear(c + "helmet", c + "chestplate", c + "leggings", c + "boots");
        double ars = server(p -> (double) com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry.getMana(p).getMaxMana());
        check("Ars sees the mana of the convergence set too: " + ars, Math.abs(ars - now()[0]) < 1);
        // the three Ars sets at each tier: mana and power of the whole set
        double[][] want = {{160, 0.08, 160, 0.20, 280, 0.36}, {120, 0.08, 120, 0.16, 200, 0.28}, {80, 0.04, 80, 0.12, 120, 0.20}};
        double[][] regen = {{8, 12, 16}, {7, 10, 14}, {6, 9, 12}};
        String[] names = {"sorcerer", "arcanist", "battlemage"};
        for (int k = 0; k < 3; k++) for (int tier = 0; tier < 3; tier++) {
            String n = "ars_nouveau:" + names[k] + "_";
            int level = tier;
            wear();
            double bare = now()[1];
            srv(p -> { String[] parts = {"hood", "robes", "leggings", "boots"}; for (int x = 0; x < 4; x++) { var piece = item(n + parts[x], 1); var type = com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry.ARMOR_PERKS.get(); piece.set(type, piece.getOrDefault(type, new com.hollingsworth.arsnouveau.common.items.data.ArmorPerkHolder()).setTier(level)); p.setItemSlot(WORN[x], piece); } });
            sleep(400);
            double power = now()[1] - bare;
            double[] own = server(p -> {
                double mana = 0, faster = 0;
                for (EquipmentSlot slot : WORN) for (var m : p.getItemBySlot(slot).getAttributeModifiers().modifiers()) {
                    String id = m.attribute().getRegisteredName();
                    if (id.equals("irons_spellbooks:max_mana")) mana += m.modifier().amount();
                    if (id.equals("irons_spellbooks:mana_regen")) faster += m.modifier().amount();
                }
                return new double[] {mana, faster, value(p, "irons_spellbooks:max_mana"), value(p, "irons_spellbooks:mana_regen")};
            });
            check(String.format("%s tier %d: +%.0f mana, %.2f power, %.2f regen; the player has %.0f mana, %.2f regen", names[k], tier + 1, own[0], power, own[1], own[2], own[3]),
                    Math.abs(own[0] - want[k][tier * 2]) < 1 && Math.abs(power - want[k][tier * 2 + 1]) < 0.002 && Math.abs(own[1] - regen[k][tier] * 0.04) < 0.002 && Math.abs(own[3] - 1 - own[1]) < 0.002);
        }
        wear("ars_nouveau:sorcerer_hood", "ars_nouveau:sorcerer_robes", "ars_nouveau:sorcerer_leggings", "ars_nouveau:sorcerer_boots");
        check("sorcerer robes give 12% vis: " + now()[2], Math.abs(now()[2] - 0.12) < 0.002);
        wear();
        srv(p -> {
            var r = p.server.getRecipeManager().byKey(ResourceLocation.parse("thaumaturge:crucible/ingot_brass"));
            if (!net.neoforged.fml.ModList.get().isLoaded("convergence")) return; // a small test game without the pack's data
            check("the crucible has its brass recipe", r.isPresent());
            check("it gives two brass", r.isPresent() && r.get().value().getResultItem(p.registryAccess()).is(item("create:brass_ingot", 1).getItem()) && r.get().value().getResultItem(p.registryAccess()).getCount() == 2);
        });
    }
}
