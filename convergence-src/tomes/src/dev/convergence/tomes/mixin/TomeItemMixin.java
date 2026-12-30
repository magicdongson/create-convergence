package dev.convergence.tomes.mixin;

import dev.convergence.tomes.Casts;
import dev.convergence.tomes.Tomes;
import net.mcreator.throwback.item.SoulTomeItem;
import net.mcreator.throwback.item.TidalTomeItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The right click of both tomes. Their own procedure fires at once, wears the item out and knows nothing of an animation. */
@Mixin({SoulTomeItem.class, TidalTomeItem.class})
abstract class TomeItemMixin extends Item {
    private TomeItemMixin(Properties p) { super(p); }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void tomes$cast(Level level, Player p, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> ci) {
        ItemStack s = p.getItemInHand(hand);
        if (level.isClientSide) Tomes.onClientUse.accept(s, hand); else if (p instanceof ServerPlayer sp) Casts.request(sp, s, hand);
        ci.setReturnValue(InteractionResultHolder.consume(s)); // no swing: the book moves, not the arm
    }

    /** Minecraft allows it only for things that wear out. */
    @Override public boolean isEnchantable(ItemStack s) { return s.getMaxStackSize() == 1; }

    @Override public void inventoryTick(ItemStack s, Level level, Entity e, int slot, boolean selected) {
        super.inventoryTick(s, level, e, slot, selected);
        if (e instanceof ServerPlayer p && (p.tickCount + slot) % 20 == 0) Tomes.renew(s, p);
    }
}
