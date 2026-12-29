package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.*;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.*;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

/** Every station of Kaleidoscope Cookery worked by a player close up (mod kitchenhands): real uses, real clicks on the screen. */
final class KitchenByHand {
    static final String KC = Kitchen.KC;
    static BlockPos b;

    interface Steps { String go() throws Exception; }

    // ---- the player ----
    static Object diegesis(String name, Class<?>[] types, Object... args) {
        try { return Class.forName("com.pockyl.diegesis.api.client.DiegesisClient").getMethod(name, types).invoke(null, args); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    static boolean focused() { return client(() -> (Boolean) diegesis("isFocused", new Class<?>[0])); }
    static void hold(String id, int n) {
        srv(p -> { p.getInventory().clearContent(); p.inventoryMenu.setCarried(ItemStack.EMPTY); p.getInventory().selected = 0; if (!id.isEmpty()) p.getInventory().setItem(0, item(id, n)); p.inventoryMenu.sendAllDataToRemote(); });
        run(() -> mc.player.getInventory().selected = 0);
        settle();
    }
    /** The use key on the block. */
    static void use(boolean sneak) {
        run(() -> mc.options.keyShift.setDown(sneak));
        settle();
        run(() -> { mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(b), Direction.UP, b, false)); });
        settle();
        run(() -> mc.options.keyShift.setDown(false));
    }
    static boolean open() {
        use(false);
        boolean ok = until(() -> (Boolean) diegesis("isFocused", new Class<?>[0]), 3000);
        sleep(1200); // the flight of the camera
        return ok;
    }
    static void leave() {
        for (int i = 0; i < 4 && client(() -> mc.screen != null); i++) { run(() -> { if (mc.screen != null) mc.screen.keyPressed(256, 0, 0); }); sleep(700); }
        until(() -> !(Boolean) diegesis("isFocused", new Class<?>[0]), 3000);
    }
    static void cursor(String id, int n) {
        srv(p -> { p.inventoryMenu.setCarried(id.isEmpty() ? ItemStack.EMPTY : item(id, n)); p.inventoryMenu.sendAllDataToRemote(); });
        until(() -> mc.player.inventoryMenu.getCarried().isEmpty() == id.isEmpty(), 3000);
    }
    @SuppressWarnings("unchecked") static float[] on(double x, double y, double z) {
        return client(() -> {
            var v = (Optional<Vector2f>) diegesis("toScreen", new Class<?>[]{Vec3.class}, Vec3.atLowerCornerOf(b).add(x, y, z));
            return v.map(q -> new float[]{q.x, q.y}).orElse(null);
        });
    }
    static void tap(int button, double x, double y, double z) {
        float[] s = on(x, y, z);
        if (s == null) throw new IllegalStateException("not on the screen");
        if (client(() -> mc.screen == null)) throw new IllegalStateException("the station closed");
        click(s[0], s[1], button);
        settle();
    }
    static void tap(int button) { tap(button, .5, .15, .5); }
    static void with(String id, int n) { cursor(id, n); tap(0); }
    static ItemStack held() { return server(p -> p.inventoryMenu.getCarried().copy()); }

