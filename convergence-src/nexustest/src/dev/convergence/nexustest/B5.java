package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/** What the tests of brief 5 share. */
final class B5 {
    static Block b(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)); }
    static void look(Vec3 from, BlockPos at) {
        srv(p -> {
            Vec3 d = Vec3.atCenterOf(at).subtract(from.add(0, p.getEyeHeight(), 0));
            p.teleportTo(p.serverLevel(), from.x, from.y, from.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
        });
        sleep(1500);
    }
}
