// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.worldrules;

import net.minecraft.core.RegistryAccess;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Voxy SeedGen gives a player the seed only if all data of the land are the same on both sides. Lithostitched, Blueprint and WorldWeaver add their ground rules
 *  while a server starts, so here the noise settings never match, though every mod does. Biomes, noises and density functions, which make the shape, still have to be the same. */
public final class SeedPrint {
    private SeedPrint() {}

    /** What a player's game said about its land; the server's own words if only the ground rules differ. */
    public static String of(String theirs) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isDedicatedServer() || theirs == null) return theirs;
        try {
            String ours = (String) Class.forName("mobius.voxyseedgen.net.SeedSharing").getMethod("fingerprintOf", RegistryAccess.class).invoke(null, server.registryAccess());
            return shape(ours).equals(shape(theirs)) ? ours : theirs;
        } catch (ReflectiveOperationException | LinkageError e) { return theirs; }
    }
    private static String shape(String print) { return print.replaceAll("worldgen/noise_settings=(\\d+)/\\w+", "worldgen/noise_settings=$1"); }
}
