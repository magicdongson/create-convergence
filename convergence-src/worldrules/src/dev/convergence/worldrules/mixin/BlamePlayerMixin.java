package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.convergence.worldrules.Blame;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

/** A player's hit, with what the weapon does after it, and a click on a creature. */
@Mixin(Player.class)
public abstract class BlamePlayerMixin {
    @WrapMethod(method = "attack")
    private void worldrules$attack(Entity target, Operation<Void> attack) {
        int mark = Blame.begin((Player) (Object) this, target);
        try { attack.call(target); } finally { Blame.end(mark); }
    }

    @WrapMethod(method = "interactOn")
    private InteractionResult worldrules$click(Entity target, InteractionHand hand, Operation<InteractionResult> click) {
        int mark = Blame.begin((Player) (Object) this, target);
        try { return click.call(target, hand); } finally { Blame.end(mark); }
    }
}
