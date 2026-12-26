package dev.convergence.tetheredcam;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/** The player's eyes in the world. Someone who sits in an airship of Sable has coordinates far away, where the ship is stored; Sable knows the real place. */
final class Anchor {
    private static final MethodHandle SABLE = find();

    private static MethodHandle find() {
        if (!ModList.get().isLoaded("sable")) return null;
        try {
            Class<?> c = Class.forName("dev.ryanhcode.sable.companion.SableCompanion");
            return MethodHandles.lookup().findVirtual(c, "getEyePositionInterpolated", MethodType.methodType(Vec3.class, Entity.class, float.class))
                    .bindTo(c.getField("INSTANCE").get(null));
        } catch (ReflectiveOperationException | LinkageError e) {
            org.slf4j.LoggerFactory.getLogger("tetheredcam").warn("Sable has changed: freecam does not work in its ships", e);
            return null;
        }
    }

    static Vec3 of(Entity e, float partialTick) {
        if (SABLE != null) {
            try { return (Vec3) SABLE.invokeExact(e, partialTick); }
            catch (Throwable t) { throw new IllegalStateException("Sable's eye position", t); }
        }
        return e.getEyePosition(partialTick);
    }
}
