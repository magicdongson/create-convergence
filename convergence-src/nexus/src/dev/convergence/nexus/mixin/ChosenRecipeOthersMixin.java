package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.convergence.nexus.RecipeChoice;
import java.util.Optional;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The crafting grids of other mods that look for their recipe themselves. None of them has a setting or an event for it. */
@Pseudo
@Mixin(targets = {"dev.convergence.terminal.TerminalMenu", "blusunrize.immersiveengineering.common.gui.CraftingTableMenu",
        "com.klikli_dev.occultism.common.container.storage.StorageControllerContainerBase", "com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench"}, remap = false)
abstract class ChosenRecipeOthersMixin {
    @SuppressWarnings("rawtypes")
    @WrapOperation(method = {"updateResult()V", "lambda$slotsChanged$0", "findRecipeForMatrix", "findVanillaRecipe"}, require = 0, remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
    private Optional nexus$chosen(RecipeManager m, RecipeType type, RecipeInput in, Level level, Operation<Optional> usual) {
        return RecipeChoice.find(RecipeChoice.owner((AbstractContainerMenu) (Object) this), m, in, level, usual, m, type, in, level);
    }
}
