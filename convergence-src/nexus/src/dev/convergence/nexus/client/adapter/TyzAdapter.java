package dev.convergence.nexus.client.adapter;

import com.tyzsskills.Settings;
import com.tyzsskills.api.Enums.SkillAction;
import com.tyzsskills.api.Enums.SkillType;
import com.tyzsskills.api.Enums.SpellAction;
import com.tyzsskills.api.TyzsSkillsAPI;
import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.api.interfaces.ISpell;
import com.tyzsskills.api.records.Category;
import com.tyzsskills.api.records.SpellProperty;
import com.tyzsskills.api.tools.FormatTools;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.impl.client.screen.MainMenu;
import com.tyzsskills.impl.server.skills.SkillRules;
import com.tyzsskills.impl.server.spells.SpellRules;
import dev.convergence.nexus.client.NexusClient;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.client.page.PageBuilder.Button;
import dev.convergence.nexus.client.page.PageBuilder.Cell;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Tyz's Skills: buy, refund, switch and bookmark skills, and buy and place spells. Every click goes through the mod's own client
 * cache, so its rules, prices and server checks stay in charge.
 */
public final class TyzAdapter implements Adapter {
    private static final String SPELLS = "nexus:spells";
    private static String category = "", chosen = "";
    /** The order is kept while a category stays open, so a skill does not move away from the pointer when it is bought. */
    private static final java.util.Map<String, Integer> order = new java.util.HashMap<>();
    private static String orderOf = "";
    private static java.lang.ref.WeakReference<NexusScreen> orderIn = new java.lang.ref.WeakReference<>(null);

    private static Component tr(String key) { return Component.translatable(key); }
    private static MutableComponent hint(String key, Object... a) { return Kit.t("skills." + key, a).withStyle(ChatFormatting.DARK_GRAY); }

    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        var api = TyzsSkillsAPI.client();
        if (api == null || !api.isReady() || !ClientCache.isReady()) { b.text(Kit.t("loading")); return; }
        ClientCache c = ClientCache.get();
        var m = api.metadata();
        float goal = m.xpGoal();
        b.bar(Kit.t("level", m.getLevel()), Kit.n((int) m.getXp() + " / " + (int) goal), goal > 0 ? m.getXp() / goal : 0, 0xFF7FA36A);
        b.pair(Kit.t("skills.points"), Kit.n(m.getSp()).withStyle(m.getSp() > 0 ? ChatFormatting.GREEN : ChatFormatting.RESET));

