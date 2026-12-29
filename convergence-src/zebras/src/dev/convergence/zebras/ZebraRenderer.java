package dev.convergence.zebras;

import icy.betterhorses.net.client.render.BhHorseModel;
import icy.betterhorses.net.client.render.BhHorseRenderer;
import icy.betterhorses.net.client.render.BhModelLayers;
import icy.betterhorses.net.client.render.BhTackTextures;
import icy.betterhorses.net.client.render.PrzewalskiFoalModel;
import icy.betterhorses.net.client.render.PrzewalskiHorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The shape, the walk and the tack of Better Horses' Przewalski's horse, which has the short upright mane, with the coats of the zebra. */
final class ZebraRenderer extends BhHorseRenderer<ZebraHorse> {
    ZebraRenderer(EntityRendererProvider.Context c) {
        super(c, model(new PrzewalskiHorseModel(c.bakeLayer(BhModelLayers.PRZEWALSKI_HORSE))), model(new PrzewalskiFoalModel(c.bakeLayer(BhModelLayers.PRZEWALSKI_HORSE_BABY))),
                l -> model(new PrzewalskiHorseModel(part(c, l))),
                BhModelLayers.PRZEWALSKI_SADDLE, BhModelLayers.PRZEWALSKI_SADDLE_BABY, BhModelLayers.PRZEWALSKI_CARPET, BhModelLayers.PRZEWALSKI_CARPET_BABY,
                BhModelLayers.PRZEWALSKI_ARMOR, BhModelLayers.PRZEWALSKI_ARMOR_BABY, BhModelLayers.PRZEWALSKI_CHEST, BhModelLayers.PRZEWALSKI_CHEST_BABY, BhTackTextures.PRZEWALSKI);
        addHorseshoes(BhModelLayers.PRZEWALSKI_HORSE);
    }

    private static ModelPart part(EntityRendererProvider.Context c, net.minecraft.client.model.geom.ModelLayerLocation l) { return c.bakeLayer(l); }

    /** The model only asks for what every breed has. */
    @SuppressWarnings("unchecked")
    private static BhHorseModel<ZebraHorse> model(BhHorseModel<?> m) { return (BhHorseModel<ZebraHorse>) m; }

    @Mod(value = Zebras.ID, dist = Dist.CLIENT)
    public static final class Client {
        public Client(IEventBus bus) {
            bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(Zebras.ZEBRA.get(), ZebraRenderer::new));
        }
    }
}
