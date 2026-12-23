package dev.convergence.questitems.mixin;

import dev.convergence.questitems.QuestItems;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestDescriptionTextField;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Item names in a quest's text carry their item as hover text (quest_engine.py); clicking one opens EMI. */
@Mixin(value = QuestDescriptionTextField.class, remap = false)
public abstract class DescriptionTextMixin {
    @Inject(method = "mousePressed", at = @At("HEAD"), cancellable = true, remap = false)
    private void questitems$click(MouseButton button, CallbackInfoReturnable<Boolean> cir) {
        QuestDescriptionTextField self = (QuestDescriptionTextField) (Object) this;
        if (!self.isMouseOver() || ClientQuestFile.getInstance().canEdit()) return;
        self.getIngredientUnderMouse().ifPresent(i -> {
            if (i.ingredient() instanceof ItemStack stack && QuestItems.click(button, stack)) cir.setReturnValue(true);
        });
    }
}
