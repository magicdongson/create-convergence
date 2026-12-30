package dev.convergence.bossbags;

import dev.convergence.bossbags.Ledger.Bag;
import dev.convergence.bossbags.Ledger.State;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Brings bags to their owners. */
final class Delivery {
    private static final Map<UUID, Long> TOLD = new HashMap<>();

    private Delivery() {}

    /** A new bag: at the boss's feet for who is near and alive, otherwise it waits. */
    static void place(Bag b, LivingEntity boss, boolean several) {
        ServerLevel level = (ServerLevel) boss.level();
        Ledger ledger = Ledger.of(level.getServer());
        if (b.state != State.WAITING) return;  // more loot for a bag that already lies there
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(b.owner);
        double near = Config.NEAR.get();
        if (p == null || !p.isAlive() || p.level() != level || p.distanceToSqr(boss) > near * near) return;  // the next round brings it
        Vec3 at = ground(level, boss);
        if (at == null) at = p.position().add(0, 0.5, 0);
        ItemEntity e = new ItemEntity(level, at.x, at.y, at.z, b.item());
        BagItem.guard(e, b);
        e.setPickUpDelay(20);
        double a = level.random.nextDouble() * Math.PI * 2, far = several ? 0.18 : 0.03;
        e.setDeltaMovement(Math.cos(a) * far, 0.25, Math.sin(a) * far);
        if (several) { e.setCustomName(Component.translatable("item.bossbags.boss_bag.lying", b.ownerName)); e.setCustomNameVisible(true); }
        if (!level.addFreshEntity(e)) return;
        ledger.state(b, State.GROUND, level.getGameTime());
        BagItem.say(p, "dropped", b.name);
    }

    /** Where the bag can be reached: on a floor below the boss that is not lava. Null over a void or a lava lake. */
    private static Vec3 ground(ServerLevel level, LivingEntity boss) {
        BlockPos.MutableBlockPos q = boss.blockPosition().mutable();
        for (int i = 0; i < 24 && q.getY() > level.getMinBuildHeight(); i++, q.move(0, -1, 0)) {
            if (level.getFluidState(q).is(FluidTags.LAVA)) return null;
            if (!level.getBlockState(q.below()).getCollisionShape(level, q.below()).isEmpty()) return level.getFluidState(q.below()).is(FluidTags.LAVA) ? null : new Vec3(boss.getX(), Math.max(q.getY() + 0.2, Math.min(boss.getY() + 0.5, q.getY() + 1.5)), boss.getZ());
        }
        return null;
    }

    /** Hands over what waits for this player, as far as there is room. */
    static void deliver(ServerPlayer p, boolean tell) {
        if (!p.isAlive() || p.hasDisconnected()) return;
        Ledger ledger = Ledger.of(p.server);
        int left = 0;
        Component first = null;
        for (Bag b : ledger.of(p.getUUID())) {
            if (b.state != State.WAITING) continue;
            if (p.getInventory().getFreeSlot() < 0 || !p.getInventory().add(b.item())) { left++; continue; }
            ledger.state(b, State.HELD, p.level().getGameTime());
            if (first == null) first = b.name;
        }
        if (!tell) return;
        if (first != null) p.sendSystemMessage(Component.translatable("message.bossbags.came", first));
        long now = p.server.getTickCount();
        if (left > 0 && now - TOLD.getOrDefault(p.getUUID(), -9999L) > 1200) { TOLD.put(p.getUUID(), now); p.sendSystemMessage(Component.translatable("message.bossbags.waiting", left)); }
    }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % 40 != 0) return;
        Ledger ledger = Ledger.of(server);
        if (ledger.isEmpty()) return;
        long now = server.overworld().getGameTime();
        for (Bag b : ledger.all()) if (b.state == State.GROUND && now - b.since > Config.GROUND_SECONDS.get() * 20L && server.getPlayerList().getPlayer(b.owner) != null) ledger.recall(b);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) deliver(p, true);
    }

    /** Whatever still lies around goes home at the next login. */
    @SubscribeEvent
    static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        TOLD.remove(p.getUUID());
        Ledger ledger = Ledger.of(p.server);
        for (Bag b : ledger.of(p.getUUID())) if (b.state == State.GROUND) ledger.recall(b);
    }

    /** Bags do not go into a grave: they wait until the player is back. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void death(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Ledger ledger = Ledger.of(p.server);
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (home(ledger, p.getInventory().getItem(i))) p.getInventory().setItem(i, ItemStack.EMPTY);
        if (home(ledger, p.containerMenu.getCarried())) p.containerMenu.setCarried(ItemStack.EMPTY);
    }

    private static boolean home(Ledger ledger, ItemStack s) {
        if (!s.has(BossBags.CLAIM.get())) return false;
        if (ledger.find(s) instanceof Bag b) ledger.recall(b);
        return true;
    }

    @SubscribeEvent
    static void toss(ItemTossEvent e) {
        if (e.getEntity().getItem().has(BossBags.CLAIM.get()) && e.getPlayer() instanceof ServerPlayer p && Ledger.of(p.server).find(e.getEntity().getItem()) instanceof Bag b) {
            BagItem.guard(e.getEntity(), b);
            Ledger.of(p.server).state(b, State.GROUND, p.level().getGameTime());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void pickup(ItemEntityPickupEvent.Pre e) {
        var c = e.getItemEntity().getItem().get(BossBags.CLAIM.get());
        if (c != null && !c.owner().equals(e.getPlayer().getUUID())) e.setCanPickup(TriState.FALSE);
    }

    @SubscribeEvent
    static void picked(ItemEntityPickupEvent.Post e) {
        if (e.getOriginalStack().has(BossBags.CLAIM.get()) && e.getPlayer() instanceof ServerPlayer p && Ledger.of(p.server).find(e.getOriginalStack()) instanceof Bag b) Ledger.of(p.server).state(b, State.HELD, p.level().getGameTime());
    }

    /** The bags are written together with the player, so that a crash later cannot give back a bag whose loot the player already has. */
    @SubscribeEvent
    static void saved(PlayerEvent.SaveToFile e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Ledger ledger = Ledger.of(p.server);
        if (ledger.isDirty()) {
            File folder = p.server.getWorldPath(LevelResource.ROOT).resolve("data").toFile();
            folder.mkdirs();
            ledger.save(new File(folder, BossBags.ID + ".dat"), p.server.registryAccess());
        }
    }
}
