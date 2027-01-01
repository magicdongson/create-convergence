package dev.convergence.heralds;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The bosses that are about, from the moment they are announced until they are dead or gone. The players who were told have a waypoint for each, and get the news of it. A boss
 * whose land is not loaded is still there, so it is kept in the world's own data, also over a restart. When its land is loaded again and it is not in it, it is gone.
 */
final class Hunt extends SavedData {
    private static final int EVERY = 40, NOT_THERE = 5;

    private static final class Quarry {
        int id;
        String name;
        Rank rank;
        ResourceLocation dimension;
        BlockPos at;
        /** One announcement may be for several of a kind. The waypoint is at the first of them that lives. */
        final List<UUID> who = new ArrayList<>();
        final Set<UUID> told = new HashSet<>();
        int missing;
    }

    private final Map<Integer, Quarry> all = new HashMap<>();
    private int next = 1;

    private static Hunt of(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(new Factory<>(Hunt::new, Hunt::load, null), "heralds_hunt"); }

    /** A new one, and the number of its waypoint; 0 if there is none. */
    static int begins(LivingEntity who, Rank rank, List<ServerPlayer> told) {
        if (!Config.SPOTS.get() || told.isEmpty()) return 0;
        Hunt h = of(who.getServer());
        Quarry q = new Quarry();
        q.id = h.next++;
        q.name = who.getDisplayName().getString();
        q.rank = rank;
        q.dimension = who.level().dimension().location();
        q.at = who.blockPosition();
        q.who.add(who.getUUID());
        for (ServerPlayer p : told) q.told.add(p.getUUID());
        h.all.put(q.id, q);
        h.setDirty();
        send(who.getServer(), q, spot(q));
        return q.id;
    }

    /** Another of the same kind that was not announced by itself. */
    static void joins(LivingEntity who, int hunt) {
        if (hunt == 0) return;
        Hunt h = of(who.getServer());
        Quarry q = h.all.get(hunt);
        if (q != null && !q.who.contains(who.getUUID())) { q.who.add(who.getUUID()); h.setDirty(); }
    }

    private static CustomPacketPayload spot(Quarry q) { return new Net.Spot(q.id, Component.literal(q.name).withStyle(Style.EMPTY), q.rank, q.dimension, q.at.getX(), q.at.getY(), q.at.getZ()); }

    private static void send(MinecraftServer s, Quarry q, CustomPacketPayload what) {
        for (UUID id : q.told) { ServerPlayer p = s.getPlayerList().getPlayer(id); if (p != null && p.connection.hasChannel(what.type())) PacketDistributor.sendToPlayer(p, what); }
    }

    private void lost(MinecraftServer s, UUID who) {
        for (Quarry q : List.copyOf(all.values())) if (q.who.remove(who)) {
            q.missing = 0;
            setDirty();
            if (q.who.isEmpty()) end(s, q);
        }
    }

    private void end(MinecraftServer s, Quarry q) { all.remove(q.id); setDirty(); send(s, q, new Net.Gone(q.id)); }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    static void dies(LivingDeathEvent e) { if (e.getEntity().level() instanceof ServerLevel l && Rank.of(e.getEntity()) != Rank.NONE) of(l.getServer()).lost(l.getServer(), e.getEntity().getUUID()); }

    /** Killed or discarded, it is gone. Unloaded with its land or on its way to another dimension, it is not. */
    @SubscribeEvent
    static void leaves(EntityLeaveLevelEvent e) {
        Entity x = e.getEntity();
        if (!(e.getLevel() instanceof ServerLevel l) || !(x instanceof LivingEntity) || x.getRemovalReason() == null || !x.getRemovalReason().shouldDestroy() || !l.getServer().isSameThread()) return;
        Hunt h = of(l.getServer());
        if (!h.all.isEmpty()) h.lost(l.getServer(), x.getUUID());
    }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post e) {
        MinecraftServer s = e.getServer();
        if (s.getTickCount() % EVERY != 0) return;
        Hunt h = of(s);
        for (Quarry q : List.copyOf(h.all.values())) h.look(s, q);
    }

    private void look(MinecraftServer s, Quarry q) {
        if (!Config.SPOTS.get()) { end(s, q); return; }
        for (UUID id : q.who) for (ServerLevel l : s.getAllLevels()) {
            Entity x = l.getEntity(id);
            if (x == null || !x.isAlive()) continue;
            q.missing = 0;
            ResourceLocation d = l.dimension().location();
            BlockPos now = x.blockPosition();
            if (d.equals(q.dimension) && now.distManhattan(q.at) < 3) return;
            q.dimension = d;
            q.at = now;
            setDirty();
            send(s, q, spot(q));
            return;
        }
        ServerLevel l = s.getLevel(ResourceKey.create(Registries.DIMENSION, q.dimension));
        if (l == null) { end(s, q); return; }
        // its land has to be there with all that lives in it before anybody can say that the boss is not
        if (!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(q.at))) { q.missing = 0; return; }
        if (++q.missing >= NOT_THERE) end(s, q);
    }

    @SubscribeEvent
    static void joined(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        for (Quarry q : of(p.getServer()).all.values()) if (q.told.contains(p.getUUID()) && p.connection.hasChannel(Net.Spot.TYPE)) PacketDistributor.sendToPlayer(p, spot(q));
    }

    private static Hunt load(CompoundTag t, HolderLookup.Provider registries) {
        Hunt h = new Hunt();
        h.next = Math.max(1, t.getInt("next"));
        for (Tag x : t.getList("all", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            Quarry q = new Quarry();
            q.id = c.getInt("id");
            q.name = c.getString("name");
            q.rank = c.getBoolean("boss") ? Rank.BOSS : Rank.MINIBOSS;
            q.dimension = ResourceLocation.tryParse(c.getString("dimension"));
            q.at = BlockPos.of(c.getLong("at"));
            for (Tag u : c.getList("who", Tag.TAG_INT_ARRAY)) q.who.add(net.minecraft.nbt.NbtUtils.loadUUID(u));
            for (Tag u : c.getList("told", Tag.TAG_INT_ARRAY)) q.told.add(net.minecraft.nbt.NbtUtils.loadUUID(u));
            if (q.dimension != null && !q.who.isEmpty()) h.all.put(q.id, q);
        }
        return h;
    }

    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider registries) {
        t.putInt("next", next);
        ListTag list = new ListTag();
        for (Quarry q : all.values()) {
            CompoundTag c = new CompoundTag();
            c.putInt("id", q.id);
            c.putString("name", q.name);
            c.putBoolean("boss", q.rank == Rank.BOSS);
            c.putString("dimension", q.dimension.toString());
            c.putLong("at", q.at.asLong());
            ListTag who = new ListTag(), told = new ListTag();
            q.who.forEach(u -> who.add(net.minecraft.nbt.NbtUtils.createUUID(u)));
            q.told.forEach(u -> told.add(net.minecraft.nbt.NbtUtils.createUUID(u)));
            c.put("who", who);
            c.put("told", told);
            list.add(c);
        }
        t.put("all", list);
        return t;
    }
}
