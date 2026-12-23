package dev.convergence.firebox;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Fuel burns only while a fan feeds it. It warms up over 30 seconds and cools twice as fast once the air or the fuel stops. */
public final class FireboxBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int WARM_UP = 600, STAYS_HOT = 400, REACH = 4;
    public static final float MIN_RPM = 64;

    private int burn, heat;
    private boolean air;
    final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.is(Firebox.FUEL); }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }  // hoppers below must not empty it
        @Override protected void onContentsChanged(int slot) { sync(); }
    };

    public FireboxBlockEntity(BlockPos pos, BlockState state) { super(Firebox.TYPE.get(), pos, state); }

    static void serverTick(Level level, BlockPos pos, BlockState state, FireboxBlockEntity be) {
        boolean check = (level.getGameTime() + pos.hashCode()) % 10 == 0;
        if (check) be.air = blown(level, pos);
        if (be.air && be.burn <= 0) be.light();
        boolean burning = be.air && be.burn > 0;
        if (burning) be.burn--;
        be.heat = Math.clamp(be.heat + (burning ? 1 : -2), 0, WARM_UP);
        boolean hot = be.heat >= WARM_UP || FireboxBlock.hot(state) && be.heat >= STAYS_HOT;
        BlockState now = state.setValue(BlazeBurnerBlock.HEAT_LEVEL, hot ? HeatLevel.SMOULDERING : HeatLevel.NONE).setValue(BlockStateProperties.LIT, be.heat > 0);
        if (now != state) level.setBlock(pos, now, Block.UPDATE_ALL);
        if (be.heat > 0 || burning) be.setChanged();
        if (check && level.getGameTime() % 20 < 10 && (be.heat > 0 || be.air)) be.sync();
    }

    private void light() {
        ItemStack s = fuel.getStackInSlot(0);
        if (s.isEmpty()) return;
        burn = Math.max(s.getBurnTime(null), 1600) / 2;  // forced air burns it twice as fast as a furnace does
        ItemStack left = s.copy();
        left.shrink(1);
        fuel.setStackInSlot(0, left);
    }

    /** An Encased Fan at 64 RPM or more, up to four blocks away with nothing solid between, blowing at a side of this block. */
    private static boolean blown(Level level, BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL)
            for (int i = 1; i <= REACH; i++) {
                BlockPos at = pos.relative(side, i);
                if (!level.isLoaded(at)) break;
                if (level.getBlockEntity(at) instanceof EncasedFanBlockEntity fan) {
                    if (fan.getAirFlowDirection() == side.getOpposite() && Math.abs(fan.getSpeed()) >= MIN_RPM) return true;
                    break;
                }
                if (level.getBlockState(at).isCollisionShapeFullBlock(level, at)) break;
            }
        return false;
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        tag.put("Fuel", fuel.serializeNBT(reg));
        tag.putInt("Burn", burn);
        tag.putInt("Heat", heat);
        tag.putBoolean("Air", air);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        fuel.deserializeNBT(reg, tag.getCompound("Fuel"));
        burn = tag.getInt("Burn");
        heat = tag.getInt("Heat");
        air = tag.getBoolean("Air");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider reg) { return saveCustomOnly(reg); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override public boolean addToGoggleTooltip(List<Component> tip, boolean sneaking) {
        tip.add(Component.literal("    ").append(Component.translatable("block.firebox.firebox")));
        boolean hot = FireboxBlock.hot(getBlockState());
        line(tip, Component.translatable(hot ? "firebox.goggles.hot" : "firebox.goggles.heat", heat * 100 / WARM_UP), hot ? ChatFormatting.GOLD : ChatFormatting.GRAY);
        ItemStack s = fuel.getStackInSlot(0);
        if (!s.isEmpty()) line(tip, Component.translatable("firebox.goggles.fuel", s.getCount(), s.getHoverName()), ChatFormatting.GRAY);
        else if (burn <= 0) line(tip, Component.translatable("firebox.goggles.no_fuel"), ChatFormatting.RED);
        if (!air) line(tip, Component.translatable("firebox.goggles.no_air", (int) MIN_RPM), ChatFormatting.RED);
        return true;
    }

    private static void line(List<Component> tip, net.minecraft.network.chat.MutableComponent text, ChatFormatting colour) {
        tip.add(Component.literal("     ").append(text.withStyle(colour)));
    }
}
