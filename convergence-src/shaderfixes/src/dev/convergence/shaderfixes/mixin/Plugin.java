package dev.convergence.shaderfixes.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Applies each fix only when the mod it targets is installed. */
public final class Plugin implements IMixinConfigPlugin {
    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.contains(".Thaumaturge")) return LoadingModList.get().getModFileById("thaumaturge") != null;
        if (mixin.contains(".Sorted")) return LoadingModList.get().getModFileById("sorted") != null;
        if (mixin.contains(".Ars")) return LoadingModList.get().getModFileById("ars_nouveau") != null;
        if (mixin.contains(".SeedGen")) return LoadingModList.get().getModFileById("voxyseedgen") != null;
        if (mixin.endsWith("VoxyAirMixin") || mixin.endsWith("VoxyRawIngestMixin")) return LoadingModList.get().getModFileById("voxyseedgen") != null && LoadingModList.get().getModFileById("voxy") != null;
        if (mixin.contains(".Voxy")) return LoadingModList.get().getModFileById("voxy") != null;
        if (mixin.contains(".Horizons")) return LoadingModList.get().getModFileById("livinghorizons") != null;
        if (mixin.endsWith("BclibAutoFixMixin")) return LoadingModList.get().getModFileById("bclib") != null;
        if (mixin.endsWith("ExmiUpgradeOrbMixin")) return LoadingModList.get().getModFileById("extra_mod_integrations_irons_spellbooks") != null;
        boolean glass = LoadingModList.get().getModFileById("weatherglass") != null;
        boolean iris = LoadingModList.get().getModFileById("iris") != null;
        if (mixin.endsWith("FastModelsEmfMixin")) return LoadingModList.get().getModFileById("entity_model_features") != null;
        if (mixin.contains(".Diorama")) return LoadingModList.get().getModFileById("diorama") != null;
        if (mixin.endsWith("FastModelsBufferMixin")) return iris && LoadingModList.get().getModFileById("sodium") != null;
        if (!iris && (mixin.endsWith("IrisLightShapesMixin") || mixin.endsWith("LateDrawsMixin") || mixin.endsWith("IrisEclipseUniformMixin") || mixin.endsWith("AtmosphericsEclipseMixin") || mixin.endsWith("AtmosphericsSunSizeMixin") || mixin.endsWith("AtmosphericsPackSunMixin") || mixin.endsWith("AtmosphericsPackTypeMixin") || mixin.endsWith("AtmosphericsMistMixin") || mixin.endsWith("AtmosphericsRealShadersMixin") || mixin.endsWith("AtmosphericsLateSkyMixin"))) return false;
        if (mixin.contains(".Irons")) return LoadingModList.get().getModFileById("irons_spellbooks") != null;
        if (mixin.contains(".Ntgl")) return LoadingModList.get().getModFileById("ntgl") != null;
        if (mixin.endsWith("CopyIrisDepthMixin")) return iris;
        if (mixin.contains(".CopyWeatherGlass")) return glass;
        if (mixin.contains(".NexusLib")) return LoadingModList.get().getModFileById("nexuslib") != null;
        if (mixin.endsWith("CopyVeilDepthMixin")) return LoadingModList.get().getModFileById("veil") != null;
        if (mixin.endsWith("CopySproutDepthMixin")) return iris && LoadingModList.get().getModFileById("sorted") != null;
        if (mixin.contains(".WeatherGlass")) return iris && glass;
        if (mixin.contains(".Atmospherics") || mixin.contains(".IrisEclipse")) return LoadingModList.get().getModFileById("aeronauticswinds") != null;
        return true;
    }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode n, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode n, String m, IMixinInfo i) {}
}
