package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;

/**
 * Does a world of the published version keep everything? Two runs.
 * -part make, with the published jars: one of every item in barrels, worn gear and belts, a full reservoir, a vault, quests; the world comes back in logs/oldworld.
 * -part open, with the new jars and --world: the same things are read again and compared.
 */
final class OldWorld {
    private static final int COLS = 24;
    private static BlockPos o;
    private static BlockPos barrel(int n) { return o.offset(4 + n % COLS, n / COLS / 12 * 2, 4 + n / COLS % 12); }
    private static final Path KEPT = Path.of("saves", "nexustest", "before.nbt");

    static void main() throws Exception {
        if (System.getProperty("nexustest.part", "").equals("make")) make(); else open_();
    }

    private static void make() throws Exception {
        create(); close();
        List<ItemStack> all = server(p -> BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(s -> !s.isEmpty()).toList());
        srv(p -> {
            o = new BlockPos(0, -60, 0); p.teleportTo(o.getX() + .5, o.getY(), o.getZ() + .5); p.setInvulnerable(true);
            var l = p.serverLevel(); int n = (all.size() + 26) / 27;
            for (int b = 0; b < n; b++) {
                l.setBlock(barrel(b), Blocks.BARREL.defaultBlockState(), 2 | 16); var be = (BarrelBlockEntity) l.getBlockEntity(barrel(b));
                for (int i = 0; i < 27 && b * 27 + i < all.size(); i++) be.setItem(i, all.get(b * 27 + i).copy());
            }
            p.setItemSlot(EquipmentSlot.HEAD, item("minecraft:diamond_helmet", 1)); p.setItemSlot(EquipmentSlot.CHEST, item("minecraft:netherite_chestplate", 1));
            p.setItemSlot(EquipmentSlot.LEGS, item("minecraft:iron_leggings", 1)); p.setItemSlot(EquipmentSlot.FEET, item("minecraft:golden_boots", 1)); p.setItemSlot(EquipmentSlot.OFFHAND, item("minecraft:shield", 1));
            p.giveExperienceLevels(23);
        });
        String guns = "enchantments={levels:{\"minecraft:unbreaking\":2}},custom_name='\"old\"'"; int slot = 0;
        for (String g : server(p -> BuiltInRegistries.ITEM.keySet().stream().filter(k -> k.toString().matches("throwback:(musket|big_iron|scattergun)|combine:(thunderhead|doomspeaker|sporecaster|.*gun.*)")).map(Object::toString).sorted().limit(9).toList()))
            Mobs.command("item replace entity NexusTester hotbar." + slot++ + " with " + g + "[" + guns + "]");
        // worn things of Curios, straight into the slots
        srv(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(h -> h.getCurios().forEach((id, s) -> {
            for (var it : all) if (s.getStacks().getSlots() > 0 && top.theillusivec4.curios.api.CuriosApi.isStackValid(new top.theillusivec4.curios.api.SlotContext(id, p, 0, false, true), it)) { s.getStacks().setStackInSlot(0, it.copy()); break; }
        })));
        BlockPos r = o.offset(-4, 0, 2);
        srv(p -> {
            var l = p.serverLevel(); l.setBlock(r, BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse("thaumaturge:essentia_reservoir")).defaultBlockState(), 3);
        });
        fillReservoir(r);
        Mobs.command("setblock -4 -60 4 create:item_vault"); Mobs.command("item replace block -4 -60 4 container.0 with create:brass_ingot 33");
        Mobs.command("setblock -4 -60 6 brassterminal:crafting_terminal{Items:[{Slot:4b,id:\"minecraft:stick\",count:7}]}");
        Mobs.command("setblock -4 -60 8 firebox:firebox{Fuel:{Size:1,Items:[{Slot:0,id:\"minecraft:coal\",count:9}]}}");
        sleep(5000);
        CompoundTag was = read(); log("kept " + was.getCompound("items").size() + " items, " + was.getCompound("player").getAllKeys());
        check("the world holds one of every item: " + was.getCompound("items").size(), was.getCompound("items").size() > all.size() * 98 / 100);
        Mobs.command("save-all flush"); sleep(3000);
        Lan.disconnect(); until(() -> mc.getSingleplayerServer() == null, 60000); sleep(3000);
        Path w = mc.gameDirectory.toPath().resolve("saves/nexustest"), to = mc.gameDirectory.toPath().resolve("logs/oldworld");
        NbtIo.writeCompressed(was, w.resolve("before.nbt"));
        try (var s = Files.walk(w)) { for (Path f : s.toList()) { Path t = to.resolve(w.relativize(f).toString()); if (f.toString().contains("voxy") || f.endsWith("session.lock")) continue; if (Files.isDirectory(f)) Files.createDirectories(t); else Files.copy(f, t); } }
        check("the world is saved for the next run", Files.exists(to.resolve("level.dat")));
    }

    private static void fillReservoir(BlockPos r) {
        srv(p -> { Reservoir.fill(p.serverLevel(), r); });
    }

    /** Every item by its place, what the player has, and the machines, as the game would save them. */
    private static CompoundTag read() {
        return server(p -> {
            var l = p.serverLevel(); var a = l.registryAccess(); CompoundTag t = new CompoundTag(), items = new CompoundTag(), blocks = new CompoundTag(), player = new CompoundTag();
            for (int b = 0; b < 1200; b++) if (l.getBlockEntity(barrel(b)) instanceof BarrelBlockEntity be) for (int i = 0; i < 27; i++) if (!be.getItem(i).isEmpty()) items.put(b + "/" + i, be.getItem(i).save(a));
            for (int z = 2; z <= 8; z += 2) { BlockPos q = new BlockPos(-4, -60, z); var be = l.getBlockEntity(q); blocks.put(BuiltInRegistries.BLOCK.getKey(l.getBlockState(q).getBlock()).toString(), be == null ? new CompoundTag() : be.saveWithoutMetadata(a)); }
            CompoundTag all = p.saveWithoutId(new CompoundTag());
            for (String k : List.of("Inventory", "XpLevel")) if (all.contains(k)) player.put(k, all.get(k));
            var worn = new CompoundTag();
            top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(h -> h.getCurios().forEach((id, s) -> { for (int i = 0; i < s.getStacks().getSlots(); i++) if (!s.getStacks().getStackInSlot(i).isEmpty()) worn.put(id + "/" + i, s.getStacks().getStackInSlot(i).save(a)); }));
            player.put("worn", worn); t.put("items", items); t.put("blocks", blocks); t.put("player", player); return t;
        });
    }

    private static void open_() throws Exception {
        CompoundTag was = NbtIo.readCompressed(mc.gameDirectory.toPath().resolve(KEPT), NbtAccounter.unlimitedHeap());
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {})); inWorld("the world of the published version opens"); close();
        o = new BlockPos(0, -60, 0); srv(p -> p.setInvulnerable(true)); sleep(8000);
        CompoundTag now = read();
        CompoundTag a = was.getCompound("items"), b = now.getCompound("items"); int gone = 0, other = 0; Map<String, Integer> who = new TreeMap<>();
        for (String k : a.getAllKeys()) {
            CompoundTag x = a.getCompound(k), y = b.getCompound(k);
            if (x.equals(y)) continue;
            boolean lost = !x.getString("id").equals(y.getString("id")); if (lost) gone++; else other++;
            if (who.merge(x.getString("id").split(":")[0] + (lost ? " lost" : " changed"), 1, Integer::sum) <= 8) log((lost ? "LOST " : "CHANGED ") + cut(x) + " -> " + cut(y));
        }
        log("by mod " + who);
        check("of " + a.size() + " items none is lost: " + gone, gone == 0 && a.size() > 10000);
        check("none has other data than before: " + other, other == 0);
        for (String part : List.of("player", "blocks")) for (String k : was.getCompound(part).getAllKeys()) {
            Tag x = was.getCompound(part).get(k), y = now.getCompound(part).get(k);
            check("kept, " + part + " " + k + ": " + cut(x) + (x.equals(y) ? "" : " -> " + cut(y)), x.equals(y));
        }
        run(() -> mc.setScreen(null)); shot("old_world");
    }
    private static String cut(Object t) { String s = String.valueOf(t); return s.length() > 260 ? s.substring(0, 260) + "..." : s; }
    private OldWorld() {}
}
