package dev.convergence.flavorbuffs;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;

/** A small red bolt or yellow star in the corner of an infused drink. */
final class DrinkBadge implements IItemDecorator {
    static void register(RegisterItemDecorationsEvent e) {
        DrinkBadge badge = new DrinkBadge();
        Drinks.all().forEach(i -> e.register(i, badge));
    }

    @Override public boolean render(GuiGraphics g, Font font, ItemStack stack, int x, int y) {
        Drinks.Infusion by = Drinks.infusion(stack);
        if (by == null) return false;
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.blit(ResourceLocation.fromNamespaceAndPath(FlavorBuffs.MODID, "textures/gui/" + by.id + ".png"), x, y, 0, 0, 7, 7, 7, 7);
        g.pose().popPose();
        return true;
    }
}
