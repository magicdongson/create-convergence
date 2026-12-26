package dev.convergence.worldrules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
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

    private record Waiting(String dimension, BlockPos pos, long died) {
        void send(ServerPlayer p) { if (p.connection.hasChannel(Landed.TYPE)) PacketDistributor.sendToPlayer(p, new Landed(dimension, pos, Math.max(0, System.currentTimeMillis() - died))); }
    }

    /** Stones that landed after their owner had left. */
    private static final Map<UUID, List<Waiting>> WAITING = new HashMap<>();

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").optional().playToClient(Landed.TYPE, Landed.CODEC, (m, c) -> {
            if (ModList.get().isLoaded("diorama")) GraveWaypoints.landed(m);
        }));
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
        var w = new Waiting(level.dimension().location().toString(), inWorld(level, pos), t.getLong("time"));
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

    private Graves() {}
}
