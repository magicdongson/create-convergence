package dev.convergence.combine.mixin;

import dev.convergence.combine.Worn;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.common.capability.CurioInventoryCapability;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Asked for an accessory, Curios also looks inside the combined ones. That is how the parts go on working. */
@Mixin(value = CurioInventoryCapability.class, remap = false)
public class CurioInventoryMixin {
    @Shadow @Final LivingEntity livingEntity;

    @Inject(method = "findFirstCurio(Ljava/util/function/Predicate;ZLjava/lang/String;)Ljava/util/Optional;", at = @At("RETURN"), cancellable = true)
    private void combine$first(Predicate<ItemStack> filter, boolean inactive, String key, CallbackInfoReturnable<Optional<SlotResult>> cir) {
        if (cir.getReturnValue().isPresent() || livingEntity == null) return;
        var parts = Worn.matching(livingEntity, filter);
        if (!parts.isEmpty()) cir.setReturnValue(Optional.of(parts.getFirst()));
    }

    @Inject(method = "findCurios(Ljava/util/function/Predicate;ZLjava/lang/String;)Ljava/util/List;", at = @At("RETURN"), cancellable = true)
    private void combine$all(Predicate<ItemStack> filter, boolean inactive, String key, CallbackInfoReturnable<List<SlotResult>> cir) {
        if (livingEntity == null) return;
        var parts = Worn.matching(livingEntity, filter);
        if (parts.isEmpty()) return;
        List<SlotResult> all = new ArrayList<>(cir.getReturnValue()); // the list itself is kept in a cache
        all.addAll(parts);
        cir.setReturnValue(all);
    }
}
