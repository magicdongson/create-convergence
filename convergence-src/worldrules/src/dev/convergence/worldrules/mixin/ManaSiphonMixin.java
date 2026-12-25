package dev.convergence.worldrules.mixin;

import dev.convergence.worldrules.Siphon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Create: Wizardry's Mana Siphon takes more from each player at a time and stores more for each point of mana. Mobs, eggs and items stay as they are. */
@Pseudo
@Mixin(targets = "net.ttzplayz.create_wizardry.block.mana_siphon.ManaSiphonBlockEntity", remap = false)
abstract class ManaSiphonMixin {
    @Shadow(remap = false) private int fillMana(int amount) { throw new AssertionError(); }

    @Redirect(method = "drainPlayer", remap = false, at = @At(value = "FIELD", target = "Lnet/ttzplayz/create_wizardry/CWConfig;manaSiphonDrainPerOp:I", remap = false))
    private int worldrules$mana() { return Siphon.MANA.get(); }

    /** The caller counts in units of a player's mana and pays for as many as this returns. */
    @Redirect(method = "drainPlayer", remap = false, at = @At(value = "INVOKE", target = "Lnet/ttzplayz/create_wizardry/block/mana_siphon/ManaSiphonBlockEntity;fillMana(I)I", remap = false))
    private int worldrules$fill(@org.spongepowered.asm.mixin.injection.Coerce Object self, int mana) {
        int each = Siphon.YIELD.get();
        return (fillMana(mana * each) + each - 1) / each;
    }
}
