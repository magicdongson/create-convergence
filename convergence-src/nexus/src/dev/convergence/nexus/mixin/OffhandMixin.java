package dev.convergence.nexus.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The other inventory screens do not shift-click into the offhand either. */
@Mixin(targets = {"net.minecraft.world.inventory.InventoryMenu", "top.theillusivec4.curios.common.inventory.container.CuriosContainer", "lain.mods.cos.impl.inventory.ContainerCosArmor"})
abstract class OffhandMixin {
    @Redirect(method = "quickMoveStack", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getEquipmentSlotForItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/EquipmentSlot;"))
    private EquipmentSlot nexus$notOffhand(Player p, ItemStack s) {
        EquipmentSlot e = p.getEquipmentSlotForItem(s);
        return e == EquipmentSlot.OFFHAND ? EquipmentSlot.MAINHAND : e;
    }
}
