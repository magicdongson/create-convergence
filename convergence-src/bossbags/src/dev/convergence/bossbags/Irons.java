package dev.convergence.bossbags;

import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.entity.mobs.dead_king_boss.DeadKingBoss;
import io.redspace.ironsspellbooks.entity.mobs.wizards.fire_boss.FireBossEntity;
import io.redspace.ironsspellbooks.loot.BossLootHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/** Iron's Spells rolls a set of its own for everybody who stood in the arena when the fight began. The bags do that by who fought, so its handler is told of one player only. Loaded only with that mod. */
final class Irons {
    private Irons() {}

    static Entity summoner(Entity e) { return SummonManager.getOwner(e); }

    private static boolean ominous(LivingEntity boss) { return boss instanceof DeadKingBoss k ? k.isOminous() : boss instanceof FireBossEntity f && f.isOminous(); }

    /** Before the boss makes its drops: one share, for who killed it. */
    static void only(LivingEntity boss, UUID killer) {
        for (Class<?> c = boss.getClass(); c != LivingEntity.class; c = c.getSuperclass()) for (var f : c.getDeclaredFields()) if (f.getType() == BossLootHandler.class) {
            try { f.setAccessible(true); ((BossLootHandler) f.get(boss)).setParticipants(List.of(killer)); return; }
            catch (ReflectiveOperationException | RuntimeException x) { BossBags.LOG.error("Cannot reach the loot of {}", boss, x); return; }
        }
        BossBags.LOG.warn("{} has no loot handler of Iron's Spells, its bag may hold the shares of several players", boss);
    }

    /** What that handler gives one player: the shared tables and the tables for each. */
    static List<ItemStack> roll(LivingEntity boss, ServerLevel level, DamageSource source, ServerPlayer who) {
        var h = new BossLootHandler();
        h.setParticipants(List.of(who.getUUID()));
        h.prepareDrops((Mob) boss, level, source, true, ominous(boss), who);
        CompoundTag tag = new CompoundTag();
        h.save(tag, level.registryAccess());
        List<ItemStack> out = new ArrayList<>();
        for (Tag t : tag.getList("boss_loot_prepared", Tag.TAG_COMPOUND)) out.add(ItemStack.parseOptional(level.registryAccess(), ((CompoundTag) t).getCompound("item")));
        out.removeIf(ItemStack::isEmpty);
        return out;
    }
}
