package dev.convergence.worldrules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * The gravestone flies some blocks away from where a player died, but Diorama marks the place of death. The server notes every death in
 * the gravestone's data (GravePlacedMixin) and tells its owner where the stone came to rest; GraveWaypoints then moves the marker.
 */
public final class Graves {
    private static final String TAG = "worldrules_death";

    /** @param age milliseconds since the death. The clocks of server and player may differ. */
    public record Landed(String dimension, BlockPos pos, long age) implements CustomPacketPayload {
        public static final Type<Landed> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("worldrules", "grave_landed"));
        static final StreamCodec<RegistryFriendlyByteBuf, Landed> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Landed::dimension, BlockPos.STREAM_CODEC, Landed::pos, ByteBufCodecs.VAR_LONG, Landed::age, Landed::new);
        @Override public Type<Landed> type() { return TYPE; }
    }

    /** A grave to mark on the map, and the marker's name. */
    public record Spot(String dimension, BlockPos pos, String name) {
        static final StreamCodec<RegistryFriendlyByteBuf, Spot> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Spot::dimension, BlockPos.STREAM_CODEC, Spot::pos, ByteBufCodecs.STRING_UTF8, Spot::name, Spot::new);
    }
    /** The answer to /graves map. */
    public record Show(List<Spot> spots) implements CustomPacketPayload {
        public static final Type<Show> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("worldrules", "show_graves"));
        static final StreamCodec<RegistryFriendlyByteBuf, Show> CODEC = Spot.CODEC.<List<Spot>>apply(ByteBufCodecs.list()).map(Show::new, Show::spots);
        @Override public Type<Show> type() { return TYPE; }
    }

    private record Waiting(String dimension, BlockPos pos, long died) {
        void send(ServerPlayer p) { if (p.connection.hasChannel(Landed.TYPE)) PacketDistributor.sendToPlayer(p, new Landed(dimension, pos, Math.max(0, System.currentTimeMillis() - died))); }
    }

    /** Stones that landed after their owner had left. */
    private static final Map<UUID, List<Waiting>> WAITING = new HashMap<>();

    static void register(IEventBus modBus) {
        boolean map = ModList.get().isLoaded("diorama");
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").optional()
                .playToClient(Landed.TYPE, Landed.CODEC, (m, c) -> { if (map) GraveWaypoints.landed(m); })
                .playToClient(Show.TYPE, Show.CODEC, (m, c) -> c.player().displayClientMessage(Component.literal(
                        !map ? "The map mod Diorama is missing." : GraveWaypoints.show(m.spots()) ? "Marked on your map." : "The map is not ready yet."), false)));
        if (ModList.get().isLoaded("yagm")) NeoForge.EVENT_BUS.addListener(LostGraves::register);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            var list = WAITING.remove(e.getEntity().getUUID());
            if (list != null && e.getEntity() instanceof ServerPlayer p) list.forEach(w -> w.send(p));
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> WAITING.clear());
    }

    public static void died(ServerPlayer player, CompoundTag grave) {
        CompoundTag t = new CompoundTag();
        t.putUUID("player", player.getUUID());
        t.putLong("time", System.currentTimeMillis());
        grave.put(TAG, t);
    }

    /** The stone stands, or its contents lie, at this block. */
    public static void landed(ServerLevel level, BlockPos pos, CompoundTag grave) {
        if (grave == null || !grave.contains(TAG)) return;
        CompoundTag t = grave.getCompound(TAG);
        grave.remove(TAG);
        UUID owner = t.getUUID("player");
        BlockPos seen = inWorld(level, pos);
        if (!seen.equals(pos)) LostGraves.remember(level, grave, seen);
        var w = new Waiting(level.dimension().location().toString(), seen, t.getLong("time"));
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(owner);
        if (p != null) w.send(p); else WAITING.computeIfAbsent(owner, k -> new ArrayList<>()).add(w);
    }

    /** A block of an airship is stored far away; this is where the ship shows it. */
    private static BlockPos inWorld(ServerLevel level, BlockPos pos) {
        if (!ModList.get().isLoaded("sable")) return pos;
        try {
            Class<?> c = Class.forName("dev.ryanhcode.sable.companion.SableCompanion");
            var project = c.getMethod("projectOutOfSubLevel", net.minecraft.world.level.Level.class, Vec3.class);
            return BlockPos.containing((Vec3) project.invoke(c.getField("INSTANCE").get(null), level, Vec3.atCenterOf(pos)));
        } catch (ReflectiveOperationException | LinkageError e) {
            org.slf4j.LoggerFactory.getLogger("worldrules").warn("Sable has changed: no world position for a gravestone on a ship", e);
            return pos;
        }
    }

    static final String SEEN = "worldrules_seen";
    /** Sable keeps ships beyond this, far outside what players reach. */
    private static final int SHIPYARD = 10_000_000;

    /** Where a player finds this gravestone. On a ship that is not loaded: where it was when the stone landed, or null if nobody noted it. */
    static BlockPos whereSeen(ServerLevel level, BlockPos pos, CompoundTag record) {
        BlockPos w = inWorld(level, pos);
        if (!w.equals(pos) || Math.abs(pos.getX()) < SHIPYARD && Math.abs(pos.getZ()) < SHIPYARD) return w;
        return record.contains(SEEN) ? BlockPos.of(record.getLong(SEEN)) : null;
    }

    private Graves() {}
}
