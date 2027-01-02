package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Funnels and the others Offgrid refused, placed by a survival player on a server that is another program. --server FOLDER --own-server */
final class B7Online {
    static final BlockPos ON = new BlockPos(0, 201, 3);

    static void main() {
        hear("hosting");
        connect("joined the dedicated server");
        console("op Guest", "gamerule doMobSpawning false", "time set noon", "gamemode survival Guest", "effect give Guest minecraft:resistance infinite 4 true", "effect give Guest minecraft:fire_resistance infinite 0 true", "forceload add -16 -16 16 16", "fill -8 199 -8 8 199 8 smooth_stone", "fill -8 200 -8 8 206 8 air", "tp Guest 0.5 200 0.5 0 0", "setblock 0 201 3 stone");
        check("the player stands there", until(() -> client(() -> !mc.level.getBlockState(ON).isAir()), 20000)); close(); sleep(4000);
        for (String id : List.of("create:andesite_funnel", "create:brass_funnel", "create:redstone_link", "create_thaumaturgy:funnel_mirror", "create:white_table_cloth"))
            for (String on : List.of("minecraft:stone", "create:andesite_casing", "create:item_vault")) for (Direction f : List.of(Direction.NORTH, Direction.UP)) {
                BlockPos to = ON.relative(f);
                console("setblock " + to.getX() + " " + to.getY() + " " + to.getZ() + " air", "setblock 0 201 3 air", "setblock 0 201 3 " + on, "item replace entity Guest hotbar.0 with " + id + " 4");
                until(() -> client(() -> BuiltInRegistries.ITEM.getKey(mc.player.getInventory().getItem(0).getItem()).toString().equals(id) && mc.level.getBlockState(to).isAir()), 3000); sleep(250);
                run(() -> { mc.player.getInventory().selected = 0; mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(ON).relative(f, .5), f, ON, false)); }); sleep(500);
                String there = console("execute if block " + to.getX() + " " + to.getY() + " " + to.getZ() + " air");
                String seen = client(() -> BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(to).getBlock()).toString());
                check("ONLINE " + id + " on " + on + " " + f + ": server says air? " + there.strip() + ", player sees " + seen, there.contains("failed") && !seen.equals("minecraft:air"));
            }
        shot("b7_online");
    }
}
