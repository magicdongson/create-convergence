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
import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.data.BookDataManager;

/** Every guide book made with Modonomicon, opened in its own reader. */
public final class ModonomiconAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        b.header(new ItemStack(Items.WRITTEN_BOOK), Kit.t("books"));
        var books = BookDataManager.get().getBooks().values();
        if (books.isEmpty()) b.text(Kit.t("books.none"));
        List<Button> l = new ArrayList<>();
        for (var k : books) l.add(new Button(Component.translatable(k.getName()), true, null, () -> NexusClient.launch(() -> BookGuiManager.get().openBook(BookAddress.defaultFor(k)))));
        b.buttons(l.toArray(Button[]::new));
    }
}
