package dev.convergence.nexus.module;

import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.NexusMenu;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The inventory of a horse, llama, elephant or other animal. The animal's own menu is made as always; the server keeps it and
 * shows its slots in Nexus, so what fits where, and whether the animal is still near, stays that mod's decision.
 */
public final class MountModule implements SlotModule {
    /** Menus that hold nothing but an animal's slots. Named, so nothing of a missing mod is loaded; subclasses count too. */
    private static final Set<String> MENUS = Set.of(
            "net.minecraft.world.inventory.HorseInventoryMenu",
            "net.wanmine.wab.entity.inventory.SoarerInventoryMenu",
            "net.wanmine.wab.entity.inventory.WalkerInventoryMenu",
            "com.crispytwig.naturalist.world.inventory.ElephantInventoryMenu",
            "com.eternal_creations.archies_dino_mod.common.menu.DinoMenu",
            "com.github.L_Ender.cataclysm.inventory.MinistrostiyMenu");
    /** Tried first when looking for a picture of what an empty slot takes. */
    private static final List<Item> COMMON = List.of(Items.SADDLE, Items.DIAMOND_HORSE_ARMOR, Items.WHITE_CARPET, Items.WHITE_BANNER, Items.CHEST);
    private static final Map<String, Item> HINTS = new HashMap<>();

    private static final class Held {
        final AbstractContainerMenu menu;
        final Entity entity;
        List<Integer> active = List.of();
        CompoundTag tag = new CompoundTag();
        Held(AbstractContainerMenu menu, Entity entity) { this.menu = menu; this.entity = entity; }
    }

    private static final Map<UUID, Held> HELD = new HashMap<>();

    @Override public String id() { return "mounts"; }

    /** These open more from inside their own screen: the Coralosaur's places are chests, each with its own contents. */
    private static final Set<String> NOT = Set.of("com.eternal_creations.archies_dino_mod.common.menu.CoralosaurMenu");

    public static boolean takes(AbstractContainerMenu m) {
        if (m != null && NOT.contains(m.getClass().getName())) return false;
        for (Class<?> c = m == null ? null : m.getClass(); c != null; c = c.getSuperclass()) if (MENUS.contains(c.getName())) return true;
        return false;
    }

    /** Server: the client asks to see the animal inventory it was just sent as a Nexus page. */
    @Override public boolean adopt(ServerPlayer p) {
        AbstractContainerMenu m = p.containerMenu;
        if (!takes(m)) return false;
        Entity e = entityOf(m, p);
        if (e == null || !m.stillValid(p) || !m.getCarried().isEmpty()) return false;
        HELD.put(p.getUUID(), new Held(m, e));
        p.containerMenu = p.inventoryMenu; // the animal's menu is not closed: it lives on behind the page
        NexusMenu.open(p);
        if (!(p.containerMenu instanceof NexusMenu)) release(p);
        return true;
    }

    /** Most menus keep their animal in a field; for the others it is the one being ridden, or the one looked at. */
    private static Entity entityOf(AbstractContainerMenu m, ServerPlayer p) {
        for (Class<?> c = m.getClass(); c != null && c != AbstractContainerMenu.class; c = c.getSuperclass())
            for (Field f : c.getDeclaredFields()) {
                if (f.getType().isPrimitive() || java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    if (f.get(m) instanceof Entity e && !(e instanceof Player)) return e;
                } catch (ReflectiveOperationException | RuntimeException x) { /* try the next one */ }
            }
        if (p.getVehicle() != null) return p.getVehicle();
        Entity best = null;
        double at = 0.5;
        for (Entity e : p.level().getEntities(p, p.getBoundingBox().inflate(10), HasCustomInventoryScreen.class::isInstance)) {
            double dot = e.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize().dot(p.getLookAngle());
            if (dot > at) { at = dot; best = e; }
        }
        return best;
    }

