package dev.convergence.builderlinks;

import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.irisshaders.iris.vertices.sodium.terrain.VertexEncoderInterface;
import net.minecraft.world.level.block.state.BlockState;

/** A shader pack knows glass by its block. Framed glass goes to it under the name of the glass. Only loaded with Iris. */
final class ShaderGlass {
    /** What follows is this glass; null: the framed block again. */
    static void name(RenderContext ctx, BlockState glass) {
        if (!(ctx instanceof VertexEncoderInterface e)) return;
        var ids = WorldRenderingSettings.INSTANCE.getBlockStateIds();
        if (glass == null || ids == null) e.restoreBlock(); else e.overrideBlock(ids.getInt(glass));
        // a pack that wants this glass see-through gets it so, though its picture has no half-clear pixels
        var layers = WorldRenderingSettings.INSTANCE.getBlockTypeIds();
        if (ctx instanceof KeepsPass k) k.links$keepPass(glass != null && layers != null && layers.containsKey(glass.getBlock()));
    }

    private ShaderGlass() {}
}
