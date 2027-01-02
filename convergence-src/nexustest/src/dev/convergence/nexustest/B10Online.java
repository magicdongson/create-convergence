package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;

/** A player can join a server with the pack's ItemPhysic settings (a config too long for one packet throws them out), stays on, and lava burns what it should. --server FOLDER --own-server, with the config as --jar */
final class B10Online {
    static void main() {
        hear("hosting");
        connect("joined the dedicated server");
        sleep(15000);
        check("still on the server after 15 s", client(() -> mc.level != null && mc.getConnection() != null && mc.getConnection().getConnection().isConnected()));
        check("the server's list came over: " + client(() -> team.creative.itemphysic.ItemPhysic.CONFIG.general.burningItems.isWhitelist), client(() -> !team.creative.itemphysic.ItemPhysic.CONFIG.general.burningItems.isWhitelist));
        console("op Guest", "gamemode creative Guest", "effect give Guest minecraft:resistance infinite 4 true", "forceload add -16 -16 16 16", "fill -4 199 -4 4 199 4 smooth_stone", "fill -4 200 -4 4 206 4 air", "tp Guest 0.5 201 -2.5 0 0");
        int x = -3;
        for (String id : List.of("minecraft:diamond", "minecraft:netherite_ingot", "minecraft:iron_ingot")) {
            console("fill " + (x - 1) + " 200 1 " + (x + 1) + " 201 3 stone", "setblock " + x + " 201 2 air", "setblock " + x + " 200 2 lava", "summon item " + (x + .5) + " 201.3 2.5 {Tags:[\"t" + (x + 3) + "\"],PickupDelay:32767,Item:{id:\"" + id + "\",count:1}}");
            x += 3;
        }
        sleep(8000);
        for (int i = 0; i < 3; i++) {
            String r = console("execute if entity @e[type=item,tag=t" + i * 3 + "]").strip(); boolean there = !r.contains("failed");
            check("lava on the server, item " + i + ": " + r, there == (i == 1));
        }
        check("still on the server at the end", client(() -> mc.level != null && mc.getConnection().getConnection().isConnected()));
    }
}
