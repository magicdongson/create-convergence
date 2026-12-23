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
import com.krampus.legendaryshrines.client.ClientShrineState;

/** Legendary Shrines: whether the bound shrine can be used to respawn. */
public final class ShrinesAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        b.header(new ItemStack(Items.SOUL_LANTERN), Component.literal("Legendary Shrines"));
        b.text(Kit.t(ClientShrineState.canRespawnAtShrine() ? "shrine.ready" : "shrine.not"));
        var pos = ClientShrineState.litPos();
        if (pos != null) b.pair(Kit.t("shrine.place"), Kit.n(pos.getX() + " " + pos.getY() + " " + pos.getZ()));
    }
}
