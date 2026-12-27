package dev.convergence.terminal.client;

import dev.convergence.terminal.Payloads;
import dev.convergence.terminal.Stats;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** How full the storage is, as a thin bar: green, then yellow, then red. The numbers are in its tooltip. */
public final class CapacityBar {
    private CapacityBar() {}

    public static void draw(GuiGraphics g, Stats s, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF1B1712);
        if (s.most() == 0) return;
        int color = 0xFF000000 | Mth.hsvToRgb((1 - s.full()) / 3f, 0.75f, 0.85f);
        g.fill(x, y, x + Math.max(s.stored() > 0 ? 1 : 0, Math.round(w * s.full())), y + h, color);
        // items that do not stack take a whole place each: when places are what runs out, that is shown too
        float places = (float) s.used() / s.places();
        if (places > s.full()) { int at = x + Math.min(w - 1, Math.round(w * places)); g.fill(at, y, at + 1, y + h, 0xFFE8D9B0); }
    }

    private static Component line(String key, long n) { return Component.translatable("brassterminal.capacity." + key, String.format("%,d", n)).withStyle(ChatFormatting.GRAY); }

    public static List<Component> tip(Stats s) {
        return List.of(Component.translatable("brassterminal.capacity", Mth.floor(s.full() * 100)).withStyle(ChatFormatting.GOLD), line("stored", s.stored()), line("free", s.free()), line("most", s.most()),
                Component.translatable("brassterminal.capacity.places", String.format("%,d", s.used()), String.format("%,d", s.places()), s.storages()).withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("brassterminal.capacity.hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    public static boolean on() { return ClientSetup.capacity(); }

    // ---- Create's Stock Keeper ----

    private static int asked;

    static void stockKeeper(ScreenEvent.Render.Post e) {
        if (!(e.getScreen() instanceof StockKeeperRequestScreen s) || !on()) return;
        var con = Minecraft.getInstance().getConnection();
        if (con == null || !con.hasChannel(Payloads.StockAsk.TYPE)) return;
        int id = s.getMenu().containerId, now = Minecraft.getInstance().player.tickCount;
        var known = Payloads.stock;
        boolean here = known != null && known.containerId() == id;
        if (Math.abs(now - asked) >= (here ? 40 : 10)) { asked = now; PacketDistributor.sendToServer(new Payloads.StockAsk(id)); }
        if (!here || known.stats().places() == 0) return;
        int w = 120, x = s.getGuiLeft() + (s.getXSize() - w) / 2, y = Math.max(2, s.getGuiTop() - 7);
        var g = e.getGuiGraphics();
        g.fill(x - 1, y - 1, x + w + 1, y + 4, 0xFF6B5433);
        draw(g, known.stats(), x, y, w, 3);
        if (e.getMouseX() >= x - 2 && e.getMouseX() < x + w + 2 && e.getMouseY() >= y - 3 && e.getMouseY() < y + 6)
            g.renderComponentTooltip(Minecraft.getInstance().font, tip(known.stats()), e.getMouseX(), e.getMouseY() + 24); // below: the bar is at the top of the window
    }
}
