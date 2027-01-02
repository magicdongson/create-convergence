package dev.convergence.shaderfixes;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "shaderfixes", dist = Dist.CLIENT)
public final class ShaderFixes {
    static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("shaderfixes");
    public ShaderFixes(IEventBus bus, ModContainer mod) {
        Settings.init(mod);
        if (ModList.get().isLoaded("create_wizardry")) bus.addListener(EventPriority.HIGHEST, ShaderFixes::wizardryModels);
        bus.addListener(EventPriority.HIGHEST, RecipeKinds::register);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, WaterFog::color);
        if (ModList.get().isLoaded("iris") && ModList.get().isLoaded("aeronauticswinds")) { // first what is far away
            NeoForge.EVENT_BUS.addListener(LateDraws::onSky);
        }
        if (ModList.get().isLoaded("voxy") && ModList.get().isLoaded("aeronauticswinds")) {
            NeoForge.EVENT_BUS.addListener(FarClouds::tick);
            NeoForge.EVENT_BUS.addListener(FarClouds::onStage);
        }
        if (ModList.get().isLoaded("voxy") && ModList.get().isLoaded("voxyseedgen")) NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> FarAir.tick());
        if (ModList.get().isLoaded("iris") && ModList.get().isLoaded("aeronauticswinds")) NeoForge.EVENT_BUS.addListener(LateHaze::onStage);
        NeoForge.EVENT_BUS.addListener(LateSunBeams::onStage);
        if (ModList.get().isLoaded("iris")) {
            NeoForge.EVENT_BUS.addListener(LateDraws::onStage);
            NeoForge.EVENT_BUS.addListener(LateDraws::onMoon); // after every other late drawing
            NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre e) -> LateDepth.frameDone());
        }
        if (ModList.get().isLoaded("aeronauticswinds")) bus.addListener(PuddleModel::replace);
    }

    /** Create: Wizardry names its models in client setup, which runs beside model loading. When loading is first, they stay
     *  empty and the game crashes on the first Arcane Pipe in view. Named here, before Flywheel (normal priority) lists them. */
    private static void wizardryModels(ModelEvent.RegisterAdditional event) {
        for (String name : new String[] {"client.CWPartialModels", "client.pipe.ArcanePartialModels"}) {
            try {
                Class.forName("net.ttzplayz.create_wizardry." + name);
            } catch (ClassNotFoundException | LinkageError e) {
                System.err.println("[shaderfixes] Create: Wizardry's models could not be loaded early: " + e);
            }
        }
    }
}
