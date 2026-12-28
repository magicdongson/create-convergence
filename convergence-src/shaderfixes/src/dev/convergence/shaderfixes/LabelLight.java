package dev.convergence.shaderfixes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** The light that falls on a label of Sorted (what is in this chest) in the world. Outside the world, in its settings, it is full. */
public final class LabelLight {
    /** Words stay readable in a dark room: as bright as with a weak light beside them, not more. */
    private static final int WORDS = 5;
    public static int now = LightTexture.FULL_BRIGHT;

    private LabelLight() {}

    /** x y z: the middle of the label, on the face of the block that looks to dir. */
    public static int at(double x, double y, double z, Direction dir) {
        var level = Minecraft.getInstance().level;
        if (level == null) return LightTexture.FULL_BRIGHT;
        int front = LevelRenderer.getLightColor(level, BlockPos.containing(x + dir.getStepX() * .3, y + dir.getStepY() * .3, z + dir.getStepZ() * .3));
        int own = LevelRenderer.getLightColor(level, BlockPos.containing(x - dir.getStepX() * .3, y - dir.getStepY() * .3, z - dir.getStepZ() * .3));
        return LightTexture.pack(Math.max(LightTexture.block(front), LightTexture.block(own)), Math.max(LightTexture.sky(front), LightTexture.sky(own)));
    }

    public static int words() { return LightTexture.pack(Math.max(LightTexture.block(now), WORDS), LightTexture.sky(now)); }
}
