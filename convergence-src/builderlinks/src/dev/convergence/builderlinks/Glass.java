package dev.convergence.builderlinks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import me.pepperbell.continuity.api.client.ContinuityFeatureStates;
import me.pepperbell.continuity.api.client.QuadProcessor;
import me.pepperbell.continuity.client.config.ContinuityConfig;
import me.pepperbell.continuity.client.model.QuadProcessors;
import me.pepperbell.continuity.client.util.RenderUtil;
import me.pepperbell.continuity.impl.client.ProcessingContextImpl;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.model.ModelHelper;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.fabricmc.fabric.impl.renderer.VanillaModelEncoder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import xfacthd.framedblocks.api.model.data.FramedBlockData;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;
import xfacthd.framedblocks.common.block.IFramedDoubleBlock;

/**
 * Continuity joins glass by changing the quads of the model it wrapped. FramedBlocks puts its own model in that place, so framed glass
 * never got there. The quads are cut to their shape first and joined after, because a joined face is up to four quads with textures of their own.
 */
public final class Glass {
    /** One framed shape with one camo: a framed block is one of these, a double one two. */
    private record Part(BlockState shape, BlockState camo, ModelData data, boolean glass) {}

    private static void parts(BlockState shape, ModelData data, List<Part> out) {
        if (data == null) return;
        if (shape.getBlock() instanceof IFramedDoubleBlock two) {
            var pair = two.getCache(shape).getBlockPair();
            parts(pair.getA(), data.get(IFramedDoubleBlockEntity.DATA_ONE), out);
            parts(pair.getB(), data.get(IFramedDoubleBlockEntity.DATA_TWO), out);
            return;
        }
        FramedBlockData d = data.get(FramedBlockData.PROPERTY);
        ThinQuads.Look look = data.get(ThinQuads.LOOK);
        var pane = data.get(Thin.PANE);
        BlockState camo = look != null ? look.pane() : pane != null && shape.getBlock() instanceof IronBarsBlock ? pane.defaultBlockState()
                : d == null || d.getCamoContent().isEmpty() ? null : d.getCamoContent().getAppearanceState();
        out.add(new Part(shape, camo, data, camo != null && (camo.getBlock() instanceof IronBarsBlock || PaneCamo.glass(camo))));
    }

    /** @param look the framed block that is seen, data what its model gets */
    public static void emit(BakedModel model, BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> rand, RenderContext ctx, BlockState look, ModelData data) {
        List<Part> parts = new ArrayList<>(2);
        parts(look, data, parts);
        boolean joins = ContinuityConfig.INSTANCE.connectedTextures.get() && ContinuityFeatureStates.get().getConnectedTexturesState().isEnabled();
        Part first = null;
        for (Part p : parts) if (first == null && p.glass) first = p;
        Join join = JOIN.get();
        if (first == null || join.level != null) {
            VanillaModelEncoder.emitBlockQuads(model, state, rand, ctx);
            return;
        }
        var renderer = RendererAccess.INSTANCE.getRenderer();
        TriState ao = ctx.usesAmbientOcclusion();
        RenderMaterial material = renderer.materialById(RenderMaterial.MATERIAL_STANDARD);
        if (ao == TriState.FALSE || ao == TriState.DEFAULT && !model.useAmbientOcclusion()) material = renderer.materialFinder().ambientOcclusion(TriState.FALSE).find();
        var shaper = Minecraft.getInstance().getBlockRenderer();
        join.start(level, pos, rand, ctx);
        join.joins = joins;
        ctx.pushTransform(join);
        try {
            var out = ctx.getEmitter();
            int[] ends = new int[parts.size()];
            for (int i = 0; i <= ModelHelper.NULL_FACE_ID; i++) {
                Direction side = ModelHelper.faceFromIndex(i);
                if (side != null && ctx.isFaceCulled(side)) continue;
                List<BakedQuad> quads = model.getQuads(state, side, rand.get(), ctx.getModelData(), ctx.getRenderType());
                if (quads.isEmpty()) continue;
                // a double block lists the first half's quads and then the second's
                int sum = 0;
                if (ends.length > 1) for (int k = 0; k < ends.length; k++) {
                    Part p = parts.get(k);
                    ends[k] = sum += shaper.getBlockModel(p.shape).getQuads(p.shape, side, rand.get(), p.data, ctx.getRenderType()).size();
                }
                boolean known = ends.length > 1 && sum == quads.size();
                for (int q = 0, k = 0; q < quads.size(); q++) {
                    if (known) while (q >= ends[k]) k++;
                    join.part(known ? parts.get(k) : first);
                    join.plain = ThinQuads.isRim(quads.get(q));
                    out.fromVanilla(quads.get(q), material, side);
                    out.emit();
                }
            }
        } finally {
            ctx.popTransform();
            join.level = null;
            if (ClientLinks.IRIS) ShaderGlass.name(ctx, null);
        }
        if (ClientLinks.IRIS) ShaderGlass.name(ctx, first.camo);
        try {
            join.more.outputTo(ctx.getEmitter());
            join.more.reset();
            if (ClientLinks.WEATHER) for (Part p : parts) if (p.glass) {
                if (ClientLinks.IRIS) ShaderGlass.name(ctx, p.camo);
                Films.emit(level, pos, p.shape, p.camo, ctx);
                ThinQuads.Look thin = p.data.get(ThinQuads.LOOK);
                if (thin != null) Films.edges(level, pos, Windows.pane(p.shape, p.camo), ctx, () -> ThinQuads.quads(thin, p.shape, Windows.PLANES.getOrDefault(p.shape, List.of()), rand.get(), null));
            }
        } finally { if (ClientLinks.IRIS) ShaderGlass.name(ctx, null); }
    }

