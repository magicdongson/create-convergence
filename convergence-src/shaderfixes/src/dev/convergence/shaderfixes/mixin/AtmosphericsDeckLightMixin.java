// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import com.enzonic.aeronauticswinds.client.WeatherCloudTexture;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** In fog Atmospherics lights the cloud deck up to the brightness of the haze, and by day that is a little more than white. A corner's colour is one byte: 257 becomes 1, and the whole deck is black from above. White is the most there is. */
@Mixin(value = WeatherCloudTexture.class, remap = false)
abstract class AtmosphericsDeckLightMixin {
    @ModifyReturnValue(method = "deckLight", at = @At("RETURN"))
    private static Vec3 shaderfixes$white(Vec3 light) {
        double most = Math.max(light.x, Math.max(light.y, light.z));
        return most > 1 ? light.scale(1 / most) : light;
    }
}
