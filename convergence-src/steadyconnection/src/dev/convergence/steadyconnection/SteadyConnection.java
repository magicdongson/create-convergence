package dev.convergence.steadyconnection;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Keeps a player connected while their game stands still for a while. The server half is here, the client half in {@link Client}. */
@Mod("steadyconnection")
public final class SteadyConnection {
    private static final ModConfigSpec.IntValue EVERY, TIMEOUT;
    private static final ModConfigSpec SPEC;

    static {
        var b = new ModConfigSpec.Builder();
        EVERY = b.comment("Seconds between two questions of the server whether a player is still there. Minecraft uses 15.",
            "Must be well below the read timeout (30 s in NeoForge, 60 with this mod), or a player whose game stands still is dropped although it answers.").defineInRange("askEverySeconds", 15, 5, 60);
        TIMEOUT = b.comment("Seconds the server waits for the answer before it says Timed out. Minecraft uses 15.").defineInRange("timeoutSeconds", 60, 15, 600);
        SPEC = b.build();
    }

    public SteadyConnection(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
        // How long a connection to the server may be silent. Read when the server opens its port. Packet Fixer means to set it, but only reads it.
        if (System.getProperty("neoforge.readTimeout") == null) System.setProperty("neoforge.readTimeout", "60");
        if (FMLEnvironment.dist.isClient()) Client.start(container);
    }

    public static long every() { return (SPEC.isLoaded() ? EVERY.get() : 15) * 1000L; }
    public static long timeout() { return (SPEC.isLoaded() ? TIMEOUT.get() : 60) * 1000L; }
}
