package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.craftingtree.CraftingTree;
import dev.convergence.craftingtree.Tree;
import dev.convergence.craftingtree.TreeScreen;
import dev.convergence.nexus.client.ClientConfig;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.runtime.EmiReloadManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;

/** The crafting tree: big and looping items, folding, search, recipe pages and the way back. */
final class Trees {
    static TreeScreen s() { return mc.screen instanceof TreeScreen t ? t : null; }

    /** Waits until everything is read; returns the longest time the game stood still, in ms. */
    static long loaded() {
        long worst = 0, end = System.currentTimeMillis() + 20000;
        for (int quiet = 0; quiet < 8 && System.currentTimeMillis() < end; ) {
            long t = System.nanoTime();
            boolean busy = client(() -> s() == null || s().tree() == null || s().tree().busy());
            worst = Math.max(worst, (System.nanoTime() - t) / 1_000_000);
            quiet = busy ? 0 : quiet + 1;
            sleep(25);
        }
        return worst;
    }
    static List<Tree.Box> boxes() { return client(() -> { List<Tree.Box> l = new ArrayList<>(); s().tree().boxes(l::add); return l; }); }
    static long show(ItemStack i) { run(() -> { mc.setScreen(null); CraftingTree.open(i); }); return loaded(); }

    static void clickCell(Tree.Card c, int cell, int button) {
        double[] p = client(() -> s().onScreen(c.tx + c.cells.get(cell).dx() + 9, c.ty + c.cells.get(cell).dy() + 9));
        click(p[0], p[1], button);
        settle();
    }

