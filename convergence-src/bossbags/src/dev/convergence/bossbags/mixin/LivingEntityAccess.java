package dev.convergence.bossbags.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** What the game does for a kill, so that it can be done once more for another player. */
@Mixin(LivingEntity.class)
public interface LivingEntityAccess {
    @Accessor("lastHurtByPlayer") Player bossbags$creditedPlayer();
    @Accessor("lastHurtByPlayer") void bossbags$creditedPlayer(Player p);
    @Accessor("lastHurtByPlayerTime") int bossbags$creditTime();
    @Accessor("lastHurtByPlayerTime") void bossbags$creditTime(int ticks);
    @Invoker("shouldDropLoot") boolean bossbags$shouldDropLoot();
    @Invoker("dropFromLootTable") void bossbags$dropFromLootTable(DamageSource source, boolean byPlayer);
    @Invoker("dropCustomDeathLoot") void bossbags$dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean byPlayer);
}