    /** A pane in a slab. */
    static void emit(SlabPanes.Slot slot, SlotModel model, BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> rand, RenderContext ctx) {
        ThinQuads.Look look = ctx.getModelData().get(ThinQuads.LOOK);
        Join join = JOIN.get();
        if (look == null || join.level != null) return;
        var renderer = RendererAccess.INSTANCE.getRenderer();
        RenderMaterial material = renderer.materialById(RenderMaterial.MATERIAL_STANDARD);
        if (!model.useAmbientOcclusion()) material = renderer.materialFinder().ambientOcclusion(TriState.FALSE).find();
        join.start(level, pos, rand, ctx);
        join.joins = ContinuityConfig.INSTANCE.connectedTextures.get() && ContinuityFeatureStates.get().getConnectedTexturesState().isEnabled();
        ctx.pushTransform(join);
        try {
            join.part(new Part(state, state, ctx.getModelData(), true));
            for (BakedQuad q : ThinQuads.quads(look, 0, 0, List.of(), slot.boxes(), false, Thin.arms(look.mask()).toAabbs(), rand.get(), ctx.getRenderType())) {
                join.plain = ThinQuads.isRim(q);
                ctx.getEmitter().fromVanilla(q, material, null).emit();
            }
        } finally {
            ctx.popTransform();
            join.level = null;
        }
        try {
            if (ClientLinks.IRIS) ShaderGlass.name(ctx, state);
            join.more.outputTo(ctx.getEmitter());
            join.more.reset();
            if (ClientLinks.WEATHER) {
                Films.emit(level, pos, Windows.pane(slot), ctx);
                Films.edges(level, pos, Windows.pane(slot), ctx, () -> ThinQuads.quads(look, 0, 0, List.of(), slot.boxes(), false, Thin.arms(look.mask()).toAabbs(), rand.get(), null));
            }
        } finally { if (ClientLinks.IRIS) ShaderGlass.name(ctx, null); }
    }

    private static final ThreadLocal<Join> JOIN = ThreadLocal.withInitial(Join::new);

    /** What Continuity does to a quad, with the part of the framed block that the quad belongs to. */
    private static final class Join implements RenderContext.QuadTransform {
        final ProcessingContextImpl more = new ProcessingContextImpl();
        BlockAndTintGetter level;
        BlockPos pos;
        Supplier<RandomSource> rand;
        RenderContext ctx;
        Part part;
        boolean joins, plain;
        Function<TextureAtlasSprite, QuadProcessors.Slice> rules;

        void start(BlockAndTintGetter level, BlockPos pos, Supplier<RandomSource> rand, RenderContext ctx) {
            this.level = level; this.pos = pos; this.rand = rand; this.ctx = ctx; part = null;
            more.reset();
            more.prepare();
        }

        void part(Part p) {
            if (p == part) return;
            part = p;
            if (ClientLinks.IRIS) ShaderGlass.name(ctx, p.glass ? p.camo : null);
            rules = p.glass && joins ? QuadProcessors.getCache(p.camo) : null;
        }

        @Override
        public boolean transform(MutableQuadView quad) {
            if (ctx.isFaceCulled(quad.cullFace())) return false;
            if (rules == null || plain) return true;
            passes:
            for (int pass = 0; pass < 4; pass++) {
                TextureAtlasSprite sprite = RenderUtil.getSpriteFinder().find(quad);
                var slice = rules.apply(sprite);
                for (QuadProcessor p : pass == 0 ? slice.processors() : slice.multipassProcessors()) {
                    switch (p.processQuad(quad, sprite, level, part.camo, part.shape, pos, rand, pass, more)) {
                        case NEXT_PROCESSOR -> {}
                        case NEXT_PASS -> { continue passes; }
                        case STOP -> { return true; }
                        case DISCARD -> { return false; }
                    }
                }
                return true;
            }
            return true;
        }
    }
}
