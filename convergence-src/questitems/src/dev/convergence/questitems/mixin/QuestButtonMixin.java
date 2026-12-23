package dev.convergence.questitems.mixin;

import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.util.client.PositionedIngredient;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestButton;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** On the map only quests with one item task answered to R and U. Now every quest does, with the item its icon shows. */
@Mixin(value = QuestButton.class, remap = false)
public abstract class QuestButtonMixin extends Button {
    private QuestButtonMixin(Panel panel, Component title, Icon icon) {
        super(panel, title, icon);
    }

    @Inject(method = "getIngredientUnderMouse", at = @At("RETURN"), cancellable = true, remap = false)
    private void questitems$icon(CallbackInfoReturnable<Optional<PositionedIngredient>> cir) {
        if (cir.getReturnValue().filter(i -> i.ingredient() instanceof ItemStack s && !s.isEmpty()).isPresent()) return;
        if (icon != null && icon.getIngredient() instanceof ItemStack s && !s.isEmpty()) cir.setReturnValue(PositionedIngredient.of(s, this));
    }
}
