package dev.convergence.flavorbuffs;

import com.mojang.datafixers.util.Either;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

/**
 * The hunger a food fills, as the icons of the hunger bar, with its saturation as a gold rim. Legendary Survival Overhaul
 * draws the drops of water below in the same way, so nothing here is needed for drinks that only quench.
 */
record HungerTip(int hunger, float saturation) implements TooltipComponent {
    static void add(RenderTooltipEvent.GatherComponents e) {
        if (e.getItemStack().isEmpty() || !FlavorBuffs.config.showTooltips) return;
        FoodProperties food = e.getItemStack().get(DataComponents.FOOD);
        if (food != null && (food.nutrition() > 0 || food.saturation() > 0)) e.getTooltipElements().add(Either.right(new HungerTip(food.nutrition(), food.saturation())));
    }

    record Icons(HungerTip tip) implements ClientTooltipComponent {
        private static final int SIZE = 9, MOST = 10;
        private static final ResourceLocation EMPTY = sprite("food_empty"), FULL = sprite("food_full"), HALF = sprite("food_half"),
                RIM = Infusions.id("textures/gui/saturation_full.png"), RIM_HALF = Infusions.id("textures/gui/saturation_half.png");

        private static ResourceLocation sprite(String name) { return ResourceLocation.withDefaultNamespace("hud/" + name); }

        private int hunger() { return Math.min(MOST * 2, tip.hunger); }
        private int rim() { return Math.min(MOST * 2, Math.round(tip.saturation)); }
        private int count() { return (Math.max(hunger(), rim()) + 1) / 2; }

        @Override public int getHeight() { return SIZE + 2; }
        @Override public int getWidth(Font font) { return count() * SIZE; }

        @Override public void renderImage(Font font, int x, int y, GuiGraphics g) {
            for (int i = 0; i < count(); i++) {
                int at = x + i * SIZE, half = i * 2 + 1;
                g.blitSprite(EMPTY, at, y, SIZE, SIZE);
                if (hunger() >= half) g.blitSprite(hunger() > half ? FULL : HALF, at, y, SIZE, SIZE);
                if (rim() >= half) g.blit(rim() > half ? RIM : RIM_HALF, at, y, 0, 0, SIZE, SIZE, SIZE, SIZE);
            }
        }
    }
}