    static void main() {
        create();
        until(EmiReloadManager::isLoaded, 180000);
        sleep(3000);
        log("recipes " + client(() -> EmiApi.getRecipeManager().getRecipes().size()));
        for (String id : new String[]{"minecraft:iron_ingot", "minecraft:stick", "minecraft:redstone", "minecraft:stone", "create:precision_mechanism", "create:andesite_alloy", "minecraft:dirt"}) {
            if (!ModList.get().isLoaded(id.split(":")[0])) continue;
            long worst = show(item(id, 1));
            int made = client(() -> s().tree().made.shown().size()), used = client(() -> s().tree().used.shown().size());
            log(id + ": " + made + " ways, " + used + " uses, " + boxes().size() + " boxes");
            check(id + " does not freeze the game: " + worst + " ms", worst < 250);
            sleep(600);
            shot("tree_" + id.split(":")[1]);
        }

        // a loop: ingot, block, ingot
        show(new ItemStack(Items.IRON_INGOT));
        Tree.Card loop = client(() -> { for (var c : s().tree().made.cards) for (int i = 0; i < c.cells.size(); i++) if (c.loop(i) != null) return c; return null; });
        log("a way back to the ingot is among the first: " + (loop != null));
        show(new ItemStack(Items.IRON_BLOCK));
        Tree.Card made = client(() -> s().tree().made.cards.get(0));
        clickCell(made, 0, 0);
        loaded();
        check("a click opens how the ingot is made", client(() -> made.open.size()) == 1);
        Tree.Branch ingot = client(() -> made.open.values().iterator().next());
        boolean marked = client(() -> { while (true) { for (var c : ingot.cards) for (int i = 0; i < c.cells.size(); i++) if (c.loop(i) == s().tree().root) return true; return false; } });
        long back = client(() -> ingot.shown().stream().filter(r -> r.getInputs().stream().anyMatch(i -> i.getEmiStacks().stream().anyMatch(x -> x.isEqual(s().tree().item)))).count());
        log("ways from the block: " + back + ", on the first page: " + marked);
        check("the way back to the block exists and is sorted to the end", back > 0 && (!marked || client(() -> ingot.shown().size()) <= 4));
        sleep(700);
        shot("tree_opened");
        Tree.Card deeper = client(() -> ingot.cards.get(1));
        clickCell(deeper, 0, 0);
        loaded();
        sleep(900);
        shot("tree_opened_2");
        check("the opened branch is on the screen", client(() -> { var x = deeper.open.values().iterator().next(); double[] q = s().onScreen(x.tx, x.ty); return q[0] >= 0 && q[1] >= 24 && q[0] < s().width && q[1] < s().height; }));
        show(new ItemStack(Items.IRON_BLOCK));
        Tree.Card again = client(() -> s().tree().made.cards.get(0));
        clickCell(again, 0, 0);
        loaded();
        sleep(700);
        clickCell(again, 0, 0);
        check("a second click folds it away", client(() -> again.open.isEmpty()));

        // the whole way down
        String deep = ModList.get().isLoaded("create") ? "create:precision_mechanism" : "minecraft:piston";
        show(item(deep, 1));
        Tree.Card first = client(() -> s().tree().made.cards.get(0));
        int cell = client(() -> { for (int i = 0; i < first.cells.size(); i++) if (first.more(i)) return i; return 0; });
        run(() -> s().tree().openAll(first, cell));
        loaded();
        shot("tree_deep_one");
        run(() -> { for (int i = 0; i < first.cells.size(); i++) if (first.more(i)) s().tree().openAll(first, i); });
        long worst = loaded();
        int n = boxes().size();
        check(deep + " down to the raw materials: " + n + " boxes, longest wait " + worst + " ms", n > 12 && worst < 250);
        run(() -> { for (int i = 0; i < 9; i++) mc.screen.mouseScrolled(mc.screen.width / 2.0, mc.screen.height / 2.0, 0, -1); });
        sleep(900);
        shot("tree_deep");
        var all = boxes();
        int clash = 0;
        for (int i = 0; i < all.size(); i++) for (int j = 0; j < i; j++) {
            var a = all.get(i); var b = all.get(j);
            if (a.tx < b.tx + b.w && b.tx < a.tx + a.w && a.ty < b.ty + b.h && b.ty < a.ty + a.h) clash++;
        }
        check("no two boxes overlap (" + clash + ")", clash == 0);

        // another item in the middle, and back
        show(item(deep, 1));
        Tree.Card c = client(() -> s().tree().made.cards.get(0));
        clickCell(c, cell, 1);
        loaded();
        check("right-click shows the tree of that item", client(() -> !s().tree().item.isEqual(dev.emi.emi.api.stack.EmiStack.of(item(deep, 1)))));
        press(259);
        loaded();
        check("Backspace goes back", client(() -> s().tree().item.isEqual(dev.emi.emi.api.stack.EmiStack.of(item(deep, 1)))));

        // EMI's page and back
        Tree.Card page = client(() -> s().tree().made.cards.get(0));
        double[] q = client(() -> s().onScreen(page.tx + 30, page.ty + 9));
        click(q[0], q[1], 0);
        sleep(700);
        check("a click on the title opens the recipe page", client(() -> mc.screen instanceof dev.emi.emi.screen.RecipeScreen));
        shot("tree_page");
        run(() -> dev.emi.emi.runtime.EmiHistory.pop());
        settle();
        check("EMI's back button returns to the tree", client(() -> s() != null));

        // search
        run(() -> { mc.setScreen(null); CraftingTree.open(ItemStack.EMPTY); });
        settle();
        srv(p -> { p.getInventory().add(new ItemStack(Items.DIAMOND, 3)); p.getInventory().add(new ItemStack(Items.OAK_LOG, 3)); });
        settle();
        run(() -> { for (char x : "pist".toCharArray()) mc.screen.charTyped(x, 0); });
        until(() -> s().found() > 0, 10000);
        settle();
        shot("tree_search");
        press(257);
        loaded();
        check("Enter takes the first hit", client(() -> s().tree() != null && s().tree().item.getId().getPath().contains("piston")));

        // from Nexus: the key over an item, Esc leads back
        run(() -> mc.setScreen(null));
        open();
        int d = find(Items.DIAMOND);
        double[] o = client(() -> { var x = menu().slots.get(d); return new double[]{nexus().getGuiLeft() + x.x + 8, nexus().getGuiTop() + x.y + 8}; });
        hover(o[0], o[1]);
        run(() -> { int key = CraftingTree.HOVERED.getKey().getValue(); mc.screen.keyPressed(key, 0, 0); net.neoforged.neoforge.client.ClientHooks.onScreenKeyPressedPost(mc.screen, key, 0, 0); });
        settle();
        check("the key over an item opens its tree", client(() -> s() != null));
        loaded();
        press(256);
        check("Esc leads back to Nexus", client(() -> nexus() != null) && server(p -> p.containerMenu instanceof dev.convergence.nexus.NexusMenu));

        for (var t : ClientConfig.Theme.values()) {
            run(() -> ClientConfig.set(ClientConfig.THEME, t));
            show(new ItemStack(Items.PISTON));
            sleep(600);
            shot("tree_theme_" + t.name().toLowerCase());
        }
        run(() -> ClientConfig.set(ClientConfig.THEME, ClientConfig.Theme.DARK));
        for (int k : new int[]{1, 4}) {
            run(() -> { mc.options.guiScale().set(k); mc.resizeDisplay(); });
            show(new ItemStack(Items.PISTON));
            sleep(600);
            shot("tree_scale" + k);
        }
        run(() -> { mc.options.guiScale().set(0); mc.resizeDisplay(); });
    }
}
