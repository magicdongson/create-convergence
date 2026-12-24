package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.net.Net;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.network.PacketDistributor;

/** Part f: the recipe book, the slot for a crafting table and the level above the model. */
final class Book {
    static void fill(String id, boolean most) {
        run(() -> {
            CompoundTag d = new CompoundTag();
            d.putString("id", id);
            d.putBoolean("most", most);
            PacketDistributor.sendToServer(new Net.Data(menu().containerId, "recipe", NexusMenu.G_CRAFT, d));
        });
        settle();
    }

    static int grid(int cell) { return sat(NexusMenu.CRAFT + cell).getCount(); }
    static int count(Item i) { return server(p -> p.getInventory().countItem(i)); }
    static void type(String s) { run(() -> { for (char c : s.toCharArray()) mc.screen.charTyped(c, 0); }); }

    static void main(boolean curios, boolean packs) {
        srv(p -> {
            p.getInventory().clearContent();
            for (ItemStack s : new ItemStack[]{new ItemStack(Items.IRON_INGOT, 20), new ItemStack(Items.STICK, 9), new ItemStack(Items.OAK_PLANKS, 12), new ItemStack(Items.BIRCH_PLANKS, 5)}) p.getInventory().add(s);
            if (packs) p.getInventory().add(item("backpacked:backpack", 1));
            ItemStack named = new ItemStack(Items.IRON_INGOT, 7);
            named.set(DataComponents.CUSTOM_NAME, Component.literal("Keepsake"));
            p.getInventory().add(named);
        });
        settle();
        tab("equipment");
        shot("80_level");
        pane(2);
        fill("minecraft:iron_pickaxe", false);
        check("a 3x3 recipe is refused without a table", grid(0) == 0 && count(Items.IRON_INGOT) == 27);
        sleep(1500);
        shot("81_book_2x2");
        srv(p -> p.getInventory().add(new ItemStack(Items.CRAFTING_TABLE, 3)));
        settle();
        if (curios) {
            quick(find(Items.CRAFTING_TABLE));
            int t = start(NexusMenu.G_TABLE);
            check("a crafting table goes into its slot, one of them", sat(t).is(Items.CRAFTING_TABLE) && sat(t).getCount() == 1 && count(Items.CRAFTING_TABLE) == 2);
            srv(p -> p.getInventory().clearOrCountMatchingItems(s -> s.is(Items.CRAFTING_TABLE), 2, p.inventoryMenu.getCraftSlots()));
            settle();
            sleep(500);
            check("the slot alone opens the 3x3 grid", client(() -> menu().craftCellOpen(8)) && server(p -> smenu(p).craftCellOpen(8)));
        }
        var before = server(NexusTest::census);
        fill("minecraft:iron_pickaxe", false);
        check("the book lays out a pickaxe", grid(0) == 1 && grid(1) == 1 && grid(2) == 1 && grid(4) == 1 && grid(7) == 1 && grid(3) == 0 && sat(NexusMenu.RESULT).is(Items.IRON_PICKAXE));
        fill("minecraft:iron_pickaxe", false);
        check("a second click adds one more", grid(0) == 2 && grid(7) == 2);
        fill("minecraft:iron_pickaxe", true);
        check("shift takes as many as possible: " + grid(0), grid(0) == 4);
        check("named items are left alone", server(p -> { for (ItemStack s : p.getInventory().items) if (s.has(DataComponents.CUSTOM_NAME)) return s.getCount(); return 0; }) == 7);
        check("filling keeps every item: " + before + " / " + server(NexusTest::census), before.equals(server(NexusTest::census)));
        fill("minecraft:chest", false);
        check("mixed planks make a chest", sat(NexusMenu.RESULT).is(Items.CHEST));
        fill("minecraft:nope", false); fill("", true); fill("minecraft:smelting/iron", true);
        check("unknown recipes change nothing", sat(NexusMenu.RESULT).is(Items.CHEST) && before.equals(server(NexusTest::census)));
        if (packs) {
            pane(0);
            quick(find(pack()));
            pane(2);
            settle();
            srv(p -> smenu(p).slotsOf("backpack/0").get(0).set(new ItemStack(Items.DIAMOND, 9)));
            settle();
            fill("minecraft:diamond_block", false);
            check("ingredients come out of the backpack", sat(NexusMenu.RESULT).is(Items.DIAMOND_BLOCK));
            quick(NexusMenu.RESULT);
            check("and are spent once", server(p -> smenu(p).slotsOf("backpack/0").get(0).getItem().isEmpty()) && count(Items.DIAMOND_BLOCK) == 1);
        }
        // the panel itself
        inPane(30, 74);
        type("iron_pick");
        run(() -> { for (int i = 0; i < 9; i++) mc.screen.keyPressed(259, 0, 0); });
        type("pickaxe @minecraft");
        sleep(1500);
        shot("82_book_search");
        inPane(14, 95);
        check("a click on a cell fills the grid", !sat(NexusMenu.RESULT).isEmpty() && sat(NexusMenu.RESULT).getItem() instanceof net.minecraft.world.item.PickaxeItem);
        check("typing did not close the screen", client(() -> nexus() != null));
        run(() -> { for (int i = 0; i < 30; i++) mc.screen.keyPressed(259, 0, 0); });
        inPane(102 - 14, 74);
        settle();
        shot("83_book_everything");
        for (int i = 0; i < 40; i++) run(() -> mc.screen.mouseScrolled(nexus().getGuiLeft() + 40, nexus().getGuiTop() + 130, 0, -1));
        shot("84_book_scrolled");
        close(); open(); pane(2);
        inPane(30, 74);
        type("beacon");
        settle();
        inPane(14, 95);
        shot("85_book_preview");
        run(() -> { for (int i = 0; i < 30; i++) mc.screen.keyPressed(259, 0, 0); });
        inPane(102 - 14, 74);
        // random recipes with a full, varied inventory
        srv(p -> {
            var r = p.getRandom();
            Item[] some = {Items.OAK_PLANKS, Items.STICK, Items.IRON_INGOT, Items.COBBLESTONE, Items.STRING, Items.OAK_LOG, Items.REDSTONE, Items.GOLD_INGOT, Items.LEATHER, Items.PAPER, Items.GLASS, Items.WHITE_WOOL, Items.DIAMOND};
            for (int i = 0; i < 36; i++) p.getInventory().setItem(i, new ItemStack(some[i % some.length], 1 + r.nextInt(64)));
        });
        settle();
        var full = server(NexusTest::census);
        List<String> ids = server(p -> p.server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream().map(h -> h.id().toString()).filter(s -> s.startsWith("minecraft:")).toList());
        int filled = 0;
        var rnd = new java.util.Random(5);
        for (int i = 0; i < 400; i++) {
            String id = ids.get(rnd.nextInt(ids.size()));
            boolean most = rnd.nextBoolean();
            run(() -> { CompoundTag d = new CompoundTag(); d.putString("id", id); d.putBoolean("most", most); PacketDistributor.sendToServer(new Net.Data(menu().containerId, "recipe", NexusMenu.G_CRAFT, d)); });
            if (i % 10 == 0) { sleep(60); if (!sat(NexusMenu.RESULT).isEmpty()) filled++; }
        }
        settle();
        Map<String, Integer> now = server(NexusTest::census);
        check("400 random fills (" + filled + " of 40 samples made something) lose and copy nothing: " + diff(full, now), full.equals(now));
        check("in sync: " + desync(), desync().isEmpty());
        close(); open(); pane(2);
        check("closing gives the grid back", full.equals(server(NexusTest::census)));
        // every theme and every size
        for (var t : ClientConfig.Theme.values()) {
            run(() -> ClientConfig.set(ClientConfig.THEME, t));
            settle();
            shot("86_" + t.name().toLowerCase());
        }
        run(() -> ClientConfig.set(ClientConfig.THEME, ClientConfig.Theme.DARK));
        for (int s : new int[]{1, 2, 3, 4}) {
            close();
            run(() -> ClientConfig.set(ClientConfig.SCALE, s));
            open(); pane(2); settle();
            boolean inside = client(() -> { for (Slot x : menu().slots) if (x.x > -1000 && (nexus().getGuiLeft() + x.x < 0 || nexus().getGuiTop() + x.y < 0)) return false; return true; });
            check("scale " + s + " fits", inside);
            shot("87_scale" + s);
            pane(0);
            shot("88_level" + s);
        }
        close();
        run(() -> ClientConfig.set(ClientConfig.SCALE, 0));
        open();
    }

    private static String diff(Map<String, Integer> a, Map<String, Integer> b) {
        var d = new java.util.TreeMap<String, String>();
        for (var m : List.of(a, b)) for (String k : m.keySet()) if (!a.getOrDefault(k, 0).equals(b.getOrDefault(k, 0))) d.put(k, a.getOrDefault(k, 0) + "->" + b.getOrDefault(k, 0));
        return d.toString();
    }
}
