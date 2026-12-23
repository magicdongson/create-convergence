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
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.player.ClientMagicData;

/** Iron's Spells: mana and the spells of the equipped spellbook. */
public final class IronsAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        ItemStack book = Utils.getPlayerSpellbookStack(p);
        if (book == null) book = ItemStack.EMPTY;
        b.header(book.isEmpty() ? Kit.item("irons_spellbooks:iron_spell_book") : book, Component.literal("Iron's Spells"));
        int mana = ClientMagicData.getPlayerMana(), max = (int) p.getAttributeValue(AttributeRegistry.MAX_MANA);
        b.bar(Kit.t("mana"), Kit.n(mana + " / " + max), max > 0 ? (float) mana / max : 0, 0xFF4F7FC4);
        if (book.isEmpty() || !ISpellContainer.isSpellContainer(book)) { b.text(Kit.t("irons.nobook")); return; }
        List<Cell> cells = new ArrayList<>();
        for (var slot : ISpellContainer.get(book).getActiveSpells()) {
            var sp = slot.getSpell();
            cells.add(Cell.texture(sp.getSpellIconResource(), "" + slot.getLevel(), List.of(
                    sp.getDisplayName(p).copy().append(" " + slot.getLevel()), sp.getSchoolType().getDisplayName().copy(),
                    Kit.t("mana.cost", sp.getManaCost(slot.getLevel())).withStyle(ChatFormatting.AQUA)), false));
        }
        if (cells.isEmpty()) b.text(Kit.t("irons.nospells"));
        b.cells(cells);
    }
}
