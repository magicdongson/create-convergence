package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.GridClear;
import dev.convergence.nexus.NexusMenu;
import java.util.TreeMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** "Clear Items" gives back every item of the grid, once, with its components, and drops what does not fit. */
final class ClearGrid {
    static ItemStack named() { ItemStack s = new ItemStack(Items.DIAMOND_PICKAXE); s.set(DataComponents.CUSTOM_NAME, Component.literal("Kept")); s.setDamageValue(77); return s; }
    /** Everything the player has or that lies around, with components. */
    static TreeMap<String, Integer> all() {
        return server(p -> {
            var m = new TreeMap<String, Integer>();
            java.util.function.Consumer<ItemStack> add = s -> { if (!s.isEmpty()) m.merge(s.getItem() + " " + s.getComponentsPatch(), s.getCount(), Integer::sum); };
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) add.accept(p.getInventory().getItem(i));
            for (var s : p.containerMenu.slots) if (s.container instanceof CraftingContainer) add.accept(s.getItem());
            for (var e : p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(16))) add.accept(e.getItem());
            return m;
        });
    }
    static int dropped() { return server(p -> p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(16)).size()); }
    static void sweep() { srv(p -> { p.getInventory().clearContent(); p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(16)).forEach(e -> e.discard()); }); }
    static boolean gridEmpty() { return server(p -> !GridClear.holds(p.containerMenu)) && client(() -> !GridClear.holds(mc.player.containerMenu)); }
    static void press() {
        double[] b = client(() -> new double[]{nexus().getGuiLeft() + 50, nexus().getGuiTop() + 23 + 8 + 57 + 7});
        hover(b[0], b[1]);
        click(b[0], b[1], 0);
        settle();
    }
    static void grid() {
        srv(p -> {
            ItemStack[] in = {new ItemStack(Items.OAK_PLANKS, 40), named(), item("farmersdelight:tomato", 9), new ItemStack(Items.ENDER_PEARL, 16), item("create:andesite_alloy", 64), new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.OAK_PLANKS, 64), ItemStack.EMPTY, new ItemStack(Items.STICK, 3)};
            for (int i = 0; i < 9; i++) smenu(p).slots.get(NexusMenu.CRAFT + i).set(in[i].copy());
            p.containerMenu.broadcastChanges();
        });
        settle();
    }

    static void main() {
        if (mc.player == null) create();
        close();
        sweep();
        srv(p -> p.getInventory().add(new ItemStack(Items.CRAFTING_TABLE)));
        open();
        if (client(() -> menu().slots.get(NexusMenu.CRAFT).x < -1000)) pane(2);
        shot("clear_00_empty");
        grid();
        double[] b = client(() -> new double[]{nexus().getGuiLeft() + 50, nexus().getGuiTop() + 23 + 8 + 57 + 7});
        hover(b[0], b[1]);
        shot("clear_01_full");
        var before = all();
        press();
        check("grid empty, on both sides", gridEmpty());
        check("the same items, none dropped: " + all(), all().equals(before) && dropped() == 0);
        check("no desync " + desync(), desync().isEmpty());
        shot("clear_02_cleared");
        press();
        check("a second press changes nothing", all().equals(before));
        // a full inventory
        srv(p -> { for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).isEmpty()) p.getInventory().setItem(i, new ItemStack(Items.COBBLESTONE, 64)); for (int i = 0; i < 36; i++) if (!p.getInventory().getItem(i).is(Items.CRAFTING_TABLE)) p.getInventory().setItem(i, new ItemStack(Items.COBBLESTONE, 64)); });
        settle();
        grid();
        before = all();
        press();
        check("full: grid empty", gridEmpty());
        check("full: everything lies on the ground (" + dropped() + ")", dropped() >= 1 && all().equals(before));
        check("no desync " + desync(), desync().isEmpty());
        // three packets at once
        sweep();
        srv(p -> p.getInventory().add(new ItemStack(Items.CRAFTING_TABLE)));
        settle();
        grid();
        before = all();
        run(() -> { for (int i = 0; i < 3; i++) net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.convergence.nexus.net.Net.Action(menu().containerId, "clear_grid", "", 0)); });
        settle();
        check("three requests at once copy nothing", gridEmpty() && all().equals(before));
        close();
        // the vanilla inventory and the crafting table
        run(() -> dev.convergence.nexus.client.NexusClient.openVanilla());
        settle();
        vanilla("inventory", 1, 4);
        close();
        srv(p -> { var at = p.blockPosition().offset(0, 0, 2); p.level().setBlockAndUpdate(at, Blocks.CRAFTING_TABLE.defaultBlockState()); p.openMenu(p.level().getBlockState(at).getMenuProvider(p.level(), at)); });
        settle();
        vanilla("table", 1, 9);
        close();
        sweep();
    }

    static void vanilla(String name, int from, int n) {
        log(name + " is " + client(() -> String.valueOf(mc.screen)));
        double[] b = client(() -> { if (mc.screen == null) return null; for (var w : mc.screen.children()) if (w.getClass().getSimpleName().equals("ClearButton")) { var a = (net.minecraft.client.gui.components.AbstractWidget) w; return new double[]{a.getX() + 9, a.getY() + 9}; } return null; });
        check(name + ": the button is there", b != null);
        if (b == null) { shot("clear_" + name); return; }
        srv(p -> { for (int i = 0; i < n; i++) p.containerMenu.slots.get(from + i).set(i == 1 ? named() : new ItemStack(Items.OAK_PLANKS, 20 + i)); p.containerMenu.broadcastChanges(); });
        settle();
        hover(b[0], b[1]);
        sleep(700);
        shot("clear_" + name);
        var before = all();
        click(b[0], b[1], 0);
        settle();
        check(name + ": grid empty and nothing lost", gridEmpty() && all().equals(before) && dropped() == 0);
    }
}
