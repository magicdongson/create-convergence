package dev.convergence.bossbags;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** All bags that are not opened yet, with what is inside. Saved with the Overworld as bossbags.dat. */
final class Ledger extends SavedData {
    /** WAITING: not in the world, the owner gets it as soon as they can. GROUND: lies somewhere. HELD: was picked up. */
    enum State { WAITING, GROUND, HELD }

    static final class Bag {
        final UUID id, fight, owner;
        final String ownerName, look;
        final ResourceLocation boss;
        final Component name;
        final int color;
        final List<ItemStack> items = new ArrayList<>();
        /** Items of a mod that is not installed now. Kept as they are, so they come back with it. */
        final List<CompoundTag> unknown = new ArrayList<>();
        /** Only the item with this number counts. It goes up whenever the bag is given anew. */
        int issue;
        long since;
        State state = State.WAITING;

        Bag(UUID id, UUID fight, UUID owner, String ownerName, ResourceLocation boss, Component name, String look, int color) {
            this.id = id; this.fight = fight; this.owner = owner; this.ownerName = ownerName; this.boss = boss; this.name = name; this.look = look; this.color = color;
        }

        ItemStack item() {
            ItemStack s = new ItemStack(BossBags.BAG.get());
            s.set(BossBags.CLAIM.get(), new BossBags.Claim(id, issue, owner, ownerName, boss, look, color));
            s.set(DataComponents.ITEM_NAME, Component.translatable("item.bossbags.boss_bag.of", name));
            return s;
        }
    }

    private final Map<UUID, Bag> bags = new LinkedHashMap<>();

    static Ledger of(MinecraftServer server) { return server.overworld().getDataStorage().computeIfAbsent(new Factory<>(Ledger::new, Ledger::load), BossBags.ID); }

    Iterable<Bag> all() { return bags.values(); }
    boolean isEmpty() { return bags.isEmpty(); }
    List<Bag> of(UUID owner) { return bags.values().stream().filter(b -> b.owner.equals(owner)).toList(); }

    /** The bag this item stands for, or null if it was opened or given anew. */
    Bag find(ItemStack s) {
        var c = s.get(BossBags.CLAIM.get());
        Bag b = c == null ? null : bags.get(c.bag());
        return b != null && b.issue == c.issue() ? b : null;
    }

    /** A new bag, or the one this player has from the same fight and has not opened yet. */
    Bag add(UUID fight, UUID owner, String ownerName, Kinds.Kind k, List<ItemStack> items) {
        Bag b = bags.values().stream().filter(x -> x.fight.equals(fight) && x.owner.equals(owner)).findFirst().orElse(null);
        if (b == null) {
            b = new Bag(UUID.randomUUID(), fight, owner, ownerName, k.id(), k.name(), k.look(), k.color());
            bags.put(b.id, b);
        }
        for (ItemStack s : items) put(b.items, s.copy());
        setDirty();
        return b;
    }

    /** Fills stacks of the same item first. */
    private static void put(List<ItemStack> to, ItemStack s) {
        for (ItemStack t : to) {
            if (s.isEmpty()) return;
            if (!ItemStack.isSameItemSameComponents(t, s)) continue;
            int n = Math.min(s.getCount(), t.getMaxStackSize() - t.getCount());
            if (n > 0) { t.grow(n); s.shrink(n); }
        }
        while (!s.isEmpty()) to.add(s.split(s.getMaxStackSize()));
    }

    /** Takes the bag out of the world: every item of it is void from now on, and the owner gets a new one. */
    void recall(Bag b) { b.issue++; b.state = State.WAITING; setDirty(); }

    void state(Bag b, State s, long now) { b.state = s; b.since = now; setDirty(); }

    void remove(Bag b) { bags.remove(b.id); setDirty(); }

    // ---- saving ----
    private static Ledger load(CompoundTag tag, HolderLookup.Provider p) {
        Ledger l = new Ledger();
        for (Tag t : tag.getList("bags", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            Component name = Component.Serializer.fromJson(c.getString("name"), p);
            Bag b = new Bag(c.getUUID("id"), c.getUUID("fight"), c.getUUID("owner"), c.getString("owner_name"), ResourceLocation.parse(c.getString("boss")), name == null ? Component.literal(c.getString("boss")) : name, c.getString("look"), c.getInt("color"));
            b.issue = c.getInt("issue");
            b.since = c.getLong("since");
            b.state = State.valueOf(c.getString("state"));
            for (Tag i : c.getList("items", Tag.TAG_COMPOUND)) ItemStack.parse(p, i).ifPresentOrElse(b.items::add, () -> b.unknown.add((CompoundTag) i));
            l.bags.put(b.id, b);
        }
        return l;
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider p) {
        ListTag list = new ListTag();
        for (Bag b : bags.values()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("id", b.id); c.putUUID("fight", b.fight); c.putUUID("owner", b.owner); c.putString("owner_name", b.ownerName);
            c.putString("boss", b.boss.toString()); c.putString("name", Component.Serializer.toJson(b.name, p)); c.putString("look", b.look); c.putInt("color", b.color);
            c.putInt("issue", b.issue); c.putLong("since", b.since); c.putString("state", b.state.name());
            ListTag items = new ListTag();
            for (ItemStack s : b.items) items.add(s.save(p));
            items.addAll(b.unknown);
            c.put("items", items);
            list.add(c);
        }
        tag.put("bags", list);
        return tag;
    }
}
