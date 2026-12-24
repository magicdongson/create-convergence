package dev.convergence.supergear.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.convergence.supergear.GearColors;
import dev.convergence.supergear.SuperGear;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.glfw.GLFW;

@Mod(value = SuperGear.ID, dist = Dist.CLIENT)
public final class SuperGearClient {
    /** Not bound at first. Without a key, Alt + C over a piece in the inventory opens the screen too. */
    static final KeyMapping KEY = new KeyMapping("key.supergear.colors", KeyConflictContext.UNIVERSAL, InputConstants.UNKNOWN, "key.categories.supergear");

    public SuperGearClient(IEventBus bus) {
        bus.addListener(RegisterClientExtensionsEvent.class, e -> e.registerItem(new Worn(), SuperGear.HELMET, SuperGear.CHESTPLATE, SuperGear.LEGGINGS, SuperGear.BOOTS));
        bus.addListener(RegisterColorHandlersEvent.Item.class, e -> e.register(SuperGearClient::tint, SuperGear.HELMET, SuperGear.CHESTPLATE, SuperGear.LEGGINGS, SuperGear.BOOTS));
        bus.addListener(RegisterKeyMappingsEvent.class, e -> e.register(KEY));
        bus.addListener(RegisterClientReloadListenersEvent.class, e -> e.registerReloadListener((ResourceManagerReloadListener) m -> { ArmorModel.clear(); Paint.clear(); }));
        NeoForge.EVENT_BUS.addListener(SuperGearClient::tick);
        NeoForge.EVENT_BUS.addListener(SuperGearClient::tooltip);
        NeoForge.EVENT_BUS.addListener(SuperGearClient::key);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, e -> ArmorModel.drawing(e.getEntity(), e.getMultiBufferSource()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Post.class, e -> ArmorModel.drawing(null, null));
    }

    static boolean isPiece(ItemStack s) { return s.is(SuperGear.HELMET) || s.is(SuperGear.CHESTPLATE) || s.is(SuperGear.LEGGINGS) || s.is(SuperGear.BOOTS); }

    private static final class Worn implements IClientItemExtensions {
        @Override
        public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            ArmorModel m = ArmorModel.of(slot);
            return m == null ? original : m.prepare(wearer, SuperGear.colors(stack));
        }
        @Override
        public Model getGenericArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            Model m = IClientItemExtensions.super.getGenericArmorModel(wearer, stack, slot, original); // copies the pose
            if (m instanceof ArmorModel a) a.fitArms();
            return m;
        }
        @Override
        public int getArmorLayerTintColor(ItemStack stack, LivingEntity wearer, ArmorMaterial.Layer layer, int index, int fallback) {
            return index == 0 ? -1 : 0; // the first layer starts the drawing, any other one is skipped
        }
    }

    /** Icon layers: plate, trim, glow, and a white shine that keeps its color. The gray pictures are a bit dark, so lift the color. */
    private static int tint(ItemStack stack, int layer) {
        GearColors c = SuperGear.colors(stack);
        return switch (layer) { case 0 -> lift(c.plate()); case 1 -> lift(c.trim()); case 2 -> lift(c.glow()); default -> -1; };
    }
    private static int lift(int rgb) {
        int out = 0xFF;
        for (int s = 16; s >= 0; s -= 8) out = out << 8 | Math.min(255, (rgb >> s & 255) * 7 / 5);
        return out;
    }

    private static void tick(ClientTickEvent.Post e) {
        boolean open = false;
        while (KEY.consumeClick()) open = true;
        if (open && Minecraft.getInstance().screen == null) ColorScreen.open();
    }

    private static void tooltip(ItemTooltipEvent e) {
        if (!isPiece(e.getItemStack()) || Minecraft.getInstance().player == null) return;
        Component key = KEY.isUnbound() ? Component.literal("Alt + C") : KEY.getTranslatedKeyMessage();
        e.getToolTip().add(Math.min(1, e.getToolTip().size()), Component.translatable("supergear.colors.hint", key.copy().withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY));
    }

    private static void key(ScreenEvent.KeyPressed.Pre e) {
        if (!(e.getScreen() instanceof AbstractContainerScreen<?> s) || typing(s)) return;
        // Ctrl + Alt is AltGr, which types letters on some keyboards
        boolean hit = KEY.isUnbound() ? e.getKeyCode() == GLFW.GLFW_KEY_C && Screen.hasAltDown() && !Screen.hasControlDown() : KEY.isActiveAndMatches(InputConstants.getKey(e.getKeyCode(), e.getScanCode()));
        if (!hit || s.getSlotUnderMouse() == null || !isPiece(s.getSlotUnderMouse().getItem())) return;
        Minecraft.getInstance().player.closeContainer(); // or the server would keep the chest open and ignore clicks in the next inventory
        ColorScreen.open();
        e.setCanceled(true);
    }

    /** The search field of the creative inventory takes letters without being the screen's focused part. */
    private static boolean typing(Screen s) {
        if (s.getFocused() instanceof EditBox) return true;
        for (var w : s.children()) if (w instanceof EditBox b && b.canConsumeInput()) return true;
        return s.getFocused() instanceof RecipeBookComponent r && r.isVisible() && !KEY.isUnbound();
    }
}
