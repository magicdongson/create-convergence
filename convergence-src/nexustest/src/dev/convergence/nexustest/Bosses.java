package dev.convergence.nexustest;

import static dev.convergence.nexustest.Elites.arena;
import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** The values of EQUIPMENT-011 in the game: health of all eight Cataclysm bosses, then for one boss the hit limit, the limit per second and how long a fight lasts.
 *  Which one says --part, for example --part ignis; without it the Harbinger, with --part all every one.
 *  Cataclysm drains its limit only while the boss has its AI, so nothing here switches that off. */
final class Bosses {
    /** hit and second: the limits. wake: the item in the hand of who wakes it, "" for a bare hand, null if it needs no waking. sea: it can only be hurt in water. */
    private record Boss(String id, double health, double hit, double second, String wake, boolean sea) {}

    /** Numbers from docs/progression-rework/equipment/cataclysm-limits.tsv, waking and water read from the classes in the jar of Cataclysm 3.33. */
    private static final List<Boss> ALL = List.of(
            new Boss("the_harbinger", 702, 24, 24, "minecraft:nether_star", false),
            new Boss("the_leviathan", 800, 24, 24, null, true),
            new Boss("ignis", 810, 24, 24, null, false),
            new Boss("maledictus", 840, 26, 26, null, false),
            new Boss("scylla", 780, 28, 26, "", false),
            new Boss("ender_guardian", 466.2, 32, 26, null, false),
            new Boss("ancient_remnant", 810, 30, 28, "cataclysm:necklace_of_the_desert", false),
            new Boss("netherite_monstrosity", 960, 32, 30, null, false));
    /** The goal for the length of a fight, EQUIPMENT.md section 3. */
    private static final int SHORT = 45, LONG = 75, LONGEST = 150 * 20;

    private static volatile Mob boss;
    /** What reaches the boss after its limits and before its armor, since it was last set to 0. */
    private static float let;
    private static volatile Fight fight;
    private static final java.util.Set<String> slept = new java.util.HashSet<>();

