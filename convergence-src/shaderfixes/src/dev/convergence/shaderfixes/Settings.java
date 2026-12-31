package dev.convergence.shaderfixes;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;

/** What a player can choose for his own picture: Mods, Shader Fixes, Config, or config/shaderfixes-client.toml. */
public final class Settings {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ICE;
    private static final ModConfigSpec.DoubleValue HAZE;
    static {
        var b = new ModConfigSpec.Builder();
        ICE = b.comment("White specks of ice that hang in the air: Create: Atmospherics in Deep Freeze and Ice Storm weather, Living Horizons over sunny snow.", "Off in this pack: with a shader pack they look like white balls. Falling and drifting snow is not affected.")
            .translation("shaderfixes.configuration.hangingIceCrystals").define("hangingIceCrystals", false);
        HAZE = b.comment("How thick fog, sandstorms, blizzards and heat haze look with the Eclipse shader: 0 is clear air, 1 as the weather mod means it.", "Only your picture: the weather itself stays as it is. Without a shader pack stormHazeStrength in aeronauticswinds-client.toml does the same, and it counts here too.")
            .translation("shaderfixes.configuration.weatherHaze").defineInRange("weatherHaze", 1.0, 0, 1.2);
        SPEC = b.build();
    }

    static void init(ModContainer mod) {
        mod.registerConfig(ModConfig.Type.CLIENT, SPEC);
        mod.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    public static boolean ice() { return SPEC.isLoaded() && ICE.get(); }
    public static double haze() { return SPEC.isLoaded() ? HAZE.get() : 1; }
    /** For tests: not saved. */
    public static void ice(boolean on) { ICE.set(on); }

    private Settings() {}
}
