package dev.convergence.combine.client;

import dev.convergence.combine.Combine;
import dev.convergence.combine.Fused;
import dev.convergence.combine.FusedBow;
import dev.convergence.combine.FusedGun;
import dev.convergence.combine.Fx;
import dev.convergence.combine.Mods;
import dev.convergence.combine.Net;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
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
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = Combine.ID, dist = Dist.CLIENT)
public final class CombineClient {
    private static final boolean COMBAT = ModList.get().isLoaded("bettercombat");

    public CombineClient(IEventBus bus, ModContainer container) {
        Fx.show = FxClient::add;
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(Combine.STRIKE.get(), StrikeRenderer::new);
            e.registerEntityRenderer(Combine.FIELD.get(), FieldRenderer::new);
        });
        bus.addListener(CombineClient::bows);
        if (ModList.get().isLoaded("playeranimator")) bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(Poses::setup));
        else Net.Pose.show = m -> { // without Player Animator an ability is a plain swing of the arm
            var level = net.minecraft.client.Minecraft.getInstance().level;
            if (level != null && level.getEntity(m.player()) instanceof net.minecraft.world.entity.LivingEntity p) p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        };
        NeoForge.EVENT_BUS.addListener(CombineClient::camera);
        container.registerConfig(ModConfig.Type.CLIENT, Recoil.SPEC);
        FusedGun.shot = Recoil::shot;
        NeoForge.EVENT_BUS.addListener(Recoil::tick);
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> { // what a modifier of another mod does in our guns
            Mods.Fit f = Mods.ALL.get(BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()));
            if (f == null) return;
            var guns = Component.empty();
            for (String g : Mods.GUNS.keySet()) if (f.guns().contains(g)) guns.append(guns.getSiblings().isEmpty() ? "" : ", ").append(Component.translatable("item.combine." + g));
            e.getToolTip().add(Component.translatable("combine.modifier.in", guns).withStyle(ChatFormatting.GRAY));
            e.getToolTip().add(Component.literal(" ").append(Component.translatable("combine.modifier." + f.id().getPath())).withStyle(ChatFormatting.BLUE));
        });
        NeoForge.EVENT_BUS.addListener((ComputeFovModifierEvent e) -> { // the game only zooms in for its own bow
            if (e.getPlayer().isShiftKeyDown() && e.getPlayer().getMainHandItem().getItem() instanceof FusedGun) {
                double z = Mods.of(e.getPlayer().getMainHandItem()).zoom;
                if (z > 0) e.setNewFovModifier(e.getNewFovModifier() * (float) z);
            } else if (e.getPlayer().isUsingItem() && e.getPlayer().getUseItem().getItem() instanceof FusedBow b) {
                float t = Math.min(1, e.getPlayer().getTicksUsingItem() / 20F);
                e.setNewFovModifier(e.getNewFovModifier() * (1 - t * t * (b.spec().step() == 1 ? 0.15F : 0.22F)));
            }
        });
        bus.addListener(CombineClient::guns);
        NeoForge.EVENT_BUS.addListener(FxClient::tick);
        NeoForge.EVENT_BUS.addListener(FxClient::draw);
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.LeftClickEmpty e) -> { 
            boolean off = COMBAT && Blows.offhand();
            if ((off ? e.getEntity().getOffhandItem() : e.getItemStack()).getItem() instanceof Fused) PacketDistributor.sendToServer(new Net.Swing(off));
        });
        // holding the trigger would slow the player down like eating does
        NeoForge.EVENT_BUS.addListener((MovementInputUpdateEvent e) -> {
            if (e.getEntity().isUsingItem() && e.getEntity().getUseItem().getItem() instanceof FusedGun && !e.getEntity().isPassenger()) { e.getInput().leftImpulse *= 4; e.getInput().forwardImpulse *= 4; }
        });
    }

    /** The kick of a gun, the tremble of a full draw and heavy blows close by move the view a little. Aiming stays exact: only the picture moves. */
    private static void camera(ViewportEvent.ComputeCameraAngles e) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null) return;
        float part = (float) e.getPartialTick(), much = mc.options.damageTiltStrength().get().floatValue(), time = mc.player.tickCount + part;
        float shake = FxClient.shake(mc.player.getEyePosition(), part) * much;
        if (shake > 0.01F) {
            e.setPitch(e.getPitch() + Mth.sin(time * 2.9F) * shake * 1.3F);
            e.setYaw(e.getYaw() + Mth.sin(time * 2.3F + 1) * shake * 0.9F);
            e.setRoll(e.getRoll() + Mth.sin(time * 1.9F + 2) * shake * 1.1F);
        }
        Recoil.camera(e, part, much);
        if (mc.options.getCameraType().isFirstPerson() && mc.player.isUsingItem() && mc.player.getUseItem().getItem() instanceof Fused) {
            if (Feel.drawn(mc.player, part) >= 1) e.setRoll(e.getRoll() + Mth.sin(time * 1.4F) * 0.12F * much);
        }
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
                float kick = Math.max(0, 1 - Feel.since(s, s.getUseDuration(p) - p.getUseItemRemainingTicks() + part) * 1.6F);
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                kick *= kick * Recoil.hand(s);
                pose.translate(side * 0.56F, -0.52F + equip * -0.6F + kick * 0.025F, -0.72F + kick * 0.16F);
                pose.mulPose(Axis.ZP.rotationDegrees(side * kick * -2));
                pose.mulPose(Axis.XP.rotationDegrees(kick * 7F + Mth.sin(p.tickCount + part) * 0.15F));
                return true;
            }
        };
        Combine.WEAPONS.values().forEach(d -> { if (d.get() instanceof FusedGun g) e.registerItem(held, g); });
    }
}
