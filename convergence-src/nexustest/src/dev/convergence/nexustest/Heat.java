package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import sfiomn.legendarysurvivaloverhaul.api.temperature.TemperatureEnum;
import sfiomn.legendarysurvivaloverhaul.api.temperature.TemperatureUtil;

/** How hot a player gets with each tea, and how often lettuce grows wild. */
final class Heat {
    static final String LSO = "legendarysurvivaloverhaul:";

    static float drink(String tea) {
        srv(p -> {
            p.removeAllEffects();
            if (tea.isEmpty()) return;
            var s = item("wildorchard:" + tea, 1);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, s);
            var was = s.copy();
            net.neoforged.neoforge.event.EventHooks.onItemUseFinish(p, was, 0, s.finishUsingItem(p.level(), p));
        });
        sleep(1500);
        return server(p -> TemperatureUtil.getPlayerTargetTemperature(p));
    }

    static void goTo(ResourceKey<Level> dim, ResourceKey<net.minecraft.world.level.biome.Biome> biome, int y) {
        srv(p -> {
            var l = p.server.getLevel(dim);
            var at = l.findClosestBiome3d(b -> b.is(biome), new BlockPos(0, y, 0), 3200, 32, 64);
            var pos = at == null ? new BlockPos(0, y, 0) : at.getFirst();
            for (BlockPos q : BlockPos.betweenClosed(pos.offset(-14, -14, -14), pos.offset(14, 14, 14))) l.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            l.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState(), 2);
            p.teleportTo(l, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        });
        sleep(4000);
    }

    static void main() {
        create();
        close();
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); p.getInventory().clearContent(); });
        for (var biome : List.of(Biomes.NETHER_WASTES, Biomes.CRIMSON_FOREST, Biomes.BASALT_DELTAS)) {
            goTo(Level.NETHER, biome, 64);
            if (biome == Biomes.NETHER_WASTES) { // the hottest usual spot: next to lava
                srv(p -> p.level().setBlock(p.blockPosition().offset(2, -1, 0), net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState(), 2));
                sleep(1500);
            }
            for (boolean armor : new boolean[]{false, true}) {
                srv(p -> { for (var s : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET))
                    p.setItemSlot(s, armor ? item(LSO + "desert_" + List.of("boots", "leggings", "chestplate", "helmet").get(s.getIndex()), 1) : ItemStack.EMPTY); });
                float none = drink(""), sun = drink("sun_fern_tea"), iced = drink("iced_coffee");
                log(biome.location().getPath() + (armor ? " desert armor" : " no armor") + ": nothing " + none + " " + TemperatureEnum.get(none) + ", sun fern tea " + sun + " " + TemperatureEnum.get(sun) + ", iced coffee " + iced + " " + TemperatureEnum.get(iced));
                if (biome == Biomes.NETHER_WASTES && !armor) {
                    check("without tea it is a heat stroke", TemperatureEnum.get(none) == TemperatureEnum.HEAT_STROKE);
                    check("the tea stops the heat stroke", TemperatureEnum.get(sun) != TemperatureEnum.HEAT_STROKE && Math.abs(none - sun - 15) < 0.3);
                }
            }
        }
        goTo(Level.NETHER, Biomes.NETHER_WASTES, 64);
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setHealth(20); });
        drink("golden_sun_tea");
        sleep(20000);
        var state = server(p -> p.getHealth() + " hp, " + p.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList());
        check("20 s of Nether in survival on golden sun tea: " + state, state.startsWith("20.0") && !state.contains("heat_stroke"));
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); for (var s : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) p.setItemSlot(s, ItemStack.EMPTY); });
        goTo(Level.OVERWORLD, Biomes.SNOWY_PLAINS, 160);
        float cold = drink(""), ice = drink("ice_fern_tea");
        check("ice fern tea against the snow: " + cold + " " + TemperatureEnum.get(cold) + " -> " + ice + " " + TemperatureEnum.get(ice), ice > cold + 1 && ice <= 20);
    }

    static void wild() {
        run(() -> mc.createWorldOpenFlows().createFreshLevel(WORLD, new net.minecraft.world.level.LevelSettings(WORLD, net.minecraft.world.level.GameType.CREATIVE, false, net.minecraft.world.Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(), net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
            new net.minecraft.world.level.levelgen.WorldOptions(1, false, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen));
        inWorld("world created");
        if (!server(p -> p.registryAccess().registryOrThrow(Registries.PLACED_FEATURE).containsKey(ResourceLocation.parse("convergence:wild_cabbages_inland")))) { log("no wild cabbages in this set"); return; }
        var plant = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:wild_cabbages"));
        for (var biome : List.of(Biomes.PLAINS, Biomes.FOREST)) {
            int[] found = server(p -> {
                var l = p.server.overworld();
                var at = l.findClosestBiome3d(b -> b.is(biome), new BlockPos(3000, 80, 3000), 6400, 32, 64);
                if (at == null) return new int[]{-1, 0, 0};
                int cx = at.getFirst().getX() >> 4, cz = at.getFirst().getZ() >> 4, plants = 0, patches = 0;
                for (int x = 0; x < 20; x++) for (int z = 0; z < 20; z++) {
                    var c = l.getChunk(cx + x - 10, cz + z - 10);
                    int here = 0;
                    var m = new BlockPos.MutableBlockPos();
                    for (int i = 0; i < 256; i++) for (int y = 60; y < 180; y++)
                        if (c.getBlockState(m.set(c.getPos().getMinBlockX() + i % 16, y, c.getPos().getMinBlockZ() + i / 16)).is(plant)) here++;
                    plants += here;
                    if (here > 0) patches++;
                }
                return new int[]{plants, patches, 400};
            });
            check(biome.location().getPath() + ": " + found[0] + " plants in " + found[1] + " of " + found[2] + " chunks", found[0] > 0);
        }
        var drops = server(p -> net.minecraft.world.level.block.Block.getDrops(plant.defaultBlockState(), p.server.overworld(), new BlockPos(0, 100, 0), null, p, ItemStack.EMPTY).toString());
        check("breaking one drops " + drops, drops.contains("lettuce_seed"));
    }
}
