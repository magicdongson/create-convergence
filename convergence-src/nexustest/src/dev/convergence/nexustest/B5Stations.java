package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.client.Stations;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Brief 5: every workstation in the look of Nexus, and that it still works; the lists of Nexus pulled with the mouse. */
final class B5Stations {
    static final List<String> ALL = List.of("furnace", "blast_furnace", "smoker", "anvil", "smithing_table", "grindstone", "stonecutter", "cartography_table", "loom", "enchanting_table", "brewing_stand",
        "crafting_table", "crafter", "betterend:end_stone_smelter", "farmersdelight:cooking_pot", "alloyed:forge", "irons_spellbooks:arcane_anvil",
        "irons_spellbooks:inscription_table", "irons_spellbooks:scroll_forge", "legendarysurvivaloverhaul:sewing_table", "legendarysurvivaloverhaul:heater", "framedblocks:framing_saw",
        "framedblocks:powered_framing_saw", "aeronauticswinds:sail_loft");
    static BlockPos at;

    static void main() {
        create(); close();
        run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.STATIONS_HERE, false)); // as a page: B6Stations
        srv(p -> { p.setGameMode(GameType.SURVIVAL); at = p.blockPosition().offset(2, 0, 0); });
        if (System.getProperty("nexustest.part", "").equals("pull")) { pulls(); return; }
        if (System.getProperty("nexustest.part", "").equals("find")) { finds(); return; }
        for (String id : ALL) one(id);
        works();
        pulls();
    }

    static boolean stand(String id) {
        ResourceLocation key = ResourceLocation.parse(id);
        if (!BuiltInRegistries.BLOCK.containsKey(key)) { log("not here: " + id); return false; }
        srv(p -> { p.getInventory().clearContent(); p.level().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()); p.level().setBlockAndUpdate(at, BuiltInRegistries.BLOCK.get(key).defaultBlockState()); });
        sleep(250);
        srv(p -> p.gameMode.useItemOn(p, p.level(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        boolean ok = until(() -> mc.screen instanceof AbstractContainerScreen<?>, 3000);
        sleep(300);
        return ok;
    }

    static void one(String id) {
        if (!BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(id))) { log("not here: " + id); return; }
        if (!stand(id)) { check(id + " opens", false); return; }
        run(() -> { });
        boolean takes = client(() -> Stations.takes((AbstractContainerScreen<?>) mc.screen));
        hover(5, 5); shot("st_" + ResourceLocation.parse(id).getPath());
        check(id + " in the look of Nexus: " + client(() -> mc.screen.getClass().getName()), takes);
        close();
    }

    static void slot(int i, int b, ClickType t) { run(() -> mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, i, b, t, mc.player)); sleep(200); }

    static void works() {
        stand("furnace");
        srv(p -> { p.getInventory().setItem(9, item("raw_iron", 3)); p.getInventory().setItem(10, item("coal", 2)); p.containerMenu.broadcastChanges(); }); sleep(300);
        slot(3, 0, ClickType.QUICK_MOVE); slot(4, 0, ClickType.QUICK_MOVE); sleep(5000); shot("st_furnace_on"); sleep(6500);
        check("a furnace still smelts: " + server(p -> p.containerMenu.getSlot(2).getItem().toString()), server(p -> p.containerMenu.getSlot(2).getItem().getCount()) == 1);
        close();
        stand("anvil"); srv(p -> p.getInventory().clearContent());
        srv(p -> { p.giveExperienceLevels(20); p.getInventory().setItem(9, item("iron_sword", 1)); p.containerMenu.broadcastChanges(); }); sleep(300);
        slot(3, 0, ClickType.QUICK_MOVE);
        run(() -> { for (char c : "Vlad".toCharArray()) mc.screen.charTyped(c, 0); }); sleep(600); shot("st_anvil_on");
        slot(2, 0, ClickType.QUICK_MOVE);
        String named = server(p -> { for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) return s.getHoverName().getString(); return "nothing"; });
        check("an anvil still renames: " + named, named.contains("Vlad"));
        close();
        stand("stonecutter");
        srv(p -> { p.getInventory().setItem(9, item("stone", 4)); p.containerMenu.broadcastChanges(); }); sleep(300);
        slot(2, 0, ClickType.QUICK_MOVE); sleep(400);
        double[] c = client(() -> { var s = (AbstractContainerScreen<?>) mc.screen; return new double[]{s.getGuiLeft() + 60, s.getGuiTop() + 23}; });
        click(c[0], c[1], 0); sleep(400); shot("st_stonecutter_on");
        check("a stonecutter still cuts: " + server(p -> p.containerMenu.getSlot(1).getItem().toString()), server(p -> !p.containerMenu.getSlot(1).getItem().isEmpty()));
        close();
    }

    // ---- lists pulled with the mouse ----

    static void down(double x, double y) { hover(x, y); run(() -> mc.screen.mouseClicked(x, y, 0)); }
    static void move(double x, double y, double dy, int steps) { for (int i = 1; i <= steps; i++) { double at = y + dy * i / steps, d = dy / steps; run(() -> mc.screen.mouseDragged(x, at, 0, 0, d)); sleep(16); } }
    static void up(double x, double y) { run(() -> mc.screen.mouseReleased(x, y, 0)); }
    static int far() { return client(() -> nexus().recipesAt()); }

    private static Object field(String name) { try { var f = nexus().getClass().getDeclaredField(name); f.setAccessible(true); return f.get(nexus()); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
    private static int found() { return client(() -> { try { Object glide = field("foundGlide"); var m = nexus().getClass().getDeclaredMethod("foundMax"); m.setAccessible(true); var now = glide.getClass().getDeclaredMethod("now", int.class); now.setAccessible(true);
        return (int) Math.round(((Number) now.invoke(glide, (int) m.invoke(nexus()))).doubleValue()); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }

    /** The list of the search, pulled the same way. */
    static void finds() {
        srv(p -> { p.getInventory().clearContent(); int n = 0; for (var i : BuiltInRegistries.ITEM) if (n < 36 && BuiltInRegistries.ITEM.getKey(i).getNamespace().equals("minecraft") && i.getDescription().getString().contains("Stone")) p.getInventory().setItem(n++, new ItemStack(i)); });
        for (int scale : new int[]{1, 2, 3}) {
            run(() -> { mc.options.guiScale().set(scale); mc.resizeDisplay(); }); sleep(400);
            if (!open()) { check("Nexus opens at GUI scale " + scale, false); continue; }
            pane(1); sleep(400);
            run(() -> ((net.minecraft.client.gui.components.EditBox) field("search")).setValue("stone")); sleep(900);
            int n = client(() -> ((List<?>) field("found")).size());
            double x = client(() -> (double) ((net.minecraft.client.gui.components.EditBox) field("search")).getX() + 12), y = client(() -> (double) ((net.minecraft.client.gui.components.EditBox) field("search")).getY() + 70);
            down(x, y); move(x, y, -24, 6); int held = found(); sleep(200); /* held still, or it is a throw */ if (scale == 2) shot("b5_find_half"); up(x, -40); sleep(900); int rest = found();
            check("GUI " + scale + ": the search list of " + n + " follows: " + held + ", and stays when let go outside: " + rest, held >= 20 && held <= 24 && Math.abs(rest - held) <= 2);
            run(() -> mc.screen.mouseMoved(x, y + 60)); sleep(150);
            check("GUI " + scale + ": it does not follow any more and nothing was picked", found() == rest && client(() -> nexus() != null && ((net.minecraft.client.gui.components.EditBox) field("search")).getValue().equals("stone") && ((List<?>) field("found")).size() == n));
            close();
        }
        run(() -> { mc.options.guiScale().set(2); mc.resizeDisplay(); });
    }

    static void pulls() {
        srv(p -> { p.level().setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()); p.getInventory().clearContent(); p.getInventory().add(item("oak_log", 16)); });
        // every recipe, not only what can be made: a list long enough to pull
        run(() -> { try { var f = Class.forName("dev.convergence.nexus.client.RecipeBook").getDeclaredField("onlyReady"); f.setAccessible(true); f.setBoolean(null, false); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        for (int scale : new int[]{1, 2, 3}) {
            srv(p -> { p.getInventory().clearContent(); p.getInventory().add(item("oak_log", 16)); });
            run(() -> { mc.options.guiScale().set(scale); mc.resizeDisplay(); }); sleep(400);
            if (!open()) { check("Nexus opens at GUI scale " + scale, false); continue; }
            pane(2);
            sleep(1200); int[] c = client(() -> nexus().recipesPlace()); double[] p = {c[0] + 9, c[1] + 27};
            down(p[0], p[1]); move(p[0], p[1], -30, 3); int first = far(); up(p[0], p[1] - 30); if (first <= 0) p = null;
            if (p == null) { check("GUI " + scale + ": the recipes can be pulled", false); shot("b5_pull_none" + scale); close(); continue; }
            sleep(900);
            double x = p[0], y = p[1];
            down(x, y); move(x, y, 4000, 4); up(x, y); sleep(700);
            check("GUI " + scale + ": pulled down, they are at the top: " + far(), far() == 0);
            String was = server(q -> smenu(q).slots.stream().limit(10).map(s -> s.getItem().toString()).toList().toString());
            down(x, y); move(x, y, -50, 10); int held = far(); sleep(200);
            check("GUI " + scale + ": they follow the mouse: " + held, held >= 48 && held <= 52);
            if (scale == 2) shot("b5_pull_half");
            up(-50, -50); sleep(700); int rest = far();
            check("GUI " + scale + ": let go outside, held still, they stay: " + rest, Math.abs(rest - held) <= 2);
            run(() -> mc.screen.mouseMoved(x, y + 40)); sleep(200);
            check("GUI " + scale + ": and do not follow any more", far() == rest);
            String now = server(q -> smenu(q).slots.stream().limit(10).map(s -> s.getItem().toString()).toList().toString());
            check("GUI " + scale + ": nothing was chosen by pulling", was.equals(now));
            down(x, y); move(x, y, -60, 3); up(x, y - 60); sleep(900);
            check("GUI " + scale + ": thrown, they run on: " + rest + " -> " + far(), far() > rest + 60);
            int before = far();
            run(() -> mc.screen.mouseScrolled(x, y, 0, 1)); sleep(700);
            check("GUI " + scale + ": the wheel goes one row up: " + before + " -> " + far(), far() % 18 == 0 && far() < before && before - far() <= 18);
            down(x, y); move(x, y, 4000, 4); up(x, y); sleep(700);
            click(x, c[1] + 9, 0); sleep(600); // the first row: what can be made stands there
            String chosen = server(q -> smenu(q).slots.stream().limit(10).map(s -> s.getItem().toString()).toList().toString());
            check("GUI " + scale + ": a click without moving still chooses", !chosen.equals(was));
            // two recipes that all fit: a pull over them chooses nothing either
            srv(q -> { q.getInventory().clearContent(); smenu(q).slots.stream().limit(10).forEach(z -> { if (z.container instanceof net.minecraft.world.inventory.CraftingContainer) z.set(ItemStack.EMPTY); }); q.getInventory().add(item("oak_log", 16)); }); sleep(700);
            run(() -> mc.screen.mouseClicked(0, 0, 0)); run(() -> mc.screen.mouseReleased(0, 0, 0)); double tx = c[0] + 9, ty = c[1] + 9;
            boolean had = server(q -> smenu(q).slots.stream().anyMatch(z -> z.container instanceof net.minecraft.world.inventory.CraftingContainer && z.hasItem()));
            run(() -> { for (var w : mc.screen.children()) if (w instanceof net.minecraft.client.gui.components.EditBox e && e.isVisible()) e.setValue("oak wood"); }); sleep(500);
            down(tx, ty); move(tx, ty, -20, 4); up(tx, ty - 20); sleep(500);
            check("GUI " + scale + ": a pull over a short list chooses nothing", !had && server(q -> smenu(q).slots.stream().noneMatch(z -> z.container instanceof net.minecraft.world.inventory.CraftingContainer && z.hasItem())));
            click(tx, ty, 0); sleep(700); shot("b5_pull_short" + scale);
            check("GUI " + scale + ": a click there does", server(q -> smenu(q).slots.stream().anyMatch(z -> z.container instanceof net.minecraft.world.inventory.CraftingContainer && z.hasItem())));
            close();
        }
        run(() -> { mc.options.guiScale().set(2); mc.resizeDisplay(); }); sleep(300);
    }
}
