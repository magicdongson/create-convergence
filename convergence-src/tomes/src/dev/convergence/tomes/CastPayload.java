package dev.convergence.tomes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

/** What a player's tome does, for everybody who sees that player. The end is where the shot stopped. */
public record CastPayload(int player, Kind kind, boolean offhand, byte what, Vec3 end) implements CustomPacketPayload {
    public static final byte OPEN = 0, SHOT = 1, CLOSE = 2, REFUSED = 3;
    public static final Type<CastPayload> TYPE = new Type<>(Tomes.id("cast"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CastPayload> CODEC = StreamCodec.of((b, c) -> {
        b.writeVarInt(c.player); b.writeEnum(c.kind); b.writeBoolean(c.offhand); b.writeByte(c.what);
        if (c.what == SHOT) b.writeVec3(c.end);
    }, b -> {
        int player = b.readVarInt(); Kind kind = b.readEnum(Kind.class); boolean off = b.readBoolean(); byte what = b.readByte();
        return new CastPayload(player, kind, off, what, what == SHOT ? b.readVec3() : Vec3.ZERO);
    });
    @Override public Type<CastPayload> type() { return TYPE; }
}
