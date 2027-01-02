package dev.convergence.heralds.client;

import dev.convergence.heralds.Net;
import dev.convergence.heralds.Rank;
import dev.diorama.waypoint.Waypoint;
import dev.diorama.waypoint.WaypointStore;
import java.util.HashMap;
import java.util.Map;
import net.neoforged.fml.ModList;

/** The waypoints of the bosses that are about. They are of Diorama's temporary kind, which it never writes to disk: none can be left over after a crash. */
public final class Spots {
    private static final boolean DIORAMA = ModList.get().isLoaded("diorama");
    private static final Map<Integer, Net.Spot> KNOWN = new HashMap<>();
    private static int age;

    public static void set(Net.Spot s) { KNOWN.put(s.id(), s); if (DIORAMA) Pins.show(s); }
    public static void gone(int id) { KNOWN.remove(id); if (DIORAMA) Pins.hide(id); }
    static void clear() { KNOWN.clear(); if (DIORAMA) Pins.clear(); }

    /** The store opens a moment after joining, and the settings may change. */
    static void tick() { if (DIORAMA && !KNOWN.isEmpty() && ++age % 20 == 0) KNOWN.values().forEach(Pins::show); }

    /** How many are on the map, for the test. */
    public static int shown() { return DIORAMA ? Pins.PINS.size() : 0; }

    private static final class Pins {
        static final Map<Integer, Waypoint> PINS = new HashMap<>();
        private static WaypointStore of;

        static void show(Net.Spot s) {
            if (!(s.rank() == Rank.BOSS ? ClientConfig.BOSS_SPOTS : ClientConfig.MINIBOSS_SPOTS).get() || far(s)) { hide(s.id()); return; }
            WaypointStore store = WaypointStore.get();
            if (store == null) return;
            if (store != of) { PINS.clear(); of = store; }
            Waypoint w = PINS.get(s.id());
            String dimension = s.dimension().toString();
            if (w == null) {
                w = new Waypoint(s.name().getString(), s.x(), s.y(), s.z(), dimension, s.rank() == Rank.BOSS ? 0xFFE0603A : 0xFFD9A441);
                w.kind = Waypoint.Kind.TEMPORARY;
                w.setShownOn(true, true, true);
                PINS.put(s.id(), w);
                store.add(w);
            } else if (w.x != s.x() || w.y != s.y() || w.z != s.z() || !w.dimension.equals(dimension)) {
                w.x = s.x();
                w.y = s.y();
                w.z = s.z();
                w.dimension = dimension;
                store.changed();
            }
        }

        /** Only what is drawn: the place itself stays in KNOWN. */
        private static boolean far(Net.Spot s) {
            int most = ClientConfig.SPOT_DISTANCE.get();
            var p = net.minecraft.client.Minecraft.getInstance().player;
            if (most == 0 || p == null) return false;
            return !p.level().dimension().location().equals(s.dimension()) || p.distanceToSqr(s.x() + 0.5, s.y(), s.z() + 0.5) > (double) most * most;
        }

        static void hide(int id) {
            Waypoint w = PINS.remove(id);
            WaypointStore store = WaypointStore.get();
            if (w != null && store != null) store.remove(w);
        }

        static void clear() {
            WaypointStore store = WaypointStore.get();
            if (store != null && store == of) PINS.values().forEach(store::remove);
            PINS.clear();
            of = null;
        }
    }

    private Spots() {}
}
