package dev.convergence.heralds;

import dev.convergence.heralds.Net.Way;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Who comes, and whom to tell. Each creature is told of once in its life: the word is in its own data and so lasts over a restart. One that came with the land, or while nobody was near, waits until somebody comes close. */
final class Watch {
    /** In the creature's data: it was told of, or never will be. */
    static final String TOLD = "heralds:told";
    /** Ticks until it is told of. By then its own mod has given it a name and an owner. */
    private static final int DRESS = 5;
    /** Several of a kind that come together, as the giant taintacles, are one message. Blocks and ticks. */
    private static final int GROUP = 64, GROUP_TIME = 60 * 20;

    private static final class Seen {
        final LivingEntity who;
        final boolean fresh;
        int age;
        Seen(LivingEntity who, boolean fresh) { this.who = who; this.fresh = fresh; }
    }

    private record Said(EntityType<?> type, ResourceKey<Level> where, Vec3 at, long time, int hunt) {}

    private static final Map<Entity, Seen> OPEN = new IdentityHashMap<>();
    private static final List<LivingEntity> RANKED = new ArrayList<>();
    private static final ArrayDeque<Said> LATELY = new ArrayDeque<>();
    /** The boss whose turn it is: what it brings into the world belongs to its fight. */
    private static Entity turn;

    private Watch() {}

    private static boolean told(Entity e) { return e.getPersistentData().getBoolean(TOLD); }
    private static void told(Entity e, boolean yes) { e.getPersistentData().putBoolean(TOLD, yes); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void join(EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !level.getServer().isSameThread() || !(e.getEntity() instanceof LivingEntity who) || Rank.of(who) == Rank.NONE) return;
        RANKED.add(who);
        if (told(who)) return;
        boolean fresh = !e.loadedFromDisk() && !(who instanceof Mob m && m.getSpawnType() == MobSpawnType.STRUCTURE);
        if (fresh && (turn != null && turn != who || byHand(who))) { told(who, true); return; }
        OPEN.put(who, new Seen(who, fresh));
    }

    private static boolean byHand(LivingEntity who) {
        MobSpawnType t = who instanceof Mob m ? m.getSpawnType() : null;
        return !Config.BY_HAND.get() && (t == MobSpawnType.COMMAND || t == MobSpawnType.SPAWN_EGG || t == MobSpawnType.BUCKET || t == MobSpawnType.DISPENSER);
    }

    @SubscribeEvent
    static void leave(EntityLeaveLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof LivingEntity) || RANKED.isEmpty()) return;
        OPEN.remove(e.getEntity());
        RANKED.removeIf(x -> x == e.getEntity());
    }

    @SubscribeEvent
    static void changed(LivingConversionEvent.Post e) { if (told(e.getEntity())) told(e.getOutcome(), true); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void before(EntityTickEvent.Pre e) {
        if (RANKED.isEmpty() || !(e.getEntity() instanceof LivingEntity x) || x.level().isClientSide) return;
        turn = null;
        for (LivingEntity r : RANKED) if (r == x) { turn = x; return; }
    }

    @SubscribeEvent
    static void after(EntityTickEvent.Post e) { if (turn == e.getEntity()) turn = null; }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post e) {
        turn = null;
        if (OPEN.isEmpty()) return;
        for (Iterator<Seen> i = OPEN.values().iterator(); i.hasNext();) {
            Seen s = i.next();
            if (s.who.isRemoved()) { i.remove(); continue; }
            if (++s.age < DRESS || s.age > DRESS && s.age % 20 != 0) continue;
            if (!s.who.isAlive()) { i.remove(); continue; }
            if (s.who instanceof OwnableEntity o && o.getOwnerUUID() != null) { told(s.who, true); i.remove(); continue; }
            if (Config.ON.get() && look(s, s.fresh && s.age == DRESS)) i.remove();
        }
    }

    /** True once somebody was told, or need not be. */
    private static boolean look(Seen s, boolean comes) {
        ServerLevel level = (ServerLevel) s.who.level();
        Rank rank = Rank.of(s.who);
        if (rank == Rank.NONE) return true;
        boolean boss = rank == Rank.BOSS;
        double range = comes ? (boss ? Config.BOSS_RANGE : Config.MINIBOSS_RANGE).get() : (boss ? Config.BOSS_NEAR : Config.MINIBOSS_NEAR).get();
        List<ServerPlayer> near = new ArrayList<>();
        for (ServerPlayer p : level.players()) {
            double dx = p.getX() - s.who.getX(), dz = p.getZ() - s.who.getZ();
            // a sleeper under the feet of somebody on the surface is none of their business yet
            if (dx * dx + dz * dz <= range * range && (comes || Math.abs(p.getY() - s.who.getY()) <= range * 0.6)) near.add(p);
        }
        if (near.stream().allMatch(ServerPlayer::isSpectator)) return false;
        told(s.who, true);
        long now = level.getGameTime();
        LATELY.removeIf(x -> now - x.time > GROUP_TIME || now < x.time);
        for (Said x : LATELY) if (x.type == s.who.getType() && x.where == level.dimension() && x.at.distanceToSqr(s.who.position()) < GROUP * GROUP) { Hunt.joins(s.who, x.hunt); return true; }
        Way way = !comes ? Way.WAITS : wild(s.who) ? Way.CAME : Way.AWOKE;
        var n = new Net.Notice(s.who.getId(), s.who.getDisplayName().plainCopy().withStyle(net.minecraft.network.chat.Style.EMPTY), rank, way, (float) s.who.getX(), (float) s.who.getY(), (float) s.who.getZ());
        for (ServerPlayer p : near) if (p.connection.hasChannel(Net.Notice.TYPE)) PacketDistributor.sendToPlayer(p, n);
        // one that waits in its arena has not come: it gets a message, but no place on the map
        int hunt = way == Way.WAITS ? 0 : Hunt.begins(s.who, rank, near);
        LATELY.add(new Said(s.who.getType(), level.dimension(), s.who.position(), now, hunt));
        Heralds.LOG.info("{} {} {} at {} {}, {} told", rank, BuiltInRegistries.ENTITY_TYPE.getKey(s.who.getType()), way, s.who.blockPosition().toShortString(), level.dimension().location(), near.size());
        return true;
    }

    /** Came by itself, as mobs of the night do. Everything else was called, by an altar, a ritual or a spawner. */
    private static boolean wild(LivingEntity who) {
        MobSpawnType t = who instanceof Mob m ? m.getSpawnType() : null;
        return t == MobSpawnType.NATURAL || t == MobSpawnType.CHUNK_GENERATION || t == MobSpawnType.PATROL || t == MobSpawnType.REINFORCEMENT || t == MobSpawnType.EVENT || t == MobSpawnType.JOCKEY;
    }

    /** The map marks by tag. Where the settings or the creature's own data say something else, the client has to be told. */
    @SubscribeEvent
    static void seen(PlayerEvent.StartTracking e) {
        if (!(e.getTarget() instanceof LivingEntity who) || !(e.getEntity() instanceof ServerPlayer p)) return;
        Rank is = Rank.of(who);
        if (is != Rank.byTag(who) && p.connection.hasChannel(Net.Mark.TYPE)) PacketDistributor.sendToPlayer(p, new Net.Mark(who.getId(), (byte) is.ordinal()));
    }

    @SubscribeEvent
    static void stopped(ServerStoppedEvent e) { OPEN.clear(); RANKED.clear(); LATELY.clear(); turn = null; }
}
