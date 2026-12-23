package dev.convergence.wildorchard;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A seed that plants another mod's sapling. All blocks are registered before the first item, so the sapling can be looked up here. */
final class GuestSeedItem extends ItemNameBlockItem {
    GuestSeedItem(String sapling, Properties properties) { super(BuiltInRegistries.BLOCK.get(ResourceLocation.parse(sapling)), properties); }

    @Override public InteractionResult useOn(UseOnContext context) { return getBlock() == Blocks.AIR ? InteractionResult.PASS : super.useOn(context); }

    /** The sapling keeps its own item: picking the block or breaking it must not give this seed. */
    @Override public void registerBlocks(Map<Block, Item> map, Item item) {}

    @Override public void removeFromBlockToItemMap(Map<Block, Item> map, Item item) {}
}
