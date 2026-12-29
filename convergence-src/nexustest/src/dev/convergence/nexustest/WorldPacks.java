package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.config.Configurator;

/** The list of resource packs: what the game knows, what the screen shows, and how long loading them all takes, part by part (in latest.log: ProfiledReloadInstance). */
final class WorldPacks {
    static List<Pack> children(Pack p) { List<Pack> out = new ArrayList<>(); for (Pack c : p.getChildren()) { out.add(c); out.addAll(children(c)); } return out; }

    private static net.minecraft.client.gui.screens.packs.PackSelectionModel model() {
        try { var f = PackSelectionScreen.class.getDeclaredField("model"); f.setAccessible(true); return (net.minecraft.client.gui.screens.packs.PackSelectionModel) f.get(mc.screen); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    private static void update() { run(() -> { try { var m = model().getClass().getDeclaredMethod("updateRepoSelectedList"); m.setAccessible(true); m.invoke(model()); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
    /** Left list, then right list. */
    private static List<String> rows() { return client(() -> java.util.stream.Stream.concat(model().getUnselected(), model().getSelected()).map(e -> e.getTitle().getString()).toList()); }

    static void main() throws Exception {
        sleep(3000);
        List<Pack> all = client(() -> List.copyOf(mc.getResourcePackRepository().getAvailablePacks()));
        List<Pack> on = client(() -> List.copyOf(mc.getResourcePackRepository().getSelectedPacks()));
        for (Pack p : all) log("pack\t" + p.getId() + "\t" + p.getTitle().getString().replaceAll("\\s+", " ") + "\t" + (p.isHidden() ? "hidden" : "shown") + "\t" + (p.isRequired() ? "required" : "optional") + "\t" + (on.contains(p) ? "on" : "off") + "\t" + p.getDescription().getString().replaceAll("\\s+", " ") + "\tchildren " + children(p).size());
        log("order " + on.stream().map(Pack::getId).toList());
        log("options " + client(() -> mc.options.resourcePacks + " incompatible " + mc.options.incompatibleResourcePacks));
        run(() -> mc.setScreen(new PackSelectionScreen(mc.getResourcePackRepository(), r -> mc.setScreen(null), mc.getResourcePackDirectory(), Component.literal("Packs"))));
        sleep(1500);
        List<String> few = rows();
        shot("packs");
        log("rows: " + few);
        check("the list is short: " + few.size(), few.size() <= 9);
        check("the pack's own are in it", few.stream().anyMatch(t -> t.contains("Ashen")) && few.stream().anyMatch(t -> t.contains("Convergence Fixes")) && few.stream().anyMatch(t -> t.contains("Effect Icons")));
        // one step down with the arrow passes a pack that can be seen
        run(() -> model().getSelected().toList().get(0).moveDown());
        sleep(300);
        List<String> moved = rows();
        int at = few.size() - (int) (long) client(() -> model().getSelected().count());
        check("the arrow moves one row: " + moved.subList(at, moved.size()), moved.get(at + 1).equals(few.get(at)) && moved.get(at).equals(few.get(at + 1)));
        run(() -> model().getSelected().toList().get(1).moveUp());
        sleep(300);
        var all2 = client(() -> mc.screen.children().stream().filter(c -> c instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().equals("Show all")).findFirst());
        check("there is a button for all of them", all2.isPresent());
        if (all2.isPresent()) {
            run(() -> ((net.minecraft.client.gui.components.Button) all2.get()).onPress()); sleep(500);
            List<String> every = rows();
            shot("packs_all");
            long known = client(() -> mc.getResourcePackRepository().getAvailablePacks().stream().filter(p -> !p.isHidden()).count());
            log("not on the screen though not hidden: " + client(() -> mc.getResourcePackRepository().getAvailablePacks().stream().filter(p -> !p.isHidden() && !every.contains(p.getTitle().getString())).map(Pack::getId).toList()));
            check("it shows all " + known + ": " + every.size(), every.size() >= known - 1);
            run(() -> ((net.minecraft.client.gui.components.Button) all2.get()).onPress()); sleep(300);
        }
        update();
        check("the same packs are on in the same order after the screen", client(() -> mc.getResourcePackRepository().getSelectedPacks().stream().map(Pack::getId).toList()).equals(on.stream().map(Pack::getId).toList()));
        run(() -> mc.setScreen(null));
        same();
        Configurator.setLevel("net.minecraft.server.packs.resources.ReloadableResourceManager", Level.DEBUG);
        for (int i = 0; i < Integer.getInteger("nexustest.reloads", 3); i++) {
            long t = System.nanoTime();
            var done = client(() -> mc.reloadResourcePacks());
            Map<String, Integer> own = new HashMap<>(), who = new HashMap<>(), render = new HashMap<>(); int[] n = new int[2];
            while (!done.isDone()) { sleep(25); if (i == 1) sample(own, who, render, n); }
            if (i == 1) { log("samples of busy workers " + n[0] + " in " + n[1] + " looks"); top("inside", own); top("reload part", who); top("render thread", render); }
            log("reload " + (i + 1) + " took " + (System.nanoTime() - t) / 1000000 + " ms");
            sleep(1500);
        }
        check("the same packs are on after it", client(() -> mc.getResourcePackRepository().getSelectedPacks().stream().map(Pack::getId).toList()).equals(on.stream().map(Pack::getId).toList()));
    }

    /** Every folder of every zip pack: the game's answer against a plain walk through the zip. */
    private static void same() throws Exception {
        int folders = 0, files = 0; List<String> wrong = new ArrayList<>();
        for (var pack : client(() -> mc.getResourcePackRepository().openAllSelected())) try (pack) {
            if (!(pack instanceof net.minecraft.server.packs.FilePackResources)) continue;
            File zip = new File(System.getProperty("nexustest.rp", mc.getResourcePackDirectory().toString()), pack.packId().replace("file/", ""));
            if (!zip.isFile()) { log("no file for " + pack.packId()); continue; }
            Map<String, java.util.Set<String>> want = new HashMap<>();
            try (var z = new java.util.zip.ZipFile(zip)) {
                for (var e : java.util.Collections.list(z.entries())) {
                    String[] p = e.getName().split("/", 4);
                    if (e.isDirectory() || p.length < 4 || !p[0].equals("assets") || net.minecraft.resources.ResourceLocation.tryBuild(p[1], p[2] + "/" + p[3]) == null) continue;
                    want.computeIfAbsent(p[1] + "/" + p[2], k -> new java.util.HashSet<>()).add(p[2] + "/" + p[3]);
                }
            }
            for (var w : want.entrySet()) {
                String[] k = w.getKey().split("/"); java.util.Set<String> got = new java.util.HashSet<>(); int[] empty = {0};
                pack.listResources(net.minecraft.server.packs.PackType.CLIENT_RESOURCES, k[0], k[1], (id, in) -> { got.add(id.getPath()); if (in == null) empty[0]++; });
                folders++; files += got.size();
                if (!got.equals(w.getValue()) || empty[0] > 0) wrong.add(pack.packId() + ": " + w.getKey());
            }
        }
        check("folders of zip packs list the same files as before: " + folders + " folders, " + files + " files, wrong " + wrong, folders > 50 && wrong.isEmpty());
    }

    private static void top(String what, Map<String, Integer> m) { m.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(45).forEach(e -> log("  " + what + "\t" + e.getValue() + "\t" + e.getKey())); }

    /** Where the threads that load are: each method once per stack, and the first frame that is not the game's, Java's or a library's. */
    private static void sample(Map<String, Integer> own, Map<String, Integer> who, Map<String, Integer> render, int[] n) {
        n[1]++;
        for (var e : Thread.getAllStackTraces().entrySet()) {
            Thread t = e.getKey(); StackTraceElement[] s = e.getValue();
            boolean main = t.getName().equals("Render thread");
            if (t.getState() != Thread.State.RUNNABLE && t.getState() != Thread.State.BLOCKED || s.length < 3 || !(main || t.getName().contains("Worker") || t.getName().contains("ForkJoin") || t.getName().contains("Reload"))) continue;
            if (s[0].getMethodName().startsWith("park") || s[0].getMethodName().equals("awaitWork")) continue;
            if (!main) n[0]++;
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (int i = 0; i < s.length; i++) {
                String c = s[i].getClassName(), k = c + "." + s[i].getMethodName();
                if (c.startsWith("java.util.") || c.startsWith("java.lang.") || c.startsWith("jdk.")) continue;
                if (seen.add(k)) (main ? render : own).merge(k, 1, Integer::sum);
            }
            if (!main) for (int i = s.length - 1; i >= 0; i--) { String c = s[i].getClassName(); if (c.startsWith("java") || c.startsWith("jdk") || c.contains("SimpleReloadInstance") || c.contains("ReloadInstance") || c.contains("PreparableReload")) continue; who.merge(c + "." + s[i].getMethodName(), 1, Integer::sum); break; }
        }
    }
}
