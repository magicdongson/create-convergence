package dev.convergence.nexus;

import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Sorted looks into chests nearby by really clicking them, so every lid in the storage room went up. Its client now says "the next click
 * only looks". The server then opens the menu as always, with all its checks, but nobody counts as a viewer: no lid, no sound,
 * no open barrel, no redstone from a trapped chest, no angry piglins, no statistics. Closing that menu is as quiet.
 * A chest that somebody really has open stays open.
 */
public final class Quiet {
    /** Server: the block whose next click is only a look. */
    private static final Map<ServerPlayer, BlockPos> asked = new WeakHashMap<>();
    /** Server: the menu a look opened. */
    private static final Map<Player, AbstractContainerMenu> menus = new WeakHashMap<>();
    /** The player whose look is being opened, or closed, right now. Only the server thread sets it. */
    private static ServerPlayer opening, closing;
    private static final List<BlockPos> opened = new ArrayList<>();

    private Quiet() {}

    public static void ask(ServerPlayer p, BlockPos pos) { asked.put(p, pos.immutable()); }

    public static void useStart(ServerPlayer p, BlockPos pos) {
        BlockPos at = asked.remove(p); // for the very next click only, wherever that goes
        opening = pos.equals(at) ? p : null;
        opened.clear();
    }

    public static void useEnd(ServerPlayer p, AbstractContainerMenu before) {
        if (opening != p) return;
        opening = null;
        if (p.containerMenu == before || p.containerMenu == p.inventoryMenu) return;
        menus.put(p, p.containerMenu);
        for (BlockPos at : opened) Net.toPlayer(p, new Net.Looked(at)); // after the menu, as a lid's packet comes after it too
    }

    public static void closeStart(ServerPlayer p) { closing = looks(p) ? p : null; }

    public static void closeEnd(ServerPlayer p) {
        if (closing != p) return;
        closing = null;
        menus.remove(p);
    }

    /** Is what this player has open only a look? */
    public static boolean looks(Player p) {
        AbstractContainerMenu m = menus.get(p);
        return m != null && m == p.containerMenu;
    }

    public static boolean opens(Player p) { return opening != null && opening == p; }

    public static boolean closes(Player p) { return closing != null && closing == p; }

    /** For containers that make their noise without the game's counter. An earlier menu that closes within the click was a real one. */
    public static boolean mute() { return closing != null || opening != null && opening.containerMenu == opening.inventoryMenu; }

    /** Sorted takes the lid as proof that its click arrived, so it alone hears of it. */
    public static void proof(BlockPos pos) { opened.add(pos.immutable()); }
}
