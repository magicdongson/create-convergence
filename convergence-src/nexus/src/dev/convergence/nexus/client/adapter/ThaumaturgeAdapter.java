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
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;

/** Thaumaturge: research progress, warp, and the Thaumonomicon when it is carried. */
public final class ThaumaturgeAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        ItemStack book = Kit.find(p, i -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i.getItem()).toString().equals("thaumaturge:thaumonomicon"));
        b.header(Kit.item("thaumaturge:thaumonomicon"), Component.literal("Thaumaturge"));
        var r = PlayerResearchAccess.of(p);
        long done = r.knownEntries().stream().filter(r::hasCompleted).count(), open = r.knownEntries().size() - done;
        long all = p.registryAccess().registry(com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY).map(e -> (long) e.size()).orElse(0L);
        if (all > 0) b.bar(Kit.t("thaum.research"), Kit.n(done + " / " + all), (float) done / all, 0xFF8E6BC0);
        else b.pair(Kit.t("thaum.research"), Kit.n(done));
        if (open > 0) b.pair(Kit.t("thaum.progress"), Kit.n(open));
        var w = WarpHelper.getWarp(p);
        int perm = w.get(WarpType.PERMANENT), norm = w.get(WarpType.NORMAL), temp = w.get(WarpType.TEMPORARY), sum = perm + norm + temp;
        b.pair(Kit.t("thaum.warp"), sum == 0 ? Kit.t("thaum.warp.none") : Kit.n(sum), sum == 0 ? Ui.good() : Ui.bad());
        if (perm > 0) b.pair(Kit.t("thaum.warp.permanent"), Kit.n(perm));
        if (norm > 0) b.pair(Kit.t("thaum.warp.normal"), Kit.n(norm));
        if (temp > 0) b.pair(Kit.t("thaum.warp.temporary"), Kit.n(temp));
        if (book.isEmpty()) b.text(Kit.t("thaum.need"));
        else b.buttons(Button.of("nexus.thaum.open", () -> NexusClient.launch(() -> Minecraft.getInstance().setScreen(
                com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen.reopen()))));
    }
}
