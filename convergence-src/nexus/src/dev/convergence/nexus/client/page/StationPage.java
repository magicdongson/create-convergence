package dev.convergence.nexus.client.page;

import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.client.NexusClient;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.module.StationModule;
import dev.convergence.nexus.module.StationModule.Kind;
import dev.convergence.nexus.net.Net;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** A furnace that was opened: its slots, how far it is, its fire, and below them what it can make of the things in the inventory. */
public final class StationPage extends Page {
    private record Made(RecipeHolder<? extends AbstractCookingRecipe> recipe, ItemStack out, ItemStack from) {}
    private final NexusMenu menu;
    private final Kind kind;
    private List<Made> made = List.of();
    private int signature, row;

    public StationPage(NexusMenu menu) { super(NexusMenu.G_STATION); this.menu = menu; this.kind = menu.stationKind; }

    private static Component t(String k, Object... a) { return Component.translatable(k, a); }
    private static Component hint(String k, Object... a) { return t(k, a).copy().withStyle(ChatFormatting.GRAY); }
    private static Component gold(String k) { return t(k).copy().withStyle(ChatFormatting.GOLD); }

    @Override public String view() { return id; }
    @Override public String icon() { return "flame"; }
    /** Immersive Engineering gives its screens no name; the block's is taken. */
    @Override public Component title() {
        Component c = NexusClient.storageTitle(); Kind k = kind;
        if (c != null && !c.getString().isBlank() || k == null) return c;
        String block = switch (k) { case IE_ALLOY -> "alloy_smelter"; case IE_COKE -> "coke_oven"; case IE_BLAST -> "blast_furnace"; default -> null; };
        return block == null ? t("nexus.tab.station") : Component.translatable("block.immersiveengineering." + block);
    }

    private int top() { return y + (h >= 84 ? 12 : 0); }
    /** From the coordinates of the station's own screen to the page. */
    private int px(int ownX) { return x + ownX - 7; }
    private int py(int ownY) { return top() + ownY - 16; }
    private int stripY() { return y + h - 18; }

    private int n(int i) { return i < menu.stationData.length ? menu.stationData[i] : 0; }
    /** Immersive Engineering counts both down and names them the other way round. */
    private boolean ie() { return kind == Kind.IE_ALLOY || kind == Kind.IE_BLAST; }
    private int done() {
        return switch (kind) {
            case IE_ALLOY, IE_BLAST -> n(2) > 0 && n(3) > 0 ? n(2) - n(3) : 0;
            case IE_COKE -> n(1) > 0 ? n(0) - n(1) : 0;
            case ALLOY_FORGE, COOKING_POT -> n(0);
            case BREWING -> n(0) > 0 ? 400 - n(0) : 0;
            default -> n(2);
        };
    }
    private int whole() { return switch (kind) { case IE_ALLOY, IE_BLAST -> n(2); case IE_COKE -> n(0); case ALLOY_FORGE, COOKING_POT -> n(1); case BREWING -> 400; default -> n(3); }; }
    private int fire() { return switch (kind) { case IE_ALLOY, IE_BLAST -> n(1); case ALLOY_FORGE -> n(2); case BREWING -> n(1); case COOKING_POT -> n(4); case IE_COKE -> 0; default -> n(0); }; }
    private int fuel() { return switch (kind) { case IE_ALLOY, IE_BLAST -> n(0); case ALLOY_FORGE -> n(3); case BREWING -> 20; case COOKING_POT -> 1; case IE_COKE -> 0; default -> n(1); }; }
    private static float part(int a, int b) { return b <= 0 ? 0 : Math.clamp((float) a / b, 0f, 1f); }

    /** For tests. */
    public int[] progress() { return new int[]{done(), whole(), fire(), fuel()}; }
    public int offers() { return made.size(); }
    public int[] offerAt(int i) { return new int[]{x + i * 18 + 9, stripY() + 9}; }

