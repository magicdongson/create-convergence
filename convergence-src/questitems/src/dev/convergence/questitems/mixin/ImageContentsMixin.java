package dev.convergence.questitems.mixin;

import dev.convergence.questitems.CardItems;
import dev.convergence.questitems.QuestItems;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.client.PositionedIngredient;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.embedded.BaseContentsWidget;
import dev.ftb.mods.ftbquests.client.gui.quests.embedded.ImageContentsWidget;
import dev.ftb.mods.ftbquests.util.component.ImageContentLine;
import dev.ftb.mods.ftbquests.util.component.QuestDescriptionLine;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** The slots on a recipe card in a quest's text are items. */
@Mixin(value = ImageContentsWidget.class, remap = false)
public abstract class ImageContentsMixin extends BaseContentsWidget<ImageContentLine> {
    private ImageContentsMixin(Panel parent, ImageContentLine content, QuestDescriptionLine.EditCallback edit) {
        super(parent, content, edit);
    }

    @Unique
    private CardItems.Spot questitems$spot() {
        return isMouseOver() ? CardItems.at(getContent().getResource(), getMouseX() + 0.5, getMouseY() + 0.5, getX(), getY(), getWidth(), getHeight()) : null;
    }

    @Override
    public Optional<PositionedIngredient> getIngredientUnderMouse() {
        CardItems.Spot s = questitems$spot();
        return s == null ? Optional.empty() : Optional.of(new PositionedIngredient(s.stack(), new Rect2i((int) (getX() + s.x() * getWidth()),
                (int) (getY() + s.y() * getHeight()), (int) (s.w() * getWidth()), (int) (s.h() * getHeight())), true));
    }

    @Inject(method = "draw", at = @At("TAIL"), remap = false)
    private void questitems$highlight(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        CardItems.Spot s = questitems$spot();
        if (s != null) graphics.fill((int) Math.round(x + s.x() * w), (int) Math.round(y + s.y() * h),
                (int) Math.round(x + (s.x() + s.w()) * w), (int) Math.round(y + (s.y() + s.h()) * h), 0x60FFFFFF);
    }

    @Inject(method = "mousePressed", at = @At("HEAD"), cancellable = true, remap = false)
    private void questitems$click(MouseButton button, CallbackInfoReturnable<Boolean> cir) {
        CardItems.Spot s = questitems$spot();
        if (s != null && !ClientQuestFile.getInstance().canEdit() && QuestItems.click(button, s.stack())) cir.setReturnValue(true);
    }
}
