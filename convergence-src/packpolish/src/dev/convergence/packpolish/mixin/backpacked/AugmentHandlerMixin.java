package dev.convergence.packpolish.mixin.backpacked;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.common.InventoryAugmentSnapshot;
import com.mrcrayfish.backpacked.common.augment.AugmentHandler;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.core.ModAugmentTypes;
import dev.convergence.packpolish.Augments;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AugmentHandler.class, remap = false)
abstract class AugmentHandlerMixin {
    // Lootbound took two bays, one of them for Funnelling. Alone it now takes every drop; beside Funnelling it still obeys the filter.
    @WrapOperation(method = {"onLootDroppedByEntity", "onLootDroppedByBlock"}, at = @At(value = "INVOKE", target = "Lcom/mrcrayfish/backpacked/BackpackHelper;getBackpackInventoriesWithAugment(Lnet/minecraft/world/entity/player/Player;Lcom/mrcrayfish/backpacked/common/augment/AugmentType;Lcom/mrcrayfish/backpacked/common/augment/AugmentType;)Ljava/util/List;"))
    private static List<?> packpolish$alone(Player p, AugmentType<?> funnel, AugmentType<?> loot, Operation<List<?>> original) {
        List<?> both = original.call(p, funnel, loot);
        if (!both.isEmpty()) return both;
        return BackpackHelper.getBackpackInventoriesWithAugment(p, ModAugmentTypes.LOOTBOUND.get()).stream().map(o -> new InventoryAugmentSnapshot.Two<>(o.inventory(), Augments.all(), o.augment())).toList();
    }

    @WrapOperation(method = {"onLootDroppedByEntity", "onLootDroppedByBlock"}, at = @At(value = "INVOKE", target = "Lcom/mrcrayfish/backpacked/common/augment/AugmentHandler;funnelDropsIntoBackpack(Ljava/util/Collection;Lnet/minecraft/world/entity/player/Player;)V"))
    private static void packpolish$loot(Collection<ItemEntity> drops, Player p, Operation<Void> original) {
        Augments.LOOT.set(true);
        try { original.call(drops, p); } finally { Augments.LOOT.set(false); }
    }

    @WrapOperation(method = "funnelItemStackIntoBackpack", at = @At(value = "INVOKE", target = "Lcom/mrcrayfish/backpacked/BackpackHelper;getBackpackInventoriesWithAugment(Lnet/minecraft/world/entity/player/Player;Lcom/mrcrayfish/backpacked/common/augment/AugmentType;)Ljava/util/List;"))
    private static List<?> packpolish$into(Player p, AugmentType<?> funnel, Operation<List<?>> original) {
        List<?> packs = original.call(p, funnel);
        if (!packs.isEmpty() || !Augments.LOOT.get()) return packs;
        return BackpackHelper.getBackpackInventoriesWithAugment(p, ModAugmentTypes.LOOTBOUND.get()).stream().map(o -> new InventoryAugmentSnapshot.One<>(o.inventory(), Augments.all())).toList();
    }

    @ModifyReturnValue(method = "lambda$onPlayerPickupExperienceOrb$5", at = @At("RETURN"))
    private static boolean packpolish$press(boolean mends, Holder<?> mending, ItemStack stack) { return mends && Augments.mayMend(stack); }

    @Inject(method = "onPlayerPickupExperienceOrb", at = @At("TAIL"))
    private static void packpolish$mend(Player p, ExperienceOrb orb, CallbackInfo ci) { Augments.mend(p, orb); }

    /** Its text always said any torch; it took the plain one only. */
    @ModifyReturnValue(method = "lambda$onPlayerChangedBlockPos$7", at = @At("RETURN"))
    private static boolean packpolish$torch(boolean plain, ItemStack stack) { return plain || Augments.torch(stack); }
}
