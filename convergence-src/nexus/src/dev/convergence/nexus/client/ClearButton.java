package dev.convergence.nexus.client;

import dev.convergence.nexus.GridClear;
import dev.convergence.nexus.net.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** "Clear Items" beside the recipe book's button of the vanilla inventory and the crafting table. */
final class ClearButton extends Button {
    private final AbstractContainerScreen<?> screen;
    private final int dx, dy;

    private ClearButton(AbstractContainerScreen<?> screen, int dx, int dy) {
        super(0, 0, 20, 18, Component.translatable("nexus.craft.clear"), b -> PacketDistributor.sendToServer(new Net.ClearGrid(screen.getMenu().containerId)), DEFAULT_NARRATION);
        this.screen = screen;
        this.dx = dx;
        this.dy = dy;
        setTooltip(Tooltip.create(Component.translatable("nexus.craft.clear").append("\n").append(Component.translatable("nexus.craft.clear.hint").withStyle(net.minecraft.ChatFormatting.GRAY))));
        follow();
    }

    static void add(ScreenEvent.Init.Post e) {
        var con = Minecraft.getInstance().getConnection();
        if (con == null || !con.hasChannel(Net.ClearGrid.TYPE)) return;
        if (e.getScreen() instanceof InventoryScreen s && GridClear.knows(s.getMenu())) e.addListener(new ClearButton(s, 126, 61));
        else if (e.getScreen() instanceof CraftingScreen s && GridClear.knows(s.getMenu())) e.addListener(new ClearButton(s, 5, 54));
    }

    /** The recipe book moves the window sideways. */
    private void follow() { setPosition(screen.getGuiLeft() + dx, screen.getGuiTop() + dy); }

    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
        follow();
        active = GridClear.holds(screen.getMenu());
        super.renderWidget(g, mx, my, partial);
        g.pose().pushPose();
        g.pose().translate(getX() + 5, getY() + 4, 0);
        g.pose().scale(0.625f, 0.625f, 1f);
        Ui.icon(g, "deposit", 0, 0, active ? 0xFFFFFFFF : 0xFF8A8A8A);
        g.pose().popPose();
    }

    @Override public void renderString(GuiGraphics g, net.minecraft.client.gui.Font f, int color) {}
}
