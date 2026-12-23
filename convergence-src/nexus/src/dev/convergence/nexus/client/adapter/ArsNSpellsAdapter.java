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
import com.otectus.arsnspells.client.screen.ConfigScreenFactory;

/** Ars 'n Spells joins the two mana systems; it has settings but no player data of its own to show. */
public final class ArsNSpellsAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        b.buttons(Button.of("nexus.ans.settings", () -> NexusClient.launch(() -> Minecraft.getInstance().setScreen(ConfigScreenFactory.createConfigScreen(null)))));
    }
}
