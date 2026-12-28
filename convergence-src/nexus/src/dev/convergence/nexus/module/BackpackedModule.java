package dev.convergence.nexus.module;

import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.Config;
import com.mrcrayfish.backpacked.common.CostModel;
import com.mrcrayfish.backpacked.common.PaymentItem;
import com.mrcrayfish.backpacked.common.augment.Augment;
import com.mrcrayfish.backpacked.common.augment.AugmentType;
import com.mrcrayfish.backpacked.common.augment.Augments;
import com.mrcrayfish.backpacked.common.augment.SavedAugments;
import com.mrcrayfish.backpacked.common.augment.data.Recall;
import com.mrcrayfish.backpacked.common.augment.impl.RecallAugment;
import com.mrcrayfish.backpacked.common.backpack.UnlockableSlots;
import com.mrcrayfish.backpacked.core.ModDataComponents;
import com.mrcrayfish.backpacked.core.ModRegistries;
import com.mrcrayfish.backpacked.inventory.BackpackInventory;
import com.mrcrayfish.backpacked.inventory.BackpackedInventoryAccess;
import com.mrcrayfish.backpacked.inventory.ManagementInventory;
import com.mrcrayfish.backpacked.inventory.container.BackpackManagementMenu;
import com.mrcrayfish.backpacked.inventory.container.UnlockableController;
import com.mrcrayfish.backpacked.inventory.container.slot.BackpackSlot;
import com.mrcrayfish.backpacked.inventory.container.slot.UnlockableSlot;
import com.mrcrayfish.backpacked.item.BackpackItem;
import com.mrcrayfish.backpacked.network.Network;
import com.mrcrayfish.backpacked.network.message.MessageResponseShelfKey;
import dev.convergence.nexus.NexusMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Backpacked: the equip slots and one page per equipped backpack. The server slots sit directly on Backpacked's live
 * BackpackInventory, the same object its own screen, hoppers and augments use, so there is never a second copy of the items.
 * They are Backpacked's own UnlockableSlots, which makes its unlock packet work in this menu too.
 */
public final class BackpackedModule implements SlotModule {
    private static final ResourceLocation EMPTY_SLOT = ResourceLocation.fromNamespaceAndPath("backpacked", "item/empty_backpack_slot");

    @Override public String id() { return "backpacked"; }

    private static BackpackInventory inventory(Player p, int i) { return ((BackpackedInventoryAccess) p).backpacked$GetBackpackInventory(i); }

    private static Tag write(UnlockableSlots s) { return UnlockableSlots.CODEC.encodeStart(NbtOps.INSTANCE, s).getOrThrow(); }

    private static UnlockableSlots read(CompoundTag t) {
        if (t.getBoolean("all")) return UnlockableSlots.ALL;
        return UnlockableSlots.CODEC.parse(NbtOps.INSTANCE, t.get("open")).getOrThrow();
    }

    private static void writeOpen(CompoundTag t, UnlockableSlots s) {
        if (s == null || s.getMaxSlots() == -1) t.putBoolean("all", true); else t.put("open", write(s));
    }

    private final Kept kept = new Kept();

    @Override
    public CompoundTag describe(ServerPlayer p) {
        int max = ManagementInventory.getMaxEquipable();
        List<Object> from = new ArrayList<>();
        from.add(BackpackHelper.getBackpackUnlockableSlots(p)); // Backpacked makes a new one for every change
        for (int i = 0; i < max; i++) {
            BackpackInventory inv = inventory(p, i);
            from.add(inv);
            if (inv == null) continue;
            var item = inv.getBackpackStack().getItem();
            from.add(item);
            if (item instanceof BackpackItem b) { from.add(b.getColumnCount()); from.add(b.getRowCount()); from.add(b.getUnlockableSlots(inv.getBackpackStack())); }
        }
        return kept.get(p, from, () -> describeNow(p));
    }

    @Override public void closed(ServerPlayer p) { kept.forget(p); }

    private static CompoundTag describeNow(ServerPlayer p) {
        CompoundTag d = new CompoundTag();
        int max = ManagementInventory.getMaxEquipable();
        d.putInt("max", max);
        writeOpen(d, BackpackHelper.getBackpackUnlockableSlots(p));
        ListTag packs = new ListTag();
        for (int i = 0; i < max; i++) {
            BackpackInventory inv = inventory(p, i);
            if (inv == null || !(inv.getBackpackStack().getItem() instanceof BackpackItem item)) continue;
            CompoundTag t = new CompoundTag();
            t.putInt("i", i);
            t.putInt("cols", item.getColumnCount());
            t.putInt("rows", item.getRowCount());
            t.putInt("obj", System.identityHashCode(inv)); // swapping two alike backpacks must still rebuild the slots
            writeOpen(t, item.getUnlockableSlots(inv.getBackpackStack()));
            packs.add(t);
        }
        d.put("packs", packs);
        return d;
    }

