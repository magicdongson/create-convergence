package dev.convergence.worldrules.client;

import dev.convergence.worldrules.Steeds;
import icy.betterhorses.net.client.render.MediumHorseRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Better Horses' own model, coats, saddle and gaits. */
public final class SteedLook {
    private SteedLook() {}

    public static void register(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(Steeds.STEED.get(), MediumHorseRenderer::new));
    }
}
