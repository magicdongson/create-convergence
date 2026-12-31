package dev.convergence.shaderfixes;

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Flakes and specks of the wind were also made inside houses: the mods look at the wind of the place, not at its walls, and the
 *  wind's specks fly through walls. Here none starts or stays in a room: a place under a roof (of glass, slabs or framed blocks too) from which no open air can be reached in a few blocks. So they
 *  still blow into a porch, and under the edge of an open hall. */
public final class Rooms {
    private static final int REACH = 4;
    private static final Long2BooleanOpenHashMap KNOWN = new Long2BooleanOpenHashMap();
    private static final ClassValue<Boolean> WEATHER = new ClassValue<>() {
        @Override protected Boolean computeValue(Class<?> c) {
            String n = c.getName();
            return n.startsWith("com.enzonic.aeronauticswinds.client.WeatherParticles$") && !n.endsWith("$Droplet") || n.startsWith("com.macatmovie.livingwind.client.particle.")
                || n.equals("dev.thekryzzz.livinghorizons.client.life.FlurryParticle") || n.equals("dev.thekryzzz.livinghorizons.client.life.DriftParticle");
        }
    };
    private static ClientLevel level;
    private static long until;

    private Rooms() {}

    public static boolean weather(Particle p) { return WEATHER.get(p.getClass()); }

    /** Not for this particle? Asked when it is added and after each of its ticks. */
    public static boolean refuses(ClientLevel now, Particle p) {
        if (!RainRoofs.on || now == null || !weather(p) || !Minecraft.getInstance().isSameThread()) return false;
        AABB box = p.getBoundingBox();
        return room(now, BlockPos.containing((box.minX + box.maxX) / 2, box.minY + .01, (box.minZ + box.maxZ) / 2));
    }

    public static boolean room(ClientLevel now, BlockPos at) {
        if (!covered(now, at.getX(), at.getY(), at.getZ())) return false;
        if (now != level || now.getGameTime() > until || now.getGameTime() < until - 20) { KNOWN.clear(); level = now; until = now.getGameTime() + 20; }
        long key = at.asLong();
        if (KNOWN.containsKey(key)) return KNOWN.get(key);
        boolean room = !reached(now, at);
        KNOWN.put(key, room);
        return room;
    }

    private static boolean covered(ClientLevel level, int x, int y, int z) { return RainRoofs.roof(level, x, z) > y; }

    /** Eight ways to look along the ground, and the same from two blocks higher, over a sill. */
    private static boolean reached(ClientLevel level, BlockPos at) {
        var p = new BlockPos.MutableBlockPos();
        for (int up = 0; up <= 2; up += 2) {
            if (up > 0 && (shut(level, p.set(at.getX(), at.getY() + 1, at.getZ())) || shut(level, p.set(at.getX(), at.getY() + 2, at.getZ())))) return false;
            for (int way = 0; way < 8; way++) {
                float dx = Mth.cos(way * Mth.HALF_PI / 2), dz = Mth.sin(way * Mth.HALF_PI / 2);
                for (int i = 1; i <= REACH; i++) {
                    p.set(at.getX() + Math.round(dx * i), at.getY() + up, at.getZ() + Math.round(dz * i));
                    if (shut(level, p)) break;
                    if (!covered(level, p.getX(), p.getY(), p.getZ())) return true;
                }
            }
        }
        return false;
    }

    private static boolean shut(ClientLevel level, BlockPos p) { return !level.getBlockState(p).getCollisionShape(level, p).isEmpty(); }
}
