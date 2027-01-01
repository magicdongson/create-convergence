package dev.convergence.heralds;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What the server tells. */
public final class Net {
    /** How it came: into the world, out of its sleep or a ritual, or it waits where it always was. */
    public enum Way { CAME, AWOKE, WAITS }

    /** Somebody comes. Where it was at that moment; the client looks at the creature itself as long as it sees it. */
    public record Notice(int id, Component name, Rank rank, Way way, float x, float y, float z) implements CustomPacketPayload {
        public static final Type<Notice> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Heralds.ID, "notice"));
        static final StreamCodec<RegistryFriendlyByteBuf, Notice> CODEC = StreamCodec.of((b, n) -> {
            b.writeVarInt(n.id); ComponentSerialization.TRUSTED_STREAM_CODEC.encode(b, n.name); b.writeByte(n.rank.ordinal()); b.writeByte(n.way.ordinal()); b.writeFloat(n.x); b.writeFloat(n.y); b.writeFloat(n.z);
        }, b -> new Notice(b.readVarInt(), ComponentSerialization.TRUSTED_STREAM_CODEC.decode(b), Rank.ALL[b.readByte()], Way.values()[b.readByte()], b.readFloat(), b.readFloat(), b.readFloat()));
        @Override public Type<Notice> type() { return TYPE; }
    }

    /** The rank of one creature, sent only where it differs from what its tags say. */
    public record Mark(int id, byte rank) implements CustomPacketPayload {
        public static final Type<Mark> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Heralds.ID, "mark"));
        static final StreamCodec<ByteBuf, Mark> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Mark::id, ByteBufCodecs.BYTE, Mark::rank, Mark::new);
        @Override public Type<Mark> type() { return TYPE; }
    }

    /** A boss that is about: where to find it, under a number that stays the same until it is gone. Sent when it comes, when it has moved, and to whoever joins. */
    public record Spot(int id, Component name, Rank rank, ResourceLocation dimension, int x, int y, int z) implements CustomPacketPayload {
        public static final Type<Spot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Heralds.ID, "spot"));
        static final StreamCodec<RegistryFriendlyByteBuf, Spot> CODEC = StreamCodec.of((b, n) -> {
            b.writeVarInt(n.id); ComponentSerialization.TRUSTED_STREAM_CODEC.encode(b, n.name); b.writeByte(n.rank.ordinal()); b.writeResourceLocation(n.dimension); b.writeInt(n.x); b.writeInt(n.y); b.writeInt(n.z);
        }, b -> new Spot(b.readVarInt(), ComponentSerialization.TRUSTED_STREAM_CODEC.decode(b), Rank.ALL[b.readByte()], b.readResourceLocation(), b.readInt(), b.readInt(), b.readInt()));
        @Override public Type<Spot> type() { return TYPE; }
    }

    /** That one is dead, or went away. */
    public record Gone(int id) implements CustomPacketPayload {
        public static final Type<Gone> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Heralds.ID, "gone"));
        static final StreamCodec<ByteBuf, Gone> CODEC = ByteBufCodecs.VAR_INT.map(Gone::new, Gone::id);
        @Override public Type<Gone> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("1").optional();
        r.playToClient(Notice.TYPE, Notice.CODEC, (n, c) -> { if (FMLEnvironment.dist.isClient()) dev.convergence.heralds.client.Banner.add(n); });
        r.playToClient(Spot.TYPE, Spot.CODEC, (n, c) -> { if (FMLEnvironment.dist.isClient()) dev.convergence.heralds.client.Spots.set(n); });
        r.playToClient(Gone.TYPE, Gone.CODEC, (n, c) -> { if (FMLEnvironment.dist.isClient()) dev.convergence.heralds.client.Spots.gone(n.id); });
        r.playToClient(Mark.TYPE, Mark.CODEC, (m, c) -> { if (FMLEnvironment.dist.isClient()) dev.convergence.heralds.client.Marks.set(m.id, Rank.ALL[m.rank]); });
    }

    private Net() {}
}
