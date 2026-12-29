package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Quiet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freezers, Lootr's shulkers and other containers with a lid of their own: what they play while {@link Quiet} opens them is not heard. */
@Mixin(ServerLevel.class)
abstract class QuietLevelMixin {
    @Inject(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V", at = @At("HEAD"), cancellable = true)
    private void nexus$noSound(Player p, double x, double y, double z, Holder<SoundEvent> s, SoundSource from, float volume, float pitch, long seed, CallbackInfo ci) { if (Quiet.mute()) ci.cancel(); }

    @Inject(method = "blockEvent", at = @At("HEAD"), cancellable = true)
    private void nexus$noLid(BlockPos pos, Block block, int a, int b, CallbackInfo ci) { if (Quiet.mute()) ci.cancel(); }

    @Inject(method = "gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V", at = @At("HEAD"), cancellable = true)
    private void nexus$noStir(Holder<GameEvent> event, Vec3 at, GameEvent.Context by, CallbackInfo ci) { if (Quiet.mute()) ci.cancel(); }
}