    // ---- the world ----
    static <T> T be(java.util.function.Function<BlockEntity, T> f) { return server(p -> f.apply(p.serverLevel().getBlockEntity(b))); }
    static void ticks(int n) { srv(p -> new Kitchen.Hands(p, p.serverLevel(), b).ticks(n)); settle(); }
    /** How many the player has now, on the cursor, in the inventory or at their feet. Everything is taken away after. */
    static int got(String id) {
        int n = server(p -> {
            var it = item(id, 1).getItem();
            int c = p.inventoryMenu.getCarried().is(it) ? p.inventoryMenu.getCarried().getCount() : 0;
            for (ItemStack s : p.getInventory().items) if (s.is(it)) c += s.getCount();
            for (ItemEntity e : p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(5))) { if (e.getItem().is(it)) c += e.getItem().getCount(); e.discard(); }
            p.getInventory().clearContent(); p.inventoryMenu.setCarried(ItemStack.EMPTY); p.inventoryMenu.sendAllDataToRemote();
            return c;
        });
        settle();
        return n;
    }
    /** Both sides must agree on what the player carries. */
    static String same() {
        settle();
        String s = server(p -> inventory(p)), c = client(() -> inventory(mc.player));
        return s.equals(c) ? "" : "server has " + s + ", player sees " + c + "; ";
    }
    static String inventory(Player p) {
        var s = new StringBuilder(p.inventoryMenu.getCarried() + "|");
        for (int i = 0; i < 36; i++) if (!p.getInventory().getItem(i).isEmpty()) s.append(i).append('=').append(p.getInventory().getItem(i)).append(' ');
        return s.toString();
    }
    static String is(String what, Object got, Object want) { return Kitchen.is(what, got, want); }

    static void place(String block, boolean fire) {
        leave();
        srv(p -> {
            ServerLevel l = p.serverLevel();
            for (BlockPos x : BlockPos.betweenClosed(b.offset(-4, -1, -4), b.offset(4, 4, 4))) l.setBlock(x, x.getY() < b.getY() ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            l.setBlock(b.below(), fire ? Kitchen.with(Kitchen.state(KC + "stove"), "lit", true) : Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            l.setBlock(b, Kitchen.state(KC + block), 3);
            p.connection.teleport(b.getX() + .5, b.getY() - 1, b.getZ() - 2.5, 0, 35);
            l.getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(6)).forEach(ItemEntity::discard);
        });
        sleep(500);
        hold("", 0);
    }
    static void station(String name, String block, boolean fire, Steps f) {
        String r;
        try {
            place(block, fire);
            r = open() ? f.go() + same() : "did not open";
        } catch (Throwable t) { t.printStackTrace(); r = "stopped: " + t; }
        if (!r.isEmpty()) shot("fail_" + name.replace(' ', '_'));
        check("by hand, " + name + (r.isEmpty() ? "" : ": " + r), r.isEmpty());
        leave();
    }

    static void press(boolean down) {
        run(() -> { try { var f = net.minecraft.client.MouseHandler.class.getDeclaredField("isLeftPressed"); f.setAccessible(true); f.setBoolean(mc.mouseHandler, down); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
    }
    /** Button down, round and round over the station, until it is done. */
    static void work(java.util.function.BooleanSupplier done, int rounds) {
        float[] m = on(.5, .2, .5);
        hover(m[0], m[1]);
        press(true);
        run(() -> mc.screen.mouseClicked(m[0], m[1], 0));
        for (int i = 0; i < rounds && !done.getAsBoolean(); i++) {
            float[] s = on(.5 + .25 * Math.cos(i * 1.6), .2, .5 + .25 * Math.sin(i * 1.6));
            hover(s[0], s[1]);
            sleep(120);
        }
        press(false);
        run(() -> { if (mc.screen != null) mc.screen.mouseReleased(m[0], m[1], 0); });
        settle();
    }

    static void stations() {
        station("wok", "pot", true, () -> {
            with(KC + "oil", 2);
            String r = is("oil left", held().getCount(), 1);
            with(KC + "raw_meatball", 3);
            r += is("meatballs left", held().getCount(), 2) + is("meatballs in the wok", be(x -> (int) ((PotBlockEntity) x).getInputs().stream().filter(s -> s.is(item(KC + "raw_meatball", 1).getItem())).count()), 1);
            shot("hand_wok_filled");
            cursor("", 0); tap(0);
            r += is("meatballs taken back", held().getItem(), item(KC + "raw_meatball", 1).getItem());
            tap(0);
            cursor(KC + "kitchen_shovel", 1);
            work(() -> be(x -> ((PotBlockEntity) x).getStatus()) >= IPot.FINISHED, 400);
            shot("hand_wok_done");
            r += is("status", be(x -> ((PotBlockEntity) x).getStatus()), IPot.FINISHED);
            tap(0);
            return r + is("cooked meatballs", got(KC + "cooked_meatball"), 1);
        });
        station("stockpot", "stockpot", true, () -> {
            with("minecraft:water_bucket", 1);
            String r = is("bucket back", held().getItem(), Items.BUCKET);
            for (int i = 0; i < 2; i++) with(KC + "raw_meatball", 1);
            for (int i = 0; i < 3; i++) with(KC + "lettuce", 1);
            r += is("things in the pot", be(x -> (int) ((StockpotBlockEntity) x).getInputs().stream().filter(s -> !s.isEmpty()).count()), 5);
            shot("hand_stockpot_filled");
            with(KC + "stockpot_lid", 1);
            r += is("lid", be(x -> ((StockpotBlockEntity) x).hasLid()), true);
            shot("hand_stockpot_lid");
            for (int i = 0; i < 40 && be(x -> ((StockpotBlockEntity) x).getStatus()) != IStockpot.FINISHED; i++) ticks(100);
            cursor("", 0); tap(0, .5, .45, .5);
            r += is("lid", be(x -> ((StockpotBlockEntity) x).hasLid()), false) + is("lids back", got(KC + "stockpot_lid"), 1);
            shot("hand_stockpot_done");
            with("minecraft:bowl", 2);
            return r + is("soups", got(KC + "beef_meatball_soup"), 1);
        });
        station("stockpot takes back", "stockpot", true, () -> {
            with("minecraft:water_bucket", 1); with(KC + "raw_meatball", 1); cursor("", 0); tap(0);
            String r = is("meatballs", got(KC + "raw_meatball"), 1);
            with("minecraft:bucket", 1);
            return r + is("water", got("minecraft:water_bucket"), 1);
        });
        station("chopping board", "chopping_board", false, () -> {
            with("minecraft:cooked_cod", 1);
            cursor("", 0); shot("hand_board"); tap(0);
            String r = is("cod taken off", held().getItem(), Items.COOKED_COD);
            tap(0);
            cursor(KC + "iron_kitchen_knife", 1);
            work(() -> be(x -> ((ChoppingBoardBlockEntity) x).getCurrentCutStack().isEmpty()), 60);
            return r + is("bones", got("minecraft:bone"), 3);
        });
        station("steamer", "steamer", true, () -> {
            cursor(KC + "raw_bamboo_tube_rice", 1); tap(0, .5, .5, .5);
            cursor("", 0); shot("hand_steamer_open"); tap(1, .5, .5, .5);
            String r = is("lid", server(p -> p.serverLevel().getBlockState(b).toString().contains("has_lid=true")), true);
            shot("hand_steamer_lid");
            for (int i = 0; i < 80 && be(x -> ((SteamerBlockEntity) x).getItems().stream().noneMatch(s -> s.is(item(KC + "bamboo_tube_rice", 1).getItem()))); i++) ticks(100);
            tap(1, .5, .5, .5); tap(0, .5, .5, .5);
            r += is("bamboo rice", got(KC + "bamboo_tube_rice"), 1);
            cursor(KC + "steamer", 1); tap(0, .5, .4, .5);
            return r + is("second layer", server(p -> p.serverLevel().getBlockState(b).toString().contains("half=false")), true);
        });
        station("teapot", "teapot", true, () -> {
            cursor("minecraft:water_bucket", 1); tap(0, .5, .3, .5);
            cursor(KC + "barley_tea_bag", 1); tap(0, .5, .3, .5);
            cursor("", 0); shot("hand_teapot"); tap(1, .5, .3, .5);
            String r = is("tea bag taken back", held().getItem(), item(KC + "barley_tea_bag", 1).getItem());
            tap(0, .5, .3, .5); cursor("", 0);
            for (int i = 0; i < 40 && be(x -> ((TeapotBlockEntity) x).getStatus()) != ITeapot.FINISHED; i++) ticks(100);
            tap(0, .5, .3, .5);
            return r + is("teapots", got(KC + "teapot"), 1);
        });
        station("shawarma spit", "shawarma_spit", false, () -> {
            cursor("minecraft:beef", 1); tap(0, .5, .6, .5);
            String r = is("raw", be(x -> ((ShawarmaSpitBlockEntity) x).cookingItem.getCount()), 1);
            shot("hand_spit");
            srv(p -> p.serverLevel().setBlock(b.below(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3));
            for (int i = 0; i < 40 && be(x -> !((ShawarmaSpitBlockEntity) x).cookingItem.isEmpty()); i++) ticks(100);
            srv(p -> p.serverLevel().setBlock(b.below(), Blocks.SMOOTH_STONE.defaultBlockState(), 3));
            cursor("", 0); tap(0, .5, .6, .5);
            return r + is("cooked beef", got("minecraft:cooked_beef"), 1);
        });
        station("bamboo tray", "bamboo_tray", false, () -> {
            String r = "";
            double[][] q = {{.25, .25}, {.75, .25}, {.25, .75}, {.75, .75}};
            for (double[] c : q) { cursor("minecraft:apple", 1); tap(0, c[0], .12, c[1]); }
            shot("hand_tray");
            r += is("quarters in use", be(x -> (int) ((BambooTrayBlockEntity) x).getItems().stream().filter(s -> s.is(Items.APPLE)).count()), 4);
            for (double[] c : q) { cursor("", 0); tap(0, c[0], .12, c[1]); r += is("apple back", got("minecraft:apple"), 1); }
            return r;
        });
        station("millstone", "millstone", false, () -> {
            cursor("minecraft:wheat", 2); tap(0, .5, .93, .2);
            shot("hand_millstone");
            return is("in the mill", be(x -> ((MillstoneBlockEntity) x).getInput().getItem()), Items.WHEAT);
        });
    }

    /** The recipe book of every station, opened, and how many pages it has. */
    static void books() throws Exception {
        for (String s : new String[]{"pot", "stockpot", "chopping_board", "millstone", "steamer", "shawarma_spit", "bamboo_tray", "teapot"}) {
            place(s, true);
            srv(p -> { p.getInventory().clearContent(); for (String i : new String[]{KC + "oil", "minecraft:beef", "minecraft:water_bucket", KC + "raw_meatball", KC + "lettuce", "minecraft:potato", "minecraft:apple"}) p.getInventory().add(item(i, 1)); });
            boolean ok = open();
            double[] at = client(() -> new double[]{mc.getWindow().getGuiScaledWidth() * .163, mc.getWindow().getGuiScaledHeight() * .5});
            click(at[0], at[1], 0); sleep(1500);
            shot("book_" + s);
            check("the book of " + s + " (picture)", ok);
            leave();
        }
    }

    static void around() {
        // the inventory along the bottom: shift and click uses a stack without taking it up
        place("pot", true);
        hold(KC + "oil", 5);
        String r = open() ? "" : "did not open; ";
        run(() -> { var w = mc.getWindow(); double x = w.getGuiScaledWidth() / 2.0 - 80, y = w.getGuiScaledHeight() - 11; hover(x, y); });
        shot("hand_hotbar");
        double[] h = client(() -> new double[]{mc.getWindow().getGuiScaledWidth() / 2.0 - 80, mc.getWindow().getGuiScaledHeight() - 11});
        click(h[0], h[1], 0); settle();
        r += is("on the cursor", held().getCount(), 5);
        tap(0);
        r += is("oil in the wok", server(p -> p.serverLevel().getBlockState(b).toString().contains("has_oil=true")), true);
        leave();
        r += is("oil kept", server(p -> p.getInventory().countItem(item(KC + "oil", 1).getItem())), 4) + same();
        check("a stack from the hotbar works the wok, and what is left goes back" + (r.isEmpty() ? "" : ": " + r), r.isEmpty());

        // laying a recipe in, as a click in the book does
        place("stockpot", true);
        srv(p -> { p.getInventory().clearContent(); p.getInventory().add(item("minecraft:water_bucket", 1)); p.getInventory().add(item(KC + "raw_meatball", 8)); p.getInventory().add(item(KC + "lettuce", 8)); });
        r = open() ? "" : "did not open; ";
        run(() -> {
            try {
                var view = ((Optional<?>) diegesis("focusedStation", new Class<?>[0])).orElseThrow();
                var d = new CompoundTag();
                d.putString("recipe", mc.level.getRecipeManager().getRecipes().stream().filter(x -> x.value().getType() == com.github.ysbbbbbb.kaleidoscopecookery.init.ModRecipes.STOCKPOT_RECIPE && x.value().getResultItem(mc.level.registryAccess()).is(item(KC + "beef_meatball_soup", 1).getItem())).findFirst().orElseThrow().id().toString());
                Class.forName("com.pockyl.diegesis.api.client.StationView").getMethod("sendAction", String.class, CompoundTag.class).invoke(view, "lay", d);
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
        sleep(800);
        shot("hand_laid");
        r += is("things in the pot", be(x -> (int) ((StockpotBlockEntity) x).getInputs().stream().filter(s -> !s.isEmpty()).count()), 5)
                + is("lettuce left", server(p -> p.getInventory().countItem(item(KC + "lettuce", 1).getItem())), 5) + same();
        leave();
        check("a recipe from the book goes in by itself" + (r.isEmpty() ? "" : ": " + r), r.isEmpty());

        // sneaking, and items that belong on the block, keep their own use
        place("steamer", true);
        use(true);
        r = is("station open", focused(), false) + is("lid", server(p -> p.serverLevel().getBlockState(b).toString().contains("has_lid=true")), true);
        use(true);
        hold(KC + "steamer", 1); use(false);
        r += is("station open", focused(), false) + is("second layer", server(p -> p.serverLevel().getBlockState(b).toString().contains("half=false")), true);
        check("sneaking and stacking steamers work as before" + (r.isEmpty() ? "" : ": " + r), r.isEmpty());

        // the stove is lit as before, storage is one click as before
        place("stove", false);
        hold("minecraft:flint_and_steel", 1); use(false);
        r = is("stove lit", server(p -> p.serverLevel().getBlockState(b).toString().contains("lit=true")), true);
        for (String s : new String[]{"kitchenware_racks:" + "kitchen_shovel", "oil_pot:oil", "fruit_basket:tomato"}) {
            place(s.split(":")[0], false);
            hold(KC + s.split(":")[1], 1); use(false);
            r += is("station open at " + s, focused(), false) + is("left in hand at " + s, server(p -> p.getMainHandItem().isEmpty()), true);
        }
        check("stove, racks, oil pot and basket work as before" + (r.isEmpty() ? "" : ": " + r), r.isEmpty());

        // a deployer goes on while somebody works at the same board
        place("chopping_board", false);
        r = open() ? "" : "did not open; ";
        srv(p -> {
            ((ChoppingBoardBlockEntity) p.serverLevel().getBlockEntity(b)).onPutItem(p.serverLevel(), p, item("minecraft:cooked_cod", 1));
            ModularTools.deployer(p.serverLevel(), b.above(2), item(KC + "iron_kitchen_knife", 1));
        });
        r += is("cut", until(() -> be(x -> ((ChoppingBoardBlockEntity) x).getCurrentCutStack().isEmpty()), 20000), true);
        leave();
        check("a deployer cuts on a board somebody works at" + (r.isEmpty() ? "" : ": " + r), r.isEmpty());

        // the hot wok can kill: nothing may vanish or double
        place("pot", true);
        hold("minecraft:diamond", 7);
        r = open() ? "" : "did not open; ";
        with(KC + "oil", 1); with("minecraft:beef", 1);
        srv(p -> { p.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_NATURAL_REGENERATION).set(false, p.server); p.inventoryMenu.setCarried(ItemStack.EMPTY); p.inventoryMenu.sendAllDataToRemote(); });
        settle();
        String[] had = {"no death seen", "no drops seen"};
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingDeathEvent> look = e -> { if (e.getEntity() instanceof ServerPlayer p) had[0] = p.getInventory().countItem(Items.DIAMOND) + " diamonds, " + p.getInventory().countItem(Items.BEEF) + " beef, cursor " + p.inventoryMenu.getCarried().getCount() + ", by " + e.getSource().getMsgId(); };
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingDropsEvent> fall = e -> { if (e.getEntity() instanceof ServerPlayer) had[1] = count(e.getDrops(), Items.DIAMOND) + " diamonds, " + count(e.getDrops(), Items.BEEF) + " beef"; };
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGH, false, net.neoforged.neoforge.event.entity.living.LivingDeathEvent.class, look);
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, false, net.neoforged.neoforge.event.entity.living.LivingDropsEvent.class, fall);
        try {
            // half a heart only at the last moment: the pack's cold kills too
            srv(p -> { p.setTicksFrozen(0); p.setInvulnerable(false); p.setHealth(.5F); });
            tap(0); sleep(800);
        } finally { bus.unregister(look); bus.unregister(fall); }
        r += is("dead", server(ServerPlayer::isDeadOrDying), true) + is("what the dead player had", had[0], "7 diamonds, 1 beef, cursor 0, by inFire") + is("what was dropped", had[1], "7 diamonds, 1 beef");
        String lies = server(p -> {
            var l = p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(48));
            for (ItemEntity e : l) log("lies at " + e.position().subtract(Vec3.atLowerCornerOf(b)) + ": " + e.getItem());
            return count(l, Items.DIAMOND) + "/" + count(l, Items.BEEF) + ", kept " + (p.getInventory().countItem(Items.DIAMOND) + p.getInventory().countItem(Items.BEEF) + p.inventoryMenu.getCarried().getCount());
        });
        r += is("on the ground", lies, (net.neoforged.fml.ModList.get().isLoaded("yagm") ? "0/0" : "7/1") + ", kept 0"); // there it is all in the grave
        check("dying at the hot wok leaves everything together, once" + (r.isEmpty() ? "" : ": " + r), r.isEmpty());
    }

    static int count(java.util.Collection<ItemEntity> l, net.minecraft.world.item.Item it) { return l.stream().filter(e -> e.getItem().is(it)).mapToInt(e -> e.getItem().getCount()).sum(); }

    /** Farmer's Delight with Hands-On Delight itself: its stations open, and machines still cut on its board. */
    static void farmers() {
        String r = "";
        for (String f : new String[]{"cutting_board", "cooking_pot", "skillet", "stove"}) {
            place("stove", false);
            srv(p -> p.serverLevel().setBlock(b, Kitchen.state("farmersdelight:" + f), 3));
            r += is(f + " opens", open(), true);
            shot("farmers_" + f);
            leave();
        }
        check("Hands-On Delight opens the stations of Farmer's Delight" + (r.isEmpty() ? "" : ": " + r), r.isEmpty());
        // the pack may have moved the cutting to other machines
        long cuts = server(p -> p.server.getRecipeManager().getRecipes().stream().filter(x -> x.value().getType().toString().contains("cutting") && x.id().toString().equals("farmersdelight:cutting/beef")).count());
        if (cuts == 0) { log("Farmer's Delight's board has no recipe for beef here"); return; }
        srv(p -> {
            ServerLevel l = p.serverLevel();
            l.setBlock(b, Kitchen.state("farmersdelight:cutting_board"), 3);
            l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, b, Direction.UP).insertItem(0, item("minecraft:beef", 1), false);
            ModularTools.deployer(l, b.above(2), item("farmersdelight:iron_knife", 1));
        });
        check("a deployer cuts on Farmer's Delight's board", until(() -> server(p -> p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(4)).stream().anyMatch(e -> e.getItem().is(item("farmersdelight:minced_beef", 1).getItem()))), 20000));
    }

    static void main() throws Exception {
        Kitchen.start();
        b = server(p -> p.blockPosition().offset(0, 1, 6));
        stations();
        books();
        farmers();
        around();
        run(() -> mc.player.respawn());
        sleep(2000);
        srv(p -> p.setInvulnerable(true));
        Kitchen.at = b.offset(10, 0, 0);
        Kitchen.machines();
        Kitchen.deployer();
    }
}
