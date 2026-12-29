package dev.convergence.packpolish;

import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import dev.obscuria.tooltips.client.TooltipState;
import dev.obscuria.tooltips.client.tooltip.layout.TooltipLayout;
import dev.obscuria.tooltips.config.ClientConfig;
import java.util.List;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.joml.Vector2i;

/** Obscure Tooltips draws item tooltips. Here every other hover box gets its panel and frame, and an item its durability. */
public final class Tooltips {
    /** A tooltip without an item: no header, only the look. */
    public static final class Plain extends TooltipState {
        final int size;
        Plain(int size) { super(ItemStack.EMPTY); this.size = size; }
    }

    public static final TooltipLayout<Plain> PLAIN = new TooltipLayout<>() {
        @Override public MapCodec<? extends TooltipLayout<?>> codec() { return null; }
        @Override public Plain extractState(ItemStack stack) { return new Plain(0); }
        @Override public List<ClientTooltipComponent> processPreWrap(Plain s, List<ClientTooltipComponent> l, Font f) { return l; }
        @Override public List<ClientTooltipComponent> processPostWrap(Plain s, List<ClientTooltipComponent> l, Font f) { return l; }
    };

    private static Plain last;

    static void init() { NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Tooltips::noDouble); }

    /** The state is kept while the same box is shown: a new one every frame would throw the scrolling back to the top. */
    public static Plain plain(List<ClientTooltipComponent> lines) {
        int size = lines.size();
        for (ClientTooltipComponent c : lines) size = size * 31 + c.getHeight();
        if (last == null || last.size != size) last = new Plain(size);
        return last;
    }

    public static boolean on() { return ClientConfig.ENABLED.get(); }

    /** Panel and frame for code that draws a hover box by itself. The bounds are those of the text, as in vanilla. */
    public static void box(GuiGraphics g, int x, int y, int w, int h, int z, float alpha) {
        if (last == null) last = new Plain(0);
        Vector2i at = new Vector2i(x, y);
        g.flush();
        g.setColor(1, 1, 1, alpha);
        g.pose().pushPose();
        g.pose().translate(0, 0, z - 2);
        last.renderPanel(g, at, w, h);
        g.flush();
        g.pose().translate(0, 0, 1);
        last.renderFrame(g, at, w, h);
        g.pose().popPose();
        g.flush();
        g.setColor(1, 1, 1, 1);
    }

    private static boolean tank(ItemStack s) { return s.getItem() instanceof BacktankItem; }

    /** The bar that goes below the header, or null for things that do not wear out. */
    public static ClientTooltipComponent bar(ItemStack s, List<ClientTooltipComponent> lines, Font font) {
        boolean air = tank(s);
        if (!air && !s.isDamageableItem()) return null;
        int max = air ? BacktankUtil.maxAir(s) : s.getMaxDamage(), left = air ? BacktankUtil.getAir(s) : max - s.getDamageValue();
        if (max <= 0) return null;
        int widest = 0;
        for (ClientTooltipComponent c : lines) widest = Math.max(widest, c.getWidth(font));
        return new Bar(Mth.clamp(left, 0, max), max, Mth.clamp(widest, 90, 150), air);
    }

    /** With the bar there, the same number as a line of text is one too many. */
    private static void noDouble(ItemTooltipEvent e) {
        if (!on() || !e.getItemStack().isDamageableItem()) return;
        e.getToolTip().removeIf(c -> c.getContents() instanceof TranslatableContents t && (t.getKey().equals("item.durability") || t.getKey().equals("tooltip.whitenoise.durability")));
    }

    private record Bar(int left, int max, int width, boolean air) implements ClientTooltipComponent {
        private String text() { return left + " / " + max; }
        @Override public int getHeight() { return 12; }
        @Override public int getWidth(Font font) { return width; }

        @Override public void renderImage(Font font, int x, int y, GuiGraphics g) {
            float part = (float) left / max;
            // green over yellow to red; compressed air is blue
            int hue = air ? Mth.hsvToRgb(0.55F, 0.45F, 0.9F) : Mth.hsvToRgb(part / 3, 0.6F, 0.85F), colour = 0xFF000000 | hue;
            int end = width - font.width(text()) - 5, full = end - 2, fill = left == 0 ? 0 : Math.max(1, Math.round(full * part));
            g.fill(x, y + 2, x + end, y + 7, 0xFF000000);
            g.fill(x + 1, y + 3, x + 1 + full, y + 6, 0xFF2A2A2A);
            g.fill(x + 1, y + 3, x + 1 + fill, y + 6, colour);
            g.fill(x + 1, y + 3, x + 1 + fill, y + 4, 0xFF000000 | brighter(hue));
            g.drawString(font, text(), x + end + 5, y + 1, colour);
        }

        private static int brighter(int c) { return (c >> 16 & 255) + 255 >> 1 << 16 | (c >> 8 & 255) + 255 >> 1 << 8 | (c & 255) + 255 >> 1; }
    }
}
