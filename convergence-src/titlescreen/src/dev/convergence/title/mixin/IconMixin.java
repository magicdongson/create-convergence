package dev.convergence.title.mixin;

import com.mojang.blaze3d.platform.IconSet;
import dev.convergence.title.ConvergenceTitle;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The game's window and its place in the taskbar show the pack's gear (tools/app_icon.py) instead of the grass block. */
@Mixin(IconSet.class)
abstract class IconMixin {
    @Inject(method = "getStandardIcons", at = @At("HEAD"), cancellable = true)
    private void convergence$icons(PackResources pack, CallbackInfoReturnable<List<IoSupplier<InputStream>>> ci) {
        List<IoSupplier<InputStream>> icons = new ArrayList<>();
        for (int n : new int[] {16, 32, 48, 128, 256}) {
            String path = "/assets/" + ConvergenceTitle.ID + "/icons/icon_" + n + "x" + n + ".png";
            if (ConvergenceTitle.class.getResource(path) == null) return;   // then Minecraft's own
            icons.add(() -> ConvergenceTitle.class.getResourceAsStream(path));
        }
        ci.setReturnValue(icons);
    }
}
