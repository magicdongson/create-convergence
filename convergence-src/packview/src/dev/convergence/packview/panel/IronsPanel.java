package dev.convergence.packview.panel;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Iron's Spells: mana (ClientMagicData, synced by Iron's) and the spells in the equipped spellbook
 *  (Utils.getPlayerSpellbookStack, which reads the spellbook curio slot; ISpellContainer from the stack). */
public final class IronsPanel extends Panel {
    private final List<SpellSlot> spells = new ArrayList<>();
    private ItemStack book = ItemStack.EMPTY;
    private int mana, maxMana;

    public IronsPanel() { super("irons"); }

    @Override
    public boolean refresh(Player p) {
        spells.clear();
        mana = ClientMagicData.getPlayerMana();
        maxMana = (int) p.getAttributeValue(AttributeRegistry.MAX_MANA);
        book = Utils.getPlayerSpellbookStack(p);
        if (book == null) book = ItemStack.EMPTY;
        if (!book.isEmpty() && ISpellContainer.isSpellContainer(book)) {
            ISpellContainer c = ISpellContainer.get(book);
            if (c != null) spells.addAll(c.getActiveSpells());
        }
        return true;
    }

    @Override
    public int bodyHeight() { return 7 + SLOT + (spells.isEmpty() ? 0 : rows(spells.size()) * SLOT); }

    @Override
    public void renderBody(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
        int w = WIDTH - 6;
        bar(g, x, y, w, maxMana > 0 ? (float) mana / maxMana : 0, 0xFF5B7DB0);
        if (in(mx, my, x, y - 1, w, 6)) tip.set(List.of(Component.translatable("packview.mana", mana, maxMana)));
        int by = y + 6;
        slot(g, x, by, false);
        if (book.isEmpty()) {
            g.drawString(f, Component.translatable("packview.irons.nobook"), x + 21, by + 5, TEXT_DIM, false);
            return;
        }
        g.renderItem(book, x + 1, by + 1);
        if (in(mx, my, x, by, SLOT, SLOT)) tip.item(book, null);
        Component name = book.getHoverName();
        String s = f.plainSubstrByWidth(name.getString(), w - 21);
        g.drawString(f, s, x + 21, by + 5, TEXT, false);
        int gy = by + SLOT + 1;
        for (int i = 0; i < spells.size(); i++) {
            int sx = x + (i % COLS) * SLOT, sy = gy + (i / COLS) * SLOT;
            SpellSlot ss = spells.get(i);
            AbstractSpell sp = ss.getSpell();
            slot(g, sx, sy, false);
            g.blit(sp.getSpellIconResource(), sx + 1, sy + 1, 0f, 0f, 16, 16, 16, 16);
            tiny(g, f, String.valueOf(ss.getLevel()), sx + 17, sy + 17, 0xFFFFFFFF);
            if (in(mx, my, sx, sy, SLOT, SLOT)) {
                List<Component> l = new ArrayList<>();
                l.add(sp.getDisplayName(net.minecraft.client.Minecraft.getInstance().player).copy().withStyle(ChatFormatting.WHITE)
                        .append(Component.literal(" " + ss.getLevel()).withStyle(ChatFormatting.GOLD)));
                l.add(sp.getSchoolType().getDisplayName().copy());
                l.add(Component.translatable("packview.irons.cost", sp.getManaCost(ss.getLevel())).withStyle(ChatFormatting.AQUA));
                tip.set(l);
            }
        }
    }
}
