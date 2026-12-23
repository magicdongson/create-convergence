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
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.waystones.api.Waystone;
import net.blay09.mods.waystones.api.WaystonesAPI;
import net.blay09.mods.waystones.client.gui.screen.InventoryButtonReturnConfirmScreen;
import net.blay09.mods.waystones.config.WaystonesConfig;
import net.blay09.mods.waystones.network.message.InventoryButtonMessage;

/** Waystones: the known waystones, and its inventory button if the server allows that. Nexus never teleports by itself. */
public final class WaystonesAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        b.header(Kit.item("waystones:waystone"), Component.literal("Waystones"));
        var mode = WaystonesConfig.getActive().getInventoryButtonMode();
        if (mode.isEnabled()) {
            Minecraft mc = Minecraft.getInstance();
            b.buttons(Button.of("nexus.waystones.warp", () -> {
                if (mode.isReturnToAny()) Balm.networking().sendToServer(new InventoryButtonMessage());
                else mc.setScreen(mode.hasNamedTarget() ? new InventoryButtonReturnConfirmScreen(mode.getNamedTarget()) : new InventoryButtonReturnConfirmScreen());
            }));
        }
        List<Waystone> l = new ArrayList<>(WaystonesAPI.getActivatedWaystones(p));
        if (l.isEmpty()) b.text(Kit.t("waystones.none"));
        var here = p.level().dimension();
        l.sort(java.util.Comparator.comparingDouble(w -> w.getDimension().equals(here) ? w.getPos().distSqr(p.blockPosition()) : Double.MAX_VALUE));
        for (Waystone w : l) b.pair(w.getName(), w.getDimension().equals(here)
                ? Kit.t("blocks", (int) Math.sqrt(w.getPos().distSqr(p.blockPosition()))) : Kit.n(w.getDimension().location().getPath().replace('_', ' ')));
        if (!mode.isEnabled() && !l.isEmpty()) b.text(Kit.t("waystones.hint"));
    }
}
