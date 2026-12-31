// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.fml.ModList;
import org.joml.Matrix4f;

/** Keeps many bodies affordable. What lies about, hangs in frames or stands on shelves is counted by distance; the next frame draws the nearest as bodies, as far as they fit into FACES, and the others as the game's flat items.
 *  In a hand and in slots nothing changes. In the shadow pass of a shader pack these things are always flat. */
final class Crowd {
    /** Faces of bodies in a frame, about 25 of them. 1000 faces took half a millisecond with the pack's shader. */
    static final int FACES = 9000;
    /** Quarter blocks up to 32 blocks. */
    private static final int STEPS = 128;
    private static final int[] seen = new int[STEPS];
    private static float limit = STEPS / 4F;
    private static final boolean IRIS = ModList.get().isLoaded("iris");

    static void frame() {
        int sum = 0, i = 0;
        while (i < STEPS && (sum += seen[i]) <= FACES) i++;
        float next = i / 4F;
        // comes nearer at once; goes out only when there is clearly room, or things at the edge would change to and fro
        if (next < limit || next > limit + 0.5F || i == STEPS) limit = next;
        java.util.Arrays.fill(seen, 0);
    }
    static boolean flat(ItemDisplayContext c, PoseStack pose, int faces) {
        if (c != ItemDisplayContext.GROUND && c != ItemDisplayContext.FIXED) return false;
        if (IRIS && Shadow.now()) return true;
        Matrix4f m = pose.last().pose(); // the camera is at the origin
        float d = Mth.sqrt(m.m30() * m.m30() + m.m31() * m.m31() + m.m32() * m.m32());
        seen[Mth.clamp((int) (d * 4), 0, STEPS - 1)] += faces;
        return d >= limit;
    }
    private static final class Shadow { static boolean now() { return net.irisshaders.iris.api.v0.IrisApi.getInstance().isRenderingShadowPass(); } }
    private Crowd() {}
}
