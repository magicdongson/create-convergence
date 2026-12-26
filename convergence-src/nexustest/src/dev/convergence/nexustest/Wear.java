package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraft.world.item.ItemStack;

/** Word `armor`: every armor piece, set and trim on and off again (ArmorAudit). Word `spells`: the lines of registered_spells.txt. */
final class Wear {
    static void main() {
        create();
        close();
        var audit = server(p -> { var a = new ArmorAudit(p, NexusTest::log); a.run(); return a; });
        check("no bonus stays behind: " + audit.stuck, audit.stuck.isEmpty());
        for (String how : new String[] {"off", "death"}) {
            var before = server(p -> { audit(p).clean(); return audit(p).state(); });
            srv(p -> {
                String[] four = {"hood", "robes", "leggings", "boots"};
                for (int i = 0; i < 4; i++) p.setItemSlot(ArmorAudit.SLOTS[i], item("ars_nouveau:arcanist_" + four[i], 1));
            });
            sleep(1500);
            if (how.equals("death")) { srv(p -> p.kill()); SuperArmor.respawn(); }
            srv(p -> { for (var s : ArmorAudit.SLOTS) p.setItemSlot(s, ItemStack.EMPTY); });
            sleep(1500);
            var mana = ArmorAudit.MANA.toString();
            check("maximum mana after " + how + ": " + server(p -> audit(p).state().get(mana)), server(p -> audit(p).state().get(mana)).equals(before.get(mana)));
        }
    }

    private static ArmorAudit audit(net.minecraft.server.level.ServerPlayer p) { return new ArmorAudit(p, x -> {}); }

    static void spells() {
        create();
        close();
        var lines = server(p -> SpellRegistry.getEnabledSpells().stream().map(s -> String.join(" ", s.getSpellId(), s.getSchoolType().getId().toString(), SpellRarity.values()[s.getMinRarity()].name(),
            "" + s.getMaxLevel(), yes(s.allowCrafting()), yes(s.allowLooting()), yes(s.requiresLearning()))).sorted().toList());
        lines.forEach(l -> log("SPELL " + l));
        check(lines.size() + " spells", lines.size() > 100);
    }

    private static String yes(boolean b) { return b ? "yes" : "no"; }
}
