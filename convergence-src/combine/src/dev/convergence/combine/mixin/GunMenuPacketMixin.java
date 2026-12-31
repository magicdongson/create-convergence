package dev.convergence.combine.mixin;

import dev.convergence.combine.FusedGun;
import io.redspace.irons_artifice.menu.GunContainer;
import io.redspace.irons_artifice.menu.GunModifierMenu;
import io.redspace.irons_artifice.network.packets.ServerboundOpenModifierMenuPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The key for a gun's modifiers opens the same menu for a combined gun. */
@Mixin(value = ServerboundOpenModifierMenuPacket.class, remap = false)
public class GunMenuPacketMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private static void combine$open(ServerboundOpenModifierMenuPacket packet, IPayloadContext context, CallbackInfo ci) {
        if (!(context.player() instanceof ServerPlayer p) || !(p.getMainHandItem().getItem() instanceof FusedGun)) return;
        ci.cancel();
        if (!p.isAlive() || p.isSpectator()) return;
        p.stopUsingItem();
        ItemStack gun = p.getMainHandItem();
        p.openMenu(new SimpleMenuProvider((id, inventory, who) -> new GunModifierMenu(id, inventory, new GunContainer(gun)), gun.getHoverName()));
    }
}
