package dev.convergence.nexustest;

import static dev.convergence.nexustest.Elites.arena;
import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Undead Revamped and wooden doors: they break none, they still come in where there is a way, and a vanilla Zombie on Hard keeps its rule.
 *  The Zombie is also the proof that a door in this test can fall at all. */
final class Doors {
    /** The mobs of the mod with a goal to break doors, read from registerGoals in its jar. */
    private static final List<String> KINDS = List.of("bomber", "thebeartamer", "thegliter", "thehunter", "theimmortal", "the_moonflower", "thepregnant", "theskeeper", "thesmoker", "thespectre", "thespitter", "theswarmer", "thewolf");
    private static final int WAIT = 45;

    static void main() {
        BlockPos home = arena();
        srv(p -> {
            p.server.setDifficulty(Difficulty.HARD, true);
            p.serverLevel().getGameRules().getRule(GameRules.RULE_MOBGRIEFING).set(true, p.server);
        });
        for (String k : KINDS) {
            int goals = server(p -> { Mob m = put(p, "undead_revamp2:" + k, home.offset(0, 0, 30)); int n = doorGoals(m); m.discard(); return n; });
            check(k + " has no wish to break doors: " + goals, goals == 0);
        }
        String[] kinds = {"minecraft:zombie", "undead_revamp2:thewolf", "undead_revamp2:thehunter", "undead_revamp2:thespitter"};
        for (int i = 0; i < kinds.length; i++) {
            BlockPos o = home.offset(0, 0, 60 + 40 * i);
            Seen s = siege(kinds[i], o, false);
            boolean zombie = i == 0;
            check(kinds[i] + " before a closed door on Hard: the door " + (s.door ? "stands" : "fell") + " after " + s.seconds + " s, it came as close as " + s.near, s.door != zombie);
        }
        Seen s = siege("undead_revamp2:thewolf", home.offset(40, 0, 60), true);
        check("a Wolf finds the open way at the back in " + s.seconds + " s, as close as " + s.near + "; the door " + (s.door ? "stands" : "fell"), s.inside && s.door);
    }

    /** What happened: whether the door stands, whether the mob got in, its smallest distance. */
    private record Seen(boolean door, boolean inside, double near, int seconds) {}

    /** The player waits in a small house, the mob starts before its door. */
    private static Seen siege(String mob, BlockPos o, boolean back) {
        BlockPos door = o.north(2);
        Mob m = server(p -> {
            var l = p.serverLevel();
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y <= 3; y++)
                l.setBlockAndUpdate(o.offset(x, y, z), (y == 3 || Math.abs(x) == 2 || Math.abs(z) == 2 ? Blocks.STONE : Blocks.AIR).defaultBlockState());
            var leaf = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
            l.setBlock(door, leaf, 2);
            l.setBlock(door.above(), leaf.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
            if (back) for (int y = 0; y < 2; y++) l.setBlockAndUpdate(o.offset(0, y, 2), Blocks.AIR.defaultBlockState());
            p.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
            Mob b = put(p, mob, o.north(5));
            if (b instanceof Zombie z) z.setCanBreakDoors(true);  // as those are that the game picks for it
            return b;
        });
        check(mob + " stands before a door", server(p -> p.serverLevel().getBlockState(door).is(Blocks.OAK_DOOR)));
        double near = 99;
        boolean stands = true, inside = false;
        int i = 0;
        for (; i < WAIT * 4 && stands && !(back && inside); i++) {
            sleep(250);
            double[] now = server(p -> {
                p.setHealth(1000);
                p.removeAllEffects();
                if (p.distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 1) p.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
                m.setHealth(m.getMaxHealth());
                m.setTarget(p);
                boolean in = Math.abs(m.getX() - o.getX() - 0.5) < 1.5 && Math.abs(m.getZ() - o.getZ() - 0.5) < 1.5;
                return new double[]{m.distanceTo(p), p.serverLevel().getBlockState(door).is(Blocks.OAK_DOOR) ? 1 : 0, in ? 1 : 0};
            });
            near = Math.min(near, now[0]);
            stands = now[1] == 1;
            inside |= now[2] == 1;
        }
        srv(p -> m.discard());
        return new Seen(stands, inside, Math.round(near * 10) / 10.0, i / 4);
    }

    private static Mob put(ServerPlayer p, String mob, BlockPos at) {
        Mob m = (Mob) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(mob)).create(p.serverLevel());
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        m.setPersistenceRequired();
        p.serverLevel().addFreshEntity(m);
        return m;
    }

    private static int doorGoals(Mob m) { return (int) m.goalSelector.getAvailableGoals().stream().filter(g -> g.getGoal() instanceof BreakDoorGoal).count(); }
}
