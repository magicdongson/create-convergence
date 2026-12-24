package dev.convergence.shaderfixes;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "shaderfixes", dist = Dist.CLIENT)
public final class ShaderFixes {
    public ShaderFixes() {
        NeoForge.EVENT_BUS.addListener(LateSunBeams::onStage);
        if (ModList.get().isLoaded("iris")) NeoForge.EVENT_BUS.addListener(LateDraws::onStage);
    }
}
