package dev.convergence.alloygear.mixin;

import dev.convergence.alloygear.ModularHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/** A worn-out tool leaves its head, a handle may spare wear, and nothing but the press takes wear off. */
@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    private static final String BREAK = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V";

    @Shadow public abstract int getDamageValue();

    @Inject(method = BREAK, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void alloygear$broke(int amount, ServerLevel level, LivingEntity holder, Consumer<Item> onBreak, CallbackInfo ci) {
        ModularHooks.broke((ItemStack) (Object) this, holder);
    }

    @ModifyVariable(method = BREAK, at = @At("HEAD"), argsOnly = true)
    private int alloygear$wear(int amount, int same, ServerLevel level) {
        return ModularHooks.wear((ItemStack) (Object) this, amount, level);
    }

    @Inject(method = "setDamageValue", at = @At("HEAD"), cancellable = true)
    private void alloygear$onlyPress(int damage, CallbackInfo ci) {
        if (damage < getDamageValue() && ModularHooks.refuses((ItemStack) (Object) this, damage)) ci.cancel();
    }
}
