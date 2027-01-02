package dev.convergence.zebras;

import icy.betterhorses.net.client.render.BhHorseModel;
import icy.betterhorses.net.client.render.BhHorseRenderer;
import icy.betterhorses.net.client.render.BhModelLayers;
import icy.betterhorses.net.client.render.BhTackTextures;
import icy.betterhorses.net.client.render.PrzewalskiFoalModel;
import icy.betterhorses.net.client.render.PrzewalskiHorseModel;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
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

    /** Every zebra has stripes of its own. They follow from its name in the world (the UUID), which never changes and which every player's game knows: nothing has to be saved or sent, and a foal keeps its stripes when it grows up.
     *  The kind (plains, mountain, Grevy's) stays the coat of Better Horses, with its breeding. A coat for a certain name from a resource pack comes first. */
    @Override public ResourceLocation getTextureLocation(ZebraHorse e) {
        ResourceLocation plain = super.getTextureLocation(e);
        int n = stripes(e.getUUID());
        if (n == 0 || !plain.equals(e.bhCoatSet().texture(e.bhCoat(), e.isBaby()))) return plain;
        return OWN.computeIfAbsent(plain, l -> new ResourceLocation[Zebras.VARIANTS])[n] instanceof ResourceLocation known ? known
            : (OWN.get(plain)[n] = plain.withPath(p -> p.substring(0, p.length() - 4) + "_" + n + ".png"));
    }
    private static final Map<ResourceLocation, ResourceLocation[]> OWN = new HashMap<>();
    static int stripes(UUID id) {
        long h = (id.getMostSignificantBits() ^ id.getLeastSignificantBits()) * 0x9E3779B97F4A7C15L;
        return (int) Long.remainderUnsigned(h ^ h >>> 32, Zebras.VARIANTS);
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
