package dev.convergence.nexustest;

import static dev.convergence.nexustest.Elites.*;
import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** The seven elites that are on trial: each move once, wind-ups, the answers a player has, drops. --part takes one, for example --part rift_stalker. */
final class TrialElites {
    static void main() {
        BlockPos home = arena();
        String part = System.getProperty("nexustest.part", "");
        var all = new java.util.LinkedHashMap<String, java.util.function.Consumer<BlockPos>>();
        all.put("packleader", TrialElites::packleader);
        all.put("cinder_herald", TrialElites::herald);
        all.put("hexbound_cantor", TrialElites::cantor);
        all.put("unblinking_guardian", TrialElites::guardian);
        all.put("rift_stalker", TrialElites::stalker);
        all.put("gale_tyrant", TrialElites::tyrant);
        all.put("tide_reaver", TrialElites::reaver);
        check("an elite is called " + part, part.isEmpty() || all.containsKey(part));
        // each on ground of its own, so nothing is left over from the one before
        int i = 0;
        for (var a : all.entrySet()) if (part.isEmpty() || part.equals(a.getKey())) {
            BlockPos at = home.offset(48 * i++, 0, 0);
            srv(p -> p.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5));
            sleep(2000);
            a.getValue().accept(at);
        }
    }

    private static void packleader(BlockPos home) {
        Mob m = call("packleader", home.offset(0, 0, 6));
        List<Mob> wolves = server(p -> guards(p, m));
        check("a Packleader with " + wolves.size() + " wolves, " + server(p -> signsOf(m).size()) + " banner, " + m.getMaxHealth() + " health", server(p -> signsOf(m).size()) == 1 && wolves.size() == 2 && m.getMaxHealth() == 90);
        shot("elite_packleader");
        fight(home, "horn");
        int up = longest("horn:windup");
        check("the wind-up of the horn lasts " + up + " ticks", up >= 20);
        check("it does not hit during its wind-up", !HITS.contains("early"));
        boolean again = until(() -> server(p -> { p.setHealth(1000); m.setTarget(p); return phase(m).equals("horn:windup"); }), 20000);
        srv(p -> strike(p, m, 2));
        sleep(150);
        check("a hit breaks the horn off, now: '" + server(p -> phase(m)) + "'", again && !server(p -> phase(m)).startsWith("horn"));
        // six blocks away, for a charge that starts beside its prey is over in the same tick
        srv(p -> { SEEN.clear(); HITS.clear(); follow(m); p.teleportTo(m.getX(), m.getY(), m.getZ() + 6); m.setTarget(p); Mob w = wolves.get(0); w.setHealth(1); w.invulnerableTime = 0; w.hurt(p.damageSources().playerAttack(p), 200); });
        boolean hit = until(() -> server(p -> { p.setHealth(1000); m.setTarget(p); return HITS.stream().anyMatch(h -> h.startsWith("own")) || seen(p, "grief:active") && phase(m).isEmpty(); }), 10000);
        int cry = longest("grief:windup"), run = longest("grief:active");
        check("a dead wolf makes it wind up for " + cry + " ticks and charge for " + run + ", hits: " + HITS, hit && cry >= 20 && run > 0 && HITS.stream().anyMatch(h -> h.startsWith("own")));
        List<String> got = kill(m);
        check("its drops: " + got, got.contains("undead_revamp2:bostroxingot") && got.contains("undead_revamp2:huntereye") && got.stream().anyMatch(i -> i.startsWith("thaumaturge:loot_bag_")));
        srv(p -> wolves.forEach(net.minecraft.world.entity.Entity::discard));
    }

    private static void herald(BlockPos home) {
        Mob m = call("cinder_herald", home.offset(0, 0, 8));
        check("a Cinder Herald, " + m.getMaxHealth() + " health, " + server(p -> signs(p)) + " rods", m.getMaxHealth() == 80 && server(p -> signs(p)) == 4);
        shot("elite_herald");
        float[] took = server(p -> {
            var arrow = new Arrow(p.serverLevel(), p, new ItemStack(Items.ARROW), null);
            float before = wound(p, m, p.damageSources().arrow(arrow, p));
            var ball = new Snowball(p.serverLevel(), p);
            float snow = wound(p, m, p.damageSources().thrown(ball, p));
            return new float[]{before, snow, wound(p, m, p.damageSources().arrow(arrow, p))};
        });
        check("an arrow takes " + took[0] + ", a snowball " + took[1] + ", then an arrow " + took[2], took[0] == 0 && took[1] > 0 && took[2] > 0);
        sleep(300);
        shot("elite_herald_open");
        fight(home, "fall");
        int up = longest("fall:windup"), all = longest("fall:active");
        check("the wind-up of the fall lasts " + up + " ticks", up >= 20);
        check("fall and stun last " + all + " ticks", all >= 60);
        check("who stays on the mark is hit: " + HITS, HITS.stream().anyMatch(h -> h.startsWith("own")));
        check("it does not hit during its wind-up", !HITS.contains("early"));
        List<String> got = kill(m);
        check("its drops: " + got, got.contains("irons_spellbooks:cinder_essence") && got.stream().anyMatch(i -> i.startsWith("thaumaturge:loot_bag_")));
        sleep(2000);
        check("the rods are gone with it", server(p -> signs(p)) == 0);
    }

    private static void cantor(BlockPos home) {
        Mob m = call("hexbound_cantor", home.offset(0, 0, 6));
        List<Mob> dead = server(p -> guards(p, m));
        check("a Hexbound Cantor with " + dead.size() + " dead, " + bones(m) + " bones, " + m.getMaxHealth() + " health", dead.size() == 2 && bones(m) == 3 && m.getMaxHealth() == 90);
        shot("elite_cantor");
        float[] took = server(p -> {
            m.setNoAi(true);
            var spell = p.damageSources().indirectMagic(p, p);
            var sword = p.damageSources().playerAttack(p);
            return new float[]{wound(p, m, spell), wound(p, m, sword), wound(p, m, sword), wound(p, m, spell), wound(p, m, sword), wound(p, m, spell)};
        });
        check("a spell takes " + took[0] + ", with one bone left " + took[3] + ", with none " + took[5] + "; a sword " + took[1], took[0] == 0 && took[3] == 0 && took[5] > 0 && took[1] > 0);
        sleep(300);
        check("no bone is seen then: " + bones(m), bones(m) == 0);
        check("they grow back", until(() -> bones(m) == 3, 12000));
        srv(p -> m.setNoAi(false));
        // its dead stand still, eight blocks to each side
        srv(p -> { for (int k = 0; k < 2; k++) { dead.get(k).setNoAi(true); dead.get(k).teleportTo(m.getX() + (k == 0 ? 8 : -8), m.getY(), m.getZ()); } });
        var spots = server(p -> dead.stream().map(d -> d.position()).toList());
        srv(p -> { SEEN.clear(); HITS.clear(); follow(m); });
        boolean swapped = until(() -> server(p -> {
            p.setHealth(1000);
            p.removeAllEffects();
            m.setTarget(p);
            return seen(p, "exchange:windup") && spots.stream().anyMatch(at -> at.distanceTo(m.position()) < 2) && dead.stream().anyMatch(d -> spots.stream().allMatch(at -> at.distanceTo(d.position()) > 2));
        }), 40000);
        windup("exchange");
        check("it changes places with one of its dead", swapped);
        drops(m, "irons_spellbooks:blank_rune", "irons_spellbooks:scroll");
        srv(p -> dead.forEach(net.minecraft.world.entity.Entity::discard));
    }

    private static void guardian(BlockPos home) {
        Mob m = call("unblinking_guardian", home.offset(0, 0, 8));
        check("an Unblinking Guardian, " + m.getMaxHealth() + " health, " + server(p -> signs(p)) + " eyes", m.getMaxHealth() == 140 && server(p -> signs(p)) == 3);
        shot("elite_guardian");
        fight(home, "gaze");
        windup("gaze");
        List<Float> own = server(p -> HITS.stream().filter(h -> h.startsWith("own ")).map(h -> Float.parseFloat(h.substring(4))).toList());
        check("its gaze grows: " + own, own.contains(2F) && own.contains(10F));
        // a wall between the two while it looks
        boolean looks = until(() -> server(p -> { p.setHealth(1000); p.removeAllEffects(); m.setTarget(p); return phase(m).equals("gaze:active"); }), 40000);
        srv(p -> wall(p, m, Blocks.STONE));
        sleep(400);
        String now = server(p -> phase(m));
        check("a wall ends the gaze, now: '" + now + "'", looks && !now.startsWith("gaze"));
        srv(p -> wall(p, m, Blocks.AIR));
        fight(home, "second_mouth");
        windup("second_mouth");
        check("the second mouth hits who stands still: " + HITS, HITS.contains("own 10.0"));
        drops(m, "thaumaturge:eldritch_eye");
    }

    private static void stalker(BlockPos home) {
        Mob m = call("rift_stalker", home.offset(0, 0, 6));
        check("a Rift Stalker, " + m.getMaxHealth() + " health, " + bones(m) + " flowers", m.getMaxHealth() == 140 && bones(m) == 2);
        boolean two = until(() -> server(p -> { p.setHealth(1000); m.setTarget(p); return anchors(p).size() == 2; }), 8000);
        check("two anchors stand beside it", two);
        shot("elite_stalker");
        float healed = server(p -> { m.setHealth(50); return 0F; });
        sleep(2500);
        healed = server(p -> m.getHealth()) - 50;
        check("they heal it: " + healed + " in 2.5 s", healed >= 4);
        fight(home, "leap");
        windup("leap");
        // its bite
        double[] moved = {0};
        boolean traded = until(() -> server(p -> {
            p.setHealth(1000); p.removeAllEffects(); m.setTarget(p);
            var before = p.position();
            if (!phase(m).isEmpty()) return false;
            p.teleportTo(m.getX(), m.getY(), m.getZ() + 1.5);
            before = p.position();
            p.invulnerableTime = 0;
            m.doHurtTarget(p);
            moved[0] = p.position().distanceTo(before);
            return moved[0] > 2;
        }), 20000);
        check("its bite sends the player to an anchor, " + moved[0] + " blocks away", traded);
        srv(p -> { for (var a : anchors(p)) p.attack(a); });
        sleep(300);
        check("one blow breaks each anchor, flowers on it: " + bones(m), server(p -> anchors(p).isEmpty()) && bones(m) == 0);
        sleep(1500);
        srv(p -> m.setHealth(50));
        sleep(2500);
        float bite = server(p -> wound(p, m, p.damageSources().playerAttack(p)));
        check("a blow hurts it although it carries a sign: " + bite, bite > 0);
        check("then it no longer heals: " + server(p -> m.getHealth()), server(p -> m.getHealth()) <= 50);
        drops(m, "legendary_monsters:infected_chorus_fruit", "legendary_monsters:enderitium_gem");
    }

    private static void tyrant(BlockPos home) {
        Mob m = call("gale_tyrant", home.offset(0, 6, 8));
        check("a Gale Tyrant, " + m.getMaxHealth() + " health, " + m.getBbWidth() + " wide", m.getMaxHealth() == 120 && m.getBbWidth() > 1.8);
        srv(p -> m.setTarget(null));
        check("it hunts a player without sky metal", until(() -> server(p -> m.getTarget() == p), 5000));
        shot("elite_tyrant");
        fight(home, "plume_ring");
        windup("plume_ring");
        check("the middle of the ring is safe: " + HITS, !HITS.contains("own 8.0"));
        rings(m);
        boolean rains = until(() -> server(p -> { p.setHealth(1000); if (phase(m).equals("plume_ring:windup")) { ring = p.position(); return true; } return false; }), 40000);
        srv(p -> { HITS.clear(); follow(m); });
        until(() -> server(p -> { if (phase(m).equals("plume_ring:active")) p.teleportTo(ring.x + 4, ring.y, ring.z); p.setHealth(1000); return HITS.contains("own 8.0"); }), 5000);
        check("in the ring the feathers hurt: " + HITS, rains && HITS.contains("own 8.0"));
        brokenChest();
        fight(home, "slipstream");
        windup("slipstream");
        srv(p -> m.teleportTo(p.getX(), p.getY(), p.getZ() + 2));
        drops(m, "upfall:duskwing_plume");
    }

    /** Six rings against a player who does nothing: who stood still when it began is not hit. Writes down what went before and how far the player still slid. */
    private static void rings(Mob m) {
        int hit = 0, times = 6;
        for (int i = 0; i < times; i++) {
            var from = new net.minecraft.world.phys.Vec3[1];
            String[] before = {"", ""};
            boolean began = until(() -> server(p -> {
                p.setHealth(1000); p.removeAllEffects(); m.setTarget(p);
                String now = phase(m);
                if (now.equals("plume_ring:windup")) { from[0] = p.position(); HITS.clear(); follow(m); return true; }
                if (!now.isEmpty()) { before[0] = now; before[1] = "" + p.level().getGameTime(); }
                return false;
            }), 30000);
            String how = began ? server(p -> before[0] + (before[1].isEmpty() ? "" : " " + (p.level().getGameTime() - Long.parseLong(before[1])) + " ticks ago") + ", speed " + p.getKnownMovement()) : "";
            until(() -> server(p -> { p.setHealth(1000); return !phase(m).startsWith("plume_ring"); }), 8000);
            double slid = began ? server(p -> p.position().subtract(from[0]).horizontalDistance()) : -1;
            log("ring " + (i + 1) + ": began " + began + ", before it " + how + ", slid " + slid + ", " + HITS);
            if (!began || HITS.contains("own 8.0")) hit++;
        }
        check("a player who does nothing is safe in the middle of the ring, hit in " + hit + " of " + times, hit == 0);
    }

    /** The same hit of 10 on a whole and on a broken chest. The second number is only written down: it belongs to Legendary Survival Overhaul. */
    private static void brokenChest() {
        var chest = sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.CHEST;
        var weak = sfiomn.legendarysurvivaloverhaul.registry.MobEffectRegistry.VULNERABILITY;
        float sound = server(p -> { p.invulnerableTime = 0; p.hurt(p.damageSources().generic(), 10); return took; });
        whole = false;
        boolean broken = until(() -> server(p -> {
            sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.hurtBodyPart(p, chest, 10000);
            return p.hasEffect(weak);
        }), 5000);
        float hurt = server(p -> { p.invulnerableTime = 0; p.hurt(p.damageSources().generic(), 10); return took; });
        whole = true;
        check("a hit of 10 on a player without a helmet and with whole limbs: " + sound, sound == 10);
        log("with a broken chest (Vulnerability " + broken + ") a hit of 10 becomes " + hurt);
        sleep(300);
    }

    /** In a basin, then on land. */
    private static void reaver(BlockPos home) {
        srv(p -> { for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) for (int y = 0; y < 6; y++)
            p.serverLevel().setBlock(home.offset(x, y, z), (Math.abs(x) == 14 || Math.abs(z) == 14 ? Blocks.BARRIER : Blocks.WATER).defaultBlockState(), 2); });
        sleep(1000);
        Mob m = call("tide_reaver", home.offset(0, 1, 5));
        check("a Tide Reaver, " + m.getMaxHealth() + " health, " + server(p -> signs(p)) + " corals", m.getMaxHealth() == 180 && server(p -> signs(p)) == 4);
        shot("elite_reaver");
        double swim = coral(m);
        check("the corals circle at " + swim + " above its feet in the water", Math.abs(swim - 1.1) < 0.2);
        float wet = server(p -> wound(p, m, p.damageSources().playerAttack(p)));
        double[] way = {0, 0};
        srv(p -> { HITS.clear(); SEEN.clear(); follow(m); });
        boolean[] swims = {false, false};
        boolean pulls = until(() -> server(p -> {
            p.setHealth(1000); p.setAirSupply(p.getMaxAirSupply()); m.setTarget(p);
            if (phase(m).equals("undertow:active")) {
                if (way[0] == 0) { way[0] = way[1] = p.distanceTo(m); swims[0] = p.isInWater(); swims[1] = m.isInWater(); }
                way[1] = Math.min(way[1], p.distanceTo(m));
                return way[1] < way[0] - 3;
            }
            if (way[0] > 0) return true;  // the pull is over, and the check says how far it got
            aside(p, m, home);
            return false;
        }), 60000);
        int up = longest("undertow:windup");
        check("the undertow pulls a swimmer from " + way[0] + " to " + way[1] + "; in water: player " + swims[0] + ", Reaver " + swims[1] + "; wind-up " + up + " ticks", pulls && way[1] < way[0] - 3 && up >= 20);
        srv(p -> { HITS.clear(); SEEN.clear(); follow(m); });
        boolean thrown = until(() -> server(p -> {
            p.setHealth(1000); p.setAirSupply(p.getMaxAirSupply()); m.setTarget(p);
            if (phase(m).isEmpty()) aside(p, m, home);
            return HITS.contains("own 14.0");
        }), 60000);
        check("the harpoon hits: " + HITS, thrown);
        windup("harpoon");
        // on land
        srv(p -> { m.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 20.5); p.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 23.5); });
        sleep(2500);
        double stands = coral(m);
        check("and at " + stands + " on land", Math.abs(stands - 1.1) < 0.2);
        float dry = server(p -> wound(p, m, p.damageSources().playerAttack(p)));
        check("a blow takes " + wet + " in the water and " + dry + " on land", dry > wet * 1.2);
        drops(m, "cataclysm:lacrima");
    }

    /** Eight blocks from it, towards the side of the basin with more room. */
    private static void aside(ServerPlayer p, Mob m, BlockPos home) { p.teleportTo(m.getX() + (m.getX() > home.getX() ? -8 : 8), home.getY() + 2, m.getZ()); }

    private static volatile net.minecraft.world.phys.Vec3 ring;

    private static void windup(String move) {
        int up = longest(move + ":windup");
        check("the wind-up of " + move + " lasts " + up + " ticks", up >= 20);
        check("it does not hit during its wind-up", !HITS.contains("early"));
    }

    private static void drops(Mob m, String... wanted) {
        List<String> got = kill(m);
        check("its drops: " + got, got.containsAll(List.of(wanted)) && got.stream().anyMatch(i -> i.startsWith("thaumaturge:loot_bag_")));
        check("what belongs to it is gone with it", until(() -> server(p -> signs(p) == 0 && anchors(p).isEmpty()), 15000));
    }

    /** Blocks on it that are whole. */
    private static int bones(Mob m) {
        return server(p -> (int) p.serverLevel().getEntitiesOfClass(Display.class, m.getBoundingBox().inflate(4), d -> d.getPersistentData().getBoolean("worldtiers:sign")).stream().filter(d -> !d.saveWithoutId(new CompoundTag()).getCompound("block_state").getString("Name").equals("minecraft:air")).count());
    }

    /** How high above its feet the middle of the first block is drawn. */
    private static double coral(Mob m) {
        return server(p -> signsOf(m).stream().findFirst().map(d -> {
            var shape = d.saveWithoutId(new CompoundTag()).getCompound("transformation");
            return d.getY() - m.getY() + shape.getList("translation", 5).getFloat(1) + shape.getList("scale", 5).getFloat(1) / 2;
        }).orElse(-99.0));
    }

    static List<Interaction> anchors(ServerPlayer p) { return p.serverLevel().getEntitiesOfClass(Interaction.class, p.getBoundingBox().inflate(32), x -> x.getPersistentData().getBoolean("worldtiers:prop")); }

    /** A wall across the middle between the two. */
    private static void wall(ServerPlayer p, Mob m, net.minecraft.world.level.block.Block of) {
        if (of != Blocks.AIR) wallAt = BlockPos.containing(p.position().add(m.position()).scale(0.5));
        for (int x = -4; x <= 4; x++) for (int y = -1; y < 5; y++) for (int z = 0; z < 1; z++) {
            BlockPos at = wallAt.offset(x, y, z);
            if (at.getY() >= p.blockPosition().getY()) p.serverLevel().setBlockAndUpdate(at, of.defaultBlockState());
        }
    }

    private static boolean seen(ServerPlayer p, String phase) { return SEEN.stream().anyMatch(x -> x.phase().equals(phase)); }

    private static volatile BlockPos wallAt;

    static float wound(ServerPlayer p, LivingEntity m, net.minecraft.world.damagesource.DamageSource by) {
        float before = m.getHealth();
        m.invulnerableTime = 0;
        m.hurt(by, 6);
        float lost = before - m.getHealth();
        m.setHealth(before);
        return lost;
    }

    private static String phase(Mob m) { return m.getPersistentData().getString("worldtiers:phase"); }
}
