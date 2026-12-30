package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.nexus.RecipeChoice;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The inventory's grid and the crafting table. A recipe the vanilla recipe book just laid out comes first, as in the game. */
@Mixin(CraftingMenu.class)
abstract class ChosenRecipeMixin {
    @SuppressWarnings("rawtypes")
    @WrapOperation(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;"))
    private static Optional nexus$chosen(RecipeManager m, RecipeType type, RecipeInput in, Level level, RecipeHolder laid, Operation<Optional> usual, @Local(argsOnly = true) Player p) {
        return laid != null ? usual.call(m, type, in, level, laid) : RecipeChoice.find(p, m, in, level, usual, m, type, in, level, laid);
    }
}
