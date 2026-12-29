package dev.convergence.zebras;

import icy.betterhorses.net.HorseTracker;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.inventory.GearSlot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Every zebra of Naturalist, wild, tamed or from its spawn egg, becomes one of the breed a tick after it appears. Its biomes and numbers stay Naturalist's. */
final class Convert {
    private static final ResourceLocation OLD = ResourceLocation.parse("naturalist:zebra");
    private static final List<AbstractChestedHorse> waiting = new ArrayList<>();

    static void register(IEventBus bus) {
        bus.addListener((EntityJoinLevelEvent e) -> {
            if (e.getLevel() instanceof ServerLevel && e.getEntity() instanceof AbstractChestedHorse h && old(h.getType())) synchronized (waiting) { waiting.add(h); }
        });
        bus.addListener((LevelTickEvent.Post e) -> { if (e.getLevel() instanceof ServerLevel l) tick(l); });
        bus.addListener((ServerStoppedEvent e) -> { synchronized (waiting) { waiting.clear(); } });
    }

    private static boolean old(EntityType<?> t) { return BuiltInRegistries.ENTITY_TYPE.getKey(t).equals(OLD); }

    private static void tick(ServerLevel level) {
        List<AbstractChestedHorse> now = new ArrayList<>();
        synchronized (waiting) {
            if (waiting.isEmpty()) return;
            waiting.removeIf(h -> {
                if (h.isRemoved()) return true;  // unloaded again: it comes back through the same door
                if (h.level() != level || !level.isPositionEntityTicking(h.blockPosition())) return false;
                now.add(h);
                return true;
            });
        }
        for (var h : now) try { swap(level, h); } catch (RuntimeException x) { Zebras.LOG.error("The zebra {} at {} stays as it is", h.getUUID(), h.blockPosition(), x); }
    }

    private static void swap(ServerLevel level, AbstractChestedHorse was) {
        ZebraHorse z = Zebras.ZEBRA.get().create(level);
        if (z == null) return;
        CompoundTag tag = was.saveWithoutId(new CompoundTag());
        ListTag chest = was.hasChest() ? tag.getList("Items", Tag.TAG_COMPOUND) : new ListTag();
        tag.remove("Items"); tag.remove("Variant"); tag.remove("Passengers");
        z.load(tag);
        z.bhConvertFrom(was);  // its own strength within the limits of the breed, and a coat
        z.setHealth(Math.min(was.getHealth(), z.getMaxHealth()));
        var data = (IHorseData) (Object) z;
        if (was.isTamed() && was.getOwnerUUID() != null && !data.bh_isOwned()) data.bh_setOwner(was.getOwnerUUID());
        List<Entity> riders = List.copyOf(was.getPassengers());
        was.ejectPassengers();
        if (was.isLeashed()) { var holder = was.getLeashHolder(); was.dropLeash(true, false); z.setLeashedTo(holder, true); }
        was.remove(Entity.RemovalReason.DISCARDED);  // first, as both have the same id
        if (!level.addFreshEntity(z)) { Zebras.LOG.error("The zebra {} at {} could not be placed", z.getUUID(), z.blockPosition()); return; }
        if (was.hasChest()) fill(level, z, data, chest);
        for (Entity r : riders) r.startRiding(z, true);
        if (data.bh_isOwned()) HorseTracker.register(z);
    }

    /** The chest moves to the breed's chest place; what does not fit falls to the ground. */
    private static void fill(ServerLevel level, ZebraHorse z, IHorseData data, ListTag chest) {
        var gear = data.bh_getGearContainer();
        if (gear.getItem(GearSlot.CHEST.ordinal()).isEmpty()) gear.setItem(GearSlot.CHEST.ordinal(), new ItemStack(Items.CHEST));
        var to = data.bh_getChestContainer();
        int room = Math.min(to.getContainerSize(), data.bh_getChestRows() * 9), at = 0;
        for (int i = 0; i < chest.size(); i++) {
            ItemStack s = ItemStack.parseOptional(level.registryAccess(), chest.getCompound(i));
            if (s.isEmpty()) continue;
            while (at < room && !to.getItem(at).isEmpty()) at++;
            if (at < room) to.setItem(at++, s); else z.spawnAtLocation(s);
        }
        to.setChanged();
    }
}
