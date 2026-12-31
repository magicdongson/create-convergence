// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.mealtime.Body;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Everything that draws an item asks here for its model, after the item's own rules (a bow drawn, a damaged tool) have chosen one. */
@Mixin(ItemRenderer.class)
abstract class ItemRendererMixin {
    @ModifyReturnValue(method = "getModel", at = @At("RETURN"))
    private BakedModel mealtime$body(BakedModel m, @Local(argsOnly = true) ItemStack s, @Local(argsOnly = true) LivingEntity who) { return Body.instead(s, m, who); }
}
