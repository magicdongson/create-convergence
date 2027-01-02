package dev.convergence.nexus.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.convergence.nexus.Locks;
import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.client.adapter.PackUi;
import dev.convergence.nexus.net.Net;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client entry point: opens Nexus in place of the inventory and brings the player back to it. */
@Mod(value = Nexus.ID, dist = Dist.CLIENT)
public final class NexusClient {
    private static final String CATEGORY = "key.categories.nexus";
    public static final KeyMapping OPEN = new KeyMapping("key.nexus.open", KeyConflictContext.IN_GAME, InputConstants.UNKNOWN, CATEGORY);
    public static final KeyMapping OPEN_PACK = new KeyMapping("key.nexus.open_backpack", KeyConflictContext.IN_GAME, InputConstants.UNKNOWN, CATEGORY);
    /** Shows or hides everything the tools draw on the screen. */
    public static final KeyMapping OVERLAYS = new KeyMapping("key.nexus.overlays", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_F7, CATEGORY);
    /** Lies down until it is pressed again. */
    public static final KeyMapping PRONE = new KeyMapping("key.nexus.prone", KeyConflictContext.IN_GAME, net.neoforged.neoforge.client.settings.KeyModifier.SHIFT, InputConstants.Type.KEYSYM, InputConstants.KEY_Z, CATEGORY);
    public static final KeyMapping LOCK = new KeyMapping("key.nexus.lock", KeyConflictContext.GUI, InputConstants.Type.KEYSYM, InputConstants.KEY_LALT, CATEGORY);

    private enum Trip { NONE, LEAVING, AWAY }
    private static Trip trip = Trip.NONE;
    private static int tripTicks;
    private static boolean wantVanilla;
    /** Ticks in which an animal's own screen may still open, after the player asked for it. */
    private static int wantMount;
    /** The storage's own screen, kept while its slots are shown here. */
    private static AbstractContainerScreen<?> held;
    private static boolean wantHeld;
    static ModContainer container;
    /** True while the player asked for another mod's own screen; otherwise it is replaced by the page here. */
    public static boolean wantOriginal;

