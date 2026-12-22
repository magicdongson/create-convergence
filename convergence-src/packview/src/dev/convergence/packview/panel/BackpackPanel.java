package dev.convergence.packview.panel;

import com.mrcrayfish.backpacked.BackpackHelper;
import com.mrcrayfish.backpacked.network.Network;
import com.mrcrayfish.backpacked.network.message.MessageOpenBackpack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Equipped Backpacked backpacks. Clicking one sends Backpacked's own MessageOpenBackpack, the same message its
 *  "open backpack" key sends; the server checks the backpack is really equipped. */
public final class BackpackPanel extends Panel {
    private record Entry(ItemStack stack, int index) {}
    private final List<Entry> items = new ArrayList<>();
    private int selected = -1;

    public BackpackPanel() { super("backpack"); }

    @Override
    public boolean refresh(Player p) {
        items.clear();
        List<ItemStack> all = BackpackHelper.getBackpacks(p);
        for (int i = 0; i < all.size(); i++) {
            if (!all.get(i).isEmpty()) items.add(new Entry(all.get(i), i));
        }
        try { selected = BackpackHelper.getSelectedBackpackIndex(p); } catch (Throwable t) { selected = -1; }
        return true;
    }

    @Override
    public int bodyHeight() { return items.isEmpty() ? 10 : rows(items.size()) * SLOT; }

    @Override
    public void renderBody(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
        if (items.isEmpty()) {
            g.drawString(f, Component.translatable("packview.none"), x + 1, y + 1, TEXT_DIM, false);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            int sx = x + (i % COLS) * SLOT, sy = y + (i / COLS) * SLOT;
            Entry en = items.get(i);
            boolean hover = in(mx, my, sx, sy, SLOT, SLOT);
            slot(g, sx, sy, hover || (items.size() > 1 && en.index == selected));
            g.renderItem(en.stack, sx + 1, sy + 1);
            if (hover) {
                List<Component> extra = new ArrayList<>();
                extra.add(Component.translatable("packview.backpack.open").withStyle(ChatFormatting.GOLD));
                tip.item(en.stack, extra);
            }
        }
    }

    @Override
    public boolean click(int x, int y, double mx, double my) {
        for (int i = 0; i < items.size(); i++) {
            int sx = x + (i % COLS) * SLOT, sy = y + (i / COLS) * SLOT;
            if (in(mx, my, sx, sy, SLOT, SLOT)) {
                Network.getPlay().sendToServer(new MessageOpenBackpack(items.get(i).index));
                return true;
            }
        }
        return false;
    }
}
