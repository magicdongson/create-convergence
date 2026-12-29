package dev.convergence.builderlinks;

import com.mojang.serialization.Codec;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The Create wrench takes a pane or a bar off the block beside it. A pane works its sides out anew whenever a neighbour changes,
 * so the sides that were cut are kept in the chunk: position to a bit for each horizontal direction.
 */
public final class Panes {
    /** Wheels, bearings, belts and other moving parts: nothing connects to them. */
    public static final TagKey<Block> IGNORED = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BuilderLinks.ID, "panes_ignore"));
    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, BuilderLinks.ID);
    static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<Long, Integer>>> CUTS = TYPES.register("cut_panes", () ->
            AttachmentType.<Map<Long, Integer>>builder(() -> new HashMap<>())
                    .serialize(Codec.unboundedMap(Codec.STRING.xmap(Long::valueOf, String::valueOf), Codec.INT), m -> !m.isEmpty())
                    .sync(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.VAR_LONG, ByteBufCodecs.VAR_INT)).build());

    private static int bit(Direction d) { return 1 << d.get2DDataValue(); }

    private static int mask(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) return 0;
        var m = level.getChunkAt(pos).getExistingDataOrNull(CUTS);
        return m == null ? 0 : m.getOrDefault(pos.asLong(), 0);
    }

    public static boolean isCut(Level level, BlockPos pos, Direction side) { return (mask(level, pos) & bit(side)) != 0; }

    private static void setMask(Level level, BlockPos pos, int mask) {
        if (level.isClientSide || mask(level, pos) == mask) return;
        var chunk = level.getChunkAt(pos);
        var m = new HashMap<>(chunk.getData(CUTS));
        if (mask == 0) m.remove(pos.asLong()); else m.put(pos.asLong(), mask);
        chunk.setData(CUTS, m);
        chunk.setUnsaved(true);
    }

    public static void forget(Level level, BlockPos pos) { setMask(level, pos, 0); }

    private static boolean isPane(BlockState s) { return s.getBlock() instanceof IronBarsBlock && s.hasProperty(PipeBlock.NORTH) && s.hasProperty(PipeBlock.EAST) && s.hasProperty(PipeBlock.SOUTH) && s.hasProperty(PipeBlock.WEST); }

    private static boolean wouldAttach(Level level, BlockPos pos, BlockState s, Direction d) {
        BlockPos n = pos.relative(d);
        BlockState ns = level.getBlockState(n);
        return ((IronBarsBlock) s.getBlock()).attachsTo(ns, ns.isFaceSturdy(level, n, d.getOpposite())) || Thin.meetsPane(level, n, d.getOpposite());
    }

    /** A pane, or a pane in a frame. */
    private static boolean canCut(Level level, BlockPos pos, BlockState s) { return isPane(s) || Thin.anyThin(Thin.parts(Thin.at(level, pos))); }

    private static boolean joined(Level level, BlockPos pos, BlockState s, Direction d) { return isPane(s) ? s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d)) : Thin.joined(level, pos, d); }

    /** The side that was meant: the arm under the crosshair, or for the post in the middle the face that was clicked. */
    static Direction side(Level level, BlockPos pos, BlockState s, BlockHitResult hit) {
        double x = hit.getLocation().x - pos.getX() - 0.5, z = hit.getLocation().z - pos.getZ() - 0.5;
        Direction ew = x > 0 ? Direction.EAST : Direction.WEST, ns = z > 0 ? Direction.SOUTH : Direction.NORTH, face = hit.getDirection();
        boolean post = Math.max(Math.abs(x), Math.abs(z)) < 0.07;
        Direction first = post && face.getAxis().isHorizontal() ? face : Math.abs(x) >= Math.abs(z) ? ew : ns;
        for (Direction d : new Direction[] {first, Math.abs(x) >= Math.abs(z) ? ew : ns, Math.abs(x) >= Math.abs(z) ? ns : ew, first.getOpposite()})
            if (joined(level, pos, s, d) || isCut(level, pos, d)) return d;
        return null;
    }

    /** @return whether there was something to cut or to join there */
    public static boolean toggle(Level level, BlockPos pos, Direction d) {
        BlockState s = level.getBlockState(pos);
        if (!canCut(level, pos, s)) return false;
        boolean cut = joined(level, pos, s, d);
        if (!cut && !isCut(level, pos, d)) return false;
        if (level.isClientSide) return true;
        set(level, pos, d, cut);
        BlockPos n = pos.relative(d);
        if (canCut(level, n, level.getBlockState(n))) set(level, n, d.getOpposite(), cut); // two panes let go of each other
        AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos, 1, level.random.nextFloat() + 0.5F);
        return true;
    }

    private static void set(Level level, BlockPos pos, Direction d, boolean cut) {
        BlockState s = level.getBlockState(pos);
        int m = mask(level, pos);
        setMask(level, pos, cut ? m | bit(d) : m & ~bit(d));
        if (!isPane(s)) { level.sendBlockUpdated(pos, s, s, Block.UPDATE_CLIENTS); return; }
        level.setBlock(pos, s.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), !cut && wouldAttach(level, pos, s, d)), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    /** On a framed block of two parts only the pane is cut; the other half keeps what the wrench does to it. */
    private static boolean onPane(Level level, BlockPos pos, BlockHitResult hit) {
        var parts = Thin.parts(Thin.at(level, pos));
        double x = hit.getLocation().x - pos.getX() - hit.getDirection().getStepX() * 0.01, y = hit.getLocation().y - pos.getY() - hit.getDirection().getStepY() * 0.01, z = hit.getLocation().z - pos.getZ() - hit.getDirection().getStepZ() * 0.01;
        for (var p : parts) if (p.thin()) for (var b : Thin.full(p.shape()).toAabbs()) if (b.contains(x, y, z)) return true;
        return false;
    }

    static void onClick(PlayerInteractEvent.RightClickBlock e) {
        var p = e.getEntity();
        if (e.isCanceled() || !AllItems.WRENCH.isIn(e.getItemStack()) || p.isShiftKeyDown() || p.isSpectator() || !p.mayBuild()) return;
        Level level = e.getLevel();
        BlockState s = level.getBlockState(e.getPos());
        if (!canCut(level, e.getPos(), s) || !level.mayInteract(p, e.getPos())) return;
        if (!isPane(s) && !onPane(level, e.getPos(), e.getHitVec())) return;
        Direction d = side(level, e.getPos(), s, e.getHitVec());
        if (d == null || !toggle(level, e.getPos(), d)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
