package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.nexus.RecipeChoice;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** What stays behind (buckets, tools) comes from the chosen recipe too, not from the first one that fits. */
@Mixin(ResultSlot.class)
abstract class ChosenRemainsMixin {
    @Shadow @Final private Player player;

    @SuppressWarnings("rawtypes")
    @WrapOperation(method = "onTake", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRemainingItemsFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Lnet/minecraft/core/NonNullList;"))
    private NonNullList nexus$chosen(RecipeManager m, RecipeType type, RecipeInput in, Level level, Operation<NonNullList> usual) {
        var h = in instanceof CraftingInput c ? RecipeChoice.of(player, m, c, level) : null;
        return h == null ? usual.call(m, type, in, level) : h.value().getRemainingItems((CraftingInput) in);
    }
}
