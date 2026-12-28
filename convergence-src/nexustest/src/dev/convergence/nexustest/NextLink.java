package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.quest.Quest;

/** Clicks along every line of a quest's text and says where each click leads. */
final class NextLink {
    static void main() {
        create();
        srv(p -> p.setInvulnerable(true));
        for (String[] t : new String[][]{{"Knock on Wood", "Table Manners"}, {"Empty Blaze Burner", "Blaze Burner"}, {"Blaze Burner", "Brass Ingot"}}) {
            Quest from = Quests.show(t[0]), to = client(() -> Quests.quest(t[1]));
            shot("next_" + t[0].replace(' ', '_'));
            int n = 0; boolean went = false;
            for (Widget w0 : Quests.widgets("QuestDescriptionTextField")) {
                int at = n++;
                double[] b = client(() -> new double[]{w0.getX(), w0.getY(), w0.width, w0.height, mc.screen.height});
                log(t[0] + " text " + at + " at " + b[0] + " " + b[1] + " size " + b[2] + " x " + b[3] + " of " + b[4]);
            }
            for (int i = 0; i < n && !went; i++) for (int dx = 20; dx < 200 && !went; dx += 15) {
                if (client(() -> Quests.book() == null || Quests.book().getViewedQuest() != from)) Quests.show(t[0]);
                Widget w = Quests.widgets("QuestDescriptionTextField").get(i);
                double[] b = client(() -> new double[]{w.getX(), w.getY(), w.width, w.height});
                click(b[0] + dx, b[1] + b[3] / 2, 0); sleep(300);
                String now = client(() -> Quests.book() == null ? mc.screen == null ? "nothing" : mc.screen.getClass().getSimpleName() : Quests.book().getViewedQuest() == null ? "no quest" : Quests.book().getViewedQuest().getTitle().getString());
                if (!now.equals(t[0])) log("  text " + i + " +" + dx + " -> " + now);
                went = client(() -> Quests.book() != null && Quests.book().getViewedQuest() == to);
            }
            check(t[0] + " leads to " + t[1], went);
        }
    }
}
