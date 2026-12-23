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
import com.klikli_dev.occultism.network.IMessage;
import com.klikli_dev.occultism.network.Networking;
import com.klikli_dev.occultism.network.messages.MessageOpenEnderSatchel;
import com.klikli_dev.occultism.network.messages.MessageOpenSatchel;
import com.klikli_dev.occultism.network.messages.MessageOpenStorageRemote;

/** Occultism: opens the satchels and the storage remote with the messages its own keys send. */
public final class OccultismAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        b.header(Kit.item("occultism:dictionary_of_spirits"), Component.literal("Occultism"));
        b.buttons(go(p, "satchel", new MessageOpenSatchel()), go(p, "ender_satchel", new MessageOpenEnderSatchel()), go(p, "storage_remote", new MessageOpenStorageRemote()));
    }

    private static Button go(LocalPlayer p, String item, IMessage m) {
        boolean has = !Kit.find(p, i -> {
            var k = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i.getItem());
            return k.getNamespace().equals("occultism") && (item.equals("satchel") ? k.getPath().endsWith("satchel") && !k.getPath().startsWith("ender") : k.getPath().equals(item));
        }).isEmpty();
        return Button.of("nexus.occultism." + item, () -> { NexusClient.startTrip(); Networking.sendToServer(m); }).when(has, "nexus.need.carried");
    }
}
