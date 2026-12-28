package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.nexus.compat.SortedCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.sorted.sort.InventorySorter", remap = false)
abstract class SortedPlanMixin {
    /** The last of scheduleSort's arguments. */
    @ModifyVariable(method = "scheduleSort(Lnet/minecraft/world/inventory/AbstractContainerMenu;Ljava/util/List;IZZZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0, remap = false)
    private static boolean nexus$again(boolean viaServer) { return SortedCompat.viaServer(viaServer); }

    /** An item that cannot be picked up stays where it is, such as the satchel that is open. Sorted only asks whether it could be put down. */
    @ModifyExpressionValue(method = "pinnedSquares", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"), require = 0, remap = false)
    private static boolean nexus$fixed(boolean may, @Local Slot slot) {
        var p = Minecraft.getInstance().player;
        return may && (p == null || slot.mayPickup(p));
    }

    /** The last tie-break is the text of the components. Some mods' components print their memory address, so the order changed with every sort. */
    @Redirect(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/component/DataComponentPatch;toString()Ljava/lang/String;"), require = 0, remap = false)
    private static String nexus$steady(DataComponentPatch patch) { return patch.toString().replaceAll("@[0-9a-f]+", ""); }
}
