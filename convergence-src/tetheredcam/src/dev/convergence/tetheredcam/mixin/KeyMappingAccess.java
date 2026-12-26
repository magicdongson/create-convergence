package dev.convergence.tetheredcam.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The key as it really is, whatever isDown says. */
@Mixin(KeyMapping.class)
public interface KeyMappingAccess {
    @Accessor("isDown") boolean tetheredcam$down();
    @Accessor("isDown") void tetheredcam$set(boolean down);
}
