package dev.convergence.combine.mixin;

import dev.convergence.combine.FusedGun;
import dev.convergence.combine.Mods;
import io.redspace.irons_artifice.menu.GunContainer;
import io.redspace.irons_artifice.utils.ModifierPatchHandler;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Iron's Artifice's modifier slots, also for the combined guns: how many there are, and what goes in. */
@Mixin(value = GunContainer.class, remap = false)
public abstract class GunContainerMixin extends SimpleContainer {
    @Shadow @Final private ItemStack stack;

    @Inject(method = "sizeFromStack", at = @At("HEAD"), cancellable = true)
    private static void combine$slots(ItemStack gun, CallbackInfoReturnable<Integer> cir) {
        if (gun.getItem() instanceof FusedGun) cir.setReturnValue(Mods.slots(gun));
    }
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void combine$fits(int slot, ItemStack modifier, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() instanceof FusedGun) cir.setReturnValue(Mods.mayPlace(stack, this, slot, modifier));
    }
    /** Its own modifiers also change the gun item itself, which only its own guns understand. */
    @Redirect(method = "setChanged", at = @At(value = "INVOKE", target = "Lio/redspace/irons_artifice/utils/ModifierPatchHandler;rebuild(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/Container;)V"))
    private void combine$plain(ItemStack gun, Container in) {
        if (!(gun.getItem() instanceof FusedGun)) ModifierPatchHandler.rebuild(gun, in);
    }
    /** One modifier in a slot, also of a kind that stacks. */
    @Override public int getMaxStackSize() { return stack != null && stack.getItem() instanceof FusedGun ? 1 : super.getMaxStackSize(); }
}
