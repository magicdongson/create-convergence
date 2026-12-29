package dev.convergence.packpolish.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.packpolish.ZipIndex;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The game reads the names of all files in a zip each time somebody asks for one folder, and nobody else may read them meanwhile.
 * With 34000 files in Ashen Bundle and dozens of mods asking for each of its namespaces, that was nearly all of the loading time.
 * This gives the same loop only the files of that folder.
 */
@Mixin(FilePackResources.class)
public abstract class FilePackResourcesMixin {
    @Shadow protected abstract String addPrefix(String path);
    @Unique private volatile ZipIndex packpolish$index;

    @WrapOperation(method = "listResources", at = @At(value = "INVOKE", target = "Ljava/util/zip/ZipFile;entries()Ljava/util/Enumeration;"))
    private Enumeration<? extends ZipEntry> packpolish$folder(ZipFile zip, Operation<Enumeration<? extends ZipEntry>> all, @Local(argsOnly = true) PackType type, @Local(argsOnly = true, ordinal = 0) String namespace, @Local(argsOnly = true, ordinal = 1) String folder) {
        ZipIndex i = packpolish$index;
        if (i == null || i.zip != zip) synchronized (this) {
            i = packpolish$index;
            if (i == null || i.zip != zip) packpolish$index = i = new ZipIndex(zip);
        }
        return Collections.enumeration(List.of(i.below(addPrefix(type.getDirectory() + "/" + namespace + "/") + folder + "/")));
    }
}
