package dev.convergence.alloygear.mixin;

import dev.convergence.alloygear.ModularHooks;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Predicate;

/** Mending looks for its next item without our tools, so their share of the experience goes to the other gear or the player. */
@Mixin(EnchantmentHelper.class)
abstract class EnchantmentHelperMixin {
    @ModifyVariable(method = "getRandomItemWith", at = @At("HEAD"), argsOnly = true)
    private static Predicate<ItemStack> alloygear$noMending(Predicate<ItemStack> filter, DataComponentType<?> effect) {
        return effect == EnchantmentEffectComponents.REPAIR_WITH_XP ? filter.and(s -> !ModularHooks.onlyPress(s)) : filter;
    }
}
