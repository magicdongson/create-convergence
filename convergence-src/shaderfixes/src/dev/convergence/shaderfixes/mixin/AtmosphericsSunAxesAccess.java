// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "com.enzonic.aeronauticswinds.client.SpectacleRenderer", remap = false)
public interface AtmosphericsSunAxesAccess {
    @Invoker(value = "sunAxes", remap = false) static Vector3f[] shaderfixes$axes(ClientLevel level, float partial) { throw new AssertionError(); }
}
