package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.questitems.CardItems;
import dev.emi.emi.screen.RecipeScreen;
import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.lwjgl.glfw.GLFW;

/** The quest book: every kind of item in it answers to left-click, right-click, R and U, and EMI goes back to the same quest. */
final class Quests {
    static QuestScreen book() { return mc.screen instanceof IScreenWrapper w && w.getGui() instanceof QuestScreen q ? q : null; }
    static boolean emi() { return mc.screen instanceof RecipeScreen; }

    static void walk(Widget w, String type, List<Widget> out) {
        if (w.getClass().getSimpleName().equals(type)) out.add(w);
        if (w instanceof Panel p) for (Widget c : p.getWidgets()) walk(c, type, out);
    }
    /** The open quest lies on top of the page, outside its list of widgets. */
    static Widget open() {
        if (book().getViewedQuest() == null) return book();
        try { var f = QuestScreen.class.getDeclaredField("viewQuestPanel"); f.setAccessible(true); return (Widget) f.get(book()); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    static List<Widget> widgets(String type) { return client(() -> { List<Widget> l = new ArrayList<>(); walk(open(), type, l); return l; }); }

    static Quest quest(String title) {
        for (Chapter c : ClientQuestFile.getInstance().getAllChapters()) for (Quest q : c.getQuests()) if (q.getTitle().getString().equals(title)) return q;
        throw new IllegalStateException("no quest " + title);
    }
    static Quest show(String title) {
        Quest q = client(() -> quest(title));
        run(() -> { ClientQuestFile.openGui(); book().open(q, true); });
        sleep(900);
        return q;
    }
    static void key(int k) {
        run(() -> { mc.keyboardHandler.keyPress(mc.getWindow().getWindow(), k, 0, GLFW.GLFW_PRESS, 0); mc.keyboardHandler.keyPress(mc.getWindow().getWindow(), k, 0, GLFW.GLFW_RELEASE, 0); });
        sleep(500);
    }
    static Object under() { return client(() -> book() == null ? null : open().getIngredientUnderMouse().map(i -> i.ingredient()).orElse(null)); }

    /** Four ways to ask about the item at this spot. Each has to open EMI, and Escape has to lead back to the quest that was open. */
    static void ask(String what, double x, double y, Quest open, boolean clicks) {
        hover(x, y); sleep(250);
        log(what + ": " + under());
        shot("q_" + what.replace(' ', '_'));
        for (int i = clicks ? 0 : 2; i < 4; i++) {
            hover(x, y); sleep(250);
            String how = new String[]{"left-click", "right-click", "R", "U"}[i];
            if (i < 2) click(x, y, i); else key(i == 2 ? GLFW.GLFW_KEY_R : GLFW.GLFW_KEY_U);
            boolean ok = until(Quests::emi, 3000);
            check(what + ", " + how, ok);
            if (!ok) { log("  screen: " + client(() -> String.valueOf(mc.screen))); }
            if (ok && i == 0) shot("q_" + what.replace(' ', '_') + "_emi");
            if (ok) { key(GLFW.GLFW_KEY_ESCAPE); until(() -> book() != null, 4000); sleep(400); }
            check("  back to the quest", client(() -> book() != null && book().getViewedQuest() == open));
            if (client(() -> book() == null)) return;
        }
    }
    /** Left, top, width, height on the screen: a scrolled panel only counts its scrolling while it is told to. Runs on the client thread. */
    static double[] box(Widget w) {
        Panel p = w.getParent();
        p.setOffset(true);
        try { return new double[]{w.getX(), w.getY(), w.width, w.height}; } finally { p.setOffset(false); }
    }
    static double[] middle(Widget w) { return client(() -> { double[] b = box(w); return new double[]{b[0] + b[2] / 2, b[1] + b[3] / 2}; }); }
    /** A place on this widget where an item is under the mouse, or null. */
    static double[] seek(Widget w, double step) {
        double[] b = client(() -> box(w)), s = client(() -> new double[]{mc.screen.width, mc.screen.height});
        for (double y = Math.max(20, b[1] + step / 2); y < Math.min(b[1] + b[3], s[1] - 30); y += step) for (double x = Math.max(30, b[0] + step / 2); x < Math.min(b[0] + b[2], s[0] - 30); x += step) {
            double fx = x, fy = y;
            if (client(() -> { for (int d = -2; d <= 2; d += 2) { // not on the very edge
                book().updateGui((int) fx + d, (int) fy + d, 0F);
                if (!w.isMouseOver() || !(open() instanceof Panel top) || top.getIngredientUnderMouse().isEmpty()) return false;
            }
            return true; })) return new double[]{x, y};
        }
        return null;
    }

    /** Opens every quest once and compares its panel with the window. A panel taller than the window has to scroll. */
    static void pages() {
        create();
        srv(p -> p.setInvulnerable(true)); // the full pack's winter kills
        run(ClientQuestFile::openGui);
        sleep(1500);
        record Page(Quest q, int over) {}
        List<Page> all = new ArrayList<>(), wide = new ArrayList<>();
        List<Quest> quests = client(() -> { List<Quest> l = new ArrayList<>(); for (Chapter c : ClientQuestFile.getInstance().getAllChapters()) l.addAll(c.getQuests()); return l; });
        for (Quest q : quests) client(() -> {
            book().open(q, true);
            if (!(open() instanceof Panel p)) { wide.add(new Page(q, -1)); return null; }
            all.add(new Page(q, p.height - mc.screen.height));
            List<Widget> l = new ArrayList<>(); walk(p, "ImageContentsWidget", l); walk(p, "QuestDescriptionTextField", l);
            for (Widget w : l) if (w.width > p.width) wide.add(new Page(q, w.width - p.width));
            return null;
        });
        check("all " + quests.size() + " quests open", wide.stream().noneMatch(p -> p.over < 0));
        wide.forEach(p -> log("too wide by " + p.over + ": " + client(() -> p.q.getTitle().getString())));
        check("nothing is wider than its panel", wide.isEmpty());
        all.sort(Comparator.comparingInt(p -> -p.over));
        log(all.stream().filter(p -> p.over > 0).count() + " quests are taller than the window");
        List<Quest> look = new ArrayList<>();
        for (int i = 0; i < 6; i++) { Page p = all.get(i); look.add(p.q); log("tallest, over by " + p.over + ": " + client(() -> p.q.getTitle().getString())); }
        for (String t : new String[]{"Flavor Buffs", "The Clogger", "The Wheezer", "The Bruin"})
            try { look.add(client(() -> quest(t))); } catch (RuntimeException e) { check("there is a quest " + t, false); }
        int n = 0;
        for (Quest q : look) { run(() -> book().open(q, true)); sleep(700); shot(String.format("p%02d", n++)); }
        for (String c : new String[]{"Thaumaturge", "The Undead", "Underground", "Subterr", "Ars", "Brass", "Gauntlet"}) {
            Chapter ch = client(() -> ClientQuestFile.getInstance().getAllChapters().stream().filter(x -> x.getTitle().getString().contains(c)).findFirst().orElse(null));
            if (ch == null) continue;
            run(() -> { book().closeQuest(); book().selectChapter(ch); });
            sleep(700); shot("page_" + c.replace(' ', '_'));
        }
        close();
        metals();
    }
    /** One of each metal: the copies are hidden, carry no metal tag, and steel gear takes the pack's steel. */
    static void metals() {
        var ie = item("immersiveengineering:ingot_steel", 1);
        for (String g : new String[]{"alloyed:steel_sword", "alloyed:steel_pickaxe", "alloyed:steel_chestplate"}) {
            var s = item(g, 1);
            check(g + " takes the pack's steel for repair", client(() -> s.getItem().isValidRepairItem(s, ie)));
        }
        String[][] tags = {{"ingots/brass", "create:brass_ingot"}, {"nuggets/brass", "create:brass_nugget"}, {"plates/brass", "create:brass_sheet"}, {"storage_blocks/brass", "create:brass_block"},
            {"ingots/steel", "immersiveengineering:ingot_steel"}, {"plates/steel", "immersiveengineering:plate_steel"}, {"ingots/silver", "immersiveengineering:ingot_silver"}, {"ingots/lead", "immersiveengineering:ingot_lead"},
            {"ingots/electrum", "createaddition:electrum_ingot"}, {"nuggets/netherite", "immersiveengineering:nugget_netherite"}, {"plates/iron", "create:iron_sheet"}};
        for (String[] t : tags) {
            String got = client(() -> { StringBuilder b = new StringBuilder();
                for (var h : net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", t[0])))) b.append(b.isEmpty() ? "" : " ").append(h.unwrapKey().orElseThrow().location());
                return b.toString(); });
            check("c:" + t[0] + " is only " + t[1] + ": " + got, got.equals(t[1]));
        }
        String makes = client(() -> { StringBuilder b = new StringBuilder();
            for (var r : mc.level.getRecipeManager().getRecipes()) { String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(r.value().getResultItem(mc.level.registryAccess()).getItem()).toString();
                if (id.matches("thaumaturge:(ingot|nugget|plate|metal)_brass|alloyed:steel_(ingot|nugget|sheet|block)|oreganized:netherite_nugget|cgs:steel_ingot")) b.append(r.id()).append(' '); }
            return b.toString(); });
        check("no recipe makes a copy: " + makes, makes.isEmpty());
    }

    static void main() {
        create();
        srv(p -> p.setInvulnerable(true)); // the full pack's winter kills
        check("the quest book opens", client(() -> ClientQuestFile.openGui() != null));
        sleep(1500);
        Quest q = show("Unravelling");
        shot("q0_card");
        List<Widget> pics = widgets("ImageContentsWidget");
        check("the quest shows its two cards", pics.size() == 2);
        double[] p = pics.isEmpty() ? null : seek(pics.get(0), 6);
        check("a card has a live slot", p != null);
        if (p != null) ask("card", p[0], p[1], q, true);
        List<Widget> tasks = widgets("TaskButton");
        p = middle(tasks.get(0));
        ask("task", p[0], p[1], q, true);

        q = show("Blaze Burner");
        p = null;
        for (Widget w : widgets("QuestDescriptionTextField")) if ((p = seek(w, 3)) != null) break;
        check("a name in the text is live", p != null);
        if (p != null) ask("text", p[0], p[1], q, true);

        for (String t : new String[]{"Knock on Wood", "Andesite Alloy", "Pockets Within Pockets", "Waste Not", "Gotta Start Somewhere"}) {
            Quest start = show(t);
            shot("ch_quest_" + start.getChapter().getTitle().getString().replaceAll("\\W", ""));
            run(() -> { book().closeQuest(); book().selectChapter(start.getChapter()); });
            sleep(700);
            shot("ch_" + start.getChapter().getTitle().getString().replaceAll("\\W", ""));
        }
        double[] icon = null;
        for (Widget w : widgets("QuestButton")) if ((icon = seek(w, 6)) != null) break;
        check("a quest on the page has a live icon", icon != null);
        if (icon != null) ask("map icon", icon[0], icon[1], null, false);
        for (String t : new String[]{"Pressed for Time", "Crushing Wheels", "Heavy Metal", "Orbital", "Table for One", "Patch Job", "Laundry Day"}) { show(t); shot("s_" + t.replace(' ', '_')); }

        Quest wood = show("Knock on Wood");
        boolean went = false;
        for (Widget w : widgets("QuestDescriptionTextField")) {
            double[] b = client(() -> new double[]{w.getX(), w.getY(), w.width, w.height});
            for (double x = b[0] + 40; x < b[0] + b[2] && !went; x += 12) for (double y = b[1] + 4; y < b[1] + b[3] && !went; y += 9) {
                if (book().getViewedQuest() != wood) break;
                double fx = x, fy = y;
                if (!client(() -> { book().updateGui((int) fx, (int) fy, 0F); return w.isMouseOver(); })) continue;
                click(x, y, 0);
                until(() -> book() == null || book().getViewedQuest() != wood, 400); // the recipe screen may take a moment in the full pack
                if (client(() -> book() == null)) until(Quests::emi, 3000);
                if (emi()) { key(GLFW.GLFW_KEY_ESCAPE); until(() -> book() != null, 4000); sleep(400); break; }
                went = client(() -> book() != null && book().getViewedQuest() == quest("Table Manners"));
            }
            if (went) break;
        }
        check("the Next line leads to the next quest", went);

        Chapter web = client(() -> ClientQuestFile.getInstance().getAllChapters().stream().filter(c -> c.getTitle().getString().contains("Mod Map")).findFirst().orElseThrow());
        run(() -> { book().closeQuest(); book().selectChapter(web); });
        sleep(900);
        p = null;
        List<Widget> art = widgets("ChapterImageButton");
        log(art.size() + " pictures on the mod map");
        for (Widget w : art) if ((p = seek(w, 10)) != null) break;
        check("chapter art has a live item", p != null);
        if (p != null) ask("chapter art", p[0], p[1], null, true);
        close();
    }
}
