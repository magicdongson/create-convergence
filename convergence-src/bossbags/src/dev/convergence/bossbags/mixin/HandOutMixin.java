package dev.convergence.bossbags.mixin;

import dev.convergence.bossbags.HandOut;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Some bosses put their reward straight into inventories. */
@Mixin(ItemHandlerHelper.class)
abstract class HandOutMixin {
    @Inject(method = "giveItemToPlayer(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", at = @At("HEAD"), cancellable = true)
    private static void bossbags$replaced(Player player, ItemStack stack, int slot, CallbackInfo ci) { if (HandOut.stop(player, stack)) ci.cancel(); }
}
