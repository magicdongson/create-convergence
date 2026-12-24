package dev.convergence.supergear;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The one packet: a player gives a worn piece new colors. */
public final class Net {
    private record Paint(EquipmentSlot slot, GearColors colors) implements CustomPacketPayload {
        static final Type<Paint> TYPE = new Type<>(SuperGear.id("paint"));
        // the colors are cut to 0xRRGGBB when they are read
        static final StreamCodec<ByteBuf, Paint> CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(i -> EquipmentSlot.values()[Math.floorMod(i, EquipmentSlot.values().length)], EquipmentSlot::ordinal), Paint::slot,
                GearColors.STREAM, Paint::colors, Paint::new);
        @Override public Type<Paint> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Paint.TYPE, Paint.CODEC, Net::paint); }

    /** Client: asks the server to color the piece worn in this slot. */
    public static void color(EquipmentSlot slot, GearColors colors) { PacketDistributor.sendToServer(new Paint(slot, colors)); }

    private static void paint(Paint p, IPayloadContext ctx) {
        ItemStack worn = ctx.player().getItemBySlot(p.slot);
        if (!(worn.getItem() instanceof ConvergenceArmor a) || a.getEquipmentSlot() != p.slot) return;
        if (p.colors.equals(GearColors.DEFAULT)) worn.remove(SuperGear.COLORS.get());
        else worn.set(SuperGear.COLORS.get(), p.colors);
    }
}
