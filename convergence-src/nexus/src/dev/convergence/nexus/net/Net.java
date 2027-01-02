package dev.convergence.nexus.net;

import dev.convergence.nexus.Locks;
import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.NexusMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Packets. The registrar is optional, so a client with Nexus can still join a server without it. */
public final class Net {
    private Net() {}

    /** Client asks for the Nexus menu. */
    public record Open() implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(Nexus.rl("open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.unit(new Open());
        @Override public Type<Open> type() { return TYPE; }
    }

    /** Client asks for the animal inventory or the storage that is open on the server as a page of Nexus. */
    public record Mount() implements CustomPacketPayload {
        public static final Type<Mount> TYPE = new Type<>(Nexus.rl("mount"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Mount> CODEC = StreamCodec.unit(new Mount());
        @Override public Type<Mount> type() { return TYPE; }
    }

    /** The server cannot show the menu that is open as a page: the client opens the screen it held back. */
    public record Refused(int menuId) implements CustomPacketPayload {
        public static final Type<Refused> TYPE = new Type<>(Nexus.rl("refused"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Refused> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Refused::menuId, Refused::new);
        @Override public Type<Refused> type() { return TYPE; }
    }

    /** A button in the open Nexus menu. The server checks the menu id, the group names and its own rules again. */
    public record Action(int menuId, String kind, String group, int arg) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(Nexus.rl("action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Action::menuId, ByteBufCodecs.stringUtf8(32), Action::kind,
                ByteBufCodecs.stringUtf8(64), Action::group, ByteBufCodecs.VAR_INT, Action::arg, Action::new);
        @Override public Type<Action> type() { return TYPE; }
    }

    /** A request to a slot module that needs more than a number: a backpack's name or an augment. */
    public record Data(int menuId, String kind, String group, CompoundTag data) implements CustomPacketPayload {
        public static final Type<Data> TYPE = new Type<>(Nexus.rl("data"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Data> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Data::menuId, ByteBufCodecs.stringUtf8(32), Data::kind,
                ByteBufCodecs.stringUtf8(64), Data::group, ByteBufCodecs.COMPOUND_TAG, Data::data, Data::new);
        @Override public Type<Data> type() { return TYPE; }
    }

    /** The slots provided by integrations changed (a backpack was equipped, a curio added slots...). */
    public record Layout(int menuId, CompoundTag layout) implements CustomPacketPayload {
        public static final Type<Layout> TYPE = new Type<>(Nexus.rl("layout"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Layout> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Layout::menuId, ByteBufCodecs.TRUSTED_COMPOUND_TAG, Layout::layout, Layout::new);
        @Override public Type<Layout> type() { return TYPE; }
    }

    /** How far the station is whose page is open: the numbers its own menu keeps. */
    public record Station(int menuId, int[] data) implements CustomPacketPayload {
        public static final Type<Station> TYPE = new Type<>(Nexus.rl("station"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Station> CODEC = StreamCodec.ofMember((a, b) -> { b.writeVarInt(a.menuId); b.writeVarIntArray(a.data); }, b -> new Station(b.readVarInt(), b.readVarIntArray(16)));
        @Override public Type<Station> type() { return TYPE; }
    }

    public record LockSync(long mask) implements CustomPacketPayload {
        public static final Type<LockSync> TYPE = new Type<>(Nexus.rl("locks"));
        public static final StreamCodec<RegistryFriendlyByteBuf, LockSync> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_LONG, LockSync::mask, LockSync::new);
        @Override public Type<LockSync> type() { return TYPE; }
    }

    /** How far the player is with the backpack looks that are still locked: id -> {text, done}. */
    public record Looks(int menuId, CompoundTag progress) implements CustomPacketPayload {
        public static final Type<Looks> TYPE = new Type<>(Nexus.rl("looks"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Looks> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Looks::menuId, ByteBufCodecs.TRUSTED_COMPOUND_TAG, Looks::progress, Looks::new);
        @Override public Type<Looks> type() { return TYPE; }
    }

    /** Lie down or get up. To the server: the player asks. To the client: the server made the player get up. */
    public record Prone(boolean on) implements CustomPacketPayload {
        public static final Type<Prone> TYPE = new Type<>(Nexus.rl("prone"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Prone> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Prone::on, Prone::new);
        @Override public Type<Prone> type() { return TYPE; }
    }

    /** Which tool slot is in the hand, -1 for the hotbar. To the server: the player chose. To the client: what the server has. */
    public record Belt(int slot) implements CustomPacketPayload {
        public static final Type<Belt> TYPE = new Type<>(Nexus.rl("belt"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Belt> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Belt::slot, Belt::new);
        @Override public Type<Belt> type() { return TYPE; }
    }

    /** "Clear Items" on the inventory or a crafting table, outside Nexus. */
    public record ClearGrid(int menuId) implements CustomPacketPayload {
        public static final Type<ClearGrid> TYPE = new Type<>(Nexus.rl("clear_grid"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ClearGrid> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ClearGrid::menuId, ClearGrid::new);
        @Override public Type<ClearGrid> type() { return TYPE; }
    }

    /** The recipe button: this one of the recipes that fit is meant. The server checks that it fits, see {@link dev.convergence.nexus.RecipeChoice}. */
    public record Choose(int menuId, net.minecraft.resources.ResourceLocation recipe) implements CustomPacketPayload {
        public static final Type<Choose> TYPE = new Type<>(Nexus.rl("choose"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Choose> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Choose::menuId, net.minecraft.resources.ResourceLocation.STREAM_CODEC, Choose::recipe, Choose::new);
        @Override public Type<Choose> type() { return TYPE; }
    }

    /** Sorting in one step. moves: from, to, count; or, when quick, the slots to shift-click. */
    public record Arrange(int request, int menuId, int slots, boolean quick, int[] moves) implements CustomPacketPayload {
        public static final Type<Arrange> TYPE = new Type<>(Nexus.rl("arrange"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Arrange> CODEC = StreamCodec.ofMember((a, b) -> {
            b.writeVarInt(a.request); b.writeVarInt(a.menuId); b.writeVarInt(a.slots); b.writeBoolean(a.quick); b.writeVarIntArray(a.moves);
        }, b -> new Arrange(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readVarIntArray(3 * 2048)));
        @Override public Type<Arrange> type() { return TYPE; }
    }

    /** To the server: the next click on this block is Sorted reading the container, see {@link dev.convergence.nexus.Quiet}. */
    public record Look(BlockPos pos) implements CustomPacketPayload {
        public static final Type<Look> TYPE = new Type<>(Nexus.rl("look"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Look> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Look::pos, Look::new);
        @Override public Type<Look> type() { return TYPE; }
    }

    /** To the client: that click opened this container, though its lid stayed shut. */
    public record Looked(BlockPos pos) implements CustomPacketPayload {
        public static final Type<Looked> TYPE = new Type<>(Nexus.rl("looked"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Looked> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Looked::pos, Looked::new);
        @Override public Type<Looked> type() { return TYPE; }
    }

    public record Arranged(int request, int result) implements CustomPacketPayload {
        public static final Type<Arranged> TYPE = new Type<>(Nexus.rl("arranged"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Arranged> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Arranged::request, ByteBufCodecs.VAR_INT, Arranged::result, Arranged::new);
        @Override public Type<Arranged> type() { return TYPE; }
    }

    public static void register(RegisterPayloadHandlersEvent e) {
        PayloadRegistrar r = e.registrar("1").optional();
        r.playToServer(Open.TYPE, Open.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) NexusMenu.open(p); });
        r.playToServer(Mount.TYPE, Mount.CODEC, (m, c) -> { 
            if (!(c.player() instanceof ServerPlayer p)) return;
            for (var s : dev.convergence.nexus.module.Modules.active()) if (s.adopt(p)) return;
            if (!(p.containerMenu instanceof NexusMenu) && p.containerMenu != p.inventoryMenu) toPlayer(p, new Refused(p.containerMenu.containerId));
        });
        r.playToClient(Refused.TYPE, Refused.CODEC, (m, c) -> dev.convergence.nexus.client.NexusClient.showHeld(m.menuId()));
        r.playToServer(Action.TYPE, Action.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p && p.containerMenu instanceof NexusMenu menu && menu.containerId == m.menuId())
                menu.action(p, m.kind(), m.group(), m.arg());
        });
        r.playToServer(Data.TYPE, Data.CODEC, (m, c) -> {
            if (c.player() instanceof ServerPlayer p && p.containerMenu instanceof NexusMenu menu && menu.containerId == m.menuId())
                menu.moduleAction(p, m.kind(), m.group(), m.data());
        });
        r.playToClient(Layout.TYPE, Layout.CODEC, (m, c) -> {
            if (c.player().containerMenu instanceof NexusMenu menu && menu.containerId == m.menuId()) menu.applyLayout(m.layout());
        });
        r.playToClient(Station.TYPE, Station.CODEC, (m, c) -> {
            if (c.player().containerMenu instanceof NexusMenu menu && menu.containerId == m.menuId()) menu.stationData = m.data();
        });
        r.playToClient(Looks.TYPE, Looks.CODEC, (m, c) -> {
            if (c.player().containerMenu instanceof NexusMenu menu && menu.containerId == m.menuId()) menu.looks = m.progress();
        });
        r.playBidirectional(Prone.TYPE, Prone.CODEC, (m, c) -> {
            dev.convergence.nexus.Prone.set(c.player(), m.on());
            if (c.player() instanceof ServerPlayer p && dev.convergence.nexus.Prone.is(p) != m.on()) toPlayer(p, new Prone(!m.on()));
        });
        r.playBidirectional(Belt.TYPE, Belt.CODEC, (m, c) -> {
            if (!(c.player() instanceof ServerPlayer p)) dev.convergence.nexus.client.BeltClient.told(c.player(), m.slot());
            else if (!p.isSpectator()) dev.convergence.nexus.Belt.put(p, m.slot());
        });
        r.playToServer(ClearGrid.TYPE, ClearGrid.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) dev.convergence.nexus.GridClear.clear(p, m.menuId()); });
        r.playToServer(Choose.TYPE, Choose.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) dev.convergence.nexus.RecipeChoice.choose(p, m.menuId(), m.recipe()); });
        r.playToServer(Look.TYPE, Look.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) dev.convergence.nexus.Quiet.ask(p, m.pos()); });
        r.playToClient(Looked.TYPE, Looked.CODEC, (m, c) -> dev.convergence.nexus.client.NexusClient.looked(m.pos()));
        r.playToServer(Arrange.TYPE, Arrange.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) dev.convergence.nexus.Arrange.answer(p, m); });
        r.playToClient(Arranged.TYPE, Arranged.CODEC, (m, c) -> dev.convergence.nexus.client.NexusClient.arranged(m.request(), m.result()));
        r.playToClient(LockSync.TYPE, LockSync.CODEC, (m, c) -> Locks.clientMask = m.mask());
    }

    public static void toPlayer(ServerPlayer p, CustomPacketPayload m) {
        if (p.connection != null && p.connection.hasChannel(m)) PacketDistributor.sendToPlayer(p, m);
    }
}