    private int[] arrowAt() {
        return switch (kind) {
            case END_SMELTER -> new int[]{px(94), py(34)};
            case ALLOY_FORGE -> new int[]{px(91), py(17)};
            case COOKING_POT -> new int[]{px(90), py(25)};
            case IE_ALLOY -> new int[]{px(87), py(35)};
            case IE_BLAST -> new int[]{px(78), py(35)};
            case IE_COKE -> new int[]{px(51), py(35)};
            case BREWING -> new int[]{px(106), py(26)};
            default -> new int[]{px(81), py(34)};
        };
    }
    private int[] flameAt() {
        return switch (kind) {
            case ALLOY_FORGE -> new int[]{px(93), py(35)};
            case COOKING_POT -> new int[]{px(48), py(54)};
            case BREWING -> new int[]{px(17), py(36)};
            case IE_ALLOY, IE_BLAST -> new int[]{px(52), py(35)};
            default -> new int[]{px(56), py(35)};
        };
    }

    @Override
    public void place(NexusScreen s) {
        NexusMenu.Group g = menu.group(id);
        if (g == null) return;
        for (int i = g.start(); i < g.end(); i++) {
            Slot l = menu.slots.get(i);
            if (l instanceof StationModule.Cell c) s.pos(i, px(c.ownX - 1), py(c.ownY - 1));
        }
    }

    @Override
    public void tick(NexusScreen s) {
        if (kind.recipes == null) return;
        List<ItemStack> have = new ArrayList<>();
        for (String g : List.of(NexusMenu.G_MAIN, NexusMenu.G_HOTBAR)) for (Slot l : menu.slotsOf(g)) {
            if (!l.hasItem() || l instanceof NexusMenu.InventorySlot i && i.locked()) continue;
            if (have.stream().noneMatch(o -> ItemStack.isSameItemSameComponents(o, l.getItem()))) have.add(l.getItem().copy());
        }
        int now = 1;
        for (ItemStack i : have) now += ItemStack.hashItemAndComponents(i);
        if (now == signature) return;
        signature = now;
        var level = Minecraft.getInstance().level;
        List<Made> l = new ArrayList<>();
        for (var r : level.getRecipeManager().getAllRecipesFor(kind.recipes)) {
            var in = r.value().getIngredients().get(0);
            ItemStack out = r.value().getResultItem(level.registryAccess());
            if (out.isEmpty()) continue;
            for (ItemStack i : have) if (in.test(i)) {
                if (l.stream().noneMatch(m -> ItemStack.isSameItemSameComponents(m.out, out) && ItemStack.isSameItemSameComponents(m.from, i))) l.add(new Made(r, out, i));
                break;
            }
        }
        l.sort((a, b) -> dev.convergence.nexus.client.NexusScreen.byType(a.out, b.out));
        made = l;
        row = Math.min(row, lastRow());
    }

    private int lastRow() { return Math.max(0, (made.size() + 8) / 9 - 1); }

    /** The recipes do not reach into the station's own slots where the window is very low. */
    private boolean strip() { return kind.recipes != null && stripY() >= py(53 - 1) + 18; }

