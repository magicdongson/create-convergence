package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.nexus.RecipeChoice;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Ars Nouveau's crafting lectern works out the result in the block, for each player apart: once to show it and once more when it is taken. */
@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.common.block.tile.CraftingLecternTile", remap = false)
abstract class ChosenRecipeLecternMixin {
    private static final String FIND = "Lnet/minecraft/world/item/crafting/RecipeManager;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;";

    @SuppressWarnings("rawtypes")
    @WrapOperation(method = "updateCraftResult", require = 0, remap = false, at = @At(value = "INVOKE", remap = false, target = FIND))
    private Optional nexus$shown(RecipeManager m, RecipeType type, RecipeInput in, Level level, Operation<Optional> usual, @Local(argsOnly = true) UUID id) {
        Player p = level == null || id == null ? null : level.getPlayerByUUID(id);
        return RecipeChoice.find(p, m, in, level, usual, m, type, in, level);
    }

    @SuppressWarnings("rawtypes")
    @WrapOperation(method = "craft", require = 0, remap = false, at = @At(value = "INVOKE", remap = false, target = FIND))
    private Optional nexus$taken(RecipeManager m, RecipeType type, RecipeInput in, Level level, Operation<Optional> usual, @Local(argsOnly = true) ServerPlayer p) {
        return RecipeChoice.find(p, m, in, level, usual, m, type, in, level);
    }
}
