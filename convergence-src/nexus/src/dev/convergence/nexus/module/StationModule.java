package dev.convergence.nexus.module;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Furnaces of every kind. As with storage, the station's own menu is made as always and lives on behind the page: what fits where, what a shift-click does, the experience that
 * comes with the result and who may use it stay the decision of the game or the mod it is from. The page gets its slots and the numbers that menu would send to its own screen.
 */
public final class StationModule implements SlotModule {
    /** Exactly these menus: all there is to them are slots and numbers. recipes: what the one input takes, for the list of what can be made now. */
    public enum Kind {
        FURNACE("net.minecraft.world.inventory.FurnaceMenu", RecipeType.SMELTING, "minecraft:smelting"),
        BLAST("net.minecraft.world.inventory.BlastFurnaceMenu", RecipeType.BLASTING, "minecraft:blasting"),
        SMOKER("net.minecraft.world.inventory.SmokerMenu", RecipeType.SMOKING, "minecraft:smoking"),
        BREWING("net.minecraft.world.inventory.BrewingStandMenu", null, "minecraft:brewing"),
        END_SMELTER("org.betterx.betterend.client.gui.EndStoneSmelterMenu", RecipeType.BLASTING, "betterend:alloying"),
        ALLOY_FORGE("com.molybdenum.alloyed.common.screen.ForgeMenu", null, "alloyed:forging"),
        COOKING_POT("vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu", null, "farmersdelight:cooking"),
        IE_ALLOY("blusunrize.immersiveengineering.common.gui.AlloySmelterMenu", null, "immersiveengineering:alloy"),
        IE_BLAST("blusunrize.immersiveengineering.common.gui.BlastFurnaceMenu", null, "immersiveengineering:blast_furnace"),
        IE_COKE("blusunrize.immersiveengineering.common.gui.CokeOvenMenu", null, "immersiveengineering:coke_oven");

        public final String menu, category;
        public final RecipeType<? extends AbstractCookingRecipe> recipes;

        Kind(String menu, RecipeType<? extends AbstractCookingRecipe> recipes, String category) { this.menu = menu; this.recipes = recipes; this.category = category; }

        static Kind of(AbstractContainerMenu m) {
            if (m != null) for (Kind k : values()) if (k.menu.equals(m.getClass().getName())) return k;
            return null;
        }
    }

    private static final class Held {
        final AbstractContainerMenu menu;
        final Kind kind;
        final List<Integer> slots = new ArrayList<>();
        final CompoundTag tag = new CompoundTag();
        int[] sent;

        Held(AbstractContainerMenu menu, Kind kind) {
            this.menu = menu;
            this.kind = kind;
            for (int i = 0; i < menu.slots.size(); i++) if (!(menu.slots.get(i).container instanceof Inventory)) slots.add(i);
            tag.putInt("station", menu.containerId);
            tag.putInt("kind", kind.ordinal());
            tag.putInt("n", slots.size());
        }

        /** What the menu would send to its screen, and what Immersive Engineering and Farmer's Delight have beside that. */
        int[] numbers() {
            List<DataSlot> l = ObfuscationReflectionHelper.getPrivateValue(AbstractContainerMenu.class, menu, "dataSlots");
            int[] out = new int[6]; // none of them has more than four, and the other two stand behind those
            for (int i = 0; i < Math.min(4, l.size()); i++) out[i] = l.get(i).get();
            int n = 4;
            try {
                switch (kind) {
                    case IE_BLAST -> { out[n] = on("leftHeater"); out[n + 1] = on("rightHeater"); }
                    case IE_COKE -> { FluidTank t = (FluidTank) menu.getClass().getField("tank").get(menu); out[n] = t.getFluidAmount(); out[n + 1] = BuiltInRegistries.FLUID.getId(t.getFluid().getFluid()); }
                    case COOKING_POT -> out[n] = (Boolean) menu.getClass().getMethod("isHeated").invoke(menu) ? 1 : 0;
                    default -> {}
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                dev.convergence.nexus.Nexus.LOG.debug("Nexus: {} tells less than it did: {}", kind, e.toString());
            }
            return out;
        }

        private int on(String field) throws ReflectiveOperationException {
            Object o = menu.getClass().getField(field).get(menu);
            var get = o.getClass().getMethod("get");
            get.setAccessible(true);
            return Boolean.TRUE.equals(get.invoke(o)) ? 1 : 0;
        }
    }

    private static final Map<UUID, Held> HELD = new HashMap<>();
    /** Client: the station's own menu, kept while it is shown here. */
    private static AbstractContainerMenu shown;

    @Override public String id() { return "stations"; }

    public static boolean takes(AbstractContainerMenu m) { return Kind.of(m) != null; }
    public static void hold(AbstractContainerMenu m) { shown = takes(m) ? m : null; }
    /** Client: the station's own menu behind this page, or null. */
    public static AbstractContainerMenu own(NexusMenu m) { return shown != null && shown.containerId == m.station ? shown : null; }

    @Override
    public boolean adopt(ServerPlayer p) {
        AbstractContainerMenu m = p.containerMenu;
        Kind k = Kind.of(m);
        if (k == null || p.isSpectator() || !m.stillValid(p) || !m.getCarried().isEmpty()) return false;
        Held h = new Held(m, k);
        m.suppressRemoteUpdates(); // the client looks at the page now
        HELD.put(p.getUUID(), h);
        p.containerMenu = p.inventoryMenu; // the station's menu is not closed: it lives on behind the page
        NexusMenu.open(p);
        if (!(p.containerMenu instanceof NexusMenu)) closed(p);
        return true;
    }

