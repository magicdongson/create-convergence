package dev.convergence.nexus.compat;

import com.sorted.api.SortedProtection;
import com.sorted.api.SortedStorage;
import com.sorted.client.SortedClient;
import com.sorted.client.gui.SortButtonWidget;
import dev.convergence.nexus.Locks;
import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.NexusMenu;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.fml.ModList;

/**
 * Sorted does all sorting, storing and taking. This tells it which slots are backpack storage, both in Nexus and in
 * Backpacked's own screen, which slots are locked, and where its buttons go. Loaded only when Sorted is installed.
 */
public final class SortedCompat {
    private SortedCompat() {}

    public static void register() {
        SortedProtection.register(Nexus.ID, slot -> {
            var p = Minecraft.getInstance().player;
            return p != null && Locks.locked(p, slot) ? SortedProtection.LOCKED : null;
        });
        SortedStorage.register("nexus:nexus", i -> menu() instanceof NexusMenu m && m.inOpenPack(i) && m.slots.get(i).isActive());
        if (ModList.get().isLoaded("backpacked")) SortedStorage.register("backpacked:backpack", Packs::storage);
    }

    private static AbstractContainerMenu menu() {
        var p = Minecraft.getInstance().player;
        return p == null ? null : p.containerMenu;
    }

    private static final class Packs {
        /** Only unlocked storage slots; augment slots and slots that still have to be bought are left out. */
        static boolean storage(int i) {
            var m = menu();
            return m != null && i < m.slots.size() && m.slots.get(i) instanceof com.mrcrayfish.backpacked.inventory.container.slot.BackpackSlot s && s.isUnlocked();
        }
    }

    /** Name of the button's own sprite, such as sort_container. */
    private static String kind(AbstractWidget w) {
        try {
            var f = SortButtonWidget.class.getDeclaredField("icon");
            f.setAccessible(true);
            String s = String.valueOf(f.get(w));
            return s.substring(s.lastIndexOf('/') + 1);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return "";
        }
    }

    /** Backpack buttons on the left, inventory buttons on the right. Without an open backpack, storing and taking means nearby chests. */
    public static void arrange(List<AbstractWidget> buttons, boolean pack, int x, int y) {
        for (AbstractWidget w : buttons) {
            String k = kind(w);
            int dx = switch (k) {
                case "sort_container" -> pack ? 6 : -1;
                case "quick_dump" -> pack ? 24 : -1;
                case "quick_empty" -> pack ? 42 : -1;
                case "quick_stack" -> 118;
                case "quick_fill" -> 136;
                case "sort_inventory" -> 154;
                default -> k.contains("search") ? 100 : -1;
            };
            w.visible = dx >= 0;
            w.setWidth(16);
            w.setHeight(16);
            w.setPosition(x + Math.max(dx, 0), y);
            if (k.equals("quick_stack") || k.equals("quick_fill"))
                w.setTooltip(Tooltip.create(Component.translatable("sorted.button." + k.replace("_", "") + (pack ? "" : ".nearby"))));
        }
    }

    /** Sorted takes the whole menu for a chest, so its nearby actions have to be started by hand when no backpack is open. */
    public static boolean click(AbstractContainerScreen<?> screen, List<AbstractWidget> buttons, boolean pack, double mx, double my, int button) {
        if (pack || button > 1) return false;
        for (AbstractWidget w : buttons) {
            String k = kind(w);
            if (!w.visible || !k.equals("quick_stack") && !k.equals("quick_fill") || !w.isMouseOver(mx, my)) continue;
            int mode = button == 1 || AbstractContainerScreen.hasControlDown() ? 2 : AbstractContainerScreen.hasShiftDown() ? 1 : 0;
            w.playDownSound(Minecraft.getInstance().getSoundManager());
            if (k.equals("quick_fill")) SortedClient.startNearbyQuickFill(mode);
            else if (screen.getMenu().getCarried().isEmpty()) SortedClient.startNearbyQuickStack(mode);
            else SortedClient.startNearbyQuickStackHeld(screen, mode == 1);
            return true;
        }
        return false;
    }

    public static String icon(AbstractWidget w) {
        return switch (kind(w)) {
            case "sort_container", "sort_inventory" -> "sort";
            case "quick_stack" -> "deposit";
            case "quick_empty" -> "deposit_all";
            case "quick_fill" -> "take";
            case "quick_dump" -> "take_all";
            default -> "search";
        };
    }
}
