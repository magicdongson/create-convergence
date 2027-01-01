package dev.convergence.shaderfixes.mixin;

import com.enzonic.aeronauticswinds.client.FarCloudBand;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = FarCloudBand.class, remap = false)
public interface AtmosphericsFarBandAccess {
    @Invoker(value = "tick", remap = false) static void shaderfixes$tick(Minecraft mc) { throw new AssertionError(); }
    @Invoker(value = "boxes", remap = false) static FarCloudBand.Boxes shaderfixes$boxes() { throw new AssertionError(); }
}
