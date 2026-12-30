package dev.convergence.nexustest;

import static dev.convergence.nexustest.Arts.*;
import static dev.convergence.nexustest.NexusTest.*;

import com.craisinlord.fightclub.CombatConfig;
import com.craisinlord.fightclub.combat.CombatWeapons;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.UseAnim;

/** Fight Club beside Better Combat: every swing has one owner, its special moves work with the weapons we gave them to, and what the pack switched off is off. */
final class Specials {
    static void main() throws Exception {
        arena();
        settings(); who(); swings(); spear(); knife(); longsword(); block(); offhand(); zombies(); recipes(); pictures();
        clear();
    }

    /** Our data mod loads only in the whole pack: without it the spear has no double blow, and a knife can be thrown. */
    private static boolean data() { return net.neoforged.fml.ModList.get().isLoaded("convergence"); }
    private static boolean has(String id) { return BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id)); }
    private static void key(KeyMapping k, boolean on) { run(() -> { KeyMapping.set(k.getKey(), on); if (on) KeyMapping.click(k.getKey()); }); }
    private static void hold(KeyMapping k, long ms) { key(k, true); sleep(ms); key(k, false); }
    private static String held() { return server(p -> BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).toString()); }

    private static void settings() {
        for (String s : List.of(CombatConfig.DUAL_WIELDING, CombatConfig.DATA_SWEEPS, CombatConfig.PENETRATION, CombatConfig.NARROW_SHIELD, CombatConfig.LONGSWORD_OFFHAND)) check(s + " is off", !CombatConfig.enabled(s));
        for (String s : List.of(CombatConfig.SWORD_BLOCKING, CombatConfig.CHARGED_ATTACKS, CombatConfig.SPEAR_THROWING, CombatConfig.LONGSWORD_SPIN)) check(s + " is on", CombatConfig.enabled(s));
        check("potions do not stack: " + new ItemStack(Items.POTION).getMaxStackSize(), new ItemStack(Items.POTION).getMaxStackSize() == 1 && new ItemStack(Items.SPLASH_POTION).getMaxStackSize() == 1);
    }

    /** Only real swords block. */
    private static void who() {
        var blocks = new TreeSet<String>(); var wrong = new TreeSet<String>(); var kinds = new java.util.TreeMap<String, Integer>();
        srv(p -> { for (var i : BuiltInRegistries.ITEM) {
            var s = new ItemStack(i); String id = BuiltInRegistries.ITEM.getKey(i).toString();
            if (CombatWeapons.isCombatWeapon(i)) kinds.merge(CombatWeapons.weapon(i), 1, Integer::sum);
            if (!(i instanceof SwordItem) || s.getUseAnimation() != UseAnim.BLOCK) continue;
            blocks.add(id); var a = WeaponRegistry.getAttributes(s); String way = a == null ? "none" : a.category();
            if (!List.of("sword", "cutlass", "rapier", "katana", "claymore", "spellbreaker").contains(String.valueOf(way))) wrong.add(id + " (" + way + ")");
        } });
        log("blocks: " + blocks); log("kinds: " + kinds);
        check(blocks.size() + " swords block, no sword at all: " + wrong, wrong.isEmpty() && !blocks.isEmpty());
    }

    /** Three foes in a row and beside: one tap may hurt each at most once. */
    private static void swings() {
        for (String id : List.of("minecraft:iron_sword", "minecraft:mace", "minecraft:trident", "minecraft:iron_axe", "fight_club:iron_longsword", "fight_club:iron_spear", "farmersdelight:iron_knife", "create_wt:iron_glaive")) {
            if (!has(id)) { log("not here: " + id); continue; }
            clear(); int a = put(EntityType.HUSK, 0, 0, 1.7, true), b = put(EntityType.HUSK, .2, 0, 3, true), c = put(EntityType.HUSK, 1.1, 0, 1.6, true);
            stand(id, "", 5); double d = damage();
            attack(); sleep(1300);
            check(id + " (damage " + f(d) + ") hits " + hits(a) + "x " + f(asked(a)) + ", behind " + hits(b) + "x " + f(asked(b)) + ", beside " + hits(c) + "x " + f(asked(c)), hits(a) == 1 && hits(b) <= 1 && hits(c) <= 1);
        }
    }

    private static void spear() {
        for (String id : List.of("fight_club:iron_spear")) {
            if (!has(id)) continue;
            clear(); int a = put(EntityType.HUSK, 0, 0, 3.4, true); stand(id, "", 5); double d = damage();
            long t = server(p -> p.level().getGameTime()) % 10000; hold(mc.options.keyAttack, 1500); sleep(700);
            check(id + " charged (pressed at " + t + "; " + WHEN + "): " + hits(a) + "x " + f(asked(a)) + ", damage of the item " + f(d), hits(a) == 1 && (asked(a) > d || !data()));
            clear(); int far = put(EntityType.HUSK, 0, 0, 8, true); stand(id, "", 2);
            hold(mc.options.keyUse, 900); sleep(1200);
            check(id + " thrown at 8 blocks: " + hits(far) + "x " + f(asked(far)) + ", in the hand now " + held(), hits(far) == 1 && held().equals("minecraft:air"));
        }
    }

    private static void knife() {
        String id = has("farmersdelight:iron_knife") ? "farmersdelight:iron_knife" : "fight_club:iron_dagger";
        clear(); int a = put(EntityType.HUSK, 0, 0, 4.2, true); stand(id, "", 5); double d = damage(), z = server(p -> p.getZ());
        hold(mc.options.keyAttack, 1300); sleep(900);
        check(id + " pounces: " + hits(a) + "x " + f(asked(a)) + " (item " + f(d) + "), " + f(server(p -> p.getZ()) - z) + " blocks", hits(a) == 1 && asked(a) > d);
        clear(); stand(id, "", 2); hold(mc.options.keyUse, 900); sleep(700);
        check(id + " is not thrown: " + held(), held().equals(id) || !data());
    }

    private static void longsword() {
        clear(); int a = put(EntityType.HUSK, 0, 0, 2, true), b = put(EntityType.HUSK, 0, 0, -2, true), c = put(EntityType.HUSK, 2.2, 0, 0, true);
        stand("fight_club:iron_longsword", "", 10); double d = damage();
        hold(mc.options.keyUse, 1600); sleep(1000);
        check("longsword spins: " + f(asked(a)) + " " + f(asked(b)) + " " + f(asked(c)) + " of " + f(d) + ", blows " + hits(a) + hits(b) + hits(c), hits(a) == 1 && hits(b) == 1 && hits(c) == 1);
    }

    private static float blow(boolean front) {
        return server(p -> {
            p.setInvulnerable(false); p.setHealth(p.getMaxHealth()); p.invulnerableTime = 0; float h = p.getHealth();
            var z = EntityType.HUSK.create(p.serverLevel()); z.setPos(p.getX(), p.getY(), p.getZ() + (front ? 1.5 : -1.5));
            p.hurt(p.damageSources().mobAttack(z), 8); float r = h - p.getHealth(); p.setHealth(p.getMaxHealth()); p.setInvulnerable(true); return r;
        });
    }
    private static void block() {
        clear(); stand("minecraft:iron_sword", ""); log("first blow " + f(blow(true)) + " " + WHEN); sleep(1500); float open = blow(true); log("second " + f(open) + " " + WHEN); sleep(600);
        key(mc.options.keyUse, true); sleep(700); boolean up = server(Player::isUsingItem); float front = blow(true); sleep(600); float back = blow(false); key(mc.options.keyUse, false); sleep(300);
        check("a sword raised (" + up + "): a blow of 8 takes " + f(open) + " without, " + f(front) + " from the front, " + f(back) + " from behind", up && Math.abs(front - open * .6) < .1 && Math.abs(back - open) < .1);
        stand("minecraft:shield", ""); key(mc.options.keyUse, true); sleep(800); float s = blow(true); key(mc.options.keyUse, false);
        check("a shield still stops all of it: " + f(s), s == 0);
        stand("minecraft:iron_sword", ""); int a = put(EntityType.HUSK, 0, 0, 1.8, true); key(mc.options.keyUse, true); sleep(500); attack(); sleep(900); key(mc.options.keyUse, false);
        check("no swing while the sword is raised: " + hits(a), hits(a) == 0);
    }

    private static void offhand() {
        clear(); stand("minecraft:iron_sword", "minecraft:bread"); srv(p -> p.getFoodData().setFoodLevel(8)); sleep(300);
        key(mc.options.keyUse, true); sleep(2300); key(mc.options.keyUse, false);
        check("bread in the other hand is eaten: food " + server(p -> p.getFoodData().getFoodLevel()), server(p -> p.getFoodData().getFoodLevel()) > 8);
        stand("minecraft:iron_sword", "minecraft:bread"); key(mc.options.keyUse, true); sleep(500);
        check("nobody hungry: the sword blocks (food " + server(p -> p.getFoodData().getFoodLevel()) + ", eats " + server(p -> p.canEat(false)) + ", uses " + server(p -> p.isUsingItem() + " " + p.getUsedItemHand()) + ", client " + client(() -> mc.player.isUsingItem() + " " + mc.player.getFoodData().getFoodLevel()) + ")", server(p -> p.isUsingItem() && p.getUsedItemHand() == InteractionHand.MAIN_HAND)); key(mc.options.keyUse, false);
        stand("minecraft:iron_sword", "minecraft:shield"); key(mc.options.keyUse, true); sleep(500);
        check("a shield goes before the sword", server(p -> p.isUsingItem() && p.getUsedItemHand() == InteractionHand.OFF_HAND)); key(mc.options.keyUse, false);
    }

    private static int[] armed(int n) {
        return server(p -> { int[] r = {0, 0};
            for (int i = 0; i < n; i++) { var z = EntityType.ZOMBIE.create(p.serverLevel()); z.setPos(p.position()); z.finalizeSpawn(p.serverLevel(), p.serverLevel().getCurrentDifficultyAt(p.blockPosition()), MobSpawnType.NATURAL, null);
                if (BuiltInRegistries.ITEM.getKey(z.getMainHandItem().getItem()).getNamespace().equals("fight_club")) { r[0]++;
                    try { var m = net.minecraft.world.entity.Mob.class.getDeclaredMethod("getEquipmentDropChance", EquipmentSlot.class); m.setAccessible(true); if ((float) m.invoke(z, EquipmentSlot.MAINHAND) > 0) r[1]++; } catch (ReflectiveOperationException x) { r[1] = -1; } } }
            return r; });
    }
    private static void zombies() {
        if (!net.neoforged.fml.ModList.get().isLoaded("worldtiers")) { int[] a = armed(2000); check("without tiers " + a[0] + " of 2000 zombies have a longsword, droppable " + a[1], a[0] > 0 && a[1] == 0); return; }
        srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "worldtiers set 0")); sleep(300); int[] a = armed(2000);
        srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "worldtiers set 1")); sleep(300); int[] b = armed(2000);
        srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "worldtiers set 0"));
        check("zombies with longswords of 2000: tier 0 " + a[0] + ", tier 1 " + b[0] + ", droppable " + b[1], a[0] == 0 && b[0] > 0 && b[1] == 0);
    }

    private static void recipes() {
        if (!net.neoforged.fml.ModList.get().isLoaded("convergence")) { log("no pack data here"); return; }
        List<String> l = server(p -> { var out = new ArrayList<String>(); for (var r : p.server.getRecipeManager().getRecipes()) { var s = r.value().getResultItem(p.registryAccess()); if (!s.isEmpty() && BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("fight_club")) out.add(r.id() + ">" + BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()); } return out; });
        l.sort(null); log("recipes: " + l);
        var made = new TreeSet<String>(); l.forEach(s -> made.add(s.substring(s.indexOf('>') + 1)));
        check("made in the pack: " + made, made.equals(new TreeSet<>(List.of("iron_longsword", "diamond_longsword", "netherite_longsword", "stone_spear", "iron_spear", "diamond_spear", "netherite_spear"))));
        Forged.all();
    }

    private static void pictures() {
        String[][] all = {{"fight_club:iron_longsword", "use"}, {"fight_club:iron_spear", "attack"}, {"fight_club:iron_spear", "use"}, {"farmersdelight:iron_knife", "attack"}, {"minecraft:iron_sword", "use"}};
        for (int v = 0; v < 2; v++) { int view = v; run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.values()[view]));
            for (String[] w : all) { if (!has(w[0])) continue; clear(); put(EntityType.HUSK, 1, 0, 4, true); stand(w[0], "", 8); var k = w[1].equals("use") ? mc.options.keyUse : mc.options.keyAttack;
                key(k, true); sleep(900); srv(p -> p.removeAllEffects()); shot("specials_" + view + "_" + w[0].split(":")[1] + "_" + w[1]); key(k, false); sleep(120); shot("specials_" + view + "_" + w[0].split(":")[1] + "_" + w[1] + "_after"); sleep(900); } }
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
    }
}
