package dev.convergence.nexus.mixin;

import com.minecraftserverzone.weaponmaster.setup.playerdata.IPlayerData;
import dev.convergence.nexus.BodyTools;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What the server tells the other players about this one's body. See {@link BodyTools}. */
@Pseudo
@Mixin(targets = "com.minecraftserverzone.weaponmaster.setup.events_on_server.ForgeEvents", remap = false)
abstract class BodyToolsServerMixin {
    /** Only the server thread sets and reads it: the method does nothing on the client. */
    @Unique private static BodyTools.View nexus$view;

    @Inject(method = "playerTick", at = @At("HEAD"), require = 0, remap = false)
    private static void nexus$look(PlayerTickEvent.Post e, CallbackInfo ci) {
        var p = e.getEntity();
        if (p.level().isClientSide()) return;
        var d = ((IPlayerData) p).getPlayerData();
        nexus$view = d == null ? null : BodyTools.view(p, d.whitelist, d.blacklist, d.toggleSlots);
    }

    @Redirect(method = "playerTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;"), require = 0, remap = false)
    private static ItemStack nexus$item(Inventory inv, int slot) { return nexus$view == null ? inv.getItem(slot) : nexus$view.get(inv, slot); }

    @Redirect(method = "playerTick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Inventory;selected:I", opcode = Opcodes.GETFIELD), require = 0, remap = false)
    private static int nexus$selected(Inventory inv) { return nexus$view == null ? inv.selected : nexus$view.selected(); }
}
