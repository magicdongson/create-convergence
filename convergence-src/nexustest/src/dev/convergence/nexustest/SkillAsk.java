package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.tyzsskills.api.Enums.SkillAction;
import com.tyzsskills.api.interfaces.ISkill;
import com.tyzsskills.impl.client.cache.ClientCache;
import com.tyzsskills.impl.server.skills.SkillManager;
import com.tyzsskills.impl.server.skills.SkillRules;
import com.tyzsskills.impl.server.sp.SpManager;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.SkillConfirm;

/** Nothing is bought or refunded before the player says yes, and one yes is one purchase. */
final class SkillAsk {
    static ClientCache c() { return ClientCache.get(); }
    static int sp() { return client(() -> c().METADATA.getSp()); }
    static int level(ISkill k) { return client(() -> c().SKILLS.getSkillLevel(k.getId())); }
    static boolean asked() { return client(() -> mc.screen instanceof SkillConfirm); }
    static boolean agrees(ISkill k) { return server(p -> SkillManager.getSkillLevel(p, SkillManager.getSkill(k.getId()))) == level(k) && server(p -> SpManager.getSP(p)) == sp(); }
    static void act(ISkill k, SkillAction a) { run(() -> c().SKILLS.triggerAction(k, a)); sleep(150); }
    static double[] at(boolean yes) {
        return client(() -> { try { int[] v = new int[3]; String[] n = {"x", "y", "h"}; for (int i = 0; i < 3; i++) { var f = SkillConfirm.class.getDeclaredField(n[i]); f.setAccessible(true); v[i] = f.getInt(mc.screen); }
            return new double[]{v[0] + (yes ? 50 : 196 - 50), v[1] + v[2] - 19}; } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
    }
    static void tap(boolean yes) { double[] p = at(yes); run(() -> mc.screen.mouseClicked(p[0], p[1], 0)); sleep(500); }

    static void round(ISkill k, String where) {
        int s = sp();
        act(k, SkillAction.PURCHASE);
        check(where + ": buying asks first", asked() && level(k) == 0 && sp() == s && agrees(k));
        double[] yes = at(true);
        run(() -> mc.screen.mouseClicked(yes[0], yes[1], 0)); // the second half of a double click
        check(where + ": a click right away does not count", asked() && level(k) == 0);
        sleep(500);
        hover(yes[0], yes[1]);
        shot("skill_" + where + "_buy");
        tap(false);
        check(where + ": cancel buys nothing and returns", !asked() && level(k) == 0 && sp() == s && client(() -> mc.screen != null));
        act(k, SkillAction.PURCHASE);
        sleep(500);
        run(() -> { var ask = mc.screen; ask.mouseClicked(yes[0], yes[1], 0); ask.mouseClicked(yes[0], yes[1], 0); ask.keyPressed(257, 0, 0); });
        sleep(600);
        check(where + ": yes, pressed three times, buys once", !asked() && level(k) == 1 && agrees(k) && sp() < s);
        int after = sp();
        if (k.getMaximumLevel() > 1) {
            act(k, SkillAction.BULK_PURCHASE);
            sleep(500);
            shot("skill_" + where + "_buy_all");
            tap(true);
            check(where + ": all levels in one go (" + level(k) + ")", level(k) > 1 && agrees(k));
        }
        after = sp();
        int l = level(k);
        act(k, SkillAction.REFUND);
        sleep(500);
        check(where + ": a refund asks first", asked() && level(k) == l && sp() == after);
        shot("skill_" + where + "_refund");
        run(() -> mc.screen.keyPressed(256, 0, 0)); sleep(300);
        check(where + ": Escape refunds nothing", !asked() && level(k) == l && sp() == after && client(() -> mc.screen != null));
        // the points change while the window is open: it shows the new numbers before it does anything
        act(k, SkillAction.REFUND);
        srv(p -> SpManager.tryAddSp(p, 7));
        sleep(900);
        tap(true);
        check(where + ": changed numbers are shown again first", asked() && level(k) == l);
        tap(true);
        check(where + ": then one level goes back", level(k) == l - 1 && agrees(k));
        if (l > 1) { act(k, SkillAction.BULK_REFUND); sleep(500); shot("skill_" + where + "_refund_all"); tap(true); }
        check(where + ": all levels are back", level(k) == 0 && agrees(k));
    }

    static void main() {
        if (mc.player == null) create();
        close();
        srv(p -> SpManager.tryAddSp(p, 300));
        sleep(600);
        ISkill k = client(() -> c().SKILLS.getAllSkills().values().stream().map(o -> (ISkill) o).filter(o -> o.isRefundable() && o.isVisible() && o.getMaximumLevel() > 2 && SkillRules.canBuy(c().SKILLS.getSkillContext(o.getId()), c().getPlayerContext(), true)).findFirst().orElse(null));
        check("a skill to try: " + (k == null ? null : k.getId()), k != null);
        if (k == null) return;
        open();
        tab("skills");
        round(k, "nexus");
        check("Nexus is still open underneath", client(() -> mc.screen instanceof NexusScreen) && server(p -> p.containerMenu instanceof dev.convergence.nexus.NexusMenu));
        close();
        run(() -> dev.convergence.nexus.client.NexusClient.launch(() -> mc.setScreen(Tree.make())));
        until(() -> mc.screen != null, 3000);
        sleep(500);
        round(k, "tree");
        close();
        close();
    }
    static final class Tree { static net.minecraft.client.gui.screens.Screen make() { return new com.tyzsskills.impl.client.screen.MainMenu(); } }
}
