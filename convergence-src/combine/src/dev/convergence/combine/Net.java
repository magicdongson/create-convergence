package dev.convergence.combine;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Consumer;

public final class Net {
    /** The player swung at the air. Only the client knows that; the server decides what comes of it. */
    public record Swing(boolean offhand) implements CustomPacketPayload {
        public static final Type<Swing> TYPE = new Type<>(Combine.id("swing"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Swing> CODEC = ByteBufCodecs.BOOL.<RegistryFriendlyByteBuf>cast().map(Swing::new, Swing::offhand);
        @Override public Type<Swing> type() { return TYPE; }
    }

    /** A player moves in a way of its own: the client plays this animation on them. */
    public record Pose(int player, String name) implements CustomPacketPayload {
        public static final Type<Pose> TYPE = new Type<>(Combine.id("pose"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pose> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pose::player, ByteBufCodecs.STRING_UTF8, Pose::name, Pose::new);
        /** Set by the client half of the mod. */
        public static Consumer<Pose> show = p -> {};
        @Override public Type<Pose> type() { return TYPE; }
    }
    static void pose(ServerPlayer p, String name) { PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Pose(p.getId(), name)); }

    static void register(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("1");
        r.playToServer(Swing.TYPE, Swing.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Hits.air(p, m.offhand()); });
        r.playToClient(Pose.TYPE, Pose.CODEC, (m, c) -> Pose.show.accept(m));
        r.playToClient(Fx.TYPE, Fx.CODEC, (m, c) -> Fx.show.accept(m));
    }

    private Net() {}
}
