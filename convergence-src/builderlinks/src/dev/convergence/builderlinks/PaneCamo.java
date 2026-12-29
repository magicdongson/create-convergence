package dev.convergence.builderlinks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import xfacthd.framedblocks.api.camo.CamoContainerFactory;
import xfacthd.framedblocks.api.camo.TriggerRegistrar;
import xfacthd.framedblocks.api.camo.block.SimpleBlockCamoContainer;
import xfacthd.framedblocks.api.camo.block.SimpleBlockCamoContainerFactory;
import xfacthd.framedblocks.api.util.FramedConstants;

/** A glass pane on a framed block. It is kept as the glass the pane is cut from, which shapes thinner than a pane are drawn with; {@link Thin} makes a pane of the rest. The pane is what comes back. */
public final class PaneCamo extends SimpleBlockCamoContainerFactory {
    private static final DeferredRegister<CamoContainerFactory<?>> TYPES = DeferredRegister.create(FramedConstants.CAMO_CONTAINER_FACTORY_REGISTRY_KEY, BuilderLinks.ID);
    public static final DeferredHolder<CamoContainerFactory<?>, PaneCamo> PANE = TYPES.register("pane", PaneCamo::new);

    static void init(IEventBus bus) { TYPES.register(bus); }

    public static boolean glass(BlockState s) { return s.getBlock() instanceof HalfTransparentBlock || s.is(Tags.Blocks.GLASS_BLOCKS); }

    /** The glass this pane is made of, or null when there is none. */
    public static BlockState glassOf(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem i) || !(i.getBlock() instanceof IronBarsBlock)) return null;
        var id = BuiltInRegistries.BLOCK.getKey(i.getBlock());
        if (!id.getPath().endsWith("_pane")) return null;
        Block b = BuiltInRegistries.BLOCK.getOptional(id.withPath(p -> p.substring(0, p.length() - 5))).orElse(null);
        return b == null || !glass(b.defaultBlockState()) || b.defaultBlockState().hasBlockEntity() ? null : b.defaultBlockState();
    }

    @Override protected BlockState getStateFromItemStack(Level level, BlockPos pos, Player player, ItemStack stack) { return glassOf(stack); }
    @Override protected boolean isValidBlock(BlockState s, BlockGetter level, BlockPos pos, Player player) { return glass(s) && !s.hasBlockEntity(); }
    @Override public ItemStack dropCamo(SimpleBlockCamoContainer c) {
        return new ItemStack(BuiltInRegistries.BLOCK.get(BuiltInRegistries.BLOCK.getKey(c.getState().getBlock()).withSuffix("_pane")));
    }
    @Override public boolean canApplyInCraftingRecipe(ItemStack stack) { return glassOf(stack) != null; }
    @Override public SimpleBlockCamoContainer applyCamoInCraftingRecipe(ItemStack stack) { return new SimpleBlockCamoContainer(glassOf(stack), this); }
    @Override public void registerTriggerItems(TriggerRegistrar r) {
        r.registerApplicationPredicate(s -> glassOf(s) != null);
        r.registerRemovalPredicate(TriggerRegistrar.DEFAULT_REMOVAL);
    }
}
