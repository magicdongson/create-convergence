package dev.convergence.wildorchard.mixin;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity;
import dev.convergence.wildorchard.BonusSeed;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Results of a chopping board have no chances, so the extra seed is rolled when the pieces come off. */
@Mixin(ChoppingBoardBlockEntity.class)
abstract class ChoppingBoardMixin {
    @Shadow private ItemStack currentCutStack;

    @Inject(method = "onCutItem", at = @At(value = "INVOKE", target = "Lcom/github/ysbbbbbb/kaleidoscopecookery/blockentity/kitchen/ChoppingBoardBlockEntity;resetBoardData()V"))
    private void wildorchard$seed(Level level, LivingEntity user, ItemStack knife, CallbackInfoReturnable<Boolean> ci) {
        if (!level.isClientSide) ChoppingBoardBlockEntity.popResource(level, ((ChoppingBoardBlockEntity) (Object) this).getBlockPos(), BonusSeed.roll(currentCutStack, level.random));
    }
}
