package dev.convergence.builderlinks.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** The joined glass needs Continuity, the weather on it Weather Glass, the shader's layer Sodium. */
public final class Plugin implements IMixinConfigPlugin {
    private static boolean there(String mod) { return LoadingModList.get().getModFileById(mod) != null; }
    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return (!mixin.contains(".Joined") || there("continuity")) && (!mixin.contains(".Weather") || there("weatherglass")) && (!mixin.contains(".KeepPass") || there("sodium"))
            && (!mixin.contains(".SlabPane") || there("offgrid") && there("sodium") && there("continuity")); }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode n, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode n, String m, IMixinInfo i) {}
}
