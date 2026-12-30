package dev.convergence.weaponarts.mixin;

import dev.convergence.weaponarts.WeaponArts;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fight Club lets everything block that is a sword for the game's code: staffs, axes and hammers too, and swords whose right click casts a spell. */
@Mixin(value = Item.class, priority = 1500)
abstract class BlockingSwordMixin {
    @Dynamic("added by Fight Club's ItemDefaultsMixin")
    @Inject(method = "fightClub$isBlockingSword", at = @At("HEAD"), cancellable = true, remap = false)
    private static void weaponarts$noSword(Item item, CallbackInfoReturnable<Boolean> back) {
        if (item.builtInRegistryHolder().is(WeaponArts.NO_BLOCK)) back.setReturnValue(false);
    }
}
