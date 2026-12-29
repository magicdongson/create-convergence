package dev.convergence.worldrules;

import com.enzonic.aeronauticswinds.season.LeafStore;
import ht.treechop.api.ILeaveslikeBlock;
import ht.treechop.api.TreeChopAPI;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

/**
 * In winter Create: Atmospherics turns leaves into bare branches and remembers which leaf stood where. A tree chopped with HT's TreeChop left them
 * in the air, and in spring they turned green again if another tree stood near. Now they fall with their tree and count as the leaves they were.
 * The tag treechop:leaves_like makes TreeChop see them.
 */
final class BareBranches {
    /** As far as leaves reach from their log. */
    private static final int REACH = 6;

    private BareBranches() {}

    static void register(IEventBus bus) {
        if (!ModList.get().isLoaded("treechop") || !ModList.get().isLoaded("aeronauticswinds")) return;
        bus.addListener((InterModEnqueueEvent e) -> InterModComms.sendTo("treechop", "getTreeChopAPI", () -> (Consumer<TreeChopAPI>) api ->
                BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse("aeronauticswinds:bare_branches")).ifPresent(b -> api.registerBlockBehavior(b, (ILeaveslikeBlock) BareBranches::fell))));
    }

    private static void fell(Player p, Level l, BlockPos pos, BlockState branches) {
        if (!(l instanceof ServerLevel level) || held(level, pos, branches.getBlock())) return;
        var store = LeafStore.of(level);
        long chunk = ChunkPos.asLong(pos), at = pos.asLong();
        var kept = store.chunk(chunk);
        BlockState leaf = kept != null && kept.containsKey(at) ? Block.stateById(kept.get(at)) : branches;
        store.forget(chunk, at); // or the leaf would come back in spring
        level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        if (!p.isCreative()) Block.dropResources(leaf.is(BlockTags.LEAVES) ? leaf : branches, level, pos, null, null, ItemStack.EMPTY); // as leaves that decay
    }

    /** Does another tree still hold them? TreeChop breaks the logs first, so any log that is left is not of this tree. */
    private static boolean held(Level level, BlockPos from, Block branches) {
        var steps = new HashMap<BlockPos, Integer>();
        var next = new ArrayDeque<BlockPos>();
        steps.put(from, 0);
        next.add(from);
        while (!next.isEmpty()) {
            BlockPos at = next.poll();
            int n = steps.get(at) + 1;
            for (Direction d : Direction.values()) {
                BlockPos to = at.relative(d);
                if (steps.containsKey(to)) continue;
                BlockState s = level.getBlockState(to);
                if (s.is(BlockTags.LOGS)) return true;
                if (n < REACH && (s.is(BlockTags.LEAVES) || s.is(branches))) { steps.put(to, n); next.add(to); }
            }
        }
        return false;
    }
}
