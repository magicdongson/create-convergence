package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.vertex.PoseStack;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3f;

/** Brief 6, parts 1 and 2: how the long weapons are held, what stands as its block, and what is worn on the head, with and without the pack "Convergence Voxel Items". Pictures b6_hand_* have to be looked at. */
final class B6Hands {
    private static final String[] ARMS = {"minecraft:iron_sword", "create_wt:iron_glaive", "create_wt:iron_katana", "create_wt:iron_mace", "create_wt:iron_hammer", "create_wt:netherite_glaive"};
    private static final String[] THINGS = {"minecraft:repeater", "minecraft:comparator", "minecraft:hopper", "minecraft:cauldron", "minecraft:brewing_stand", "minecraft:lantern", "minecraft:bell", "minecraft:rail", "minecraft:oak_door", "minecraft:flower_pot", "minecraft:torch", "minecraft:redstone", "minecraft:iron_bars", "create:wrench"};
    private static BlockPos o;

    private static BakedModel model(ItemStack s) { return mc.getItemRenderer().getModel(s, mc.level, null, 0); }
    private static String kind(BakedModel m) { return m.getClass().getSimpleName(); }
    /** Where the middle of the picture and the end of its handle come to, in the hand. */
    private static String at(ItemStack s, ItemDisplayContext c) {
        return client(() -> { var p = new PoseStack(); var m = model(s).applyTransform(c, p, false); p.translate(-.5F, -.5F, -.5F); return kind(m) + " " + spot(p, 3.5F) + " " + spot(p, 13); });
    }
    private static String spot(PoseStack p, float px) { var v = p.last().pose().transformPosition(new Vector3f(px / 16, px / 16, .5F)).mul(16); return String.format(java.util.Locale.ROOT, "(%.1f %.1f %.1f)", v.x, v.y, v.z); }

