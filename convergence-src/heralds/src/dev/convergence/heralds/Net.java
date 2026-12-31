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

    static void register(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("1").optional();
        r.playToClient(Notice.TYPE, Notice.CODEC, (n, c) -> { if (FMLEnvironment.dist.isClient()) dev.convergence.heralds.client.Banner.add(n); });
        r.playToClient(Mark.TYPE, Mark.CODEC, (m, c) -> { if (FMLEnvironment.dist.isClient()) dev.convergence.heralds.client.Marks.set(m.id, Rank.ALL[m.rank]); });
    }

    private Net() {}
}
