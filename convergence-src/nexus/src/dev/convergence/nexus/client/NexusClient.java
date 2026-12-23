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
    public static final KeyMapping LOCK = new KeyMapping("key.nexus.lock", KeyConflictContext.GUI, InputConstants.Type.KEYSYM, InputConstants.KEY_LALT, CATEGORY);

    private enum Trip { NONE, LEAVING, AWAY }
    private static Trip trip = Trip.NONE;
    private static int tripTicks;
    private static boolean wantVanilla;
    static ModContainer container;
    /** True while the player asked for another mod's own screen; otherwise it is replaced by the page here. */
    public static boolean wantOriginal;

    public NexusClient(IEventBus bus, ModContainer c) {
        container = c;
        c.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        c.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new SettingsScreen(parent));
        bus.addListener((RegisterMenuScreensEvent e) -> e.register(Nexus.MENU.get(), NexusScreen::new));
        bus.addListener((RegisterKeyMappingsEvent e) -> { e.register(OPEN); e.register(OPEN_PACK); e.register(LOCK); e.register(OVERLAYS); });
        bus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            if (!ModList.get().isLoaded("sorted")) return;
            try {
                Class.forName("dev.convergence.nexus.compat.SortedCompat").getMethod("register").invoke(null);
            } catch (Throwable t) {
                Nexus.LOG.warn("Nexus: Sorted will not know about locked slots: {}", t.toString());
            }
        }));
        NeoForge.EVENT_BUS.register(NexusClient.class);
        dev.convergence.nexus.client.tools.ToolHud.init();
    }

    public static boolean serverHasNexus() {
        var con = Minecraft.getInstance().getConnection();
        return con != null && con.hasChannel(Net.Open.TYPE);
    }

    public static void open(String page) {
        if (page != null) NexusScreen.lastPage = page;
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
        if (ClientConfig.get(ClientConfig.PROTECT_LOCKED) && Locks.locked(mc.player, mc.player.getInventory().selected))
            while (mc.options.keyDrop.consumeClick()) {}
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { trip = Trip.NONE; return; }
        while (OPEN.consumeClick()) if (mc.screen == null) open(null);
        while (OVERLAYS.consumeClick()) {
            dev.convergence.nexus.client.tools.ToolHud.toggleAll();
            if (mc.player != null) mc.player.displayClientMessage(Component.translatable(ClientConfig.get(ClientConfig.OVERLAYS) ? "nexus.overlays.on" : "nexus.overlays.off"), true);
        }
        while (OPEN_PACK.consumeClick()) if (mc.screen == null) open("backpacks");
        Screen s = mc.screen;
        if (s == null) wantOriginal = false;
        if (trip == Trip.LEAVING) {
            if (s != null && !(s instanceof NexusScreen)) trip = Trip.AWAY;
            else if (++tripTicks > 40) trip = Trip.NONE;
        } else if (trip == Trip.AWAY) {
            if (s instanceof NexusScreen || !mc.player.isAlive()) {
                trip = Trip.NONE;
            } else if (s == null && mc.getOverlay() == null) {
                trip = Trip.NONE;
                open(null);
            }
        }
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
    }
}
