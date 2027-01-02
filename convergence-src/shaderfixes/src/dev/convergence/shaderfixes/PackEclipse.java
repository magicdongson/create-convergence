package dev.convergence.shaderfixes;

import com.enzonic.aeronauticswinds.client.SpectacleRenderer;
import com.enzonic.aeronauticswinds.weather.event.EclipseGeometry;
import net.irisshaders.iris.Iris;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.joml.Vector4f;

/** Create: Atmospherics' total solar eclipse, told to the Eclipse Convergence pack as one uniform. The pack makes its own sky,
 *  sunlight and sun, so only the pack can darken them; it also draws the moon, the corona and the last bead of sun (lib/convergence_eclipse.glsl). */
public final class PackEclipse {
    private static final Vector4f NOW = new Vector4f();
    /** How far through the running eclipse we are, 0..1; negative without one. */
    public static double phase = -1;

    private static final Vector4f SUN = new Vector4f();

    private PackEclipse() {}

    /** One side of the square on which the sun's picture is, and half the width of the sun in it; less than 0 if it is square. */
    public static Vector4f sun() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || phase < 0) return SUN.set(0, 0, 0, 0);
        var side = dev.convergence.shaderfixes.mixin.AtmosphericsSunAxesAccess.shaderfixes$axes(level, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))[0];
        float half = (float) SunPicture.half();
        return SUN.set(side.x, side.y, side.z, SunPicture.square() ? -half : half);
    }

    /** Does the pack in use draw the eclipse itself? Then the mod must not. */
    public static boolean drawn() { return Iris.isPackInUseQuick() && Iris.getCurrentPackName().contains("Eclipse Convergence"); }

    /** Moon's way past the sun in sun widths, totality, darkness, and 1 while there is an eclipse. */
    public static Vector4f uniform() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        phase = -1;
        double dark = level == null ? 0 : SpectacleRenderer.eclipseDarkness(level, mc.getTimer().getGameTimeDeltaPartialTick(false));
        if (phase < 0) return NOW.set(0, 0, 0, 0);
        double in = Math.min(1, Math.min(phase, 1 - phase) / .03);
        return NOW.set((float) EclipseGeometry.offset(phase), (float) EclipseGeometry.totality(phase), (float) dark, (float) in);
    }
}
