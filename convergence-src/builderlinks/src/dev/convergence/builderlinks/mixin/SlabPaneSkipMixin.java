package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.SlabPanes;
import dev.tazer.offgrid.client.OverlayGeometry;
import dev.tazer.offgrid.neoforge.client.NeoForgeOverlayGeometry;
import java.util.List;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.llamalad7.mixinextras.sugar.Local;

/** Offgrid does not draw the panes that the chunk draws. */
@Mixin(value = NeoForgeOverlayGeometry.class, remap = false)
abstract class SlabPaneSkipMixin {
    @ModifyVariable(method = "prepare", at = @At("HEAD"), argsOnly = true)
    private static List<OverlayGeometry.Entry> links$rest(List<OverlayGeometry.Entry> all, @Local(argsOnly = true) Level level) {
        return all.stream().filter(e -> !SlabPanes.drawn(level, e.host(), e.overlay())).toList();
    }
}
