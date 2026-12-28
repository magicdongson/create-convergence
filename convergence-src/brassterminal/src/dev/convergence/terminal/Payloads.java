package dev.convergence.terminal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public final class Payloads {
    public static final int TAKE = 0, HALF = 1, SHIFT = 2, DEPOSIT_ALL = 3, CLEAR_GRID = 4, TAKE_ONE = 5;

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

    /** What Bulk can do. */
    public static final int STORE_MATCHING = 0, STORE_ALL = 1, RESTOCK = 2, TIDY = 3, RESYNC = 4;

    /** Client → server: move many items. A container id of -1 means the vaults around the player. {@code slots}: bit n allows inventory slot n to be stored. */
    public record Bulk(int containerId, int kind, long slots) implements CustomPacketPayload {
        public static final Type<Bulk> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "bulk"));
        static final StreamCodec<RegistryFriendlyByteBuf, Bulk> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Bulk::containerId, ByteBufCodecs.VAR_INT, Bulk::kind, ByteBufCodecs.VAR_LONG, Bulk::slots, Bulk::new);
        @Override public Type<Bulk> type() { return TYPE; }
    }

    /** Client → server: lay a recipe out in the crafting grid, from the network and the inventory. */
    public record Fill(int containerId, ResourceLocation recipe, boolean most) implements CustomPacketPayload {
        public static final Type<Fill> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "fill"));
        static final StreamCodec<RegistryFriendlyByteBuf, Fill> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Fill::containerId, ResourceLocation.STREAM_CODEC, Fill::recipe, ByteBufCodecs.BOOL, Fill::most, Fill::new);
        @Override public Type<Fill> type() { return TYPE; }
    }

    /** Server to client: what changed in the network since step {@code from}; 0 means this is everything. A count of 0: the item is gone. */
    public record Delta(int containerId, int from, int to, List<StorageNetwork.Entry> changed, Stats stats) implements CustomPacketPayload {
        public static final Type<Delta> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "delta"));
        static final StreamCodec<RegistryFriendlyByteBuf, Delta> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Delta::containerId, ByteBufCodecs.VAR_INT, Delta::from, ByteBufCodecs.VAR_INT, Delta::to,
                Contents.ENTRY.apply(ByteBufCodecs.list()), Delta::changed, Stats.CODEC, Delta::stats, Delta::new);
        @Override public Type<Delta> type() { return TYPE; }
    }

    /** Client to server: how full are the storages of the Stock Keeper I look at? And the answer. */
    public record StockAsk(int containerId) implements CustomPacketPayload {
        public static final Type<StockAsk> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "stock_ask"));
        static final StreamCodec<RegistryFriendlyByteBuf, StockAsk> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, StockAsk::containerId, StockAsk::new);
        @Override public Type<StockAsk> type() { return TYPE; }
    }
    public record StockStats(int containerId, Stats stats) implements CustomPacketPayload {
        public static final Type<StockStats> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "stock_stats"));
        static final StreamCodec<RegistryFriendlyByteBuf, StockStats> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, StockStats::containerId, Stats.CODEC, StockStats::stats, StockStats::new);
        @Override public Type<StockStats> type() { return TYPE; }
    }

    /** Client: the last answer. */
    public static StockStats stock;

    static void handleStockAsk(StockAsk p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp) || sp.containerMenu.containerId != p.containerId) return;
            Stats s = Stock.of(sp);
            if (s != null) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new StockStats(p.containerId, s));
        });
    }

    static void handleStockStats(StockStats p, IPayloadContext ctx) { ctx.enqueueWork(() -> stock = p); }

    static void handleDelta(Delta p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            TerminalMenu m = ctx.player().containerMenu instanceof TerminalMenu t ? t : TerminalMenu.shownHere;
            if (m != null && m.containerId == p.containerId) m.clientDelta(p);
        });
    }

    public record Box(net.minecraft.core.BlockPos pos, List<StorageNetwork.Entry> items) {}

    /** Server → client: which storage holds what, so an item search can point at it. */
    public record Contents(List<Box> boxes) implements CustomPacketPayload {
        public static final Type<Contents> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "contents"));
        static final StreamCodec<RegistryFriendlyByteBuf, StorageNetwork.Entry> ENTRY = StreamCodec.composite(ItemStack.STREAM_CODEC, StorageNetwork.Entry::stack, ByteBufCodecs.VAR_LONG, StorageNetwork.Entry::count, StorageNetwork.Entry::new);
        static final StreamCodec<RegistryFriendlyByteBuf, Contents> CODEC = StreamCodec.composite(
                StreamCodec.composite(net.minecraft.core.BlockPos.STREAM_CODEC, Box::pos, ENTRY.apply(ByteBufCodecs.list()), Box::items, Box::new).apply(ByteBufCodecs.list()), Contents::boxes, Contents::new);
        @Override public Type<Contents> type() { return TYPE; }
    }

    /** Client: told what the storages hold. Set by whoever wants to know. */
    public static java.util.function.Consumer<Contents> contents = c -> {};

    static void handleContents(Contents p, IPayloadContext ctx) { ctx.enqueueWork(() -> contents.accept(p)); }

    static void sendContents(ServerPlayer p, StorageNetwork n) {
        if (n != null && !n.handlers.isEmpty() && p.connection != null && p.connection.hasChannel(Contents.TYPE)) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, new Contents(n.boxes()));
    }

    /** The terminal this player has open, also while another mod shows it on a page of its own. */
    private static TerminalMenu open(IPayloadContext ctx, int id) {
        if (!(ctx.player() instanceof ServerPlayer p) || p.isSpectator()) return null;
        TerminalMenu m = p.containerMenu instanceof TerminalMenu t ? t : TerminalMenu.host.shown(p);
        return m != null && m.containerId == id && m.stillValid(p) ? m : null;
    }

    /** Each kind by itself, so that storing in haste never holds back a RESYNC: the client asks for that only once. */
    private static final List<Pace> PACE = java.util.stream.Stream.generate(() -> new Pace(10, 20)).limit(RESYNC + 1).toList();

    static void handleBulk(Bulk p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (p.kind < 0 || p.kind > RESYNC || !PACE.get(p.kind).allows(ctx.player(), ctx.player().level().getGameTime())) return;
            TerminalMenu m = open(ctx, p.containerId);
            if (m != null) { m.bulk(p.kind, p.slots); return; }
            if (p.containerId != -1 || !(ctx.player() instanceof ServerPlayer sp) || sp.isSpectator()) return;
            StorageNetwork n = StorageNetwork.nearby(sp);
            if (n.handlers.isEmpty()) return;
            int[] count = {0};
            n.moves(() -> count[0] = p.kind == RESTOCK ? n.restock(sp.getInventory()) : p.kind == STORE_ALL || p.kind == STORE_MATCHING ? n.store(sp.getInventory(), p.slots, p.kind == STORE_ALL) : 0);
            int moved = count[0];
            if (moved > 0) {
                sp.displayClientMessage(net.minecraft.network.chat.Component.translatable(p.kind == RESTOCK ? "brassterminal.nearby.taken" : "brassterminal.nearby.stored", moved), true);
                sp.containerMenu.broadcastChanges();
            }
            sendContents(sp, n);
        });
    }

    static void handleFill(Fill p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            TerminalMenu m = open(ctx, p.containerId);
            if (m != null) m.fill(p.recipe, p.most);
        });
    }

    static void handleSync(Sync p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            TerminalMenu m = ctx.player().containerMenu instanceof TerminalMenu t ? t : TerminalMenu.shownHere;
            if (m != null && m.containerId == p.containerId) m.clientEntries(p.entries);
        });
    }

    static void handleClick(Click p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            TerminalMenu m = open(ctx, p.containerId);
            if (m != null) m.handleClick(p.proto, p.action);
        });
    }
}