    private static void hold(ItemStack main, ItemStack off) {
        srv(p -> { p.getInventory().clearContent(); p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, main.copy()); p.setItemInHand(InteractionHand.OFF_HAND, off.copy()); });
        run(() -> mc.player.getInventory().selected = 0); until(() -> ItemStack.isSameItem(mc.player.getMainHandItem(), main) && ItemStack.isSameItem(mc.player.getOffhandItem(), off), 3000); sleep(900);
    }
    private static String file(String n) { return n.substring(n.indexOf(':') + 1); }
    private static void stand() { srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 5)); sleep(600); }

    static void main() throws Exception {
        if (mc.player == null) create(); close();
        srv(p -> {
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); var l = p.serverLevel(); l.setDayTime(6000);
            o = BlockPos.containing(p.getX(), 200, p.getZ());
            for (var b : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(8, 6, 8))) l.setBlock(b, b.getY() < o.getY() ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            for (var b : BlockPos.betweenClosed(o.offset(-8, 0, 8), o.offset(8, 6, 8))) l.setBlock(b, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), 2);
        });
        stand(); run(() -> mc.options.hideGui = false);
        Path from = mc.gameDirectory.toPath().resolve("config/voxelpack"), to = mc.getResourcePackDirectory().resolve("Convergence Voxel Items");
        try (var w = Files.walk(from)) { for (Path p : w.toList()) { Path t = to.resolve(from.relativize(p).toString()); if (Files.isDirectory(p)) Files.createDirectories(t); else Files.copy(p, t, java.nio.file.StandardCopyOption.REPLACE_EXISTING); } }
        List<ItemStack> all = new ArrayList<>(); for (Item i : BuiltInRegistries.ITEM) { var s = i.getDefaultInstance(); if (!s.isEmpty()) all.add(s); }
        String[] own = new String[ARMS.length * 5];
        for (boolean voxel : new boolean[] {false, true}) {
            Larder.pack(voxel); String on = voxel ? "_voxel" : "";
            int k = 0;
            for (String n : ARMS) for (var c : new ItemDisplayContext[] {ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, ItemDisplayContext.GROUND, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, ItemDisplayContext.FIRST_PERSON_LEFT_HAND}) {
                String a = at(item(n, 1), c); log("HAND" + on + " " + n + " " + c + " " + a);
                String place = a.substring(a.indexOf(' '));
                if (!voxel) own[k++] = place; else { check(n + " " + c + " is held as its own model is", place.equals(own[k])); k++; }
            }
            if (voxel) {
                List<String> stand = new ArrayList<>(); int[] wrong = {0};
                run(() -> { for (ItemStack s : all) { var m = model(s); if (kind(m).equals("Stand")) stand.add(BuiltInRegistries.ITEM.getKey(s.getItem()).toString()); } });
                log("STAND " + stand.size() + " " + stand);
                check("a repeater stands as its block", stand.contains("minecraft:repeater"));
                run(() -> { for (ItemStack s : all) { var m = model(s); if (!kind(m).equals("Body") && !kind(m).equals("Stand")) continue; var w = m.applyTransform(ItemDisplayContext.HEAD, new PoseStack(), false); if (kind(w).equals("Body") || kind(w).equals("Stand")) wrong[0]++; } });
                check("nothing worn on the head is a cutout: " + wrong[0], wrong[0] == 0);
            }
            for (String v : new String[] {"first", "front", "back"}) {
                Bodies.view(v);
                for (String n : ARMS) { hold(item(n, 1), ItemStack.EMPTY); shot("b6_hand_" + file(n) + "_" + v + on); }
                // Better Combat shows no weapon for two hands in the left hand, so only the others
                for (String n : new String[] {"minecraft:iron_sword", "create_wt:iron_mace", "create_wt:iron_katana", "create_wt:iron_hammer"}) { hold(ItemStack.EMPTY, item(n, 1)); shot("b6_hand_offhand_" + file(n) + "_" + v + on); }
                if (voxel) for (String n : THINGS) { hold(item(n, 1), ItemStack.EMPTY); shot("b6_hand_" + file(n) + "_" + v + on); }
            }
            Bodies.view("front"); hold(ItemStack.EMPTY, ItemStack.EMPTY);
            srv(p -> p.setItemSlot(EquipmentSlot.HEAD, item("create:goggles", 1))); sleep(900); shot("b6_hand_goggles_worn" + on);
            srv(p -> { p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY); top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(h -> h.getCurios().forEach((id, st) -> { if (id.equals("head") || id.equals("goggles")) { st.getStacks().setStackInSlot(0, item("create:goggles", 1)); log("goggles into the curio slot " + id); } })); }); sleep(1200); shot("b6_hand_goggles_curio" + on);
            srv(p -> p.setItemSlot(EquipmentSlot.HEAD, item("minecraft:iron_helmet", 1))); sleep(900); shot("b6_hand_goggles_curio_helmet" + on);
            srv(p -> { p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY); top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(h -> h.getCurios().forEach((id, st) -> { if (st.getSlots() > 0) st.getStacks().setStackInSlot(0, ItemStack.EMPTY); })); });
            Bodies.view("first");
            srv(p -> { var l = p.serverLevel(); int i = 0;
                for (String n : ARMS) { var f = new ItemFrame(l, o.offset(4 - i, 1, 7), Direction.NORTH); f.setItem(item(n, 1), false); l.addFreshEntity(f); i++; }
                i = 0; var d = new ArrayList<>(List.of(ARMS)); d.addAll(List.of(THINGS));
                for (String n : d) { var e = new ItemEntity(l, o.getX() + .5 + (i % 10 - 4.5) * .7, o.getY() + .1, o.getZ() + 3.5 + i / 10 * .9, item(n, 1), 0, 0, 0); e.setNeverPickUp(); e.setUnlimitedLifetime(); l.addFreshEntity(e); i++; } });
            stand(); srv(p -> p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + 1.5, 0, 25)); sleep(1500); shot("b6_hand_world" + on);
            srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(24))) e.discard(); }); stand();
        }
        Larder.pack(false);
    }
}
