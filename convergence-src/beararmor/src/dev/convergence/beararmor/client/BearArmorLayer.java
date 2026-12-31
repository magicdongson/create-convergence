package dev.convergence.beararmor.client;

import com.crispytwig.naturalist.world.entity.animal.bear.Bear;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.convergence.beararmor.BearArmorItem;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;

/** Plates around the bear's shapes. Each hangs on the part of the bear it covers and so walks, sits, sleeps and strikes with it. */
final class BearArmorLayer<T extends Bear, M extends HierarchicalModel<T>> extends RenderLayer<T, M> {
    // the way from the part Naturalist calls root (that is what its models give as theirs) to the part that is covered
    private static final String[][] BROWN_ON = {{"butt", "body"}, {"butt", "body", "skullRot", "neck"}, {"legs", "rightArm"}, {"legs", "leftArm"}};
    private static final String[][] BLACK_ON = {{"body"}, {"body", "skullRot", "skull"}, {"front_legs", "right_arm"}, {"front_legs", "left_arm"}};
    private static final String[] PIECES = {"body", "head", "right", "left"};

    private final ModelPart[] pieces = new ModelPart[PIECES.length];
    private final ModelPart[][] on = new ModelPart[PIECES.length][];
    private final boolean black;

    BearArmorLayer(RenderLayerParent<T, M> parent, ModelPart armor, boolean black) {
        super(parent);
        this.black = black;
        String[][] ways = black ? BLACK_ON : BROWN_ON;
        for (int i = 0; i < PIECES.length; i++) {
            pieces[i] = armor.getChild(PIECES[i]);
            ModelPart at = parent.getModel().root();
            on[i] = new ModelPart[ways[i].length + 1];
            on[i][0] = at;
            for (int k = 0; k < ways[i].length; k++) on[i][k + 1] = at = at.getChild(ways[i][k]);
        }
    }

    static LayerDefinition brown() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, -8.5F, -13, 17, 15, 10, new CubeDeformation(0.7F)).texOffs(0, 26).addBox(-7.5F, -6.5F, -3, 15, 13, 14, new CubeDeformation(0.6F)), PartPose.offset(0, -0.5F, 1));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(60, 0).addBox(-5.5F, -19, -20, 11, 10, 7, new CubeDeformation(0.6F)), PartPose.offset(0, 12.25F, 13.375F));
        root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(60, 20).mirror().addBox(-2.5F, 0, -3, 5, 9, 6, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(60, 20).addBox(-2.5F, 0, -3, 5, 9, 6, new CubeDeformation(0.5F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    static LayerDefinition black() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -6.2F, -9.4F, 12, 12, 19, new CubeDeformation(0.7F)), PartPose.ZERO);
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(64, 0).addBox(-4.5F, -2, -6.4F, 9, 7, 6, new CubeDeformation(0.6F)), PartPose.ZERO);
        root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(64, 20).mirror().addBox(-2, 0, -2, 4, 7, 4, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(64, 20).addBox(-2, 0, -2, 4, 7, 4, new CubeDeformation(0.5F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T bear, float a, float b, float c, float d, float e, float f) {
        if (bear.isBaby() || bear.isInvisible() || !(bear.getItemBySlot(EquipmentSlot.BODY).getItem() instanceof BearArmorItem armor)) return;
        VertexConsumer to = buffers.getBuffer(RenderType.entityCutoutNoCull(armor.texture(black)));
        for (int i = 0; i < pieces.length; i++) {
            pose.pushPose();
            for (ModelPart p : on[i]) p.translateAndRotate(pose);
            pieces[i].render(pose, to, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }
}
