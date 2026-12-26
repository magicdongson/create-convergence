package dev.convergence.terminal;

import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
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
    /** Where each handler stands; for a vault of many blocks its main one. */
    final List<BlockPos> places = new ArrayList<>();
    /** Whether it is only storage. A linked machine must never have its items put in order. */
    private final List<Boolean> plain = new ArrayList<>();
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
                net.add(h, be instanceof IMultiBlockEntityContainer mb && mb.getController() != null ? mb.getController() : n, be);
                if (net.handlers.size() >= max) return net;
            }
        }
        return net;
    }

    private void add(IItemHandler h, BlockPos pos, BlockEntity be) {
        handlers.add(h);
        places.add(pos.immutable());
        plain.add(h instanceof IItemHandlerModifiable && be != null && (be.getBlockState().is(BrassTerminal.NEARBY)
                || be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity c && c.getContainerSize() >= 27));
        if (be != null) owners.add(be);
    }

    /** Storage around a player that has no screen of its own, such as Create's Item Vaults. */
    static StorageNetwork nearby(ServerPlayer p) {
        StorageNetwork net = new StorageNetwork();
        ServerLevel level = p.serverLevel();
        Set<Object> seen = new HashSet<>();
        int r = (int) Math.ceil(p.blockInteractionRange()) + 1;
        for (BlockPos pos : BlockPos.withinManhattan(BlockPos.containing(p.getEyePosition()), r, r, r)) {
            BlockState st = level.getBlockState(pos);
            if (!st.is(BrassTerminal.NEARBY) || !p.canInteractWithBlock(pos, 0)) continue;
            BlockEntity be = level.getBlockEntity(pos);
            IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, st, be, null);
            if (h == null || h.getSlots() == 0 || !seen.add(storageKey(pos, st, be))) continue;
            net.add(h, be instanceof IMultiBlockEntityContainer mb && mb.getController() != null ? mb.getController() : pos, be);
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

    List<Entry> aggregate() { return aggregate(handlers); }

    /** What each storage holds, for Sorted's item search. */
    List<Payloads.Box> boxes() {
        List<Payloads.Box> l = new ArrayList<>();
        for (int i = 0; i < handlers.size(); i++) l.add(new Payloads.Box(places.get(i), aggregate(List.of(handlers.get(i)))));
        return l;
    }

    private static List<Entry> aggregate(List<IItemHandler> handlers) {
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

    /** What an item writes into itself while it is drawn. The server's own copy knows nothing of it. */
    private static final List<ResourceLocation> DRAWN = List.of(ResourceLocation.fromNamespaceAndPath("legendarysurvivaloverhaul", "temperature_data"));

    private static ItemStack undrawn(ItemStack s) {
        ItemStack c = s.copyWithCount(1);
        for (ResourceLocation id : DRAWN) {
            var type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(id);
            if (type != null) c.remove(type);
        }
        return c;
    }

    /** The stored item that a player's screen means. Usually the very same; a thermometer there already shows a temperature. */
    ItemStack stored(ItemStack proto) {
        if (proto.isEmpty() || count(proto) > 0) return proto;
        ItemStack want = undrawn(proto);
        for (IItemHandler h : handlers)
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStackInSlot(i);
                if (s.is(proto.getItem()) && ItemStack.isSameItemSameComponents(undrawn(s), want)) return s.copyWithCount(1);
            }
        return proto;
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

    // ---- whole inventories at once ----

    /** Stores these inventory slots. {@code all}: also items that are not in any storage here yet. @return how many items moved */
    int store(Inventory inv, long slots, boolean all) {
        int moved = 0;
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            ItemStack s = inv.getItem(i);
            if ((slots >> i & 1) == 0 || s.isEmpty() || TerminalMenu.host.locked(inv.player, i) || !all && handlers.stream().noneMatch(h -> contains(h, s))) continue;
            ItemStack rest = insert(s);
            moved += s.getCount() - rest.getCount();
            inv.setItem(i, rest);
        }
        return moved;
    }

    /** Fills up the stacks the player already carries. */
    int restock(Inventory inv) {
        int moved = 0;
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || s.getCount() >= s.getMaxStackSize()) continue;
            ItemStack got = extract(s, s.getMaxStackSize() - s.getCount());
            if (got.isEmpty()) continue;
            moved += got.getCount();
            s.grow(got.getCount());
            inv.setChanged();
        }
        return moved;
    }

    /** Joins split stacks and puts every storage in order: by mod and item. @return how many storages changed */
    int tidy() {
        int n = 0;
        for (int i = 0; i < handlers.size(); i++) if (plain.get(i) && tidy((IItemHandlerModifiable) handlers.get(i))) n++;
        return n;
    }

    /** All or nothing: one place that would not take what is planned for it, and the storage stays as it is. */
    private static boolean tidy(IItemHandlerModifiable h) {
        int slots = h.getSlots();
        Map<Key, long[]> m = new LinkedHashMap<>();
        List<ItemStack> now = new ArrayList<>();
        for (int i = 0; i < slots; i++) {
            ItemStack s = h.getStackInSlot(i).copy();
            now.add(s);
            if (s.isEmpty()) continue;
            if (s.getCount() > s.getMaxStackSize()) return false; // drawers and the like keep their own order
            m.computeIfAbsent(new Key(s.copyWithCount(1)), k -> new long[1])[0] += s.getCount();
        }
        List<Map.Entry<Key, long[]>> order = new ArrayList<>(m.entrySet());
        order.sort(java.util.Comparator.<Map.Entry<Key, long[]>, String>comparing(e -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getKey().stack.getItem()).toString())
                .thenComparing(e -> e.getKey().stack.getHoverName().getString()).thenComparing(e -> -e.getValue()[0]));
        List<ItemStack> plan = new ArrayList<>();
        for (var e : order) {
            ItemStack one = e.getKey().stack;
            for (long left = e.getValue()[0]; left > 0; left -= one.getMaxStackSize()) plan.add(one.copyWithCount((int) Math.min(left, one.getMaxStackSize())));
        }
        if (plan.size() > slots) return false;
        while (plan.size() < slots) plan.add(ItemStack.EMPTY);
        boolean same = true;
        for (int i = 0; i < slots; i++) {
            ItemStack s = plan.get(i);
            if (ItemStack.matches(s, now.get(i))) continue;
            same = false;
            if (!s.isEmpty() && (!h.isItemValid(i, s) || h.getSlotLimit(i) < s.getCount())) return false;
        }
        if (same) return false;
        for (int i = 0; i < slots; i++) if (!ItemStack.matches(plan.get(i), now.get(i))) h.setStackInSlot(i, plan.get(i));
        return true;
    }

    private static boolean contains(IItemHandler h, ItemStack s) {
        for (int i = 0; i < h.getSlots(); i++) if (ItemStack.isSameItemSameComponents(h.getStackInSlot(i), s)) return true;
        return false;
    }
}
