// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.neoforged.fml.ModList;

/** Is a kitchen station of Hands-On Delight open? It owns the hand then. Asked by name, so that this builds and runs without Diegesis. */
final class Station {
    private static final MethodHandle FOCUSED = find();
    private static MethodHandle find() {
        if (!ModList.get().isLoaded("diegesis")) return null;
        try { return MethodHandles.publicLookup().findStatic(Class.forName("com.pockyl.diegesis.api.client.DiegesisClient"), "isFocused", MethodType.methodType(boolean.class)); }
        catch (ReflectiveOperationException | LinkageError x) { org.slf4j.LoggerFactory.getLogger("mealtime").warn("Cannot ask Diegesis whether a station is open", x); return null; }
    }
    static boolean open() {
        if (FOCUSED == null) return false;
        try { return (boolean) FOCUSED.invokeExact(); } catch (Throwable x) { return false; }
    }
}
