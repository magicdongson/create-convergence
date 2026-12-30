package dev.convergence.shaderfixes;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.irisshaders.iris.vertices.IrisVertexFormats;

/** Whether boxes of models and letters may go into a buffer with a shader pack's longer vertices in one piece. Iris has a converter for exactly these pairs. */
public final class FastModels {
    /** Off with -Dshaderfixes.fastmodels=false; the test switches it to compare. */
    public static volatile boolean on = !"false".equals(System.getProperty("shaderfixes.fastmodels"));

    public static boolean extended(VertexFormat buffer) { return buffer == IrisVertexFormats.ENTITY || buffer == IrisVertexFormats.GLYPH || buffer == IrisVertexFormats.TERRAIN; }
    public static boolean converts(VertexFormat from, VertexFormat buffer) {
        return from == DefaultVertexFormat.NEW_ENTITY && buffer == IrisVertexFormats.ENTITY || from == DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP && buffer == IrisVertexFormats.GLYPH;
    }
    private FastModels() {}
}
