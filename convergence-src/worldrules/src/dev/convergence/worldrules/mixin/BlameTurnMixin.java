package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.convergence.worldrules.Blame;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

/** Each entity's turn. What a mod does in its events around it belongs to it too. */
@Mixin(ServerLevel.class)
public abstract class BlameTurnMixin {
    @WrapMethod(method = "tickNonPassenger")
    private void worldrules$turn(Entity e, Operation<Void> tick) {
        int mark = Blame.begin(e, null);
        try { tick.call(e); } finally { Blame.end(mark); }
    }

    @WrapMethod(method = "tickPassenger")
    private void worldrules$ride(Entity vehicle, Entity e, Operation<Void> tick) {
        int mark = Blame.begin(e, null);
        try { tick.call(vehicle, e); } finally { Blame.end(mark); }
    }
}
