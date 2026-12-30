package dev.convergence.worldrules.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The player who gets a creature's experience and loot, and for how long. */
@Mixin(LivingEntity.class)
public interface BlameCredit {
    @Accessor("lastHurtByPlayer") Player worldrules$credited();
    @Accessor("lastHurtByPlayer") void worldrules$credited(Player p);
    @Accessor("lastHurtByPlayerTime") int worldrules$creditTime();
    @Accessor("lastHurtByPlayerTime") void worldrules$creditTime(int ticks);
}
