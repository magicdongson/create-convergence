package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.convergence.nexus.NexusMenu;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Mouse Tweaks' scroll wheel moves items to and from any slot. Keep it away from the offhand, worn things, the small crafting grid and the trash. */
@Pseudo
@Mixin(targets = "yalter.mousetweaks.Main", remap = false)
abstract class MouseTweaksMixin {
    @ModifyVariable(method = {"findPushSlots", "findPullSlot"}, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0, remap = false)
    private static List<Slot> nexus$onlyStorage(List<Slot> slots) {
        var player = Minecraft.getInstance().player;
        if (player == null || Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen) return slots;
        return slots.stream().filter(s -> nexus$storage(player.containerMenu, s)).toList();
    }

    /** Mouse Tweaks moves as many items as the step is large, and a mouse may report two or three notches as one step. One step moves one item at most; the small steps of a smooth wheel still add up to one. */
    @ModifyExpressionValue(method = "onMouseScrolled", at = @At(value = "INVOKE", target = "Lyalter/mousetweaks/ScrollItemScaling;scale(D)D"), require = 0, remap = false)
    private static double nexus$oneItem(double step) { return Math.clamp(step, -1, 1); }

    @Unique
    private static boolean nexus$storage(AbstractContainerMenu menu, Slot s) {
        if (s.container instanceof Inventory) return s.getContainerSlot() < Inventory.INVENTORY_SIZE;
        if (menu instanceof NexusMenu n) return n.inOpenPage(s.index);
        if (menu instanceof InventoryMenu) return false;
        String name = menu.getClass().getName();
        return !name.equals("top.theillusivec4.curios.common.inventory.container.CuriosContainer") && !name.equals("lain.mods.cos.impl.inventory.ContainerCosArmor");
    }
}