    @Override
    public void changed(ServerPlayer p) {
        Held h = HELD.get(p.getUUID());
        if (h == null) return;
        h.menu.broadcastChanges();
        int[] now = h.numbers();
        if (Arrays.equals(now, h.sent) || !(p.containerMenu instanceof NexusMenu n)) return;
        h.sent = now;
        Net.toPlayer(p, new Net.Station(n.containerId, now));
    }

    @Override public boolean stillValid(ServerPlayer p) { Held h = HELD.get(p.getUUID()); return h == null || h.menu.stillValid(p); }

    @Override
    public void closed(ServerPlayer p) {
        Held h = HELD.remove(p.getUUID());
        if (h == null) return;
        h.menu.removed(p);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Close(p, h.menu));
    }

    /**
     * A shift-click from the inventory: the station decides, by its own rule, whether this is fuel, an ingredient or nothing. Its rule for the rest (between hotbar and inventory)
     * is not asked: it knows nothing of locked slots, so for that moment it has no inventory to put things into.
     */
    @Override
    public ItemStack put(ServerPlayer p, ItemStack stack) {
        Held h = HELD.get(p.getUUID());
        if (h == null) return stack;
        Map<Integer, Slot> kept = new HashMap<>();
        int from = -1;
        for (int i = 0; i < h.menu.slots.size(); i++) {
            Slot s = h.menu.slots.get(i);
            if (!(s.container instanceof Inventory)) continue;
            kept.put(i, s);
            Slot none = new NexusMenu.DeadSlot();
            if (from < 0) {
                from = i;
                none = new Slot(new SimpleContainer(stack.copy()), 0, 0, 0) { @Override public boolean mayPlace(ItemStack x) { return false; } };
            }
            none.index = i;
            h.menu.slots.set(i, none);
        }
        try {
            for (int tries = 0; from >= 0 && tries < 9 && h.menu.slots.get(from).hasItem(); tries++) {
                int was = h.menu.slots.get(from).getItem().getCount();
                h.menu.quickMoveStack(p, from);
                if (h.menu.slots.get(from).getItem().getCount() == was) break;
            }
            return from < 0 ? stack : h.menu.slots.get(from).getItem().copy();
        } finally { kept.forEach(h.menu.slots::set); }
    }

    @Override
    public boolean action(ServerPlayer p, String kind, String group, CompoundTag data) {
        Held h = HELD.get(p.getUUID());
        if (kind.equals("station_fill")) {
            ResourceLocation id = ResourceLocation.tryParse(data.getString("id"));
            if (h == null || h.kind.recipes == null || id == null || !(p.containerMenu instanceof NexusMenu n)) return true;
            var r = p.server.getRecipeManager().byKey(id).orElse(null);
            if (r != null && r.value().getType() == h.kind.recipes) n.fillStation(r.value().getIngredients().get(0), data.getBoolean("most"));
            return true;
        }
        if (!kind.equals("station_original")) return false;
        if (HELD.remove(p.getUUID()) == null) return true;
        p.containerMenu.removed(p);
        p.containerMenu = h.menu;
        h.menu.resumeRemoteUpdates();
        h.menu.sendAllDataToRemote();
        if (h.kind.name().startsWith("IE_")) { // it tells its screen the heaters and the tank only when it opens or they change
            var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
            bus.post(new net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Close(p, h.menu));
            bus.post(new net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Open(p, h.menu));
        }
        return true;
    }

    @Override public CompoundTag describe(ServerPlayer p) { Held h = HELD.get(p.getUUID()); return h == null ? new CompoundTag() : h.tag; }

    @Override
    public void addSlots(NexusMenu menu, Player p, CompoundTag desc) {
        if (!desc.contains("station")) return;
        menu.station = desc.getInt("station");
        menu.stationKind = Kind.values()[Math.clamp(desc.getInt("kind"), 0, Kind.values().length - 1)];
        Held h = p instanceof ServerPlayer ? HELD.get(p.getUUID()) : null;
        List<Slot> own = new ArrayList<>(), l = new ArrayList<>();
        if (h == null && own(menu) != null) for (Slot s : shown.slots) if (!(s.container instanceof Inventory)) own.add(s);
        for (int i = 0; i < desc.getInt("n"); i++)
            l.add(h != null ? new MountModule.Real(h.menu.slots.get(h.slots.get(i))) : new Cell(i < own.size() ? own.get(i) : null));
        menu.addGroup(NexusMenu.G_STATION, l);
    }

    /** Client: one place of the station. What may go in is asked of the slot in the station's own menu. */
    public static final class Cell extends Slot {
        /** Where the station's own screen has it. */
        public final int ownX, ownY;
        private final Slot of;
        Cell(Slot of) { super(new SimpleContainer(1), 0, 0, 0); this.of = of; ownX = of == null ? 8 : of.x; ownY = of == null ? 17 : of.y; }
        @Override public int getMaxStackSize() { return of == null ? 64 : of.getMaxStackSize(); }
        @Override public int getMaxStackSize(ItemStack s) { return of == null || of instanceof net.neoforged.neoforge.items.SlotItemHandler ? super.getMaxStackSize(s) : of.getMaxStackSize(s); }
        @Override public boolean mayPlace(ItemStack s) { return of == null || of.mayPlace(s); }
        /** The pot shows its meal there, and it leaves by the bowl only. The other slots would look into their own menu, which is empty here. */
        @Override public boolean mayPickup(Player p) { return of == null || !of.getClass().getSimpleName().equals("CookingPotMealSlot"); }
        @Override public com.mojang.datafixers.util.Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            var icon = of == null ? null : of.getNoItemIcon();
            return icon != null && icon.getFirst().equals(InventoryMenu.BLOCK_ATLAS) ? icon : null;
        }
    }
}
