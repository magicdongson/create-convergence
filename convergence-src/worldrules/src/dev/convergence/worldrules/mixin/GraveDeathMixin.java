package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.Graves;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Notes whose death and when in the gravestone's data, before the stone flies off. */
@Pseudo
@Mixin(targets = "it.hurts.sskirillss.yagm.event.death.service.GraveDeathService", remap = false)
abstract class GraveDeathMixin {
    @Inject(method = "place", remap = false, at = @At("HEAD"))
    private static void worldrules$died(ServerPlayer player, CompoundTag grave, CallbackInfo ci) { Graves.died(player, grave); }
}
