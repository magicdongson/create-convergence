package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.leclowndu93150.thaumaturge.content.casters.CasterManager;
import com.tyzsskills.api.Enums.SkillAction;
import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.impl.server.sp.SpManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** The pack's three magic skills load, cost points, give small numbers to Iron's, Ars and Thaumaturge, stay small with the best armor, and go away again. */
final class SpellSkills {
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] IDS = {"spell_reserves", "spell_focus", "spell_thrift"};

    private static double value(ServerPlayer p, String id) { return p.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(id)).orElseThrow()); }
    /** Iron's maximum mana, spell power, mana regeneration, vis discount, and the maximum mana Ars Nouveau sees. */
    private static double[] now() {
        return server(p -> {
            var ars = com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry.getMana(p);
            return new double[]{value(p, "irons_spellbooks:max_mana"), value(p, "irons_spellbooks:spell_power"), value(p, "irons_spellbooks:mana_regen"), CasterManager.getTotalVisDiscount(p), ars == null ? -1 : ars.getMaxMana()};
        });
    }
    private static String say(double[] v) { return String.format("%.0f mana, %.2f power, %.2f regeneration, %.2f vis, %.0f Ars mana", v[0], v[1], v[2], v[3], v[4]); }
    private static ISkill skill(String id) { return client(() -> ClientCache.get().SKILLS.getSkill(id)); }
    private static int level(String id) { return client(() -> ClientCache.get().SKILLS.getSkillLevel(id)); }
    private static void all(SkillAction a) {
        for (String id : IDS) {
            run(() -> ClientCache.get().SKILLS.triggerAction(skill(id), a));
            sleep(700);
            if (client(() -> mc.screen instanceof dev.convergence.nexus.client.SkillConfirm)) SkillAsk.tap(true);
            sleep(400);
        }
    }
    private static void gain(String what, double[] a, double[] b) {
        double[] want = {100, 0.05, 0.10, 0.05};
        boolean ok = true;
        for (int i = 0; i < 4; i++) ok &= Math.abs(b[i] - a[i] - want[i]) < (i == 0 ? 0.5 : i == 2 ? 0.01 : 0.002); // the set has a little fixed regeneration of Ars, worth less in a larger pool
        check(what + ": " + say(a) + " becomes " + say(b), ok);
        check(what + ": Ars Nouveau sees the mana too, " + (b[4] - a[4]), b[4] - a[4] > 50);
    }

    static void main() {
        if (mc.player == null) create();
        close();
        for (String id : IDS) check("the skill " + id + " is there", skill(id) != null);
        if (skill(IDS[0]) == null) return;
        srv(p -> { p.getInventory().clearContent(); SpManager.tryAddSp(p, 1000); });
        sleep(1500);
        double[] bare = now();
        open(); tab("skills");
        for (String id : IDS) {
            var k = skill(id);
            check(id + " has five levels, name \"" + client(() -> net.minecraft.network.chat.Component.translatable(k.getDisplayName()).getString()) + "\"", k.getMaximumLevel() == 5);
        }
        all(SkillAction.BULK_PURCHASE);
        for (String id : IDS) check(id + " bought to " + level(id), level(id) == 5);
        sleep(1500);
        double[] with = now();
        gain("without armor", bare, with);
        // the three alone, each with its text
        for (String id : IDS) { run(() -> ClientCache.get().SKILLS.triggerAction(skill(id), SkillAction.BOOKMARK)); sleep(400); }
        run(() -> {
            try { var f = dev.convergence.nexus.client.adapter.TyzAdapter.class.getDeclaredField("category"); f.setAccessible(true); f.set(null, "bookmarks"); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
        sleep(1200);
        for (int i = 0; i < 3; i++) { hover(291 + 19 * i, 148); sleep(300); shot("skills_nexus_" + i); }
        close();
        run(() -> dev.convergence.nexus.client.NexusClient.launch(() -> mc.setScreen(SkillAsk.Tree.make())));
        until(() -> client(() -> mc.screen != null), 3000);
        sleep(800);
        click(376, 125, 0);
        sleep(600);
        for (int i = 0; i < 3; i++) { hover(261 + 68 * i, 153); sleep(500); shot("skills_tree_" + i); }
        close(); close();
        srv(p -> { for (int i = 0; i < 4; i++) p.setItemSlot(WORN[i], item("supergear:convergence_" + new String[]{"helmet", "chestplate", "leggings", "boots"}[i], 1)); });
        sleep(1500);
        double[] full = now();
        open(); tab("skills");
        all(SkillAction.BULK_REFUND);
        for (String id : IDS) check(id + " given back", level(id) == 0);
        sleep(1500);
        gain("with the convergence set", now(), full);
        close();
        srv(p -> { for (EquipmentSlot s : WORN) p.setItemSlot(s, ItemStack.EMPTY); });
        sleep(1500);
        double[] end = now();
        check("nothing stays behind: " + say(end), Math.abs(end[0] - bare[0]) < 0.5 && Math.abs(end[1] - bare[1]) < 0.001 && Math.abs(end[2] - bare[2]) < 0.001 && Math.abs(end[3] - bare[3]) < 0.001);
    }
}
