package dev.convergence.alloygear.mixin;

import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import dev.convergence.alloygear.DepotRepair;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** The press works laid-on metal into a tool or head. */
@Mixin(value = MechanicalPressBlockEntity.class, remap = false)
abstract class MechanicalPressMixin {
    @Inject(method = "tryProcessOnBelt", at = @At("HEAD"), cancellable = true)
    private void alloygear$repair(TransportedItemStack input, List<ItemStack> out, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        if (DepotRepair.press(input, out, simulate)) {
            if (!simulate) ((MechanicalPressBlockEntity) (Object) this).onItemPressed(input.stack);
            cir.setReturnValue(true);
        }
    }
}
