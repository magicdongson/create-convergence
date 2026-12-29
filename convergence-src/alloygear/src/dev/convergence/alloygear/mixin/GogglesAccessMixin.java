package dev.convergence.alloygear.mixin;

import com.leclowndu93150.thaumaturge.api.items.GogglesAccess;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Thaumaturge cuts the summed vis discount to whole percent, so 0.03 + 0.03 + 0.02 (7.999...) counted as 7. A hair more makes it 8. */
@Mixin(value = GogglesAccess.class, remap = false)
abstract class GogglesAccessMixin {
    @Redirect(method = "totalVisDiscount", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;getValue()D"))
    private static double alloygear$wholePercent(AttributeInstance discount) {
        return discount.getValue() + 1e-6;
    }
}
