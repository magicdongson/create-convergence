package dev.convergence.throwbackfit;

import java.util.List;
import java.util.Map;
import net.mcreator.throwback.init.ThrowbackModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Throwback's three guns and their bullets are out of the pack: the guns of Iron's Artifice take their places. They stay registered, so old worlds lose nothing.
 * Whoever still has one uses it once and holds its successor; it never shoots.
 */
public final class Retired {
    private static final Map<String, String> INTO = Map.of("musket", "clockwork_rifle", "big_iron", "six_shooter", "scattergun", "blunderbuss",
            "musket_balls", "bullet", "diamond_bullets", "bullet", "ap_rounds", "bullet");

    private Retired() {}

    /** What takes the place of this item; null if it is not retired. Air without Iron's Artifice. */
    private static Item successor(ItemStack s) {
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        String to = id.getNamespace().equals("throwback") ? INTO.get(id.getPath()) : null;
        return to == null ? null : BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("irons_artifice", to));
    }

    /** Before anything else hears of the click, on both sides, so that no shot leaves the barrel. */
    static void use(PlayerInteractEvent.RightClickItem e) {
        ItemStack old = e.getItemStack();
        Item to = successor(old);
        if (to == null) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.sidedSuccess(e.getLevel().isClientSide));
        if (e.getLevel().isClientSide || to == Items.AIR) return;
        Player p = e.getEntity();
        ItemStack now = new ItemStack(to, old.getCount());
        if (old.has(DataComponents.CUSTOM_NAME)) now.set(DataComponents.CUSTOM_NAME, old.get(DataComponents.CUSTOM_NAME));
        ItemEnchantments had = old.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        int room = now.getMaxStackSize();
        p.setItemInHand(e.getHand(), now.split(room));
        while (!now.isEmpty()) give(p, now.split(room));
        if (!had.isEmpty()) { ItemStack book = new ItemStack(Items.ENCHANTED_BOOK); book.set(DataComponents.STORED_ENCHANTMENTS, had); give(p, book); }
        p.displayClientMessage(Component.translatable("message.throwbackfit.retired", p.getItemInHand(e.getHand()).getHoverName()), true);
    }
    private static void give(Player p, ItemStack s) { if (!p.getInventory().add(s)) p.drop(s, false); }

    static void tooltip(ItemTooltipEvent e) {
        Item to = successor(e.getItemStack());
        if (to != null && to != Items.AIR) e.getToolTip().add(Component.translatable("tooltip.throwbackfit.retired", to.getDescription()).withStyle(ChatFormatting.GOLD));
    }

    static void tabs(BuildCreativeModeTabContentsEvent e) {
        for (ItemLike i : List.of(ThrowbackModItems.MUSKET.get(), ThrowbackModItems.BIG_IRON.get(), ThrowbackModItems.SCATTERGUN.get(), ThrowbackModItems.MUSKET_BALLS.get(), ThrowbackModItems.DIAMOND_BULLETS.get(), ThrowbackModItems.AP_ROUNDS.get()))
            e.remove(new ItemStack(i), net.minecraft.world.item.CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }

    /** The wandering trader sold the Big Iron for 48 emeralds, once: now the Six Shooter, at the same price. */
    static void trade(List<VillagerTrades.ItemListing> all) {
        if (!all.removeIf(t -> ThrowbackFit.sells(t, ThrowbackModItems.BIG_IRON.get()))) return;
        Item to = successor(new ItemStack(ThrowbackModItems.BIG_IRON.get()));
        if (to != Items.AIR) all.add(new BasicItemListing(new ItemStack(Items.EMERALD, 48), new ItemStack(to), 1, 44, 0.05F));
    }
}
