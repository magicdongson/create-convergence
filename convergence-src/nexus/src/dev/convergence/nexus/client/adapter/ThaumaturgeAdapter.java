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
        var known = r.knownEntries();
        b.pair(Kit.t("thaum.research"), Kit.n(known.stream().filter(r::hasCompleted).count() + " / " + known.size()));
        var w = WarpHelper.getWarp(p);
        int perm = w.get(WarpType.PERMANENT), norm = w.get(WarpType.NORMAL), temp = w.get(WarpType.TEMPORARY);
        b.pair(Kit.t("thaum.warp"), Kit.t("thaum.warp.value", perm, norm, temp));
        b.buttons(Button.of("nexus.thaum.open", () -> NexusClient.launch(() -> Minecraft.getInstance().setScreen(
                com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen.reopen()))).when(!book.isEmpty(), "nexus.thaum.need"));
    }
}
