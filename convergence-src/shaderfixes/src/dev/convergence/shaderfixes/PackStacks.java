package dev.convergence.shaderfixes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

/** Which packs hold a texture. That changes only when the packs are loaded again, see mixin.DioramaFacesMixin. Render thread only. */
public final class PackStacks {
    /** For the test, which compares with and without. */
    public static volatile boolean on = true;
    private static final Map<ResourceLocation, List<?>> KNOWN = new HashMap<>();
    private static Object of;

    @SuppressWarnings("unchecked")
    public static <T> List<T> get(Object manager, ResourceLocation id, Supplier<List<T>> look) {
        if (!on) return look.get();
        if (of != manager) { KNOWN.clear(); of = manager; }
        List<?> l = KNOWN.get(id);
        if (l == null) KNOWN.put(id, l = look.get());
        return (List<T>) l;
    }
    public static void forget() { KNOWN.clear(); }
    private PackStacks() {}
}
