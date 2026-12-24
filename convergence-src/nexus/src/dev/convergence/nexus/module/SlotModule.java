package dev.convergence.nexus.module;

import dev.convergence.nexus.NexusMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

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

    /** Server: the Nexus menu was closed. */
    default void closed(ServerPlayer p) {}
}
