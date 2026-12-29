package dev.convergence.packpolish.mixin.minecraft;

import dev.convergence.packpolish.PackList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The button that shows the packs from inside mods too. */
@Mixin(PackSelectionScreen.class)
public abstract class PackSelectionScreenMixin extends Screen {
    @Shadow @Final private PackSelectionModel model;
    @Shadow private void populateLists() {}

    private PackSelectionScreenMixin() { super(Component.empty()); }

    @Unique private static Component packpolish$text() { return Component.translatable(PackList.all ? "packpolish.packs.few" : "packpolish.packs.all"); }

    @Inject(method = "init", at = @At("TAIL"))
    private void packpolish$button(CallbackInfo ci) {
        if (!PackList.ours(((PackSelectionModelAccessor) model).packpolish$repository())) return;
        addRenderableWidget(Button.builder(packpolish$text(), b -> { PackList.all = !PackList.all; b.setMessage(packpolish$text()); populateLists(); })
            .bounds(width - 84, 6, 78, 18).tooltip(Tooltip.create(Component.translatable("packpolish.packs.tip"))).build());
    }
}
