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
    public static final int GRID_X = 8, GRID_Y = 20, COLS = 9;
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
        this.rows = crafting ? 4 : 6;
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
                addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, invY + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, invY + 58));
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
            network = null; // rescan: links or inventories may have changed
            List<StorageNetwork.Entry> list = net().aggregate();
            int hash = list.size();
            for (StorageNetwork.Entry e : list) hash = hash * 31 + ItemStack.hashItemAndComponents(e.stack()) * 17 + Long.hashCode(e.count());
            if (hash != lastHash || forceSync) {
                lastHash = hash;
                PacketDistributor.sendToPlayer(sp, new Payloads.Sync(containerId, list));
            }
            forceSync = false;
        }
    }

    void handleClick(ItemStack proto, int action) {
        StorageNetwork n = net();
        if (n == null) return;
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
                for (int i = 9; i < 36; i++) inv.setItem(i, n.insert(inv.getItem(i)));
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
        forceSync = true;
        broadcastChanges();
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

    /** Result slot that refills the grid from the network after each craft. */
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
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (crafting && index == 0) {
            if (!moveItemStackTo(stack, invStart, invStart + 36, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, copy);
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
            slot.onTake(p, stack);
            if (!stack.isEmpty()) p.drop(stack, false); // no room left: drop the rest, as a crafting table does
            return copy;
        }
        // Grid or player inventory → network (falls back to the player inventory for grid items).
        StorageNetwork n = net();
        if (n == null) return ItemStack.EMPTY;
        ItemStack rest = n.insert(stack);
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
    }

    // ------------------------------------------------------------------ client
    void clientEntries(List<StorageNetwork.Entry> l) {
        entries = l;
        revision++;
    }

    public void sendClick(ItemStack proto, int action) {
        PacketDistributor.sendToServer(new Payloads.Click(containerId, proto, action));
    }
}
