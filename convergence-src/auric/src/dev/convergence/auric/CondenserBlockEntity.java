package dev.convergence.auric;

import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Once a second: Source out of the jars nearby, the same amount of liquid mana into its own tank, and from there into a tank right below. One way only. */
public final class CondenserBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    /** Per second, and mB of mana for one Source. An Auric Sourcelink makes 25 Source a second. */
    public static final int RATE = 50, CAPACITY = 4000;
    public enum Status { RUNNING, NO_SOURCE, FULL, REDSTONE }

    final FluidTank tank = new FluidTank(CAPACITY) { @Override protected void onContentsChanged() { changed = true; } };
    /** What pipes and buckets see: mana comes out, nothing goes in. */
    public final IFluidHandler out = new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int i) { return tank.getFluid(); }
        @Override public int getTankCapacity(int i) { return CAPACITY; }
        @Override public boolean isFluidValid(int i, FluidStack f) { return false; }
        @Override public int fill(FluidStack f, FluidAction a) { return 0; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return tank.drain(f, a); }
        @Override public FluidStack drain(int n, FluidAction a) { return tank.drain(n, a); }
    };
    private boolean changed;
    private int last;
    private Status status = Status.NO_SOURCE;

    public CondenserBlockEntity(BlockPos pos, BlockState state) { super(Auric.CONDENSER_TYPE.get(), pos, state); }

    public static Fluid mana() { return BuiltInRegistries.FLUID.get(ResourceLocation.fromNamespaceAndPath("create_wizardry", "mana")); }
    public Status status() { return status; }
    public FluidStack fluid() { return tank.getFluid(); }

    static void serverTick(Level level, BlockPos pos, BlockState state, CondenserBlockEntity be) {
        if (Math.floorMod(level.getGameTime() + pos.hashCode(), 20) == 0) {
            be.empty(level);
            Status now = be.work(level);
            if (now != be.status) { be.status = now; be.changed = true; }
            boolean lit = now == Status.RUNNING;
            if (lit != state.getValue(BlockStateProperties.LIT)) level.setBlock(pos, state.setValue(BlockStateProperties.LIT, lit), Block.UPDATE_ALL);
        }
        if (be.changed && level.getGameTime() % 5 == 0) {
            be.changed = false;
            be.setChanged();
            level.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** Down into a tank, basin or other machine that takes mana. */
    private void empty(Level level) {
        if (tank.isEmpty()) return;
        IFluidHandler to = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.below(), Direction.UP);
        if (to == null) return;
        int took = to.fill(tank.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
        if (took > 0) tank.drain(took, IFluidHandler.FluidAction.EXECUTE);
    }

    private Status work(Level level) {
        last = 0;
        if (level.hasNeighborSignal(worldPosition)) return Status.REDSTONE;
        int want = Math.min(RATE, tank.getSpace());
        if (want <= 0) return Status.FULL;
        for (var jar : SourceUtil.canTakeSource(worldPosition, level, AuricBlockEntity.REACH)) {
            ISourceTile s = jar.getSource();
            int n = Math.min(want - last, s.getSource());
            if (n <= 0) continue;
            int before = s.getSource();
            s.removeSource(n);
            n = Math.max(0, before - s.getSource());  // only what really left the jar
            if (n == 0) continue;
            last += n;
            ParticleUtil.spawnFollowProjectile(level, jar.getCurrentPos(), worldPosition, new ParticleColor(90, 170, 255));
            if (last >= want) break;
        }
        if (last <= 0) return Status.NO_SOURCE;
        tank.fill(new FluidStack(mana(), last), IFluidHandler.FluidAction.EXECUTE);
        return Status.RUNNING;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        tag.put("Tank", tank.writeToNBT(reg, new CompoundTag()));
        tag.putString("Status", status.name());
        tag.putInt("Last", last);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        tank.readFromNBT(reg, tag.getCompound("Tank"));
        for (Status s : Status.values()) if (s.name().equals(tag.getString("Status"))) status = s;
        last = tag.getInt("Last");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider reg) { return saveCustomOnly(reg); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override public boolean addToGoggleTooltip(List<Component> tip, boolean sneaking) {
        tip.add(Component.literal("    ").append(Component.translatable("block.auric.mana_condenser")));
        line(tip, Component.translatable("auric.goggles.tank", tank.getFluidAmount(), CAPACITY).withStyle(ChatFormatting.GRAY));
        if (status == Status.RUNNING) line(tip, Component.translatable("auric.goggles.condensing", last, last).withStyle(ChatFormatting.AQUA));
        else line(tip, Component.translatable("auric.condenser." + status.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.RED));
        return true;
    }

    private static void line(List<Component> tip, MutableComponent text) { tip.add(Component.literal("     ").append(text)); }
}
