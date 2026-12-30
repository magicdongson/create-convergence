package dev.convergence.weaponarts;

import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Somebody begins a move, or breaks it off ("art" is then -1). Better Combat's own message would skip the player who makes it. */
public record Show(int player, int art) implements CustomPacketPayload {
    public static final Type<Show> TYPE = new Type<>(WeaponArts.id("show"));
    static final StreamCodec<RegistryFriendlyByteBuf, Show> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Show::player, ByteBufCodecs.VAR_INT, Show::art, Show::new);
    /** Set by the client. */
    public static Consumer<Show> play = m -> {};
    @Override public Type<Show> type() { return TYPE; }
}
