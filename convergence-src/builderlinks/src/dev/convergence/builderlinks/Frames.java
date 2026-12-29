package dev.convergence.builderlinks;

import com.kruf.createcopycatcasing.copycat.CopycatMaterial;
import com.kruf.createcopycatcasing.copycat.ICopycatEncasedBlock;
import com.kruf.createcopycatcasing.registry.BlockRegistry;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;
import xfacthd.framedblocks.api.camo.CamoContainer;
import xfacthd.framedblocks.api.camo.CamoContainerHelper;
import xfacthd.framedblocks.api.camo.empty.EmptyCamoContainer;
import xfacthd.framedblocks.api.util.CamoList;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.common.block.IFramedDoubleBlock;

/** Framed blocks as the look of a Copycat Casing: the shaft runs through the framed shape, camo and all. */
public final class Frames {
    /** The framed blocks that are only a shape. Doors, chests, buttons and the like do something of their own and stay out. */
    public static final TagKey<Block> SHAPES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BuilderLinks.ID, "casing_frames"));

    public static boolean framed(BlockState s) { return s != null && s.getBlock() instanceof IFramedBlock; }

    public static FramedBlockEntity frame(BlockGetter level, BlockPos pos) {
        CopycatMaterial m = ICopycatEncasedBlock.copycatAt(level, pos);
        return m == null ? null : ((Framed) m).links$frame();
    }

    /** A click on a casing. @return null to let the casing mod go on */
    public static ItemInteractionResult use(ItemStack stack, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        CopycatMaterial m = ICopycatEncasedBlock.copycatAt(level, pos);
        if (m == null || !player.mayBuild()) return null;
        if (takeOff(stack, level, pos, player, hit, m)) return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (!(stack.getItem() instanceof BlockItem item)) return null;
        Block block = item.getBlock();
        if (block instanceof IFramedBlock framed) {
            if (!block.defaultBlockState().is(SHAPES)) return null;
            if (m.get().is(block)) { // the same one again turns it, as the casing does with logs
                BlockState turned = framed.rotate(m.get(), hit, Rotation.CLOCKWISE_90);
                if (turned == m.get()) turned = framed.rotate(m.get(), Direction.UP, Rotation.CLOCKWISE_90); // many shapes turn only by some of their faces
                if (turned == m.get()) return null;
                if (!level.isClientSide) {
                    m.set(turned);
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75F, 0.95F);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (m.has()) return null;
            if (!level.isClientSide) {
                var ctx = new BlockPlaceContext(level, player, hand, stack, hit) {{ replaceClicked = true; }};
                BlockState s = block.getStateForPlacement(ctx);
                ((Framed) m).links$setFrame(tagOf(stack));
                m.set(dry(s == null || !s.is(block) ? block.defaultBlockState() : s), stack);
                if (!player.isCreative()) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1, 0.75F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        FramedBlockEntity be = ((Framed) m).links$frame();
        if (be == null || !block.defaultBlockState().isCollisionShapeFullBlock(level, pos) && PaneCamo.glassOf(stack) == null) return null;
        // a frame with no camo yet takes one, just as it would standing by itself: on the half that was clicked
        boolean second = second(be, pos, hit);
        if (!camo(be, second).isEmpty()) return null; // the other half stays as it is, so a held button fills one half only
        var factory = CamoContainerHelper.findCamoFactory(stack);
        if (factory == null) return null;
        CamoContainer<?, ?> camo = factory.applyCamo(level, pos, player, stack);
        if (camo == null) return null;
        if (!level.isClientSide) {
            setCamo(level, pos, m, be, second, camo);
            level.playSound(null, pos, camo.getContent().getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1, 0.75F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static CamoContainer<?, ?> camo(FramedBlockEntity be, boolean second) { return second && be instanceof IFramedDoubleBlockEntity two ? two.getCamoTwo() : be.getCamo(); }

    private static void setCamo(Level level, BlockPos pos, CopycatMaterial m, FramedBlockEntity be, boolean second, CamoContainer<?, ?> camo) {
        CompoundTag t = be.saveCustomOnly(level.registryAccess());
        t.put(second ? IFramedDoubleBlockEntity.CAMO_TWO_NBT_KEY : FramedBlockEntity.CAMO_NBT_KEY, CamoContainerHelper.writeToDisk(camo));
        ItemStack item = m.getConsumedItem().isEmpty() ? new ItemStack(m.get().getBlock()) : m.getConsumedItem().copy();
        CamoList all = !(be instanceof IFramedDoubleBlockEntity two) ? CamoList.of(camo) : second ? CamoList.of(be.getCamo(), camo) : CamoList.of(camo, two.getCamoTwo());
        if (all.isEmptyOrContentsEmpty()) item.remove(Utils.DC_TYPE_CAMO_LIST.value()); else item.set(Utils.DC_TYPE_CAMO_LIST.value(), all);
        ((Framed) m).links$setFrame(t);
        m.set(m.get(), item);
        Thin.poke(level, pos);
    }

    /** Whether the second half of a framed block was clicked: the half that is nearest to a point just under the face. */
    private static boolean second(FramedBlockEntity be, BlockPos pos, BlockHitResult hit) {
        if (!(be instanceof IFramedDoubleBlockEntity) || !(be.getBlockState().getBlock() instanceof IFramedDoubleBlock two)) return false;
        var pair = two.getCache(be.getBlockState()).getBlockPair();
        Direction d = hit.getDirection();
        Vec3 at = hit.getLocation().subtract(pos.getX() + d.getStepX() * 0.03, pos.getY() + d.getStepY() * 0.03, pos.getZ() + d.getStepZ() * 0.03);
        return far(pair.getB(), at) < far(pair.getA(), at);
    }

    private static double far(BlockState part, Vec3 at) {
        double best = 9;
        for (var b : Thin.full(part).toAabbs()) best = Math.min(best, b.distanceToSqr(at));
        return best;
    }

    /** The Framed Hammer takes the camo off the half that was clicked, as it does from a framed block. */
    private static boolean takeOff(ItemStack stack, Level level, BlockPos pos, Player player, BlockHitResult hit, CopycatMaterial m) {
        FramedBlockEntity be = ((Framed) m).links$frame();
        if (be == null || stack.isEmpty()) return false;
        boolean second = second(be, pos, hit);
        CamoContainer<?, ?> camo = camo(be, second);
        if (camo.isEmpty() || !CamoContainerHelper.isValidRemovalTool(camo, stack) || !CamoContainerHelper.removeCamo(camo, level, pos, player, stack)) return false;
        if (!level.isClientSide) setCamo(level, pos, m, be, second, EmptyCamoContainer.EMPTY);
        return true;
    }

    private static BlockState dry(BlockState s) { return s.hasProperty(BlockStateProperties.WATERLOGGED) ? s.setValue(BlockStateProperties.WATERLOGGED, false) : s; }

    /** What a framed block placed from this item would save. */
    private static CompoundTag tagOf(ItemStack stack) {
        CompoundTag t = new CompoundTag();
        CamoList camos = stack.getOrDefault(Utils.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY);
        t.put(FramedBlockEntity.CAMO_NBT_KEY, CamoContainerHelper.writeToDisk(camos.getCamo(0)));
        t.put(IFramedDoubleBlockEntity.CAMO_TWO_NBT_KEY, CamoContainerHelper.writeToDisk(camos.getCamo(1)));
        var cfg = stack.get(Utils.DC_TYPE_FRAME_CONFIG.value());
        if (cfg != null) { t.putBoolean("glowing", cfg.glowing()); t.putBoolean("intangible", cfg.intangible()); t.putBoolean("reinforced", cfg.reinforced()); }
        t.putByte("updated", (byte) 3);
        return t;
    }

    /** A framed block that already stands takes a shaft or cogwheel in when a Copycat Casing is in the other hand. The shaft runs through the face that was clicked. */
    static void onClick(PlayerInteractEvent.RightClickBlock e) {
        Player p = e.getEntity();
        Level level = e.getLevel();
        BlockPos pos = e.getPos();
        if (e.isCanceled() || e.getHand() != InteractionHand.MAIN_HAND || !p.getOffhandItem().is(BlockRegistry.COPYCAT_CASING.get().asItem()) || p.isSpectator() || !p.mayBuild()) return;
        BlockState old = level.getBlockState(pos);
        if (!old.is(SHAPES) || !(level.getBlockEntity(pos) instanceof FramedBlockEntity be) || !level.mayInteract(p, pos)) return;
        ItemStack stack = e.getItemStack();
        boolean big = AllBlocks.LARGE_COGWHEEL.isIn(stack), cog = big || AllBlocks.COGWHEEL.isIn(stack);
        if (!cog && !AllBlocks.SHAFT.isIn(stack)) return;
        Direction.Axis axis = e.getFace() == null ? Direction.Axis.Y : e.getFace().getAxis();
        if (cog && !CogWheelBlock.isValidCogwheelPosition(big, level, pos, axis)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level.isClientSide) return;
        CompoundTag tag = be.saveCustomOnly(level.registryAccess());
        ItemStack kept = new ItemStack(old.getBlock());
        kept.applyComponents(be.collectComponents());
        kept.remove(DataComponents.BLOCK_ENTITY_DATA);
        if (kept.getOrDefault(Utils.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY).isEmptyOrContentsEmpty()) kept.remove(Utils.DC_TYPE_CAMO_LIST.value());
        Block casing = big ? BlockRegistry.COPYCAT_ENCASED_LARGE_COGWHEEL.get() : cog ? BlockRegistry.COPYCAT_ENCASED_COGWHEEL.get() : BlockRegistry.COPYCAT_ENCASED_SHAFT.get();
        level.setBlock(pos, casing.defaultBlockState().setValue(BlockStateProperties.AXIS, axis), Block.UPDATE_ALL);
        CopycatMaterial m = ICopycatEncasedBlock.copycatAt(level, pos);
        if (m == null) return;
        ((Framed) m).links$setFrame(tag);
        m.set(dry(old), kept);
        Thin.poke(level, pos);
        if (!p.isCreative()) stack.shrink(1);
        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1, 0.75F);
    }

    private record Key(BlockState look, Direction.Axis axis) {}
    private static final Map<Key, VoxelShape> OUTLINES = new ConcurrentHashMap<>();

    /** The framed shape and the shaft where it comes out. @return null for a casing that looks like a whole block */
    public static VoxelShape shape(BlockState state, BlockGetter level, BlockPos pos) {
        BlockState look = ICopycatEncasedBlock.getMaterial(level, pos);
        if (!framed(look)) return null;
        VoxelShape thin = Thin.shape(level, pos, frame(level, pos));
        Direction.Axis axis = state.hasProperty(BlockStateProperties.AXIS) ? state.getValue(BlockStateProperties.AXIS) : null;
        if (thin != null) return axis == null ? thin : Shapes.or(thin, AllShapes.SIX_VOXEL_POLE.get(axis));
        return OUTLINES.computeIfAbsent(new Key(look, axis), k -> {
            VoxelShape s = look.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
            return axis == null ? s : Shapes.join(s, AllShapes.SIX_VOXEL_POLE.get(axis), BooleanOp.OR).optimize();
        });
    }

    /** What the neighbours see on this side, for connected textures and for leaving hidden faces out. */
    public static BlockState appearance(FramedBlockEntity be, BlockState fallback, Direction side) {
        BlockState look = be.getBlockState();
        if (!((IFramedBlock) look.getBlock()).getCache(look).isFullFace(side)) return fallback;
        var c = be.getCamo(side).getContent();
        return c.isEmpty() ? fallback : c.getAppearanceState();
    }

    public static int light(FramedBlockEntity be) {
        int l = be.isGlowing() ? 15 : be.getCamo().getContent().getLightEmission();
        return be instanceof IFramedDoubleBlockEntity two ? Math.max(l, two.getCamoTwo().getContent().getLightEmission()) : l;
    }
}
