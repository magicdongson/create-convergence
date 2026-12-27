package dev.convergence.nexus.mixin;

import dev.convergence.nexus.client.KeyMemory;
import java.io.File;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link KeyMemory}. The game reads its options before mods have registered their keys, and NeoForge then once more, only the keys: that is the time. */
@Mixin(Options.class)
public abstract class OptionsMixin {
    @Shadow public KeyMapping[] keyMappings;
    @Shadow @Final private File optionsFile;

    @Inject(method = "load(Z)V", at = @At("HEAD"), remap = false)
    private void nexus$before(boolean limited, CallbackInfo ci) { if (KeyMemory.time(limited)) KeyMemory.before(keyMappings); }

    @Inject(method = "load(Z)V", at = @At("RETURN"), remap = false)
    private void nexus$after(boolean limited, CallbackInfo ci) { if (KeyMemory.time(limited)) KeyMemory.after(keyMappings, optionsFile.toPath()); }

    @Inject(method = "save", at = @At("TAIL"))
    private void nexus$saved(CallbackInfo ci) { KeyMemory.saved(keyMappings); }
}
