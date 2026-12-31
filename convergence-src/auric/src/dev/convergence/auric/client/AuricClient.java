package dev.convergence.auric.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.convergence.auric.Auric;
import dev.convergence.auric.AuricBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

@Mod(value = Auric.ID, dist = Dist.CLIENT)
public final class AuricClient {
    private static final ModelResourceLocation ORB = ModelResourceLocation.standalone(Auric.id("block/orb"));

    public AuricClient(IEventBus bus) {
        bus.addListener((ModelEvent.RegisterAdditional e) -> e.register(ORB));
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(Auric.TYPE.get(), c -> new Orb());
            e.registerBlockEntityRenderer(Auric.CONDENSER_TYPE.get(), c -> new Mana());
        });
    }

    /** The mana behind the glass, as high as the tank is full. */
    private static final class Mana implements BlockEntityRenderer<dev.convergence.auric.CondenserBlockEntity> {
        @Override public void render(dev.convergence.auric.CondenserBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            var fluid = be.fluid();
            if (fluid.isEmpty()) return;
            float a = 3.1F / 16, b = 12.9F / 16, full = Math.min(1F, fluid.getAmount() / (float) dev.convergence.auric.CondenserBlockEntity.CAPACITY);
            net.createmod.catnip.platform.NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, a, 3.05F / 16, a, b, (3.05F + 9.9F * full) / 16, b, buffers, pose, light, false, false);
        }
    }

    /** Two cubes turning against each other in the middle of the ring, in the colour of the aspect. */
    private static final class Orb implements BlockEntityRenderer<AuricBlockEntity> {
        @Override public void render(AuricBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            boolean lit = be.getBlockState().getValue(BlockStateProperties.LIT);
            int colour = be.primal().colour;
            float dim = lit ? 1 : 0.55F, turn = Mth.lerp(partial, be.lastTurn, be.turn);
            var model = Minecraft.getInstance().getModelManager().getModel(ORB);
            var out = buffers.getBuffer(RenderType.cutout());
            pose.pushPose();
            pose.translate(0.5, 0.5625 + Mth.sin(turn * 0.03F) * 0.02, 0.5);
            for (int i = 0; i < 2; i++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(i == 0 ? turn : -turn * 0.7F));
                pose.mulPose(Axis.XP.rotationDegrees(i == 0 ? 45 : turn * 0.5F));
                pose.mulPose(Axis.ZP.rotationDegrees(i * 45));
                pose.translate(-0.5, -0.5, -0.5);
                Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(), out, null, model,
                    (colour >> 16 & 255) / 255F * dim, (colour >> 8 & 255) / 255F * dim, (colour & 255) / 255F * dim,
                    lit ? LightTexture.FULL_BRIGHT : light, overlay, ModelData.EMPTY, RenderType.cutout());
                pose.popPose();
            }
            pose.popPose();
        }
    }
}
