package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

import com.sorted.config.ConfigManager;
import dev.convergence.nexus.NexusMenu;

/** Storing in nearby chests, on a server: Sorted works through real chest screens there. Part "old" is for a Nexus jar and settings from before the fix. */
final class Store {
    static boolean in(int x, int z, String item, int n) {
        return console("execute if items block " + x + " -60 " + z + " container.* " + item, "execute store result score n t if items block " + x + " -60 " + z + " container.* " + item, "scoreboard players get n t").contains("n has " + n + " ");
    }
    static int carried(String item) {
        String s = console("execute store result score n t if items entity Guest container.* " + item, "scoreboard players get n t");
        int i = s.lastIndexOf("n has ");
        return i < 0 ? -1 : Integer.parseInt(s.substring(i + 6).split(" ")[0]);
    }
    /** Presses the store button, as a player does, and waits until Sorted is done. */
    static void store() {
        if (nexus() == null) open();
        tab("equipment");
        double[] p = client(() -> { for (var w : nexus().children()) if (w instanceof net.minecraft.client.gui.components.AbstractWidget b && b.visible && b.getX() > nexus().getGuiLeft() + 100 + 110 && b.getX() < nexus().getGuiLeft() + 100 + 135) return new double[]{b.getX() + 8, b.getY() + 8}; return null; });
        if (p == null) { check("store button found", false); return; }
        click(p[0], p[1], 0);
        sleep(3500);
    }

    static void main() {
        boolean old = System.getProperty("nexustest.part", "").equals("old");
        hear("hosting");
        connect("joined the server");
        run(() -> { ConfigManager.get().walkQuickStack = true; ConfigManager.get().scanFreshnessSeconds = old ? 30 : 0; });
        console("scoreboard objectives add t dummy", "gamerule sendCommandFeedback true", "gamerule doImmediateRespawn true", "clear Guest", "tp Guest 0.5 -60 0.5 0 20", "kill @e[type=item]", "fill -12 -60 -12 12 -57 12 air",
                "setblock 2 -60 2 chest", "setblock -2 -60 2 barrel", "setblock 0 -60 11 chest",
                "item replace block 2 -60 2 container.0 with cobblestone 1", "item replace block -2 -60 2 container.0 with dirt 1", "item replace block 0 -60 11 container.0 with iron_ingot 1");
        sleep(1500);
        // 1: plain
        console("item replace entity Guest inventory.0 with cobblestone 10", "item replace entity Guest inventory.1 with dirt 10");
        store();
        check("items go to the chest and the barrel", in(2, 2, "cobblestone", 11) && in(-2, 2, "dirt", 11));
        // 2: somebody else puts something new in a chest that is already known
        sleep(16000);
        console("item replace block 2 -60 2 container.5 with diamond 1", "item replace entity Guest inventory.0 with diamond 10");
        store();
        check("a chest changed by somebody else is noticed (carried " + carried("diamond") + ")", in(2, 2, "diamond", 11));
        // 3: over and over, with a chest for one of the items out of reach
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        console("clear Guest", "tp Guest 0.5 -60 8.5 0 20", "item replace entity Guest inventory.2 with iron_ingot 3");
        sleep(1000);
        store();
        check("the far chest is known now", in(0, 11, "iron_ingot", 4));
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        console("tp Guest 0.5 -60 0.5 0 20");
        sleep(1000);
        int good = 0;
        for (int i = 1; i <= 6; i++) {
            console("item replace entity Guest inventory.0 with cobblestone 5", "item replace entity Guest inventory.1 with dirt 5", "item replace entity Guest inventory.2 with iron_ingot 3");
            store();
            boolean ok = carried("cobblestone") == 0 && carried("dirt") == 0;
            log("press " + i + ": " + (ok ? "stored" : "NOT stored, still carrying " + carried("cobblestone") + " cobblestone and " + carried("dirt") + " dirt"));
            if (ok) good++; else console("item replace entity Guest inventory.0 with air", "item replace entity Guest inventory.1 with air");
        }
        check("every press stores (" + good + " of 6)", good == 6);
        if (!old) {
            check("nothing was lost or copied", in(2, 2, "cobblestone", 41) && in(-2, 2, "dirt", 41) && in(0, 11, "iron_ingot", 4) && carried("iron_ingot") == 3);
            // 4: with a backpack open
            console("give Guest backpacked:backpack");
            run(() -> { if (mc.screen != null) mc.screen.onClose(); });
            settle();
            open();
            quick(find(pack()));
            sleep(500);
            check("backpack page", tab("backpack/0"));
            console("item replace entity Guest inventory.0 with cobblestone 7");
            settle();
            shot("store_pack");
            double[] g = client(() -> new double[]{nexus().getGuiLeft(), nexus().getGuiTop()});
            int y = client(() -> { for (var w : nexus().children()) if (w instanceof net.minecraft.client.gui.components.AbstractWidget b && b.visible && b.getX() > nexus().getGuiLeft() + 200) return b.getY() + 8; return 0; });
            click(g[0] + packButton() + 8, y, 0);
            sleep(3500);
            check("the chest button works with a backpack open", carried("cobblestone") == 0 && in(2, 2, "cobblestone", 48));
        }
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        disconnect();
        say("left");
    }
    static int packButton() { try { var f = dev.convergence.nexus.client.NexusScreen.class.getDeclaredField("MAIN_X"); f.setAccessible(true); return f.getInt(null) + 80; } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
}
