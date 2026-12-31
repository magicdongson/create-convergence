package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.client.Descriptions;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.terminal.TerminalMenu;
import dev.convergence.terminal.client.TerminalView;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;

/** Storage and Crafting Terminals as a Nexus page, vaults for Sorted, panes side by side, and what enchantments do. Needs brassterminal, create, sorted and emi. */
final class Terminals {
    static BlockPos home, term, vault, chest;

    static Object f(String name) { return client(() -> { try { var x = NexusScreen.class.getDeclaredField(name); x.setAccessible(true); return x.get(nexus()); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
    static String panes() { return String.valueOf(f("shown")); }
    static List<?> offered() { return client(() -> { try { var m = NexusScreen.class.getDeclaredMethod("panes"); m.setAccessible(true); return (List<?>) m.invoke(nexus()); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
    static void rail(int n, int button) { double[] p = client(() -> new double[]{nexus().getGuiLeft(), nexus().getGuiTop() + 23 + n * 24 + 11}); click(p[0] + (int) f("railX") + 11, p[1], button); settle(); }

    static void use(BlockPos at) {
        srv(p -> p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        until(() -> mc.screen instanceof AbstractContainerScreen<?>, 5000);
        sleep(900);
    }
    static void block(ServerPlayer p, BlockPos at, String id) { p.level().setBlockAndUpdate(at, BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState()); }
    static TreeMap<String, Integer> stored(ServerPlayer p) {
        var m = new TreeMap<String, Integer>();
        for (BlockPos b : List.of(vault, chest)) {
            var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, b, null);
            if (h != null) for (int i = 0; i < h.getSlots(); i++) add(m, h.getStackInSlot(i), true);
        }
        return m;
    }
    static int stored(String id) { return server(p -> stored(p).getOrDefault("minecraft:" + id, 0)); }
    static int has(net.minecraft.world.item.Item i) { return server(p -> p.getInventory().countItem(i) + (p.containerMenu.getCarried().is(i) ? p.containerMenu.getCarried().getCount() : 0)); }
    static TreeMap<String, Integer> all(ServerPlayer p) {
        var m = stored(p);
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) add(m, p.getInventory().getItem(i), true);
        add(m, p.containerMenu.getCarried(), true);
        if (p.containerMenu instanceof NexusMenu n) { var l = n.slotsOf(NexusMenu.G_TERMINAL_CRAFT); for (int i = 1; i < l.size(); i++) add(m, l.get(i).getItem(), true); }
        for (ItemEntity e : p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(20))) add(m, e.getItem(), true);
        return m;
    }

    /** Presses the cell of the terminal page that shows this item. */
    static boolean cell(String item, int button) {
        double[] p = client(() -> {
            try {
                var page = nexus().currentPage();
                var v = page.getClass().getDeclaredField("view"); v.setAccessible(true);
                var list = ((TerminalView) v.get(page)).list();
                for (int i = 0; i < list.size(); i++)
                    if (BuiltInRegistries.ITEM.getKey(list.get(i).stack().getItem()).getPath().equals(item))
                        return new double[]{(int) page.getClass().getMethod("left").invoke(page) + i % 9 * 18 + 9, (int) page.getClass().getMethod("top").invoke(page) + 19 + i / 9 * 18 + 9};
                return null;
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
        if (p == null) { check(item + " is in the terminal's list", false); return false; }
        hover(p[0], p[1]);
        if (button >= 0) { click(p[0], p[1], button); sleep(700); }
        return true;
    }
    /** The middle of this item's cell in the terminal's list, or of the last cell on the page, which is empty. */
    static double[] place(String item) {
        return client(() -> {
            try {
                var page = nexus().currentPage();
                var v = page.getClass().getDeclaredField("view"); v.setAccessible(true);
                var list = ((TerminalView) v.get(page)).list();
                int i = 26;
                if (item != null) for (int k = 0; k < list.size(); k++) if (BuiltInRegistries.ITEM.getKey(list.get(k).stack().getItem()).getPath().equals(item)) i = k;
                return new double[]{(int) page.getClass().getMethod("left").invoke(page) + i % 9 * 18 + 9, (int) page.getClass().getMethod("top").invoke(page) + 19 + i / 9 * 18 + 9};
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
    }
    static void drag(double[] a, double[] b) {
        hover(a[0], a[1]);
        sleep(300);
        run(() -> mc.screen.mouseClicked(a[0], a[1], 0));
        hover(b[0], b[1]);
        sleep(150);
        run(() -> { mc.screen.mouseDragged(b[0], b[1], 0, b[0] - a[0], b[1] - a[1]); mc.screen.mouseReleased(b[0], b[1], 0); });
        sleep(800);
    }
    static List<String> listed() {
        return client(() -> { try {
            var page = nexus().currentPage();
            var v = page.getClass().getDeclaredField("view"); v.setAccessible(true);
            return ((TerminalView) v.get(page)).list().stream().map(e -> e.count() + " " + BuiltInRegistries.ITEM.getKey(e.stack().getItem()).getPath()).toList();
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
    }
    static boolean count(String item, int n) { return until(() -> { TerminalMenu m = TerminalMenu.shownHere; return m != null && m.entries.stream().filter(e -> BuiltInRegistries.ITEM.getKey(e.stack().getItem()).getPath().equals(item)).mapToLong(e -> e.count()).sum() == n; }, 3000); }
    static void same(String what, TreeMap<String, Integer> before) { var now = server(Terminals::all); check(what + ": nothing lost or doubled", now.equals(before)); if (!now.equals(before)) log(before + " / " + now); }
    static void bulk(int n) { double[] p = client(() -> new double[]{nexus().getGuiLeft(), nexus().getGuiTop()}); click(p[0] + (int) f("mainX") + 6 + n * 18 + 8, p[1] + 23 + (int) f("pageH") + 7, 0); sleep(900); }

    static void setup(String terminal) {
        close();
        srv(p -> {
            p.closeContainer();
            for (BlockPos b : BlockPos.betweenClosed(home.offset(-5, 0, -5), home.offset(5, 3, 5))) p.level().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
            p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(20)).forEach(e -> e.discard());
            p.getInventory().clearContent();
            block(p, term, terminal);
            block(p, vault, "create:item_vault");
            block(p, chest, "minecraft:chest");
        });
        sleep(800);
        srv(p -> {
            var v = p.level().getCapability(Capabilities.ItemHandler.BLOCK, vault, null);
            int i = 0;
            for (ItemStack s : new ItemStack[]{new ItemStack(Items.OAK_PLANKS, 64), new ItemStack(Items.OAK_PLANKS, 40), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.IRON_INGOT, 30), new ItemStack(Items.APPLE, 5)}) v.insertItem(i++ * 2, s, false);
            var c = p.level().getCapability(Capabilities.ItemHandler.BLOCK, chest, null);
            c.insertItem(3, new ItemStack(Items.DIRT, 20), false);
            c.insertItem(7, new ItemStack(Items.DIRT, 20), false);
            c.insertItem(9, new ItemStack(Items.STICK, 10), false);
        });
    }

    static void main() {
        create();
        srv(p -> { p.setInvulnerable(true); home = p.blockPosition(); term = home.offset(0, 0, 2); vault = home.offset(1, 0, 2); chest = home.offset(-1, 0, 2); });
        String part = System.getProperty("nexustest.part", "");
        if (part.isEmpty() || part.equals("panes")) panes_();
        if (part.isEmpty() || part.equals("terminal")) { storage(); crafting(); own(); }
        if (part.isEmpty() || part.equals("vault")) nearby();
        if (part.isEmpty() || part.equals("text")) descriptions();
        if (part.equals("modded")) { descriptions(); modded(); }
        close();
    }

    static void storage() {
        setup("brassterminal:storage_terminal");
        use(term);
        check("Storage Terminal opens in Nexus: " + mc.screen, nexus() != null && nexus().currentPage().id.equals(NexusMenu.G_TERMINAL));
        if (nexus() == null) return;
        var before = server(Terminals::all);
        check("it lists what is stored", count("oak_planks", 104) && count("dirt", 40));
        log("list " + listed());
        check("it offers no crafting: " + offered(), !offered().toString().contains("CRAFT") && start(NexusMenu.G_TERMINAL_CRAFT) < 0);
        shot("t1_storage");
        cell("oak_planks", 0);
        check("a click takes a stack", has(Items.OAK_PLANKS) == 64 && stored("oak_planks") == 40);
        clickSlot(NexusMenu.MAIN + 2, 0);
        check("it can be put into the inventory", sat(NexusMenu.MAIN + 2).getCount() == 64);
        quick(NexusMenu.MAIN + 2);
        check("shift-click stores it", stored("oak_planks") == 104 && has(Items.OAK_PLANKS) == 0 && count("oak_planks", 104));
        cell("iron_ingot", 1);
        check("right-click takes half", has(Items.IRON_INGOT) == 15);
        cell("dirt", 1);
        check("right-click with an item stores one", has(Items.IRON_INGOT) == 14);
        cell("dirt", 0);
        check("a click with an item stores it all", has(Items.IRON_INGOT) == 0 && stored("iron_ingot") == 30);
        same("clicks", before);
        // locked slots and the bulk buttons
        srv(p -> { p.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 10)); p.getInventory().setItem(10, new ItemStack(Items.COBBLESTONE, 11)); p.getInventory().setItem(11, new ItemStack(Items.DIAMOND, 3)); p.getInventory().setItem(0, new ItemStack(Items.OAK_PLANKS, 1)); });
        sleep(400);
        act("lock", "", 9);
        before = server(Terminals::all);
        bulk(1);
        check("store matching: only what is there already, nothing locked, no hotbar", stored("cobblestone") == 75 && has(Items.COBBLESTONE) == 10 && has(Items.DIAMOND) == 3 && has(Items.OAK_PLANKS) == 1);
        bulk(0);
        check("store everything", stored("diamond") == 3 && has(Items.COBBLESTONE) == 10);
        bulk(2);
        check("restock tops up the hotbar", has(Items.OAK_PLANKS) == 64);
        bulk(3);
        check("tidy joins split stacks", server(p -> { var c = p.level().getCapability(Capabilities.ItemHandler.BLOCK, chest, null); for (int i = 0; i < c.getSlots(); i++) if (c.getStackInSlot(i).is(Items.DIRT)) return c.getStackInSlot(i).getCount(); return 0; }) == 40);
        same("buttons", before);
        act("lock", "", 9);
        // search, shared with EMI
        for (String[] q : new String[][]{{"@minecraft", "oak_planks", "true"}, {"#planks", "oak_planks", "true"}, {"#planks", "dirt", "false"}, {"-plank", "oak_planks", "false"}, {"plank | dirt", "dirt", "true"}, {"/^oak/", "oak_planks", "true"}, {"/^oak/", "stick", "false"}}) {
            run(() -> dev.emi.emi.api.EmiApi.setSearchText(q[0]));
            sleep(500);
            check("EMI search " + q[0] + " -> " + q[1] + " " + q[2] + " " + listed(), String.join(",", listed()).contains(q[1]) == Boolean.parseBoolean(q[2]));
        }
        run(() -> dev.emi.emi.api.EmiApi.setSearchText("plank")); sleep(500);
        shot("t2_search");
        run(() -> TerminalView.query("dirt")); sleep(400);
        check("typing in the terminal fills EMI's box", client(() -> dev.emi.emi.api.EmiApi.getSearchText()).equals("dirt"));
        run(() -> TerminalView.query("")); sleep(300);
        cell("cobblestone", -1); shot("t3_tooltip");
        close();
        check("let go when closed", server(p -> p.containerMenu == p.inventoryMenu));
    }

    static void crafting() {
        setup("brassterminal:crafting_terminal");
        use(term);
        check("Crafting Terminal opens in Nexus with its grid: " + (nexus() == null ? mc.screen : panes()), nexus() != null && nexus().currentPage().id.equals(NexusMenu.G_TERMINAL) && panes().contains("CRAFT"));
        if (nexus() == null) return;
        sleep(1500);
        shot("t4_crafting");
        run(() -> TerminalMenu.shownHere.sendFill(ResourceLocation.parse("minecraft:crafting_table"), false)); sleep(900);
        int c = start(NexusMenu.G_TERMINAL_CRAFT);
        check("a recipe is laid out from storage: " + sat(c) + stored("oak_planks"), sat(c).is(Items.CRAFTING_TABLE) && stored("oak_planks") == 100);
        check("the client sees it", at(c).is(Items.CRAFTING_TABLE) && at(c + 1).is(Items.OAK_PLANKS));
        clickSlot(c, 0); sleep(500);
        check("crafting takes from storage again", has(Items.CRAFTING_TABLE) == 1 && stored("oak_planks") == 96 && sat(c).is(Items.CRAFTING_TABLE));
        double[] free = place(null);
        click(free[0], free[1], 0); sleep(700);
        check("the crafted item goes from the cursor into an empty cell", stored("crafting_table") == 1 && has(Items.CRAFTING_TABLE) == 0 && client(() -> menu().getCarried().isEmpty()));
        clickSlot(c, 0); sleep(500);
        click(free[0], free[1], 1); sleep(700);
        check("the right button does too", stored("crafting_table") == 2 && has(Items.CRAFTING_TABLE) == 0);
        double[] res = client(() -> new double[]{nexus().getGuiLeft() + menu().slots.get(c).x + 8, nexus().getGuiTop() + menu().slots.get(c).y + 8});
        drag(res, free);
        check("dragged from the result and let go: " + stored("crafting_table"), stored("crafting_table") == 3 && has(Items.CRAFTING_TABLE) == 0);
        clickSlot(c, 0); sleep(500);
        clickSlot(NexusMenu.MAIN, 0); settle();
        check("it can still be kept", sat(NexusMenu.MAIN).is(Items.CRAFTING_TABLE));
        clickSlot(NexusMenu.MAIN + 5, 0); drag(client(() -> new double[]{nexus().getGuiLeft() + menu().slots.get(NexusMenu.MAIN).x + 8, nexus().getGuiTop() + menu().slots.get(NexusMenu.MAIN).y + 8}), place("dirt"));
        check("dragged from the inventory onto another item: nothing comes out", stored("crafting_table") == 4 && has(Items.CRAFTING_TABLE) == 0 && has(Items.DIRT) == 0);
        srv(p -> { var v = p.level().getCapability(Capabilities.ItemHandler.BLOCK, vault, null); var k = p.level().getCapability(Capabilities.ItemHandler.BLOCK, chest, null);
            for (var h : List.of(v, k)) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).is(Items.CRAFTING_TABLE)) h.extractItem(i, 64, false);
            p.level().getCapability(Capabilities.ItemHandler.BLOCK, vault, null).insertItem(1, new ItemStack(Items.OAK_PLANKS, 12), false); });
        sleep(1500);
        log("planks before the chests " + stored("oak_planks") + " " + listed());
        run(() -> TerminalMenu.shownHere.sendFill(ResourceLocation.parse("minecraft:chest"), true)); sleep(900);
        check("as many as possible: " + sat(c + 1) + " left " + stored("oak_planks"), sat(c).is(Items.CHEST) && sat(c + 1).getCount() == 12 && stored("oak_planks") == 4);
        quick(c + 1);
        check("shift-click on the grid stores it: " + stored("oak_planks"), stored("oak_planks") == 16);
        double[] b = client(() -> new double[]{nexus().getGuiLeft() + 50, nexus().getGuiTop() + 23 + 8 + 57 + 7});
        click(b[0], b[1], 0); sleep(700);
        check("the grid is cleared into storage: " + stored("oak_planks"), stored("oak_planks") == 100);
        // the book, and EMI's list, know the network
        shot("t5_book");
        check("the book offers what the storage can make", client(() -> { try { var x = NexusScreen.class.getDeclaredField("book"); x.setAccessible(true); var k = x.get(nexus()); var y = k.getClass().getDeclaredField("shown"); y.setAccessible(true); return !((List<?>) y.get(k)).isEmpty(); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }));
        // EMI's own "+"
        run(() -> { try {
            var r = dev.emi.emi.api.EmiApi.getRecipeManager().getRecipe(ResourceLocation.parse("minecraft:stick"));
            log("EMI fill " + dev.emi.emi.registry.EmiRecipeFiller.performFill(r, nexus(), dev.emi.emi.api.recipe.handler.EmiCraftContext.Type.FILL_BUTTON, dev.emi.emi.api.recipe.handler.EmiCraftContext.Destination.NONE, 1));
        } catch (RuntimeException e) { log("EMI fill failed " + e); } });
        sleep(900);
        check("EMI's plus fills from storage: " + sat(c), sat(c).is(Items.STICK));
        quick(c); sleep(600);
        check("shift-click on the result makes what lies in the grid, no more: " + has(Items.STICK), has(Items.STICK) == 4 && sat(c).isEmpty());
        check("same on both sides: " + desync(), desync().isEmpty());
        close();
        use(term);
        check("opened again it is as it was left", nexus() != null && count("cobblestone", 64));
        // broken while open
        srv(p -> p.level().setBlockAndUpdate(term, Blocks.AIR.defaultBlockState()));
        check("closes when the terminal is gone", until(() -> nexus() == null || menu() == null || menu().terminal < 0, 4000));
        close();
    }

    static void own() {
        setup("brassterminal:crafting_terminal");
        use(term);
        if (nexus() == null) return;
        double[] p = client(() -> new double[]{nexus().getGuiLeft(), nexus().getGuiTop()});
        click(p[0] + (int) f("railX") + 11, p[1] + (int) f("invY") + 54 + 14 - 11, 0);
        check("its own screen from the button: " + mc.screen, until(() -> mc.screen instanceof AbstractContainerScreen<?> s && s.getMenu() instanceof TerminalMenu, 4000));
        sleep(900);
        shot("t6_own");
        close();
        run(() -> ClientConfig.set(ClientConfig.TERMINALS, false));
        setup("brassterminal:storage_terminal");
        use(term);
        check("switched off, the terminal's own screen opens: " + mc.screen, client(() -> mc.screen instanceof AbstractContainerScreen<?> s && s.getMenu() instanceof TerminalMenu));
        shot("t7_own_storage");
        close();
        run(() -> ClientConfig.set(ClientConfig.TERMINALS, true));
    }

    static void nearby() {
        setup("minecraft:air");
        srv(p -> { p.getInventory().setItem(12, new ItemStack(Items.COBBLESTONE, 20)); p.getInventory().setItem(13, new ItemStack(Items.DIRT, 5)); p.getInventory().setItem(14, new ItemStack(Items.DIAMOND, 2)); });
        sleep(400);
        open(); tab("equipment");
        sorted("quick_stack");
        sleep(3000);
        check("Sorted's button reaches the vault: " + stored("cobblestone"), stored("cobblestone") == 84);
        check("and still the chest: " + stored("dirt"), stored("dirt") == 45);
        check("other items stay", has(Items.DIAMOND) == 2);
        String key = client(() -> { var c = com.sorted.cache.ContainerCacheManager.getActive(); for (var s : c.allWorldContainers()) if (s.pos().equals(vault)) return s.type + " " + (s.items == null ? -1 : s.items.size()); return "none"; });
        check("Sorted's item search knows the vault: " + key, key.startsWith("MODDED"));
        close();
    }

    /** Every mod's storage, one block of each kind: does "store nearby" reach it? */
    static void modded() {
        setup("minecraft:air");
        srv(p -> { for (BlockPos b : List.of(vault, chest)) p.level().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState()); });
        java.util.Set<String> kinds = new java.util.HashSet<>();
        log("menus " + BuiltInRegistries.MENU.keySet().stream().filter(x -> x.getNamespace().equals("framedblocks")).toList());
        for (var b : BuiltInRegistries.BLOCK) {
            var id = BuiltInRegistries.BLOCK.getKey(b);
            if (!(b instanceof net.minecraft.world.level.block.EntityBlock) || !System.getProperty("nexustest.sync", "").isEmpty() && !System.getProperty("nexustest.sync").contains(id.getNamespace())) continue;
            String kind;
            try { kind = server(p -> {
                p.level().setBlockAndUpdate(term, b.defaultBlockState());
                var be = p.level().getBlockEntity(term);
                var h = be == null ? null : p.level().getCapability(Capabilities.ItemHandler.BLOCK, term, null);
                if (h == null || h.getSlots() < 9) return null;
                String k = id.getNamespace() + " " + be.getClass().getSimpleName();
                return kinds.contains(k) || !h.insertItem(0, new ItemStack(Items.COBBLESTONE), false).isEmpty() ? null : k + " " + h.getSlots();
            }); } catch (RuntimeException e) { continue; }
            if (kind == null) continue;
            kinds.add(kind.substring(0, kind.lastIndexOf(' ')));
            sleep(250);
            srv(p -> { p.closeContainer(); p.getInventory().clearContent(); p.getInventory().setItem(20, new ItemStack(Items.COBBLESTONE, 5)); });
            sleep(300);
            run(() -> { if (mc.screen != null) mc.screen.onClose(); com.sorted.client.SortedClient.startNearbyQuickStack(0); });
            sleep(300);
            until(() -> !com.sorted.client.SortedClient.isNearbyTransferRunning(), 5000);
            sleep(500);
            int n = server(p -> { var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, term, null); int c = 0; if (h != null) for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).is(Items.COBBLESTONE)) c += h.getStackInSlot(i).getCount(); return c; });
            String menu = "";
            if (n < 6) {
                srv(p -> { p.closeContainer(); p.gameMode.useItemOn(p, p.level(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(term), Direction.UP, term, false)); });
                sleep(500);
                menu = " menu " + server(p -> p.containerMenu.getClass().getName()) + " screen " + client(() -> mc.screen == null ? "none" : mc.screen.getClass().getName());
                close();
            }
            log((n >= 6 ? "reached " : "NOT reached ") + id + " " + kind + menu);
        }
        srv(p -> p.level().setBlockAndUpdate(term, Blocks.AIR.defaultBlockState()));
    }

    static void panes_() {
        run(() -> { ClientConfig.set(ClientConfig.LANDING, List.of("model")); ClientConfig.set(ClientConfig.PANES, 3); });
        open();
        check("opens with the character: " + panes(), panes().equals("[MODEL]"));
        shot("p1_landing");
        rail(2, 0);
        check("a click switches: " + panes(), panes().equals("[CRAFT]"));
        rail(0, 1);
        check("a right-click adds: " + panes(), panes().equals("[CRAFT, MODEL]"));
        shot("p2_two");
        rail(1, 1);
        shot("p3_three");
        log("three panes " + panes() + " window " + client(() -> nexus().width) + " wide " + f("wide"));
        check("slots of all panes are on the screen", client(() -> menu().slots.stream().allMatch(s -> s.x < -1000 || nexus().getGuiLeft() + s.x >= 0 && nexus().getGuiLeft() + s.x + 16 <= nexus().width)));
        rail(2, 1);
        check("a right-click closes: " + panes(), !panes().contains("CRAFT"));
        close();
        open();
        check("the next opening is the landing again: " + panes(), panes().equals("[MODEL]"));
        close();
        run(() -> ClientConfig.set(ClientConfig.LANDING, List.of("craft", "model")));
        open();
        check("the landing can be chosen: " + panes(), panes().equals("[CRAFT, MODEL]"));
        close();
        run(() -> ClientConfig.set(ClientConfig.LANDING, List.of("model")));
    }

    static void descriptions() {
        List<String> none = new ArrayList<>();
        run(() -> {
            for (var e : BuiltInRegistries.MOB_EFFECT) if (Descriptions.of(e.getDescriptionId()) == null) none.add(e.getDescriptionId());
            for (var h : mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT))
                if (!(h.description().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t)) none.add("literal " + h.description().getString());
                else if (Descriptions.of(t.getKey()) == null) none.add(t.getKey());
        });
        log("effects " + BuiltInRegistries.MOB_EFFECT.size() + ", enchantments " + client(() -> mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).size()));
        check("every enchantment and effect is explained; missing " + none, none.isEmpty());
        List<String> unnamed = client(() -> { List<String> l = new ArrayList<>(); for (var e : BuiltInRegistries.MOB_EFFECT) if (!net.minecraft.client.resources.language.I18n.exists(e.getDescriptionId())) l.add(e.getDescriptionId());
            for (var h : mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)) if (h.description().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t && !net.minecraft.client.resources.language.I18n.exists(t.getKey())) l.add(t.getKey()); return l; });
        check("every enchantment and effect has a name; missing " + unnamed, unnamed.isEmpty());
        srv(p -> {
            p.getInventory().clearContent();
            var r = p.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            ItemStack s = new ItemStack(Items.DIAMOND_SWORD);
            for (var k : List.of(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, net.minecraft.world.item.enchantment.Enchantments.LOOTING, net.minecraft.world.item.enchantment.Enchantments.MENDING)) s.enchant(r.getHolderOrThrow(k), 1);
            p.getInventory().setItem(9, s);
            p.getInventory().setItem(10, net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.TURTLE_MASTER));
        });
        sleep(400);
        open();
        for (int i : new int[]{9, 10}) {
            double[] q = client(() -> { var s = menu().slots.get(NexusMenu.MAIN + i - 9); return new double[]{nexus().getGuiLeft() + s.x + 8, nexus().getGuiTop() + s.y + 8}; });
            hover(q[0], q[1]);
            shot("d" + i + "_plain");
            var tip = client(() -> net.minecraft.client.gui.screens.Screen.getTooltipFromItem(mc, menu().slots.get(NexusMenu.MAIN + i - 9).getItem()).stream().map(x -> x.getString()).toList());
            log("tooltip " + tip);
            check("the tooltip says that Shift explains", String.join("|", tip).contains("What it does"));
            var held = client(() -> {
                ItemStack it = menu().slots.get(NexusMenu.MAIN + i - 9).getItem();
                List<net.minecraft.network.chat.Component> l = it.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, net.minecraft.world.item.TooltipFlag.NORMAL);
                l.removeIf(x -> x.getString().contains("What it does"));
                Descriptions.explain(l, 1, true);
                return l.stream().map(x -> x.getString()).toList();
            });
            log("with Shift " + held);
            check("with Shift each line is explained", held.size() >= tip.size() - 1 + (i == 9 ? 3 : 2) && !String.join("", held).contains("%%"));
        }
        close();
    }
}
