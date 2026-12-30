package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.convergence.worldrules.Blame;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;

/** Players have their turn with their connection, not with the world. */
@Mixin(ServerPlayer.class)
public abstract class BlameOwnTurnMixin {
    @WrapMethod(method = "doTick")
    private void worldrules$turn(Operation<Void> tick) {
        int mark = Blame.begin((ServerPlayer) (Object) this, null);
        try { tick.call(); } finally { Blame.end(mark); }
    }
}
