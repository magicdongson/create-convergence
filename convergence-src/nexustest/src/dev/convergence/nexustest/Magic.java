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
        return server(p -> new double[]{value(p, "irons_spellbooks:max_mana"), value(p, "irons_spellbooks:spell_power"), CasterManager.getTotalVisDiscount(p)});
    }

    private static void wear(String... ids) {
        srv(p -> { for (int i = 0; i < 4; i++) p.setItemSlot(WORN[i], i < ids.length && ids[i] != null ? item(ids[i], 1) : ItemStack.EMPTY); });
        sleep(400);
    }

    private static void set(String what, double mana, double power, double vis, String... ids) {
        wear();
        double[] a = now();
        wear(ids);
        double[] b = now();
        String got = String.format("%.0f mana, %.2f power, %.2f vis", b[0] - a[0], b[1] - a[1], b[2] - a[2]);
        check(what + " gives " + got, Math.abs(b[0] - a[0] - mana) < 1 && Math.abs(b[1] - a[1] - power) < 0.002 && Math.abs(b[2] - a[2] - vis) < 0.002);
    }

    static void main() throws Exception {
        create();
        close();
        String t = "thaumaturge:", i = "irons_spellbooks:", c = "supergear:convergence_";
        set("the Thaumaturge's robe", 150, 0, 0.08, null, t + "cloth_chest", t + "cloth_legs", t + "cloth_boots");
        set("the void robe", 450, 0.24, 0.15, t + "void_robe_helm", t + "void_robe_chest", t + "void_robe_legs");
        String boots = t + "traveller_boots";
        set("the traveller boots", 100, 0.04, 0.03, null, null, null, boots);
        set("the void robe with them", 550, 0.28, 0.18, t + "void_robe_helm", t + "void_robe_chest", t + "void_robe_legs", boots);
        for (String s : new String[] {"crimson_robe_", "fortress_"}) {
            wear(t + s + "helm", t + s + "chest", t + s + "legs");
            double[] bare = now();
            wear(t + s + "helm", t + s + "chest", t + s + "legs", boots);
            double[] with = now();
            check("they add to " + s + ": " + java.util.Arrays.toString(bare) + " to " + java.util.Arrays.toString(with), Math.abs(with[0] - bare[0] - 100) < 1 && Math.abs(with[1] - bare[1] - 0.04) < 0.002 && Math.abs(with[2] - bare[2] - 0.03) < 0.002);
        }
        check("the boots stay the same item for recipes and combining", server(p -> p.getItemBySlot(EquipmentSlot.FEET).is(item(boots, 1).getItem()) && item(boots, 1).getComponentsPatch().isEmpty()));
        wear(null, null, null, boots);
        check("their tooltip names all three: ", client(() -> { String s = String.join("|", item(boots, 1).getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(x -> x.getString()).toList()); log("tooltip: " + s); return s.contains("Mana") && s.contains("Spell Power") && s.toLowerCase().contains("vis"); }));
        set("the netherite battlemage set", 500, 0.20, 0.16, i + "netherite_mage_helmet", i + "netherite_mage_chestplate", i + "netherite_mage_leggings", i + "netherite_mage_boots");
        set("the convergence set", 1600, 0.60, 0.20, c + "helmet", c + "chestplate", c + "leggings", c + "boots");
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
