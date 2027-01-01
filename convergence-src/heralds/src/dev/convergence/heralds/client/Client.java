package dev.convergence.heralds.client;

import dev.convergence.heralds.Heralds;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

public final class Client {
    public static void init(IEventBus bus, ModContainer mod) {
        mod.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        mod.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener((RegisterGuiLayersEvent e) -> e.registerAbove(VanillaGuiLayers.BOSS_OVERLAY, ResourceLocation.fromNamespaceAndPath(Heralds.ID, "banner"), Banner::draw));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> { Banner.tick(); Portraits.tick(); Spots.tick(); });
        bus.addListener((net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent e) -> e.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) m -> Portraits.forget()));
        NeoForge.EVENT_BUS.addListener((CustomizeGuiOverlayEvent.BossEventProgress e) -> Banner.bar(e.getY() + e.getIncrement()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { Banner.clear(); Marks.clear(); Spots.clear(); });
        NeoForge.EVENT_BUS.addListener((EntityLeaveLevelEvent e) -> { if (e.getLevel().isClientSide()) Marks.forget(e.getEntity().getId()); });
    }

    private Client() {}
}
