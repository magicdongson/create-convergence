package dev.convergence.tomes.client;

import dev.convergence.tomes.Kind;
import dev.convergence.tomes.Tomes;
import net.mcreator.throwback.init.ThrowbackModItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = Tomes.ID, dist = Dist.CLIENT)
public final class TomesClient {
    public TomesClient(IEventBus bus) {
        Tomes.onClientUse = Books::asked;
        Tomes.onClientCast = Books::told;
        bus.addListener((RegisterClientExtensionsEvent e) -> e.registerItem(new IClientItemExtensions() {
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return BookRenderer.IT; }
        }, ThrowbackModItems.SOUL_TOME.get(), ThrowbackModItems.TIDAL_TOME.get()));
        bus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) m -> BookRenderer.IT.onResourceManagerReload(m)));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> Books.tick());
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre e) -> BookRenderer.IT.drawing = false);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, e -> BookRenderer.IT.drawing = true);
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, RenderLivingEvent.Post.class, e -> BookRenderer.IT.drawing = false);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (RenderPlayerEvent.Pre e) -> BookRenderer.IT.bodyStarts(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((RenderPlayerEvent.Post e) -> BookRenderer.IT.bodyDone(e.getEntity(), e.getPartialTick(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight()));
        NeoForge.EVENT_BUS.addListener(TomesClient::tooltip);
    }

    private static void tooltip(ItemTooltipEvent e) {
        Kind k = Kind.of(e.getItemStack());
        if (k == null) return;
        var l = e.getToolTip(); int at = Math.min(1, l.size());
        if (k == Kind.TIDAL) l.add(at++, Component.translatable("tomes.tip.tidal")); // the Soul Tome has a line of its own, with our words
        else at = Math.min(2, l.size());
        l.add(at++, Component.translatable("tomes.tip.translate"));
        l.add(at, Component.translatable("tomes.tip." + (k == Kind.SOUL ? "soul" : "tidal") + ".1"));
    }
}
