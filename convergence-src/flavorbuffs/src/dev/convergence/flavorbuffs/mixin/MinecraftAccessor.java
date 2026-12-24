package dev.convergence.flavorbuffs.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The pause between two right-clicks while the button is held. */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Accessor("rightClickDelay") int flavorbuffs$pause();
    @Accessor("rightClickDelay") void flavorbuffs$pause(int ticks);
}
