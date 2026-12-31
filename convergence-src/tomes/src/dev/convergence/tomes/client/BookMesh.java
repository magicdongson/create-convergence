package dev.convergence.tomes.client;

import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

/** The book of the enchanting table with the same measures, picture layout and movement, but each part in a place of its own. The game's spine lies in one plane with the edges of the pages (both start at x 0), the two blocks of pages
 *  reach into each other, and the covers are 0.01 pixels from the pages: on the table, open and far away, nobody sees it, in a hand the parts flicker through each other. */
final class BookMesh {
    /** Pixels between parts that do not touch, and half the thickness of a cover. */
    private static final float GAP = 0.06F, HALF = 0.1F;
    private final ModelPart leaf1, leaf2;
    final BookModel model;

    BookMesh() {
        MeshDefinition m = new MeshDefinition(); PartDefinition r = m.getRoot();
        CubeDeformation thick = new CubeDeformation(0, 0, HALF); // the picture is laid out for a sheet without thickness, and stays so
        r.addOrReplaceChild("left_lid", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -5, HALF, 6, 10, 0.005F, thick), PartPose.offset(0, 0, -1));
        r.addOrReplaceChild("right_lid", CubeListBuilder.create().texOffs(16, 0).addBox(0, -5, HALF, 6, 10, 0.005F, thick), PartPose.offset(0, 0, 1));
        r.addOrReplaceChild("seam", CubeListBuilder.create().texOffs(12, 0).addBox(-1, -5, -HALF - 0.005F, 2, 10, 0.005F, thick), PartPose.rotation(0, (float) Math.PI / 2, 0));
        r.addOrReplaceChild("left_pages", CubeListBuilder.create().texOffs(0, 10).addBox(GAP, -4, -1 + GAP, 5, 8, 1 - GAP), PartPose.ZERO);
        r.addOrReplaceChild("right_pages", CubeListBuilder.create().texOffs(12, 10).addBox(GAP, -4, 0, 5, 8, 1 - GAP), PartPose.ZERO);
        CubeListBuilder leaf = CubeListBuilder.create().texOffs(24, 10).addBox(GAP, -4, -0.0025F, 5, 8, 0.005F);
        r.addOrReplaceChild("flip_page1", leaf, PartPose.ZERO);
        r.addOrReplaceChild("flip_page2", leaf, PartPose.ZERO);
        ModelPart root = LayerDefinition.create(m, 64, 32).bakeRoot();
        leaf1 = root.getChild("flip_page1"); leaf2 = root.getChild("flip_page2");
        model = new BookModel(root);
    }

    /** a and b: how far each loose leaf has turned. One that rests lies on its block of pages and would share its plane, so only a turning one is drawn. */
    void pose(float time, float a, float b, float open) {
        model.setupAnim(time, a, b, open);
        leaf1.visible = turning(a, open); leaf2.visible = turning(b, open);
    }
    private static boolean turning(float t, float open) { return open > 0.1F && t > 0.03F && t < 0.97F; }
    RenderType type(net.minecraft.resources.ResourceLocation picture) { return model.renderType(picture); }
}
