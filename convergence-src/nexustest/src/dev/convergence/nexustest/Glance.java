package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.sorted.cache.*;
import com.sorted.client.CacheWorlds;
import java.util.List;
import net.minecraft.core.BlockPos;

/** Sorted's floating icons: on chests and crates, not on vaults and silos. */
final class Glance {
    static void main() {
        create();
        close();
        String[] ids = {"create:item_vault", "create_connected:item_silo", "immersiveengineering:crate", "minecraft:chest"};
        int y = client(() -> mc.player.blockPosition().getY()), x = client(() -> mc.player.blockPosition().getX()), z = client(() -> mc.player.blockPosition().getZ()) + 4;
        srv(p -> { for (int i = 0; i < ids.length; i++) p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "setblock " + (x + 3 * i - 4) + " " + y + " " + z + " " + ids[i]);
            p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "item replace block " + (x + 5) + " " + y + " " + z + " container.0 with minecraft:stone 3"); });
        sleep(1000);
        run(() -> { var c = com.sorted.config.ConfigManager.get(); c.glanceChests = c.glanceBarrels = true; });
        for (int i = 0; i < 3; i++) { var pos = new BlockPos(x + 3 * i - 4, y, z);
            run(() -> ContainerCacheManager.getActive().recordContainer(new ContainerSnapshot(CacheWorlds.key(mc.level), pos, ContainerType.MODDED, System.currentTimeMillis(), new java.util.ArrayList<>(List.of(new ItemEntry("minecraft:stone", 5, "Stone")))))); }
        sleep(3000);
        for (int i = 0; i < ids.length; i++) { int at = x + 3 * i - 4;
            boolean shown = client(() -> { com.sorted.client.ContainerGlanceManager.scan(mc); return com.sorted.client.ContainerGlanceManager.get().stream().anyMatch(e -> Math.abs(e.center().x - at - .5) < 1 && !e.icons().isEmpty()); });
            check(ids[i] + (i < 2 ? " has no icons" : " has icons") + " (shown: " + shown + ")", shown == i >= 2); }
        shot("glance");
    }
}
