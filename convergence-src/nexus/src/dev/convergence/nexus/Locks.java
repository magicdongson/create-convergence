package dev.convergence.nexus;

import dev.convergence.nexus.net.Net;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Locked inventory slots. The server owns the mask; the client keeps the last mask it was sent. */
public final class Locks {
    public static final int SLOTS = 36;
    public static volatile long clientMask;

    private Locks() {}

    public static long mask(Player p) {
        if (!ServerConfig.on(ServerConfig.LOCKING)) return 0L;
        return p.level().isClientSide ? clientMask : p.getData(Nexus.LOCKS.get());
    }

    public static boolean locked(Player p, int inventorySlot) {
        return inventorySlot >= 0 && inventorySlot < SLOTS && (mask(p) >> inventorySlot & 1L) != 0;
    }

    public static void toggle(ServerPlayer p, int inventorySlot) {
        if (inventorySlot < 0 || inventorySlot >= SLOTS || !ServerConfig.on(ServerConfig.LOCKING)) return;
        p.setData(Nexus.LOCKS.get(), p.getData(Nexus.LOCKS.get()) ^ 1L << inventorySlot);
        sync(p);
    }

    public static void sync(ServerPlayer p) { Net.toPlayer(p, new Net.LockSync(p.getData(Nexus.LOCKS.get()))); }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p); }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) sync(p); }
}
