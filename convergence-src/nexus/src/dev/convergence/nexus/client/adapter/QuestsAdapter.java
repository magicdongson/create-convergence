package dev.convergence.nexus.client.adapter;

import dev.convergence.nexus.client.NexusClient;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.client.page.PageBuilder.Button;
import dev.convergence.nexus.client.page.PageBuilder.Cell;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.Quest;

/** FTB Quests: overall progress, pinned quests, and quests that are under way. A click opens the quest in its book. */
public final class QuestsAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        b.header(Kit.item("ftbquests:book"), Kit.t("tab.quests"));
        if (!ClientQuestFile.exists()) { b.text(Kit.t("loading")); return; }
        var file = ClientQuestFile.INSTANCE;
        var team = file.selfTeamData;
        int[] n = new int[2];
        var pins = team.getPinnedQuestIds(p);
        List<Quest> pinned = new ArrayList<>(), active = new ArrayList<>();
        file.forAllQuests(q -> {
            if (!q.isVisible(team)) return;
            n[0]++;
            if (team.isCompleted(q)) { n[1]++; return; }
            if (pins.contains(q.getId())) pinned.add(q);
            else if (active.size() < 8 && team.getRelativeProgress(q) > 0) active.add(q);
        });
        b.bar(Kit.t("quests.done"), Kit.n(n[1] + " / " + n[0]), n[0] > 0 ? (float) n[1] / n[0] : 0, 0xFFC9A24B);
        b.buttons(Button.of("nexus.quests.open", () -> NexusClient.launch(ClientQuestFile::openGui)));
        list(b, team, "quests.pinned", pinned);
        list(b, team, "quests.active", active);
    }

    private static void list(PageBuilder b, dev.ftb.mods.ftbquests.quest.TeamData team, String key, List<Quest> l) {
        if (l.isEmpty()) return;
        b.header(ItemStack.EMPTY, Kit.t(key));
        for (Quest q : l) {
            long id = q.getId();
            b.buttons(new Button(q.getMutableTitle().append(" " + team.getRelativeProgress(q) + "%"), true, null,
                    () -> NexusClient.launch(() -> ClientQuestFile.openBookToQuestObject(id))));
        }
    }
}
