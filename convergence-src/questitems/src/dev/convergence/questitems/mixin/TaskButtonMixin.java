package dev.convergence.questitems.mixin;

import dev.convergence.questitems.QuestItems;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.TaskButton;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Right-click on a task shows what its item is used for. Left-click shows recipes through EmiHelper. */
@Mixin(value = TaskButton.class, remap = false)
public abstract class TaskButtonMixin {
    @Inject(method = "onClicked", at = @At("HEAD"), cancellable = true, remap = false)
    private void questitems$uses(MouseButton button, CallbackInfo ci) {
        if (!button.isRight() || ClientQuestFile.getInstance().canEdit()) return;
        ((TaskButton) (Object) this).getIngredientUnderMouse().ifPresent(i -> {
            if (i.ingredient() instanceof ItemStack stack && QuestItems.show(stack, true)) ci.cancel();
        });
    }
}