    @Override
    public void addSlots(NexusMenu menu, Player p, CompoundTag d) {
        int max = d.getInt("max");
        Container equip = p instanceof ServerPlayer sp ? new ManagementInventory(sp) : new SimpleContainer(max);
        UnlockableController ec = new BackpackManagementMenu.ManagementUnlockableController(read(d), List.of(p.getInventory()));
        List<Slot> es = new ArrayList<>();
        for (int i = 0; i < max; i++)
            es.add(new UnlockableSlot(ec, equip, i, 0, 0).setIcon(EMPTY_SLOT).setPredicate(s -> s.getItem() instanceof BackpackItem));
        menu.addGroup(NexusMenu.G_PACK_EQUIP, es);
        for (Tag tag : d.getList("packs", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) tag;
            int index = t.getInt("i"), size = t.getInt("cols") * t.getInt("rows");
            Container c = p instanceof ServerPlayer ? inventory(p, index) : new SimpleContainer(size);
            UnlockableController pc = new PackController(c, read(t), List.of(p.getInventory(), c));
            List<Slot> ps = new ArrayList<>();
            for (int i = 0; i < size; i++) ps.add(new BackpackSlot(pc, c, i, 0, 0));
            menu.addGroup(NexusMenu.G_PACK + index, ps);
        }
    }

    @Override
    public void flush(ServerPlayer p) {
        for (int i = 0; i < ManagementInventory.getMaxEquipable(); i++) {
            BackpackInventory inv = inventory(p, i);
            if (inv != null) inv.saveItemsToStack();
        }
    }

    /**
     * What Backpacked's own screen can do besides moving items. Its server handlers only accept its own menu, so the same steps
     * are taken here through its public classes, with the same checks.
     */
    @Override
    public boolean action(ServerPlayer p, String kind, String group, CompoundTag d) {
        if (!group.startsWith(NexusMenu.G_PACK) || !kind.startsWith("pack_")) return false;
        int index = Integer.parseInt(group.substring(NexusMenu.G_PACK.length()));
        ItemStack stack = BackpackHelper.getBackpackStack(p, index);
        BackpackInventory inv = inventory(p, index);
        if (stack.isEmpty() || inv == null) return true;
        if (kind.equals("pack_looks")) {
            CompoundTag all = new CompoundTag();
            com.mrcrayfish.backpacked.data.unlock.UnlockManager.getTracker(p).ifPresent(t -> {
                for (var look : com.mrcrayfish.backpacked.common.backpack.BackpackManager.instance().getBackpacks()) {
                    if (t.isUnlocked(look.getId())) continue;
                    t.getProgressTracker(look.getId()).ifPresent(x -> {
                        CompoundTag c = new CompoundTag();
                        c.putString("text", Component.Serializer.toJson(x.getDisplayComponent(), p.registryAccess()));
                        c.putDouble("done", x.getCompletionProgress());
                        all.put(look.getId().toString(), c);
                    });
                }
            });
            dev.convergence.nexus.net.Net.toPlayer(p, new dev.convergence.nexus.net.Net.Looks(menu(p), all));
            return true;
        }
        if (kind.equals("pack_name")) {
            String name = StringUtil.filterText(d.getString("name")).trim();
            if (name.length() > 50) return true;
            if (name.isEmpty()) stack.remove(DataComponents.CUSTOM_NAME); else stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
            inv.setChanged();
            return true;
        }
        int n = d.getInt("pos");
        if (n < 0 || n >= bayCount(stack)) return true;
        Augments.Position pos = Augments.Position.values()[n];
        BayController bays = new BayController(stack, List.of(p.getInventory(), inv));
        if (kind.equals("pack_bay")) {
            if (!bays.isSlotUnlocked(n) && bays.handleUnlockSlot(p, n)) inv.setChanged();
            return true;
        }
        if (!bays.isSlotUnlocked(n)) return true;
        Augments all = Augments.get(stack);
        Augment<?> now = all.getAugment(pos);
        switch (kind) {
            case "pack_state" -> Augments.set(stack, all.setState(pos, d.getBoolean("on")));
            case "pack_augment" -> {
                ResourceLocation id = ResourceLocation.tryParse(d.getString("type"));
                AugmentType<?> type = id == null ? null : (AugmentType<?>) ModRegistries.AUGMENT_TYPES.getValue(id);
                if (type == null || Config.getDisabledAugments().contains(type.id()) || !type.isEmpty() && uses(all, type)) return true;
                SavedAugments saved = SavedAugments.get(stack);
                Augment<?> next = saved.getSavedOrCreateDefault(type);
                if (next.equals(now)) return true;
                if (now.type() != next.type()) saved = saved.add(now);
                SavedAugments.set(stack, saved.remove(next));
                Augments.set(stack, all.setAugment(pos, next));
            }
            case "pack_options" -> {
                Augment<?> next = Augment.CODEC.parse(p.registryAccess().createSerializationContext(NbtOps.INSTANCE), d.get("augment")).result().orElse(null);
                if (next == null || next.type() != now.type()) return true;
                next = next.onUpdate(p, now);
                if (!next.equals(now)) Augments.set(stack, all.setAugment(pos, next));
            }
            case "pack_shelf" -> {
                boolean valid = false;
                if (now instanceof RecallAugment r && r.shelfKey().isPresent()) {
                    var key = r.shelfKey().get();
                    var level = p.server.getLevel(key.level());
                    valid = level != null && ((Recall.Access) level).backpacked$getRecall().isShelfAtBlockPos(BlockPos.of(key.position()));
                }
                boolean answer = valid;
                Network.getPlay().sendToPlayer(() -> p, new MessageResponseShelfKey(index, pos, answer));
                return true;
            }
            default -> { return true; }
        }
        inv.setChanged();
        return true;
    }

