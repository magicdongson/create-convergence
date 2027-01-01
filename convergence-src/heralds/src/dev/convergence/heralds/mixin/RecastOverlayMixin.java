package dev.convergence.heralds.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.convergence.heralds.client.SummonBar;
import io.redspace.ironsspellbooks.gui.overlays.RecastOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RecastOverlay.class)
public abstract class RecastOverlayMixin {
    @Shadow int bossbarOffset;

    @WrapMethod(method = "render")
    private void heralds$belowJade(GuiGraphics g, DeltaTracker delta, Operation<Void> draw) {
        float[] m = SummonBar.move(g, bossbarOffset);
        g.pose().pushPose();
        g.pose().translate(Math.round(m[0]), Math.round(m[1]), 0);
        draw.call(g, delta);
        g.pose().popPose();
    }
}
