package dev.convergence.packpolish.mixin.minecraft;

import dev.convergence.packpolish.PackList;
import java.util.List;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** An arrow moves a pack past the next one that can be seen, not past one that is left out. */
@Mixin(targets = "net.minecraft.client.gui.screens.packs.PackSelectionModel$EntryBase")
public abstract class PackEntryMixin {
    @Shadow @Final private Pack pack;
    @Shadow protected abstract List<Pack> getSelfList();

    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
    private int packpolish$far(int step) {
        List<Pack> list = getSelfList();
        int from = list.indexOf(pack), to = from + step;
        if (from < 0) return step;
        while (to >= 0 && to < list.size() && !PackList.shown(list.get(to), true)) to += step;
        return to < 0 || to >= list.size() || list.get(to).isFixedPosition() ? step : to - from;
    }
}
