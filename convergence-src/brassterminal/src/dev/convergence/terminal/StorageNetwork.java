package dev.convergence.terminal;

import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Finds the inventories connected to a terminal and moves items in and out of them. */
public final class StorageNetwork {
    public record Entry(ItemStack stack, long count) {}

    /** Item + components identity, count ignored. */
    record Key(ItemStack stack) {
        @Override
        public boolean equals(Object o) {
            return o instanceof Key k && ItemStack.isSameItemSameComponents(stack, k.stack);
        }

        @Override
        public int hashCode() {
            return ItemStack.hashItemAndComponents(stack);
        }
    }

    final List<IItemHandler> handlers = new ArrayList<>();
    private final List<BlockEntity> owners = new ArrayList<>();

    /** True once any of the storages was broken, moved or assembled. */
    boolean stale() {
        for (BlockEntity be : owners) if (be.isRemoved()) return true;
        return false;
    }

    static StorageNetwork scan(ServerLevel level, BlockPos origin) {
        StorageNetwork net = new StorageNetwork();
        int range = BrassTerminal.Config.RANGE.get();
        int max = BrassTerminal.Config.MAX_INVENTORIES.get();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        Set<Object> storages = new HashSet<>();
        queue.add(origin);
        visited.add(origin);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = pos.relative(d);
                if (!visited.add(n) || n.distManhattan(origin) > range || !level.isLoaded(n)) continue;
                BlockState st = level.getBlockState(n);
                if (st.getBlock() instanceof TerminalBlock || st.is(BrassTerminal.LINK.get())) {
                    queue.add(n);
                    continue;
                }
                if (st.isAir() || st.is(BrassTerminal.EXCLUDED)) continue;
                BlockEntity be = level.getBlockEntity(n);
                IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, n, st, be, d.getOpposite());
                if (h == null || h.getSlots() == 0) continue;
                if (!storages.add(storageKey(n, st, be))) continue;
                net.handlers.add(h);
                if (be != null) net.owners.add(be);
                if (net.handlers.size() >= max) return net;
            }
        }
        return net;
    }

    /** One key per real storage, so double chests and multiblock vaults are counted once. */
    private static Object storageKey(BlockPos pos, BlockState st, BlockEntity be) {
        if (be instanceof IMultiBlockEntityContainer mb) {
            BlockPos c = mb.getController();
            if (c != null) return "mb" + c.asLong();
        }
        if (st.getBlock() instanceof ChestBlock && st.hasProperty(ChestBlock.TYPE) && st.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            BlockPos other = pos.relative(ChestBlock.getConnectedDirection(st));
            return "chest" + Math.min(pos.asLong(), other.asLong());
        }
        return pos.asLong();
    }

    List<Entry> aggregate() {
        Map<Key, long[]> m = new LinkedHashMap<>();
        for (IItemHandler h : handlers) {
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStackInSlot(i);
                if (s.isEmpty()) continue;
                m.computeIfAbsent(new Key(s.copyWithCount(1)), k -> new long[1])[0] += s.getCount();
            }
        }
        List<Entry> out = new ArrayList<>(m.size());
        m.forEach((k, c) -> out.add(new Entry(k.stack, c[0])));
        return out;
    }

    long count(ItemStack proto) {
        long n = 0;
        for (IItemHandler h : handlers)
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStackInSlot(i);
                if (ItemStack.isSameItemSameComponents(s, proto)) n += s.getCount();
            }
        return n;
    }

    ItemStack extract(ItemStack proto, int amount) {
        if (proto.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        ItemStack out = ItemStack.EMPTY;
        for (IItemHandler h : handlers) {
            for (int i = 0; i < h.getSlots() && out.getCount() < amount; i++) {
                if (!ItemStack.isSameItemSameComponents(h.getStackInSlot(i), proto)) continue;
                ItemStack got = h.extractItem(i, amount - out.getCount(), false);
                if (got.isEmpty()) continue;
                if (out.isEmpty()) out = got.copy();
                else out.grow(got.getCount());
            }
            if (out.getCount() >= amount) break;
        }
        return out;
    }

    /** Inserts, preferring inventories that already hold the item. Returns what did not fit. */
    ItemStack insert(ItemStack stack) {
        if (stack.isEmpty()) return stack;
        ItemStack rest = stack.copy();
        for (IItemHandler h : handlers) {
            if (!contains(h, rest)) continue;
            rest = ItemHandlerHelper.insertItemStacked(h, rest, false);
            if (rest.isEmpty()) return rest;
        }
        for (IItemHandler h : handlers) {
            rest = ItemHandlerHelper.insertItemStacked(h, rest, false);
            if (rest.isEmpty()) return rest;
        }
        return rest;
    }

    private static boolean contains(IItemHandler h, ItemStack s) {
        for (int i = 0; i < h.getSlots(); i++) if (ItemStack.isSameItemSameComponents(h.getStackInSlot(i), s)) return true;
        return false;
    }
}
