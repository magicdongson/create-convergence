package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Dropped items in lava and fire: everything burns as in the plain game, and only what is fireproof stays. Part "old": the settings before, where only the burnable burns. */
final class B10Lava {
    static final List<String> BURN = List.of("minecraft:diamond", "minecraft:iron_ingot", "minecraft:cobblestone", "minecraft:diamond_sword", "minecraft:stick", "create:brass_ingot", "create:cogwheel", "minecraft:redstone");
    static final List<String> STAY = List.of("minecraft:netherite_ingot", "minecraft:netherite_sword", "minecraft:ancient_debris", "minecraft:nether_star", "minecraft:obsidian");

    static void main() throws Exception {
        boolean old = "old".equals(System.getProperty("nexustest.part"));
        create(); close();
        var proof = server(p -> {
            var s = new TreeSet<String>();
            for (var i : BuiltInRegistries.ITEM) if (i.components().has(DataComponents.FIRE_RESISTANT)) s.add(BuiltInRegistries.ITEM.getKey(i).toString());
            return s;
        });
        log("FIREPROOF " + proof.size() + " " + String.join(",", proof));
        var cfg = team.creative.itemphysic.ItemPhysic.CONFIG.general.burningItems;
        if (!old) {
            var fizz = new TreeSet<String>(); var cold = new TreeSet<String>();
            for (var i : BuiltInRegistries.ITEM) {
                var s = new ItemStack(i); if (s.isEmpty()) continue;
                String id = BuiltInRegistries.ITEM.getKey(i).toString(); boolean burns = cfg.canPass(s), safe = proof.contains(id);
                if (burns && safe) fizz.add(id);
                if (!burns && !safe) cold.add(id);
            }
            check("nothing fireproof is set to burn: " + fizz.size(), fizz.isEmpty());
            check("nothing else is kept from burning: " + cold, cold.equals(new TreeSet<>(List.of("minecraft:bedrock", "minecraft:obsidian", "minecraft:barrier", "minecraft:nether_star"))));
        }
        for (String where : List.of("lava", "fire")) {
            var drops = new LinkedHashMap<String, ItemEntity>();
            srv(p -> {
                var l = p.serverLevel(); l.setWeatherParameters(99999, 0, false, false);
                int x = 0; var all = new ArrayList<String>(BURN); all.addAll(STAY);
                for (String id : all) {
                    BlockPos b = p.blockPosition().offset(-18 + 3 * x++, 0, 4);
                    for (BlockPos q : BlockPos.betweenClosed(b.offset(-1, -1, -1), b.offset(1, 2, 1))) l.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
                    for (int y = 0; y < 3; y++) l.setBlock(b.above(y), Blocks.AIR.defaultBlockState(), 2);
                    if (where.equals("fire")) l.setBlock(b.below(), Blocks.NETHERRACK.defaultBlockState(), 2);
                    l.setBlock(b, (where.equals("fire") ? Blocks.FIRE : Blocks.LAVA).defaultBlockState(), 2);
                    var e = new ItemEntity(l, b.getX() + .5, b.getY() + 1.2, b.getZ() + .5, new ItemStack(BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElseThrow()), 0, 0, 0);
                    e.setNeverPickUp(); l.addFreshEntity(e); drops.put(id, e);
                }
            });
            sleep(10000);
            var gone = server(p -> { var s = new ArrayList<String>(); drops.forEach((id, e) -> { if (e.isRemoved()) s.add(id); }); return s; });
            log("GONE in " + where + ": " + gone);
            if (old) check(where + ", old settings: metal and stone stayed, the stick burned", gone.contains("minecraft:stick") && !gone.contains("minecraft:diamond") && !gone.contains("minecraft:cobblestone"));
            else check(where + ": all that can burn is gone, the fireproof is there", gone.equals(BURN));
        }
    }
}