    private static void release(ServerPlayer p) {
        Held h = HELD.remove(p.getUUID());
        if (h == null) return;
        h.menu.removed(p);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Close(p, h.menu));
    }

    @Override public void closed(ServerPlayer p) { release(p); }

    /** Opens the animal's own screen again. */
    @Override
    public boolean action(ServerPlayer p, String kind, String group, CompoundTag data) {
        Held h = HELD.get(p.getUUID());
        if (!kind.equals("mount_original") || !group.equals(NexusMenu.G_MOUNT) || h == null) return false;
        if (h.entity.isRemoved() || !h.menu.stillValid(p)) return true;
        Entity e = h.entity;
        if (e instanceof HasCustomInventoryScreen s) { s.openCustomInventoryScreen(p); return true; }
        for (Class<?> c = e.getClass(); c != Entity.class; c = c.getSuperclass())
            for (Method m : c.getDeclaredMethods()) {
                if (!m.getName().startsWith("openCustomInventory") || m.getParameterCount() != 1 || !m.getParameterTypes()[0].isInstance(p)) continue;
                try {
                    m.setAccessible(true);
                    m.invoke(e, p);
                    return true;
                } catch (IllegalAccessException | InvocationTargetException | RuntimeException x) {
                    Nexus.LOG.warn("Nexus: cannot open the screen of {}: {}", e.getType(), x.toString());
                }
            }
        return true;
    }

    // ---- slots ----

    @Override
    public CompoundTag describe(ServerPlayer p) {
        Held h = HELD.get(p.getUUID());
        if (h == null || h.entity.isRemoved() || !h.menu.stillValid(p)) return new CompoundTag();
        List<Integer> active = new ArrayList<>();
        for (int i = 0; i < h.menu.slots.size(); i++) {
            Slot s = h.menu.slots.get(i);
            if (!(s.container instanceof Inventory) && s.isActive()) active.add(i);
        }
        if (h.tag.isEmpty() || !active.equals(h.active)) {
            h.active = active;
            h.tag = new CompoundTag();
            h.tag.putInt("entity", h.entity.getId());
            ListTag gear = new ListTag(), bag = new ListTag();
            for (int i : active) {
                Slot s = h.menu.slots.get(i);
                CompoundTag t = new CompoundTag();
                t.putInt("i", i);
                t.putInt("max", s.getMaxStackSize());
                boolean storage = s.getMaxStackSize() > 1 && s.mayPlace(new ItemStack(Items.DIRT));
                if (!storage) {
                    Item hint = dev.convergence.nexus.compat.HorseCompat.banner(h.entity, s.container) ? Items.WHITE_BANNER : hint(h.menu, i, s);
                    if (hint != null) t.putString("hint", BuiltInRegistries.ITEM.getKey(hint).toString());
                }
                (storage ? bag : gear).add(t);
            }
            h.tag.put("gear", gear);
            h.tag.put("bag", bag);
        }
        return h.tag;
    }

    /** Something this slot takes. Found once for each slot of each kind of menu. */
    private static Item hint(AbstractContainerMenu menu, int i, Slot s) {
        String key = menu.getClass().getName() + '/' + i + '/' + s.getClass().getName();
        Item known = HINTS.get(key);
        if (known != null && s.mayPlace(new ItemStack(known))) return known;
        try {
            for (Item it : COMMON) if (s.mayPlace(new ItemStack(it))) { HINTS.put(key, it); return it; }
            for (Item it : BuiltInRegistries.ITEM) if (it != Items.AIR && s.mayPlace(new ItemStack(it))) { HINTS.put(key, it); return it; }
        } catch (RuntimeException e) {
            Nexus.LOG.debug("Nexus: no hint for {}: {}", key, e.toString());
        }
        return null;
    }

    @Override
    public void addSlots(NexusMenu menu, Player p, CompoundTag desc) {
        if (!desc.contains("entity")) return;
        Held h = p instanceof ServerPlayer ? HELD.get(p.getUUID()) : null;
        List<Slot> l = new ArrayList<>();
        ListTag gear = desc.getList("gear", Tag.TAG_COMPOUND);
        for (ListTag list : List.of(gear, desc.getList("bag", Tag.TAG_COMPOUND)))
            for (Tag t : list) l.add(h != null ? new Real(h.menu.slots.get(((CompoundTag) t).getInt("i"))) : new Shown((CompoundTag) t));
        menu.mount = desc.getInt("entity");
        menu.mountGear = gear.size();
        menu.addGroup(NexusMenu.G_MOUNT, l);
    }

    /** Client: a picture of the slot. The server puts things right if something does not fit. */
    public static final class Shown extends Slot {
        private final int max;
        public final ItemStack hint;
        Shown(CompoundTag t) {
            super(new SimpleContainer(1), 0, 0, 0);
            max = t.getInt("max");
            ResourceLocation id = t.contains("hint") ? ResourceLocation.tryParse(t.getString("hint")) : null;
            hint = id == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(id));
        }
        @Override public int getMaxStackSize() { return max; }
    }

    /** Server: hands everything on to the slot of the animal's own menu. */
    static final class Real extends Slot {
        private final Slot of;
        Real(Slot of) { super(of.container, of.getContainerSlot(), 0, 0); this.of = of; }
        @Override public ItemStack getItem() { return of.getItem(); }
        @Override public boolean hasItem() { return of.hasItem(); }
        @Override public void set(ItemStack s) { of.set(s); }
        @Override public void setByPlayer(ItemStack now, ItemStack old) { of.setByPlayer(now, old); }
        @Override public void setChanged() { of.setChanged(); }
        @Override public ItemStack remove(int n) { return of.remove(n); }
        @Override public void onTake(Player p, ItemStack s) { of.onTake(p, s); }
        @Override public void onQuickCraft(ItemStack now, ItemStack old) { of.onQuickCraft(now, old); }
        @Override public boolean mayPlace(ItemStack s) { return of.isActive() && of.mayPlace(s); }
        @Override public boolean mayPickup(Player p) { return of.isActive() && of.mayPickup(p); }
        @Override public int getMaxStackSize() { return of.getMaxStackSize(); }
        @Override public int getMaxStackSize(ItemStack s) { return of.getMaxStackSize(s); }
        @Override public boolean isActive() { return of.isActive(); }
    }
}
