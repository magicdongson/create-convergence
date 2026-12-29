package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Climbing 60 blocks of ladder and of scaffolding, up and down: the usual speed first, faster later, no damage, no pull back by the server. */
final class WorldClimb {
    private static final int TALL = 60;
    private static BlockPos o;

    private static double y() { return client(() -> mc.player.getY()); }

    /** Holds the keys until the height is reached; gives seconds, and logs the blocks of each half second. */
    private static double go(String name, double to, Runnable keys, Runnable stop) {
        boolean up = to > y(); double last = y(); long began = System.nanoTime(); List<String> steps = new ArrayList<>();
        run(keys);
        for (int i = 0; i < 70 && (up ? y() < to : y() > to); i++) { sleep(500); double now = y(); steps.add("%.1f".formatted(Math.abs(now - last) * 2)); last = now; }
        double t = (System.nanoTime() - began) / 1e9;
        run(stop);
        log(name + " took %.1f s, blocks each second: ".formatted(t) + steps);
        return t;
    }

    static void main() {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(false); p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); p.removeAllEffects(); p.setHealth(p.getMaxHealth());
            o = p.blockPosition().above(30);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-8, -1, -3), o.offset(8, TALL + 6, 3))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-8, -1, -3), o.offset(8, -1, 3))) p.serverLevel().setBlock(b, Blocks.STONE.defaultBlockState(), 2);
            for (int y = 0; y < TALL; y++) {
                p.serverLevel().setBlock(o.offset(0, y, 1), Blocks.STONE.defaultBlockState(), 2);
                p.serverLevel().setBlock(o.offset(0, y, 0), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH), 2);
                BlockState s = Blocks.SCAFFOLDING.defaultBlockState().setValue(ScaffoldingBlock.DISTANCE, 0).setValue(ScaffoldingBlock.BOTTOM, false);
                p.serverLevel().setBlock(o.offset(5, y, 0), s, 2);
            }
        });
        for (int x : new int[] {0, 5}) {
            String on = x == 0 ? "ladder" : "scaffolding";
            srv(p -> { p.teleportTo(p.serverLevel(), o.getX() + x + .5, o.getY(), o.getZ() + .5, 0, 0); p.setHealth(p.getMaxHealth()); });
            sleep(2500);
            Runnable up = x == 0 ? () -> mc.options.keyUp.setDown(true) : () -> mc.options.keyJump.setDown(true), stop = () -> { mc.options.keyUp.setDown(false); mc.options.keyJump.setDown(false); mc.options.keyShift.setDown(false); };
            double t = go(on + " up", o.getY() + TALL - .5, up, stop);
            check(on + " up in %.1f s, without this it is 25".formatted(t), t > 8 && t < 16);
            sleep(1200);
            double top = y() - o.getY();
            check(on + ": stands at the top or hangs there, at " + "%.1f".formatted(top), top > TALL - 3 && top < TALL + 1.5);
            // back into the shaft, then down
            srv(p -> p.teleportTo(p.serverLevel(), o.getX() + x + .5, o.getY() + TALL - 3, o.getZ() + .5, 0, 0));
            if (x == 5) run(() -> mc.options.keyShift.setDown(true));
            sleep(100);
            t = go(on + " down", o.getY() + 1, x == 0 ? () -> {} : () -> mc.options.keyShift.setDown(true), stop);
            check(on + " down in %.1f s, without this it is 19".formatted(t), t > 5 && t < 13);
            sleep(1500);
            check(on + ": no damage, health " + server(p -> p.getHealth()), server(p -> p.getHealth() >= p.getMaxHealth()));
            check(on + ": server and game agree on the place", Math.abs(server(p -> p.getY()) - y()) < .3);
        }
        // one step at a time stays slow
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0)); sleep(1500);
        double from = y(); run(() -> mc.options.keyUp.setDown(true)); sleep(1000); run(() -> mc.options.keyUp.setDown(false));
        double first = y() - from;
        check("the first second is as slow as ever: %.1f blocks".formatted(first), first > 1.5 && first < 3.2);
    }
}
