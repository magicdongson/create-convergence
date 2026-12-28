package dev.convergence.pairdoors.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.convergence.pairdoors.PairDoors;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

/** Shows both wings at once. The server decides, and a server that disagrees puts the door back. */
@Mixin(MultiPlayerGameMode.class)
abstract class ClientUseMixin {
    @WrapMethod(method = "performUseItemOn")
    private InteractionResult pairdoors$both(LocalPlayer player, InteractionHand hand, BlockHitResult hit, Operation<InteractionResult> vanilla) {
        return PairDoors.use(player.level(), player, hit, () -> vanilla.call(player, hand, hit));
    }
}
