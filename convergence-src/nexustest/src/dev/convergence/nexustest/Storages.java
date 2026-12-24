package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.ClientConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.function.Function;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** Chests and other storage as a Nexus page. */
final class Storages {
    /** Where the player stands, the storage, and a second one for some tests. */
    static BlockPos home, at, at2;
    static Entity cart;
    static boolean ender;

    // ---- the world ----

    /** What the storage really holds: a container for most, an item handler for the others. */
    static Container box(ServerPlayer p, BlockPos pos) {
        if (pos.equals(at) && cart != null) return (Container) cart;
        if (pos.equals(at) && ender) return p.getEnderChestInventory();
        var s = p.level().getBlockState(pos);
        if (s.getBlock() instanceof ChestBlock c) return ChestBlock.getContainer(c, s, p.level(), pos, true); // both halves
        return p.level().getBlockEntity(pos) instanceof Container c ? c : null;
    }
    static IItemHandlerModifiable handler(ServerPlayer p, BlockPos pos) {
        return p.level().getCapability(Capabilities.ItemHandler.BLOCK, pos, null) instanceof IItemHandlerModifiable h ? h : null;
    }
    static List<ItemStack> real(ServerPlayer p, BlockPos pos) {
        List<ItemStack> l = new ArrayList<>();
        Container c = box(p, pos);
        if (c != null) { for (int i = 0; i < c.getContainerSize(); i++) l.add(c.getItem(i).copy()); return l; }
        var h = handler(p, pos);
        if (h != null) for (int i = 0; i < h.getSlots(); i++) l.add(h.getStackInSlot(i).copy());
        return l;
    }
    static void put(ServerPlayer p, BlockPos pos, int i, ItemStack s) {
        Container c = box(p, pos);
        if (c != null) { c.setItem(i, s); c.setChanged(); } else handler(p, pos).setStackInSlot(i, s);
    }
    static void wipe(ServerPlayer p, BlockPos pos) { for (int i = real(p, pos).size() - 1; i >= 0; i--) put(p, pos, i, ItemStack.EMPTY); }

    static String text(ItemStack s) { return s.isEmpty() ? "-" : s.getCount() + " " + BuiltInRegistries.ITEM.getKey(s.getItem()); }
    static List<String> texts(List<ItemStack> l) { return l.stream().map(Storages::text).toList(); }
    static List<String> held(BlockPos pos) { return server(p -> texts(real(p, pos))); }
    static String held(int i) { List<String> l = held(at); return i < l.size() ? l.get(i) : "none"; }

