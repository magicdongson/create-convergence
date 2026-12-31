package dev.convergence.auric;

import com.hollingsworth.arsnouveau.api.source.ISourceTile;
import com.hollingsworth.arsnouveau.api.source.ISpecialSourceProvider;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.aura.VisRelayHelper;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Once a second: room in the jars first, then the vis, then the Source. So no vis is ever drawn for nothing. */
public final class AuricBlockEntity extends BlockEntity implements IHaveGoggleInformation {
    public static final int REACH = 5;
    public enum Status { RUNNING, NO_JAR, NO_VIS, LOW, REDSTONE }

    private Status status = Status.NO_VIS;
    private float flux;
    /** Client only: the orb's turn, eased between slow and fast. */
    public float turn, lastTurn, speed = 1;

    public AuricBlockEntity(BlockPos pos, BlockState state) { super(Auric.TYPE.get(), pos, state); }

    public Status status() { return status; }
    public Primal primal() { return getBlockState().getValue(AuricBlock.PRIMAL); }

    static void clientTick(Level level, BlockPos pos, BlockState state, AuricBlockEntity be) {
        be.speed += ((state.getValue(BlockStateProperties.LIT) ? 9 : 1) - be.speed) * 0.05F;
        be.lastTurn = be.turn;
        be.turn += be.speed;
        if (be.turn > 36000) { be.turn -= 36000; be.lastTurn -= 36000; }
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, AuricBlockEntity be) {
        if (Math.floorMod(level.getGameTime() + pos.hashCode(), 20) != 0) return;
        Status now = be.work((ServerLevel) level, state.getValue(AuricBlock.PRIMAL));
        if (now != be.status) { be.status = now; be.setChanged(); level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS); }
        boolean lit = now == Status.RUNNING;
        if (lit != state.getValue(BlockStateProperties.LIT)) level.setBlock(pos, state.setValue(BlockStateProperties.LIT, lit), Block.UPDATE_ALL);
    }

    private Status work(ServerLevel level, Primal p) {
        if (level.hasNeighborSignal(worldPosition)) return Status.REDSTONE;
        List<ISpecialSourceProvider> jars = SourceUtil.canGiveSource(worldPosition, level, REACH);
        int room = 0;
        for (var j : jars) room += room(j.getSource());
        if (room < p.source) return Status.NO_JAR;
        int there = VisRelayHelper.drainCentivis(level, worldPosition, p.aspect, p.centivis, true);
        if (there < p.centivis) return there <= 0 ? Status.NO_VIS : Status.LOW;
        if (VisRelayHelper.drainCentivis(level, worldPosition, p.aspect, p.centivis, false) < p.centivis) return Status.LOW;
        int left = p.source;
        for (var j : jars) {
            ISourceTile jar = j.getSource();
            int put = Math.min(left, room(jar));
            if (put <= 0) continue;
            jar.addSource(put);
            left -= put;
            ParticleUtil.spawnFollowProjectile(level, worldPosition, j.getCurrentPos(), new ParticleColor(p.colour >> 16 & 255, p.colour >> 8 & 255, p.colour & 255));
            if (left == 0) break;
        }
        flux += p.flux;
        if (flux >= 1) { AuraHelper.polluteAura(level, worldPosition, 1, true); flux -= 1; }
        setChanged();
        return Status.RUNNING;
    }

    private static int room(ISourceTile t) { return Math.max(0, t.getMaxSource() - t.getSource()); }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.saveAdditional(tag, reg);
        tag.putString("Status", status.name());
        tag.putFloat("Flux", flux);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider reg) {
        super.loadAdditional(tag, reg);
        for (Status s : Status.values()) if (s.name().equals(tag.getString("Status"))) status = s;
        flux = tag.getFloat("Flux");
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider reg) { return saveCustomOnly(reg); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override public boolean addToGoggleTooltip(List<Component> tip, boolean sneaking) {
        Primal p = primal();
        tip.add(Component.literal("    ").append(Component.translatable("block.auric.auric_sourcelink")));
        line(tip, Component.translatable("auric.goggles.tuned", p.title()).withStyle(ChatFormatting.GRAY));
        if (status == Status.RUNNING) line(tip, Component.translatable("auric.goggles.running", p.vis(), p.source).withStyle(ChatFormatting.GOLD));
        else line(tip, Component.translatable("auric.status." + status.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.RED));
        return true;
    }

    private static void line(List<Component> tip, MutableComponent text) { tip.add(Component.literal("     ").append(text)); }
}
