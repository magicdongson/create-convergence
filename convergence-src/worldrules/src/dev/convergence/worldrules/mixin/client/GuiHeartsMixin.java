package dev.convergence.worldrules.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.convergence.worldrules.client.Hearts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link Hearts}. */
@Mixin(Gui.class)
public abstract class GuiHeartsMixin {
    /** Rows are counted with the broken and shield hearts, so armor and everything above moves up when they need one more. */
    @ModifyArg(method = "renderHealthLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;ceil(F)I", ordinal = 2))
    private float worldrules$rows(float rows) {
        Player p = Minecraft.getInstance().getCameraEntity() instanceof Player c ? c : null;
        return p == null ? rows : rows + (Hearts.broken(p) + Hearts.shield(p)) / 10f;
    }

    @WrapOperation(method = "renderHearts", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"))
    private void worldrules$golden(Gui gui, GuiGraphics g, @org.spongepowered.asm.mixin.injection.Coerce Object type, int x, int y, boolean hardcore, boolean blink, boolean half, Operation<Void> draw,
                                   @Local(argsOnly = true) Player p, @Local(argsOnly = true, ordinal = 2) int row, @Local(ordinal = 7) int real, @Local(ordinal = 10) int at) {
        int broken = at < real ? 0 : Hearts.broken(p), to = at + broken;
        if (broken > 0) { x += (to % 10 - at % 10) * 8; y -= (to / 10 - at / 10) * row; }
        draw.call(gui, g, type, x, y, hardcore, blink, half);
    }

    @Inject(method = "renderHearts", at = @At("TAIL"))
    private void worldrules$others(GuiGraphics g, Player p, int x, int y, int row, int regen, float max, int health, int shown, int absorption, boolean blink, CallbackInfo ci) {
        Hearts.draw(g, p, x, y, row, Mth.ceil(max / 2.0), Mth.ceil(absorption / 2.0));
    }
}
