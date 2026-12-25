package dev.convergence.nexus.module;

import dev.convergence.nexus.NexusMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Adds another mod's real slots to the Nexus menu. The server describes them, and both sides build them from that description. */
public interface SlotModule {
    String id();

    /** Server: describe the slots that exist now. Compared every tick; a difference rebuilds the slots on both sides. */
    CompoundTag describe(ServerPlayer p);

    /** Both sides: add exactly the described slots, in the same order. */
    void addSlots(NexusMenu menu, Player p, CompoundTag desc);

    /** Server: a request from this module's own part of the screen. Everything in it must be checked. Returns true if it was handled. */
    default boolean action(ServerPlayer p, String kind, String group, CompoundTag data) { return false; }

    /** Server, before anything moves: write pending state so slots about to change hold the full truth. */
    default void flush(ServerPlayer p) {}

    /** Server: the client asks to see the menu that is open as a Nexus page. @return true if this module took it */
    default boolean adopt(ServerPlayer p) { return false; }

    /** Server, every tick and after every click: menus that live on behind a page do here what an open menu does. */
    default void changed(ServerPlayer p) {}

    /** Server: false once what this module shows is gone or too far away; the page then closes. */
    default boolean stillValid(ServerPlayer p) { return true; }

    /** Server: a stack that was shift-clicked while this module's page is open. @return what did not fit */
    default ItemStack put(ServerPlayer p, ItemStack stack) { return stack; }

    /** Server: one of this module's own slots was shift-clicked, counted from the first of its group. */
    default ItemStack quickMove(ServerPlayer p, int slot) { return ItemStack.EMPTY; }

    /** Server: the Nexus menu was closed. */
    default void closed(ServerPlayer p) {}
}
