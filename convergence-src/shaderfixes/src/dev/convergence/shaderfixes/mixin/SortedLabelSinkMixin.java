package dev.convergence.shaderfixes.mixin;

import dev.convergence.shaderfixes.LabelLight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The other half of SortedLabelMixin: the light that the items and the words are drawn with. */
@Pseudo
@Mixin(targets = "com.sorted.client.LabelSink", remap = false)
public abstract class SortedLabelSinkMixin {
    @ModifyConstant(method = "item", constant = @Constant(intValue = 15728880))
    private int convergence$item(int full) { return LabelLight.now; }

    @ModifyConstant(method = "text", constant = @Constant(intValue = 15728880))
    private int convergence$text(int full) { return LabelLight.words(); }
}
