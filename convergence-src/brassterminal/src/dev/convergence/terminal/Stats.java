package dev.convergence.terminal;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * How full storage is. Every place counts with what it can hold of the item in it, an empty one with a full stack: a place with one sword is full.
 * @param stored items @param most items if every place were filled up @param used places with something in them @param places all of them @param storages how many vaults, chests and so on
 */
public record Stats(long stored, long most, int used, int places, int storages) {
    public static final Stats NONE = new Stats(0, 0, 0, 0, 0);
    public static final StreamCodec<FriendlyByteBuf, Stats> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Stats::stored, ByteBufCodecs.VAR_LONG, Stats::most,
            ByteBufCodecs.VAR_INT, Stats::used, ByteBufCodecs.VAR_INT, Stats::places, ByteBufCodecs.VAR_INT, Stats::storages, Stats::new);

    public long free() { return Math.max(0, most - stored); }
    public float full() { return most <= 0 ? 0 : Math.clamp((float) stored / most, 0f, 1f); }

    static final class Count {
        long stored, most;
        int used, places, storages;

        void slot(IItemHandler h, int i, ItemStack s) {
            places++;
            int limit = h.getSlotLimit(i);
            if (s.isEmpty()) { most += limit > 99 ? limit : Math.min(limit, 64); return; } // most items stack to 64, the usual limit is 99
            used++;
            stored += s.getCount();
            // drawers and the like take more than a stack in one place, a chest's place never takes more than the item allows
            most += Math.max(s.getCount(), limit > 99 ? limit : Math.min(limit, s.getMaxStackSize()));
        }

        Stats done() { return new Stats(stored, most, used, places, storages); }
    }

    public static Stats of(Iterable<? extends IItemHandler> handlers) {
        Count c = new Count();
        for (IItemHandler h : handlers) {
            c.storages++;
            for (int i = 0, n = h.getSlots(); i < n; i++) c.slot(h, i, h.getStackInSlot(i));
        }
        return c.done();
    }
}