    public NexusClient(IEventBus bus, ModContainer c) {
        container = c;
        c.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        c.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new SettingsScreen(parent));
        bus.addListener((RegisterMenuScreensEvent e) -> e.register(Nexus.MENU.get(), NexusScreen::new));
        bus.addListener((net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent e) -> e.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) m -> Stations.forget()));
        bus.addListener((RegisterKeyMappingsEvent e) -> { e.register(OPEN); e.register(OPEN_PACK); e.register(LOCK); e.register(OVERLAYS); e.register(PRONE); e.register(BeltClient.KEY); });
        bus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            if (!ModList.get().isLoaded("sorted")) return;
            try {
                Class.forName("dev.convergence.nexus.compat.SortedCompat").getMethod("register").invoke(null);
            } catch (Throwable t) {
                Nexus.LOG.warn("Nexus: Sorted will not know about locked slots: {}", t.toString());
            }
        }));
        NeoForge.EVENT_BUS.register(NexusClient.class);
        NeoForge.EVENT_BUS.addListener(ClearButton::add);
        NeoForge.EVENT_BUS.addListener(CycleButton::add);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RecipesUpdatedEvent e) -> { RecipeBook.reloaded(); RecipeCycle.reloaded(); });
        // the last one to look at a tooltip: other mods, Flavor Buffs too, add their effects as late as they can
        bus.addListener((net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent e) -> e.enqueueWork(() -> NeoForge.EVENT_BUS.register(Descriptions.class)));
        dev.convergence.nexus.client.tools.ToolHud.init();
        if (ModList.get().isLoaded("curios")) BeltClient.init(bus);
    }

    public static boolean serverHasNexus() {
        var con = Minecraft.getInstance().getConnection();
        return con != null && con.hasChannel(Net.Open.TYPE);
    }

    public static void open(String page) {
        NexusScreen.ask = page;
        if (serverHasNexus()) PacketDistributor.sendToServer(new Net.Open());
    }

    /** Leaves Nexus properly (the server menu is closed too) and runs something that opens a client screen. */
    public static void launch(Runnable r) {
        var p = Minecraft.getInstance().player;
        if (p != null) p.closeContainer();
        startTrip();
        wantOriginal = true;
        r.run();
        wantOriginal = false;
    }

    /** For packets that make the server open another menu: the server closes Nexus itself. */
    public static void startTrip() {
        if (!ClientConfig.get(ClientConfig.RETURN)) return;
        trip = Trip.LEAVING;
        tripTicks = 0;
    }

    public static void openVanilla() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        mc.player.closeContainer();
        wantVanilla = true;
        mc.setScreen(new InventoryScreen(mc.player));
        wantVanilla = false;
    }

    /** The animal's own screen instead of its page here. */
    public static void openMountScreen(int menuId) {
        wantMount = 60;
        PacketDistributor.sendToServer(new Net.Data(menuId, "mount_original", dev.convergence.nexus.NexusMenu.G_MOUNT, new net.minecraft.nbt.CompoundTag()));
    }

    /** What the storage calls itself. */
    public static Component storageTitle() { return held == null ? Component.translatable("nexus.tab.store") : held.getTitle(); }

    /** The storage's own screen. Its menu never closed on either side, so both only go back to it. */
    public static void openStorageScreen(int menuId) {
        Minecraft mc = Minecraft.getInstance();
        if (held == null || mc.player == null) return;
        boolean terminal = dev.convergence.nexus.compat.TerminalCompat.takes(held.getMenu()), station = dev.convergence.nexus.module.StationModule.takes(held.getMenu());
        PacketDistributor.sendToServer(new Net.Data(menuId, terminal ? "terminal_original" : station ? "station_original" : "store_original",
                terminal ? dev.convergence.nexus.NexusMenu.G_TERMINAL : station ? dev.convergence.nexus.NexusMenu.G_STATION : dev.convergence.nexus.NexusMenu.G_STORE, new net.minecraft.nbt.CompoundTag()));
        mc.player.containerMenu = held.getMenu();
        showHeld(held.getMenu().containerId);
    }

    /** The server's answer to a sort. */
    public static void arranged(int request, int result) { if (SORTED) dev.convergence.nexus.compat.SortedCompat.arranged(request, result); }

    public static void looked(net.minecraft.core.BlockPos pos) { if (SORTED) dev.convergence.nexus.compat.SortedCompat.looked(pos); }

    private static final boolean SORTED = ModList.get().isLoaded("sorted");
    private static int recorded;

    /** Sorted's item search learns from the chest's own menu what is in it, so that menu gets what is shown here. */
    static void record(dev.convergence.nexus.NexusMenu menu) {
        if (held == null || menu.storePos == null || held.getMenu().containerId != menu.store || !net.neoforged.fml.ModList.get().isLoaded("sorted")) return;
        var shown = menu.slotsOf(dev.convergence.nexus.NexusMenu.G_STORE);
        int hash = 31 * menu.store + net.minecraft.world.item.ItemStack.hashStackList(shown.stream().map(Slot::getItem).toList());
        if (hash == recorded) return;
        recorded = hash;
        int n = 0;
        for (Slot s : held.getMenu().slots) if (!(s.container instanceof Inventory) && n < shown.size()) s.set(shown.get(n++).getItem().copy());
        dev.convergence.nexus.compat.SortedCompat.record(held.getMenu(), menu.storePos);
    }

    /** The screen that was held back, now after all. */
    public static void showHeld(int menuId) {
        Minecraft mc = Minecraft.getInstance();
        if (held == null || mc.player == null || held.getMenu().containerId != menuId || mc.player.containerMenu != held.getMenu()) return;
        wantHeld = true;
        mc.setScreen(held);
        wantHeld = false;
        held = null;
    }

    /** The page that does the same as this screen, or null. Named by class, so nothing of a missing mod is loaded. */
    private static String replacement(Screen s) {
        String page = switch (s.getClass().getName()) {
            case "com.tyzsskills.impl.client.screen.MainMenu" -> "skills";
            case "sfiomn.legendarysurvivaloverhaul.client.screens.BodyHealthScreen" -> holdingHealing() ? null : "survival";
            default -> null;
        };
        if (page != null) return ClientConfig.get(ClientConfig.OTHERS) && !ClientConfig.has(ClientConfig.HIDDEN, page)
                && dev.convergence.nexus.client.adapter.Adapters.available(page) ? page : null;
        return ClientConfig.get(ClientConfig.BACKPACKED) ? PackUi.replacement(s) : null;
    }

    /** A healing item used by hand opens the mod's own screen, because it is that item which must be spent. */
    private static boolean holdingHealing() {
        var p = Minecraft.getInstance().player;
        for (var h : net.minecraft.world.InteractionHand.values())
            if (dev.convergence.nexus.module.SurvivalModule.healing(p.getItemInHand(h)) != null) return true;
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void opening(ScreenEvent.Opening e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.getNewScreen() instanceof NexusScreen) wantOriginal = false;
        String page = e.getNewScreen() == null || wantOriginal || !serverHasNexus() ? null : replacement(e.getNewScreen());
        if (page != null) { // the server swaps its menu as soon as it gets the request
            e.setCanceled(true);
            open(page);
            return;
        }
        boolean storage = e.getNewScreen() instanceof AbstractContainerScreen<?> c && !wantHeld && dev.convergence.nexus.module.StorageModule.takes(c.getMenu());
        boolean terminal = e.getNewScreen() instanceof AbstractContainerScreen<?> t && !wantHeld && dev.convergence.nexus.compat.TerminalCompat.takes(t.getMenu());
        boolean station = e.getNewScreen() instanceof AbstractContainerScreen<?> f && !wantHeld && dev.convergence.nexus.module.StationModule.takes(f.getMenu());
        if (e.getNewScreen() instanceof AbstractContainerScreen<?> s && (storage || terminal || station || !wantHeld && dev.convergence.nexus.module.MountModule.takes(s.getMenu()))) {
            if (!storage && !terminal && !station && wantMount > 0) { wantMount = 0; return; }
            var con = mc.getConnection();
            if (mc.player == null || mc.player.isSpectator() || s.getMenu() != mc.player.containerMenu || con == null || !con.hasChannel(Net.Mount.TYPE)
                    || !dev.convergence.nexus.ServerConfig.moduleOn(terminal ? "terminal" : station ? "stations" : storage ? "storage" : "mounts")
                    || !ClientConfig.get(terminal ? ClientConfig.TERMINALS : station ? ClientConfig.STATIONS_HERE : storage ? ClientConfig.STORAGE : ClientConfig.MOUNTS)) return;
            held = s;
            dev.convergence.nexus.compat.TerminalCompat.hold(s.getMenu());
            dev.convergence.nexus.module.StationModule.hold(s.getMenu());
            mc.options.keyUse.setDown(false); // opening a screen does the same; else a held button opens it again and again
            e.setCanceled(true);
            PacketDistributor.sendToServer(new Net.Mount());
            return;
        }
        if (e.getNewScreen() == null || e.getNewScreen().getClass() != InventoryScreen.class || wantVanilla) return;
        if (mc.gameMode == null || mc.gameMode.hasInfiniteItems() || !ClientConfig.get(ClientConfig.REPLACE) || !serverHasNexus()) return;
        e.setCanceled(true);
        PacketDistributor.sendToServer(new Net.Open());
    }

    @SubscribeEvent
    public static void tickStart(ClientTickEvent.Pre e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        // the server cannot refuse a drop without losing the item, so the key is swallowed here
        if (ClientConfig.get(ClientConfig.PROTECT_LOCKED) && !dev.convergence.nexus.Belt.active(mc.player) && Locks.locked(mc.player, mc.player.getInventory().selected))
            while (mc.options.keyDrop.consumeClick()) {}
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { trip = Trip.NONE; return; }
        if (wantMount > 0) wantMount--;
        if (SORTED) dev.convergence.nexus.compat.SortedCompat.tick();
        while (OPEN.consumeClick()) if (mc.screen == null) open(null);
        while (OVERLAYS.consumeClick()) {
            dev.convergence.nexus.client.tools.ToolHud.toggleAll();
            if (mc.player != null) mc.player.displayClientMessage(Component.translatable(ClientConfig.get(ClientConfig.OVERLAYS) ? "nexus.overlays.on" : "nexus.overlays.off"), true);
        }
        while (PRONE.consumeClick()) if (mc.screen == null) toggleProne();
        while (OPEN_PACK.consumeClick()) if (mc.screen == null) open("backpacks");
        Screen s = mc.screen;
        if (s == null) wantOriginal = false;
        if (s == null && trip == Trip.NONE) NexusScreen.forgetSearch(); // on a trip the player comes back to the same inventory
        if (trip == Trip.LEAVING) {
            if (s != null && !(s instanceof NexusScreen)) trip = Trip.AWAY;
            else if (++tripTicks > 40) trip = Trip.NONE;
        } else if (trip == Trip.AWAY) {
            if (s instanceof NexusScreen || !mc.player.isAlive()) {
                trip = Trip.NONE;
            } else if (s == null && mc.getOverlay() == null) {
                trip = Trip.NONE;
                NexusScreen.keepPanes = true;
                open(NexusScreen.lastPage); // back to where the player came from, not to the start page
            }
        }
    }

    public static void toggleProne() {
        Minecraft mc = Minecraft.getInstance();
        var con = mc.getConnection();
        if (mc.player == null || con == null || !con.hasChannel(Net.Prone.TYPE)) return;
        boolean on = !dev.convergence.nexus.Prone.is(mc.player);
        dev.convergence.nexus.Prone.set(mc.player, on);
        if (dev.convergence.nexus.Prone.is(mc.player) == on) PacketDistributor.sendToServer(new Net.Prone(on));
    }

    /** Opens a guide book that lies in its slot. The server goes first: some mods send the pages from there. */
    public static void read(int menuId, int n, net.minecraft.world.item.ItemStack book) {
        var copy = book.copy();
        PacketDistributor.sendToServer(new Net.Action(menuId, "read", "", n));
        launch(() -> dev.convergence.nexus.Books.read(Minecraft.getInstance().player, copy));
    }

    /** Shift-clicking a locked slot in a chest or any other container does nothing. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void containerClick(ScreenEvent.MouseButtonPressed.Pre e) {
        Minecraft mc = Minecraft.getInstance();
        if (!(e.getScreen() instanceof AbstractContainerScreen<?> s) || s instanceof NexusScreen || mc.player == null || !Screen.hasShiftDown()) return;
        Slot slot = s.getSlotUnderMouse();
        if (slot != null && slot.container instanceof Inventory && ClientConfig.get(ClientConfig.PROTECT_LOCKED)
                && Locks.locked(mc.player, slot.getContainerSlot())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        Locks.clientMask = 0;
        trip = Trip.NONE;
        held = null;
        dev.convergence.nexus.compat.TerminalCompat.hold(null);
        dev.convergence.nexus.module.StationModule.hold(null);
    }
}
