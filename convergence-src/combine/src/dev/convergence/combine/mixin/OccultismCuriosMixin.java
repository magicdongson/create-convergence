package dev.convergence.combine.mixin;

import dev.convergence.combine.Worn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Occultism looks through the slots itself. */
@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.util.CuriosUtil", remap = false)
public class OccultismCuriosMixin {
    @Unique private static final ResourceLocation COMBINE$GOGGLES = ResourceLocation.fromNamespaceAndPath("occultism", "otherworld_goggles");

    @Inject(method = "hasGoggles", at = @At("RETURN"), cancellable = true)
    private static void combine$inside(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && Worn.has(player, COMBINE$GOGGLES)) cir.setReturnValue(true);
    }
}