        boolean spells = Settings.Server.USE_SPELLS.get() && !c.SPELLS.getAllSpells().isEmpty();
        List<Category> cats = c.SKILLS.getAllCategories();
        if (cats.stream().noneMatch(k -> k.id().equals(category)) && !(spells && category.equals(SPELLS))) category = cats.isEmpty() ? "" : cats.get(0).id();
        List<Cell> tabs = new ArrayList<>();
        for (Category k : cats) {
            var icon = net.minecraft.resources.ResourceLocation.tryParse(k.icon());
            tabs.add(new Cell(ItemStack.EMPTY, icon, "", List.of(tr(k.displayName())), k.id().equals(category), false, () -> pick(k.id())));
        }
        if (spells) tabs.add(Cell.item(ItemStack.EMPTY, "", List.of(Kit.t("skills.spells")), () -> pick(SPELLS)).icon(new ItemStack(Items.ENCHANTED_BOOK)).lit(category.equals(SPELLS)));
        b.cells(tabs);
        if (category.equals(SPELLS)) spells(b, c); else skills(b, c, s);
        b.buttons(Button.of("nexus.skills.open", () -> NexusClient.launch(() -> Minecraft.getInstance().setScreen(new MainMenu()))));
    }

    private static void pick(String id) { category = id; chosen = ""; Ui.click(); }

    // ---- skills ----

    private void skills(PageBuilder b, ClientCache c, NexusScreen s) {
        var sc = c.SKILLS;
        List<ISkill> list = new ArrayList<>();
        for (ISkill k : sc.getAllSkills().values()) {
            if (!k.isVisible() && sc.getSkillLevel(k.getId()) < 1) continue;
            boolean in = category.equalsIgnoreCase("bookmarks") ? sc.isSkillBookMarked(k.getId()) : category.equalsIgnoreCase("all") || category.equalsIgnoreCase(k.getCategory());
            if (in) list.add(k);
        }
        list.sort(Comparator.<ISkill>comparingInt(k -> rank(c, k)).thenComparing(k -> tr(k.getDisplayName()).getString(), String.CASE_INSENSITIVE_ORDER));
        if (orderIn.get() != s || !orderOf.equals(category)) {
            order.clear();
            orderOf = category;
            orderIn = new java.lang.ref.WeakReference<>(s);
        }
        list.sort(Comparator.comparingInt(k -> order.getOrDefault(k.getId(), Integer.MAX_VALUE))); // stable: new ones go last
        for (ISkill k : list) order.putIfAbsent(k.getId(), order.size());
        if (list.isEmpty()) { b.text(tr("message.tyzs_skills.no_skills")); return; }
        List<Cell> cells = new ArrayList<>();
        for (ISkill k : list) {
            int lvl = sc.getSkillLevel(k.getId());
            boolean on = k.getId().equals(chosen);
            cells.add(Cell.texture(k.getIcon(), lvl > 0 ? "" + lvl : "", tip(c, k, on), rank(c, k) == 3 || sc.isSkillDeactivated(k.getId())).lit(on).press(button -> press(c, k, button)));
        }
        b.cells(cells);
    }

    /** Same order as the mod's own default: new, owned, maxed, locked. */
    private static int rank(ClientCache c, ISkill k) {
        int lvl = c.SKILLS.getSkillLevel(k.getId());
        if (lvl >= k.getMaximumLevel()) return 2;
        if (!SkillRules.isAvailable(c.SKILLS.getSkillContext(k.getId()), c.getPlayerContext())) return 3;
        return lvl > 0 ? 1 : 0;
    }

    /** The first click only selects, so points are never spent by accident. */
    private static void press(ClientCache c, ISkill k, int button) {
        if (!k.getId().equals(chosen)) { chosen = k.getId(); Ui.click(); return; }
        boolean all = Screen.hasShiftDown();
        SkillAction a = button == 2 || button == 0 && Screen.hasAltDown() ? SkillAction.BOOKMARK
                : button == 0 && Screen.hasControlDown() ? SkillAction.DEACTIVATION
                : button == 0 ? all ? SkillAction.BULK_PURCHASE : SkillAction.PURCHASE
                : all ? SkillAction.BULK_REFUND : SkillAction.REFUND;
        if (c.SKILLS.triggerAction(k, a)) Ui.click();
    }

    private static List<Component> tip(ClientCache c, ISkill k, boolean on) {
        var sc = c.SKILLS;
        String id = k.getId();
        int lvl = sc.getSkillLevel(id), max = k.getMaximumLevel(), sp = c.METADATA.getSp();
        var ctx = sc.getSkillContext(id);
        List<Component> l = new ArrayList<>();
        l.add(tr(k.getDisplayName()).copy().withStyle(ChatFormatting.GOLD));
        l.add(Kit.t("skills.level", lvl, max).withStyle(ChatFormatting.GRAY));
        if (!k.getDescription().isEmpty()) for (String line : text(k, lvl).split("\n")) l.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
        if (lvl > 0 && !k.isPermanent() && sc.isSkillDeactivated(id)) l.add(Kit.t("skills.is_off").withStyle(ChatFormatting.RED));
        if (k.getRequiredLevel() > c.METADATA.getLevel()) l.add(Kit.t("skills.needs_level", k.getRequiredLevel()).withStyle(ChatFormatting.RED));
        sc.GRAPH.getPrerequisitesFor(id).forEach((o, need) -> {
            ISkill other = sc.getSkill(o);
            if (other != null && sc.getSkillLevel(o) < need) l.add(Kit.t("skills.needs_skill", tr(other.getDisplayName()), need).withStyle(ChatFormatting.RED));
        });
        for (String o : sc.GRAPH.getIncompatibilitiesFor(id)) {
            ISkill other = sc.getSkill(o);
            if (other != null) l.add(Kit.t("skills.conflict", tr(other.getDisplayName())).withStyle(sc.getSkillLevel(o) > 0 ? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
        }
        boolean buy = Settings.Server.PURCHASE_SYSTEM.get() && k.isPurchasable(), refund = Settings.Server.REFUND_SYSTEM.get() && k.isRefundable();
        if (lvl < max && buy) l.add(Kit.t("skills.price", k.getPrice(lvl + 1)).withStyle(sp >= k.getPrice(lvl + 1) ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (!on) { l.add(hint("select")); return l; }
        if (SkillRules.canBuy(ctx, c.getPlayerContext(), buy)) l.add(hint("buy"));
        if (lvl > 0 && refund && SkillRules.canRefund(ctx, c.getPlayerContext(), true)) l.add(hint("refund"));
        if (lvl > 0 && !k.isPermanent()) l.add(hint(sc.isSkillDeactivated(id) ? "turn_on" : "turn_off"));
        l.add(hint(sc.isSkillBookMarked(id) ? "unmark" : "mark"));
        return l;
    }

    /** The description with its placeholders filled in for this level, or for level 1 before the skill is owned. */
    private static String text(ISkill k, int lvl) {
        String d = tr(k.getDescription()).getString();
        int at = Math.max(1, lvl);
        if (k.getType() == SkillType.GENERIC) {
            var mods = k.getModifiers();
            for (int i = 0; i < mods.size(); i++) d = d.replace(i == 0 ? "{value}" : "{value" + (i + 1) + "}", FormatTools.bigFloat(mods.get(i).getValue(at)));
        } else for (var e : k.getValues().entrySet()) d = d.replace("{" + e.getKey() + "}", FormatTools.bigFloat(e.getValue().getValue(at)));
        return d;
    }

    // ---- spells ----

    private void spells(PageBuilder b, ClientCache c) {
        var sc = c.SPELLS;
        List<ISpell> list = new ArrayList<>(sc.getAllSpells().values());
        list.sort(Comparator.comparing(k -> tr(k.getDisplayName()).getString(), String.CASE_INSENSITIVE_ORDER));
        List<Cell> cells = new ArrayList<>();
        for (ISpell k : list) {
            boolean own = sc.isSpellPurchased(k.getId()), on = k.getId().equals(chosen);
            List<Component> l = new ArrayList<>();
            l.add(tr(k.getDisplayName()).copy().withStyle(ChatFormatting.GOLD));
            if (!k.getDescription().isEmpty()) l.add(tr(k.getDescription()).copy().withStyle(ChatFormatting.GRAY));
            if (!own) l.add(Kit.t("skills.price", k.getPrice()).withStyle(c.METADATA.getSp() >= k.getPrice() ? ChatFormatting.GREEN : ChatFormatting.RED));
            if (!on) l.add(hint("select")); else if (!own) l.add(hint("buy_spell")); else l.add(hint("place"));
            int slot = sc.getSpellSlot(k.getId());
            cells.add(Cell.texture(k.getIcon(), slot > 0 ? "" + slot : "", l, !own).lit(on).press(button -> {
                if (!on) { chosen = k.getId(); Ui.click(); }
                else if (button == 0 && !own && sc.triggerSpellAction(k, SpellAction.PURCHASE, -1)) Ui.click();
            }));
        }
        b.cells(cells);
        ISpell k = sc.getSpell(chosen);
        boolean own = k != null && sc.isSpellPurchased(k.getId());
        if (sc.getMaxSlots() > 0) {
            b.text(Kit.t("skills.slots"));
            List<Cell> slots = new ArrayList<>();
            for (int i = 1; i <= sc.getMaxSlots(); i++) {
                int n = i;
                ISpell in = sc.getSpellInSlot(i);
                List<Component> l = new ArrayList<>(List.of(Kit.t("skills.slot", i)));
                if (in != null) l.add(tr(in.getDisplayName()).copy().withStyle(ChatFormatting.GOLD));
                if (own) l.add(hint("place_here"));
                if (in != null) l.add(hint("take_out"));
                slots.add(new Cell(ItemStack.EMPTY, in == null ? null : in.getIcon(), "" + i, l, false, false, null).press(button -> {
                    boolean ok = button == 0 ? own && sc.triggerSpellAction(k, SpellAction.ASSIGNMENT, n)
                            : button == 1 && in != null && sc.triggerSpellAction(in, SpellAction.UNASSIGNMENT, n);
                    if (ok) Ui.click();
                }));
            }
            b.cells(slots);
        }
        if (!own) return;
        List<Button> up = new ArrayList<>();
        for (SpellProperty pr : k.getProperties()) {
            int lvl = sc.getPropertyLevel(k.getId(), pr.key()), max = pr.getMaximumLevel();
            if (max <= 0) continue;
            boolean can = SpellRules.canBuyProperty(sc.getPropertyContext(pr, k.getId()), c.getPlayerContext(), Settings.Server.PURCHASE_SYSTEM.get());
            up.add(new Button(tr(pr.displayName()).copy().append(" " + lvl + "/" + max), can,
                    lvl >= max ? Kit.t("skills.maxed") : Kit.t("skills.price", pr.getPrice(lvl + 1)),
                    () -> sc.triggerPropertyAction(k, pr.key(), SpellAction.PROPERTY_PURCHASE)));
        }
        b.buttons(up.toArray(Button[]::new));
    }
}
