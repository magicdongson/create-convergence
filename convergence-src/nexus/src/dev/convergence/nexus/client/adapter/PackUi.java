package dev.convergence.nexus.client.adapter;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.neoforged.fml.ModList;

/** Client calls into Backpacked. The nested class is only loaded when Backpacked is installed. */
public final class PackUi {
    private static final boolean ON = ModList.get().isLoaded("backpacked");

    private PackUi() {}

    public static List<Component> unlockTip(Slot s) { return ON ? Impl.unlockTip(s) : null; }
    /** Whether this is a slot that has to be bought, and is not yet: 0 no such slot, 1 open, 2 locked. */
    public static int lock(Slot s) { return ON ? Impl.lock(s) : 0; }
    public static boolean unlock(Slot s) { return ON && Impl.unlock(s); }
    public static void openOriginal(int index) { if (ON) Impl.openOriginal(index); }

    /** The backpack pane, or null without Backpacked. */
    public static Pane pane(dev.convergence.nexus.NexusMenu menu) { return ON ? Impl.pane(menu) : null; }

    public interface Pane {
        void place(int index, int x, int y, int w, int h);
        void draw(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float partial, dev.convergence.nexus.client.page.PageBuilder.Tip tip);
        boolean click(double mx, double my, int button);
        /** The bar beside its list, or null. */
        dev.convergence.nexus.client.Bar bar();
        void scroll(double dy);
        /** Whether a list lies here that is longer than its place. */
        boolean pullable(double mx, double my);
        boolean key(int key, int scan, int mods);
        boolean type(char c, int mods);
        void commit();
        /** The open popup, which then gets all input, or null. */
        net.minecraft.client.gui.components.events.ContainerEventHandler popup();
        void drawPopup(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float partial);
    }

    /** Page to open instead of this screen, or null to leave it alone. Shelves and other players' backpacks are left alone. */
    public static String replacement(net.minecraft.client.gui.screens.Screen s) { return ON ? Impl.replacement(s) : null; }
    public static boolean isOpenKey(int key, int scan) { return ON && Impl.isOpenKey(key, scan); }

    private static final class Impl {
        static Pane pane(dev.convergence.nexus.NexusMenu menu) { return new PackPane(menu); }

        static String replacement(net.minecraft.client.gui.screens.Screen s) {
            if (s instanceof com.mrcrayfish.backpacked.client.gui.screen.inventory.BackpackManagementScreen) return "equipment";
            if (!(s instanceof com.mrcrayfish.backpacked.client.gui.screen.inventory.BackpackScreen b)) return null;
            var m = b.getMenu();
            return m.isOwner() && m.getBackpackIndex() >= 0 ? dev.convergence.nexus.NexusMenu.G_PACK + m.getBackpackIndex() : null;
        }

        static boolean isOpenKey(int key, int scan) { return com.mrcrayfish.backpacked.client.Keys.KEY_BACKPACK.matches(key, scan); }

        static net.minecraft.world.entity.player.Player player() { return net.minecraft.client.Minecraft.getInstance().player; }

        static int lock(Slot s) { return s instanceof com.mrcrayfish.backpacked.inventory.container.slot.UnlockableSlot u ? u.isUnlocked() ? 1 : 2 : 0; }

        static List<Component> unlockTip(Slot s) {
            if (!(s instanceof com.mrcrayfish.backpacked.inventory.container.slot.UnlockableSlot u)) return null;
            boolean can = u.canAffordToUnlock(player(), 1);
            boolean xp = u.getPaymentType() == com.mrcrayfish.backpacked.common.PaymentType.EXPERIENCE;
            return List.of(Component.translatable("nexus.pack.locked"),
                    Component.translatable(xp ? "nexus.pack.cost.levels" : "nexus.pack.cost.items", u.getNextUnlockCost(1))
                            .withStyle(can ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.RED));
        }

        /** The same message Backpacked's screen sends. Its server handler checks the price and the slot. */
        static boolean unlock(Slot s) {
            if (!(s instanceof com.mrcrayfish.backpacked.inventory.container.slot.UnlockableSlot u) || !u.canAffordToUnlock(player(), 1)) return false;
            com.mrcrayfish.backpacked.network.Network.getPlay().sendToServer(
                    new com.mrcrayfish.backpacked.network.message.MessageUnlockSlot(List.of(s.index)));
            return true;
        }

        static void openOriginal(int index) {
            dev.convergence.nexus.client.NexusClient.wantOriginal = true;
            dev.convergence.nexus.client.NexusClient.startTrip();
            com.mrcrayfish.backpacked.network.Network.getPlay().sendToServer(new com.mrcrayfish.backpacked.network.message.MessageOpenBackpack(index));
        }
    }

}
