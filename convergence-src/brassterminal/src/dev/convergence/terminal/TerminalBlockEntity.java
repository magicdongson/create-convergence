package dev.convergence.terminal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TerminalBlockEntity extends BlockEntity implements MenuProvider {
    /** Crafting grid of the crafting terminal (kept when the GUI closes). */
    final NonNullList<ItemStack> grid = NonNullList.withSize(9, ItemStack.EMPTY);

    public TerminalBlockEntity(BlockPos pos, BlockState state) {
        super(BrassTerminal.TERMINAL_BE.get(), pos, state);
    }

    boolean crafting() {
        return getBlockState().getBlock() instanceof TerminalBlock t && t.crafting;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new TerminalMenu(id, inv, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        ContainerHelper.saveAllItems(tag, grid, reg);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        for (int i = 0; i < grid.size(); i++) grid.set(i, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, grid, reg);
    }
}
