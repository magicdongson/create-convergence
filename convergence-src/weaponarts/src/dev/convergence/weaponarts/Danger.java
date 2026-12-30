package dev.convergence.weaponarts;

import java.lang.reflect.Field;

/** The world's tier, from our mod "worldtiers". Without it the world counts as dangerous. */
public final class Danger {
    private static final Field CURRENT = find();

    private static Field find() {
        try {
            Field f = Class.forName("dev.convergence.worldtiers.TierData").getDeclaredField("current");
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException e) { return null; }
    }

    public static int tier() {
        try { return CURRENT == null ? 9 : CURRENT.getInt(null); } catch (IllegalAccessException e) { return 9; }
    }

    private Danger() {}
}
