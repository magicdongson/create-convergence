package dev.convergence.packview.panel;

import com.hollingsworth.arsnouveau.api.mana.IManaCap;
import com.hollingsworth.arsnouveau.api.registry.SpellCasterRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractCaster;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import com.hollingsworth.arsnouveau.common.items.SpellBook;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** Ars Nouveau: mana (CapabilityRegistry.getMana, synced by Ars) and the spells in the first spell book found in the
 *  hands, curio slots or inventory (SpellCasterRegistry.from reads the book's data component). Hidden with no book. */
public final class ArsPanel extends Panel {
    private record Entry(int slot, Spell spell, String name, ItemStack icon) {}
    private final List<Entry> spells = new ArrayList<>();
    private ItemStack book = ItemStack.EMPTY;
    private int current, mana, maxMana;

    public ArsPanel() { super("ars"); }

    private static boolean isBook(ItemStack s) { return !s.isEmpty() && s.getItem() instanceof SpellBook; }

    private static ItemStack findBook(Player p) {
        if (isBook(p.getMainHandItem())) return p.getMainHandItem();
        if (isBook(p.getOffhandItem())) return p.getOffhandItem();
        if (ModList.get().isLoaded("curios")) {
            ItemStack c = CurioScan.find(p, ArsPanel::isBook);
            if (!c.isEmpty()) return c;
        }
        for (ItemStack s : p.getInventory().items) if (isBook(s)) return s;
        return ItemStack.EMPTY;
    }

    @Override
    public boolean refresh(Player p) {
        spells.clear();
        book = findBook(p);
        if (book.isEmpty()) return false;
        IManaCap cap = CapabilityRegistry.getMana(p);
        mana = cap == null ? 0 : (int) cap.getCurrentMana();
        maxMana = cap == null ? 0 : cap.getMaxMana();
        AbstractCaster<?> caster = SpellCasterRegistry.from(book);
        if (caster == null) return true;
        current = caster.getCurrentSlot();
        for (int i = 0; i < caster.getMaxSlots(); i++) {
            Spell sp = caster.getSpell(i);
            if (sp == null || sp.isEmpty()) continue;
            List<AbstractSpellPart> parts = sp.unsafeList();
            ItemStack icon = ItemStack.EMPTY;
            for (AbstractSpellPart part : parts) {
                if (part != null && part.getGlyph() != null) { icon = new ItemStack(part.getGlyph()); break; }
            }
            String name = caster.getSpellName(i);
            spells.add(new Entry(i, sp, name == null ? "" : name, icon));
        }
        return true;
    }

    @Override
    public int bodyHeight() { return 7 + SLOT + (spells.isEmpty() ? 0 : rows(spells.size()) * SLOT); }

    @Override
    public void renderBody(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
        int w = WIDTH - 6;
        bar(g, x, y, w, maxMana > 0 ? (float) mana / maxMana : 0, 0xFF8A68B0);
        if (in(mx, my, x, y - 1, w, 6)) tip.set(List.of(Component.translatable("packview.mana", mana, maxMana)));
        int by = y + 6;
        slot(g, x, by, false);
        g.renderItem(book, x + 1, by + 1);
        if (in(mx, my, x, by, SLOT, SLOT)) tip.item(book, null);
        g.drawString(f, f.plainSubstrByWidth(book.getHoverName().getString(), w - 21), x + 21, by + 5, TEXT, false);
        int gy = by + SLOT + 1;
        for (int i = 0; i < spells.size(); i++) {
            int sx = x + (i % COLS) * SLOT, sy = gy + (i / COLS) * SLOT;
            Entry en = spells.get(i);
            slot(g, sx, sy, en.slot == current);
            if (!en.icon.isEmpty()) g.renderItem(en.icon, sx + 1, sy + 1);
            tiny(g, f, String.valueOf(en.slot + 1), sx + 17, sy + 17, 0xFFFFFFFF);
            if (in(mx, my, sx, sy, SLOT, SLOT)) {
                List<Component> l = new ArrayList<>();
                String nm = en.name.isEmpty() ? "-" : en.name;
                l.add(Component.translatable("packview.ars.slot", en.slot + 1, nm).withStyle(ChatFormatting.WHITE));
                MutableComponent chain = Component.empty();
                boolean first = true;
                for (AbstractSpellPart part : en.spell.unsafeList()) {
                    if (part == null) continue;
                    if (!first) chain.append(Component.literal(" > ").withStyle(ChatFormatting.DARK_GRAY));
                    chain.append(Component.literal(part.getLocaleName()).withStyle(ChatFormatting.GRAY));
                    first = false;
                }
                l.add(chain);
                l.add(Component.translatable("packview.ars.cost", en.spell.getCost()).withStyle(ChatFormatting.AQUA));
                if (en.slot == current) l.add(Component.translatable("packview.ars.current").withStyle(ChatFormatting.GOLD));
                tip.set(l);
            }
        }
    }
}
