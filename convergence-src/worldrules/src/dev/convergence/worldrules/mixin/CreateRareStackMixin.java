package dev.convergence.worldrules.mixin;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Create rolls every item of an output by itself: "9 nuggets, 1 %" is nine small chances of one nugget. A stack at 1 % or less is a find and falls whole or not at all. The average stays. */
@Mixin(ProcessingOutput.class)
abstract class CreateRareStackMixin {
    @Inject(method = "rollOutput", at = @At("HEAD"), cancellable = true)
    private void worldrules$whole(RandomSource random, CallbackInfoReturnable<ItemStack> cir) {
        ProcessingOutput self = (ProcessingOutput) (Object) this;
        if (self.getChance() > .01f || self.getStack().getCount() < 2) return;
        cir.setReturnValue(random.nextFloat() < self.getChance() ? self.getStack().copy() : ItemStack.EMPTY);
    }
}
