package dev.convergence.nexus.mixin;

import com.enzonic.aeronauticswinds.config.WindsConfig;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.nexus.client.HudCards;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Create Atmospherics' info card is moved with its own settings. They end at 600 and 400 pixels, which is not the edge of a large window at GUI scale 1: at the end of the scale it goes all the way. */
@Pseudo
@Mixin(targets = "com.enzonic.aeronauticswinds.client.InfoCardOverlay", remap = false)
abstract class InfoCardMixin {
    @ModifyVariable(method = "render", at = @At("STORE"), index = 14, require = 0, remap = false)
    private int nexus$left(int x) { return WindsConfig.CLIENT.infoCardOffsetX.get() <= -600 ? HudCards.EDGE : x; }

    @ModifyVariable(method = "render", at = @At("STORE"), index = 15, require = 0, remap = false)
    private int nexus$top(int y, @Local(index = 12) int height, @Local(index = 14) int x) {
        int at = WindsConfig.CLIENT.infoCardOffsetY.get() <= -400 ? HudCards.EDGE : y;
        if (x < 60) HudCards.info(at + height);
        return at;
    }
}
