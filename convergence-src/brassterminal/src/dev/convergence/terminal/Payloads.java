package dev.convergence.terminal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

final class Payloads {
    static final int TAKE = 0, HALF = 1, SHIFT = 2, DEPOSIT_ALL = 3, CLEAR_GRID = 4, TAKE_ONE = 5;

    /** Server → client: the full contents of the network. */
    record Sync(int containerId, List<StorageNetwork.Entry> entries) implements CustomPacketPayload {
        static final Type<Sync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "sync"));
        static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.containerId);
            buf.writeVarInt(p.entries.size());
            for (StorageNetwork.Entry e : p.entries) {
                ItemStack.STREAM_CODEC.encode(buf, e.stack());
                buf.writeVarLong(e.count());
            }
        }, buf -> {
            int id = buf.readVarInt();
            int n = buf.readVarInt();
            List<StorageNetwork.Entry> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) l.add(new StorageNetwork.Entry(ItemStack.STREAM_CODEC.decode(buf), buf.readVarLong()));
            return new Sync(id, l);
        });

        @Override
        public Type<Sync> type() {
            return TYPE;
        }
    }

    /** Client → server: a click on the storage grid or one of the buttons. */
    record Click(int containerId, ItemStack proto, int action) implements CustomPacketPayload {
        static final Type<Click> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "click"));
        static final StreamCodec<RegistryFriendlyByteBuf, Click> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Click::containerId,
                ItemStack.OPTIONAL_STREAM_CODEC, Click::proto,
                ByteBufCodecs.VAR_INT, Click::action,
                Click::new);

        @Override
        public Type<Click> type() {
            return TYPE;
        }
    }

    static void handleSync(Sync p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof TerminalMenu m && m.containerId == p.containerId) m.clientEntries(p.entries);
        });
    }

    static void handleClick(Click p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof TerminalMenu m && m.containerId == p.containerId
                    && !ctx.player().isSpectator() && m.stillValid(ctx.player())) m.handleClick(p.proto, p.action);
        });
    }
}
