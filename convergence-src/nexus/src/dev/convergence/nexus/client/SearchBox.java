package dev.convergence.nexus.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** A search box with a small X at its right end while something is written in it. */
public final class SearchBox extends EditBox {
    private static final int X = 10;

    public SearchBox(Font font, int x, int y, int w, int h, Component name) { super(font, x, y, w, h, name); }

    public boolean overX(double mx, double my) {
        return visible && !getValue().isEmpty() && Ui.in(mx, my, getX() + getWidth() - X - 2, getY() + 1, X + 1, getHeight() - 2);
    }

    /** The text ends before the X. */
    @Override public int getInnerWidth() { return super.getInnerWidth() - (getValue().isEmpty() ? 0 : X); }

    @Override
    public void renderWidget(GuiGraphics g, int mx, int my, float partial) {
        super.renderWidget(g, mx, my, partial);
        if (!visible || getValue().isEmpty()) return;
        g.pose().pushPose();
        g.pose().translate(getX() + getWidth() - X - 1, getY() + (getHeight() - 8) / 2f, 0);
        g.pose().scale(0.5f, 0.5f, 1f);
        Ui.icon(g, "cross", 0, 0, overX(mx, my) ? 0xFFD9B56A : 0xFFB9B2A6); // the box is black in every theme
        g.pose().popPose();
    }

    /** Like a click into the box: what is typed next goes on in it. */
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!active || button != 0 || !overX(mx, my)) return super.mouseClicked(mx, my, button);
        setValue("");
        playDownSound(Minecraft.getInstance().getSoundManager());
        return true;
    }
}
