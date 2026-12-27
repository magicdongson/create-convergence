package dev.convergence.nexus.mixin;

import dev.convergence.nexus.Belt;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** While the tool slot is selected, the held item is the tool in its Curios slot. See {@link Belt}. */
@Mixin(Inventory.class)
abstract class InventoryMixin implements Belt.Holder {
    @Shadow @Final public Player player;
    @Shadow public int selected;
    @Unique private int nexus$belt = -1;

    @Override public int nexus$belt() { return nexus$belt; }
    @Override public void nexus$belt(int n) { nexus$belt = n; }

    @Inject(method = "getSelected", at = @At("HEAD"), cancellable = true)
    private void nexus$held(CallbackInfoReturnable<ItemStack> ci) { if (nexus$belt >= 0) ci.setReturnValue(Belt.held(player)); }

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void nexus$speed(BlockState state, CallbackInfoReturnable<Float> ci) { if (nexus$belt >= 0) ci.setReturnValue(Belt.held(player).getDestroySpeed(state)); }

    /** The drop key. */
    @Inject(method = "removeFromSelected", at = @At("HEAD"), cancellable = true)
    private void nexus$drop(boolean all, CallbackInfoReturnable<ItemStack> ci) {
        if (nexus$belt < 0) return;
        ci.setReturnValue(Belt.takeHeld((Inventory) (Object) this, selected, all ? Belt.held(player).getCount() : 1));
    }

    /** The item in the hotbar place that was selected before is not in the hand now. */
    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;inventoryTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;IZ)V"), index = 3)
    private boolean nexus$notHeld(boolean held) { return held && nexus$belt < 0; }

    @Inject(method = "tick", at = @At("TAIL"))
    private void nexus$tick(CallbackInfo ci) {
        ItemStack s = nexus$belt < 0 ? ItemStack.EMPTY : Belt.held(player);
        if (!s.isEmpty()) s.inventoryTick(player.level(), player, selected, true);
    }

    /** Picking a block puts it in the hand, on either side. */
    @Inject(method = {"setPickedItem", "pickSlot"}, at = @At("HEAD"))
    private void nexus$pick(CallbackInfo ci) { if (nexus$belt >= 0) Belt.select(player, -1); }

    /** The wheel passes the tool slot between the last and the first place of the hotbar. */
    @Inject(method = "swapPaint", at = @At("HEAD"), cancellable = true)
    private void nexus$scroll(double way, CallbackInfo ci) {
        if (player.level().isClientSide && dev.convergence.nexus.client.BeltClient.scrollPast((Inventory) (Object) this, way)) ci.cancel();
    }
}
