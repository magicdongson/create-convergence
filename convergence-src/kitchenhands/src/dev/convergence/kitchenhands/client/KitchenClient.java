package dev.convergence.kitchenhands.client;

import com.pockyl.diegesis.api.client.DiegesisClient;
import dev.convergence.kitchenhands.KitchenHands;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

public final class KitchenClient {
    private KitchenClient() { }

    public static void start(ModContainer mod) {
        mod.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        for (KitchenHands.Kind k : KitchenHands.Kind.values()) {
            DiegesisClient.registerBehavior(k.id(), view -> new WorkBehavior(k));
            DiegesisClient.addBook(k.id(), view -> new Recipes(k));
        }
        NeoForge.EVENT_BUS.addListener(ClientChatReceivedEvent.System.class, KitchenClient::hint);
    }

    /** Kaleidoscope's hints go over the hotbar or into the chat, and both are hidden at a station: show them as its caption. */
    private static void hint(ClientChatReceivedEvent.System e) {
        if (!(e.getMessage().getContents() instanceof TranslatableContents t) || !t.getKey().contains(".kaleidoscope_cookery.")) return;
        DiegesisClient.focusedStation().filter(v -> v.type().id().getNamespace().equals(KitchenHands.ID)).ifPresent(v -> {
            // these two speak of sneaking and right clicks, which is not how it goes at a station
            String own = List.of("need_kitchen_shovel", "need_carrier").stream().filter(k -> t.getKey().endsWith("pot." + k)).findFirst().orElse(null);
            v.showCaption(own == null ? e.getMessage() : Component.translatable("kitchenhands." + own, t.getArgs()), 2.5F);
        });
    }

    static Minecraft mc() { return Minecraft.getInstance(); }
}
