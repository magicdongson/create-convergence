package dev.convergence.nexus.module;

import dev.convergence.nexus.NexusMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.inventory.CurioSlot;

/** Curios: one real CurioSlot per visible slot of every registered type, so Curios keeps deciding what fits where. */
public final class CuriosModule implements SlotModule {
    @Override public String id() { return "curios"; }

    private final Kept kept = new Kept();

    @Override
    public CompoundTag describe(ServerPlayer p) {
        ICuriosItemHandler inv = CuriosApi.getCuriosInventory(p).orElse(null);
        List<Object> from = new ArrayList<>();
        if (inv != null) for (Map.Entry<String, ICurioStacksHandler> e : inv.getCurios().entrySet()) {
            ICurioStacksHandler h = e.getValue();
            from.add(e.getKey());
            from.add(h); // other handlers after a reload: the slots must sit on the new ones
            from.add(h.isVisible());
            from.add(h.getStacks().getSlots());
            from.add(h.hasCosmetic() ? h.getCosmeticStacks().getSlots() : -1);
        }
        return kept.get(p, from, () -> describeNow(p));
    }

    @Override public void closed(ServerPlayer p) { kept.forget(p); }

    private static CompoundTag describeNow(ServerPlayer p) {
        ListTag types = new ListTag();
        ICuriosItemHandler inv = CuriosApi.getCuriosInventory(p).orElse(null);
        if (inv != null) {
            for (Map.Entry<String, ICurioStacksHandler> e : inv.getCurios().entrySet()) {
                ICurioStacksHandler h = e.getValue();
                if (!h.isVisible() || h.getStacks().getSlots() == 0) continue;
                CompoundTag t = new CompoundTag();
                t.putString("id", e.getKey());
                t.putInt("n", h.getStacks().getSlots());
                if (h.hasCosmetic()) t.putInt("c", h.getCosmeticStacks().getSlots());
                types.add(t);
            }
        }
        CompoundTag d = new CompoundTag();
        d.put("types", types);
        return d;
    }

    @Override
    public void addSlots(NexusMenu menu, Player p, CompoundTag desc) {
        ICuriosItemHandler inv = CuriosApi.getCuriosInventory(p).orElse(null);
        List<Slot> worn = new ArrayList<>(), cosmetic = new ArrayList<>();
        List<Slot> table = new ArrayList<>();
        java.util.TreeMap<Integer, Slot> tools = new java.util.TreeMap<>(), belt = new java.util.TreeMap<>(), books = new java.util.TreeMap<>();
        for (Tag t : desc.getList("types", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            ICurioStacksHandler h = inv == null ? null : inv.getCurios().get(c.getString("id"));
            int tool = dev.convergence.nexus.Tools.order(c.getString("id")) * 100;
            if (tool >= 0) {
                for (int i = 0; i < Math.min(c.getInt("n"), 100); i++) tools.put(tool + i, slot(menu, p, h, c.getString("id"), i, false));
                continue;
            }
            int held = dev.convergence.nexus.Belt.order(c.getString("id"));
            if (held >= 0) {
                belt.put(held, slot(menu, p, h, c.getString("id"), 0, false));
                continue;
            }
            if (c.getString("id").startsWith(dev.convergence.nexus.Books.SLOT)) {
                int book = dev.convergence.nexus.Books.order(c.getString("id"));
                if (book >= 0) books.put(book, slot(menu, p, h, c.getString("id"), 0, false));
                continue;
            }
            if (c.getString("id").equals(NexusMenu.TABLES.location().getPath())) {
                for (int i = 0; i < c.getInt("n"); i++) table.add(slot(menu, p, h, c.getString("id"), i, false));
                continue;
            }
            for (int i = 0; i < c.getInt("n"); i++) worn.add(slot(menu, p, h, c.getString("id"), i, false));
            for (int i = 0; i < c.getInt("c"); i++) cosmetic.add(slot(menu, p, h, c.getString("id"), i, true));
        }
        menu.addGroup(NexusMenu.G_TABLE, table);
        menu.addGroup(NexusMenu.G_TOOLS, List.copyOf(tools.values()));
        menu.addGroup(NexusMenu.G_BELT, List.copyOf(belt.values()));
        menu.addGroup(NexusMenu.G_BOOKS, List.copyOf(books.values()));
        menu.addGroup(NexusMenu.G_CURIOS, worn);
        menu.addGroup(NexusMenu.G_CURIOS_COSMETIC, cosmetic);
    }

    private static Slot slot(NexusMenu menu, Player p, ICurioStacksHandler h, String id, int i, boolean cosmetic) {
        var stacks = h == null ? null : cosmetic ? h.getCosmeticStacks() : h.getStacks();
        if (stacks == null || i >= stacks.getSlots() || i >= h.getRenders().size()) {
            menu.incomplete = true; // Curios has not told this client about the slot yet
            return new NexusMenu.DeadSlot();
        }
        return new CurioSlot(p, stacks, i, id, 0, 0, h.getRenders(), h.getActiveStates(), h.canToggleRendering(), cosmetic, cosmetic) {
            // Taking off an accessory that brings slots takes them away before the new layout is here; until then the slot is empty and shut
            private boolean gone() { return i >= stacks.getSlots() || i >= h.getRenders().size(); }
            @Override public net.minecraft.world.item.ItemStack getItem() { return gone() ? net.minecraft.world.item.ItemStack.EMPTY : super.getItem(); }
            @Override public void set(net.minecraft.world.item.ItemStack s) { if (!gone()) super.set(s); }
            @Override public net.minecraft.world.item.ItemStack remove(int n) { return gone() ? net.minecraft.world.item.ItemStack.EMPTY : super.remove(n); }
            @Override public boolean mayPlace(net.minecraft.world.item.ItemStack s) { return !gone() && super.mayPlace(s); }
            @Override public boolean mayPickup(Player who) { return !gone() && super.mayPickup(who); }
            @Override public boolean getRenderStatus() { return !gone() && super.getRenderStatus(); }
            @Override public boolean isActiveState() { return !gone() && super.isActiveState(); }
            private boolean one() { return id.startsWith(dev.convergence.nexus.Tools.SLOT); } // a tool, not a pile of them
            @Override public com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> getNoItemIcon() {
                return id.startsWith(dev.convergence.nexus.Books.SLOT) ? null : super.getNoItemIcon(); // the page draws the book itself
            }
            @Override public int getMaxStackSize() { return one() ? 1 : gone() ? 0 : super.getMaxStackSize(); }
            @Override public int getMaxStackSize(net.minecraft.world.item.ItemStack s) { return one() ? 1 : gone() ? 0 : super.getMaxStackSize(s); }
        };
    }
}