    private static int menu(ServerPlayer p) { return p.containerMenu.containerId; }

    public static int bayCount(ItemStack stack) {
        int max = BackpackHelper.getUnlockableAugmentBays(stack).getMaxSlots();
        return max < 0 ? 4 : Math.min(max, 4);
    }

    public static boolean uses(Augments all, AugmentType<?> type) {
        for (Augments.Position p : Augments.Position.values()) if (all.getAugment(p).type() == type) return true;
        return false;
    }

    /** Augment bays of one backpack, with Backpacked's prices. Used by both sides; only the server pays and unlocks. */
    public static final class BayController extends UnlockableController {
        private final ItemStack stack;
        private final List<Container> payment;

        public BayController(ItemStack stack, List<Container> payment) {
            super(BackpackHelper.getUnlockableAugmentBays(stack));
            this.stack = stack;
            this.payment = payment;
        }

        @Override public Optional<UnlockableSlots> getSlots(Player p) { return Optional.ofNullable(BackpackHelper.getUnlockableAugmentBays(stack)); }
        @Override public void setSlots(Player p, UnlockableSlots s) { stack.set(ModDataComponents.UNLOCKABLE_AUGMENT_BAYS.get(), s); }
        @Override public CostModel getCostModel() { return Config.BACKPACK.augmentBays.unlockCost; }
        @Override public PaymentItem getPaymentItem() { return Config.getAugmentBayPaymentItem(); }
        @Override public List<Container> getPaymentContainers() { return payment; }
        @Override public boolean allowsUnlockToken() { return Config.BACKPACK.augmentBays.allowUnlockingUsingUnlockToken.get(); }
    }

    /** Same rules as the private controller in Backpacked's own menu: costs, payment and tokens come from its config. */
    private static final class PackController extends UnlockableController {
        private final Container container;
        private final List<Container> payment;

        PackController(Container c, UnlockableSlots open, List<Container> payment) {
            super(open);
            this.container = c;
            this.payment = payment;
        }

        @Override public Optional<UnlockableSlots> getSlots(Player p) {
            return container instanceof BackpackInventory b && !b.getBackpackStack().isEmpty()
                    ? Optional.ofNullable(b.getBackpackStack().get(ModDataComponents.UNLOCKABLE_SLOTS.get())) : Optional.empty();
        }

        @Override public void setSlots(Player p, UnlockableSlots s) {
            if (container instanceof BackpackInventory b && !b.getBackpackStack().isEmpty()) {
                b.getBackpackStack().set(ModDataComponents.UNLOCKABLE_SLOTS.get(), s);
                b.setChanged();
            }
        }

        @Override public CostModel getCostModel() { return Config.BACKPACK.inventory.slots.unlockCost; }
        @Override public PaymentItem getPaymentItem() { return Config.getInventoryPaymentItem(); }
        @Override public List<Container> getPaymentContainers() { return payment; }
        @Override public boolean allowsUnlockToken() { return Config.BACKPACK.inventory.slots.allowUnlockingUsingUnlockToken.get(); }
    }
}
