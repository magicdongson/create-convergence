package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Belt;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What is put in the main hand while the tool slot is selected goes to that slot, not to the hotbar. */
@Mixin(Player.class)
abstract class PlayerMixin {
    @Inject(method = "setItemSlot", at = @At("HEAD"), cancellable = true)
    private void nexus$set(EquipmentSlot slot, ItemStack s, CallbackInfo ci) {
        Player p = (Player) (Object) this;
        // the constructor of a player runs before it has an inventory
        if (slot != EquipmentSlot.MAINHAND || p.getInventory() == null || !Belt.active(p)) return;
        ItemStack old = Belt.held(p);
        Belt.setHeld(p, s);
        p.onEquipItem(slot, old, s);
        ci.cancel();
    }
}
