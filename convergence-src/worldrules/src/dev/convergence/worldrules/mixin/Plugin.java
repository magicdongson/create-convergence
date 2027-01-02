package dev.convergence.worldrules.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** The summoned horse needs both Iron's Spells and Better Horses, the reservoir and the golems Thaumaturge, the crowding Offgrid. */
public final class Plugin implements IMixinConfigPlugin {
    private static boolean there(String mod) { return LoadingModList.get().getModFileById(mod) != null; }

    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return mixin.contains(".CreateRare") ? there("create") : mixin.contains(".Offgrid") ? there("offgrid") : mixin.contains(".Reservoir") || mixin.contains(".Golem") ? there("thaumaturge") : !mixin.contains(".Steed") || there("irons_spellbooks") && there("icys_better_horses"); }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode n, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode n, String m, IMixinInfo i) {}
}
