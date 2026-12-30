package dev.convergence.weaponarts.mixin;

import com.craisinlord.fightclub.client.CombatInputClient;
import net.bettercombat.api.CombatFlags;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Better Combat swings by itself while the attack key is held. Fight Club needs a few ticks to tell a tap from a hold, and in these the spear struck once before it charged. */
@Mixin(value = CombatFlags.class, remap = false)
abstract class HoldMixin {
    @Inject(method = "isAttackDisabled", at = @At("HEAD"), cancellable = true)
    private static void weaponarts$fightClubHasTheKey(Player player, CallbackInfoReturnable<Boolean> back) {
        if (player instanceof LocalPlayer && CombatInputClient.blocksAttack()) back.setReturnValue(true);
    }
}
