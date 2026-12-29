package dev.convergence.shaderfixes.mixin;

import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Iron's Spells asks for every creature that is drawn, and for its dot on the map, whether the player wears the ring of invisibility,
 *  and looks through all worn items each time. While drawing, the answer is kept for one tick. The server still asks each time. */
@Mixin(value = CurioBaseItem.class, remap = false)
abstract class IronsCurioOnceMixin {
    @Unique private WeakReference<LivingEntity> shaderfixes$who = new WeakReference<>(null);
    @Unique private int shaderfixes$tick;
    @Unique private boolean shaderfixes$worn;

    @Unique private static boolean shaderfixes$drawing(LivingEntity e) { return e != null && e.level().isClientSide && Minecraft.getInstance().isSameThread(); }

    @Inject(method = "isEquippedBy", at = @At("HEAD"), cancellable = true)
    private void shaderfixes$known(LivingEntity e, CallbackInfoReturnable<Boolean> cir) {
        if (shaderfixes$drawing(e) && shaderfixes$who.get() == e && shaderfixes$tick == e.tickCount) cir.setReturnValue(shaderfixes$worn);
    }

    @Inject(method = "isEquippedBy", at = @At("RETURN"))
    private void shaderfixes$keep(LivingEntity e, CallbackInfoReturnable<Boolean> cir) {
        if (!shaderfixes$drawing(e)) return;
        if (shaderfixes$who.get() != e) shaderfixes$who = new WeakReference<>(e);
        shaderfixes$tick = e.tickCount; shaderfixes$worn = cir.getReturnValueZ();
    }
}
