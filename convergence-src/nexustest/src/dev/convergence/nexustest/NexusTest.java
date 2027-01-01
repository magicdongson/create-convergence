package dev.convergence.nexustest;

import dev.convergence.nexus.Locks;
import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.SettingsScreen;
import dev.convergence.nexus.client.adapter.Adapters;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/** Plays the game by itself: -Dnexustest=main|lanhost|lanjoin. Results are lines "NXT PASS/FAIL ..." in the log. */
@Mod(value = "nexustest", dist = Dist.CLIENT)
public final class NexusTest {
    static final Minecraft mc = Minecraft.getInstance();
    static final String WHAT = System.getProperty("nexustest", "");
    static String WORLD = "nexustest"; // Final gives each area a world of its own
    static boolean started;
    static int passed, failed;

    public NexusTest() {
        if (WHAT.isEmpty()) return;
        NeoForge.EVENT_BUS.addListener(NexusTest::opened);
        // someone may be working at this computer: a window that counts as inactive never takes the mouse
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Pre e) -> {
            mc.setWindowActive(false);
            if (mc.mouseHandler.isMouseGrabbed()) mc.mouseHandler.releaseMouse();
        });
    }

    @SubscribeEvent
    public static void opened(ScreenEvent.Init.Post e) {
        if (!started) log("screen " + e.getScreen().getClass().getName());
        if (started || !(e.getScreen() instanceof TitleScreen)) return;
        started = true;
        Thread t = new Thread(() -> {
            try {
                sleep(1500);
                switch (WHAT) {
                    case "lanhost" -> Lan.host();
                    case "build" -> Build.main();
                    case "restart" -> Restart.main();
                    case "lanjoin" -> Lan.join();
                    case "dedicated" -> Lan.dedicated();
                    case "without" -> Lan.without();
                    case "quests" -> Quests.main();
                    case "pages" -> Quests.pages();
                    case "order" -> Order.main();
                    case "v6quests" -> V6Quests.main();
                    case "foods" -> Foods.main();
                    case "foods+trades" -> { Trades.main(); Foods.eat(); }
                    case "trades" -> Trades.main();
                    case "bags" -> Bags.main();
                    case "tomebooks" -> Tomebooks.main();
                    case "script" -> Script.main();
                    case "tree" -> Trees.main();
                    case "title" -> Title.main();
                    case "guides" -> Guides.main();
                    case "paneweather" -> PaneWeather.main();
                    case "slabglass" -> PaneWeather.slabs();
                    case "stairtips" -> PaneWeather.tips();
                    case "framecost" -> FrameCost.main();
                    case "recipes" -> Recipes.main();
                    case "scroll" -> Scroll.main();
                    case "terminals" -> Terminals.main();
                    case "store" -> Store.main();
                    case "glance" -> Glance.main();
                    case "belt" -> Belts.main();
                    case "beltserver" -> Belts.dedicated();
                    case "ringsold" -> Rings.old();
                    case "ringsnew" -> Rings.migrated();
                    case "teas" -> Teas.main();
                    case "heat" -> Heat.main();
                    case "tips" -> Tips.main();
                    case "siphon" -> Siphon.main();
                    case "freecam" -> Flight.main();
                    case "heals" -> HealSpells.main();
                    case "modular" -> ModularTools.main(); case "together" -> { ModularTools.main(); Glance.main(); Tips.main(); Quests.pages(); }
                    case "wild" -> Heat.wild();
                    case "superarmor" -> SuperArmor.main();
                    case "armor" -> Wear.main();
                    case "spells" -> Wear.spells();
                    case "irons" -> IronsRecipes.main();
                    case "mounts" -> Mounts.main(); case "horses" -> { Zebra.main(); Mounts.main(); }
                    case "storages" -> Storages.storages(false);
                    case "big" -> Big.main();
                    case "looks" -> Looks.main();
                    case "storages2" -> Storages.storages(true);
                    case "main" -> main();
                    default -> area(WHAT);
                }
            } catch (Throwable x) {
                failed++;
                log("FAIL driver stopped: " + x);
                x.printStackTrace();
                try { shot("zz_stopped"); } catch (Throwable ignored) {}
            }
            log("DONE passed=" + passed + " failed=" + failed);
            sleep(500);
            mc.execute(mc::stop);
        }, "nexustest");
        t.setDaemon(true);
        t.start();
    }

    /** A test that is its own class needs no line above: "run.py NAME Tiers ..." runs Tiers.main(). See README.md of this folder. */
    private static void area(String name) throws Throwable {
        java.lang.reflect.Method m;
        try { m = Class.forName("dev.convergence.nexustest." + name).getDeclaredMethod("main"); }
        catch (ClassNotFoundException | NoClassDefFoundError | NoSuchMethodException x) { check("there is a test called " + name + " with a static main()", false); return; }
        m.setAccessible(true);
        try { m.invoke(null); } catch (java.lang.reflect.InvocationTargetException x) { throw x.getCause(); }
        check(name + " checked something", passed + failed > 0);
    }

    // ---- helpers ----
    static void log(String s) { System.out.println("NXT " + s); org.slf4j.LoggerFactory.getLogger("nexustest").info("NXT " + s); }
    static void check(String name, boolean ok) { if (ok) passed++; else failed++; log((ok ? "PASS " : "FAIL ") + name); }
    static void sleep(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { throw new RuntimeException(e); } }
    /** On the game's own thread. Called there already, inside {@link #until} for example, it runs at once: a task that waits for another task would stop the game for ever. */
    static <T> T client(Supplier<T> s) { return mc.isSameThread() ? s.get() : await(mc.submit(s)); }
    static void run(Runnable r) { if (mc.isSameThread()) r.run(); else await(mc.submit(r)); }
    /** Says once what the game is doing when it does not answer for two minutes, and goes on waiting. */
    private static <T> T await(java.util.concurrent.CompletableFuture<T> f) {
        try { return f.get(2, java.util.concurrent.TimeUnit.MINUTES); }
        catch (java.util.concurrent.TimeoutException e) {
            Thread.getAllStackTraces().forEach((t, s) -> { if (t.getName().equals("Render thread") || t.getName().equals("Server thread") || t.getName().startsWith("Chunk Render") || java.util.Arrays.stream(s).anyMatch(x -> x.getClassName().contains("voxy") || x.getClassName().contains("roxy"))) log("NO ANSWER for 2 minutes. " + t.getName() + " " + t.getState() + ": " + java.util.Arrays.stream(s).limit(25).map(String::valueOf).collect(java.util.stream.Collectors.joining(" < "))); });
        } catch (java.util.concurrent.ExecutionException | InterruptedException e) { /* join tells it the way the tests know */ }
        return f.join();
    }
    static <T> T server(java.util.function.Function<ServerPlayer, T> f) {
        var s = mc.getSingleplayerServer();
        return s.submit(() -> f.apply(s.getPlayerList().getPlayer(mc.player.getUUID()))).join();
    }
    static void srv(java.util.function.Consumer<ServerPlayer> f) { server(p -> { f.accept(p); return 0; }); }
    static boolean until(BooleanSupplier c, int ms) {
        long end = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < end) { if (client(c::getAsBoolean)) return true; sleep(50); }
        return false;
    }
    static void settle() { sleep(350); }
    static void shot(String name) {
        sleep(250);
        run(() -> Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), c -> {}));
    }
    static ItemStack item(String id, int n) {
        var it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (it == Items.AIR) log("WARN no item " + id);
        return new ItemStack(it, n);
    }
    static NexusScreen nexus() { return mc.screen instanceof NexusScreen s ? s : null; }
    static NexusMenu menu() { return mc.player.containerMenu instanceof NexusMenu m ? m : null; }
    static NexusMenu smenu(ServerPlayer p) { return (NexusMenu) p.containerMenu; }
    static boolean open() {
        run(() -> KeyMapping.click(mc.options.keyInventory.getKey()));
        boolean ok = until(() -> nexus() != null, 5000);
        settle();
        return ok;
    }
    static void close() { run(() -> { if (mc.screen != null) mc.screen.onClose(); }); settle(); }
    static void click(double x, double y, int b) { hover(x, y); run(() -> { Screen s = mc.screen; s.mouseClicked(x, y, b); if (mc.screen == s) s.mouseReleased(x, y, b); }); sleep(120); }
    /** Where the mouse is drawn: hover effects and tooltips. */
    static void hover(double x, double y) {
        run(() -> {
            try {
                for (String n : new String[]{"xpos", "ypos"}) {
                    var f = net.minecraft.client.MouseHandler.class.getDeclaredField(n);
                    f.setAccessible(true);
                    f.setDouble(mc.mouseHandler, (n.equals("xpos") ? x : y) * mc.getWindow().getGuiScale());
                }
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
        sleep(120);
    }
    static void clickSlot(int i, int b) {
        double[] p = client(() -> { Slot s = menu().slots.get(i); return new double[]{nexus().getGuiLeft() + s.x + 8, nexus().getGuiTop() + s.y + 8, s.x}; });
        if (p[2] < -1000) { check("slot " + i + " is on screen", false); return; }
        click(p[0], p[1], b);
        sleep(260); // two quick clicks on one slot would count as a double click
    }
    static void quick(int i) { run(() -> mc.gameMode.handleInventoryMouseClick(menu().containerId, i, 0, ClickType.QUICK_MOVE, mc.player)); settle(); }
    static void raw(int i, int b, ClickType t) { mc.gameMode.handleInventoryMouseClick(menu().containerId, i, b, t, mc.player); }
    static boolean tab(String id) {
        for (int i = 0; i < 15; i++) {
            int n = i;
            double[] p = client(() -> new double[]{nexus().getGuiLeft() + n * 20 + 10, nexus().getGuiTop() + 10});
            if (n * 20 + 10 > 284) break;
            click(p[0], p[1], 0);
            if (nexus() == null) break;
            if (client(() -> nexus().currentPage().id.equals(id))) { settle(); return true; }
        }
        return false;
    }
    static void pane(int n) { double[] p = client(() -> new double[]{nexus().getGuiLeft() + 288 + 11, nexus().getGuiTop() + 23 + n * 24 + 11}); click(p[0], p[1], 0); settle(); }
    static void act(String k, String g, int a) { run(() -> PacketDistributor.sendToServer(new Net.Action(menu().containerId, k, g, a))); settle(); }
    static final boolean SORTED = ModList.get().isLoaded("sorted");
    /** Presses one of Sorted's buttons on the open screen, by its sprite name, and waits until its clicks are done. */
    static void sorted(String kind) {
        if (!SORTED) return;
        double[] q = client(() -> {
            for (var e : mc.screen.children()) if (e instanceof net.minecraft.client.gui.components.AbstractWidget w && w.visible && w.getClass().getSimpleName().equals("SortButtonWidget")) try {
                var f = w.getClass().getDeclaredField("icon"); f.setAccessible(true);
                if (String.valueOf(f.get(w)).endsWith("/" + kind)) return new double[]{w.getX() + 8, w.getY() + 8};
            } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
            return null;
        });
        check("Sorted button " + kind + " is there", q != null);
        if (q == null) return;
        hover(q[0], q[1]);
        click(q[0], q[1], 0);
        List<String> last = null;
        for (int i = 0; i < 20; i++) { // done when nothing changed for a while
            sleep(400);
            List<String> now = client(() -> mc.player.containerMenu.slots.stream().map(x -> x.getItem().toString()).toList());
            if (now.equals(last)) break;
            last = now;
        }
    }
    static boolean ordered(String g) {
        return server(p -> { boolean gap = false; for (Slot x : smenu(p).slotsOf(g)) { if (!x.isActive()) continue; if (!x.hasItem()) gap = true; else if (gap && !(x instanceof NexusMenu.InventorySlot)) return false; } return true; });
    }
    static int start(String g) { return client(() -> menu().group(g) == null ? -1 : menu().group(g).start()); }

    /** All items the player has, by the server, including what lies inside backpacks that are not worn. */
    static java.util.TreeMap<String, Integer> census(ServerPlayer p) {
        var m = new java.util.TreeMap<String, Integer>();
        NexusMenu menu = smenu(p);
        for (NexusMenu.Group g : menu.groups()) for (Slot s : menu.slotsOf(g.id())) add(m, s.getItem(), !g.id().equals(NexusMenu.G_PACK_EQUIP));
        add(m, menu.getCarried(), true);
        for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(16))) add(m, e.getItem(), true);
        return m;
    }
    static void add(java.util.Map<String, Integer> m, ItemStack s, boolean deep) {
        if (s.isEmpty()) return;
        m.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum);
        var c = s.get(DataComponents.CONTAINER);
        if (deep && c != null) c.nonEmptyItems().forEach(i -> add(m, i, true));
    }
    /** Client and server show the same items in every slot. */
    static String desync() {
        List<String> a = server(p -> smenu(p).slots.stream().map(s -> s.index + ":" + s.getItem()).toList());
        List<String> b = client(() -> menu().slots.stream().map(s -> s.index + ":" + s.getItem()).toList());
        if (a.size() != b.size()) return "sizes " + a.size() + "/" + b.size();
        for (int i = 0; i < a.size(); i++) if (i != NexusMenu.RESULT && !a.get(i).equals(b.get(i))) return a.get(i) + " / " + b.get(i);
        return "";
    }

    // ---- the run ----
    static void create() {
        run(() -> {
            GameRules r = new GameRules();
            r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            r.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            mc.createWorldOpenFlows().createFreshLevel(WORLD, new LevelSettings(WORLD, GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, r, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(1, false, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), mc.screen);
        });
        inWorld("world created");
    }
    /** Says yes when the game asks whether to open a world with experimental features. */
    static void yes() {
        if (mc.player != null || mc.screen == null) return;
        var buttons = mc.screen.children().stream().filter(b -> b instanceof net.minecraft.client.gui.components.Button).map(b -> (net.minecraft.client.gui.components.Button) b).toList();
        if (mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen && buttons.size() > 1) buttons.get(1).onPress(); // the first makes a backup
        else if (mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen && !buttons.isEmpty()) buttons.get(0).onPress();
    }
    static void inWorld(String what) {
        boolean ok = until(() -> { yes(); return mc.player != null && mc.level != null && mc.screen == null; }, 240000);
        check(what, ok);
        if (!ok) { log("screen: " + mc.screen); throw new IllegalStateException("no world"); }
        sleep(4000);
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
    }

    static void main() {
        boolean curios = ModList.get().isLoaded("curios"), packs = ModList.get().isLoaded("backpacked"), cos = ModList.get().isLoaded("cosmeticarmorreworked");
        log("curios=" + curios + " backpacked=" + packs + " cosmetic=" + cos);
        create();
        srv(p -> {
            var inv = p.getInventory();
            inv.clearContent();
            for (ItemStack s : new ItemStack[]{new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.IRON_BOOTS), new ItemStack(Items.SHIELD),
                    new ItemStack(Items.STONE, 40), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.OAK_LOG, 32), new ItemStack(Items.STONE, 30), new ItemStack(Items.APPLE, 12), new ItemStack(Items.DIAMOND, 5)}) inv.add(s);
            if (curios) for (String s : new String[]{"ars_nouveau:ring_of_lesser_discount", "irons_spellbooks:iron_spell_book", "ars_nouveau:novice_spell_book"})
                if (ModList.get().isLoaded(s.split(":")[0])) inv.add(item(s, 1));
            if (packs) { inv.add(item("backpacked:backpack", 1)); }
            p.giveExperienceLevels(60);
        });
        sleep(500);
        check("inventory key opens Nexus", open());
        if (nexus() == null) { shot("00_no_nexus"); throw new IllegalStateException("Nexus did not open: " + mc.screen); }
        shot("01_first");
        log("groups " + client(() -> { StringBuilder b = new StringBuilder(); menu().groups().forEach(g -> b.append(g).append(' ')); return b.toString(); }));
        check("client and server agree at start: " + desync(), desync().isEmpty());
        String part = System.getProperty("nexustest.part", "");
        srv(p -> p.setInvulnerable(true)); // a cold night would end a long run
        if (part.equals("b")) {
            if (packs) quick(find(pack()));
            srv(p -> p.getInventory().add(new ItemStack(Items.CRAFTING_TABLE)));
            themes(); pages(); settings(); screens(); fuzz(packs); reload(curios, packs);
            return;
        }
        if (part.equals("c")) {
            if (packs) packPane();
            return;
        }
        if (part.equals("e")) {
            tools();
            if (curios) reload(curios, packs);
            return;
        }
        if (part.equals("f")) { Book.main(curios, packs); return; }
        if (part.equals("d")) {
            if (ModList.get().isLoaded("legendarysurvivaloverhaul")) body();
            if (ModList.get().isLoaded("tyzs_skills")) skills();
            return;
        }
        movement();
        equipment();
        if (curios) accessories();
        if (packs) backpacks();
        craft();
        locks();
        trash();
    }

    static int find(net.minecraft.world.item.Item it) {
        return client(() -> { for (int i = NexusMenu.MAIN; i < NexusMenu.HOTBAR + 9; i++) if (menu().slots.get(i).getItem().is(it)) return i; return -1; });
    }
    static ItemStack at(int i) { return client(() -> menu().slots.get(i).getItem().copy()); }
    static ItemStack sat(int i) { return server(p -> smenu(p).slots.get(i).getItem().copy()); }
    static int free() { return client(() -> { for (int i = NexusMenu.MAIN; i < NexusMenu.HOTBAR + 9; i++) if (!menu().slots.get(i).hasItem()) return i; return -1; }); }

    static void movement() {
        var before = server(NexusTest::census);
        int from = find(Items.COBBLESTONE), to = free();
        clickSlot(from, 0);
        check("click picks a stack up", client(() -> menu().getCarried().getCount()) == 64 && server(p -> smenu(p).getCarried().getCount()) == 64);
        clickSlot(to, 1);
        clickSlot(to, 1);
        check("right click places single items", sat(to).getCount() == 2);
        clickSlot(from, 0);
        check("click puts the rest back", sat(from).getCount() == 62);
        run(() -> raw(to, 4, ClickType.SWAP));
        settle();
        check("number key swap", sat(NexusMenu.HOTBAR + 4).is(Items.COBBLESTONE) || sat(to).getCount() != 2);
        sorted("sort_inventory");
        act("rotate", "", 1);
        act("rotate", "", -1);
        check("moving, sorting and rotating keep every item", before.equals(server(NexusTest::census)));
        check("in sync: " + desync(), desync().isEmpty());
    }

    static void equipment() {
        tab("equipment");
        quick(find(Items.DIAMOND_HELMET));
        check("shift-click wears a helmet", server(p -> p.getInventory().getArmor(3).is(Items.DIAMOND_HELMET)));
        int stone = find(Items.STONE);
        clickSlot(stone, 0);
        clickSlot(NexusMenu.ARMOR + 1, 0);
        check("stone cannot be worn (it is on the cursor: " + sat(NexusMenu.MAIN).getCount() + ")", client(() -> menu().getCarried().is(Items.STONE)) && sat(NexusMenu.ARMOR + 1).isEmpty());
        clickSlot(stone, 0);
        int chest = find(Items.DIAMOND_CHESTPLATE);
        clickSlot(chest, 0);
        clickSlot(NexusMenu.ARMOR + 1, 0);
        check("chestplate by hand", server(p -> p.getInventory().getArmor(2).is(Items.DIAMOND_CHESTPLATE)));
        quick(find(Items.SHIELD));
        check("a shift-click never fills the offhand", server(p -> p.getOffhandItem().isEmpty()) && find(Items.SHIELD) >= 0);
        int boots = find(Items.IRON_BOOTS), cosmetic = start(NexusMenu.G_COSMETIC);
        if (cosmetic >= 0) {
            clickSlot(boots, 0);
            clickSlot(cosmetic, 0);
            check("boots do not fit the cosmetic helmet slot", sat(cosmetic).isEmpty());
            clickSlot(cosmetic + 3, 0);
            check("boots in the cosmetic boots slot", sat(cosmetic + 3).is(Items.IRON_BOOTS));
            check("cosmetic boots are not worn as armor", server(p -> p.getInventory().getArmor(0).isEmpty()));
        }
        shot("02_equipment");
    }

    static void accessories() {
        check("accessories tab exists", tab("accessories"));
        int s = start(NexusMenu.G_CURIOS), stone = find(Items.STONE);
        int n = client(() -> menu().group(NexusMenu.G_CURIOS).size());
        clickSlot(stone, 0);
        for (int i = 0; i < Math.min(n, 9); i++) clickSlot(s + i, 0);
        boolean none = server(p -> { for (int i = 0; i < n; i++) if (smenu(p).slots.get(s + i).getItem().is(Items.STONE)) return false; return true; });
        check("stone fits no accessory slot (" + n + " slots)", none && client(() -> menu().getCarried().is(Items.STONE)));
        clickSlot(stone, 0);
        for (String id : new String[]{"ars_nouveau:ring_of_lesser_discount", "irons_spellbooks:iron_spell_book"}) {
            if (!ModList.get().isLoaded(id.split(":")[0])) continue;
            quick(find(item(id, 1).getItem()));
            check(id + " is worn after a shift-click", server(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().isEquipped(item(id, 1).getItem())));
        }
        int r = -1;
        for (int i = 0; i < n; i++) if (!sat(s + i).isEmpty()) r = s + i;
        if (r < 0) { log("nothing to wear without Ars Nouveau or Iron's Spells"); return; }
        int slot = r;
        double[] q = client(() -> { Slot x = menu().slots.get(slot); return new double[]{nexus().getGuiLeft() + x.x, nexus().getGuiTop() + x.y}; });
        hover(q[0] + 4, q[1] + 8);
        shot("03_accessories");
        click(q[0] + 14, q[1] + 1, 0);
        settle();
        boolean any = server(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getCurios().values().stream().anyMatch(h -> { for (int i = 0; i < h.getRenders().size(); i++) if (!h.getRenders().get(i)) return true; return false; }));
        check("show/hide switch of an accessory", any);
        click(q[0] + 14, q[1] + 1, 0);
        check("in sync: " + desync(), desync().isEmpty());
    }

    static net.minecraft.world.item.Item pack() { return item("backpacked:backpack", 1).getItem(); }

    static void backpacks() {
        tab("equipment");
        check("no backpack page before one is worn", start("backpack/0") < 0);
        quick(find(pack()));
        settle();
        check("wearing a backpack adds its page", start("backpack/0") >= 0);
        if (start("backpack/0") < 0) { shot("04_no_pack"); return; }
        check("backpack tab", tab("backpack/0"));
        int s = start("backpack/0"), size = client(() -> menu().group("backpack/0").size());
        long openBefore = client(() -> menu().slotsOf("backpack/0").stream().filter(Slot::isActive).count());
        log("backpack slots " + size + " open " + openBefore);
        shot("04_backpack");
        var before = server(NexusTest::census);
        quick(find(Items.COBBLESTONE));
        check("shift-click goes into the open backpack", server(p -> smenu(p).slotsOf("backpack/0").stream().anyMatch(x -> x.getItem().is(Items.COBBLESTONE))));
        if (openBefore < size) {
            int locked = client(() -> { for (Slot x : menu().slotsOf("backpack/0")) if (!x.isActive() && x.x > -1000) return x.index; return -1; });
            int lv = server(p -> p.experienceLevel);
            double[] q = client(() -> { Slot x = menu().slots.get(locked); return new double[]{nexus().getGuiLeft() + x.x + 8, nexus().getGuiTop() + x.y + 8}; });
            hover(q[0], q[1]);
            shot("05_unlock_tooltip");
            click(q[0], q[1], 0);
            sleep(700);
            check("a slot can be unlocked (levels " + lv + " -> " + server(p -> p.experienceLevel) + ")",
                    client(() -> menu().slotsOf("backpack/0").stream().filter(Slot::isActive).count()) == openBefore + 1);
            check("unlock was saved by the server", server(p -> smenu(p).slotsOf("backpack/0").stream().filter(Slot::isActive).count()) == openBefore + 1);
        }
        sorted("quick_empty");
        if (SORTED) check("Sorted stores items in the backpack", client(() -> menu().slotsOf("backpack/0").stream().filter(Slot::hasItem).count()) > 1);
        check("store all keeps every item", before.equals(server(NexusTest::census)));
        sorted("sort_container");
        check("the backpack has no gaps after sorting", ordered("backpack/0"));
        sorted("quick_dump");
        if (SORTED) check("Sorted empties the backpack", server(p -> smenu(p).slotsOf("backpack/0").stream().noneMatch(Slot::hasItem)));
        check("sort and take all keep every item", before.equals(server(NexusTest::census)));
        sorted("quick_empty");
        shot("06_backpack_full");
        // the original screen must show the same items, then closing it comes back here
        var inPack = server(p -> smenu(p).slotsOf("backpack/0").stream().map(x -> x.getItem().toString()).toList());
        run(() -> dev.convergence.nexus.client.adapter.PackUi.openOriginal(0));
        check("Backpacked's own screen opens", until(() -> mc.screen != null && !(mc.screen instanceof NexusScreen), 5000));
        settle();
        shot("07_backpacked_screen");
        var there = server(p -> p.containerMenu.slots.stream().filter(x -> x.container instanceof com.mrcrayfish.backpacked.inventory.BackpackInventory).map(x -> x.getItem().toString()).toList());
        check("it shows the same items (" + there.size() + ")", there.equals(inPack));
        if (SORTED) {
            var had = server(p -> p.containerMenu.slots.stream().mapToInt(x -> x.getItem().getCount()).sum());
            sorted("quick_dump");
            check("Sorted empties Backpacked's own screen", server(p -> p.containerMenu.slots.stream().filter(x -> x.container instanceof com.mrcrayfish.backpacked.inventory.BackpackInventory).noneMatch(Slot::hasItem)));
            sorted("quick_empty");
            sorted("sort_container");
            check("Sorted fills and sorts Backpacked's own screen, same count", server(p -> p.containerMenu.slots.stream().mapToInt(x -> x.getItem().getCount()).sum()).equals(had)
                    && server(p -> p.containerMenu.slots.stream().filter(x -> x.container instanceof com.mrcrayfish.backpacked.inventory.BackpackInventory).filter(Slot::hasItem).count()) > 1);
            shot("07_backpacked_sorted");
        }
        close();
        check("closing it returns to Nexus", until(() -> nexus() != null, 4000));
        settle();
        // take the backpack off and on again
        var kept = server(p -> smenu(p).slotsOf("backpack/0").stream().map(x -> x.getItem().toString()).toList());
        tab("equipment");
        int eq = start(NexusMenu.G_PACK_EQUIP);
        int hole = free();
        clickSlot(eq, 0);
        settle();
        check("taking it off removes the page", start("backpack/0") < 0);
        clickSlot(hole, 0);
        check("items stay inside the backpack: " + before.equals(server(NexusTest::census)), before.equals(server(NexusTest::census)));
        quick(find(pack()));
        settle();
        check("and are back when worn again", server(p -> smenu(p).group("backpack/0") != null && smenu(p).slotsOf("backpack/0").stream().map(x -> x.getItem().toString()).toList().equals(kept)));
        tab("backpack/0");
        sorted("quick_dump");
        check("in sync: " + desync(), desync().isEmpty());
    }

    /** Clicks inside the page, relative to its first row, scrolled to the top. */
    static void inPage(double x, double y, int b) {
        double[] o = client(() -> new double[]{nexus().getGuiLeft() + 108 + 7 + 2, nexus().getGuiTop() + 23 + 7});
        click(o[0] + x, o[1] + y, b);
        settle();
    }
    static volatile List<String> f3 = List.of();
    static List<String> f3() {
        f3 = List.of();
        run(() -> { if (!mc.getDebugOverlay().showDebugScreen()) mc.getDebugOverlay().toggleOverlay(); });
        sleep(700);
        return f3;
    }
    static boolean starts(List<String> l, String... any) { for (String a : any) if (l.stream().anyMatch(s -> s != null && s.startsWith(a) && !s.contains(": needs a "))) return true; return false; }
    static boolean equippedTool(dev.convergence.nexus.Tools.Tool t) { return server(p -> { int i = smenu(p).group(NexusMenu.G_TOOLS).start() + t.ordinal(); return smenu(p).slots.get(i).getItem().is(t.tag); }); }

    static void press(net.minecraft.client.KeyMapping k) { run(() -> net.minecraft.client.KeyMapping.click(k.getKey())); sleep(900); }

    static void switches(boolean dio, boolean io) {
        var all = dev.convergence.nexus.client.ClientConfig.OVERLAYS;
        press(dev.convergence.nexus.client.NexusClient.OVERLAYS);
        check("the key hides all overlays", !client(all::get) && !(dio && client(dev.convergence.nexus.client.tools.ToolHud::minimapShown))
                && !(io && client(() -> cc.cassian.immersiveoverlays.overlay.CompassOverlay.showX || cc.cassian.immersiveoverlays.overlay.ClockOverlay.showTime || cc.cassian.immersiveoverlays.overlay.TemperatureOverlay.showTemperature)));
        shot("94b_hud_all_off");
        press(dev.convergence.nexus.client.NexusClient.OVERLAYS);
        check("the key shows them again", client(all::get) && (!dio || client(dev.convergence.nexus.client.tools.ToolHud::minimapShown)));
        for (var t : dev.convergence.nexus.Tools.Tool.values()) {
            open(); tab("accessories");
            int i = start(NexusMenu.G_TOOLS) + t.ordinal();
            double[] at = client(() -> new double[]{nexus().getGuiLeft() + menu().slots.get(i).x + 14, nexus().getGuiTop() + menu().slots.get(i).y + 1});
            click(at[0], at[1], 0);
            check("switch turns the " + t.id + " overlay off", !client(() -> dev.convergence.nexus.client.tools.ToolHud.shown(t)) && client(() -> java.util.Arrays.stream(dev.convergence.nexus.Tools.Tool.values()).filter(dev.convergence.nexus.client.tools.ToolHud::shown).count()) == 6);
            if (t == dev.convergence.nexus.Tools.Tool.MAP) shot("94c_switch_off");
            if (t == dev.convergence.nexus.Tools.Tool.MAP || t == dev.convergence.nexus.Tools.Tool.WIND || t == dev.convergence.nexus.Tools.Tool.THERMOMETER) {
                close(); sleep(900);
                if (dio && t == dev.convergence.nexus.Tools.Tool.MAP) check("no minimap with the map overlay off", !client(dev.convergence.nexus.client.tools.ToolHud::minimapShown));
                shot("94d_without_" + t.id);
                open(); tab("accessories");
            }
            click(at[0], at[1], 0);
            check("and on again", client(() -> dev.convergence.nexus.client.tools.ToolHud.shown(t)));
            close();
        }
        sleep(1500);
    }

    static void tools() {
        boolean dio = ModList.get().isLoaded("diorama"), io = ModList.get().isLoaded("immersiveoverlays");
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.DebugText.class, e -> f3 = new java.util.ArrayList<>(e.getLeft()));
        srv(p -> p.getInventory().clearContent());
        if (ModList.get().isLoaded("curios")) {
            check("seven tool slots", client(() -> menu().group(NexusMenu.G_TOOLS) == null ? 0 : menu().group(NexusMenu.G_TOOLS).size()) == 7);
            check("tools are on the accessories page", tab("accessories") && client(() -> menu().slotsOf(NexusMenu.G_TOOLS).stream().allMatch(q -> q.x > -1000)));
            shot("90_tools_empty");
        } else check("no tool slots without Curios", client(() -> menu().group(NexusMenu.G_TOOLS)) == null);
        close();
        sleep(1500);
        List<String> l = f3();
        log("f3 bare: " + l);
        check("F3 hides position, biome and day", !starts(l, "XYZ: ", "Block: ", "Chunk: ", "Facing: ", "Biome: ", "Local Difficulty: "));
        shot("91_f3_bare");
        run(() -> mc.getDebugOverlay().toggleOverlay());
        sleep(500);
        if (dio) check("no minimap without a map", !client(dev.convergence.nexus.client.tools.ToolHud::minimapShown));
        shot("92_hud_bare");
        String[][] ids = {{"minecraft:compass"}, {"minecraft:filled_map", "minecraft:map"}, {"minecraft:clock"}, {"sereneseasons:calendar", "legendarysurvivaloverhaul:seasonal_calendar"},
                {"legendarysurvivaloverhaul:thermometer", "oreganized:thermometer"}, {"oreganized:speedometer", "create:speedometer"}, {"livingwind:wind_compass"}};
        List<dev.convergence.nexus.Tools.Tool> got = new java.util.ArrayList<>();
        for (var t : dev.convergence.nexus.Tools.Tool.values()) for (String id : ids[t.ordinal()]) {
            var key = net.minecraft.resources.ResourceLocation.parse(id);
            if (id.contains("filled") || !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(key)) continue;
            srv(p -> p.getInventory().add(item(id, 1)));
            got.add(t);
            break;
        }
        log("tools: " + got);
        for (var i : net.minecraft.core.registries.BuiltInRegistries.ITEM) for (var t : dev.convergence.nexus.Tools.Tool.values()) if (new ItemStack(i).is(t.tag)) log("fits " + t + ": " + i);
        sleep(600);
        check("carried tools count", client(() -> got.stream().allMatch(dev.convergence.nexus.client.tools.ToolHud::has)));
        open();
        if (ModList.get().isLoaded("curios")) {
            tab("accessories");
            var before = server(NexusTest::census);
            for (int i = NexusMenu.MAIN; i < NexusMenu.HOTBAR + 9; i++) if (!at(i).isEmpty()) quick(i);
            for (var t : got) check("shift-click equips the " + t.id, equippedTool(t));
            check("equipping keeps every item", before.equals(server(NexusTest::census)));
            int first = start(NexusMenu.G_TOOLS);
            srv(p -> p.getInventory().add(new ItemStack(Items.STONE, 5)));
            settle();
            clickSlot(find(Items.STONE), 0);
            clickSlot(first, 0);
            check("a tool slot refuses other items", sat(first).is(Items.COMPASS));
            clickSlot(free(), 0);
            check("in sync: " + desync(), desync().isEmpty());
            check("accessories no longer list tools", client(() -> menu().group(NexusMenu.G_CURIOS) == null || menu().slotsOf(NexusMenu.G_CURIOS).stream().noneMatch(s -> s.getItem().is(Items.COMPASS))));
            sleep(800);
            shot("93_tools_page");
            check("tools stay equipped and count", client(() -> got.stream().allMatch(dev.convergence.nexus.client.tools.ToolHud::has)));
        }
        close();
        sleep(1500);
        if (dio) check("the map turns the minimap on", client(dev.convergence.nexus.client.tools.ToolHud::minimapShown));
        if (dio) check("Diorama's own settings are untouched", client(() -> dev.diorama.Settings.get().gameTime == dev.diorama.Settings.GameTime.OFF && dev.diorama.Settings.get().coordinates && dev.diorama.Settings.get().compass));
        shot("94_hud_tools");
        if (ModList.get().isLoaded("curios")) switches(dio, io);
        l = f3();
        log("f3 tools: " + l);
        check("F3 shows position, biome and day again", starts(l, "XYZ: ") && starts(l, "Facing: ") && starts(l, "Biome: ") && starts(l, "Local Difficulty: "));
        shot("95_f3_tools");
        run(() -> mc.getDebugOverlay().toggleOverlay());
        for (var t : got) log(t.id + " reads " + client(() -> { var c = dev.convergence.nexus.client.tools.Readings.of(mc.player, t); return c == null ? "nothing" : c.getString(); }));
        check("every tool has a reading", client(() -> got.stream().allMatch(t -> dev.convergence.nexus.client.tools.Readings.of(mc.player, t) != null)));
        if (ModList.get().isLoaded("curios")) {
            open(); tab("accessories");
            int map = start(NexusMenu.G_TOOLS) + 1;
            quick(map);
            check("shift-click takes a tool out", sat(map).isEmpty() && find(Items.MAP) >= 0);
            int gone = find(Items.MAP);
            run(() -> raw(gone, 0, ClickType.THROW));
            settle();
            close();
            sleep(2500);
            srv(p -> { p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(16)).forEach(e -> e.discard()); p.getInventory().clearOrCountMatchingItems(s -> s.is(Items.MAP), -1, p.inventoryMenu.getCraftSlots()); });
            sleep(1000);
            if (io) check("Immersive Overlays shows equipped tools", client(() -> cc.cassian.immersiveoverlays.overlay.CompassOverlay.showX && cc.cassian.immersiveoverlays.overlay.ClockOverlay.showTime));
            shot("96_hud_no_map");
            srv(p -> p.setGameMode(GameType.CREATIVE));
            sleep(1200);
            check("creative mode is exempt", starts(f3(), "Biome: "));
            run(() -> mc.getDebugOverlay().toggleOverlay());
            srv(p -> p.setGameMode(GameType.SURVIVAL));
            sleep(600);
        }
        if (ModList.get().isLoaded("thaumaturge")) {
            srv(p -> { com.leclowndu93150.thaumaturge.api.warp.WarpHelper.addWarp(p, 3, com.leclowndu93150.thaumaturge.api.warp.WarpType.PERMANENT);
                com.leclowndu93150.thaumaturge.api.warp.WarpHelper.addWarp(p, 12, com.leclowndu93150.thaumaturge.api.warp.WarpType.TEMPORARY); });
            open(); tab("magic");
            run(() -> { var pg = nexus().currentPage(); while (pg.scroll(nexus(), -1)) {} for (int i = 0; i < 3; i++) pg.scroll(nexus(), 1); });
            sleep(500);
            shot("97_thaumaturge");
        }
        if (ModList.get().isLoaded("legendarysurvivaloverhaul")) {
            if (nexus() == null) open();
            tab("survival");
            srv(p -> { for (var b : new sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum[]{sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.LEFT_ARM, sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.RIGHT_FOOT})
                sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.hurtBodyPart(p, b, 3f); });
            sleep(1500);
            shot("98_body_hurt");
            run(() -> { var pg = nexus().currentPage(); while (pg.scroll(nexus(), -1)) {} });
            sleep(300);
            shot("99_survival_bars");
        }
        if (nexus() == null) open();
    }

    static void body() {
        var parts = sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.values();
        var arm = sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.LEFT_ARM;
        var chest = sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.CHEST;
        log("body damage on: " + sfiomn.legendarysurvivaloverhaul.config.Config.Baked.localizedBodyDamageEnabled);
        List<net.minecraft.world.item.Item> heals = net.minecraft.core.registries.BuiltInRegistries.ITEM.stream().filter(i -> dev.convergence.nexus.module.SurvivalModule.healing(new ItemStack(i)) != null).toList();
        for (var i : heals) log("heals: " + i + " parts " + dev.convergence.nexus.module.SurvivalModule.healing(new ItemStack(i)).healingCharges);
        check("the mod has healing items", !heals.isEmpty());
        var one = heals.stream().filter(i -> dev.convergence.nexus.module.SurvivalModule.healing(new ItemStack(i)).healingCharges > 0).findFirst().orElseThrow();
        int charges = dev.convergence.nexus.module.SurvivalModule.healing(new ItemStack(one)).healingCharges;
        sfiomn.legendarysurvivaloverhaul.config.Config.Baked.proportionalLimbRegenTickRate = 0; // limbs also recover by themselves
        tab("survival");
        shot("80_body_none");
        check("body health is set up", until(() -> server(p -> sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.getMaxHealth(p, arm)) > 0, 5000));
        srv(p -> { p.getInventory().add(new ItemStack(one, 3)); for (var b : new Object[]{arm, chest}) sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.hurtBodyPart(p, (sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum) b, 2f); });
        sleep(1500);
        check("wounds reach the client", client(() -> sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.getHealthRatio(mc.player, arm)) < 1f);
        java.util.function.IntSupplier left = () -> server(p -> p.getInventory().countItem(one));
        inPage(66 + 40, 69, 0);
        check("nothing is used without choosing a part", left.getAsInt() == 3);
        inPage(13, 32, 0);
        shot("81_body_picked");
        inPage(66 + 40, 69, 0);
        sleep(400);
        check("one item is used", left.getAsInt() == 2);
        check("only the chosen part heals", server(p -> sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.getTotalRemainingHealing(p, arm)) > 0
                && server(p -> sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.getTotalRemainingHealing(p, chest)) == 0);
        shot("82_body_healing");
        // requests that must be refused
        sleep(1300);
        int slot = server(p -> { for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).is(one)) return i; return -1; });
        for (int[] bad : new int[][]{{slot, 99}, {slot, -1}, {slot}, {-1, 3}, {999, 3}, {38, 3}, {0, 3}, {slot, 0, 1, 2, 3, 4, 5, 6, 7}}) {
            var d = new net.minecraft.nbt.CompoundTag(); d.putInt("slot", bad[0]); d.putIntArray("parts", java.util.Arrays.copyOfRange(bad, 1, bad.length));
            if (bad.length > 5 && charges > 1) continue;
            run(() -> PacketDistributor.sendToServer(new Net.Data(menu().containerId, "body_heal", NexusMenu.G_MAIN, d)));
        }
        settle();
        int now = left.getAsInt();
        check("bad requests use nothing (" + now + ")", now == 2 || bodyOnlyChest(charges, now));
        var d = new net.minecraft.nbt.CompoundTag(); d.putInt("slot", slot); d.putIntArray("parts", new int[]{chest.ordinal()});
        srv(p -> sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil.hurtBodyPart(p, chest, 4f));
        sleep(1300);
        int before = left.getAsInt();
        run(() -> { for (int i = 0; i < 5; i++) PacketDistributor.sendToServer(new Net.Data(menu().containerId, "body_heal", NexusMenu.G_MAIN, d)); });
        settle();
        check("five requests at once use one item (" + before + " -> " + left.getAsInt() + ")", before - left.getAsInt() == 1);
        check("in sync: " + desync(), desync().isEmpty());
        close();
        run(() -> sfiomn.legendarysurvivaloverhaul.client.ClientHooks.openBodyHealthScreen(mc.player));
        check("the body key leads to Nexus", until(() -> nexus() != null && nexus().currentPage().id.equals("survival"), 4000));
        settle();
        check("no adapter failed: " + dev.convergence.nexus.client.adapter.Adapters.failures(), dev.convergence.nexus.client.adapter.Adapters.failures().isEmpty());
    }
    /** With one use per item the over-long list keeps only wounded parts, which is a valid request. */
    static boolean bodyOnlyChest(int charges, int now) { return charges == 1 && now == 1; }

    static void skills() {
        var c = com.tyzsskills.impl.client.cache.ClientCache.get();
        run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.CONFIRM_SKILLS, false)); // the question has its own test, SkillAsk
        tab("skills");
        shot("85_skills");
        srv(p -> com.tyzsskills.impl.server.sp.SpManager.tryAddSp(p, 200));
        sleep(500);
        int sp = client(() -> c.METADATA.getSp());
        log("skills " + c.SKILLS.getAllSkills().size() + " categories " + c.SKILLS.getAllCategories().stream().map(k -> k.id()).toList() + " spells " + c.SPELLS.getAllSpells().size() + " points " + sp);
        check("points arrive", sp >= 200);
        int rows = (client(() -> c.SKILLS.getAllCategories().size() + (com.tyzsskills.Settings.Server.USE_SPELLS.get() && !c.SPELLS.getAllSpells().isEmpty() ? 1 : 0)) + 7) / 8;
        double y = 18 + 10 + rows * 19 + 3 + 1 + 9;
        java.util.function.IntSupplier owned = () -> client(() -> c.SKILLS.getOwnedSkills().values().stream().mapToInt(Integer::intValue).sum());
        int o = owned.getAsInt();
        inPage(9, y, 0);
        check("the first click spends nothing", client(() -> c.METADATA.getSp()) == sp && owned.getAsInt() == o);
        shot("86_skill_selected");
        inPage(9, y, 0);
        sleep(400);
        var bought = client(() -> c.SKILLS.getOwnedSkills().keySet().stream().findFirst().orElse(null));
        check("the second click buys " + bought, owned.getAsInt() == o + 1 && client(() -> c.METADATA.getSp()) < sp);
        check("the server agrees", server(p -> com.tyzsskills.impl.server.skills.SkillManager.getSkillLevel(p, com.tyzsskills.impl.server.skills.SkillManager.getSkill(bought))) == 1
                && server(p -> com.tyzsskills.impl.server.sp.SpManager.getSP(p)).equals(client(() -> c.METADATA.getSp())));
        shot("87_skill_bought");
        check("the bought skill stays under the pointer", client(() -> chosenSkill()).equals(bought));
        inPage(9, y, 0);
        sleep(400);
        check("a third click buys the next level", owned.getAsInt() == o + 2);
        boolean refund = client(() -> com.tyzsskills.Settings.Server.REFUND_SYSTEM.get() && c.SKILLS.getSkill(bought).isRefundable());
        for (int k = 0; k < 2; k++) { inPage(9, y, 1); sleep(400); }
        check("right-click refunds, if allowed (" + refund + ")", owned.getAsInt() == (refund ? o : o + 2)
                && server(p -> com.tyzsskills.impl.server.skills.SkillManager.getSkillLevel(p, com.tyzsskills.impl.server.skills.SkillManager.getSkill(bought))) == (refund ? 0 : 2));
        // the pack has spells turned off; the page must work with them on as well
        log("spells on in this pack: " + client(() -> com.tyzsskills.Settings.Server.USE_SPELLS.get()));
        srv(p -> { com.tyzsskills.Settings.Server.USE_SPELLS.set(true); com.tyzsskills.Settings.Server.BASE_SPELL_SLOTS.set(3); });
        sleep(700);
        // every category
        int n = client(() -> c.SKILLS.getAllCategories().size()) + (client(() -> com.tyzsskills.Settings.Server.USE_SPELLS.get() && !c.SPELLS.getAllSpells().isEmpty()) ? 1 : 0);
        for (int i = 0; i < n; i++) { inPage(9 + i % 8 * 19, 18 + 10 + 1 + 9 + i / 8 * 19, 0); if (i == n - 1) shot("88_last_category"); }
        if (client(() -> com.tyzsskills.Settings.Server.USE_SPELLS.get() && !c.SPELLS.getAllSpells().isEmpty())) {
            inPage(9, y, 0); inPage(9, y, 0); sleep(300);
            check("a spell can be bought", client(() -> !c.SPELLS.getAllPurchasedSpells().isEmpty()) && server(p -> true));
            int sr = (c.SPELLS.getAllSpells().size() + 7) / 8;
            if (c.SPELLS.getMaxSlots() > 0) {
                double sy = y + sr * 19 + 3 + 11 + 1;
                if (sy > 88) { run(() -> { for (int i = 0; i < 3; i++) mc.screen.mouseScrolled(nexus().getGuiLeft() + 180, nexus().getGuiTop() + 60, 0, -1); }); sy -= 36; }
                inPage(9, sy, 0); sleep(300);
                check("and placed in a slot", client(() -> !c.SPELLS.getSlots().isEmpty()));
                shot("89_spell");
                inPage(9, sy, 1); sleep(300);
                check("and taken out again", client(() -> c.SPELLS.getSlots().isEmpty()));
            }
        }
        check("no adapter failed: " + dev.convergence.nexus.client.adapter.Adapters.failures(), dev.convergence.nexus.client.adapter.Adapters.failures().isEmpty());
        close();
        run(() -> mc.setScreen(Tree.make()));
        check("the skill key leads to Nexus", until(() -> nexus() != null && nexus().currentPage().id.equals("skills"), 4000));
        settle();
        run(() -> dev.convergence.nexus.client.NexusClient.launch(() -> mc.setScreen(Tree.make())));
        check("the button still opens the mod's own tree", until(() -> mc.screen instanceof com.tyzsskills.impl.client.screen.MainMenu, 2000));
        press(256);
        if (client(() -> !(mc.screen instanceof NexusScreen)) && client(() -> mc.screen != null)) close();
        check("and closing it returns", until(() -> nexus() != null, 4000));
    }
    /** Apart, because Java loads this screen when it checks the class around it. */
    static final class Tree { static net.minecraft.client.gui.screens.Screen make() { return new com.tyzsskills.impl.client.screen.MainMenu(); } }
    static String chosenSkill() { try { var f = Class.forName("dev.convergence.nexus.client.adapter.TyzAdapter").getDeclaredField("chosen"); f.setAccessible(true); return (String) f.get(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }

    static ItemStack worn() { return server(p -> com.mrcrayfish.backpacked.BackpackHelper.getBackpackStack(p, 0).copy()); }
    static com.mrcrayfish.backpacked.common.augment.Augments augments() { return com.mrcrayfish.backpacked.common.augment.Augments.get(worn()); }
    /** Clicks inside the left pane, relative to its corner. */
    static void inPane(double x, double y) { double[] o = client(() -> new double[]{nexus().getGuiLeft(), nexus().getGuiTop() + 23}); click(o[0] + x, o[1] + y, 0); settle(); }
    static boolean popup() { return client(() -> { try { var f = NexusScreen.class.getDeclaredField("packPane"); f.setAccessible(true); return ((dev.convergence.nexus.client.adapter.PackUi.Pane) f.get(nexus())).popup() != null; } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
    static void press(int key) { run(() -> mc.screen.keyPressed(key, 0, 0)); settle(); }

    static void packPane() {
        quick(find(pack()));
        settle();
        tab("backpack/0");
        var before = server(NexusTest::census);
        pane(client(() -> menu().group(NexusMenu.G_CURIOS) != null) ? 4 : 3);
        shot("70_pack_pane");
        // name
        inPane(40, 15);
        run(() -> { for (char c : "Ore bag".toCharArray()) mc.screen.charTyped(c, 0); });
        press(257);
        check("a backpack can be named", worn().getHoverName().getString().equals("Ore bag"));
        check("the name reaches the client", client(() -> menu().slotsOf(NexusMenu.G_PACK_EQUIP).get(0).getItem().getHoverName().getString()).equals("Ore bag"));
        check("typing did not close the screen", client(() -> nexus() != null));
        // bay
        int bays = client(() -> dev.convergence.nexus.module.BackpackedModule.bayCount(menu().slotsOf(NexusMenu.G_PACK_EQUIP).get(0).getItem()));
        int h = client(() -> 54 + 14 + 14 + 14 + rowsOf() * 18), rh = Math.clamp((h - 78) / Math.max(1, bays), 19, 24);
        log("bays " + bays + " pane " + h + " row " + rh);
        int lv = server(p -> p.experienceLevel);
        if (!com.mrcrayfish.backpacked.BackpackHelper.getUnlockableAugmentBays(worn()).isUnlocked(0)) inPane(16, 38 + 9);
        check("a bay can be unlocked (levels " + lv + " -> " + server(p -> p.experienceLevel) + ")", com.mrcrayfish.backpacked.BackpackHelper.getUnlockableAugmentBays(worn()).isUnlocked(0) && server(p -> p.experienceLevel) < lv);
        // every augment in turn, with its options popup
        var types = client(() -> com.mrcrayfish.backpacked.common.augment.AugmentType.stream().sorted().filter(a -> !com.mrcrayfish.backpacked.Config.getDisabledAugments().contains(a.id())).toList());
        int rows = Math.max(1, (h - 8 - 38) / 21);
        for (int i = types.size() - 1; i >= 0; i--) {
            var type = types.get(i);
            inPane(16, 38 + 9);
            if (i == types.size() - 1) shot("71_choose");
            int scroll = Math.max(0, i / 4 - rows + 1);
            for (int k = 0; k < scroll; k++) run(() -> mc.screen.mouseScrolled(nexus().getGuiLeft() + 40, nexus().getGuiTop() + 90, 0, -1));
            inPane(10 + i % 4 * 21 + 9, 38 + (i / 4 - scroll) * 21 + 9);
            sleep(200);
            check("augment " + type.id().getPath(), augments().firstAugment().type() == type);
            if (!client(() -> com.mrcrayfish.backpacked.client.augment.AugmentSettingsFactories.hasFactory((com.mrcrayfish.backpacked.common.augment.AugmentType) type))) continue;
            inPane(102 - 18 + 5, 38 + 14);
            check("options of " + type.id().getPath(), popup());
            sleep(400);
            shot("72_options_" + type.id().getPath());
            // press everything in the popup once: nothing may break, and changes must arrive on the server
            var was = augments().firstAugment();
            int n = client(() -> popupChildren().size());
            for (int k = 0; k < n; k++) {
                int j = k;
                run(() -> { if (popupChildren().size() > j && popupChildren().get(j) instanceof net.minecraft.client.gui.components.AbstractWidget w && w.active) { double x = w.getX() + w.getWidth() / 2.0, y = w.getY() + w.getHeight() / 2.0; mc.screen.mouseClicked(x, y, 0); mc.screen.mouseReleased(x, y, 0); } });
                sleep(60);
                if (client(() -> popupChildren().size()) != n && popup()) press(256); // a list opened from it
                if (!popup()) break;
            }
            settle();
            log("options " + type.id().getPath() + (was.equals(augments().firstAugment()) ? " unchanged" : " changed on the server"));
            for (int k = 0; k < 4 && popup(); k++) press(256);
            check("Esc closes only the popup", client(() -> nexus() != null) && !popup());
        }
        var last = types.get(types.size() - 1);
        inPane(16, 38 + 9);
        int li = types.size() - 1, sc = Math.max(0, li / 4 - rows + 1);
        for (int k = 0; k < sc; k++) run(() -> mc.screen.mouseScrolled(nexus().getGuiLeft() + 40, nexus().getGuiTop() + 90, 0, -1));
        inPane(10 + li % 4 * 21 + 9, 38 + (li / 4 - sc) * 21 + 9);
        inPane(102 - 18 + 5, 38 + 4);
        check("an augment can be turned off", !augments().firstState() && augments().firstAugment().type() == last);
        shot("73_off");
        check("client shows the same augments", client(() -> com.mrcrayfish.backpacked.common.augment.Augments.get(menu().slotsOf(NexusMenu.G_PACK_EQUIP).get(0).getItem())).equals(augments()));
        // requests that must be refused
        for (String bad : new String[]{"pack_augment", "pack_state", "pack_options", "pack_bay", "pack_shelf", "pack_name", "pack_x"}) for (int pos : new int[]{-1, 3, 99}) {
            var d = new net.minecraft.nbt.CompoundTag(); d.putInt("pos", pos); d.putString("type", "nope:nope"); d.putString("name", "x".repeat(80));
            run(() -> { PacketDistributor.sendToServer(new Net.Data(menu().containerId, bad, "backpack/0", d)); PacketDistributor.sendToServer(new Net.Data(menu().containerId, bad, "backpack/77", d)); });
        }
        settle();
        check("bad requests change nothing", worn().getHoverName().getString().equals("Ore bag") && augments().firstAugment().type() == last && client(() -> nexus() != null));
        // customization and back
        inPane(50, h - 40 + 9);
        check("customize stays in Nexus", client(() -> nexus() != null));
        settle();
        shot("74_looks");
        check("the server says how far the locked looks are", client(() -> !menu().looks.isEmpty()));
        var looksBefore = look();
        inPane(50, h - 31 + 5);
        check("particles switch", look().showEffects() != looksBefore.showEffects());
        inPane(50, h - 19 + 5);
        check("elytra switch", look().showWithElytra() != looksBefore.showWithElytra());
        srv(p -> com.mrcrayfish.backpacked.common.backpack.BackpackManager.instance().unlockBackpack(p, ResourceLocation.parse("backpacked:rocket")));
        settle();
        inPane(20, 30); // back
        inPane(50, h - 40 + 9);
        shot("75_looks_unlocked");
        for (int k = 0; k < 4; k++) inPane(8 + k * 21 + 10, 38 + 10);
        check("an unlocked look can be chosen: " + look(), look().cosmetic().isPresent());
        var chosen = look();
        inPane(18, 38 + 21 + 10); // unlocked looks come first, and there are four of them
        check("a locked look cannot be chosen", look().equals(chosen));
        shot("76_looks_locked");
        press(256);
        check("Esc leaves the looks, not Nexus", client(() -> nexus() != null));
        // more equip slots, if the pack has them locked
        tab("equipment");
        int eq = start(NexusMenu.G_PACK_EQUIP), worn = client(() -> menu().group(NexusMenu.G_PACK_EQUIP).size());
        int locked = client(() -> { for (int k = eq; k < eq + worn; k++) if (!menu().slots.get(k).isActive()) return k; return -1; });
        log("equip slots " + worn + ", first locked " + locked);
        if (locked >= 0) {
            srv(p -> p.giveExperienceLevels(100));
            settle();
            double[] q = client(() -> { Slot x = menu().slots.get(locked); return new double[]{nexus().getGuiLeft() + x.x + 8, nexus().getGuiTop() + x.y + 8}; });
            hover(q[0], q[1]);
            shot("77_equip_locked");
            click(q[0], q[1], 0);
            settle();
            check("a backpack slot can be unlocked here", client(() -> menu().slots.get(locked).isActive()));
        }
        // Backpacked's keys
        close();
        for (var k : new net.minecraft.client.KeyMapping[]{com.mrcrayfish.backpacked.client.Keys.KEY_BACKPACK, com.mrcrayfish.backpacked.client.Keys.KEY_MANAGEMENT}) {
            boolean pk = k == com.mrcrayfish.backpacked.client.Keys.KEY_BACKPACK;
            run(() -> { net.minecraft.client.KeyMapping.click(k.getKey()); k.setDown(true); if (k == com.mrcrayfish.backpacked.client.Keys.KEY_MANAGEMENT) k.setKeyModifierAndCode(net.neoforged.neoforge.client.settings.KeyModifier.NONE, k.getKey()); net.minecraft.client.KeyMapping.resetMapping(); net.minecraft.client.KeyMapping.click(k.getKey()); k.setDown(true); net.neoforged.neoforge.client.ClientHooks.onKeyInput(k.getKey().getValue(), 0, 1, 0); k.setDown(false); });
            check((pk ? "backpack" : "management") + " key opens Nexus", until(() -> nexus() != null && nexus().currentPage().id.equals(pk ? "backpack/0" : "equipment"), 4000));
            settle();
            check("only one screen answered", client(() -> nexus() != null && menu() != null));
            close();
        }
        // a screen opened by the server for the own backpack
        run(() -> com.mrcrayfish.backpacked.network.Network.getPlay().sendToServer(new com.mrcrayfish.backpacked.network.message.MessageOpenBackpack(0)));
        check("Backpacked's screen is replaced", until(() -> nexus() != null && menu() != null, 4000));
        settle();
        check("server agrees", server(p -> p.containerMenu instanceof NexusMenu));
        run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.BACKPACKED, false));
        close();
        run(() -> com.mrcrayfish.backpacked.network.Network.getPlay().sendToServer(new com.mrcrayfish.backpacked.network.message.MessageOpenBackpack(0)));
        check("with the setting off it opens as before", until(() -> mc.screen instanceof com.mrcrayfish.backpacked.client.gui.screen.inventory.BackpackScreen, 4000));
        run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.BACKPACKED, true));
        close();
        open(); settle();
        var after = server(NexusTest::census);
        after.computeIfPresent("minecraft:oak_wood", (k, n) -> n / 3 * 4); // the crafting augment makes 3 of 4 logs
        check("no item was lost: " + before + " / " + after, before.values().stream().mapToInt(x -> x).sum() == after.values().stream().mapToInt(x -> x).sum());
        check("in sync: " + desync(), desync().isEmpty());
    }
    static com.mrcrayfish.backpacked.common.backpack.CosmeticProperties look() {
        return worn().getOrDefault(com.mrcrayfish.backpacked.core.ModDataComponents.COSMETIC_PROPERTIES.get(), com.mrcrayfish.backpacked.common.backpack.CosmeticProperties.DEFAULT);
    }
    static int rowsOf() { try { var f = NexusScreen.class.getDeclaredField("rows"); f.setAccessible(true); return f.getInt(nexus()); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
    static List<? extends net.minecraft.client.gui.components.events.GuiEventListener> popupChildren() {
        try { var f = NexusScreen.class.getDeclaredField("packPane"); f.setAccessible(true); var c = ((dev.convergence.nexus.client.adapter.PackUi.Pane) f.get(nexus())).popup(); return c == null ? List.of() : c.children(); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    static void craft() {
        tab("equipment");
        pane(2);
        int logs = find(Items.OAK_LOG);
        check("3x3 is closed without a crafting table", client(() -> !menu().craftCellOpen(8) && menu().slots.get(NexusMenu.CRAFT + 8).x < -1000));
        shot("08_craft_2x2");
        clickSlot(logs, 0);
        clickSlot(NexusMenu.CRAFT, 1);
        clickSlot(logs, 0);
        check("planks are offered", sat(NexusMenu.RESULT).is(Items.OAK_PLANKS));
        check("result reaches the client", at(NexusMenu.RESULT).is(Items.OAK_PLANKS));
        quick(NexusMenu.RESULT);
        check("shift-click crafts", server(p -> p.getInventory().countItem(Items.OAK_PLANKS)) == 4 && server(p -> smenu(p).slots.get(NexusMenu.CRAFT).getItem().isEmpty()));
        srv(p -> p.getInventory().add(new ItemStack(Items.CRAFTING_TABLE)));
        sleep(700);
        check("a crafting table opens the 3x3 grid", client(() -> menu().slots.get(NexusMenu.CRAFT + 8).x > -1000));
        if (ModList.get().isLoaded("emi")) Emi.test();
        shot("09_craft_3x3");
        clickSlot(find(Items.OAK_LOG), 0);
        clickSlot(NexusMenu.CRAFT + 8, 0);
        int n = server(p -> p.getInventory().countItem(Items.OAK_LOG));
        close();
        check("closing gives crafting items back", server(p -> p.getInventory().countItem(Items.OAK_LOG)) > n);
        open();
        clickSlot(find(Items.OAK_LOG), 0);
        close();
        check("closing with an item on the cursor keeps it", server(p -> p.getInventory().countItem(Items.OAK_LOG)) > 0);
        open();
        pane(0);
    }

    static final class Emi {
        static void test() {
            until(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipe(ResourceLocation.parse("minecraft:chest")) != null, 30000);
            var r = dev.emi.emi.api.EmiApi.getRecipeManager().getRecipe(ResourceLocation.parse("minecraft:chest"));
            srv(p -> p.getInventory().add(new ItemStack(Items.OAK_PLANKS, 12)));
            settle();
            boolean ok = client(() -> {
                var hs = dev.emi.emi.registry.EmiRecipeFiller.getAllHandlers(nexus());
                for (var h : hs) {
                    var inv = h.getInventory(nexus());
                    var c = new dev.emi.emi.api.recipe.handler.EmiCraftContext<>(nexus(), inv, dev.emi.emi.api.recipe.handler.EmiCraftContext.Type.FILL_BUTTON);
                    if (h.supportsRecipe(r) && h.canCraft(r, c)) return h.craft(r, c);
                }
                return false;
            });
            sleep(700);
            run(() -> { if (nexus() == null && mc.screen != null) mc.screen.onClose(); });
            settle();
            check("EMI fills the grid with a chest recipe", ok && sat(NexusMenu.RESULT).is(Items.CHEST));
            quick(NexusMenu.RESULT);
        }
    }

    static void locks() {
        int d = find(Items.DIAMOND), inv = client(() -> menu().slots.get(d).getContainerSlot());
        act("lock", "", inv);
        check("lock reaches the client", client(() -> Locks.locked(mc.player, inv)));
        clickSlot(d, 0);
        check("a locked stack cannot be picked up", client(() -> menu().getCarried().isEmpty()) && server(p -> smenu(p).getCarried().isEmpty()));
        quick(d);
        run(() -> raw(d, 1, ClickType.THROW));
        run(() -> raw(d, 3, ClickType.SWAP));
        settle();
        if (inv < 9) run(() -> raw(NexusMenu.MAIN, inv, ClickType.SWAP));
        sorted("sort_inventory");
        act("rotate", "", 1);
        if (start("backpack/0") >= 0) { tab("backpack/0"); sorted("quick_empty"); }
        check("nothing moves a locked stack", sat(d).is(Items.DIAMOND) && sat(d).getCount() == 5);
        if (start("backpack/0") >= 0) { sorted("quick_dump"); tab("equipment"); }
        shot("10_locked");
    }

    static void trash() {
        srv(p -> { p.getInventory().add(new ItemStack(Items.DIRT, 7)); });
        settle();
        int d = find(Items.DIRT);
        clickSlot(d, 0);
        clickSlot(NexusMenu.TRASH, 0);
        check("trash keeps the last stack", sat(NexusMenu.TRASH).is(Items.DIRT) && server(p -> p.getInventory().countItem(Items.DIRT)) == 0);
        clickSlot(NexusMenu.TRASH, 0);
        clickSlot(d, 0);
        check("it can be taken back out", server(p -> p.getInventory().countItem(Items.DIRT)) == 7);
        clickSlot(d, 0);
        clickSlot(NexusMenu.TRASH, 0);
    }

    static void themes() {
        tab("equipment");
        hover(5, 5);
        for (var t : ClientConfig.Theme.values()) {
            run(() -> ClientConfig.set(ClientConfig.THEME, t));
            String n = t.name().toLowerCase();
            tab(start("backpack/0") >= 0 ? "backpack/0" : "equipment");
            shot("20_theme_" + n);
        }
        run(() -> ClientConfig.set(ClientConfig.THEME, ClientConfig.Theme.DARK));
    }

    static void pages() {
        for (String id : ClientConfig.order()) {
            if (id.equals("backpacks")) continue;
            boolean has = tab(id);
            boolean want = switch (id) { case "equipment" -> true; case "accessories" -> start(NexusMenu.G_CURIOS) >= 0; case "books" -> start(NexusMenu.G_BOOKS) >= 0; default -> Adapters.available(id); };
            check("tab " + id + (want ? " is there" : " is left out"), has == want);
            if (has) { sleep(400); shot("30_page_" + id); }
        }
        check("no failed panels: " + Adapters.failures(), Adapters.failures().isEmpty());
        pane(1);
        run(() -> { for (char c : "stone".toCharArray()) nexus().charTyped(c, 0); });
        sleep(700);
        shot("31_search");
        run(() -> { for (int i = 0; i < 5; i++) nexus().keyPressed(259, 0, 0); });
        pane(3);
        shot("32_accessories_pane");
        run(() -> ClientConfig.set(ClientConfig.PREVIEW, ClientConfig.Preview.ALWAYS));
        pane(0);
        int d = find(Items.DIAMOND);
        double[] q = client(() -> { Slot x = menu().slots.get(d); return new double[]{nexus().getGuiLeft() + x.x + 8, nexus().getGuiTop() + x.y + 8}; });
        hover(q[0], q[1]);
        shot("33_preview");
        run(() -> ClientConfig.set(ClientConfig.PREVIEW, ClientConfig.Preview.SHIFT));
        hover(5, 5);
        double scale = client(() -> mc.getWindow().getGuiScale());
        close();
        run(() -> ClientConfig.set(ClientConfig.SCALE, 2));
        open();
        check("own GUI scale while open", client(() -> mc.getWindow().getGuiScale()) == 2);
        shot("34_scale2");
        close();
        check("game scale is back after closing", client(() -> mc.getWindow().getGuiScale()) == scale);
        run(() -> { ClientConfig.set(ClientConfig.SCALE, 0); ClientConfig.set(ClientConfig.OFFSET_X, 40); ClientConfig.set(ClientConfig.ROWS, 9); });
        open();
        shot("35_rows9_moved");
        close();
        run(() -> { ClientConfig.set(ClientConfig.OFFSET_X, 0); ClientConfig.set(ClientConfig.ROWS, 5); ClientConfig.toggle(ClientConfig.HIDDEN, "storage"); });
        open();
        check("a tab can be turned off", !tab("storage"));
        run(() -> ClientConfig.toggle(ClientConfig.HIDDEN, "storage"));
    }

    static void settings() {
        double[] p = client(() -> new double[]{nexus().getGuiLeft() + 288 + 11, nexus().getGuiTop() + 10});
        click(p[0], p[1], 0);
        check("settings open", until(() -> mc.screen instanceof SettingsScreen, 3000));
        for (int i = 0; i < 6; i++) {
            int n = i;
            double[] q = client(() -> new double[]{(mc.screen.width - 300) / 2 + 30, (mc.screen.height - Math.min(mc.screen.height - 12, 226)) / 2 + 26 + n * 20 + 9});
            click(q[0], q[1], 0);
            shot("40_settings_" + i);
        }
        double[] th = client(() -> new double[]{(mc.screen.width - 300) / 2 + 30, (mc.screen.height - Math.min(mc.screen.height - 12, 226)) / 2 + 35});
        click(th[0], th[1], 0);
        for (int i = 0; i < 2; i++) click(th[0] + 220, th[1], 0);
        check("theme changes in the settings", ClientConfig.get(ClientConfig.THEME) == ClientConfig.Theme.TRANSPARENT);
        shot("41_settings_transparent");
        run(() -> ClientConfig.set(ClientConfig.THEME, ClientConfig.Theme.DARK));
        close();
        check("back in Nexus after the settings", until(() -> nexus() != null, 4000));
        settle();
        run(() -> dev.convergence.nexus.client.NexusClient.openVanilla());
        check("vanilla inventory stays reachable", until(() -> mc.screen instanceof InventoryScreen, 3000));
        settle();
        close();
        open();
    }

    /** Every button of every panel is pressed once; it must not crash, and what it opens must close again. */
    static void screens() {
        srv(p -> { if (ModList.get().isLoaded("thaumaturge")) p.getInventory().add(item("thaumaturge:thaumonomicon", 1));
            if (ModList.get().isLoaded("occultism")) p.getInventory().add(item("occultism:satchel", 1)); });
        settle();
        for (String id : new String[]{"magic", "skills", "survival", "quests", "travel", "reference"}) {
            if (nexus() == null && !open()) { check("Nexus opens again before " + id, false); return; }
            if (!tab(id)) continue;
            sleep(500);
            List<net.minecraft.network.chat.Component> names = client(() -> buttons().stream().map(b -> b.label()).toList());
            for (int i = 0; i < names.size(); i++) {
                int n = i;
                if (nexus() == null) { until(() -> nexus() != null, 3000); if (nexus() == null) open(); tab(id); sleep(300); }
                var b = client(() -> { var l = buttons(); return n < l.size() ? l.get(n) : null; });
                if (b == null || !b.enabled()) { log("INFO " + id + " / " + names.get(i).getString() + ": disabled"); continue; }
                Throwable[] err = new Throwable[1];
                run(() -> { try { b.click().run(); } catch (Throwable t) { err[0] = t; } });
                sleep(1200);
                String now = client(() -> mc.screen == null ? "none" : mc.screen.getClass().getSimpleName());
                check(id + " / " + names.get(i).getString() + " -> " + now + (err[0] == null ? "" : " " + err[0]), err[0] == null && !now.equals("none"));
                if (nexus() == null) { shot("50_" + id + "_" + i); for (int k = 0; k < 4 && nexus() == null; k++) { run(() -> { if (mc.screen != null && !mc.screen.keyPressed(256, 1, 0)) mc.screen.onClose(); }); sleep(600); } }
            }
        }
        until(() -> nexus() != null, 3000);
        if (nexus() == null) open();
    }
    static List<dev.convergence.nexus.client.page.PageBuilder.Button> buttons() {
        try {
            var f = nexus().currentPage().getClass().getDeclaredField("rows");
            f.setAccessible(true);
            return ((dev.convergence.nexus.client.page.PageBuilder) f.get(nexus().currentPage())).allButtons();
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    static void fuzz(boolean packs) {
        close();
        srv(p -> {
            if (packs) p.getInventory().add(item("backpacked:backpack", 1));
            p.getInventory().add(new ItemStack(Items.ENDER_PEARL, 16));
            p.getInventory().add(new ItemStack(Items.GOLDEN_SWORD));
        });
        sleep(300);
        open();
        if (packs) tab("backpack/0");
        Random r = new Random(7);
        var before = server(NexusTest::census);
        for (int round = 0; round < 40; round++) {
            for (int k = 0; k < 25; k++) {
                run(() -> {
                    int n = menu().slots.size();
                    int slot;
                    do slot = r.nextInt(n); while (slot == NexusMenu.RESULT || slot == NexusMenu.TRASH);
                    switch (r.nextInt(12)) {
                        case 0, 1, 2, 3 -> raw(slot, r.nextInt(2), ClickType.PICKUP);
                        case 4, 5, 6 -> raw(slot, 0, ClickType.QUICK_MOVE);
                        case 7, 8 -> raw(slot, r.nextInt(8) == 0 ? 40 : r.nextInt(9), ClickType.SWAP);
                        case 9 -> raw(slot, 0, ClickType.PICKUP_ALL);
                        case 10 -> {
                            PacketDistributor.sendToServer(new Net.Action(menu().containerId, "view", r.nextBoolean() ? "backpack/0" : NexusMenu.G_CRAFT, 0));
                        }
                        default -> {
                            String[] kinds = {"rotate", "lock", "nonsense", "rotate"};
                            String kind = kinds[r.nextInt(4)];
                            PacketDistributor.sendToServer(new Net.Action(menu().containerId, kind, "backpack/0", kind.equals("lock") ? r.nextInt(36) : r.nextInt(2)));
                        }
                    }
                });
                if (r.nextInt(3) == 0) sleep(15);
            }
            sleep(120);
            var now = server(NexusTest::census);
            if (!now.equals(before)) { check("random clicks keep every item (round " + round + ")\n  before " + before + "\n  now    " + now, false); break; }
            if (round == 39) check("1000 random clicks keep every item", true);
        }
        sleep(600);
        check("in sync after random clicks: " + desync(), desync().isEmpty());
        srv(p -> { for (int i = 0; i < 36; i++) if (Locks.locked(p, i)) Locks.toggle(p, i); });
        shot("60_after_fuzz");
    }

    static void reload(boolean curios, boolean packs) {
        int first = client(() -> { for (int i = NexusMenu.MAIN; i < NexusMenu.HOTBAR + 9; i++) if (menu().slots.get(i).hasItem()) return i; return NexusMenu.MAIN; });
        int inv = client(() -> menu().slots.get(first).getContainerSlot());
        run(() -> { if (!menu().getCarried().isEmpty()) raw(free0(), 0, ClickType.PICKUP); });
        settle();
        act("lock", "", inv);
        close();
        open();
        var before = server(NexusTest::census);
        close();
        run(() -> { mc.level.disconnect(); mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(net.minecraft.network.chat.Component.empty())); mc.setScreen(new TitleScreen()); });
        sleep(1500);
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {}));
        inWorld("world loads again");
        check("Nexus opens after a reload", open());
        var now = server(NexusTest::census);
        check("everything is still there after a reload" + (now.equals(before) ? "" : "\n  before " + before + "\n  now    " + now), now.equals(before));
        check("the lock is remembered", client(() -> Locks.locked(mc.player, inv)));
        check("in sync after a reload: " + desync(), desync().isEmpty());
        shot("70_reloaded");
        close();
    }
    static int free0() { for (int i = NexusMenu.MAIN; i < NexusMenu.HOTBAR + 9; i++) if (!menu().slots.get(i).hasItem()) return i; return -999; }
}
