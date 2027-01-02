package dev.convergence.builderlinks;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.world.phys.Vec3;

/** What builderlinks adds to a fogged face of Weather Glass: the edges where the shape around it cuts the glass. */
public interface CutFace {
    boolean links$cut();
    void links$draw(BufferBuilder out, Vec3 camera, int pixels);
}
