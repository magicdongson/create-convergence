// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;
import dev.convergence.shaderfixes.LateDraws;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Rainbows, meteors, auroral storms: the mod draws them as glowing pictures in the sky, and packs other than Eclipse paint their own sky over them. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.RareEventRenderer", remap = false)
public abstract class AtmosphericsLateSkyMixin {
    @Redirect(method = "renderSkyInSkyPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"), remap = false)
    private static void shaderfixes$afterThePack(MeshData mesh) { if (!LateDraws.holdSky(mesh)) BufferUploader.drawWithShader(mesh); }
}
