package dev.convergence.nexus.module;

import dev.convergence.nexus.NexusMenu;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Chests and everything else that only holds items. As with animals, the storage's own menu is made as always and lives on behind
 * the page, so what fits, who may use it and what happens when it closes stay the decision of the game or the mod it is from.
 */
public final class StorageModule implements SlotModule {
    /** Menus with nothing but slots. Exactly these classes: one built on top of them may have buttons that a page would hide. */
    private static final Set<String> MENUS = Set.of(
            "net.minecraft.world.inventory.ChestMenu",
            "net.minecraft.world.inventory.ShulkerBoxMenu",
            "net.minecraft.world.inventory.HopperMenu",
            "net.minecraft.world.inventory.DispenserMenu",
            "xfacthd.framedblocks.common.menu.FramedStorageMenu",
            "blusunrize.immersiveengineering.common.gui.CrateMenu", // renaming one takes its own screen
            "blusunrize.immersiveengineering.common.gui.CrateEntityContainer",
            "com.klikli_dev.occultism.common.container.satchel.StorageSatchelContainer",
            "com.klikli_dev.occultism.common.container.satchel.RitualSatchelT1Container",
            "com.klikli_dev.occultism.common.container.satchel.RitualSatchelT2Container");

    private static final class Held {
        final ServerPlayer player;
        final AbstractContainerMenu menu;
        final List<Integer> slots = new ArrayList<>();
        final CompoundTag tag = new CompoundTag();

        Held(ServerPlayer player, AbstractContainerMenu menu) {
            this.player = player;
            this.menu = menu;
            int cols = 0, top = 0, max = 99;
            boolean boxes = true;
            for (int i = 0; i < menu.slots.size(); i++) {
                Slot s = menu.slots.get(i);
                if (s.container instanceof Inventory || !s.isActive()) continue;
                if (slots.isEmpty()) top = s.y;
                if (s.y == top) cols++;
                max = Math.min(max, s.getMaxStackSize());
                boxes &= s.mayPlace(new ItemStack(Items.SHULKER_BOX));
                slots.add(i);
            }
            tag.putInt("store", menu.containerId);
            tag.putInt("n", slots.size());
            tag.putInt("cols", Math.clamp(cols, 1, 9));
            tag.putInt("max", max);
            tag.putBoolean("boxes", boxes);
            BlockPos pos = pos(menu);
            if (pos != null) tag.putLong("pos", pos.asLong());
        }
    }

    /** Where the chest stands, for the item search; null for carts, bags and ender chests. */
    private static BlockPos pos(AbstractContainerMenu m) {
        Container c = m.slots.get(0).container;
        if (c instanceof CompoundContainer) c = net.neoforged.fml.util.ObfuscationReflectionHelper.getPrivateValue(CompoundContainer.class, (CompoundContainer) c, "container1");
        return c instanceof BlockEntity b ? b.getBlockPos() : null;
    }

    private static final Map<UUID, Held> HELD = new HashMap<>();
    private static final List<Runnable> LENT = new ArrayList<>();

    @Override public String id() { return "storage"; }

    public static boolean takes(AbstractContainerMenu m) { return m != null && MENUS.contains(m.getClass().getName()); }

    /** Server: the client asks to see the storage it was just sent as a Nexus page. */
    public static boolean adopt(ServerPlayer p) {
        AbstractContainerMenu m = p.containerMenu;
        if (!takes(m) || !Modules.active("storage")) return false;
        Held h = new Held(p, m);
        if (h.slots.isEmpty() || p.isSpectator() || !m.stillValid(p) || !m.getCarried().isEmpty()) return false;
        m.suppressRemoteUpdates(); // the client looks at the page now
        HELD.put(p.getUUID(), h);
        p.containerMenu = p.inventoryMenu; // the storage's menu is not closed: it lives on behind the page
        NexusMenu.open(p);
        if (!(p.containerMenu instanceof NexusMenu)) closeHeld(p);
        return true;
    }

    /** Server, every tick and after every click: satchels write what they hold into their item here. */
    public static void changed(ServerPlayer p) {
        Held h = HELD.get(p.getUUID());
        if (h != null) h.menu.broadcastChanges();
    }

    /** Server: false once the storage is gone or too far away; the page then closes as the storage's own screen would. */
    public static boolean stillValid(ServerPlayer p) {
        Held h = HELD.get(p.getUUID());
        return h == null || h.menu.stillValid(p);
    }

    private static void closeHeld(ServerPlayer p) {
        Held h = HELD.remove(p.getUUID());
        if (h == null) return;
        h.menu.broadcastChanges();
        h.menu.removed(p);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Close(p, h.menu));
    }

    @Override public void closed(ServerPlayer p) { closeHeld(p); }

    /**
     * Lids ask each player nearby whether the menu they have open is the chest's, every quarter of a second. While they ask,
     * whoever sees a storage in Nexus has the storage's own menu.
     */
    public static void lend(Level level) {
        takeBack();
        for (Held h : HELD.values()) {
            ServerPlayer p = h.player;
            if (p.level() != level || !(p.containerMenu instanceof NexusMenu page)) continue;
            p.containerMenu = h.menu;
            LENT.add(() -> p.containerMenu = page);
        }
    }

    public static void takeBack() {
        LENT.forEach(Runnable::run);
        LENT.clear();
    }

    /** Goes back to the storage's own menu; the client does the same with the screen it kept. */
    @Override
    public boolean action(ServerPlayer p, String kind, String group, CompoundTag data) {
        if (!kind.equals("store_original")) return false;
        Held h = HELD.remove(p.getUUID());
        if (h == null) return true;
        p.containerMenu.removed(p);
        p.containerMenu = h.menu;
        h.menu.resumeRemoteUpdates();
        h.menu.sendAllDataToRemote();
        return true;
    }

    @Override
    public CompoundTag describe(ServerPlayer p) {
        Held h = HELD.get(p.getUUID());
        return h == null ? new CompoundTag() : h.tag;
    }

    @Override
    public void addSlots(NexusMenu menu, Player p, CompoundTag desc) {
        if (!desc.contains("store")) return;
        Held h = p instanceof ServerPlayer ? HELD.get(p.getUUID()) : null;
        List<Slot> l = new ArrayList<>();
        for (int i = 0; i < desc.getInt("n"); i++)
            l.add(h != null ? new MountModule.Real(h.menu.slots.get(h.slots.get(i))) : new Cell(desc.getInt("max"), desc.getBoolean("boxes")));
        menu.store = desc.getInt("store");
        menu.storePos = desc.contains("pos") ? BlockPos.of(desc.getLong("pos")) : null;
        menu.storeCols = Math.clamp(desc.getInt("cols"), 1, 9);
        menu.addGroup(NexusMenu.G_STORE, l);
    }

    /** Client: stands for one place. The server puts things right if something does not fit. */
    private static final class Cell extends Slot {
        private final int max;
        private final boolean boxes;
        Cell(int max, boolean boxes) { super(new SimpleContainer(1), 0, 0, 0); this.max = max; this.boxes = boxes; }
        @Override public int getMaxStackSize() { return max; }
        @Override public boolean mayPlace(ItemStack s) { return boxes || s.getItem().canFitInsideContainerItems(); }
    }
}
