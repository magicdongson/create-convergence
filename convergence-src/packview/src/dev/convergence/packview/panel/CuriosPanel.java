package dev.convergence.packview.panel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/** Equipped curios, read from the client copy of the Curios inventory (synced by Curios itself). */
public final class CuriosPanel extends Panel {
    private record Entry(ItemStack stack, String slot) {}
    private final List<Entry> items = new ArrayList<>();

    public CuriosPanel() { super("curios"); }

    @Override
    public boolean refresh(Player p) {
        items.clear();
        ICuriosItemHandler inv = CuriosApi.getCuriosInventory(p).orElse(null);
        if (inv == null) return false;
        for (Map.Entry<String, ICurioStacksHandler> e : inv.getCurios().entrySet()) {
            ICurioStacksHandler h = e.getValue();
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStacks().getStackInSlot(i);
                if (!s.isEmpty()) items.add(new Entry(s, e.getKey()));
            }
        }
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
            slot(g, sx, sy, false);
            g.renderItem(en.stack, sx + 1, sy + 1);
            g.renderItemDecorations(f, en.stack, sx + 1, sy + 1);
            if (in(mx, my, sx, sy, SLOT, SLOT)) {
                List<Component> extra = new ArrayList<>();
                extra.add(Component.translatable("curios.identifier." + en.slot).withStyle(ChatFormatting.DARK_GRAY));
                tip.item(en.stack, extra);
            }
        }
    }
}
