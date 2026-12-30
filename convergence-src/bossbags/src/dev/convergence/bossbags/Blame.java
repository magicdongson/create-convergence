package dev.convergence.bossbags;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.UUID;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.ModList;

/** Poison, fire and bleeding name nobody. World Rules remembers which player put them on a creature; without that mod they count for nobody, as before. */
final class Blame {
    private static final MethodHandle WHO = find();

    private Blame() {}

    private static MethodHandle find() {
        if (!ModList.get().isLoaded("worldrules")) return null;
        try { return MethodHandles.publicLookup().findStatic(Class.forName("dev.convergence.worldrules.Blame"), "player", MethodType.methodType(UUID.class, LivingEntity.class, DamageSource.class)); }
        catch (ReflectiveOperationException e) { BossBags.LOG.warn("World Rules is older than this mod: damage over time does not count for a share", e); return null; }
    }

    static UUID player(LivingEntity hurt, DamageSource source) {
        if (WHO == null) return null;
        try { return (UUID) WHO.invokeExact(hurt, source); }
        catch (Throwable t) { throw new IllegalStateException("World Rules' memory of who did it", t); }
    }
}
