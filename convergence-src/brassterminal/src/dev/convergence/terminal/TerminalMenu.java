package dev.convergence.terminal;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TerminalMenu extends AbstractContainerMenu {
    // Layout shared with the screen.
    public static final int GRID_X = 8, GRID_Y = 34, COLS = 9;
    public final boolean crafting;
    public final int rows, craftY, invLabelY, invY, height;

    private final Player player;
    private final Level level;
    private final BlockPos pos;
    private final TerminalBlockEntity be; // null on the client
    private final TransientCraftingContainer craftSlots;
    private final ResultContainer result = new ResultContainer();
    private final int invStart;

    private StorageNetwork network;
    private long scannedAt;
    private int ticks, lastHash = Integer.MIN_VALUE;
    private boolean forceSync = true;
    /** The grid the shown result was made for. */
    private final ItemStack[] seen = new ItemStack[9];
    /** Client copy of the network contents. */
    public List<StorageNetwork.Entry> entries = new ArrayList<>();
    public int revision;

    /** Another mod that shows terminals inside a menu of its own, and keeps inventory slots locked. */
    public interface Host {
        /** Server: the terminal menu that lives on behind the player's open menu, or null. */
        default TerminalMenu shown(ServerPlayer p) { return null; }
        default boolean locked(Player p, int inventorySlot) { return false; }
    }
    public static Host host = new Host() {};
    /** Client: the terminal that is shown inside another screen, or null. It still gets the network's contents. */
    public static TerminalMenu shownHere;
    /** The menu the player really has open while this one lives on behind it. The item on the cursor is there. */
    public AbstractContainerMenu outer;

    @Override public ItemStack getCarried() { return outer == null ? super.getCarried() : outer.getCarried(); }
    @Override public void setCarried(ItemStack s) { if (outer == null) super.setCarried(s); else outer.setCarried(s); }

    /** Never moves into or out of a slot the player locked. */
    private final class InvSlot extends Slot {
        InvSlot(Inventory inv, int i, int x, int y) { super(inv, i, x, y); }
        @Override public boolean mayPlace(ItemStack s) { return !host.locked(player, getContainerSlot()); }
        @Override public boolean mayPickup(Player p) { return !host.locked(player, getContainerSlot()); }
    }

    /** Client: rows that fit into the window, with room for a search bar and buttons above and below. The server does not care. */
    private static final class Window {
        static int rows(int most, int around) {
            int h = net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScaledHeight();
            return Math.clamp((h - 52 - around) / 18, 3, most);
        }
    }

    static TerminalMenu fromNetwork(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        return new TerminalMenu(id, inv, pos, inv.player.level().getBlockEntity(pos) instanceof TerminalBlockEntity t ? t : null, true);
    }

    TerminalMenu(int id, Inventory inv, TerminalBlockEntity be) {
        this(id, inv, be.getBlockPos(), be, false);
    }

    private TerminalMenu(int id, Inventory inv, BlockPos pos, TerminalBlockEntity be, boolean client) {
        super(BrassTerminal.TERMINAL_MENU.get(), id);
        java.util.Arrays.fill(seen, ItemStack.EMPTY);
        this.player = inv.player;
        this.level = player.level();
        this.pos = pos;
        this.be = client ? null : be;
        this.crafting = be != null && be.crafting();
        this.rows = client ? Window.rows(9, GRID_Y + (crafting ? 58 : 0) + 4 + 10 + 58 + 24) : 6;
        int gridBottom = GRID_Y + rows * 18;
        this.craftY = gridBottom + 4;
        this.invLabelY = crafting ? craftY + 58 : gridBottom + 4;
        this.invY = invLabelY + 10;
        this.height = invY + 58 + 24;

        // Crafting grid shares the block entity's list so it persists (client gets a scratch list).
        this.craftSlots = be != null && !client
                ? new TransientCraftingContainer(this, 3, 3, be.grid)
                : new TransientCraftingContainer(this, 3, 3);
        if (crafting) {
            addSlot(new NetworkResultSlot(player, craftSlots, result, 0, 124, craftY + 18));
            for (int r = 0; r < 3; r++)
                for (int c = 0; c < 3; c++)
                    addSlot(new Slot(craftSlots, c + r * 3, 30 + c * 18, craftY + r * 18));
        }
        invStart = slots.size();
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlot(new InvSlot(inv, c + r * 9 + 9, 8 + c * 18, invY + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new InvSlot(inv, c, 8 + c * 18, invY + 58));
        if (crafting && !client) updateResult();
    }

    // ------------------------------------------------------------------ server
    /** Scanned at most once a tick, and dropped as soon as a storage is gone: one that was packed up or assembled still
     *  answers through its old handler, and taking from it would copy what it carried away. */
    private StorageNetwork net() {
        if (!(level instanceof ServerLevel sl)) return null;
        if (network == null || scannedAt != sl.getGameTime() || network.stale()) {
            network = StorageNetwork.scan(sl, pos);
            scannedAt = sl.getGameTime();
        }
        return network;
    }

    @Override
    public void broadcastChanges() {
        if (crafting && player instanceof ServerPlayer && gridMoved()) updateResult();
        super.broadcastChanges();
        if (!(player instanceof ServerPlayer sp)) return;
        if (++ticks >= BrassTerminal.Config.REFRESH_TICKS.get() || forceSync) {
            ticks = 0;
            if (!forceSync) network = null; // rescan: links or inventories may have changed. A click has just done that
            List<StorageNetwork.Entry> list = net().read();
            if (sp.connection.hasChannel(Payloads.Delta.TYPE)) delta(sp, list, net().stats);
            else {
            int hash = list.size();
            for (StorageNetwork.Entry e : list) hash = hash * 31 + ItemStack.hashItemAndComponents(e.stack()) * 17 + Long.hashCode(e.count());
            if (hash != lastHash || forceSync) {
                lastHash = hash;
                PacketDistributor.sendToPlayer(sp, new Payloads.Sync(containerId, list));
            }
            }
            if (!told) { told = true; Payloads.sendContents(sp, net()); }
            forceSync = false;
        }
    }
    private boolean told;

    /** What the client knows, and how often it was told. Null: nothing yet. */
    private java.util.Map<StorageNetwork.Key, Long> sent;
    private Stats sentStats = Stats.NONE;
    private int step;

    /** Tells only what is different from the last time. */
    private void delta(ServerPlayer sp, List<StorageNetwork.Entry> list, Stats stats) {
        boolean all = sent == null;
        java.util.Map<StorageNetwork.Key, Long> before = all ? java.util.Map.of() : sent, now = new java.util.HashMap<>(list.size() * 2);
        List<StorageNetwork.Entry> changed = new ArrayList<>();
        for (StorageNetwork.Entry e : list) {
            var k = new StorageNetwork.Key(e.stack());
            now.put(k, e.count());
            Long was = before.get(k);
            if (was == null || was != e.count()) changed.add(e);
        }
        for (var k : before.keySet()) if (!now.containsKey(k)) changed.add(new StorageNetwork.Entry(k.stack(), 0));
        if (!all && changed.isEmpty() && stats.equals(sentStats)) return;
        sent = now;
        sentStats = stats;
        PacketDistributor.sendToPlayer(sp, new Payloads.Delta(containerId, all ? 0 : step, ++step, changed, stats));
    }

    /** Shows the new state at once, in whichever menu the player looks at. */
    private void moved() {
        forceSync = true;
        broadcastChanges();
        if (outer != null) outer.broadcastChanges();
    }

    /** Server: a stack that was shift-clicked in the menu around this one. @return what did not fit */
    public ItemStack put(ItemStack stack) {
        StorageNetwork n = net();
        forceSync = true;
        if (n == null) return stack;
        ItemStack[] rest = {stack};
        n.moves(() -> rest[0] = n.insert(stack));
        return rest[0];
    }

    void bulk(int kind, long slots) {
        if (kind == Payloads.RESYNC) { sent = null; moved(); return; }
        StorageNetwork n = net();
        if (n == null) return;
        n.moves(() -> bulk(n, kind, slots));
        moved();
    }

    private void bulk(StorageNetwork n, int kind, long slots) {
        Inventory inv = player.getInventory();
        switch (kind) {
            case Payloads.STORE_MATCHING -> n.store(inv, slots, false);
            case Payloads.STORE_ALL -> n.store(inv, slots, true);
            case Payloads.RESTOCK -> n.restock(inv);
            case Payloads.TIDY -> {
                int c = n.tidy();
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable(c == 0 ? "brassterminal.tidy.none" : "brassterminal.tidy.done", c), true);
            }
            default -> {}
        }
    }

    // ---- recipes ----

    /** Server: lays a recipe out in the grid. Again on the same recipe adds one more of each; {@code most}: as many as there are. */
    void fill(net.minecraft.resources.ResourceLocation id, boolean most) {
        StorageNetwork n = net();
        if (n != null) n.moves(() -> fill(n, id, most));
    }

    private void fill(StorageNetwork n, net.minecraft.resources.ResourceLocation id, boolean most) {
        if (!crafting || !(level instanceof ServerLevel sl)) return;
        if (!(sl.getServer().getRecipeManager().byKey(id).map(RecipeHolder::value).orElse(null) instanceof CraftingRecipe r)) return;
        RecipeLayout plan = RecipeLayout.of(r);
        if (plan == null) return;
        int times = 1;
        if (r.matches(craftSlots.asCraftInput(), sl)) {
            times = 64;
            for (int i = 0; i < 9; i++) if (!craftSlots.getItem(i).isEmpty()) times = Math.min(times, craftSlots.getItem(i).getCount());
            times++;
        }
        List<StorageNetwork.Entry> have = pool(plan, n, true);
        if (most) for (times = 64; times > 1 && plan.assign(have, times) == null; ) times--;
        if (plan.assign(have, times) == null) return;
        if (!emptyGrid(n)) { moved(); return; }
        have = pool(plan, n, false);
        ItemStack[] kind = plan.assign(have, times);
        if (kind != null) for (int i = 0; i < kind.length; i++) {
            ItemStack got = n.extract(kind[i], times);
            for (int s = 0; s < Inventory.INVENTORY_SIZE && got.getCount() < times; s++) {
                ItemStack in = player.getInventory().getItem(s);
                if (host.locked(player, s) || !ItemStack.isSameItemSameComponents(in, kind[i])) continue;
                ItemStack part = player.getInventory().removeItem(s, times - got.getCount());
                if (got.isEmpty()) got = part; else got.grow(part.getCount());
            }
            craftSlots.setItem(plan.cell()[i], got);
        }
        moved();
    }

    /** Everything the grid can be filled from: network first, then the inventory. */
    private List<StorageNetwork.Entry> pool(RecipeLayout plan, StorageNetwork n, boolean grid) {
        List<ItemStack> own = new ArrayList<>();
        for (int s = 0; s < Inventory.INVENTORY_SIZE; s++) if (!host.locked(player, s)) own.add(player.getInventory().getItem(s));
        if (grid) for (int i = 0; i < 9; i++) own.add(craftSlots.getItem(i));
        return plan.pool(n.aggregate(), own);
    }

    /** @return false if something had no room anywhere; it then stays in the grid */
    private boolean emptyGrid(StorageNetwork n) {
        boolean all = true;
        for (int i = 0; i < 9; i++) {
            ItemStack rest = n.insert(craftSlots.getItem(i));
            if (!rest.isEmpty()) moveItemStackTo(rest, invStart, invStart + 36, false);
            craftSlots.setItem(i, rest);
            all &= rest.isEmpty();
        }
        return all;
    }

    void handleClick(ItemStack proto, int action) {
        StorageNetwork n = net();
        if (n == null) return;
        n.moves(() -> click(n, n.stored(proto), action));
        moved();
    }

    private void click(StorageNetwork n, ItemStack proto, int action) {
        ItemStack carried = getCarried();
        switch (action) {
            case Payloads.TAKE, Payloads.HALF, Payloads.TAKE_ONE -> {
                if (!carried.isEmpty()) {
                    if (action == Payloads.TAKE) setCarried(n.insert(carried));
                    else {
                        ItemStack one = carried.copyWithCount(1);
                        if (n.insert(one).isEmpty()) carried.shrink(1);
                    }
                } else if (!proto.isEmpty()) {
                    int max = proto.getMaxStackSize();
                    int want = action == Payloads.TAKE ? max : action == Payloads.TAKE_ONE ? 1
                            : (int) Math.max(1, (Math.min(n.count(proto), max) + 1) / 2);
                    setCarried(n.extract(proto, want));
                }
            }
            case Payloads.SHIFT -> {
                if (proto.isEmpty()) break;
                ItemStack got = n.extract(proto, proto.getMaxStackSize());
                if (!got.isEmpty()) {
                    moveItemStackTo(got, invStart, invStart + 36, true);
                    if (!got.isEmpty()) got = n.insert(got);
                    if (!got.isEmpty()) player.drop(got, false);
                }
            }
            case Payloads.DEPOSIT_ALL -> {
                Inventory inv = player.getInventory();
                for (int i = 9; i < 36; i++) if (!host.locked(player, i)) inv.setItem(i, n.insert(inv.getItem(i)));
            }
            case Payloads.CLEAR_GRID -> {
                if (!crafting) break;
                for (int i = 0; i < 9; i++) {
                    ItemStack rest = n.insert(craftSlots.getItem(i));
                    if (!rest.isEmpty() && !player.getInventory().add(rest)) player.drop(rest, false);
                    craftSlots.setItem(i, ItemStack.EMPTY);
                }
            }
            default -> {}
        }
    }

    /** The grid belongs to the block, so another player can change it while this menu is open. */
    private boolean gridMoved() {
        boolean moved = false;
        for (int i = 0; i < 9; i++) {
            ItemStack now = craftSlots.getItem(i);
            if (ItemStack.isSameItemSameComponents(now, seen[i])) continue;
            seen[i] = now.copyWithCount(1);
            moved = true;
        }
        return moved;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != result && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public void slotsChanged(Container c) {
        if (c == craftSlots && crafting) updateResult();
        super.slotsChanged(c);
    }

    private void updateResult() {
        if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) return;
        CraftingInput in = craftSlots.asCraftInput();
        ItemStack out = ItemStack.EMPTY;
        Optional<RecipeHolder<CraftingRecipe>> r = sl.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, in, sl);
        if (r.isPresent() && result.setRecipeUsed(sl, sp, r.get())) {
            ItemStack a = r.get().value().assemble(in, sl.registryAccess());
            if (a.isItemEnabled(sl.enabledFeatures())) out = a;
        }
        result.setItem(0, out);
        setRemoteSlot(0, out);
        sp.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(containerId, incrementStateId(), 0, out));
    }

    /** A shift-click is at work. It makes as much as the grid holds and takes nothing from the storages. */
    private boolean gridOnly;

    /** Result slot. Taking one result with a click puts what it used up back into the grid from the network; a shift-click does not. */
    private final class NetworkResultSlot extends ResultSlot {
        NetworkResultSlot(Player p, TransientCraftingContainer grid, Container res, int idx, int x, int y) {
            super(p, grid, res, idx, x, y);
        }

        @Override
        public boolean mayPickup(Player p) {
            if (p instanceof ServerPlayer && gridMoved()) updateResult(); // never hand out a result for a grid that is gone
            return hasItem() && super.mayPickup(p);
        }

        @Override
        public void onTake(Player p, ItemStack stack) {
            ItemStack[] before = new ItemStack[9];
            for (int i = 0; i < 9; i++) before[i] = craftSlots.getItem(i).copyWithCount(1);
            super.onTake(p, stack);
            if (gridOnly) return;
            StorageNetwork n = net();
            if (n == null) return;
            for (int i = 0; i < 9; i++) {
                if (!craftSlots.getItem(i).isEmpty() || before[i].isEmpty()) continue;
                ItemStack refill = n.extract(before[i], 1);
                if (!refill.isEmpty()) craftSlots.setItem(i, refill);
            }
            forceSync = true;
        }
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (crafting && index == 0) {
            if (!moveItemStackTo(stack, invStart, invStart + 36, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, copy);
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
            // the game calls this again until the result changes, so an emptied grid ends it
            gridOnly = true;
            try { slot.onTake(p, stack); } finally { gridOnly = false; }
            if (!stack.isEmpty()) p.drop(stack, false); // no room left: drop the rest, as a crafting table does
            return copy;
        }
        // Grid or player inventory → network (falls back to the player inventory for grid items).
        StorageNetwork n = net();
        if (n == null) return ItemStack.EMPTY;
        ItemStack rest = put(stack);
        if (!rest.isEmpty() && index < invStart) moveItemStackTo(rest, invStart, invStart + 36, false);
        slot.setByPlayer(rest);
        forceSync = true;
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player p) {
        BlockEntity now = p.level().getBlockEntity(pos);
        return now instanceof TerminalBlockEntity && (be == null || now == be) && p.distanceToSqr(pos.getCenter()) <= 64;
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        if (be != null) be.setChanged();
        if (p instanceof ServerPlayer sp && be != null) Payloads.sendContents(sp, net());
    }

    // ------------------------------------------------------------------ client
    void clientEntries(List<StorageNetwork.Entry> l) {
        entries = l;
        revision++;
    }

    /** How full it all is; null if the server does not say. */
    public Stats stats;
    private final java.util.LinkedHashMap<StorageNetwork.Key, StorageNetwork.Entry> known = new java.util.LinkedHashMap<>();
    private int stepSeen;

    void clientDelta(Payloads.Delta d) {
        if (d.from() == 0) known.clear();
        else if (d.from() != stepSeen) { // one was missed, while the screen changed for example
            if (stepSeen >= 0) sendBulk(Payloads.RESYNC, 0);
            stepSeen = -1;
            return;
        }
        stepSeen = d.to();
        for (StorageNetwork.Entry e : d.changed()) {
            var k = new StorageNetwork.Key(e.stack());
            if (e.count() == 0) known.remove(k); else known.put(k, e);
        }
        stats = d.stats();
        clientEntries(new ArrayList<>(known.values()));
    }

    public void sendClick(ItemStack proto, int action) {
        PacketDistributor.sendToServer(new Payloads.Click(containerId, proto, action));
    }

    public Player player() { return player; }
    /** What lies in the crafting grid. */
    public List<ItemStack> gridItems() { return crafting ? craftSlots.getItems() : List.of(); }
    /** Slots before the player's own: the result and the grid. */
    public int gridEnd() { return invStart; }

    public void sendBulk(int kind, long slots) { if (serverIsNew()) PacketDistributor.sendToServer(new Payloads.Bulk(containerId, kind, slots)); }
    public void sendFill(net.minecraft.resources.ResourceLocation recipe, boolean most) { if (serverIsNew()) PacketDistributor.sendToServer(new Payloads.Fill(containerId, recipe, most)); }

    /** Client: the server's copy of this mod knows the newer requests. */
    public static boolean serverIsNew() {
        var con = net.minecraft.client.Minecraft.getInstance().getConnection();
        return con != null && con.hasChannel(Payloads.Bulk.TYPE);
    }
}