    @Override
    public void draw(NexusScreen s, GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
        if (top() > y) Ui.label(g, title(), x, y, w, Ui.text());
        int[] a = arrowAt(), f = flameAt();
        float far = part(done(), whole());
        arrow(g, a[0], a[1], far);
        boolean emi = ModList.get().isLoaded("emi") && Emi.has(kind.category);
        if (Ui.in(mx, my, a[0], a[1], 24, 17)) {
            List<Component> l = new ArrayList<>();
            l.add(t("nexus.station.progress", Math.round(far * 100)));
            if (done() > 0 && whole() > done()) l.add(hint("nexus.station.left", time(whole() - done())));
            if (emi) l.add(gold("nexus.station.recipes"));
            tip.lines = l;
        }
        if (kind != Kind.IE_COKE) {
            float heat = part(fire(), fuel());
            flame(g, f[0], f[1], kind == Kind.COOKING_POT ? fire() : heat);
            if (Ui.in(mx, my, f[0], f[1], 16, 16)) tip.lines = switch (kind) {
                case COOKING_POT -> List.of(t("farmersdelight.container.cooking_pot." + (fire() > 0 ? "heated" : "not_heated")));
                case BREWING -> List.of(t("nexus.station.blaze", fire(), 20));
                default -> fire() > 0 ? List.of(t("nexus.station.fire"), hint("nexus.station.left", time(fire()))) : kind == Kind.END_SMELTER ? List.of(t("nexus.station.cold"), hint("nexus.station.strong")) : List.of(t("nexus.station.cold"));
            };
        }
        if (kind == Kind.IE_COKE) tank(g, mx, my, tip);
        if (kind == Kind.IE_BLAST && n(4) + n(5) > 0) Ui.label(g, t("nexus.station.preheaters", n(4) + n(5)), px(8), py(35), 42, Ui.good());
        if (kind == Kind.COOKING_POT) Pot.served(s, menu, tip);
        if (!strip()) return;
        if (made.isEmpty()) { Ui.label(g, t("nexus.station.none"), x + 2, stripY() + 5, w - 4, Ui.dim()); return; }
        for (int i = row * 9; i < Math.min(made.size(), row * 9 + 9); i++) {
            Made m = made.get(i);
            int sx = x + i % 9 * 18, sy = stripY();
            boolean hover = Ui.in(mx, my, sx, sy, 18, 18);
            Ui.button(g, sx, sy, 18, 18, false, hover);
            g.renderItem(m.out, sx + 1, sy + 1);
            if (m.out.getCount() > 1) Ui.corner(g, Integer.toString(m.out.getCount()), sx + 17, sy + 17, 0xFFFFFFFF);
            if (!hover) continue;
            tip.item = m.out;
            List<Component> l = new ArrayList<>(List.of(hint("nexus.station.from", m.from.getHoverName(), time(m.recipe.value().getCookingTime())), gold("nexus.station.one"), gold("nexus.station.all")));
            if (lastRow() > 0) l.add(hint("nexus.station.more", row + 1, lastRow() + 1));
            tip.lines = l;
        }
    }

    private static String time(int ticks) { int s = Math.max(1, Math.round(ticks / 20f)); return s < 60 ? s + " s" : s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60; }

    private static void shape(GuiGraphics g, int ax, int ay, int color) {
        g.fill(ax, ay + 6, ax + 14, ay + 11, color);
        for (int i = 0; i < 9; i++) g.fill(ax + 14 + i, ay + i, ax + 15 + i, ay + 17 - i, color);
    }

    private static void arrow(GuiGraphics g, int ax, int ay, float far) {
        shape(g, ax, ay, Ui.glass() ? 0x50FFFFFF : Ui.dark() ? 0xFF3A3733 : 0xFF8B8B8B);
        if (far <= 0) return;
        g.enableScissor(ax, ay, ax + Math.max(1, Math.round(23 * far)), ay + 17);
        shape(g, ax, ay, Ui.accent());
        g.disableScissor();
    }

    private static void flame(GuiGraphics g, int fx, int fy, float heat) {
        Ui.icon(g, "flame", fx, fy, Ui.glass() ? 0xFF9AA0A6 : Ui.dark() ? 0xFF3A3733 : 0xFF8B8B8B);
        if (heat <= 0) return;
        g.enableScissor(fx, fy + 15 - Math.max(1, Math.round(14 * Math.min(1, heat))), fx + 16, fy + 16);
        Ui.icon(g, "flame", fx, fy, 0xFFE8913A);
        g.disableScissor();
    }