    /** Every item there is: carried, on the cursor, lying around and in the storages. */
    static TreeMap<String, Integer> total(ServerPlayer p) {
        var m = new TreeMap<String, Integer>();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) add(m, p.getInventory().getItem(i), true);
        add(m, p.containerMenu.getCarried(), true);
        for (ItemEntity e : lying(p)) add(m, e.getItem(), true);
        for (BlockPos pos : List.of(at, at2)) for (ItemStack s : real(p, pos)) add(m, s, true);
        return m;
    }
    static List<ItemEntity> lying(ServerPlayer p) { return p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(32), Entity::isAlive); }
    static void same(String what, TreeMap<String, Integer> before) {
        var now = server(Storages::total);
        check(what + " nothing lost or doubled", before.equals(now));
        if (!before.equals(now)) log(before + " / " + now);
    }

    /** Asks the server until it says yes. */
    static boolean soon(Function<ServerPlayer, Boolean> f, int ms) {
        long end = System.currentTimeMillis() + ms;
        do { if (server(f)) return true; sleep(50); } while (System.currentTimeMillis() < end);
        return false;
    }

    static void clean() {
        close();
        srv(p -> {
            p.closeContainer();
            p.setShiftKeyDown(false);
            wipe(p, at);
            wipe(p, at2);
            if (cart != null) cart.discard();
            cart = null;
            ender = false;
            p.getEnderChestInventory().clearContent();
            for (BlockPos b : List.of(at, at.east(), at2)) p.level().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
            lying(p).forEach(Entity::discard);
            p.getInventory().clearContent();
            p.setHealth(p.getMaxHealth());
            p.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        });
        sleep(150);
    }

    /** Puts a storage down with known items in it. "double" and "cart" stand for the two that are not a plain block. */
    static boolean place(String id) {
        return server(p -> {
            var l = p.serverLevel();
            if (id.equals("double")) {
                var s = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
                l.setBlockAndUpdate(at, s.setValue(ChestBlock.TYPE, ChestType.LEFT));
                l.setBlockAndUpdate(at.east(), s.setValue(ChestBlock.TYPE, ChestType.RIGHT));
            } else if (id.equals("cart")) {
                cart = EntityType.CHEST_MINECART.create(l);
                cart.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
                l.addFreshEntity(cart);
            } else {
                Block b = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElse(null);
                if (b == null) return false;
                l.setBlockAndUpdate(at, b.defaultBlockState());
                ender = b == Blocks.ENDER_CHEST;
            }
            int n = real(p, at).size();
            if (n < 5) return false;
            put(p, at, 0, new ItemStack(Items.APPLE, 7));
            put(p, at, 1, new ItemStack(Items.DIRT, 64));
            put(p, at, n - 1, new ItemStack(Items.DIAMOND, 3));
            return true;
        });
    }

    // ---- opening and looking ----

    /** The right-click of a player, on the server. */
    static void use(ServerPlayer p, BlockPos pos) {
        if (pos.equals(at) && cart != null) { p.interactOn(cart, InteractionHand.MAIN_HAND); return; }
        p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }
    /** On the client thread: a storage is open in Nexus. */
    static boolean stored() { return nexus() != null && menu() != null && menu().store >= 0 && menu().group(NexusMenu.G_STORE) != null; }
    static boolean onPage() { return stored() && nexus().currentPage().id.equals(NexusMenu.G_STORE); }
    static List<String> shown() { return client(() -> stored() ? texts(menu().slotsOf(NexusMenu.G_STORE).stream().map(s -> s.getItem()).toList()) : List.of()); }
    static boolean shows(BlockPos pos) {
        List<String> want = held(pos);
        return until(() -> stored() && texts(menu().slotsOf(NexusMenu.G_STORE).stream().map(s -> s.getItem()).toList()).equals(want), 2500);
    }
    static boolean openIt() {
        srv(p -> use(p, at));
        boolean ok = until(Storages::stored, 4000);
        settle();
        return ok;
    }
    static String screen() { return Mounts.shown(); }
    static boolean letGo(int ms) { return soon(p -> p.containerMenu == p.inventoryMenu, ms); }
    /** The page went away by itself, on both sides; Nexus may stay open without it. */
    static boolean gone() { return until(() -> !stored(), 4000) && soon(p -> !(p.containerMenu instanceof NexusMenu m) || m.store < 0, 2000); }
    /** Places a chest and opens it, for the special cases. */
    static boolean ready(String what, String id) {
        clean();
        boolean ok = place(id) && openIt();
        if (!ok) check(what + ": " + id + " opens in Nexus, got " + screen(), false);
        return ok;
    }
    static void pickUp(int i) { run(() -> raw(i, 0, ClickType.PICKUP)); settle(); }
    /** The button at the side, where Mounts finds it too. */
    static void originalButton() {
        double[] b = client(() -> { try {
            var f = nexus().getClass().getDeclaredField("invY");
            f.setAccessible(true);
            return new double[]{nexus().getGuiLeft() + 288 + 11, nexus().getGuiTop() + f.getInt(nexus()) + 54 + 14 - 11.0};
        } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        click(b[0], b[1], 0);
    }

    // ---- each kind ----

    static void step(String name, Runnable r) {
        try { r.run(); } catch (RuntimeException x) { check(name + " stopped: " + x, false); x.printStackTrace(); }
    }

    static void kind(String n, String id, int slots) {
        String mod = id.contains(":") ? id.substring(0, id.indexOf(':')) : "minecraft";
        if (!ModList.get().isLoaded(mod)) { log("skipped " + n + ", no " + mod); return; }
        step(n, () -> one(n, id, slots));
    }

    static void one(String n, String id, int slots) {
        clean();
        if (!place(id)) { check(n + " exists", false); return; }
        var before = server(Storages::total);
        if (!openIt()) { check(n + " opens in Nexus, got " + screen(), false); return; }
        check(n + " opens on its page", client(Storages::onPage));
        int size = client(() -> menu().group(NexusMenu.G_STORE).size());
        check(n + " has " + slots + " slots: " + size, size == slots && held(at).size() == slots);
        check(n + " same menu number on both sides", client(() -> menu().store).equals(server(p -> smenu(p).store)));
        check(n + " shows what is in it", shows(at));
        int s = start(NexusMenu.G_STORE);
        // shift-click there and back
        quick(s);
        check(n + " gives the apples: " + text(sat(NexusMenu.MAIN)), text(sat(NexusMenu.MAIN)).equals("7 minecraft:apple") && held(0).equals("-"));
        quick(NexusMenu.MAIN);
        check(n + " takes the apples back: " + held(0), held(0).equals("7 minecraft:apple") && sat(NexusMenu.MAIN).isEmpty());
        // by hand, inside the storage
        clickSlot(s + 1, 0);
        clickSlot(s + 2, 0);
        settle();
        check(n + " moves dirt by hand: " + held(2), held(2).equals("64 minecraft:dirt") && held(1).equals("-"));
        String d = desync();
        check(n + " same items on both sides " + d, d.isEmpty());
        same(n, before);
        hover(5, 5);
        shot("store_" + n);

        List<String> last = shown();
        close();
        check(n + " is let go", letGo(2000));
        check(n + " holds what was shown", held(at).equals(last));
        if (!held(at).equals(last)) log(held(at) + " / " + last);
        same(n + " closed:", before);
        if (!openIt()) { check(n + " opens again, got " + screen(), false); return; }
        check(n + " shows the same when opened again", shown().equals(last));

        // its own screen, from the button at the side
        originalButton();
        boolean own = until(() -> nexus() == null && mc.screen instanceof AbstractContainerScreen<?>, 3000);
        check(n + " own screen from the button: " + screen(), own && !screen().equals("InventoryScreen"));
        if (own) check(n + " own screen shows the same", until(() -> texts(mc.player.containerMenu.slots.stream().filter(x -> !(x.container instanceof Inventory)).map(x -> x.getItem()).toList()).equals(last), 2000));
        close();
        check(n + " own screen is let go", letGo(2000));
        same(n + " at the end:", before);
    }

    // ---- special cases ----

    /** Stays open as long as the page is there; the game looks for players with an open chest again and again. */
    static void lid(String n, String id, int ms, Function<ServerPlayer, Boolean> isOpen) {
        clean();
        if (!place(id)) { check(n + " exists", false); return; }
        check(n + ": shut before", !server(isOpen));
        if (!openIt()) { check(n + ": opens in Nexus, got " + screen(), false); return; }
        boolean all = true, seen = true;
        long begin = System.currentTimeMillis(), end = begin + ms;
        while (all && System.currentTimeMillis() < end) { all = server(isOpen); sleep(200); }
        check(n + ": open while the page is, " + (System.currentTimeMillis() - begin) + " ms", all && client(Storages::stored));
        if (id.equals("minecraft:chest")) seen = client(() -> mc.level.getBlockEntity(at) instanceof LidBlockEntity l && l.getOpenNess(1) > 0.5F);
        check(n + ": seen open by the client", seen);
        close();
        check(n + ": shut afterwards", soon(p -> !isOpen.apply(p), 3000));
    }

    static void nested() {
        if (!ready("box in a box", "minecraft:shulker_box")) return;
        srv(p -> p.getInventory().setItem(9, new ItemStack(Items.SHULKER_BOX)));
        settle();
        var before = server(Storages::total);
        List<String> was = held(at);
        int free = start(NexusMenu.G_STORE) + 4;
        clickSlot(NexusMenu.MAIN, 0);
        clickSlot(free, 0);
        settle();
        check("a shulker box takes no shulker box by hand", held(at).equals(was) && client(() -> menu().getCarried().is(Items.SHULKER_BOX)));
        clickSlot(NexusMenu.MAIN, 0);
        int i = find(Items.SHULKER_BOX);
        check("the shulker box is back in the inventory", i >= 0);
        if (i >= 0) quick(i);
        check("a shulker box takes no shulker box by shift-click", held(at).equals(was));
        String d = desync();
        check("box in a box: same items on both sides " + d, d.isEmpty());
        same("box in a box:", before);
    }

    static void broken() {
        if (!ready("breaking", "minecraft:chest")) return;
        pickUp(start(NexusMenu.G_STORE)); // apples on the cursor
        var before = server(Storages::total);
        before.merge("minecraft:chest", 1, Integer::sum); // the block itself drops
        srv(p -> p.serverLevel().destroyBlock(at, true));
        check("breaking the chest closes its page", gone());
        close();
        letGo(2000);
        same("breaking:", before);
    }

    static void away() {
        if (!ready("walking away", "minecraft:chest")) return;
        pickUp(start(NexusMenu.G_STORE));
        var before = server(Storages::total);
        srv(p -> p.teleportTo(p.getX() + 20, p.getY(), p.getZ()));
        check("walking 20 blocks away closes the page", gone());
        close();
        letGo(2000);
        check("the chest is shut after walking away", soon(p -> ChestBlockEntity.getOpenCount(p.level(), at) == 0, 3000));
        same("walking away:", before);
    }

    static void shared() {
        if (!ready("two menus", "minecraft:chest")) return;
        var before = server(Storages::total);
        srv(p -> { // a second menu, as another player has it
            var other = ((MenuProvider) p.level().getBlockEntity(at)).createMenu(99, p.getInventory(), p);
            other.clicked(0, 0, ClickType.PICKUP, p);
            other.clicked(5, 0, ClickType.PICKUP, p);
            other.removed(p);
        });
        check("a move in another menu is on the server", held(5).equals("7 minecraft:apple") && held(0).equals("-"));
        check("a move in another menu is seen", shows(at));
        same("two menus:", before);
        srv(p -> put(p, at, 3, new ItemStack(Items.EMERALD, 5)));
        check("an item put in by the server is seen", shows(at) && shown().get(3).equals("5 minecraft:emerald"));
        srv(p -> put(p, at, 3, ItemStack.EMPTY));
        check("an item taken out by the server is gone", shows(at) && shown().get(3).equals("-"));
    }

    static void tabs() {
        if (!ready("tabs", "minecraft:chest")) return;
        check("the other tabs are there", tab("equipment"));
        double[] o = client(() -> new double[]{nexus().getGuiLeft() + 10, nexus().getGuiTop() + 10});
        click(o[0], o[1], 0);
        settle();
        check("the storage is the first tab", client(Storages::onPage));
        close();
        letGo(2000);
        boolean ok = open();
        check("the inventory key opens Nexus without the storage", ok && client(() -> !stored() && menu().store == -1 && menu().group(NexusMenu.G_STORE) == null && !nexus().currentPage().id.equals(NexusMenu.G_STORE)));
        check("the server has no storage left either", server(p -> p.containerMenu instanceof NexusMenu m && m.store == -1 && m.group(NexusMenu.G_STORE) == null));
    }

    static void off() {
        clean();
        run(() -> ClientConfig.set(ClientConfig.STORAGE, false));
        try {
            place("minecraft:chest");
            srv(p -> use(p, at));
            until(() -> mc.screen != null, 3000);
            sleep(500); // time enough for Nexus to take over by mistake
            check("turned off: its own screen, " + screen(), screen().equals("ContainerScreen"));
            close();
        } finally {
            run(() -> ClientConfig.set(ClientConfig.STORAGE, true));
        }
        check("turned on again: Nexus", openIt());
    }

    static void inRow() {
        clean();
        place("minecraft:chest");
        srv(p -> {
            p.level().setBlockAndUpdate(at2, Blocks.BARREL.defaultBlockState());
            put(p, at2, 3, new ItemStack(Items.EMERALD, 9));
        });
        var before = server(Storages::total);
        if (!openIt()) { check("one after another: the first opens, got " + screen(), false); return; }
        srv(p -> use(p, at2));
        check("the second storage replaces the first", shows(at2) && client(Storages::onPage));
        settle();
        String d = client(Storages::stored) ? desync() : "no page";
        check("one after another: same items on both sides " + d, d.isEmpty());
        check("the first one is shut", soon(p -> ChestBlockEntity.getOpenCount(p.level(), at) == 0, 3000));
        same("one after another:", before);
        close();
        letGo(2000);
        srv(p -> { use(p, at); use(p, at2); }); // the client answers the first when the second is already open
        check("two at once: the last one is shown", shows(at2));
        close();
        check("two at once: both are let go", letGo(2000) && soon(p -> ChestBlockEntity.getOpenCount(p.level(), at) == 0 && !p.level().getBlockState(at2).getValue(BarrelBlock.OPEN), 3000));
        same("two at once:", before);
    }

    static void death() {
        if (!ready("dying", "minecraft:chest")) return;
        srv(p -> p.getInventory().setItem(10, new ItemStack(Items.GOLD_INGOT, 5)));
        settle();
        pickUp(start(NexusMenu.G_STORE) + 1); // dirt on the cursor
        var before = server(Storages::total);
        srv(ServerPlayer::kill);
        boolean dead = until(() -> mc.player.isDeadOrDying(), 3000);
        check("dying with the page open", dead);
        if (!dead) return;
        check("dying closes the page", soon(p -> !(p.containerMenu instanceof NexusMenu), 3000) && until(() -> nexus() == null, 3000));
        deadSame("dying:", before);
        run(() -> mc.player.respawn());
        check("alive again", until(() -> mc.player != null && mc.player.isAlive() && mc.screen == null, 8000));
        sleep(300);
        deadSame("alive again:", before);
        srv(p -> p.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5));
        sleep(300);
        check("the chest still opens after dying", openIt() && shows(at));
    }
    /** Mods may hand something out at a respawn, so only the items from before count. */
    static void deadSame(String what, TreeMap<String, Integer> before) {
        var now = server(Storages::total);
        now.keySet().retainAll(before.keySet());
        check(what + " nothing lost or doubled", before.equals(now));
        if (!before.equals(now)) log(before + " / " + now);
    }

    /** What Sorted believes a chest holds. */
    static String noted(BlockPos pos) {
        return client(() -> { try {
            var cache = Class.forName("com.sorted.cache.ContainerCacheManager").getMethod("getActive").invoke(null);
            var dim = Class.forName("com.sorted.client.CacheWorlds").getMethod("key", net.minecraft.world.level.Level.class).invoke(null, mc.level);
            var c = cache.getClass().getMethod("getWorldContainer", String.class, BlockPos.class).invoke(cache, dim, pos);
            if (c == null) return "nothing";
            StringBuilder b = new StringBuilder(c.getClass().getField("type").get(c) + " ");
            for (Object i : (Iterable<?>) c.getClass().getField("items").get(c)) if (i != null)
                b.append(i.getClass().getMethod("count").invoke(i)).append(' ').append(i.getClass().getMethod("id").invoke(i)).append(' ');
            return b.toString();
        } catch (Exception x) { return x.toString(); } });
    }

    static void search() {
        if (!ModList.get().isLoaded("sorted")) return;
        for (String id : List.of("minecraft:chest", "minecraft:barrel", "minecraft:shulker_box", "double", "farmersdelight:oak_cabinet")) {
            if (!ready("item search", id)) continue;
            quick(start(NexusMenu.G_STORE) + 1); // the dirt comes out
            close();
            letGo(2000);
            String n = noted(at);
            if (n.equals("nothing")) n = noted(at.east());
            check("item search knows the " + id + ": " + n, n.contains("apple") && n.contains("diamond") && !n.contains("dirt"));
        }
        for (var f : new java.io.File(mc.gameDirectory, "config").listFiles((d, s) -> s.startsWith("sorted"))) try {
            if (f.isFile()) check(f.getName() + " did not learn Nexus as a chest", !java.nio.file.Files.readString(f.toPath()).contains("nexus:nexus"));
        } catch (java.io.IOException x) { log(x.toString()); }
    }

    /** The server cannot show it as a page: its own screen comes after all. */
    static void refused() {
        clean();
        place("minecraft:chest");
        srv(p -> { p.containerMenu.setCarried(ItemStack.EMPTY); use(p, at); p.containerMenu.setCarried(new ItemStack(Items.STICK)); });
        check("refused: its own screen, " + screen(), until(() -> mc.screen instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen, 4000));
        srv(p -> p.containerMenu.setCarried(ItemStack.EMPTY));
        close();
        check("refused: let go", letGo(2000));
    }

    static void satchel() {
        if (!ModList.get().isLoaded("occultism")) { log("no occultism"); return; }
        clean();
        srv(p -> { p.getInventory().selected = 0; p.getInventory().setItem(0, item("occultism:satchel", 1)); p.getInventory().setItem(9, new ItemStack(Items.EMERALD, 11)); });
        run(() -> mc.player.getInventory().selected = 0);
        for (int turn = 0; turn < 2; turn++) {
            srv(p -> { p.setShiftKeyDown(false); p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND); });
            boolean ok = until(Storages::stored, 4000);
            settle();
            check("satchel opens in Nexus: " + screen(), ok);
            if (!ok) return;
            int s = start(NexusMenu.G_STORE);
            if (turn == 0) {
                check("satchel slots " + client(() -> menu().group(NexusMenu.G_STORE).size()), client(() -> menu().group(NexusMenu.G_STORE).size()) == 117);
                quick(NexusMenu.MAIN);
                settle();
            }
            check("satchel holds the emeralds, " + (turn == 0 ? "first" : "opened again") + ": " + text(sat(s)), text(sat(s)).equals("11 minecraft:emerald"));
            String d = desync();
            check("satchel same on both sides " + d, d.isEmpty());
            shot("store_satchel");
            if (turn == 1) { // the mod shuts its menu when the satchel leaves the hand
                clickSlot(find(item("occultism:satchel", 1).getItem()), 0);
                check("moving the satchel closes the page", letGo(3000));
            }
            close();
            letGo(2000);
        }
        // back into the hand: it is still there, once, with everything in it
        srv(p -> { for (int k = 1; k < 36; k++) if (p.getInventory().getItem(k).is(item("occultism:satchel", 1).getItem())) { p.getInventory().setItem(0, p.getInventory().removeItemNoUpdate(k)); } });
        check("one satchel left", server(p -> p.getInventory().countItem(item("occultism:satchel", 1).getItem())) == 1);
        srv(p -> { p.setShiftKeyDown(false); p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND); });
        check("the moved satchel opens", until(Storages::stored, 4000));
        settle();
        check("the moved satchel still holds the emeralds: " + text(sat(start(NexusMenu.G_STORE))), text(sat(start(NexusMenu.G_STORE))).equals("11 minecraft:emerald"));
        close();
        letGo(2000);
    }

    /** The checks of other mods' parts, without the long list of chests. */
    static void last() {
        step("item search", Storages::search);
        step("refused", Storages::refused);
        step("satchel", Storages::satchel);
        step("cleaning up", Storages::clean);
    }

    static void storages(boolean rest) {
        create();
        srv(p -> {
            home = p.blockPosition();
            at = home.offset(2, 0, 1);
            at2 = home.offset(-2, 0, 1);
            for (BlockPos b : BlockPos.betweenClosed(home.offset(-4, 0, -4), home.offset(4, 3, 4))) p.level().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
        });
        if (rest) {
            last();
            return;
        }
        kind("chest", "minecraft:chest", 27);
        kind("double_chest", "double", 54);
        kind("trapped_chest", "minecraft:trapped_chest", 27);
        kind("barrel", "minecraft:barrel", 27);
        kind("ender_chest", "minecraft:ender_chest", 27);
        kind("shulker_box", "minecraft:shulker_box", 27);
        kind("hopper", "minecraft:hopper", 5);
        kind("dispenser", "minecraft:dispenser", 9);
        kind("chest_minecart", "cart", 27);
        kind("cabinet", "farmersdelight:oak_cabinet", 27);
        kind("basket", "farmersdelight:wooden_basket", 27);
        kind("crate", "immersiveengineering:crate", 27);
        kind("framed_chest", "framedblocks:framed_chest", 27);

        step("chest lid", () -> lid("chest lid", "minecraft:chest", 6500, p -> ChestBlockEntity.getOpenCount(p.level(), at) > 0));
        step("barrel lid", () -> lid("barrel lid", "minecraft:barrel", 6500, p -> p.level().getBlockState(at).getValue(BarrelBlock.OPEN)));
        step("trapped chest", () -> lid("trapped chest signal", "minecraft:trapped_chest", 2000, p -> p.level().getBlockState(at).getSignal(p.level(), at, Direction.NORTH) > 0));
        step("box in a box", Storages::nested);
        step("breaking", Storages::broken);
        step("walking away", Storages::away);
        step("two menus", Storages::shared);
        step("tabs", Storages::tabs);
        step("turned off", Storages::off);
        step("one after another", Storages::inRow);
        step("dying", Storages::death);
        last();
    }
}
