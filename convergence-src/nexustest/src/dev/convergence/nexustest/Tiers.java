package dev.convergence.nexustest;

import static dev.convergence.nexustest.Elites.command;
import static dev.convergence.nexustest.NexusTest.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.Blocks;

/** worldtiers: a mob waits for its tier and for darkness, a deed raises the tier and gives the advancement, early deeds are remembered, of a swarm the last one counts. */
final class Tiers {
    private static final int TRIES = 600;
    private static final String HEAVY = "undead_revamp2:theheavy", SWARM = "thaumaturge:taintacle_giant";

    static void main() {
        create();
        close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true);
            p.serverLevel().setDayTime(18000);
            p.setInvulnerable(true);
        });
        sleep(1000);  // the level works out how dark the night is on its next tick
        tier("a new world", 0);
        check("no advancement yet", !advanced(1));
        gate(server(p -> p.blockPosition().offset(20, 0, 0)));
        command("worldtiers set 0");
        tier("set back", 0);
        // a tier reached by command gives its advancement too, and lowering keeps it. Without this the first deed would prove nothing
        command("advancement revoke @a only worldtiers:tier_1");
        check("the advancement of tier 1 is taken back for the test", !advanced(1));
        deeds();
    }

    // ---- who may spawn. Asks the game itself, which asks the mob's own rule and then worldtiers ----
    private static void gate(BlockPos at) {
        int zombies = spawns("minecraft:zombie", MobSpawnType.NATURAL, at), early = spawns(HEAVY, MobSpawnType.NATURAL, at), cage = spawns(HEAVY, MobSpawnType.SPAWNER, at);
        check("tier 0: a Zombie may spawn, " + zombies + " of " + TRIES, zombies > 0);
        check("tier 0: a Heavy may not, " + early + " of " + TRIES, early == 0);
        check("tier 0: a spawner still makes Heavies, " + cage + " of " + TRIES, cage > 0);
        verdict(HEAVY, at, "TIER_TOO_LOW");
        command("worldtiers set 1");
        int now = spawns(HEAVY, MobSpawnType.NATURAL, at);
        check("tier 1: a Heavy may spawn, " + now + " of " + TRIES, now > 0);
        verdict(HEAVY, at, "ALLOWED");
        srv(p -> p.serverLevel().setBlockAndUpdate(at.east(8), Blocks.TORCH.defaultBlockState()));
        until(() -> server(p -> p.serverLevel().getMaxLocalRawBrightness(at, 15) > 0), 3000);
        int lit = spawns(HEAVY, MobSpawnType.NATURAL, at);
        check("tier 1: none within the light of a torch 8 blocks away, " + lit + " of " + TRIES, lit == 0);
        verdict(HEAVY, at, "TOO_BRIGHT");
        srv(p -> p.serverLevel().setBlockAndUpdate(at.east(8), Blocks.AIR.defaultBlockState()));
    }

    private static int spawns(String mob, MobSpawnType how, BlockPos at) {
        return server(p -> {
            var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(mob));
            int n = 0;
            for (int i = 0; i < TRIES; i++) if (SpawnPlacements.checkSpawnRules(type, p.serverLevel(), how, at, p.getRandom())) n++;
            return n;
        });
    }

    private static void verdict(String mob, BlockPos at, String want) {
        String said = command("worldtiers check " + mob + " " + at.getX() + " " + at.getY() + " " + at.getZ());
        check("the command says " + want + ": " + said, said.contains("verdict=" + want + " "));
    }

    // ---- deeds ----
    private static void deeds() {
        srv(p -> dies(p, "undead_revamp2:clogger", 100, false));
        tier("a boss that dies 100 blocks away by itself", 0);

        // the end of the maze, long before its time
        var swarm = server(p -> { Mob[] m = new Mob[3]; for (int i = 0; i < 3; i++) m[i] = put(p, SWARM, 5 + 3 * i); return m; });
        for (int i = 0; i < 3; i++) {
            int n = i;
            srv(p -> { swarm[n].setLastHurtByPlayer(p); die(swarm[n], p); });
            boolean noted = command("worldtiers deed").contains("kill:" + SWARM);
            check("Giant Taintacle " + (i + 1) + " of 3 is dead, deed noted: " + noted, noted == (i == 2));
        }
        tier("a deed of tier 4 done early", 0);

        srv(p -> dies(p, "undead_revamp2:thedungeon", 10, false));
        tier("a boss that dies beside a player", 1);
        shot("tiers_title");
        check("the advancement of tier 1, and not of tier 2", advanced(1) && !advanced(2));
        srv(p -> dies(p, "legendary_monsters:cloud_golem", 100, true));
        tier("a boss killed by a player from far", 2);
        srv(p -> dies(p, "legendary_monsters:withered_abomination", 10, true));
        tier("the next one, and the early deed counts now", 4);
        check("the advancements up to tier 4", advanced(2) && advanced(3) && advanced(4) && !advanced(5));
    }

    /** Puts a boss this high above the player and lets it die. */
    private static void dies(ServerPlayer p, String mob, int up, boolean byPlayer) {
        Mob m = put(p, mob, up);
        if (byPlayer) m.setLastHurtByPlayer(p);
        die(m, byPlayer ? p : null);
    }

    private static Mob put(ServerPlayer p, String mob, int up) {
        Mob m = (Mob) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(mob)).create(p.serverLevel());
        m.moveTo(p.getX(), p.getY() + up, p.getZ(), 0, 0);
        m.setNoAi(true);
        m.setNoGravity(true);
        p.serverLevel().addFreshEntity(m);
        return m;
    }

    /** Straight to the death: how much a boss can take is not the matter here. */
    private static void die(LivingEntity m, ServerPlayer by) {
        m.setHealth(0);
        m.die(by == null ? m.damageSources().generic() : m.damageSources().playerAttack(by));
        m.remove(Entity.RemovalReason.KILLED);
    }

    private static boolean advanced(int n) {
        return server(p -> {
            var a = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("worldtiers", "tier_" + n));
            return a != null && p.getAdvancements().getOrStartProgress(a).isDone();
        });
    }

    private static void tier(String when, int want) {
        String said = command("worldtiers status");
        check(when + ": tier " + want + ", says " + said.replace('\n', ' '), said.contains("World tier " + want + ":"));
    }
}
