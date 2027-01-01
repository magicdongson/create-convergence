package dev.convergence.packpolish;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@Mod("packpolish")
public final class PackPolish {
    public PackPolish(IEventBus bus, Dist dist) {
        if (loaded("backpacked") && loaded("augmented")) { Augments.init(); MoreAugments.init(); }
        if (loaded("handcrafted")) Furniture.init(bus);
        if (dist.isClient()) {
            if (loaded("fabric_renderer_api_v1")) OreGlow.init(bus);
            if (loaded("obscure_tooltips")) Tooltips.init();
        }
    }

    static boolean loaded(String mod) { return ModList.get().isLoaded(mod); }
}
