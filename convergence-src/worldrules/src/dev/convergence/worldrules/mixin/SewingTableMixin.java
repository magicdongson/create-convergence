package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.Coats;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sewing a coat on takes one of its uses instead of the whole coat. */
@Pseudo
@Mixin(targets = "sfiomn.legendarysurvivaloverhaul.common.containers.SewingTableContainer", remap = false)
abstract class SewingTableMixin extends ItemCombinerMenu {
    private SewingTableMixin(MenuType<?> type, int id, Inventory inv, ContainerLevelAccess access) { super(type, id, inv, access); }

    @Inject(method = "shrinkStackInSlot", at = @At("HEAD"), cancellable = true, remap = false)
    private void worldrules$useOnce(int slot, CallbackInfo ci) {
        ItemStack coat = inputSlots.getItem(slot);
        if (slot != 1 || !Coats.is(coat)) return;
        ItemStack used = Coats.used(coat);
        if (used.isEmpty()) return; // the last use: the table takes the coat as before
        ci.cancel();
        if (coat.getCount() == 1) {
            inputSlots.setItem(1, used);
            return;
        }
        // of several the fresh ones stay on the table and the one that was used goes to the player
        inputSlots.setItem(1, coat.copyWithCount(coat.getCount() - 1));
        if (!player.level().isClientSide) player.getInventory().placeItemBackInInventory(used);
    }
}
