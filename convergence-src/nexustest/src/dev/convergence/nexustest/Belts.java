package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.Belt;
import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.BeltClient;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** The tool slots, the extra hotbar slot and its wheel (Belt, BeltClient). */
final class Belts {
    static final String[] IDS = {"minecraft:iron_pickaxe", "minecraft:iron_shovel", "minecraft:diamond_sword", "minecraft:iron_axe", "minecraft:golden_hoe", "farmersdelight:iron_knife"};

    static void hold(KeyMapping k, boolean on) { run(() -> { if (on) KeyMapping.click(k.getKey()); KeyMapping.set(k.getKey(), on); }); }
    static void tap(KeyMapping k) { hold(k, true); hold(k, false); sleep(400); }
    static String hand() { return client(() -> mc.player.getMainHandItem().getItem().toString()); }
    static String serverHand() { return server(p -> p.getMainHandItem().getItem().toString()); }
    static boolean both(String id) { sleep(250); boolean ok = hand().equals(id) && serverHand().equals(id); if (!ok) log("  hand " + hand() + ", server " + serverHand()); return ok; }
    static int count(net.minecraft.world.item.Item i) {
        return server(p -> { int n = 0; for (int s = 0; s < p.getInventory().getContainerSize(); s++) if (p.getInventory().getItem(s).is(i)) n += p.getInventory().getItem(s).getCount();
            for (int k = 0; k < 6; k++) if (Belt.get(p, k).is(i)) n++; return n; });
    }
    static void mouse(double x, double y) {
        run(() -> { try { for (String f : new String[]{"xpos", "ypos"}) { var a = net.minecraft.client.MouseHandler.class.getDeclaredField(f); a.setAccessible(true); a.setDouble(mc.mouseHandler, f.equals("xpos") ? x : y); } } catch (Exception e) { throw new RuntimeException(e); } });
    }
    static void wheel(double way) { run(() -> { try { var m = net.minecraft.client.MouseHandler.class.getDeclaredMethod("onScroll", long.class, double.class, double.class); m.setAccessible(true); m.invoke(mc.mouseHandler, mc.getWindow().getWindow(), 0.0, way); } catch (Exception e) { throw new RuntimeException(e); } }); sleep(150); }
    static void fill() { srv(p -> { for (int k = 0; k < 6; k++) { var h = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).get().getStacksHandler(Belt.Kind.values()[k].slot).get(); h.getStacks().setStackInSlot(0, item(IDS[k], 1)); } }); sleep(400); }

    static void main() {
        create();
        run(() -> { mc.options.hideGui = false; mc.getToasts().clear(); });
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); });
        sleep(300);
        if (net.neoforged.fml.ModList.get().isLoaded("cataclysm") && net.neoforged.fml.ModList.get().isLoaded("convergence")) Rings.slots();
        shot("00_no_tools");
        tap(BeltClient.KEY);
        check("without tools the key changes nothing", client(() -> !Belt.active(mc.player)));

        // ---- slots ----
        srv(p -> { for (int i = 0; i < 6; i++) p.getInventory().setItem(9 + i, item(IDS[i], 1)); p.getInventory().setItem(0, new ItemStack(Items.TORCH, 10)); p.getInventory().setItem(20, new ItemStack(Items.IRON_PICKAXE)); });
        sleep(300);
        check("Nexus opens", open());
        tab("equipment");
        shot("01_empty_slots");
        int b = start(NexusMenu.G_BELT);
        check("six tool slots", client(() -> menu().slotsOf(NexusMenu.G_BELT).size()) == 6);
        check("all six are on the page", client(() -> menu().slotsOf(NexusMenu.G_BELT).stream().allMatch(s -> s.x > -1000)));
        for (int i = 0; i < 6; i++) quick(NexusMenu.MAIN + i);
        for (int i = 0; i < 6; i++) check(IDS[i] + " goes to its slot", sat(b + i).is(item(IDS[i], 1).getItem()) && at(b + i).is(item(IDS[i], 1).getItem()));
        for (int k = 0; k < 6; k++) for (int i = 0; i < 6; i++) if (Belt.Kind.values()[k].fits(item(IDS[i], 1)) != (k == i)) check(IDS[i] + " in slot " + k, false);
        check("no torch in a tool slot", !client(() -> menu().slots.get(b).mayPlace(new ItemStack(Items.TORCH))));
        shot("02_filled_slots");
        double[] at = client(() -> new double[]{nexus().getGuiLeft() + menu().slots.get(b + 5).x + 30, nexus().getGuiTop() + menu().slots.get(b).y + 2});
        hover(at[0], at[1]); shot("03_numbers");
        run(() -> { mc.options.guiScale().set(3); mc.resizeDisplay(); }); settle(); tab("equipment"); shot("04_scale3");
        run(() -> { mc.options.guiScale().set(2); mc.resizeDisplay(); }); settle();
        close();

        // ---- the hand ----
        run(() -> mc.player.getInventory().selected = 0); sleep(200);
        shot("05_slot_unselected");
        double bare = server(p -> p.getAttributeValue(Attributes.ATTACK_DAMAGE));
        tap(BeltClient.KEY);
        check("a tap holds the first tool", both("minecraft:iron_pickaxe"));
        shot("06_slot_selected");
        check("its damage counts", server(p -> p.getAttributeValue(Attributes.ATTACK_DAMAGE)) > bare);
        BlockPos rock = client(() -> mc.player.blockPosition().offset(0, 0, 2));
        srv(p -> p.serverLevel().setBlockAndUpdate(rock, Blocks.STONE.defaultBlockState()));
        sleep(300);
        check("it digs like a pickaxe", client(() -> mc.player.getDestroySpeed(Blocks.STONE.defaultBlockState())) >= 6);
        run(() -> { mc.player.setYRot(0); mc.player.setXRot(45); });
        sleep(200);
        // the attack key itself needs a grabbed mouse, which the hidden window never has
        for (int i = 0; i < 60 && !client(() -> mc.level.getBlockState(rock).isAir()); i++) { run(() -> mc.gameMode.continueDestroyBlock(rock, net.minecraft.core.Direction.NORTH)); sleep(50); }
        boolean dug = client(() -> mc.level.getBlockState(rock).isAir());
        sleep(700);
        check("it digs", dug && server(p -> p.serverLevel().getBlockState(rock).isAir()));
        check("and gives cobblestone", count(Items.COBBLESTONE) + server(p -> p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(6)).stream().filter(e -> e.getItem().is(Items.COBBLESTONE)).count()) == 1);
        check("the tool in the slot wears", server(p -> Belt.get(p, 0).getDamageValue()) >= 1 && client(() -> Belt.get(mc.player, 0).getDamageValue()).equals(server(p -> Belt.get(p, 0).getDamageValue())));
        check("the hotbar is as it was", server(p -> p.getInventory().getItem(0).is(Items.TORCH) && p.getInventory().getItem(0).getCount() == 10));

        // ---- hotbar and scrolling ----
        run(() -> KeyMapping.click(mc.options.keyHotbarSlots[0].getKey())); check("the number of the last place goes back to it", both("minecraft:torch"));
        wheel(1); check("scrolling up from the first place reaches the tool", both("minecraft:iron_pickaxe"));
        wheel(1); check("and then the ninth", client(() -> !Belt.active(mc.player) && mc.player.getInventory().selected == 8) && both("minecraft:air"));
        wheel(-1); check("scrolling down from the ninth too", both("minecraft:iron_pickaxe"));
        wheel(-1); check("and then the first", client(() -> mc.player.getInventory().selected == 0) && both("minecraft:torch"));

        // ---- wheel ----
        hold(BeltClient.KEY, true); sleep(500);
        check("holding opens the wheel", client(BeltClient::wheelOpen));
        shot("07_wheel");
        double w = client(() -> (double) mc.getWindow().getScreenWidth()), h = client(() -> (double) mc.getWindow().getScreenHeight());
        for (int i = 0; i < 6; i++) {
            if (!client(BeltClient::wheelOpen)) { hold(BeltClient.KEY, true); sleep(500); }
            double a = Math.PI * 2 * i / 6;
            mouse(w / 2 + Math.sin(a) * 100, h / 2 - Math.cos(a) * 100); sleep(200);
            if (i == 2) shot("08_wheel_sword");
            hold(BeltClient.KEY, false); sleep(300);
            check("the wheel gives " + IDS[i], both(IDS[i]));
        }
        check("the wheel is closed", client(() -> !BeltClient.wheelOpen()));
        hold(BeltClient.KEY, true); wheel(-1); wheel(-1); sleep(100);
        check("scrolling with the key held opens it", client(BeltClient::wheelOpen));
        hold(BeltClient.KEY, false); sleep(200);
        check("and goes on two tools", both(IDS[1]));

        // ---- offhand, drop, pick, commands, break ----
        srv(p -> p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH, 3))); sleep(200);
        tap(mc.options.keySwapOffhand);
        check("a torch is not traded into the tool slot", both(IDS[1]) && server(p -> p.getOffhandItem().is(Items.TORCH)));
        srv(p -> p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY)); sleep(200);
        run(() -> mc.player.setXRot(0)); 
        hold(mc.options.keyDrop, true); sleep(250); hold(mc.options.keyDrop, false); sleep(700); // ItemPhysic throws when the key is let go
        check("the drop key drops the tool, once", both("minecraft:air") && server(p -> p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(12)).stream().filter(e -> e.getItem().is(Items.IRON_SHOVEL)).count()) + count(Items.IRON_SHOVEL) == 1);
        shot("09_after_drop");
        check("the client still has all its torches", client(() -> mc.player.getInventory().getItem(0).getCount()) == 10);
        if (net.neoforged.fml.ModList.get().isLoaded("ars_nouveau")) for (String id : new String[]{"arcane_pedestal", "scribes_table", "enchanting_apparatus"}) {
            fill();
            BlockPos at2 = client(() -> mc.player.blockPosition().offset(1, 0, 1));
            srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "setblock " + at2.getX() + " " + at2.getY() + " " + at2.getZ() + " ars_nouveau:" + id));
            srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "setblock " + at2.getX() + " " + (at2.getY() - 1) + " " + at2.getZ() + " ars_nouveau:arcane_core"));
            sleep(500);
            run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(at2.getCenter(), net.minecraft.core.Direction.UP, at2, false)));
            sleep(600);
            int lies = server(p -> p.serverLevel().getBlockEntity(at2) instanceof net.minecraft.world.Container c && c.getItem(0).is(Items.IRON_SHOVEL) ? 1 : 0);
            check(id + ": the shovel is there or in the slot, never both, and no torch is gone (there: " + lies + ")", lies + count(Items.IRON_SHOVEL) == 1 && count(Items.TORCH) == 10);
            srv(p -> { if (p.serverLevel().getBlockEntity(at2) instanceof net.minecraft.world.Container c) c.clearContent(); p.serverLevel().removeBlock(at2, false); });
        }
        srv(p -> p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(12)).forEach(net.minecraft.world.entity.Entity::discard));
        fill();
        int torches = count(Items.TORCH);
        srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH, 5))); sleep(200);
        check("what a command puts in the hand is kept", count(Items.TORCH) == torches + 5 && server(p -> Belt.held(p).isEmpty()));
        fill();
        srv(p -> { p.setInvulnerable(false); Belt.held(p).hurtAndBreak(100000, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND); }); sleep(500);
        check("a broken tool leaves an empty hand", both("minecraft:air") && server(p -> Belt.get(p, 1).isEmpty()));
        fill();
        srv(p -> { p.getInventory().pickSlot(20); p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(p.getInventory().selected)); });
        check("picking from the inventory goes to the hotbar", both("minecraft:iron_pickaxe") && client(() -> !Belt.active(mc.player)) && server(p -> !Belt.active(p)));

        // ---- taking it out while held, other worlds, death ----
        run(() -> Belt.select(mc.player, 2));
        check("the sword again", both(IDS[2]));
        open(); tab("equipment");
        int b2 = start(NexusMenu.G_BELT);
        quick(b2 + 2);
        check("taken out of its slot it leaves the hand", both("minecraft:air") && count(Items.DIAMOND_SWORD) == 1);
        close();
        fill();
        srv(p -> p.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(p.server.getLevel(net.minecraft.world.level.Level.END), new net.minecraft.world.phys.Vec3(100, 60, 0), net.minecraft.world.phys.Vec3.ZERO, 0, 0, net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING)));
        until(() -> mc.level != null && mc.level.dimension() == net.minecraft.world.level.Level.END, 20000); sleep(2500);
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        check("still held in another dimension", both(IDS[2]) && client(() -> Belt.active(mc.player)));
        srv(p -> { p.setInvulnerable(false); p.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY).set(false, p.server); p.kill(); });
        until(() -> mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen, 8000); sleep(500);
        run(() -> { mc.player.respawn(); mc.setScreen(null); }); sleep(3000);
        check("after death the hotbar is back and nothing is doubled", client(() -> !Belt.active(mc.player)) && server(p -> !Belt.active(p)) && count(Items.DIAMOND_SWORD) == 0);
        List<String> left = server(p -> { var l = new java.util.ArrayList<String>(); for (int k = 0; k < 6; k++) l.add(Belt.get(p, k).toString()); return l; });
        log("tool slots after death: " + left);
        log("done " + passed + " passed, " + failed + " failed");
    }

    /** With server.py: everything goes over the network, and the server runs without any client class. */
    static void dedicated() throws Exception {
        Lan.hear("hosting");
        Lan.connect("joined the dedicated server");
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        Lan.console("clear Guest", "give Guest minecraft:iron_pickaxe", "give Guest farmersdelight:iron_knife");
        check("Nexus opens", open());
        quick(find(Items.IRON_PICKAXE)); quick(find(item("farmersdelight:iron_knife", 1).getItem())); sleep(500);
        check("the server put both in their slots", !Lan.has("container.*", "minecraft:iron_pickaxe") && !Lan.has("container.*", "farmersdelight:iron_knife"));
        close();
        check("the hand is empty", !Lan.has("weapon.mainhand", "minecraft:iron_pickaxe"));
        tap(BeltClient.KEY);
        check("the server has the pickaxe in the hand", hand().equals("minecraft:iron_pickaxe") && Lan.has("weapon.mainhand", "minecraft:iron_pickaxe"));
        hold(BeltClient.KEY, true); wheel(1); hold(BeltClient.KEY, false); sleep(500);
        check("then the knife", hand().equals("farmersdelight:iron_knife") && Lan.has("weapon.mainhand", "farmersdelight:iron_knife"));
        Lan.disconnect();
        Lan.connect("joined again");
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        sleep(1000);
        check("after joining again the hotbar is selected on both sides", client(() -> !Belt.active(mc.player)) && !Lan.has("weapon.mainhand", "farmersdelight:iron_knife"));
        check("and the tools are still there", client(() -> Belt.get(mc.player, 0).is(Items.IRON_PICKAXE) && !Belt.get(mc.player, 5).isEmpty()));
        java.nio.file.Files.createFile(Lan.SYNC.resolve("left"));
    }
}
