package dev.convergence.worldrules;

import dev.diorama.waypoint.Waypoint;
import dev.diorama.waypoint.WaypointStore;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client only, with Diorama: moves the marker of a death to its gravestone. */
final class GraveWaypoints {
    /** The marker's own time and the server's may be this far apart, in milliseconds. */
    private static final long APART = 15_000;
    /** The marker may come later than the news: the store opens a moment after joining. */
    private static final long PATIENCE = 30_000;

    private record Move(String dimension, net.minecraft.core.BlockPos pos, long died, long until) {}
    private static final List<Move> moves = new ArrayList<>();
    private static final Set<UUID> moved = new HashSet<>();

    static {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> { if (!moves.isEmpty()) moves.removeIf(m -> move(m) || System.currentTimeMillis() > m.until); });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { moves.clear(); moved.clear(); });
    }

    static void landed(Graves.Landed m) {
        long now = System.currentTimeMillis();
        moves.add(new Move(m.dimension(), m.pos(), now - m.age(), now + PATIENCE));
    }

    /** Marks graves the way Diorama marks deaths: a beam, and gone when the player gets there. addAll does not drop all but three, as add does. */
    static boolean show(List<Graves.Spot> spots) {
        WaypointStore store = WaypointStore.get();
        if (store == null) return false;
        List<Waypoint> fresh = new ArrayList<>();
        for (Graves.Spot s : spots) {
            Waypoint w = store.all().stream().filter(x -> x.kind == Waypoint.Kind.DEATH && !x.deleted && x.dimension.equals(s.dimension())
                    && x.x == s.pos().getX() && x.y == s.pos().getY() && x.z == s.pos().getZ()).findFirst().orElse(null);
            if (w == null) {
                w = new Waypoint(s.name(), s.pos().getX(), s.pos().getY(), s.pos().getZ(), s.dimension(), 0xFF606464);
                w.kind = Waypoint.Kind.DEATH;
                moved.add(w.id);
                fresh.add(w);
            }
            w.setShownOn(true, true, true);
        }
        store.addAll(fresh);
        store.changed();
        return true;
    }

    private static boolean move(Move m) {
        WaypointStore store = WaypointStore.get();
        if (store == null) return false;
        Waypoint best = null;
        long off = APART;
        for (Waypoint w : store.all()) {
            if (w.kind != Waypoint.Kind.DEATH || w.deleted || moved.contains(w.id) || !w.dimension.equals(m.dimension)) continue;
            long d = Math.abs(w.created - m.died);
            if (d <= off) { off = d; best = w; }
        }
        if (best == null) return false;
        best.x = m.pos.getX();
        best.y = m.pos.getY();
        best.z = m.pos.getZ();
        moved.add(best.id);
        store.changed();
        return true;
    }

    private GraveWaypoints() {}
}
