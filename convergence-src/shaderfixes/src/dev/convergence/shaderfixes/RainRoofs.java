package dev.convergence.shaderfixes;

import com.enzonic.aeronauticswinds.client.RainShape;
import com.enzonic.aeronauticswinds.weather.ShipCover;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;

/** Atmospherics leans its rain and snow with the wind, up to 2.4 blocks sideways for each block of height, but looks for a roof only where a
 *  sheet stands. The sheets beside a house so leaned through its walls into the rooms. Here a sheet leans only as far as open sky reaches. */
public final class RainRoofs {
    private static final Long2FloatOpenHashMap ROOM = new Long2FloatOpenHashMap();
    private static final float[] TRIES = {1, 0.6F, 0.3F, 0.12F};
    private static float rainX, rainZ, snowX, snowZ;
    private static long stamp = Long.MIN_VALUE;
    private static ClientLevel level;
    private static int eye;
    /** Tests switch it off to see the difference. */
    public static boolean on = true;

    private RainRoofs() {}

    /** Once a frame, after Atmospherics has worked out how far everything leans. */
    public static void begin(ClientLevel now, double y) {
        rainX = RainShape.rainX; rainZ = RainShape.rainZ; snowX = RainShape.snowX; snowZ = RainShape.snowZ;
        eye = Mth.floor(y);
        long s = (now.getGameTime() >> 2) * 4096 + eye;  // five times a second is enough
        if (s != stamp || now != level) ROOM.clear();
        stamp = s; level = now;
    }

    /** Before the sheet of this column is drawn. */
    public static void column(int x, int z) {
        if (!on || level == null || rainX == 0 && rainZ == 0 && snowX == 0 && snowZ == 0) return;
        long key = ChunkPos.asLong(x, z);
        float room = ROOM.getOrDefault(key, -1);
        if (room < 0) ROOM.put(key, room = room(x, z));
        float rain = Math.min(1, room / Math.max(1e-4F, Mth.sqrt(rainX * rainX + rainZ * rainZ))), snow = Math.min(1, room / Math.max(1e-4F, Mth.sqrt(snowX * snowX + snowZ * snowZ)));
        RainShape.rainX = rainX * rain; RainShape.rainZ = rainZ * rain;
        RainShape.snowX = snowX * snow; RainShape.snowZ = snowZ * snow;
    }

    public static int roof(ClientLevel level, int x, int z) {
        if (!on) return Integer.MIN_VALUE;
        return ShipCover.rainHeight(level, x, z, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z));
    }

    /** How far a sheet may lean here, in blocks for each block of height. */
    private static float room(int x, int z) {
        boolean rain = rainX * rainX + rainZ * rainZ > snowX * snowX + snowZ * snowZ;
        float lx = rain ? rainX : snowX, lz = rain ? rainZ : snowZ, lean = Mth.sqrt(lx * lx + lz * lz);
        int reach = Minecraft.useFancyGraphics() ? 10 : 5, foot = Math.max(eye - reach, roof(level, x, z)), high = eye + reach - foot;
        if (high <= 0) return lean;
        for (float part : TRIES) if (open(x, z, lx * part, lz * part, foot, high)) return lean * part;
        return 0;
    }

    private static boolean open(int x, int z, float lx, float lz, int foot, int high) {
        int steps = Mth.ceil(Math.max(Math.abs(lx), Math.abs(lz)) * high);
        for (int i = 1; i <= steps; i++) {
            float up = (float) high * i / steps;
            int roof = roof(level, Mth.floor(x + 0.5F + lx * up), Mth.floor(z + 0.5F + lz * up));
            if (roof > foot + up && roof > foot + 1) return false;  // one step up is the ground, not a roof
        }
        return true;
    }
}
