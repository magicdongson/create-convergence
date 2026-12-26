package dev.convergence.supergear.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.convergence.supergear.Buffs;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

/** The game's own inventory and the creative one list only the big effect, not its hundred parts. EMI draws the list with a method of its own, which it adds first. */
@Mixin(value = EffectRenderingInventoryScreen.class, priority = 1500)
abstract class EffectListMixin {
    @ModifyExpressionValue(method = {"renderEffects", "emi$drawCenteredEffects"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getActiveEffects()Ljava/util/Collection;"))
    private Collection<MobEffectInstance> supergear$fold(Collection<MobEffectInstance> all) { return all.stream().filter(e -> !Buffs.hidden(e)).toList(); }
}
