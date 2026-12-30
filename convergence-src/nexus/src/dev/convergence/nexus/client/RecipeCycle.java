package dev.convergence.nexus.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

/** What the items in a grid can become, and the small button that goes from one to the next. The server has the last word, see {@link dev.convergence.nexus.RecipeChoice}. */
public final class RecipeCycle {
    public record Option(RecipeHolder<CraftingRecipe> recipe, ItemStack out) {}

    static final int H = 12;
    private static final int LISTED = 8;
    private static List<ItemStack> grid = List.of();
    private static List<Option> found = List.of();
    private static RecipeManager from;
    private static int count = -1;

    private RecipeCycle() {}

    static void reloaded() { from = null; }

    /** Every different result of these items. Which of them the game takes by itself is up to the server, whose order can be another one. Looked up once per change of the grid. */
    public static List<Option> results(List<ItemStack> cells, int w, int h) {
        var level = Minecraft.getInstance().level;
        if (level == null || cells.stream().allMatch(ItemStack::isEmpty)) return List.of();
        RecipeManager m = level.getRecipeManager();
        boolean same = m == from && cells.size() == grid.size();
        for (int i = 0; same && i < cells.size(); i++) same = ItemStack.isSameItemSameComponents(cells.get(i), grid.get(i));
        if (same) return found;
        from = m;
        grid = cells.stream().map(ItemStack::copy).toList();
        CraftingInput in = CraftingInput.of(w, h, grid);
        List<Option> l = new ArrayList<>();
        for (RecipeHolder<CraftingRecipe> r : m.getAllRecipesFor(RecipeType.CRAFTING)) {
            try {
                if (!r.value().matches(in, level)) continue;
                ItemStack out = r.value().assemble(in, level.registryAccess());
                if (!out.isEmpty() && l.stream().noneMatch(o -> ItemStack.matches(o.out, out))) l.add(new Option(r, out));
            } catch (RuntimeException e) {
                dev.convergence.nexus.Nexus.LOG.debug("Nexus: recipe {} cannot be tried", r.id());
            }
        }
        return found = List.copyOf(l);
    }

    /** Which option lies in the result slot, or -1 if the server decided on something else. */
    public static int at(List<Option> l, ItemStack shown) {
        for (int i = 0; i < l.size(); i++) if (ItemStack.matches(l.get(i).out, shown)) return i;
        return -1;
    }

    /** The arrows and "2/3". Theme colours, or white on the game's own button. */
    static void face(GuiGraphics g, int x, int y, int w, int at, int n, int color) {
        var font = Minecraft.getInstance().font;
        String s = at + 1 + "/" + n;
        float scale = Math.min(0.8f, (w - 14f) / font.width(s));
        g.pose().pushPose();
        g.pose().translate(x + (w - 9 - font.width(s) * scale) / 2, y + 2, 0);
        g.pose().pushPose();
        g.pose().scale(0.5f, 0.5f, 1f);
        Ui.icon(g, "rotate", 0, 0, color);
        g.pose().popPose();
        g.pose().translate(9, 4.5f - 4 * scale, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    /** All choices with the present one marked. {@code can}: those there are items for, or null if that goes without saying. */
    static List<Component> tip(String title, List<Component> names, int at, List<Boolean> can) {
        List<Component> l = new ArrayList<>();
        l.add(Component.translatable(title, at + 1, names.size()));
        int from = Math.clamp(at - LISTED / 2, 0, Math.max(0, names.size() - LISTED));
        if (from > 0) l.add(Component.literal("  ...").withStyle(ChatFormatting.DARK_GRAY));
        for (int i = from; i < Math.min(names.size(), from + LISTED); i++) {
            var c = Component.literal(i == at ? "\u2192 " : "  ").append(names.get(i));
            if (can != null && !can.get(i)) c.append(" ").append(Component.translatable("nexus.cycle.missing"));
            l.add(c.withStyle(i == at ? ChatFormatting.GOLD : can == null || can.get(i) ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY));
        }
        if (from + LISTED < names.size()) l.add(Component.literal("  ...").withStyle(ChatFormatting.DARK_GRAY));
        l.add(Component.translatable("nexus.cycle.hint").withStyle(ChatFormatting.DARK_GRAY));
        return l;
    }

    static Component name(ItemStack s) { return s.getCount() > 1 ? Component.literal(s.getCount() + " ").append(s.getHoverName()) : s.getHoverName(); }
}
