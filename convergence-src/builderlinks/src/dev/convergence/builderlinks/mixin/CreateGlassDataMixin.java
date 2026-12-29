package dev.convergence.builderlinks.mixin;

import java.util.Arrays;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** FramedBlocks keeps cut quads by this data, so two that join the same way have to be equal. */
@Mixin(targets = "com.simibubi.create.foundation.block.connected.CTModel$CTData")
abstract class CreateGlassDataMixin {
    @Shadow @Final private int[] indices;

    @Override public int hashCode() { return Arrays.hashCode(indices); }
    @Override public boolean equals(Object o) { return o == this || o != null && o.getClass() == (Object) getClass() && Arrays.equals(indices, ((CreateGlassDataMixin) o).indices); }
}
