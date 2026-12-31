package dev.convergence.handfit;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import punchy.api.PunchyApi;

/** Punchy draws the hands itself and does not know that another mod already did. Here it is told to leave such a hand to Minecraft. */
@Mod(value = "handfit", dist = Dist.CLIENT)
public final class HandFit {
    public HandFit(IEventBus bus) {
        if (!ModList.get().isLoaded("punchy")) return;
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, RenderHandEvent.class, Drawn::seen);
        bus.addListener((FMLLoadCompleteEvent e) -> e.enqueueWork(HandFit::register));
    }

    private static void register() {
        PunchyApi.leaveHandsToMinecraft("handfit/drawn", (player, main) -> player instanceof Player p && Drawn.byAnother(p, main));
        PunchyApi.leaveHandsToMinecraft("handfit/aimed", (player, main) -> player instanceof Player p && OwnLook.aimed(p, main));
        PunchyApi.leaveItemsToMinecraft("handfit/items", s -> s instanceof ItemStack stack && OwnLook.has(stack));
        PunchyApi.leaveBothHandsToMinecraft("handfit/both", s -> s instanceof ItemStack stack && OwnLook.bothHands(stack));
    }
}
