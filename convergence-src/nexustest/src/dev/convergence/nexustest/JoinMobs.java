package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;

/** What the mobs area still has to show in the whole pack, one world for each: its own test, a lantern on the page of the slots, its quests, fire of mobs between real trees, the reservoir, the claws. --part a+b runs only those. */
final class JoinMobs {
    private interface Area { void main() throws Throwable; }
    private static final String PART = System.getProperty("nexustest.part", "");
    private static void area(String name, String part, Area a) {
        if (!PART.isEmpty() && !List.of(PART.split("\\+")).contains(name)) return;
        int p = passed, f = failed; long t = System.currentTimeMillis(); log("AREA " + name);
        WORLD = "nexustest_" + name; System.setProperty("nexustest.part", part);
        try { a.main(); } catch (Throwable x) { check(name + " ran to its end: " + x, false); x.printStackTrace(); }
        log("SUM " + name + " " + (passed - p) + " passed, " + (failed - f) + " failed, " + (System.currentTimeMillis() - t) / 1000 + " s");
        try {
            run(() -> { mc.options.keyUse.setDown(false); mc.options.keyAttack.setDown(false); if (mc.screen != null) mc.screen.onClose(); });
            if (client(() -> mc.level != null)) Lan.disconnect();
        } catch (Throwable x) { log("leaving the world: " + x); }
    }
    static void main() {
        area("mobs", "", Mobs::main);
        area("quests", "", JoinQuests::main);
        area("lantern", "", JoinMobs::lantern);
        area("trees", "", JoinMobs::trees);
        area("reservoir", "", Reservoir::main);
        area("claws", "swings", Blades::main);
    }

    private static void lantern() {
        create(); close();
        Mobs.belt("minecraft:lantern"); sleep(1500);
        check("Nexus opens", open()); check("the page of the slots is there", tab("accessories"));
        int s = start(NexusMenu.G_CURIOS), n = client(() -> menu().group(NexusMenu.G_CURIOS).size()); String at = "";
        for (int i = 0; i < n; i++) if (sat(s + i).is(net.minecraft.world.item.Items.LANTERN)) at += i + " ";
        check("the lantern lies in a slot of the page: " + at + "of " + n, !at.isEmpty());
        shot("lantern_page"); close();
    }

    /** Mobs that throw fire, awake and angry, between grown oaks and spruces on grass. */
    private static void trees() {
        Mobs.home = Elites.arena(); BlockPos h = Mobs.home;
        Mobs.command("gamerule doMobSpawning false"); Mobs.command("weather clear 1000000"); Mobs.command("time set noon");
        Mobs.command("fill %d %d %d %d %d %d grass_block".formatted(h.getX() - 14, h.getY() - 1, h.getZ() - 14, h.getX() + 14, h.getY() - 1, h.getZ() + 14));
        for (int x = -12; x <= 12; x += 6) for (int z = -12; z <= 12; z += 6) if (x != 0 || z != 0) Mobs.command("place feature minecraft:%s %d %d %d".formatted((x + z) % 12 == 0 ? "oak" : "spruce", h.getX() + x, h.getY(), h.getZ() + z));
        int logs = server(p -> { int k = 0; for (BlockPos b : BlockPos.betweenClosed(h.offset(-16, 0, -16), h.offset(16, 14, 16))) if (p.serverLevel().getBlockState(b).is(net.minecraft.tags.BlockTags.LOGS)) k++; return k; });
        check("trees stand around: " + logs + " logs", logs > 60);
        for (String id : List.of("minecraft:blaze", "minecraft:ghast", "irons_spellbooks:pyromancer")) {
            Mobs.clear(); srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setInvulnerable(true); });
            for (int i = 0; i < 2; i++) Mobs.spawn(id, 9, i * 6 - 3, MobSpawnType.EVENT, e -> { if (e instanceof Mob m) m.setPersistenceRequired(); });
            int most = 0;
            for (long end = System.currentTimeMillis() + 20000; System.currentTimeMillis() < end; sleep(250)) {
                srv(p -> { for (Mob m : p.serverLevel().getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(h).inflate(40))) m.setTarget(p); });
                most = Math.max(most, Mobs.burning());
            }
            shot("trees_" + id.substring(id.indexOf(':') + 1));
            check(id + " between trees lights nothing: " + most, most == 0);
        }
        Mobs.command("kill @e[type=!player]"); Mobs.command("setblock %d %d %d fire".formatted(h.getX() + 5, h.getY(), h.getZ() + 6)); sleep(300);
        check("fire set by a player's command stays possible: " + Mobs.burning(), Mobs.burning() > 0);
    }
}
