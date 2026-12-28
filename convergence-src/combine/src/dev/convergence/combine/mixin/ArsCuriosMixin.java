package dev.convergence.combine.mixin;

import com.hollingsworth.arsnouveau.api.util.CuriosUtil;
import dev.convergence.combine.Worn;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ars Nouveau looks through the slots itself. */
@Mixin(value = CuriosUtil.class, remap = false)
public class ArsCuriosMixin {
    @Inject(method = "hasItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"), cancellable = true)
    private static void combine$inside(LivingEntity entity, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && entity != null && Worn.has(entity, s -> ItemStack.isSameItem(s, stack))) cir.setReturnValue(true);
    }
}
