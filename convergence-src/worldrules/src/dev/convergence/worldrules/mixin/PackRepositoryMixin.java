package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.WorldRules;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Our override pack always opens last, so it wins. Its place in the list is not enough: Kaleidoscope Compat pins its packs to the
 *  top, and a world keeps the order it was saved with. */
@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {
    @Inject(method = "openAllSelected", at = @At("RETURN"), cancellable = true)
    private void worldrules$oursLast(CallbackInfoReturnable<List<PackResources>> cir) {
        List<PackResources> all = new ArrayList<>(), ours = new ArrayList<>();
        for (PackResources p : cir.getReturnValue()) (p.packId().equals(WorldRules.TOP_PACK) ? ours : all).add(p);
        if (ours.isEmpty()) return;
        all.addAll(ours);
        cir.setReturnValue(List.copyOf(all));
    }
}
