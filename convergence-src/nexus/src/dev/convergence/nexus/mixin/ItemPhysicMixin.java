package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Belt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The client's half of ItemPhysic's throw, see {@link HeldRemovalMixin}. */
@Pseudo
@Mixin(targets = "team.creative.itemphysic.client.ItemPhysicClient", remap = false)
abstract class ItemPhysicMixin {
    @Redirect(method = "gameTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;removeItem(II)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack nexus$takeHeld(Inventory inv, int slot, int n) { return Belt.takeHeld(inv, slot, n); }
}
