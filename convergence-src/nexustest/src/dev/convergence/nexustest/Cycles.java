package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.client.CycleButton;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.RecipeCycle;
import dev.convergence.nexus.client.SearchBox;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

/** The recipe button in Nexus and in the other crafting screens, and the X and the clearing of the search boxes. */
final class Cycles {
    static final Item A = Items.DIAMOND, B = Items.EMERALD, C = Items.AMETHYST_SHARD;

    static Object in(Object o, String f) { return client(() -> { try { Class<?> c = o.getClass(); while (true) try { var x = c.getDeclaredField(f); x.setAccessible(true); return x.get(o); } catch (NoSuchFieldException e) { c = c.getSuperclass(); if (c == null) throw e; } } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
    static Object call(Object o, String m) { return client(() -> { try { var x = o.getClass().getDeclaredMethod(m); x.setAccessible(true); return x.invoke(o); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
    static Object book() { return in(nexus(), "book"); }
    static Object cycle() { return in(book(), "cycle"); }
    static int n() { Object c = cycle(); return c == null ? 0 : ((List<?>) call(c, "recipes")).size(); }
    static int at() { Object c = cycle(); return c == null ? -1 : (int) call(c, "at"); }
    static void press(int button) { double x = (int) call(book(), "cycleX") + 15, y = (int) call(book(), "cycleY") + 6; click(x, y, button); sleep(400); }

    /** Three things from dirt and gravel, as only packs do it. */
    static void recipes() {
        srv(p -> {
            var m = p.server.getRecipeManager();
            List<RecipeHolder<?>> l = new ArrayList<>(m.getRecipes());
            l.removeIf(h -> h.id().getNamespace().equals("nexustest"));
            for (Item i : List.of(A, B, C)) l.add(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath("nexustest", i.toString().replace(':', '_')),
                    new ShapelessRecipe("", CraftingBookCategory.MISC, new ItemStack(i), NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.DIRT), Ingredient.of(Items.GRAVEL)))));
            m.replaceRecipes(l);
            p.connection.send(new ClientboundUpdateRecipesPacket(m.getOrderedRecipes()));
        });
        sleep(2500);
    }
    static ItemStack result() { return server(p -> { for (Slot s : p.containerMenu.slots) if (s.container instanceof ResultContainer) return s.getItem().copy(); return ItemStack.EMPTY; }); }
    static ItemStack shownResult() { return client(() -> { for (Slot s : mc.player.containerMenu.slots) if (s.container instanceof ResultContainer) return s.getItem().copy(); return ItemStack.EMPTY; }); }

    static void main() {
        create();
        run(() -> mc.getToasts().clear());
        conflicts();
        recipes();
        srv(p -> { p.setInvulnerable(true); var i = p.getInventory(); i.clearContent(); i.setItem(9, new ItemStack(Items.DIRT, 10)); i.setItem(10, new ItemStack(Items.GRAVEL, 10)); i.setItem(11, new ItemStack(Items.OAK_PLANKS, 8)); i.setItem(12, new ItemStack(Items.BAMBOO, 8)); i.setItem(13, new ItemStack(Items.CRAFTING_TABLE)); });
        sleep(500);
        nexusGrid();
        search();
        vanilla();
        others();
    }

    static void lay() { clickSlot(NexusMenu.MAIN, 0); clickSlot(NexusMenu.CRAFT, 0); clickSlot(NexusMenu.MAIN + 1, 0); clickSlot(NexusMenu.CRAFT + 1, 0); sleep(400); }

    static void nexusGrid() {
        check("Nexus opens", open()); pane(2); sleep(800);
        check("no button over an empty grid", n() == 0);
        shot("cycle_00_none");
        clickSlot(NexusMenu.MAIN, 0); clickSlot(NexusMenu.CRAFT, 0); sleep(400);
        check("no button for dirt alone", n() == 0);
        clickSlot(NexusMenu.MAIN + 1, 0); clickSlot(NexusMenu.CRAFT + 1, 0); sleep(500);
        List<Item> listed = client(() -> RecipeCycle.results(menu().slotsOf(NexusMenu.G_CRAFT).stream().map(Slot::getItem).toList(), 3, 3).stream().map(o -> o.out().getItem()).toList());
        int start = at(); // with many mods the server's order is another one than the client's: the game may begin anywhere in the list
        List<Item> out = new ArrayList<>(listed); java.util.Collections.rotate(out, -Math.max(start, 0));
        log("options " + listed + ", the game takes number " + (start + 1));
        check("three results are offered", n() == 3 && out.size() == 3);
        check("the first is what the game takes", result().is(out.get(0)) && start >= 0);
        press(0);
        check("a click takes the second: server " + result(), result().is(out.get(1)) && shownResult().is(out.get(1)) && at() == (start + 1) % 3);
        double x = (int) call(book(), "cycleX") + 15, y = (int) call(book(), "cycleY") + 6;
        hover(x, y); shot("cycle_01_results");
        press(0); check("and the third", result().is(out.get(2)) && at() == (start + 2) % 3);
        press(0); check("and round again", result().is(out.get(0)) && at() == (start + 0) % 3);
        press(1); check("the right button goes back", result().is(out.get(2)) && at() == (start + 2) % 3);
        press(0); press(0);
        for (int i = 0; i < 4; i++) run(() -> mc.screen.mouseClicked(x, y, 0));
        sleep(700);
        check("four quick clicks end four further", at() == (start + 1 + 4) % 3 && result().is(listed.get(at())));
        while (at() != (start + 1) % 3) press(0);
        quick(NexusMenu.RESULT); sleep(500);
        check("shift-click makes the chosen one only: " + server(p -> p.getInventory().countItem(out.get(1))), server(p -> p.getInventory().countItem(out.get(1)) == 10 && p.getInventory().countItem(out.get(0)) == 0 && p.getInventory().countItem(out.get(2)) == 0));
        check("no button when the grid is used up", n() == 0);
        srv(p -> { p.getInventory().setItem(9, new ItemStack(Items.DIRT, 10)); p.getInventory().setItem(10, new ItemStack(Items.GRAVEL, 10)); }); sleep(400);
        lay();
        check("the choice comes back with the items", result().is(out.get(1)) && at() == (start + 1) % 3);
        close(); srv(p -> { p.getInventory().clearContent(); p.getInventory().setItem(9, new ItemStack(Items.DIRT, 10)); p.getInventory().setItem(10, new ItemStack(Items.GRAVEL, 10)); p.getInventory().setItem(11, new ItemStack(Items.OAK_PLANKS, 8)); p.getInventory().setItem(12, new ItemStack(Items.BAMBOO, 8)); p.getInventory().setItem(13, new ItemStack(Items.CRAFTING_TABLE)); });
        open(); pane(2); sleep(300); lay();
        check("also after closing and opening", result().is(out.get(1)) && at() == (start + 1) % 3);
        run(() -> PacketDistributor.sendToServer(new Net.Choose(menu().containerId, ResourceLocation.parse("minecraft:beacon")))); sleep(400);
        check("a recipe that does not fit changes nothing", result().is(out.get(1)));
        run(() -> PacketDistributor.sendToServer(new Net.Choose(menu().containerId + 1, ResourceLocation.parse("nexustest:minecraft_diamond")))); sleep(400);
        check("nor does another menu's number", result().is(out.get(1)));
        act("clear_grid", "", 0);

        // the same thing from other items: sticks
        until(() -> n() == 0, 2000);
        var box = (net.minecraft.client.gui.components.EditBox) in(nexus(), "bookSearch");
        run(() -> box.setValue("stick")); sleep(1500);
        double[] c = client(() -> { List<?> l = (List<?>) in(book(), "shown"); for (int i = 0; i < l.size(); i++) if (((ItemStack) in(l.get(i), "out")).is(Items.STICK)) return new double[]{(int) in(book(), "x") + 5 + i % 5 * 18 + 9, (int) in(book(), "y") + 100 + i / 5 * 18 + 9}; return null; });
        check("sticks are in the book", c != null);
        if (c == null) return;
        click(c[0], c[1], 0); sleep(700);
        int many = n();
        log("recipes for sticks " + many);
        check("sticks have more than one recipe, one is laid out", many > 1 && result().is(Items.STICK));
        ItemStack first = sat(NexusMenu.CRAFT);
        hover((int) call(book(), "cycleX") + 15, (int) call(book(), "cycleY") + 6); shot("cycle_02_recipes");
        press(0);
        boolean laid = result().is(Items.STICK) && !sat(NexusMenu.CRAFT).is(first.getItem());
        check("a click lays out the next one: " + first + " then " + sat(NexusMenu.CRAFT) + " " + sat(NexusMenu.CRAFT + 3), many > 2 || laid);
        shot("cycle_03_next");
        srv(p -> { for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).is(Items.OAK_PLANKS) || p.getInventory().getItem(i).is(Items.BAMBOO)) p.getInventory().setItem(i, ItemStack.EMPTY); }); sleep(1200);
        int before = at();
        for (int i = 0; i < many && in(book(), "ghost") == null; i++) press(0);
        sleep(400);
        check("without the items the next one is only shown", in(book(), "ghost") != null && n() == many && !sat(NexusMenu.CRAFT).is(Items.OAK_PLANKS) && result().isEmpty());
        hover((int) call(book(), "cycleX") + 15, (int) call(book(), "cycleY") + 6); shot("cycle_04_missing");
        check("in sync: " + desync(), desync().isEmpty());
        run(() -> box.setValue(""));
        close();
    }

    // ---- search ----

    static SearchBox box(String f) { return (SearchBox) in(nexus(), f); }
    static void type(String s) { run(() -> { for (char c : s.toCharArray()) mc.screen.charTyped(c, 0); }); sleep(200); }
    static double[] cross(SearchBox b) { return new double[]{b.getX() + b.getWidth() - 7, b.getY() + b.getHeight() / 2.0}; }

    static void search() {
        srv(p -> { p.getInventory().clearContent(); p.getInventory().setItem(9, new ItemStack(Items.DIRT, 10)); p.getInventory().setItem(10, new ItemStack(Items.STONE, 10)); });
        run(() -> ClientConfig.set(ClientConfig.SEARCH_CLEAR, true));
        open(); pane(1); sleep(300);
        SearchBox b = box("search");
        double[] x = cross(b);
        check("no X in an empty box", !client(() -> b.overX(x[0], x[1])));
        shot("search_00_empty");
        type("a very long search that goes past the end");
        check("typing goes into the box", b.getValue().startsWith("a very long") && client(() -> b.overX(x[0], x[1])));
        hover(x[0], x[1]); shot("search_01_long");
        click(x[0], x[1], 0);
        check("the X empties it and the box keeps the cursor", b.getValue().isEmpty() && b.isFocused());
        type("dirt");
        check("typing goes on", b.getValue().equals("dirt"));
        shot("search_02_x");
        click(b.getX() + 8, b.getY() + 7, 0);
        check("a click on the text changes nothing", b.getValue().equals("dirt") && b.isFocused());
        close(); open(); pane(1);
        check("option on: gone after closing", box("search").getValue().isEmpty());
        type("dirt");
        double[] s = client(() -> new double[]{nexus().getGuiLeft() + (int) in(nexus(), "railX") + 11, nexus().getGuiTop() + 10});
        click(s[0], s[1], 0); until(() -> mc.screen instanceof dev.convergence.nexus.client.SettingsScreen, 3000);
        shot("search_03_settings");
        close(); until(() -> nexus() != null, 5000); sleep(500);
        check("back from the settings it is still there", nexus() != null && box("search").getValue().equals("dirt"));
        BlockPos at = server(p -> p.blockPosition().offset(2, 0, 0));
        srv(p -> Terminals.block(p, at, "minecraft:chest"));
        Terminals.use(at);
        check("option on: gone in the next inventory", nexus() == null || box("search").getValue().isEmpty());
        close();
        run(() -> ClientConfig.set(ClientConfig.SEARCH_CLEAR, false));
        open(); if (!box("search").visible) pane(1);
        run(() -> { nexus().setFocused(box("search")); box("search").setFocused(true); }); type("dirt");
        close(); open();
        check("option off: still there after closing", box("search").getValue().equals("dirt"));
        close(); Terminals.use(at);
        check("option off: and in the next inventory", nexus() == null || box("search").getValue().equals("dirt"));
        close();
        run(() -> ClientConfig.set(ClientConfig.SEARCH_CLEAR, true)); sleep(300);
        srv(p -> Terminals.block(p, at, "minecraft:air"));
    }

    // ---- other screens ----

    static CycleButton button() { return client(() -> { if (mc.screen != null) for (var c : mc.screen.children()) if (c instanceof CycleButton b) return b; return null; }); }

    /** Lays dirt and gravel into the grid of whatever is open and goes through the results. */
    static void through(String name) {
        CycleButton b = button();
        check(name + ": the button is known", b != null);
        if (b == null) { shot("cycle_" + name); return; }
        check(name + ": hidden over an empty grid", !client(b::there));
        srv(p -> { for (Slot s : p.containerMenu.slots) if (s.container instanceof CraftingContainer c) { c.setItem(0, new ItemStack(Items.DIRT, 5)); c.setItem(1, new ItemStack(Items.GRAVEL, 5)); break; } p.containerMenu.broadcastChanges(); });
        sleep(900);
        ItemStack r0 = result();
        check(name + ": there for dirt and gravel, " + r0, client(b::there) && !r0.isEmpty());
        double x = b.getX() + 14, y = b.getY() + 6;
        click(x, y, 0); sleep(700);
        ItemStack r1 = result();
        check(name + ": the next result, " + r1, !r1.isEmpty() && !r1.is(r0.getItem()) && client(b::chosen).is(r1.getItem()));
        hover(x, y); shot("cycle_" + name);
        int res = server(p -> { for (Slot s : p.containerMenu.slots) if (s.container instanceof ResultContainer) return s.index; return -1; });
        run(() -> mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, res, 0, net.minecraft.world.inventory.ClickType.PICKUP, mc.player)); sleep(500);
        check(name + ": and that is what one gets", server(p -> p.containerMenu.getCarried().is(r1.getItem()) || p.getInventory().countItem(r1.getItem()) > 0) && result().is(r1.getItem()));
        close();
        srv(p -> p.getInventory().clearContent());
    }

    static void vanilla() {
        srv(p -> p.getInventory().clearContent());
        BlockPos at = server(p -> p.blockPosition().offset(2, 0, 0));
        srv(p -> Terminals.block(p, at, "minecraft:crafting_table"));
        Terminals.use(at); through("table");
        open(); run(() -> { try { var m = Class.forName("dev.convergence.nexus.client.NexusClient").getDeclaredMethod("openVanilla"); m.setAccessible(true); m.invoke(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        until(() -> mc.screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, 5000); sleep(600);
        through("inventory");
        srv(p -> Terminals.block(p, at, "minecraft:air"));
    }

    static void others() {
        BlockPos at = server(p -> p.blockPosition().offset(2, 0, 0));
        if (ModList.get().isLoaded("immersiveengineering")) { srv(p -> Terminals.block(p, at, "immersiveengineering:craftingtable")); Terminals.use(at); through("engineer"); }
        if (ModList.get().isLoaded("thaumaturge")) { srv(p -> Terminals.block(p, at, "thaumaturge:arcane_workbench"));
            srv(p -> p.openMenu((net.minecraft.world.MenuProvider) p.level().getBlockEntity(at), b -> b.writeBlockPos(at))); // a click needs Thaumaturge's research
            until(() -> mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>, 5000); sleep(900); through("arcane"); }
        if (ModList.get().isLoaded("ars_nouveau")) {
            srv(p -> { Terminals.block(p, at.south(), "minecraft:chest"); Terminals.block(p, at, "ars_nouveau:storage_lectern"); });
            sleep(300); Terminals.use(at); log("lectern: " + client(() -> String.valueOf(mc.screen)));
            if (client(() -> mc.screen != null)) through("lectern");
        }
        close();
        if (ModList.get().isLoaded("brassterminal")) {
            run(() -> ClientConfig.set(ClientConfig.TERMINALS, false));
            srv(p -> { Terminals.block(p, at.south(), "minecraft:chest"); Terminals.block(p, at, "brassterminal:crafting_terminal"); });
            sleep(500); Terminals.use(at); through("terminal");
            run(() -> ClientConfig.set(ClientConfig.TERMINALS, true));
            Terminals.use(at); sleep(500);
            check("the terminal opens in Nexus", nexus() != null && client(() -> menu().group(NexusMenu.G_TERMINAL_CRAFT) != null));
            if (nexus() == null) return;
            int g = start(NexusMenu.G_TERMINAL_CRAFT);
            srv(p -> { p.getInventory().clearContent(); smenu(p).slots.get(g + 1).set(new ItemStack(Items.DIRT, 5)); smenu(p).slots.get(g + 2).set(new ItemStack(Items.GRAVEL, 5)); p.containerMenu.broadcastChanges(); });
            sleep(900);
            ItemStack r0 = sat(g);
            check("three results in the terminal's grid", n() == 3 && !r0.isEmpty());
            press(0);
            check("the next one there: " + r0 + ", " + sat(g), !sat(g).isEmpty() && !sat(g).is(r0.getItem()) && NexusTest.at(g).is(sat(g).getItem()));
            SearchBox t = box("terminalSearch");
            run(() -> { nexus().setFocused(t); t.setFocused(true); }); type("gravel");
            shot("cycle_terminal_nexus");
            double[] x = cross(t);
            click(x[0], x[1], 0);
            check("the X empties the terminal's search", t.getValue().isEmpty() && dev.convergence.nexus.client.page.TerminalPage.query().isEmpty());
            type("gravel"); close(); Terminals.use(at);
            check("and closing does too", box("terminalSearch").getValue().isEmpty());
            close();
        }
    }

    // ---- what the pack really has ----

    /** Recipes whose items also make something else. The full list goes to the log. */
    static void conflicts() {
        run(() -> {
            var level = mc.level;
            var all = level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING);
            Map<Integer, List<RecipeHolder<CraftingRecipe>>> by = new HashMap<>();
            for (var h : all) { long n = h.value().getIngredients().stream().filter(i -> !i.isEmpty()).count(); if (!h.value().isSpecial() && n > 0) by.computeIfAbsent((int) n, k -> new ArrayList<>()).add(h); }
            var found = new java.util.concurrent.ConcurrentSkipListMap<String, String>();
            by.values().stream().flatMap(List::stream).parallel().forEach(h -> { try {
                var l = h.value().getIngredients();
                int w = h.value() instanceof ShapedRecipe s ? s.getWidth() : Math.min(3, l.size()), ht = h.value() instanceof ShapedRecipe s ? s.getHeight() : (l.size() + 2) / 3;
                if (w > 3 || ht > 3) return;
                List<ItemStack> cells = new ArrayList<>(java.util.Collections.nCopies(w * ht, ItemStack.EMPTY));
                for (int i = 0; i < l.size(); i++) if (!l.get(i).isEmpty()) { if (l.get(i).getItems().length == 0) return; cells.set(i, l.get(i).getItems()[0]); }
                var in = CraftingInput.of(w, ht, cells);
                ItemStack mine = h.value().assemble(in, level.registryAccess());
                for (var o : by.get((int) l.stream().filter(i -> !i.isEmpty()).count())) if (o != h && o.value().matches(in, level)) {
                    ItemStack other = o.value().assemble(in, level.registryAccess());
                    if (!ItemStack.matches(mine, other)) found.put(h.id().compareTo(o.id()) < 0 ? h.id() + " | " + o.id() : o.id() + " | " + h.id(), mine + " / " + other);
                }
            } catch (RuntimeException e) { /* a recipe that needs more than items */ } });
            log("crafting recipes " + all.size() + ", pairs that share their items: " + found.size());
            found.forEach((k, v) -> log("  shares: " + k + " -> " + v));
            List<ItemStack> cells = List.of(new ItemStack(Items.IRON_INGOT), ItemStack.EMPTY, ItemStack.EMPTY, new ItemStack(Items.STICK), ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
            RecipeCycle.results(List.of(new ItemStack(Items.DIRT)), 1, 1);
            long t = System.nanoTime(); RecipeCycle.results(cells, 3, 3); long one = System.nanoTime() - t;
            t = System.nanoTime(); for (int i = 0; i < 100; i++) RecipeCycle.results(cells, 3, 3); long again = (System.nanoTime() - t) / 100;
            log("looking through all recipes once: " + one / 1000 + " us, unchanged grid: " + again / 1000.0 + " us");
        });
    }
}
