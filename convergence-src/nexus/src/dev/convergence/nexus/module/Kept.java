package dev.convergence.nexus.module;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * A module's last description for each player, used again as long as nothing it was made from is different. The description is asked for
 * every tick; the same tag again also makes the comparison with the last one free. Nobody may change a tag that came from here.
 */
final class Kept {
    private record Last(List<Object> from, CompoundTag tag) {}
    private final Map<UUID, Last> last = new HashMap<>();

    /** @param from everything the description depends on. Numbers, texts and switches count as the same when they are equal, anything else only when it is the same object */
    CompoundTag get(ServerPlayer p, List<Object> from, Supplier<CompoundTag> describe) {
        Last l = last.get(p.getUUID());
        if (l == null || !same(l.from, from)) last.put(p.getUUID(), l = new Last(from, describe.get()));
        return l.tag;
    }

    void forget(ServerPlayer p) { last.remove(p.getUUID()); }

    private static boolean same(List<Object> a, List<Object> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Object x = a.get(i), y = b.get(i);
            if (x != y && !((x instanceof Number || x instanceof String || x instanceof Boolean) && x.equals(y))) return false;
        }
        return true;
    }
}
