package dev.convergence.throwbackfit.mixin;

import net.mcreator.throwback.entity.SporecasterMissileEntity;
import net.mcreator.throwback.init.ThrowbackModItems;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The Sporecaster shot a block of green concrete powder: the author's stand-in. It shoots the mod's own jungle spores. */
@Mixin(SporecasterMissileEntity.class)
abstract class SporeMixin {
    @Unique private static ItemStack throwbackfit$spores;

    @Inject(method = "getItem", at = @At("HEAD"), cancellable = true)
    private void throwbackfit$look(CallbackInfoReturnable<ItemStack> cir) {
        if (throwbackfit$spores == null) throwbackfit$spores = new ItemStack(ThrowbackModItems.JUNGLE_SPORES.get());
        cir.setReturnValue(throwbackfit$spores);
    }
}
