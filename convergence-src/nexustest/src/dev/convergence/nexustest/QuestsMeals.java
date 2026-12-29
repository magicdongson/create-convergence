package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.GameType;

/** Eating animations: every food has one, off changes nothing, eating takes as long as before. Needs --jar mealtime.jar.
 *  With --part quick only the pictures of a few foods, for a run with shaders or with another mod that moves the hands. */
final class QuestsMeals {

    // By name, so that this folder still builds where the mod is not installed.
    private static Object call(String type, Object on, String method, Object... a) {
        try {
            Class<?> c = Class.forName("dev.convergence.mealtime." + type);
            for (var m : c.getMethods()) if (m.getName().equals(method) && m.getParameterCount() == a.length) return m.invoke(on, a);
            throw new NoSuchMethodException(method);
        } catch (java.lang.reflect.InvocationTargetException x) { throw new RuntimeException(x.getCause()); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); }
    }
    private static boolean on() { return (boolean) call("Mealtime", null, "on"); }
    private static boolean busy() { return (boolean) call("Mealtime", null, "busy"); }
    private static void set(boolean v) { call("Mealtime", null, "set", v); }
    private static long drawn() { try { return Class.forName("dev.convergence.mealtime.Meal").getField("drawn").getLong(null); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }
    private static boolean punchy() { try { return (boolean) Class.forName("punchy.api.PunchyApi").getMethod("isActive").invoke(null); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }
    private static boolean original() { Object m = call("Meal", null, "current"); return m != null && (boolean) call("Meal", m, "original"); }

    /** Anything that is food or is eaten or drunk, by a rule that does not ask the mod. */
    private static List<ItemStack> edibles() {
        List<ItemStack> l = new ArrayList<>();
        for (Item i : BuiltInRegistries.ITEM) {
            ItemStack s = i.getDefaultInstance();
            if (s.isEmpty() || i instanceof net.minecraft.world.item.ThrowablePotionItem) continue; // thrown, never drunk
            if (s.has(DataComponents.FOOD) || s.getUseAnimation() == UseAnim.EAT || s.getUseAnimation() == UseAnim.DRINK) l.add(s);
        }
        return l;
    }
    static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }

    private static void give(ItemStack s, int food) {
        srv(p -> { p.stopUsingItem(); p.removeAllEffects(); p.getFoodData().setFoodLevel(food); p.getInventory().clearContent(); p.getInventory().selected = 0; p.getInventory().setItem(0, s.copyWithCount(Math.min(8, s.getMaxStackSize()))); });
        run(() -> mc.player.getInventory().selected = 0);
        until(() -> ItemStack.isSameItem(mc.player.getMainHandItem(), s), 3000);
        sleep(500);
    }
    private static NativeImage picture() { NativeImage[] i = {null}; run(() -> i[0] = Screenshot.takeScreenshot(mc.getMainRenderTarget())); return i[0]; }
    private static void save(NativeImage i, String name) throws Exception { i.writeToFile(new File(mc.gameDirectory, "screenshots/" + name + ".png")); }
    /** Starts a meal on this side only. The key has to be down, or the game lets go in the next tick. */
    private static void bite() { mc.options.keyUse.setDown(true); mc.player.startUsingItem(InteractionHand.MAIN_HAND); }
    private static void stop() { mc.options.keyUse.setDown(false); mc.player.stopUsingItem(); }
    /** Holds an exact moment of the meal, so that two pictures can be compared. */
    private static NativeImage moment(ItemStack s, float t) {
        NativeImage[] out = {null};
        run(() -> { mc.player.getInventory().setItem(0, s.copyWithCount(1)); bite(); });
        int len = client(() -> s.getUseDuration(mc.player));
        long end = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < end && client(() -> mc.player.isUsingItem() && mc.player.getTicksUsingItem() < (int) (len * t))) sleep(10);
        check(BuiltInRegistries.ITEM.getKey(s.getItem()) + " is still being eaten in the picture at " + (int) (t * 100), client(() -> mc.player.isUsingItem()));
        out[0] = picture();
        run(QuestsMeals::stop);
        sleep(150);
        return out[0];
    }
    /** How long the use key has to be held until one is gone, in ms, or -1. */
    private static long eat(ItemStack s) {
        give(s, 4);
        int had = server(p -> p.getInventory().getItem(0).getCount());
        long start = System.currentTimeMillis();
        run(() -> mc.options.keyUse.setDown(true));
        boolean gone = until(() -> !ItemStack.isSameItem(mc.player.getMainHandItem(), s) || mc.player.getMainHandItem().getCount() < had, 12000);
        long took = System.currentTimeMillis() - start;
        run(() -> mc.options.keyUse.setDown(false));
        sleep(300);
        return gone ? took : -1;
    }

    private static void more(List<String> l) throws Exception {
        for (String n : l) for (float t : new float[] {0.3F, 0.6F}) { NativeImage i = moment(item(n, 1), t); save(i, "more_" + n.replace(':', '_') + "_" + (int) (t * 100)); i.close(); }
    }

    static void main() throws Exception {
        new File(mc.gameDirectory, "screenshots").mkdirs();
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.SURVIVAL);
            var l = p.serverLevel(); l.setDayTime(5000);
            BlockPos o = p.blockPosition().above(30);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-6, -1, -6), o.offset(6, 6, 6))) l.setBlock(b, b.getY() < o.getY() || b.getZ() == o.getZ() + 6 ? net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            p.teleportTo(l, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 0);
        });
        sleep(4000);
        check("off by default", !client(QuestsMeals::on));

        // every food of the pack
        List<ItemStack> all = client(QuestsMeals::edibles);
        Map<String, List<String>> kinds = new TreeMap<>();
        List<String> none = new ArrayList<>(), instant = new ArrayList<>(), own = new ArrayList<>(), uneaten = new ArrayList<>();
        run(() -> set(true));
        for (ItemStack s : all) {
            String id = id(s);
            String is = client(() -> {
                try {
                    if (s.getUseDuration(mc.player) <= 0) return "instant";
                    Object k = call("Kind", null, "of", s), f = call("Food", null, "of", s);
                    if (!(boolean) call("Food", f, "solid") && ((int) call("Food", f, "cells") == 0 || (int) call("Food", f, "left", 1F) >= (int) call("Food", f, "left", 0F))) uneaten.add(id);
                    return k.toString();
                } catch (Throwable x) { return "none " + x; }
            });
            if (is.startsWith("none")) none.add(id + " " + is); else if (is.equals("instant")) instant.add(id); else kinds.computeIfAbsent(is, k -> new ArrayList<>()).add(id);
        }
        kinds.forEach((k, v) -> log("kind " + k + " " + v.size() + ": " + String.join(" ", v)));
        log("no time to eat: " + instant.size() + " " + instant);
        log("pictures bites do not change: " + uneaten);
        // off is the same picture as before the switch was ever used, on is another
        run(() -> mc.options.bobView().set(false)); // the display stays: without it the game draws no hands at all
        String[] looks = {"minecraft:cooked_beef", "minecraft:bread", "minecraft:sweet_berries", "minecraft:cooked_chicken", "minecraft:mushroom_stew", "minecraft:honey_bottle", "minecraft:potion", "minecraft:apple"};
        for (String n : looks) {
            ItemStack s = item(n, 1);
            long first = drawn();
            for (float t : new float[] {0.3F, 0.55F, 0.8F}) { run(() -> set(true)); NativeImage i = moment(s, t); save(i, n.substring(10) + "_" + (int) (t * 100)); i.close(); }
            check("on: " + n + " is drawn", drawn() > first);
            run(() -> set(false));
            long before = drawn();
            NativeImage i = moment(s, 0.55F); save(i, n.substring(10) + "_off"); i.close();
            check("off: nothing of the mod is drawn for " + n, drawn() == before && !client(QuestsMeals::busy));
        }
        if (net.neoforged.fml.ModList.get().isLoaded("punchy")) {
            ItemStack s = item("minecraft:bread", 1);
            for (boolean v : new boolean[] {true, false}) {
                run(() -> { set(v); mc.player.getInventory().setItem(0, s.copy()); bite(); }); sleep(500);
                check("Punchy " + (v ? "stands aside during a meal" : "has the hands while the switch is off"), client(QuestsMeals::punchy) != v);
                run(QuestsMeals::stop); sleep(200);
                check("Punchy is back after the meal", client(QuestsMeals::punchy));
            }
        }
        if (System.getProperty("nexustest.part", "").equals("quick")) {
            run(() -> set(true));
            more(List.of("kaleidoscope_cookery:blaze_lamb_chop", "kaleidoscope_cookery:flower_tea", "farmersdelight:roast_chicken", "farmersdelight:barbecue_stick", "ends_delight:chorus_fruit_popsicle", "kaleidoscope_cookery:glow_berry_skewer", "minecraft:carrot", "kaleidoscope_nether:blazing_kabob", "mynethersdelight:tear_popsicle", "flavorbuffs:reptile_kebab", "ends_delight:bubble_tea", "ends_delight:ender_noodle"));
            run(() -> set(false));
            return;
        }
        // more dishes: four of each kind
        run(() -> set(true));
        List<String> more = new ArrayList<>();
        kinds.forEach((k, v) -> { List<String> m = v.stream().filter(x -> !x.startsWith("minecraft:")).toList(); for (int i = 0; i < Math.min(4, m.size()); i++) more.add(m.get(i * m.size() / Math.min(4, m.size()))); });
        more(more);
        ItemStack beef = item("minecraft:cooked_beef", 1);
        run(() -> mc.options.mainHand().set(net.minecraft.world.entity.HumanoidArm.LEFT)); sleep(500);
        NativeImage i = moment(beef, 0.55F); save(i, "left_handed"); i.close();
        run(() -> mc.options.mainHand().set(net.minecraft.world.entity.HumanoidArm.RIGHT));

        // as long as before
        for (String n : new String[] {"minecraft:bread", "minecraft:mushroom_stew", "minecraft:honey_bottle", "minecraft:dried_kelp"}) {
            run(() -> set(false)); long off = eat(item(n, 1));
            run(() -> set(true)); long on = eat(item(n, 1));
            log("eating " + n + ": off " + off + " ms, on " + on + " ms");
            check(n + " is eaten in the same time", off > 0 && on > 0 && Math.abs(on - off) < 350);
        }
        // the switch in the game's settings
        run(() -> { set(false); mc.setScreen(new net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen(null, mc.options)); });
        sleep(800);
        boolean found = client(() -> {
            for (var c : mc.screen.children()) if (c instanceof net.minecraft.client.gui.components.ContainerObjectSelectionList<?> l) for (var e : l.children()) for (var w : e.children())
                if (w instanceof net.minecraft.client.gui.components.AbstractWidget b && b.getMessage().getString().startsWith("Eating Animations")) { l.setScrollAmount(l.getMaxScroll()); ((net.minecraft.client.gui.components.AbstractButton) b).onPress(); return true; }
            return false;
        });
        sleep(500);
        shot("settings");
        check("the switch is in Options > Accessibility and turns it on", found && client(QuestsMeals::on));
        run(() -> { set(false); mc.setScreen(null); });
        check("the switch is kept in the file", java.nio.file.Files.readString(mc.gameDirectory.toPath().resolve("config/mealtime-client.toml")).contains("enabled = false"));
        // and really drawn, one after the other
        List<String> blank = new ArrayList<>();
        run(() -> set(true));
        int n0 = 0; long began = System.currentTimeMillis();
        for (ItemStack s : all) {
            String id = id(s);
            if (instant.contains(id)) continue;
            boolean ok = client(() -> { mc.player.getInventory().selected = 0; mc.player.getInventory().setItem(0, s.copyWithCount(1)); bite(); return mc.player.isUsingItem(); });
            long from = drawn();
            boolean seen = ok && until(() -> drawn() > from && busy() && ItemStack.isSameItem(mc.player.getUseItem(), s), 1500);
            if (seen && client(QuestsMeals::original)) own.add(id);
            if (!seen) blank.add(id);
            run(QuestsMeals::stop);
            sleep(15);
            if (++n0 % 50 == 0) log("looked at " + n0 + ", blank " + blank.size() + ", " + (System.currentTimeMillis() - began) / 1000 + " s");
        }
        int can = all.size() - instant.size();
        log("edible " + all.size() + ", eaten over time " + can + ", drawn " + (can - blank.size()) + ", with the authors' own animation " + own.size() + " " + own);
        check("every food that takes time to eat has a kind: " + none, none.isEmpty());
        check("every one of the " + can + " is drawn, missing: " + blank, blank.isEmpty());
        run(() -> mc.player.getInventory().setItem(0, ItemStack.EMPTY));
        // each dish with an animation of its own
        more(own);
        run(() -> set(false));
    }
}
