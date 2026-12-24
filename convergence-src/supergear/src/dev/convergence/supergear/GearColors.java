package dev.convergence.supergear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The colors of one armor piece, 0xRRGGBB: its plates, its trim and the light that glows in it. */
public record GearColors(int plate, int trim, int glow) {
    public static final GearColors DEFAULT = new GearColors(0x2B2438, 0xD9A441, 0x5FE3E0);
    private static final Codec<Integer> RGB = Codec.intRange(0, 0xFFFFFF);
    public static final Codec<GearColors> CODEC = RecordCodecBuilder.create(i -> i.group(
            RGB.fieldOf("plate").forGetter(GearColors::plate), RGB.fieldOf("trim").forGetter(GearColors::trim),
            RGB.fieldOf("glow").forGetter(GearColors::glow)).apply(i, GearColors::new));
    public static final StreamCodec<ByteBuf, GearColors> STREAM = StreamCodec.composite(ByteBufCodecs.INT, GearColors::plate,
            ByteBufCodecs.INT, GearColors::trim, ByteBufCodecs.INT, GearColors::glow, (a, b, c) -> new GearColors(a & 0xFFFFFF, b & 0xFFFFFF, c & 0xFFFFFF));
}
