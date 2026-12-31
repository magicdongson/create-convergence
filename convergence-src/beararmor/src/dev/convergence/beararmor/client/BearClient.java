package dev.convergence.beararmor.client;

import com.crispytwig.naturalist.world.entity.animal.bear.Bear;
import dev.convergence.beararmor.BearArmor;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class BearClient {
    static final ModelLayerLocation BROWN = layer("bear"), BLACK = layer("black_bear");

    private static ModelLayerLocation layer(String of) { return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(BearArmor.ID, of), "armor"); }

    public static void init(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> { e.registerLayerDefinition(BROWN, BearArmorLayer::brown); e.registerLayerDefinition(BLACK, BearArmorLayer::black); });
        bus.addListener(BearClient::layers);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void layers(EntityRenderersEvent.AddLayers e) {
        for (boolean black : new boolean[]{false, true}) {
            var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("naturalist", black ? "black_bear" : "bear"));
            if (e.getRenderer((net.minecraft.world.entity.EntityType) type) instanceof LivingEntityRenderer r && r.getModel() instanceof HierarchicalModel) try {
                r.addLayer(new BearArmorLayer<Bear, HierarchicalModel<Bear>>(r, e.getEntityModels().bakeLayer(black ? BLACK : BROWN), black));
            } catch (java.util.NoSuchElementException x) { org.slf4j.LoggerFactory.getLogger(BearArmor.ID).error("The {} has other parts than expected, its armor is not drawn: {}", type, x.getMessage()); }
        }
    }

    private BearClient() {}
}
