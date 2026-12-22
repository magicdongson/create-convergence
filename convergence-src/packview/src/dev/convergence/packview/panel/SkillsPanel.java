package dev.convergence.packview.panel;

import com.tyzsskills.api.TyzsSkillsAPI;
import com.tyzsskills.api.interfaces.IClientCache;
import com.tyzsskills.api.interfaces.IMetadataCache;
import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.interfaces.ISkillCache;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Tyz's Skills level, XP, skill points and owned skills, from TyzsSkillsAPI.client() (the mod's synced client cache). */
public final class SkillsPanel extends Panel {
    private record Entry(ISkill skill, int level, boolean off) {}
    private final List<Entry> owned = new ArrayList<>();
    private boolean ready;
    private int level, sp;
    private float xp, goal;

    public SkillsPanel() { super("skills"); }

    @Override
    public boolean refresh(Player p) {
        owned.clear();
        IClientCache c = TyzsSkillsAPI.client();
        ready = c != null && c.isReady();
        if (!ready) return true;
        IMetadataCache m = c.metadata();
        level = m.getLevel();
        sp = m.getSp();
        xp = m.getXp();
        goal = m.xpGoal();
        ISkillCache sc = c.skills();
        for (Map.Entry<String, Integer> e : sc.getOwnedSkills().entrySet()) {
            if (e.getValue() == null || e.getValue() <= 0) continue;
            ISkill s = sc.getSkill(e.getKey());
            if (s != null && s.isVisible()) owned.add(new Entry(s, e.getValue(), sc.isSkillDeactivated(e.getKey())));
        }
        owned.sort((a, b) -> a.skill.getCategory().equals(b.skill.getCategory())
                ? a.skill.getId().compareTo(b.skill.getId()) : a.skill.getCategory().compareTo(b.skill.getCategory()));
        return true;
    }

    @Override
    public int bodyHeight() {
        if (!ready) return 10;
        return 10 + 7 + (owned.isEmpty() ? 0 : rows(owned.size()) * SLOT);
    }

    @Override
    public void renderBody(GuiGraphics g, Font f, int x, int y, int mx, int my, Tip tip) {
        int w = WIDTH - 6;
        if (!ready) {
            g.drawString(f, Component.translatable("packview.skills.loading"), x + 1, y + 1, TEXT_DIM, false);
            return;
        }
        g.drawString(f, Component.translatable("packview.skills.level", level), x + 1, y + 1, ACCENT, false);
        Component spText = Component.translatable("packview.skills.sp", sp);
        g.drawString(f, spText, x + w - f.width(spText) - 1, y + 1, sp > 0 ? 0xFF9CC48A : TEXT_DIM, false);
        bar(g, x, y + 11, w, goal > 0 ? xp / goal : 0, 0xFF7FA36A);
        if (in(mx, my, x, y, w, 16)) {
            tip.set(List.of(Component.translatable("packview.skills.xp", (int) xp, (int) goal)));
        }
        int gy = y + 17;
        for (int i = 0; i < owned.size(); i++) {
            int sx = x + (i % COLS) * SLOT, sy = gy + (i / COLS) * SLOT;
            Entry en = owned.get(i);
            slot(g, sx, sy, false);
            if (en.skill.getIcon() != null) {
                if (en.off) g.setColor(0.45f, 0.45f, 0.45f, 1f);
                g.blit(en.skill.getIcon(), sx + 1, sy + 1, 0f, 0f, 16, 16, 16, 16);
                g.setColor(1f, 1f, 1f, 1f);
            }
            int max = en.skill.getMaximumLevel();
            if (max > 1) tiny(g, f, String.valueOf(en.level), sx + 17, sy + 17, en.level >= max ? ACCENT : 0xFFFFFFFF);
            if (in(mx, my, sx, sy, SLOT, SLOT)) {
                List<Component> l = new ArrayList<>();
                l.add(Component.translatable(en.skill.getDisplayName()).withStyle(ChatFormatting.WHITE));
                l.add(Component.translatable("packview.skills.owned", en.level, max).withStyle(ChatFormatting.GOLD));
                String d = en.skill.getDescription();
                if (d != null && !d.isEmpty()) l.add(Component.translatable(d).withStyle(ChatFormatting.GRAY));
                tip.set(l);
            }
        }
    }
}
