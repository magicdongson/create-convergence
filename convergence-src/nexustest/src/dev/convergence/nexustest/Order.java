package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.architectury.networking.NetworkManager;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.item.MissingItem;
import dev.ftb.mods.ftbquests.net.ClaimRewardMessage;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.reward.ItemReward;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.util.ProgressChange;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.event.PlayerLoggedInAfterTeamEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/** Quests can be finished and claimed in any order, and every reward is a real item. */
final class Order {
    static TeamData data(ServerPlayer p) { return ServerQuestFile.INSTANCE.getOrCreateTeamData(p); }
    static Quest quest(String id) { return ServerQuestFile.INSTANCE.getQuest(Long.parseUnsignedLong(id, 16)); }
    static boolean done(Quest q) { return server(p -> data(p).isCompleted(q)); }
    static boolean before(Quest q) { return server(p -> q.streamDependencies().filter(d -> d instanceof Quest).noneMatch(d -> data(p).isCompleted(d))); }

    /** Claims over the network, as the button in the book does. */
    static void claim(Quest q) {
        srv(p -> p.getInventory().clearContent());
        int xp = server(p -> p.totalExperience);
        for (Reward r : q.getRewards()) run(() -> NetworkManager.sendToServer(new ClaimRewardMessage(r.id, true)));
        sleep(1000);
        for (Reward r : q.getRewards()) if (r instanceof ItemReward i)
            check("  got " + i.getCount() + " " + i.getItem(), server(p -> p.getInventory().countItem(i.getItem().getItem())) == i.getCount() * i.getItem().getCount());
        check("  got xp", server(p -> p.totalExperience) > xp);
        for (Reward r : q.getRewards()) run(() -> NetworkManager.sendToServer(new ClaimRewardMessage(r.id, true)));
        sleep(700);
        for (Reward r : q.getRewards()) if (r instanceof ItemReward i)
            check("  a second claim gives nothing", server(p -> p.getInventory().countItem(i.getItem().getItem())) == i.getCount() * i.getItem().getCount());
    }

    static void main() {
        create();
        close();
        List<Quest> all = server(p -> { List<Quest> l = new ArrayList<>(); ServerQuestFile.INSTANCE.forAllQuests(l::add); return l; });
        List<Quest> shut = server(p -> all.stream().filter(q -> !data(p).areDependenciesComplete(q)).toList());
        shut.stream().limit(10).forEach(q -> log("still locked: " + q.getCodeString()));
        check("none of " + all.size() + " quests is locked in a new world", all.size() > 900 && shut.isEmpty());
        check("the client sees none locked either", client(() -> {
            var f = ClientQuestFile.getInstance();
            return f.getAllChapters().stream().flatMap(c -> c.getQuests().stream()).allMatch(q -> f.selfTeamData.areDependenciesComplete(q));
        }));
        Chapter gate = ServerQuestFile.INSTANCE.getAllChapters().stream().filter(c -> c.id == 0x130446D8A60FC0D2L).findFirst().orElseThrow();
        check("the helper chapter is hidden", !client(() -> { var f = ClientQuestFile.getInstance(); return f.getVisibleChapters(f.selfTeamData).stream().anyMatch(c -> c.id == gate.id); }));

        int items = 0; List<String> bad = new ArrayList<>();
        for (Quest q : all) {
            if (q.getChapter() == gate) continue;
            if (q.getRewards().isEmpty()) bad.add(q.getCodeString() + " has no reward");
            for (Reward r : q.getRewards()) if (r instanceof ItemReward i) {
                items++;
                if (i.getItem().isEmpty() || i.getItem().getItem() instanceof MissingItem) bad.add(q.getCodeString() + " gives a missing item");
            }
        }
        bad.stream().limit(20).forEach(s -> log(s));
        if (net.neoforged.fml.ModList.get().size() > 250) check(items + " item rewards all exist", bad.isEmpty());
        else log(bad.size() + " of " + items + " item rewards belong to mods that are not in this run");

        Quest shield = quest("1D5F42067393BEBB"), pick = quest("5D9737E8BF3AF2C6");
        check("shield quest is open, its predecessor is not done", !done(shield) && before(shield));
        srv(p -> p.getInventory().add(item("minecraft:shield", 1)));
        check("a shield finishes its quest out of order", until(() -> done(shield), 8000) && before(shield));
        claim(shield);

        // a world from before this change: the item was found while the quest was locked
        srv(p -> { gate.forceProgressRaw(data(p), new ProgressChange(gate, p.getUUID())); });
        sleep(500);
        check("without the helper the quest is locked", server(p -> !data(p).areDependenciesComplete(pick)));
        srv(p -> { p.getInventory().clearContent(); p.getInventory().add(item("minecraft:iron_pickaxe", 1)); });
        sleep(3000);
        check("and an item does not finish it", !done(pick));
        srv(p -> { p.getInventory().clearContent(); ServerQuestFile.INSTANCE.playerLoggedIn(new PlayerLoggedInAfterTeamEvent(FTBTeamsAPI.api().getManager().getTeamForPlayer(p).orElseThrow(), p)); });
        check("the next login finishes it", until(() -> done(pick), 8000) && before(pick));
        claim(pick);

        run(ClientQuestFile::openGui); sleep(1500); shot("book");
        for (String t : new String[]{"1D5F42067393BEBB", "5D9737E8BF3AF2C6"}) {
            Quest c = client(() -> ClientQuestFile.getInstance().getQuest(Long.parseUnsignedLong(t, 16)));
            run(() -> Quests.book().open(c, true)); sleep(900); shot("claimed_" + t);
        }
        Quest free = client(() -> ClientQuestFile.getInstance().getQuest(0x5D9737E8BF3AF2C6L).getChapter().getQuests().stream()
            .filter(q -> q.getRewards().stream().filter(r -> r instanceof ItemReward).count() > 1).findFirst().orElseThrow());
        run(() -> Quests.book().open(free, true)); sleep(900); shot("rewards");
        run(() -> Quests.book().closeQuest()); sleep(500); shot("page");
    }
}
