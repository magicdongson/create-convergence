package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import java.util.ArrayList;
import java.util.List;

/** Every page of the quests named in --part (hex ids with commas between them) opens and fits its panel, and every chapter page opens. One picture of each. */
final class BookLook {
    static int pages() {
        try { var f = ViewQuestPanel.class.getDeclaredField("pageIndices"); f.setAccessible(true); return ((List<?>) f.get(Quests.open())).size(); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    static void main() {
        create();
        srv(p -> p.setInvulnerable(true)); // the full pack's winter kills
        run(ClientQuestFile::openGui);
        sleep(1500);
        for (String hex : System.getProperty("nexustest.part", "").split(",")) {
            if (hex.isEmpty()) continue;
            long id = Long.parseUnsignedLong(hex, 16);
            Quest q = client(() -> ClientQuestFile.getInstance().getQuest(id));
            check("there is a quest " + hex, q != null);
            if (q == null) continue;
            run(() -> Quests.book().open(q, true));
            sleep(400);
            String title = client(() -> q.getTitle().getString());
            int pages = client(BookLook::pages);
            for (int i = 0; i < Math.max(1, pages); i++) {
                int page = i;
                run(() -> { ViewQuestPanel v = (ViewQuestPanel) Quests.open(); v.setCurrentPage(id, page); v.refreshWidgets(); });
                sleep(300);
                int[] over = client(() -> {
                    Panel v = (Panel) Quests.open();
                    int wide = 0; List<Widget> l = new ArrayList<>();
                    Quests.walk(v, "ImageContentsWidget", l); Quests.walk(v, "QuestDescriptionTextField", l);
                    for (Widget w : l) wide = Math.max(wide, w.width - v.width);
                    return new int[]{wide, v.height - mc.screen.height};
                });
                check(title + ", page " + (i + 1) + " of " + pages + ": too wide by " + over[0] + ", taller than the window by " + over[1], over[0] <= 0 && over[1] <= 0);
                shot("look_" + hex + "_" + (i + 1));
            }
        }
        List<Chapter> chapters = client(() -> new ArrayList<>(ClientQuestFile.getInstance().getAllChapters()));
        check("the book has " + chapters.size() + " chapters", !chapters.isEmpty());
        for (int i = 0; i < chapters.size(); i++) {
            Chapter c = chapters.get(i);
            run(() -> { Quests.book().closeQuest(); Quests.book().selectChapter(c); });
            sleep(500);
            shot(String.format("chapter_%02d", i));
        }
        close();
    }
}
