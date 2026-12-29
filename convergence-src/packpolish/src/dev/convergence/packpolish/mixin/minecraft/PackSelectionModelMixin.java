package dev.convergence.packpolish.mixin.minecraft;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.convergence.packpolish.PackList;
import java.util.stream.Stream;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Only what the screen draws. The lists behind it stay whole, so a pack left out keeps its place and stays on. */
@Mixin(PackSelectionModel.class)
public abstract class PackSelectionModelMixin {
    @Shadow @Final private PackRepository repository;

    @ModifyReturnValue(method = {"getSelected", "getUnselected"}, at = @At("RETURN"))
    private Stream<PackSelectionModel.Entry> packpolish$few(Stream<PackSelectionModel.Entry> packs) {
        return PackList.ours(repository) ? packs.filter(e -> PackList.shown(e.getId(), e.isRequired(), e.isSelected())) : packs;
    }
}
