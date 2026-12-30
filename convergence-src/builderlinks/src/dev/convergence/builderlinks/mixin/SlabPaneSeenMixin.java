package dev.convergence.builderlinks.mixin;

import dev.convergence.builderlinks.SlabPanes;
import dev.convergence.builderlinks.Windows;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import org.spongepowered.asm.mixin.Mixin;

/** Glass that joins asks its neighbours what they look like. A slab with a pane in it answers a pane with that pane. */
@Mixin(BlockState.class)
abstract class SlabPaneSeenMixin implements IBlockStateExtension {
    @Override
    public BlockState getAppearance(BlockAndTintGetter level, BlockPos pos, Direction side, BlockState asking, BlockPos from) {
        BlockState me = (BlockState) (Object) this;
        if (asking != null && from != null && !(me.getBlock() instanceof IronBarsBlock) && (asking.getBlock() instanceof IronBarsBlock || Windows.framed(asking))) {
            BlockState pane = SlabPanes.seen(level, pos, from);
            if (pane != null) return pane;
        }
        return me.getBlock().getAppearance(me, level, pos, side, asking, from);
    }
}
