package dev.convergence.questitems.mixin;

import dev.convergence.questitems.CardItems;
import dev.convergence.questitems.QuestItems;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.client.PositionedIngredient;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterImageButton;
import dev.ftb.mods.ftbquests.quest.ChapterImage;
import dev.ftb.mods.ftbquests.quest.ImageClickAction;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** Items drawn on a chapter's art. A picture without a click action never notices the mouse, so it is let in where an item is. */
@Mixin(value = ChapterImageButton.class, remap = false)
public abstract class ChapterImageMixin extends Button {
    @Shadow @Final private ChapterImage chapterImage;

    private ChapterImageMixin(Panel panel, Component title, Icon icon) {
        super(panel, title, icon);
    }

    @Unique
    private CardItems.Spot questitems$spot(int mouseX, int mouseY) {
        return chapterImage.getRotation() != 0 ? null
                : CardItems.at(chapterImage.getImage().toString(), mouseX + 0.5, mouseY + 0.5, getX(), getY(), getWidth(), getHeight());
    }

    @Redirect(method = "checkMouseOver", remap = false,
            at = @At(value = "INVOKE", target = "Ldev/ftb/mods/ftbquests/quest/ImageClickAction;isNone()Z", remap = false))
    private boolean questitems$letIn(ImageClickAction action, int mouseX, int mouseY) {
        return action.isNone() && questitems$spot(mouseX, mouseY) == null;
    }

    @Override
    public Optional<PositionedIngredient> getIngredientUnderMouse() {
        CardItems.Spot s = isMouseOver() ? questitems$spot(getMouseX(), getMouseY()) : null;
        return s == null ? Optional.empty() : PositionedIngredient.of(s.stack(), this, true);
    }

    @Inject(method = "draw", at = @At("TAIL"), remap = false)
    private void questitems$highlight(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        CardItems.Spot s = isMouseOver() ? questitems$spot(getMouseX(), getMouseY()) : null;
        if (s != null) graphics.fill((int) Math.round(x + s.x() * w), (int) Math.round(y + s.y() * h),
                (int) Math.round(x + (s.x() + s.w()) * w), (int) Math.round(y + (s.y() + s.h()) * h), 0x40FFFFFF);
    }

    @Inject(method = "mousePressed", at = @At("HEAD"), cancellable = true, remap = false)
    private void questitems$click(MouseButton button, CallbackInfoReturnable<Boolean> cir) {
        if (!isMouseOver() || ClientQuestFile.getInstance().canEdit() || !chapterImage.getClickAction().isNone()) return;
        CardItems.Spot s = questitems$spot(getMouseX(), getMouseY());
        if (s != null && QuestItems.click(button, s.stack())) cir.setReturnValue(true);
    }
}
