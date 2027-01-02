package dev.convergence.nexus;

import dev.convergence.nexus.module.Modules;
import dev.convergence.nexus.module.SlotModule;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * The server-side menu behind the Nexus screen. The first slots are fixed; the rest come from {@link SlotModule}s and are
 * rebuilt when their description changes. Slot positions belong to the client screen and are unused here.
 */
public final class NexusMenu extends AbstractContainerMenu {
    public static final int RESULT = 0, CRAFT = 1, ARMOR = 10, OFFHAND = 14, MAIN = 15, HOTBAR = 42, TRASH = 51, MODULES = 52;
    public static final String G_MAIN = "main", G_HOTBAR = "hotbar", G_CRAFT = "craft", G_ARMOR = "armor", G_OFFHAND = "offhand";
    public static final String G_CURIOS = "curios", G_TOOLS = "tools", G_BELT = "belt", G_BOOKS = "books", G_TABLE = "crafting_table", G_CURIOS_COSMETIC = "curios_cosmetic", G_COSMETIC = "cosmetic_armor";
    public static final String G_PACK_EQUIP = "backpack_equip", G_PACK = "backpack/", G_MOUNT = "mount", G_STORE = "store", G_STATION = "station";
    /** The terminal whose page is open, an empty group, and the ten slots of a Crafting Terminal: result, then grid. */
    public static final String G_TERMINAL = "terminal", G_TERMINAL_CRAFT = "terminal_craft";
    public static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** A run of slots: start inclusive, end exclusive. */
    public record Group(String id, int start, int end) {
        public boolean has(int i) { return i >= start && i < end; }
        public int size() { return end - start; }
    }

    public final Player player;
    private final CraftingContainer craft = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer result = new ResultContainer();
    private final SimpleContainer trash = new SimpleContainer(1);
    private final Map<String, Group> groups = new LinkedHashMap<>();
    private int cursor;
    private CompoundTag described = new CompoundTag();
    private CompoundTag layout = new CompoundTag();
    private String view = "";
    /** Goes up each time the slots are rebuilt; the screen lays itself out again when it changes. */
    public int revision;
    /** Client: some described slots had no client data yet and were filled with placeholders. */
    public boolean incomplete;
    /** Entity id of the animal whose slots are shown, or -1, and how many of its slots are for gear; they come first. */
    public int mount = -1, mountGear;
    /** Container id of the chest or other storage whose slots are shown, or -1, and how many stand in a row. */
    public int store = -1, storeCols = 9;
    /** Container id of the furnace or other station that is shown, or -1, what it is, and client: how far it is. */
    public int station = -1;
    public dev.convergence.nexus.module.StationModule.Kind stationKind;
    public int[] stationData = {};
    /** Container id of the terminal that is shown, or -1. */
    public int terminal = -1;
    /** Where the storage stands, or null. */
    public net.minecraft.core.BlockPos storePos;
    /** Client: progress towards locked backpack looks, once the server has answered. */
    public CompoundTag looks = new CompoundTag();

    /** Server. */
    public NexusMenu(int id, Inventory inv) {
        this(id, inv, null);
    }

    /** Client: {@code layout} is what the server wrote. */
    public NexusMenu(int id, Inventory inv, CompoundTag layout) {
        super(Nexus.MENU.get(), id);
        this.player = inv.player;
        addSlot(new ResultSlot(player, craft, result, 0, 0, 0));
        for (int i = 0; i < 9; i++) addSlot(new CraftSlot(craft, i));
        for (int i = 0; i < 4; i++) addSlot(new ArmorSlot(inv, ARMOR_SLOTS[i], 39 - i));
        addSlot(new OffhandSlot(inv));
        for (int i = 9; i < 36; i++) addSlot(new InventorySlot(inv, i));
        for (int i = 0; i < 9; i++) addSlot(new InventorySlot(inv, i));
        addSlot(new TrashSlot(trash));
        if (player instanceof ServerPlayer sp) {
            rebuildServer(sp, describe(sp));
        } else if (layout != null) {
            applyLayout(layout);
        }
    }

