package dev.convergence.worldtiers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Picks the rare mob that becomes an elite, and passes the game's events on to those that are loaded. */
final class Elites {
    /** Distances in blocks, times in ticks. */
    static final int APART = 128, FROM_BED = 64, FROM_SPAWN = 128, DARK = 6, PAUSE = 10 * 60 * 20, FIRST_HOUR = 60 * 60 * 20;

    private static final Map<UUID, Elite> LOADED = new LinkedHashMap<>();
    /** Player -> when an elite last came near, in game time. Forgotten at a restart, which only lets the next one come sooner. */
    private static final Map<UUID, Long> LAST = new HashMap<>();

    private Elites() {}

    private static Elite of(Entity e) { return e == null || e.level().isClientSide ? null : LOADED.get(e.getUUID()); }

    // ---- choice ----
    @SubscribeEvent(priority = EventPriority.LOW)
    static void choose(FinalizeSpawnEvent e) {
        if (e.getSpawnType() != MobSpawnType.NATURAL || e.isSpawnCancelled() || !Config.ELITES.get() || !(e.getLevel() instanceof ServerLevel level)) return;
        Mob mob = e.getEntity();
        for (var k : Tiers.now.elites().values()) {
            Double chance = k.from().get(mob.getType());
            if (chance == null || k.trial() && !Config.TRIAL.get() || level.random.nextDouble() >= chance * Config.ELITE_CHANCE.get() || refusal(k, level, mob.blockPosition()) != null) continue;
            if (k.base() == mob.getType()) mob.getPersistentData().putString(Elite.KIND, k.id());
            else {  // it comes in place of this one, on the next turn: a spawn in the middle of a spawn would repeat this event
                e.setSpawnCancelled(true);
                BlockPos pos = mob.blockPosition();
                level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1, () -> { if (level.isLoaded(pos)) put(k, level, pos, MobSpawnType.EVENT); }));
            }
            for (ServerPlayer p : level.players()) if (p.distanceToSqr(mob) < APART * APART) LAST.put(p.getUUID(), level.getGameTime());
            return;
        }
    }

    static boolean put(Tiers.Kind k, ServerLevel level, BlockPos pos, MobSpawnType how) {
        if (!(k.base().create(level) instanceof Mob m)) return false;
        m.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        m.getPersistentData().putString(Elite.KIND, k.id());
        EventHooks.finalizeMobSpawn(m, level, level.getCurrentDifficultyAt(pos), how, null);
        level.addFreshEntityWithPassengers(m);
        return true;
    }

    /** Why this elite may not come here, or null. The cheap questions first. */
    static String refusal(Tiers.Kind k, ServerLevel level, BlockPos pos) {
        if (TierData.current < k.tier()) return "the tier is too low";
        if (!k.lives(level.getBiome(pos))) return "not its place";
        for (BlockPos p : Elite.around(pos, DARK)) if (level.getBrightness(LightLayer.BLOCK, p) > 0) return "block light";
        for (Elite e : LOADED.values()) if (e.mob.level() == level && e.mob.blockPosition().distSqr(pos) < APART * APART) return "another elite is near";
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.blockPosition().distSqr(pos) >= APART * APART) continue;
            if (p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) < FIRST_HOUR) return "a player in the first hour";
            Long last = LAST.get(p.getUUID());
            if (last != null && level.getGameTime() - last < PAUSE) return "too soon after the last one";
        }
        if (level.dimension() == Level.OVERWORLD && level.getSharedSpawnPos().distSqr(pos) < FROM_SPAWN * FROM_SPAWN) return "the world spawn";
        for (ServerPlayer p : level.getServer().getPlayerList().getPlayers())  // also a respawn anchor
            if (p.getRespawnPosition() != null && p.getRespawnDimension() == level.dimension() && p.getRespawnPosition().distSqr(pos) < FROM_BED * FROM_BED) return "a bed";
        // any bed, so the homes of players who are away and villages are safe as well
        if (level.getPoiManager().getInRange(t -> t.is(PoiTypes.HOME), pos, FROM_BED, PoiManager.Occupancy.ANY).findAny().isPresent()) return "a bed";
        return null;
    }

    // ---- those that are loaded ----
    @SubscribeEvent
    static void join(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide()) return;
        if (e.loadedFromDisk() && (e.getEntity().getPersistentData().getBoolean(Elite.PROP) || e.getEntity().getPersistentData().getBoolean(Elite.SIGN))) { e.setCanceled(true); return; }
        if (!Config.DOORS.get() && e.getEntity() instanceof Mob m && BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getNamespace().equals("undead_revamp2")) m.goalSelector.removeAllGoals(g -> g instanceof BreakDoorGoal);
        if (!(e.getEntity() instanceof Mob mob) || !mob.getPersistentData().contains(Elite.KIND)) return;
        var kind = Tiers.now.elites().get(mob.getPersistentData().getString(Elite.KIND));
        if (kind != null) LOADED.put(mob.getUUID(), new Elite(mob, kind));
    }

    @SubscribeEvent
    static void leave(EntityLeaveLevelEvent e) {
        Elite elite = of(e.getEntity());
        if (elite == null || elite.mob != e.getEntity()) return;
        LOADED.remove(e.getEntity().getUUID());
        elite.gone();
    }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post e) {
        if (LOADED.isEmpty() || !e.getServer().tickRateManager().runsNormally()) return;
        for (Elite x : new ArrayList<>(LOADED.values())) x.tick();
    }

    @SubscribeEvent
    static void stopped(ServerStoppedEvent e) {
        LOADED.clear();
        LAST.clear();
    }

    // ---- fights ----
    @SubscribeEvent
    static void damage(LivingIncomingDamageEvent e) {
        LivingEntity victim = e.getEntity();
        if (LOADED.isEmpty() || victim.level().isClientSide) return;
        Entity by = e.getSource().getEntity(), with = e.getSource().getDirectEntity();
        if (by != null && by != victim && side(by) != null && side(by).equals(side(victim))) { e.setCanceled(true); return; }  // an elite and its guards do not hurt each other
        Elite attacker = by == with ? of(by) : null;
        if (attacker != null && !attacker.striking) {
            if (attacker.winding()) { e.setCanceled(true); return; }  // the wind-up is the player's moment
            e.setAmount(byDifficulty(attacker.hits(attacker.kind.hit()), victim.level().getDifficulty()));
        }
        Elite hit = of(victim);
        if (hit == null) return;
        float left = hit.shield(e.getSource(), e.getAmount());
        if (left <= 0) e.setCanceled(true); else e.setAmount(left);
    }

    @SubscribeEvent
    static void landed(LivingDamageEvent.Post e) {
        if (LOADED.isEmpty() || e.getNewDamage() <= 0 || e.getSource().getEntity() != e.getSource().getDirectEntity()) return;
        Elite by = of(e.getSource().getEntity());
        if (by != null && !by.striking && e.getEntity() != by.mob) by.landed(e.getEntity());
    }

    /** Resistance V stops all damage. A mob's own mod may give it for a block or a roar; an elite is protected only by its own moves, which a player can read. */
    @SubscribeEvent
    static void immune(MobEffectEvent.Applicable e) {
        if (!LOADED.isEmpty() && e.getEffectInstance().is(MobEffects.DAMAGE_RESISTANCE) && e.getEffectInstance().getAmplifier() >= 4 && of(e.getEntity()) != null) e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** The elite it is or guards. */
    private static UUID side(Entity e) {
        if (of(e) != null) return e.getUUID();
        return e.getPersistentData().hasUUID(Elite.GUARD) ? e.getPersistentData().getUUID(Elite.GUARD) : null;
    }

    /** As the game does it with the hits of its own mobs. */
    private static float byDifficulty(float hit, Difficulty d) {
        return switch (d) { case EASY -> Math.min(hit / 2 + 1, hit); case HARD -> hit * 1.5F; default -> hit; };
    }

    /** A guard fell. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void death(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (LOADED.isEmpty() || dead.level().isClientSide || !dead.getPersistentData().hasUUID(Elite.GUARD)) return;
        Elite elite = LOADED.get(dead.getPersistentData().getUUID(Elite.GUARD));
        if (elite != null) elite.mourned = dead.getKillCredit();
    }

    /** For a player's kill only; a machine gets what the ordinary mob drops. */
    @SubscribeEvent
    static void drops(LivingDropsEvent e) {
        Elite elite = of(e.getEntity());
        if (elite == null || elite.kind.loot() == null || !(e.getEntity().getKillCredit() instanceof ServerPlayer p) || p instanceof FakePlayer) return;
        LivingEntity mob = e.getEntity();
        ServerLevel level = elite.level();
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, mob).withParameter(LootContextParams.ORIGIN, mob.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, e.getSource()).withParameter(LootContextParams.LAST_DAMAGE_PLAYER, p).withLuck(p.getLuck())
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, e.getSource().getEntity()).withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, e.getSource().getDirectEntity())
                .create(LootContextParamSets.ENTITY);
        level.getServer().reloadableRegistries().getLootTable(elite.kind.loot()).getRandomItems(params, s -> e.getDrops().add(new ItemEntity(level, mob.getX(), mob.getY() + 0.5, mob.getZ(), s)));
    }

    @SubscribeEvent
    static void peace(MobDespawnEvent e) {
        if (e.getEntity().level().getDifficulty() == Difficulty.PEACEFUL && of(e.getEntity()) != null) e.setResult(MobDespawnEvent.Result.ALLOW);
    }
}
