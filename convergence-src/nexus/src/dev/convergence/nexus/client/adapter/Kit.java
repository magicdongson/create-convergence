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

/** Small helpers shared by the panels. */
final class Kit {
    private Kit() {}
    static MutableComponent t(String k, Object... a) { return Component.translatable("nexus." + k, a); }
    static MutableComponent n(Object v) { return Component.literal(String.valueOf(v)); }
    static ItemStack item(String id) { return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(Ui.id(id))); }

    /** First matching stack in the hands, curio slots or inventory. */
    static ItemStack find(LocalPlayer p, java.util.function.Predicate<ItemStack> test) {
        if (test.test(p.getMainHandItem())) return p.getMainHandItem();
        if (test.test(p.getOffhandItem())) return p.getOffhandItem();
        if (net.neoforged.fml.ModList.get().isLoaded("curios")) {
            ItemStack c = CurioFind.find(p, test);
            if (!c.isEmpty()) return c;
        }
        for (ItemStack s : p.getInventory().items) if (test.test(s)) return s;
        return ItemStack.EMPTY;
    }

    static String time(long ticks) {
        long s = Math.max(0, ticks) / 20;
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    private static final class CurioFind {
        static ItemStack find(LocalPlayer p, java.util.function.Predicate<ItemStack> test) {
            return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).flatMap(i -> i.findFirstCurio(test)).map(r -> r.stack()).orElse(ItemStack.EMPTY);
        }
    }
}
