package dev.convergence.combine;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Net {
    /** The player swung at the air. Only the client knows that; the server decides what comes of it. */
    public record Swing() implements CustomPacketPayload {
        public static final Type<Swing> TYPE = new Type<>(Combine.id("swing"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Swing> CODEC = StreamCodec.unit(new Swing());
        @Override public Type<Swing> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("1");
        r.playToServer(Swing.TYPE, Swing.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Hits.air(p); });
        r.playToClient(Fx.TYPE, Fx.CODEC, (m, c) -> Fx.show.accept(m));
    }

    private Net() {}
}
