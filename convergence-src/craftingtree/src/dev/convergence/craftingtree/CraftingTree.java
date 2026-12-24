package dev.convergence.craftingtree;

import com.mojang.blaze3d.platform.InputConstants;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;

/** Client only. A key over any item, or in the world with an item in hand, opens its tree. */
@Mod(value = CraftingTree.ID, dist = Dist.CLIENT)
public final class CraftingTree {
    public static final String ID = "craftingtree";
    private static final String CATEGORY = "key.categories.craftingtree";
    public static final KeyMapping OPEN = new KeyMapping("key.craftingtree.open", KeyConflictContext.IN_GAME, InputConstants.UNKNOWN, CATEGORY);
    public static final KeyMapping HOVERED = new KeyMapping("key.craftingtree.hovered", KeyConflictContext.GUI, InputConstants.Type.KEYSYM, InputConstants.KEY_Y, CATEGORY);

    public CraftingTree(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent e) -> { e.register(OPEN); e.register(HOVERED); });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post e) -> {
            if (e.getScreen() instanceof TreeScreen || !HOVERED.isActiveAndMatches(InputConstants.getKey(e.getKeyCode(), e.getScanCode()))) return;
            if (EmiApi.isSearchFocused() || e.getScreen().getFocused() instanceof EditBox b && b.canConsumeInput()) return;
            EmiIngredient i = EmiApi.getHoveredStack(true).getStack();
            if (i.isEmpty()) return;
            open(i.getEmiStacks().get(0));
            e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            while (OPEN.consumeClick()) if (mc.screen == null && mc.player != null) open(EmiStack.of(mc.player.getMainHandItem()));
        });
    }

    /** Opens the tree without an item, or with one. Also called by Nexus. */
    public static void open(ItemStack s) { open(EmiStack.of(s)); }

    public static void open(EmiStack s) {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new TreeScreen(mc.screen, s));
    }
}
