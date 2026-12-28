package dev.convergence.wildorchard.mixincontraption;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.sshakusora.kaleidoscope_contraption.content.behaviour.interaction.ChoppingBoardBlockMovingInteraction;
import com.sshakusora.kaleidoscope_contraption.util.ContraptionInteractionUtil;
import dev.convergence.wildorchard.BonusSeed;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The same for a board on a moving contraption. */
@Mixin(ChoppingBoardBlockMovingInteraction.class)
abstract class MovingChoppingBoardMixin {
    @Inject(method = "tryTakeOutResult", at = @At(value = "INVOKE", target = "Lcom/sshakusora/kaleidoscope_contraption/content/behaviour/interaction/ChoppingBoardBlockMovingInteraction;resetChoppingBoard(Lcom/simibubi/create/content/contraptions/AbstractContraptionEntity;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$StructureBlockInfo;)V"))
    private void wildorchard$seed(Player player, AbstractContraptionEntity contraption, BlockPos pos, BlockState state, CompoundTag nbt, StructureTemplate.StructureBlockInfo info, CallbackInfoReturnable<Boolean> ci) {
        var level = contraption.level();
        ItemStack seed = BonusSeed.roll(ItemStack.parseOptional(level.registryAccess(), nbt.getCompound("CurrentCutStack")), level.random);
        if (!seed.isEmpty()) ContraptionInteractionUtil.popResource(contraption, pos, seed);
    }
}
