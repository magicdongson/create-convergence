package dev.convergence.combine.client;

import dev.convergence.combine.Combine;
import dev.convergence.combine.Fused;
import dev.convergence.combine.FusedGun;
import dev.convergence.combine.Fx;
import dev.convergence.combine.Net;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = Combine.ID, dist = Dist.CLIENT)
public final class CombineClient {
    public CombineClient(IEventBus bus, ModContainer container) {
        Fx.show = FxClient::add;
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(Combine.STRIKE.get(), StrikeRenderer::new);
            e.registerEntityRenderer(Combine.FIELD.get(), FieldRenderer::new);
        });
        bus.addListener(CombineClient::bows);
        bus.addListener(CombineClient::guns);
        NeoForge.EVENT_BUS.addListener(FxClient::tick);
        NeoForge.EVENT_BUS.addListener(FxClient::draw);
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.LeftClickEmpty e) -> { if (e.getItemStack().getItem() instanceof Fused) PacketDistributor.sendToServer(new Net.Swing()); });
        // holding the trigger would slow the player down like eating does
        NeoForge.EVENT_BUS.addListener((MovementInputUpdateEvent e) -> {
            if (e.getEntity().isUsingItem() && e.getEntity().getUseItem().getItem() instanceof FusedGun && !e.getEntity().isPassenger()) { e.getInput().leftImpulse *= 4; e.getInput().forwardImpulse *= 4; }
        });
    }

    private static void bows(FMLClientSetupEvent e) {
        e.enqueueWork(() -> Combine.WEAPONS.values().forEach(d -> {
            Item i = d.get();
            ItemProperties.register(i, ResourceLocation.withDefaultNamespace("pulling"), (s, l, x, n) -> x != null && x.isUsingItem() && x.getUseItem() == s ? 1 : 0);
            ItemProperties.register(i, ResourceLocation.withDefaultNamespace("pull"), (s, l, x, n) -> x == null || x.getUseItem() != s ? 0 : (s.getUseDuration(x) - x.getUseItemRemainingTicks()) / 20F);
        }));
    }

    private static void guns(RegisterClientExtensionsEvent e) {
        var held = new IClientItemExtensions() {
            @Override public HumanoidModel.ArmPose getArmPose(LivingEntity user, InteractionHand hand, ItemStack s) { return hand == InteractionHand.MAIN_HAND && !user.swinging ? HumanoidModel.ArmPose.CROSSBOW_HOLD : null; }
            @Override public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer p, HumanoidArm arm, ItemStack s, float part, float equip, float swing) {
                if (!p.isUsingItem() || p.getUseItem() != s) return false;
                int every = ((FusedGun) s.getItem()).spec().shooting().count("every", 5);
                float t = ((s.getUseDuration(p) - p.getUseItemRemainingTicks()) % every + part) / every, kick = Math.max(0, 1 - t * 1.6F);
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                pose.translate(side * 0.56F, -0.52F + equip * -0.6F + kick * 0.01F, -0.72F + kick * 0.09F);
                pose.mulPose(Axis.XP.rotationDegrees(kick * 3.5F + Mth.sin(p.tickCount + part) * 0.15F));
                return true;
            }
        };
        Combine.WEAPONS.values().forEach(d -> { if (d.get() instanceof FusedGun g) e.registerItem(held, g); });
    }
}
