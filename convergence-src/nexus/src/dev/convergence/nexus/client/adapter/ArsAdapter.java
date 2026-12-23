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
import com.hollingsworth.arsnouveau.api.documentation.DocClientUtils;
import com.hollingsworth.arsnouveau.api.registry.SpellCasterRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.util.StackUtil;
import com.hollingsworth.arsnouveau.common.items.SpellBook;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;

/** Ars Nouveau: mana, the spells in the spell book, and its own book screens. */
public final class ArsAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        ItemStack book = Kit.find(p, i -> i.getItem() instanceof SpellBook);
        b.header(book.isEmpty() ? Kit.item("ars_nouveau:novice_spell_book") : book, Component.literal("Ars Nouveau"));
        var cap = CapabilityRegistry.getMana(p);
        if (cap != null) b.bar(Kit.t("mana"), Kit.n((int) cap.getCurrentMana() + " / " + cap.getMaxMana()),
                cap.getMaxMana() > 0 ? (float) (cap.getCurrentMana() / cap.getMaxMana()) : 0, 0xFF8A68B0);
        var hand = StackUtil.getBookHand(p);
        if (book.isEmpty()) b.text(Kit.t("ars.nobook"));
        else {
            var caster = SpellCasterRegistry.from(book);
            List<Cell> cells = new ArrayList<>();
            if (caster != null) for (int i = 0; i < caster.getMaxSlots(); i++) {
                var spell = caster.getSpell(i);
                if (spell == null || spell.isEmpty()) continue;
                ItemStack icon = ItemStack.EMPTY;
                MutableComponent chain = Component.empty();
                for (AbstractSpellPart part : spell.unsafeList()) {
                    if (part == null) continue;
                    if (icon.isEmpty() && part.getGlyph() != null) icon = new ItemStack(part.getGlyph());
                    if (!chain.getSiblings().isEmpty()) chain.append(" > ");
                    chain.append(part.getLocaleName());
                }
                String name = caster.getSpellName(i);
                List<Component> tip = List.of(Kit.t("ars.slot", i + 1, name == null || name.isEmpty() ? "-" : name), chain.withStyle(ChatFormatting.GRAY),
                        Kit.t("mana.cost", spell.getCost()).withStyle(ChatFormatting.AQUA));
                // no item in the cell: its own tooltip would hide the spell's
                cells.add(new Cell(ItemStack.EMPTY, null, "" + (i + 1), tip, i == caster.getCurrentSlot(), false, null).icon(icon));
            }
            if (cells.isEmpty()) b.text(Kit.t("ars.nospells"));
            b.cells(cells);
        }
        b.buttons(Button.of("nexus.ars.edit", () -> NexusClient.launch(() -> openBook(hand))).when(hand != null, "nexus.ars.hold"),
                Button.of("nexus.ars.docs", () -> NexusClient.launch(DocClientUtils::openBook)));
    }

    /** By reflection: the screen extends a class from a library packed inside the Ars jar, which the compiler cannot see. */
    private static void openBook(net.minecraft.world.InteractionHand hand) {
        try {
            Class.forName("com.hollingsworth.arsnouveau.client.gui.book.GuiSpellBook").getMethod("open", net.minecraft.world.InteractionHand.class).invoke(null, hand);
        } catch (ReflectiveOperationException e) {
            dev.convergence.nexus.Nexus.LOG.error("Nexus: could not open the Ars Nouveau spell book", e);
        }
    }
}
