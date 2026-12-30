package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.craisinlord.fightclub.combat.CombatWeapons;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;

/** The list of every melee weapon and who answers for it: class, own right click, numbers, Better Combat's way, Fight Club's kind. Written to combat2.tsv in the game's folder. */
final class Combat2 {
    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        List<String> out = new ArrayList<>(List.of("item\tclass\tsword\tuse\tdamage\tspeed\twear\tway\tfight\tmaterial\thidden"));
        int[] n = {0};
        srv(p -> {
            for (Item i : BuiltInRegistries.ITEM) {
                ItemStack s = new ItemStack(i);
                var a = WeaponRegistry.getAttributes(s);
                boolean fc = CombatWeapons.isCombatWeapon(i);
                if (a == null && !(i instanceof SwordItem) && !fc) continue;
                n[0]++;
                double[] v = {1, 4};
                s.forEachModifier(EquipmentSlotGroup.MAINHAND, (h, m) -> { if (h.is(Attributes.ATTACK_DAMAGE)) v[0] += m.amount(); if (h.is(Attributes.ATTACK_SPEED)) v[1] += m.amount(); });
                out.add(String.join("\t", BuiltInRegistries.ITEM.getKey(i).toString(), i.getClass().getName(), i instanceof SwordItem ? "sword" : "", use(i), String.format("%.1f", v[0]), String.format("%.2f", v[1]),
                        "" + s.getMaxDamage(), a == null ? "" : String.valueOf(a.category()), String.valueOf(CombatWeapons.weapon(i)), String.valueOf(CombatWeapons.material(i)), CombatWeapons.isHidden(i) ? "hidden" : ""));
            }
        });
        Files.write(Path.of(mc.gameDirectory.getPath(), "combat2.tsv"), out);
        check("weapons listed: " + n[0], n[0] > 50);
    }

    /** The class that gives the item a right click of its own, if one does. */
    private static String use(Item i) {
        StringBuilder b = new StringBuilder();
        for (var m : new Object[][] {{"use", Level.class, Player.class, InteractionHand.class}, {"getUseDuration", ItemStack.class, LivingEntity.class}, {"useOn", net.minecraft.world.item.context.UseOnContext.class}})
            for (Class<?> c = i.getClass(); c != null && c != Item.class && c != SwordItem.class; c = c.getSuperclass()) try {
                Method f = c.getDeclaredMethod((String) m[0], java.util.Arrays.stream(m, 1, m.length).map(x -> (Class<?>) x).toArray(Class<?>[]::new));
                if (f != null) { b.append(m[0]).append('@').append(c.getSimpleName()).append(' '); break; }
            } catch (NoSuchMethodException x) { /* not here */ }
        return b.toString().trim();
    }
}
