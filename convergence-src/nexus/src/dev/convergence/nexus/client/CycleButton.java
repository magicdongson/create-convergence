package dev.convergence.nexus.client;

import dev.convergence.nexus.net.Net;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** The recipe button under the result of the other crafting screens. It is there only while the items in the grid give more than one thing. */
public final class CycleButton extends Button {
    private static final int W = 28;
    /** Menus whose server side asks {@link dev.convergence.nexus.RecipeChoice}, by class or by a class they extend. */
    private static final Set<String> KNOWN = Set.of("dev.convergence.terminal.TerminalMenu", "blusunrize.immersiveengineering.common.gui.CraftingTableMenu",
            "com.klikli_dev.occultism.common.container.storage.StorageControllerContainerBase", "com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench",
            "com.hollingsworth.arsnouveau.client.container.CraftingTerminalMenu");

    private final AbstractContainerScreen<?> screen;
    private List<RecipeCycle.Option> options = List.of();
    private List<RecipeCycle.Option> told = List.of();
    private int at = -1, toldAt = -1, want = -1;
    private long wantUntil;

    private CycleButton(AbstractContainerScreen<?> screen) {
        super(0, 0, W, RecipeCycle.H, CommonComponents.EMPTY, b -> {}, DEFAULT_NARRATION);
        this.screen = screen;
        look();
    }

    private static boolean knows(AbstractContainerMenu m) {
        if (m.getClass() == InventoryMenu.class || m.getClass() == CraftingMenu.class) return true;
        for (Class<?> c = m.getClass(); c != null; c = c.getSuperclass()) if (KNOWN.contains(c.getName())) return true;
        return false;
    }

    static void add(ScreenEvent.Init.Post e) {
        var con = Minecraft.getInstance().getConnection();
        if (con != null && con.hasChannel(Net.Choose.TYPE) && e.getScreen() instanceof AbstractContainerScreen<?> s && !(s instanceof NexusScreen) && knows(s.getMenu())) e.addListener(new CycleButton(s));
    }

    /** Before each picture and before each click: a button that must not be there takes no clicks and no focus either. */
    private void look() {
        CraftingContainer grid = null;
        Slot out = null;
        for (Slot s : screen.getMenu().slots) {
            if (grid == null && s.container instanceof CraftingContainer c) grid = c;
            if (out == null && s.container instanceof ResultContainer && s.isActive()) out = s;
        }
        options = List.of();
        at = -1;
        if (grid != null && out != null) {
            setPosition(screen.getGuiLeft() + out.x + 8 - W / 2, screen.getGuiTop() + out.y + 21);
            // Thaumaturge counts its crystals and the wand as part of the grid, behind the nine cells
            List<RecipeCycle.Option> l = RecipeCycle.results(grid.getItems().subList(0, grid.getWidth() * grid.getHeight()), grid.getWidth(), grid.getHeight());
            int now = l.size() < 2 ? -1 : RecipeCycle.at(l, out.getItem());
            if (now >= 0) { options = l; at = now; }
        }
        if (want == at || want >= options.size() || net.minecraft.Util.getMillis() > wantUntil) want = -1;
        active = at >= 0;
        if (!active) { setTooltip(null); told = List.of(); toldAt = -1; if (isFocused()) setFocused(false); return; }
        int shown = want >= 0 ? want : at;
        if (told == options && toldAt == shown) return;
        told = options;
        toldAt = shown;
        setTooltip(Tooltip.create(ComponentUtils.formatList(RecipeCycle.tip("nexus.cycle.results", options.stream().map(o -> RecipeCycle.name(o.out())).toList(), shown, null), Component.literal("\n"))));
    }

    public boolean there() { look(); return active; }
    public ItemStack chosen() { return at < 0 ? ItemStack.EMPTY : options.get(at).out(); }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        look();
        if (!active || button > 1 || !isMouseOver(mx, my)) return false;
        step(button == 0 ? 1 : -1);
        playDownSound(Minecraft.getInstance().getSoundManager());
        return true;
    }

    @Override public void onPress() { look(); if (active) step(1); }

    private void step(int d) {
        want = Math.floorMod((want >= 0 ? want : at) + d, options.size());
        wantUntil = net.minecraft.Util.getMillis() + 1000;
        PacketDistributor.sendToServer(new Net.Choose(screen.getMenu().containerId, options.get(want).recipe().id()));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
        look();
        if (!active) return;
        // a dark plate of its own: the game's button is too busy at this size for the number to be read
        boolean lit = isHoveredOrFocused();
        g.fill(getX(), getY(), getX() + W, getY() + RecipeCycle.H, lit ? 0xFFD9B56A : 0xFF6B6459);
        g.fill(getX() + 1, getY() + 1, getX() + W - 1, getY() + RecipeCycle.H - 1, 0xFF14120F);
        RecipeCycle.face(g, getX(), getY(), W, want >= 0 ? want : at, options.size(), lit ? 0xFFFFE2A0 : 0xFFE6DFD2);
    }

    @Override public void renderString(GuiGraphics g, net.minecraft.client.gui.Font f, int color) {}
}
