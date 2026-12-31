package dev.convergence.shaderfixes;

import com.enzonic.aeronauticswinds.WindsSim;
import com.enzonic.aeronauticswinds.client.StormHaze;
import com.enzonic.aeronauticswinds.client.StormSky;
import com.enzonic.aeronauticswinds.weather.ShipCover;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

/** Create: Atmospherics gives every kind of weather its own haze (how thick, which colour), but only to vanilla's fog, and a shader pack
 *  makes its own. Fog, sandstorms and heat so looked like fair weather. The Eclipse Convergence pack gets the same haze as two uniforms
 *  (lib/overworld_fog.glsl) and draws it in place of its own storm fog. Only pictures: nothing here changes the weather itself. */
public final class PackWeather {
    private static final Vector4f HAZE = new Vector4f(), AIR = new Vector4f();
    private static final float[] COLOUR = new float[3], OWN = {1, 1, 1}, TINT = {1, 1, 1, 1};
    private static final float[] PLAIN = {1, 1, 1, 1};
    private static float room, roof, wind, own, cover;
    private static long last, tick = Long.MIN_VALUE;
    private static ClientLevel level;

    private PackWeather() {}

    /** Colour as light, and how much of it one block of air holds. */
    public static Vector4f haze() {
        Minecraft mc = Minecraft.getInstance();
        tick(mc);
        if (mc.level == null) return HAZE.set(0, 0, 0, 0);
        float weight = StormSky.weight(), storm = weight < .02F ? 0 : (float) StormHaze.current(), all = Math.max(storm, own);
        float thick = all * (float) Settings.haze();
        if (thick < .01F) return HAZE.set(0, 0, 0, 0);
        COLOUR[0] = COLOUR[1] = COLOUR[2] = 0;
        StormSky.fog(mc.level, COLOUR, 1);  // from black it leaves the weather's own colour, times its weight and the daylight
        float k = storm <= 0 ? 0 : 1 / (weight * (.035F + .965F * day(mc.level))), part = own / (own + storm);
        for (int i = 0; i < 3; i++) COLOUR[i] = light(Mth.lerp(part, COLOUR[i] * k * TINT[i], OWN[i]));
        return HAZE.set(COLOUR[0], COLOUR[1], COLOUR[2], .2F * (float) Math.pow(thick, 2.6) * TINT[3]);
    }

    /** Blocks of clear air around the camera under a roof, how far a storm covers the day, how much the wind drives the haze in gusts, and 1
     *  (the mod makes the weather) plus the cloud cover that belongs to the weather. */
    public static Vector4f air() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return AIR.set(0, 0, 0, 0);
        tick(mc);
        long now = System.nanoTime(); float step = Math.min(1, (now - last) / 1e9F); last = now;
        room += (roof - room) * Math.min(1, step * 1.5F);
        return AIR.set(room, Mth.clamp(StormSky.weight() * 1.1F, 0, 1) * day(mc.level), Mth.clamp(((float) StormHaze.current() - .5F) * 3, 0, 1) * Mth.clamp(wind / 12, 0, 1), 1 + cover);
    }

    /** How far a storm covers the night. */
    public static float night() {
        ClientLevel now = Minecraft.getInstance().level;
        return now == null ? 0 : Mth.clamp(StormSky.weight() * 1.1F, 0, 1) * (1 - day(now));
    }

    /** Once a game tick, with the pace of the mod's own changes. */
    private static void tick(Minecraft mc) {
        if (mc.level == null || tick == mc.level.getGameTime() && mc.level == level) return;
        boolean fresh = mc.level != level;
        level = mc.level; tick = level.getGameTime();
        Vec3 at = mc.gameRenderer.getMainCamera().getPosition();
        roof = 14 * roof(level, at);
        var sim = WindsSim.getOrNull(level);
        var air = sim == null ? null : sim.sample(level, at.x, at.y, at.z);
        wind = air == null ? 0 : (float) air.wind().length();
        // the kinds the mod has no haze for: hot air is dusty and golden, bitter cold pale and clear blue
        float[] colour = air == null ? null : switch (air.weather()) {
            case HEATWAVE -> new float[] {.95F, .86F, .68F, .27F};
            case SCORCHER -> new float[] {1, .74F, .46F, .36F};
            case DEEP_FREEZE -> new float[] {.78F, .89F, 1, .3F};
            default -> null;
        };
        float full = air == null ? 0 : switch (air.weather()) { case OVERCAST -> .35F; case CLOUDY -> .15F; case GALE -> .2F; case WINDY -> .09F; case BREEZE -> -.1F; default -> 0; };  // a breeze sweeps the sky clear
        // the four heaviest storms have nearly one haze: a hurricane is pale with spray, a monsoon a thick wall of green-grey rain, a squall blue-grey, a thunderstorm dark violet with a far view
        float[] tint = air == null ? PLAIN : switch (air.weather()) { case HURRICANE -> new float[] {1.3F, 1.3F, 1.24F, 1.5F}; case MONSOON -> new float[] {1, 1.12F, 1.02F, 2}; case SQUALL -> new float[] {.86F, 1.02F, 1.2F, 1}; case THUNDERSTORM -> new float[] {.86F, .8F, 1.02F, .45F}; default -> PLAIN; };
        for (int i = 0; i < 4; i++) TINT[i] = fresh ? tint[i] : TINT[i] + (tint[i] - TINT[i]) * .04F;
        if (colour != null) for (int i = 0; i < 3; i++) OWN[i] = own < .01F ? colour[i] : OWN[i] + (colour[i] - OWN[i]) * .04F;
        float to = colour == null ? 0 : colour[3];
        if (fresh) { room = roof; own = to; cover = full; } else { own += (to - own) * .04F; cover += (full - cover) * .04F; }
    }

    /** Which part of the ground around the camera has a roof, 0..1. Leaves are none: fog goes through a wood. */
    static float roof(ClientLevel level, Vec3 eye) {
        int under = 0;
        for (int x = -2; x <= 2; x += 2) for (int z = -2; z <= 2; z += 2) {
            int bx = Mth.floor(eye.x) + x, bz = Mth.floor(eye.z) + z;
            if (ShipCover.rainHeight(level, bx, bz, bare(level, bx, bz, Mth.floor(eye.y))) > eye.y + .5) under++;
        }
        return under / 9F;
    }

    /** The top of this column without its leaves. The server does not send the height map that leaves them out: on a client it is empty. */
    private static int bare(ClientLevel level, int x, int z, int down) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        var p = new BlockPos.MutableBlockPos();
        while (y > down) {
            var s = level.getBlockState(p.set(x, y - 1, z));
            if (!(s.getBlock() instanceof LeavesBlock) && (s.blocksMotion() || !s.getFluidState().isEmpty())) break;
            y--;
        }
        return y;
    }

    private static float day(ClientLevel level) { return Mth.clamp(Mth.cos(level.getTimeOfDay(1) * Mth.TWO_PI) * 2 + .5F, 0, 1); }
    private static float light(float c) { return (float) Math.pow(Mth.clamp(c, 0, 1), 2.2); }
}