    private void tank(GuiGraphics g, int mx, int my, PageBuilder.Tip tip) {
        int tx = px(129), ty = py(19), most = 12000, has = n(4);
        g.fill(tx - 1, ty - 1, tx + 17, ty + 49, Ui.glass() ? 0x90000000 : 0xFF050506);
        g.fill(tx, ty, tx + 16, ty + 48, Ui.glass() ? 0x40FFFFFF : 0xFF2A2A2D);
        var fluid = has > 0 ? BuiltInRegistries.FLUID.byId(n(5)) : null;
        if (fluid != null) {
            var look = net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.of(fluid);
            var sprite = Minecraft.getInstance().getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(look.getStillTexture());
            int c = look.getTintColor(), high = Math.max(1, Math.round(48 * part(has, most)));
            g.enableScissor(tx, ty + 48 - high, tx + 16, ty + 48);
            for (int i = 0; i < 3; i++) g.blit(tx, ty + i * 16, 0, 16, 16, sprite, (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f);
            g.disableScissor();
        }
        if (Ui.in(mx, my, tx - 1, ty - 1, 18, 50)) tip.lines = List.of(fluid == null ? t("nexus.station.empty") : new FluidStack(fluid, 1).getHoverName(), hint("nexus.station.tank", String.format("%,d", has), String.format("%,d", most)));
    }

    @Override
    public boolean scroll(NexusScreen s, double delta) {
        int to = Math.clamp(row - (long) Math.signum(delta), 0, lastRow());
        boolean moved = to != row;
        row = to;
        return moved;
    }

    @Override
    public boolean click(NexusScreen s, double mx, double my, int button) {
        int[] a = arrowAt();
        if (button == 0 && Ui.in(mx, my, a[0], a[1], 24, 17) && ModList.get().isLoaded("emi") && Emi.has(kind.category)) { Ui.click(); Emi.show(kind.category); return true; }
        if (!strip() || button > 1 || !Ui.in(mx, my, x, stripY(), 162, 18) || !menu.getCarried().isEmpty()) return false;
        int i = row * 9 + (int) (mx - x) / 18;
        if (i >= made.size()) return false;
        Ui.click();
        if (button == 1) { if (ModList.get().isLoaded("emi")) Emi.recipe(made.get(i).out); return true; }
        CompoundTag d = new CompoundTag();
        d.putString("id", made.get(i).recipe.id().toString());
        d.putBoolean("most", Screen.hasShiftDown());
        PacketDistributor.sendToServer(new Net.Data(menu.containerId, "station_fill", id, d));
        return true;
    }

    private static final class Emi {
        private static dev.emi.emi.api.recipe.EmiRecipeCategory of(String id) {
            for (var c : dev.emi.emi.api.EmiApi.getRecipeManager().getCategories()) if (c.getId().toString().equals(id)) return c;
            return null;
        }
        static boolean has(String id) { return of(id) != null; }
        static void show(String id) { dev.emi.emi.api.EmiApi.displayRecipeCategory(of(id)); }
        static void recipe(ItemStack s) { dev.emi.emi.api.EmiApi.displayRecipes(dev.emi.emi.api.stack.EmiStack.of(s)); }
    }

    /** What the meal in the pot is served in: the pot's own screen says it too. */
    private static final class Pot {
        static void served(NexusScreen s, NexusMenu menu, PageBuilder.Tip tip) {
            var g = menu.group(NexusMenu.G_STATION);
            if (g == null || g.size() < 7 || !(StationModule.own(menu) instanceof vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu pot)) return;
            Slot meal = menu.slots.get(g.start() + 6);
            if (s.getSlotUnderMouse() != meal || !meal.hasItem() || !menu.getCarried().isEmpty()) return;
            ItemStack in = pot.blockEntity.getContainer();
            tip.item = meal.getItem();
            tip.lines = in.isEmpty() ? List.of() : List.of(hint("farmersdelight.container.cooking_pot.served_on", in.getHoverName()));
        }
    }
}
