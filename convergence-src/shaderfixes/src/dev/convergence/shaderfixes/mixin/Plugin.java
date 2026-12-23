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
        if (mixin.endsWith("BclibAutoFixMixin")) return LoadingModList.get().getModFileById("bclib") != null;
        if (mixin.endsWith("ExmiUpgradeOrbMixin")) return LoadingModList.get().getModFileById("extra_mod_integrations_irons_spellbooks") != null;
        if (mixin.contains(".Atmospherics")) return LoadingModList.get().getModFileById("aeronauticswinds") != null;
        return true;
    }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode n, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode n, String m, IMixinInfo i) {}
}
