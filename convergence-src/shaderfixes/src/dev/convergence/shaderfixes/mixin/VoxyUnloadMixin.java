// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.shaderfixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import me.cortex.voxy.common.world.ActiveSectionTracker;
import me.cortex.voxy.common.world.WorldSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Voxy puts a piece of land away when nobody holds it. If it was changed while it waited to be saved, the one who saves it can let go of it right between the question "has it to be saved?" and the putting away.
 * Voxy then stops with "Section freed while marked as dirty" and never gives its lock back: every thread that wants land waits for it, and the game stands still when the chunks are built anew.
 * Such a piece is not put away but asked for once more, now with nobody else holding it, and so it is saved first.
 */
@Mixin(value = ActiveSectionTracker.class, remap = false)
abstract class VoxyUnloadMixin {
    @Shadow abstract void tryUnload(WorldSection section, int hints);

    @WrapOperation(method = "tryUnload", at = @At(value = "INVOKE", target = "Lme/cortex/voxy/common/world/WorldSection;trySetFreed()Z"))
    private boolean shaderfixes$changed(WorldSection section, Operation<Boolean> freed, @Share("again") LocalBooleanRef again) {
        try { return freed.call(section); }
        catch (IllegalStateException e) {
            // it is marked as free by now, and nobody can have taken it since: that needs the lock held here
            if (((ActiveSectionTracker) (Object) this).engine == null || section.getRefCount() != 0 || !section.shouldSave()) throw e;
            ((VoxySectionAccess) (Object) section).shaderfixes$alive();
            again.set(true);
            return false;
        }
    }

    @Inject(method = "tryUnload", at = @At("RETURN"))
    private void shaderfixes$again(WorldSection section, int hints, CallbackInfo ci, @Share("again") LocalBooleanRef again) {
        if (again.get()) { again.set(false); dev.convergence.shaderfixes.FarAir.again.incrementAndGet(); tryUnload(section, hints); }
    }
}
