package dev.convergence.flavorbuffs;

import dev.convergence.flavorbuffs.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

final class FlavorBuffsClient {
    /** Ticks between two blocks while the button is held, without any effect. */
    private static final int PAUSE = 4;

    static void init(IEventBus bus, ModContainer c) {
        bus.addListener(InfusionBadge::register);
        bus.addListener((net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent e) -> e.register(HungerTip.class, HungerTip.Icons::new));
        // first, so that hunger stands above the water Legendary Survival Overhaul adds
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, HungerTip::add);
        c.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(FlavorBuffsClient::placeFaster);
    }

    /** Quick Hands: one tick less for each level, but only for blocks in the hand. */
    private static void placeFaster(ClientTickEvent.Pre e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var quick = mc.player.getEffect(Infusions.QUICK_HANDS);
        if (quick == null || !(mc.player.getMainHandItem().getItem() instanceof BlockItem) && !(mc.player.getOffhandItem().getItem() instanceof BlockItem)) return;
        int most = Math.max(1, PAUSE - 1 - quick.getAmplifier());
        MinecraftAccessor pause = (MinecraftAccessor) mc;
        if (pause.flavorbuffs$pause() > most) pause.flavorbuffs$pause(most);
    }
}
