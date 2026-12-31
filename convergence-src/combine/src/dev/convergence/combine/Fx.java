package dev.convergence.combine;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** A picture in the world that lasts a moment: drawn by the client, no entity. */
public record Fx(int kind, int color, float size, int ticks, List<Vec3> points) implements CustomPacketPayload {
    public static final int ARC = 0, RING = 1, SPIKES = 2, BEAM = 3, SLASH = 4, BURST = 5, FLASH = 6, HIT = 7, SHAKE = 8, KICK = 9;
    public static final Type<Fx> TYPE = new Type<>(Combine.id("fx"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Fx> CODEC = StreamCodec.of(Fx::write, Fx::read);

    private static void write(RegistryFriendlyByteBuf b, Fx f) {
        b.writeByte(f.kind); b.writeInt(f.color); b.writeFloat(f.size); b.writeVarInt(f.ticks); b.writeVarInt(f.points.size());
        for (Vec3 p : f.points) b.writeVec3(p);
    }
    private static Fx read(RegistryFriendlyByteBuf b) {
        int kind = b.readByte(), color = b.readInt(); float size = b.readFloat(); int ticks = b.readVarInt(), n = Math.min(256, b.readVarInt());
        List<Vec3> p = new ArrayList<>(n);
        for (int i = 0; i < n; i++) p.add(b.readVec3());
        return new Fx(kind, color, size, ticks, p);
    }

    /** Set by the client half of the mod. */
    public static Consumer<Fx> show = f -> {};

    static void send(ServerLevel level, int kind, int color, double size, int ticks, List<Vec3> points) {
        if (points.isEmpty()) return;
        Vec3 p = points.getFirst();
        PacketDistributor.sendToPlayersNear(level, null, p.x, p.y, p.z, 72, new Fx(kind, color, (float) size, ticks, points));
    }
    static void send(ServerLevel level, int kind, int color, double size, int ticks, Vec3... points) { send(level, kind, color, size, ticks, List.of(points)); }

    /** Shakes the view of whoever stands near. */
    static void shake(ServerLevel level, Vec3 at, double by) { send(level, SHAKE, 0, by, 8, at); }

    @Override public Type<Fx> type() { return TYPE; }
}
