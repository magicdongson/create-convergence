package dev.convergence.weaponarts.mixin;

import dev.convergence.weaponarts.OffHand;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A sword that blocks would keep the other hand from eating, drinking, throwing and aiming. The low priority puts this before Fight Club's own part. */
@Mixin(value = Item.class, priority = 500)
abstract class OtherHandMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void weaponarts$otherHandFirst(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> back) {
        if (hand == InteractionHand.MAIN_HAND && (Object) this instanceof SwordItem && OffHand.first(player)) back.setReturnValue(InteractionResultHolder.pass(player.getItemInHand(hand)));
    }
}
