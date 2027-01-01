package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Brief 5: the same structures in the same new world, to be run with and without StructBlend: where they stand, how the ground meets them, and pictures. For the whole pack. */
final class B5Blend {
    static final String[] IDS = {"minecraft:village_plains", "minecraft:village_taiga", "minecraft:pillager_outpost", "irons_spellbooks:evoker_fort", "irons_spellbooks:mountain_tower", "create_thaumaturgy:engineers_workshop_oak",
        "legendary_monsters:mossy_temple", "legendaryshrines:legendary_shrine", "ancient_remnants:oakwood_monument", "wan_ancient_beasts:digsite_plains", "cataclysm:desert_temple", "ars_nouveau:hunter_wilden_den"};

    static void main() throws Exception {
        long seed = Long.getLong("nexustest.seed", 20261231L);
        run(() -> mc.createWorldOpenFlows().createFreshLevel(WORLD, new net.minecraft.world.level.LevelSettings(WORLD, net.minecraft.world.level.GameType.CREATIVE, false, net.minecraft.world.Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(), net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
            new net.minecraft.world.level.levelgen.WorldOptions(seed, true, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen));
        inWorld("world created"); close(); Light.shaders(false); Looks.cmd("time set 5000"); Looks.cmd("gamemode spectator");
        log("BLEND StructBlend here: " + net.neoforged.fml.ModList.get().isLoaded("structblend"));
        run(() -> { mc.options.renderDistance().set(8); mc.options.broadcastOptions(); mc.options.hideGui = true; });
        if (System.getProperty("nexustest.part", "").equals("starts")) { starts(); return; }
        int seen = 0;
        for (String id : IDS) {
            long t0 = System.nanoTime();
            int[] b = server(p -> {
                var level = p.server.overworld(); var h = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(ResourceKey.create(Registries.STRUCTURE, ResourceLocation.parse(id)));
                if (h.isEmpty()) return null;
                var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(h.get()), BlockPos.ZERO, 24, false); if (found == null) return null;
                var c = new net.minecraft.world.level.ChunkPos(found.getFirst());
                var start = level.getChunk(c.x, c.z, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(h.get().value()); if (start == null || !start.isValid()) return null;
                var pieces = start.getPieces(); BoundingBox x = start.getBoundingBox(); var one = pieces.get(0).getBoundingBox();
                return new int[]{x.minX(), x.minY(), x.minZ(), x.maxX(), x.maxY(), x.maxZ(), pieces.size(), one.minX(), one.minY(), one.minZ(), one.maxX(), one.maxY(), one.maxZ()};
            });
            long find = (System.nanoTime() - t0) / 1000000;
            if (b == null) { log("BLEND " + id + ": none near, " + find + " ms"); continue; }
            seen++; t0 = System.nanoTime();
            String ground = server(p -> ground(p.server.overworld(), b));
            log("BLEND %s at %s: %s; made in %d ms, found in %d ms".formatted(id, Arrays.toString(b), ground, (System.nanoTime() - t0) / 1000000, find));
            double cx = (b[7] + b[10]) / 2.0, cz = (b[9] + b[12]) / 2.0, r = Math.min(70, 22 + Math.max(b[3] - b[0], b[5] - b[2]) * 0.55); String n = id.replace(':', '_');
            for (int s = 0; s < 2; s++) { double k = s == 0 ? 1 : -1; Vista.at(cx + k * r * 0.7, b[8] + 12 + r * 0.35, cz - k * r * 0.7, s == 0 ? 45 : 225, 24); sleep(s == 0 ? 9000 : 3000); shot("blend_" + n + "_" + s); }
        }
        check("structures were found: " + seen, seen >= 7); check("B5Blend ran", true);
    }

    /** Every structure that starts in three pieces of land, one line each, to compare two runs. */
    static void starts() {
        int all = 0;
        for (int[] a : new int[][]{{0, 0, 22}, {-420, 275, 10}, {-388, 337, 10}}) for (int row = -a[2]; row <= a[2]; row++) {
            int z = a[1] + row;
            List<String> l = server(p -> {
                var level = p.server.overworld(); var names = level.registryAccess().registryOrThrow(Registries.STRUCTURE); List<String> out = new ArrayList<>();
                for (int x = a[0] - a[2]; x <= a[0] + a[2]; x++) level.getChunk(x, z, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS).getAllStarts().forEach((s, st) -> { if (st.isValid()) out.add(names.getKey(s) + " " + st.getBoundingBox() + " " + st.getPieces().size()); });
                Collections.sort(out); return out; });
            for (String t : l) log("START " + t); all += l.size();
        }
        check("structures start here: " + all, all > 50);
    }

    /** Steps of 4 blocks or more around the pieces, and piece columns that hang over air. */
    static String ground(net.minecraft.server.level.ServerLevel level, int[] b) {
        int x0 = Math.max(b[0], b[7] - 48) - 12, x1 = Math.min(b[3], b[10] + 48) + 12, z0 = Math.max(b[2], b[9] - 48) - 12, z1 = Math.min(b[5], b[12] + 48) + 12;
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) level.getChunk(cx, cz);
        int steps = 0, edge = 0, hang = 0, under = 0, big = 0; var pos = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x1; x++) for (int z = z0; z < z1; z++) {
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            boolean out = x < b[7] - 1 || x > b[10] + 1 || z < b[9] - 1 || z > b[12] + 1;
            boolean near = x >= b[7] - 12 && x <= b[10] + 12 && z >= b[9] - 12 && z <= b[12] + 12;
            if (out && near) { edge++; int d = Math.max(Math.abs(y - level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + 1, z)), Math.abs(y - level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z + 1))); if (d >= 4) steps++; big = Math.max(big, d); }
            if (x >= b[7] && x <= b[10] && z >= b[9] && z <= b[12] && !level.getBlockState(pos.set(x, b[8], z)).isAir()) { under++; if (level.getBlockState(pos.set(x, b[8] - 1, z)).isAir() && level.getBlockState(pos.set(x, b[8] - 2, z)).isAir()) hang++; }
        }
        return "steps %d of %d (highest %d), over air %d of %d, %d pieces".formatted(steps, edge, big, hang, under, b[6]);
    }
}