    public static void open(ServerPlayer p) {
        if (p.isSpectator() || !p.isAlive()) return;
        p.openMenu(new MenuProvider() {
            @Override public Component getDisplayName() { return Component.translatable("nexus.title"); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player pl) { return new NexusMenu(id, inv); }
            @Override public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buf) {
                buf.writeNbt(((NexusMenu) menu).layout);
            }
        });
    }

    // ---- groups ----

    public Group group(String id) { return groups.get(id); }
    public Iterable<Group> groups() { return groups.values(); }

    public Group groupOf(int slot) {
        for (Group g : groups.values()) if (g.has(slot)) return g;
        return null;
    }

    /** Called by slot modules, in the order the slots should have. */
    public void addGroup(String id, List<? extends Slot> list) {
        int start = cursor;
        for (Slot s : list) put(s);
        groups.put(id, new Group(id, start, cursor));
    }

    private void put(Slot s) {
        if (cursor < slots.size()) {
            s.index = cursor;
            slots.set(cursor, s);
        } else {
            addSlot(s);
        }
        cursor++;
    }

    private void beginRebuild() {
        groups.clear();
        groups.put(G_CRAFT, new Group(G_CRAFT, CRAFT, CRAFT + 9));
        groups.put(G_ARMOR, new Group(G_ARMOR, ARMOR, ARMOR + 4));
        groups.put(G_OFFHAND, new Group(G_OFFHAND, OFFHAND, OFFHAND + 1));
        groups.put(G_MAIN, new Group(G_MAIN, MAIN, MAIN + 27));
        groups.put(G_HOTBAR, new Group(G_HOTBAR, HOTBAR, HOTBAR + 9));
        cursor = MODULES;
        mount = -1;
        mountGear = 0;
        store = -1;
        terminal = -1;
        station = -1;
        incomplete = false;
    }

    /** The list never shrinks, so vanilla's parallel lists stay aligned; leftover places get slots that do nothing. */
    private void endRebuild() {
        while (cursor < slots.size()) put(new DeadSlot());
        if (!view.isEmpty() && !groups.containsKey(view)) view = "";
        revision++;
    }

    // ---- server layout ----

    private static CompoundTag describe(ServerPlayer p) {
        CompoundTag all = new CompoundTag();
        for (SlotModule m : Modules.active()) {
            try {
                all.put(m.id(), m.describe(p));
            } catch (Throwable t) {
                Modules.drop(m, t);
            }
        }
        return all;
    }

    private void rebuildServer(ServerPlayer p, CompoundTag desc) {
        resetQuickCraft(); // a drag in progress remembers the old slots
        beginRebuild();
        ListTag list = new ListTag();
        for (SlotModule m : Modules.active()) {
            if (!desc.contains(m.id())) continue;
            CompoundTag d = desc.getCompound(m.id());
            int start = cursor;
            build(m, d);
            CompoundTag e = new CompoundTag();
            e.putString("id", m.id());
            e.putInt("n", cursor - start);
            e.put("d", d);
            list.add(e);
        }
        endRebuild();
        described = desc;
        layout = new CompoundTag();
        layout.put("modules", list);
    }

    /** @return true if the slots changed and were rebuilt */
    private boolean refresh(ServerPlayer p) {
        CompoundTag now = describe(p);
        if (now.equals(described)) return false;
        rebuildServer(p, now);
        Net.toPlayer(p, new Net.Layout(containerId, layout));
        sendAllDataToRemote();
        return true;
    }

    /** Before slots are read or written past {@link #clicked}. @return false if they are not the ones the client saw */
    boolean ready(ServerPlayer p) {
        if (refresh(p)) return false;
        flush(p);
        return true;
    }

    private void flush(ServerPlayer p) {
        for (SlotModule m : Modules.active()) {
            try {
                m.flush(p);
            } catch (Throwable t) {
                Modules.drop(m, t);
            }
        }
    }

    // ---- client layout ----

    public void applyLayout(CompoundTag tag) {
        layout = tag;
        beginRebuild();
        for (Tag t : tag.getList("modules", Tag.TAG_COMPOUND)) {
            CompoundTag e = (CompoundTag) t;
            int end = cursor + e.getInt("n");
            SlotModule m = Modules.byId(e.getString("id"));
            if (m != null) build(m, e.getCompound("d"));
            while (cursor < end) put(new DeadSlot()); // our side knows fewer slots than the server: keep the numbering equal
        }
        endRebuild();
    }

    /** Client: build again after late data arrived, keeping what the server already sent. */
    public void retryLayout() {
        List<ItemStack> items = new ArrayList<>();
        for (Slot s : slots) items.add(s.getItem());
        applyLayout(layout);
        for (int i = MODULES; i < slots.size(); i++) if (slots.get(i).getItem().isEmpty()) slots.get(i).set(items.get(i));
    }

    private void build(SlotModule m, CompoundTag d) {
        int start = cursor;
        try {
            m.addSlots(this, player, d);
        } catch (Throwable t) {
            for (int i = start; i < cursor; i++) {
                Slot s = new DeadSlot();
                s.index = i;
                slots.set(i, s);
            }
            groups.values().removeIf(g -> g.start() >= start);
            Modules.drop(m, t);
        }
    }

    // ---- vanilla menu ----

    @Override
    public void broadcastChanges() {
        if (player instanceof ServerPlayer p) {
            refresh(p);
            for (SlotModule m : Modules.ever()) m.changed(p);
        }
        super.broadcastChanges();
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player p) {
        // number keys read the hotbar directly, without asking the slot
        if (type == ClickType.SWAP && button >= 0 && button < 9 && Locks.locked(p, button)) return;
        if (p instanceof ServerPlayer sp) {
            if (refresh(sp)) return; // the click was aimed at slots that no longer exist
            flush(sp);
        }
        if (slot == TRASH && type == ClickType.PICKUP && !getCarried().isEmpty() && ServerConfig.on(ServerConfig.TRASH))
            trash.setItem(0, ItemStack.EMPTY); // a new stack replaces the old one instead of swapping with it
        super.clicked(slot, button, type, p);
        if (p instanceof ServerPlayer sp) refresh(sp);
    }

    @Override
    public boolean stillValid(Player p) { return p.isAlive() && (!(p instanceof ServerPlayer sp) || Modules.ever().stream().allMatch(m -> m.stillValid(sp))); }

    @Override
    public void removed(Player p) {
        super.removed(p);
        result.clearContent();
        trash.clearContent();
        if (p instanceof ServerPlayer sp) {
            clearContainer(p, craft);
            flush(sp);
            for (SlotModule m : Modules.ever()) {
                try {
                    m.closed(sp);
                } catch (Throwable t) {
                    Modules.drop(m, t);
                }
            }
        }
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return !(slot.container instanceof ResultContainer) && slot.container != trash && !(group(G_TERMINAL_CRAFT) instanceof Group t && slot.index == t.start()) && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean canDragTo(Slot slot) { return slot.container != trash && super.canDragTo(slot); }

    @Override
    public void slotsChanged(Container c) {
        if (c != craft || !(player instanceof ServerPlayer sp)) return;
        CraftingInput in = craft.asCraftInput();
        ItemStack out = ItemStack.EMPTY;
        Optional<RecipeHolder<CraftingRecipe>> found = Optional.ofNullable(RecipeChoice.of(sp, sp.server.getRecipeManager(), in, sp.level()))
                .or(() -> sp.server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, in, sp.level()));
        if (found.isPresent() && result.setRecipeUsed(sp.level(), sp, found.get())) {
            ItemStack made = found.get().value().assemble(in, sp.level().registryAccess());
            if (made.isItemEnabled(sp.level().enabledFeatures())) out = made;
        }
        result.setItem(0, out);
        setRemoteSlot(RESULT, out);
        sp.connection.send(new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), RESULT, out));
    }

    /** Things that open the 3x3 grid, in their own slot or in the inventory. The slot is a Curios slot, so its tag is one of Curios'. */
    public static final TagKey<Item> TABLES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("curios", "nexus_crafting_table"));

    private boolean hasTable() {
        for (Slot s : slotsOf(G_TABLE)) if (s.getItem().is(TABLES)) return true;
        return player.getInventory().contains(s -> s.is(TABLES));
    }

    /** Puts the grid's items back into the inventory. @return false if something did not fit; it is still in the grid */
    private void clearGrid(ServerPlayer p) {
        if (returnGrid()) return;
        for (int i = CRAFT; i < CRAFT + 9; i++) {
            ItemStack left = slots.get(i).getItem();
            if (left.isEmpty()) continue;
            slots.get(i).set(ItemStack.EMPTY);
            p.drop(left, false);
        }
    }

    boolean returnGrid() {
        boolean all = true;
        for (int i = CRAFT; i < CRAFT + 9; i++) {
            Slot s = slots.get(i);
            if (!s.hasItem()) continue;
            ItemStack stack = s.getItem();
            toInventory(stack, false);
            if (stack.isEmpty()) s.set(ItemStack.EMPTY); else { s.setChanged(); all = false; }
        }
        return all;
    }

    public boolean largeGrid() {
        return switch (ServerConfig.crafting()) {
            case GRID_2X2 -> false;
            case GRID_3X3 -> true;
            case NEEDS_CRAFTING_TABLE -> hasTable();
        };
    }

    public boolean craftCellOpen(int cell) { return cell % 3 < 2 && cell / 3 < 2 || largeGrid(); }

    // ---- moving ----

    private boolean moveTo(ItemStack stack, String group) {
        Group g = groups.get(group);
        return g != null && g.size() > 0 && moveItemStackTo(stack, g.start(), g.end(), false);
    }

    /** Saddle, armor and the like first, then the animal's bags. */
    private boolean moveToMount(ItemStack stack) {
        Group g = groups.get(G_MOUNT);
        if (g == null) return false;
        int bag = g.start() + mountGear;
        for (int i = g.start(); i < bag; i++)
            if (!slots.get(i).hasItem() && slots.get(i).mayPlace(stack) && moveItemStackTo(stack, i, i + 1, false)) return true;
        return bag < g.end() && moveItemStackTo(stack, bag, g.end(), false);
    }

    private boolean toInventory(ItemStack stack, boolean reverse) { return moveItemStackTo(stack, MAIN, HOTBAR + 9, reverse); }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean fromInventory = index >= MAIN && index < HOTBAR + 9;
        Group terminal = groups.get(G_TERMINAL_CRAFT);
        if (terminal != null && terminal.has(index)) // the terminal knows what refills and where things go; the client waits for it
            return p instanceof ServerPlayer sp ? Modules.byId("terminal").quickMove(sp, index - terminal.start()) : ItemStack.EMPTY;
        Group animal = groups.get(G_MOUNT);
        if (animal != null && index >= animal.start() && index < animal.start() + mountGear) {
            // taken like a click takes it: a chest that comes off a horse has to know that it did, or what it holds stays hidden
            if (slots.subList(MAIN, HOTBAR + 9).stream().noneMatch(s -> !s.hasItem() && s.mayPlace(before))) return ItemStack.EMPTY;
            ItemStack taken = slot.remove(stack.getCount());
            slot.onTake(p, taken);
            toInventory(taken, false);
            if (!taken.isEmpty()) p.drop(taken, false);
            return ItemStack.EMPTY;
        }
        if (fromInventory && !view.startsWith(G_PACK) && !view.equals(G_STORE) && !view.equals(G_TERMINAL) && !view.equals(G_STATION) && stack.is(TABLES) && slotsOf(G_TABLE).stream().noneMatch(Slot::hasItem) && moveTo(stack, G_TABLE)) {
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY, before); else slot.setChanged();
            return ItemStack.EMPTY; // one is enough: a stack's other tables stay where they are
        }
        if (index == RESULT) {
            if (!toInventory(stack, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, before);
        } else if (!fromInventory) {
            if (!toInventory(stack, false)) return ItemStack.EMPTY;
            if (groups.get(G_STATION) instanceof Group g && g.has(index)) slot.onQuickCraft(stack, before); // what a furnace made counts as made
        } else if (!moveFromInventory(p, index, stack)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY, before); else slot.setChanged();
        if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, stack);
        if (index == RESULT) p.drop(stack, false);
        return before;
    }

    private boolean moveFromInventory(Player p, int index, ItemStack stack) {
        // an open page acts like an open chest: it comes first
        if (view.startsWith(G_PACK) && moveTo(stack, view)) return true;
        if (view.equals(G_STORE) && moveTo(stack, G_STORE)) return true;
        if (view.equals(G_TERMINAL) || view.equals(G_STATION)) {
            if (!(p instanceof ServerPlayer sp)) return false; // only the server knows what still fits
            int left = Modules.byId(view.equals(G_STATION) ? "stations" : "terminal").put(sp, stack).getCount();
            boolean moved = left < stack.getCount();
            stack.setCount(left);
            if (moved) return true;
        }
        if (view.equals(G_MOUNT)) {
            if (!(p instanceof ServerPlayer)) return false; // only the server knows what the animal wears
            if (moveToMount(stack)) return true;
        }
        // never into the crafting grid: between hotbar and inventory is what a shift-click is for
        EquipmentSlot es = p.getEquipmentSlotForItem(stack);
        if (es.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
            int a = ARMOR + 3 - es.getIndex();
            if (!slots.get(a).hasItem() && moveItemStackTo(stack, a, a + 1, false)) return true;
        }
        if (moveTo(stack, G_PACK_EQUIP) || moveTo(stack, G_TOOLS) || moveTo(stack, G_BELT) || moveTo(stack, G_BOOKS) || moveTo(stack, G_CURIOS)) return true;
        // never into the offhand, not even a shield: it is wanted there far less often than it is moved around
        return index >= HOTBAR ? moveTo(stack, G_MAIN) : moveTo(stack, G_HOTBAR);
    }

    // ---- actions from the screen ----

    /** Client side of the page change, so quick moves are predicted like the server does them. */
    public void setView(String group) { view = groups.containsKey(group) ? group : ""; }

    /** Client: the page of this group is open. */
    public boolean viewing(String group) { return view.equals(group); }

    /** Client: the slot is part of the backpack or storage page that is open. */
    public boolean inOpenPack(int slot) {
        Group g = view.startsWith(G_PACK) || view.equals(G_STORE) ? groups.get(view) : null;
        return g != null && g.has(slot);
    }

    /** Client: slots the scroll wheel may fill or empty besides the inventory: the open backpack, storage or animal. */
    public boolean inOpenPage(int slot) {
        Group g = inOpenPack(slot) ? groups.get(view) : view.equals(G_MOUNT) || view.equals(G_STATION) ? groups.get(view) : null;
        return g != null && g.has(slot);
    }

    public void action(ServerPlayer p, String kind, String group, int arg) {
        if (!stillValid(p) || refresh(p) && !kind.equals("view")) return;
        flush(p);
        switch (kind) {
            case "view" -> setView(group);
            case "lock" -> Locks.toggle(p, arg);
            case "trash" -> trash.clearContent();
            case "clear_grid" -> clearGrid(p);
            case "return_grid" -> returnGrid(); // for the recipe button: what does not fit stays in the grid
            case "read" -> Books.read(p, this, arg);
            case "rotate" -> { if (ServerConfig.on(ServerConfig.ROTATE)) rotate(p, arg < 0 ? 3 : 1); }
            default -> Nexus.LOG.debug("Nexus: unknown action {}", kind);
        }
        broadcastChanges();
    }

    /** Puts one item, or as many as fit, that this takes into the first slot of the station. What lies there and is something else goes back first. */
    public void fillStation(net.minecraft.world.item.crafting.Ingredient in, boolean most) {
        Group g = groups.get(G_STATION);
        if (g == null || g.size() == 0) return;
        Slot to = slots.get(g.start());
        if (to.hasItem() && !in.test(to.getItem())) {
            ItemStack old = to.getItem();
            toInventory(old, false);
            to.setChanged();
            if (!old.isEmpty()) return;
            to.set(ItemStack.EMPTY);
        }
        for (int i = MAIN; i < HOTBAR + 9; i++) {
            Slot from = slots.get(i);
            ItemStack s = from.getItem(), has = to.getItem();
            if (s.isEmpty() || !from.mayPickup(player) || !in.test(s) || !to.mayPlace(s) || !has.isEmpty() && !ItemStack.isSameItemSameComponents(has, s)) continue;
            int n = Math.min(most ? s.getCount() : 1, Math.min(to.getMaxStackSize(s), s.getMaxStackSize()) - has.getCount());
            if (n <= 0) return;
            ItemStack moved = s.copyWithCount(has.getCount() + n);
            from.remove(n);
            from.setChanged();
            to.setByPlayer(moved);
            if (!most) return;
        }
    }

    public void moduleAction(ServerPlayer p, String kind, String group, CompoundTag data) {
        if (!stillValid(p) || refresh(p) && !kind.endsWith("_original") || !groups.containsKey(group)) return;
        flush(p);
        if (kind.equals("recipe")) RecipeFill.fill(p, this, ResourceLocation.tryParse(data.getString("id")), data.getBoolean("most"));
        else for (SlotModule m : Modules.active()) if (m.action(p, kind, group, data)) break;
        if (p.containerMenu == this) broadcastChanges();
    }

    public List<Slot> slotsOf(String group) {
        Group g = groups.get(group);
        return g == null ? List.of() : List.copyOf(slots.subList(g.start(), g.end()));
    }

    /** Turns the four inventory rows; columns with a locked slot stay as they are. */
    private void rotate(ServerPlayer p, int steps) {
        Inventory inv = p.getInventory();
        for (int col = 0; col < 9; col++) {
            int[] cells = {col, 27 + col, 18 + col, 9 + col};
            if (Arrays.stream(cells).anyMatch(c -> Locks.locked(p, c))) continue;
            ItemStack[] old = new ItemStack[4];
            for (int i = 0; i < 4; i++) old[i] = inv.getItem(cells[i]);
            for (int i = 0; i < 4; i++) inv.setItem(cells[i], old[(i + steps) % 4]);
        }
    }

    // ---- slots ----

    /** A player inventory slot. While locked nothing leaves it by hand, but matching items may still top it up. */
    public static final class InventorySlot extends Slot {
        private final Player owner;
        InventorySlot(Inventory inv, int i) { super(inv, i, 0, 0); owner = inv.player; }
        public boolean locked() { return Locks.locked(owner, getContainerSlot()); }
        @Override public boolean mayPickup(Player p) { return !locked() && super.mayPickup(p); }
        @Override public boolean mayPlace(ItemStack s) { return !locked() && super.mayPlace(s); }
    }

    private final class CraftSlot extends Slot {
        CraftSlot(Container c, int i) { super(c, i, 0, 0); }
        @Override public boolean mayPlace(ItemStack s) { return craftCellOpen(getContainerSlot()); }
    }

    private static final class ArmorSlot extends Slot {
        private final Player owner;
        private final EquipmentSlot slot;
        ArmorSlot(Inventory inv, EquipmentSlot slot, int i) { super(inv, i, 0, 0); this.owner = inv.player; this.slot = slot; }

        @Override public void setByPlayer(ItemStack now, ItemStack old) {
            owner.onEquipItem(slot, old, now);
            super.setByPlayer(now, old);
        }
        @Override public int getMaxStackSize() { return 1; }
        @Override public boolean mayPlace(ItemStack s) { return s.canEquip(slot, owner); }
        @Override public boolean mayPickup(Player p) {
            ItemStack s = getItem();
            return (s.isEmpty() || p.isCreative() || !net.minecraft.world.item.enchantment.EnchantmentHelper.has(s,
                    net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) && super.mayPickup(p);
        }
        @Override public com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> getNoItemIcon() {
            return com.mojang.datafixers.util.Pair.of(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS, switch (slot) {
                case HEAD -> net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_HELMET;
                case CHEST -> net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE;
                case LEGS -> net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS;
                default -> net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS;
            });
        }
    }

    private static final class OffhandSlot extends Slot {
        private final Player owner;
        OffhandSlot(Inventory inv) { super(inv, Inventory.SLOT_OFFHAND, 0, 0); owner = inv.player; }
        @Override public void setByPlayer(ItemStack now, ItemStack old) {
            owner.onEquipItem(EquipmentSlot.OFFHAND, old, now);
            super.setByPlayer(now, old);
        }
        @Override public com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> getNoItemIcon() {
            return com.mojang.datafixers.util.Pair.of(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS,
                    net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
        }
    }

    private static final class TrashSlot extends Slot {
        TrashSlot(Container c) { super(c, 0, 0, 0); }
        @Override public boolean isActive() { return ServerConfig.on(ServerConfig.TRASH); }
        @Override public boolean mayPlace(ItemStack s) { return isActive(); }
    }

    /** Holds a number in the slot list and nothing else. */
    public static final class DeadSlot extends Slot {
        public DeadSlot() { super(new SimpleContainer(1), 0, -10000, -10000); }
        @Override public ItemStack getItem() { return ItemStack.EMPTY; }
        @Override public void set(ItemStack s) {}
        @Override public boolean mayPlace(ItemStack s) { return false; }
        @Override public boolean mayPickup(Player p) { return false; }
        @Override public boolean isActive() { return false; }
    }
}
