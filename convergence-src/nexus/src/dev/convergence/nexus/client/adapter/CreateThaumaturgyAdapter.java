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
import dev.createthaumaturgy.CreateThaumaturgyClientConfig;

/** Create: Thaumaturgy: its aura view setting. */
public final class CreateThaumaturgyAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        var mode = CreateThaumaturgyClientConfig.auraViewMode();
        b.buttons(new Button(Kit.t("aura", Kit.t("aura." + mode.key())), true, Kit.t("aura.tip"), () -> CreateThaumaturgyClientConfig.setAuraViewMode(mode.next())));
    }
}
