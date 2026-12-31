package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;

/** The joined quest book in the whole pack: the arrows between chapters added in the sixth round, a picture of every chapter, and logs/registries.json for registered_items.txt. */
final class JoinBook {
    static final String GUIDEBOOK = "66F2347F564ABFDA", BEASTS = "26B7064A8D20936F", GREY_MATTER = "51DE0186380C2ACD", ANDESITE = "53D86D3344753DA7";
    private static long id(String hex) { return Long.parseUnsignedLong(hex, 16); }
    static void arrows() {
        for (String[] a : new String[][] {{GUIDEBOOK, BEASTS}, {GREY_MATTER, ANDESITE}}) {
            String said = client(() -> {
                var f = ClientQuestFile.getInstance(); var from = f.getQuest(id(a[0])); var to = f.getQuest(id(a[1]));
                if (from == null || to == null) return "missing";
                return (to.hasDependency(from) && !to.shouldHideDependencyLines() ? "arrow" : "none") + (to.areDependenciesComplete(f.selfTeamData) ? ", open" : ", locked") + ": " + from.getTitle().getString() + " to " + to.getTitle().getString();
            });
            check("quest arrow, " + said, said.startsWith("arrow, open"));
        }
        int n = client(() -> { int k = 0; for (var c : ClientQuestFile.getInstance().getAllChapters()) k += c.getQuests().size(); return k; });
        check("the book has " + n + " quests", n >= 1138);
    }
    static void main() throws Exception {
        System.setProperty("nexustest.part", BEASTS + "," + ANDESITE);
        BookLook.main();
        arrows();
        V6Quests.registries();
        check("the list of registered things is written", java.nio.file.Files.exists(mc.gameDirectory.toPath().resolve("logs/registries.json")));
    }
}
