package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Belt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * These look at the held item but then take it out of the inventory by the number of the hotbar place, which would be another item while a tool slot is selected.
 * ItemPhysic does it on the client after a throw, Ars Nouveau when something is laid on its blocks.
 */
@Pseudo
@Mixin(targets = {"com.hollingsworth.arsnouveau.common.block.ScribesBlock", "com.hollingsworth.arsnouveau.common.block.ArcanePedestal", "com.hollingsworth.arsnouveau.common.block.ImbuementBlock",
        "com.hollingsworth.arsnouveau.common.block.EnchantingApparatusBlock"}, remap = false)
abstract class HeldRemovalMixin {
    @Redirect(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;removeItem(II)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack nexus$takeHeld(Inventory inv, int slot, int n) { return Belt.takeHeld(inv, slot, n); }
}