    static void main() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Bosses::damage);
        NeoForge.EVENT_BUS.addListener(Bosses::tick);
        NeoForge.EVENT_BUS.addListener(Bosses::struck);
        BlockPos home = arena();
        for (Boss b : ALL) {
            float has = server(p -> { Mob m = make(p, b.id); float h = m.getMaxHealth(); m.discard(); return h; });
            check(b.id + " has " + has + " health, wanted " + b.health, Math.abs(has - b.health) < 0.6);
        }
        String part = System.getProperty("nexustest.part", ""), only = part.isEmpty() ? "the_harbinger" : part;
        var chosen = ALL.stream().filter(b -> only.equals("all") || b.id.equals(only)).toList();
        check("a boss is called " + only, !chosen.isEmpty());
        for (Boss b : chosen) {
            if (b.sea) sea(home);
            limits(b, home);
            fight(b, home, "a player who dodges everything", true);
            fight(b, home, "a player whom everything hits", false);
        }
    }

    /** A basin of water, 8 deep, on top of the ground. */
    private static void sea(BlockPos home) {
        srv(p -> {
            for (int x = -21; x <= 21; x++) for (int z = -21; z <= 21; z++) for (int y = 0; y < 8; y++)
                p.serverLevel().setBlock(home.offset(x, y, z), (Math.abs(x) == 21 || Math.abs(z) == 21 ? Blocks.BARRIER : Blocks.WATER).defaultBlockState(), 2);
        });
        sleep(1000);
    }

    // ---- the limits ----
    private static void limits(Boss b, BlockPos home) {
        Mob m = wake(b, home);
        float[] two = {0, 0, 0};
        // some block or cannot be hurt for a moment, so more than one try
        for (int i = 0; i < 60 && two[0] == 0; i++) {
            two = server(p -> {
                m.setHealth(m.getMaxHealth());
                float first = blow(p, m), armored = m.getMaxHealth() - m.getHealth(), second = blow(p, m);
                return new float[]{first, armored, second};
            });
            if (two[0] == 0) sleep(200);
        }
        check(b.id + ": of a hit of 1000 the limit lets " + two[0] + " through, " + two[1] + " after armor; wanted " + b.hit, Math.abs(two[0] - b.hit) < 0.1 && two[1] > 0 && two[1] <= b.hit);
        check(b.id + ": a second hit in the same tick: " + two[2], two[2] <= 0.2F);
        // hits of 1000 every tick for ten seconds: more than any gear. The first fills the limit, and from then on only what drains can come through.
        sleep(2500);
        srv(p -> { let = 0; fight = new Fight(m, home, true, 200, true); });
        Fight f = await();
        double rate = (let - b.hit) / 10;
        check(b.id + ": without pause it takes " + rate + " a second, wanted " + b.second + ", " + f.refused + " of 200 hits were refused", f.ticks == 200 && Math.abs(rate - b.second) <= 2);
        srv(p -> { boss = null; m.discard(); });
    }

    /** One hit of 1000. Returns what the limits let through. */
    private static float blow(ServerPlayer p, Mob m) {
        float before = let;
        m.invulnerableTime = 0;
        m.hurt(p.damageSources().playerAttack(p), 1000);
        return let - before;
    }

    // ---- the fight ----
    private static void fight(Boss b, BlockPos home, String who, boolean dodge) {
        Mob m = wake(b, home);
        srv(p -> {
            var sword = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("upfall:levitite_sword")));
            sword.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 5);
            p.setItemInHand(InteractionHand.MAIN_HAND, sword);
            let = 0;
            fight = new Fight(m, home, dodge, LONGEST, false);
        });
        sleep(4000);
        shot("boss_" + b.id + (dodge ? "" : "_hit"));
        Fight f = await();
        double s = f.ticks / 20.0;
        String said = String.format(Locale.ROOT, "%s against %s: %.1f s, %d hits, %.1f a hit before armor, healed %.0f (%.1f a second), %d hits on the player for %.0f", b.id, who, s, f.hits, let / Math.max(1, f.hits), f.healed, f.healed / Math.max(0.05, s), f.struck, f.pain);
        log("levitite sword with Sharpness V, " + said);
        if (dodge) check("the fight lasts " + SHORT + " to " + LONG + " s without a pause in hits. " + said, f.won && s >= SHORT && s <= LONG);
        else {
            check("it falls although its hits land. " + said, f.won);
            check("the player was really hit, " + f.struck + " times", f.struck > 0);
        }
        srv(p -> { boss = null; if (!m.isRemoved()) m.discard(); });
        sleep(1500);
    }

    /** One stretch of fighting, counted in server ticks. */
    private static final class Fight {
        final Mob foe;
        final BlockPos home;
        final boolean dodge, flood;
        final int most;
        int ticks, hits, refused, struck;
        float healed, last, pain;
        volatile boolean over;
        boolean won;

        Fight(Mob foe, BlockPos home, boolean dodge, int most, boolean flood) {
            this.foe = foe;
            this.home = home;
            this.dodge = dodge;
            this.most = most;
            this.flood = flood;
            last = foe.getHealth();
        }

        void tick(ServerPlayer p) {
            if (foe.getHealth() > last) healed += foe.getHealth() - last;
            if (foe.isDeadOrDying() || foe.isRemoved() || ticks >= most) { won = foe.isDeadOrDying(); over = true; return; }
            ticks++;
            p.setHealth(p.getMaxHealth());
            p.removeAllEffects();
            p.fallDistance = 0;
            p.setAirSupply(p.getMaxAirSupply());
            foe.setTarget(p);
            double dx = p.getX() - foe.getX(), dz = p.getZ() - foe.getZ();
            // who dodges stays close; the other one stands where missiles and beams reach. The sword strikes from there too, attack() asks for no distance
            double far = dodge ? 1.5 : 7;
            if (Math.abs(Math.sqrt(dx * dx + dz * dz) - far) > 1.5 || Math.abs(p.getY() - home.getY()) > 2) p.teleportTo(foe.getX() + far, home.getY(), foe.getZ());
            if (flood) {
                foe.setHealth(foe.getMaxHealth());  // no new phase, some cannot be hurt while it begins
                if (blow(p, foe) == 0) refused++;
            } else if (p.getAttackStrengthScale(0.5F) >= 1) { p.attack(foe); hits++; }
            last = foe.getHealth();
        }
    }

    private static Fight await() {
        Fight f = fight;
        until(() -> f.over, 400_000);
        srv(p -> fight = null);
        return f;
    }

    // ---- tools ----
    private static Mob make(ServerPlayer p, String id) { return (Mob) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("cataclysm", id)).create(p.serverLevel()); }

    /** Puts the boss into the world and wakes it as a player does. */
    private static Mob wake(Boss b, BlockPos home) {
        Mob m = server(p -> {
            p.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
            Mob x = make(p, b.id);
            if (b.wake != null) {  // the structures hold it asleep, a new one is awake
                var tag = x.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                for (String s : List.of("Is_Act", "Act", "has_necklace")) tag.putBoolean(s, false);
                x.load(tag);
            }
            x.moveTo(home.getX() + 0.5, home.getY() + (b.sea ? 2 : 0), home.getZ() + 4.5, 180, 0);
            p.serverLevel().addFreshEntity(x);
            return x;
        });
        sleep(500);
        srv(p -> boss = m);
        if (b.wake != null) {
            float asleep = server(p -> blow(p, m));
            if (asleep != 0 || slept.add(b.id)) check(b.id + ": asleep nothing hurts it: " + asleep, asleep == 0);
            srv(p -> {
                p.setItemInHand(InteractionHand.MAIN_HAND, b.wake.isEmpty() ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(b.wake))));
                m.interact(p, InteractionHand.MAIN_HAND);
            });
        } else srv(p -> blow(p, m));  // the Netherite Monstrosity wakes by a hit
        sleep(6000);
        srv(p -> { m.setTarget(p); m.setHealth(m.getMaxHealth()); });
        return m;
    }

    private static void damage(LivingIncomingDamageEvent e) {
        Fight f = fight;
        if (e.getEntity() == boss) let += e.getAmount();
        else if (f != null && f.dodge && e.getEntity() instanceof ServerPlayer) e.setCanceled(true);
    }

    private static void struck(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e) {
        Fight f = fight;
        if (f == null || !(e.getEntity() instanceof ServerPlayer) || e.getNewDamage() <= 0) return;
        f.struck++;
        f.pain += e.getNewDamage();
    }

    private static void tick(ServerTickEvent.Post e) {
        Fight f = fight;
        if (f != null && !f.over && !e.getServer().getPlayerList().getPlayers().isEmpty()) f.tick(e.getServer().getPlayerList().getPlayers().get(0));
    }
}
