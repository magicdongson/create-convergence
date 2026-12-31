package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * One small stage with everything a shader pack may get wrong: ores, lamps, clear, coloured and tinted glass, water, lava, a room to look out of
 * while it rains, a cow and an item. "scene" shows it with the shader pack of the run at several times and in all three dimensions; "extras"
 * shows it without one, with each of the looks tried for the pack switched on alone.
 */
final class VistaScene {
    private static int x, y, z;
    private static void set(int dx, int dy, int dz, String b) { Looks.cmd("setblock %d %d %d %s".formatted(x + dx, y + dy, z + dz, b)); }
    private static void box(int a, int b, int c, int d, int e, int f, String s) { Looks.cmd("fill %d %d %d %d %d %d %s".formatted(x + a, y + b, z + c, x + d, y + e, z + f, s)); }

    private static void build() {
        BlockPos q = null;
        for (String b : List.of("minecraft:plains", "minecraft:forest")) {
            var f = server(p -> p.server.overworld().findClosestBiome3d(h -> h.is(ResourceLocation.parse(b)), new BlockPos(0, 70, 0), 3200, 32, 64));
            if (f != null) { q = f.getFirst(); break; }
        }
        BlockPos at = q; Vista.at(at.getX() + .5, 140, at.getZ() + .5, 0, 20); sleep(6000);
        x = at.getX(); z = at.getZ(); y = server(p -> p.server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z)) + 6;
        log("scene at %d %d %d".formatted(x, y, z)); stage();
    }
    /** The stage lies before the eye, which looks south (yaw 0). */
    private static void stage() {
        box(-9, -1, 0, 9, 6, 16, "air"); box(-9, -1, 4, 9, -1, 16, "stone_bricks"); box(-9, 0, 14, 9, 3, 14, "deepslate");
        String[] ores = {"iron_ore", "gold_ore", "diamond_ore", "redstone_ore[lit=true]", "emerald_ore", "lapis_ore", "copper_ore", "nether_gold_ore", "ancient_debris"};
        for (int i = 0; i < ores.length; i++) set(-8 + i * 2, 1 + i % 2, 14, ores[i]);
        String[] lamps = {"lantern", "torch", "sea_lantern", "glowstone", "shroomlight", "sculk_catalyst", "amethyst_block", "soul_lantern", "redstone_torch"};
        for (int i = 0; i < lamps.length; i++) set(-8 + i * 2, 0, 11, lamps[i]);
        String[] glass = {"glass", "white_stained_glass", "red_stained_glass", "blue_stained_glass", "tinted_glass", "ice", "slime_block"};
        for (int i = 0; i < glass.length; i++) box(-8 + i * 2, 0, 8, -8 + i * 2, 1, 8, glass[i]);
        box(5, -1, 5, 9, -1, 9, "stone_bricks"); box(6, -1, 6, 8, -1, 8, "water"); box(6, -2, 6, 8, -2, 8, "white_concrete"); box(-9, -1, 5, -7, -1, 6, "stone_bricks"); set(-8, -1, 5, "lava"); set(-8, -2, 5, "stone");
        srv(p -> { var c = net.minecraft.world.entity.EntityType.COW.create(p.serverLevel()); c.setNoAi(true); c.moveTo(x + 2.5, y, z + 6.5, 150, 0); p.serverLevel().addFreshEntity(c); });
    }
    private static void eye() { Vista.at(x + .5, y + 2, z - 1.5, 0, 12); }
    /** A picture that is neither black nor white, so a pack that fails to draw does not go by unseen. */
    private static void look(String n, boolean lit) {
        shot(n);
        try (NativeImage i = Vista.picture()) {
            double[] m = Vista.mean(i, 0, 0, i.getWidth(), i.getHeight()); double l = (m[0] + m[1] + m[2]) / 3;
            log("SCENE %-26s mean %s".formatted(n, Vista.hex(m))); check(n + ": the picture is neither black nor white", l > (lit ? .015 : .0005) && l < .9);
        }
    }
    static void scene() throws Exception {
        build(); boolean on = Vista.SHADERS; Light.shaders(on);
        for (String t : List.of("6000", "12600", "18000")) { Looks.cmd("time set " + t); eye(); sleep(on ? 6000 : 1500); look("scene_" + t, !t.equals("18000")); if (t.equals("6000")) Vista.cost("scene"); }
        Looks.cmd("time set 6000"); Looks.cmd("weather rain 1000000"); eye(); sleep(12000); look("scene_rain", true); Vista.cost("scene_rain");
        // out of a room with panes, in the rain
        box(-3, -1, -9, 3, 4, -3, "oak_planks"); box(-2, 0, -8, 2, 3, -4, "air"); box(-2, 0, -3, 2, 3, -3, "glass_pane"); set(0, 0, -8, "lantern");
        Vista.at(x + .5, y, z - 6.5, 0, 0); sleep(20000); look("scene_window", true);
        Looks.cmd("weather clear 1000000"); sleep(8000);
        for (String[] d : new String[][] {{"the_nether", "nether_quartz_ore"}, {"the_end", "end_stone"}}) {
            var key = ResourceKey.create(Registries.DIMENSION, ResourceLocation.withDefaultNamespace(d[0]));
            int h = d[0].equals("the_end") ? 90 : 70, r = d[0].equals("the_end") ? 60 : 0;
            srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.server.getLevel(key), r + .5, h, .5, 0, 5); }); sleep(5000);
            int ox = x, oy = y, oz = z; x = r; y = h; z = 2;
            box(-9, -2, -4, 9, 8, 20, "air"); stage(); box(-9, 0, 14, 9, 0, 14, d[1]);
            srv(p -> p.teleportTo(p.server.getLevel(key), x + .5, y + 2, z - 1.5, 0, 12)); sleep(9000); look("scene_" + d[0], false);
            x = ox; y = oy; z = oz;
        }
        eye(); sleep(4000);
        if (on) { Light.shaders(false); sleep(3000); look("scene_back_plain", true); Light.shaders(true); sleep(3000); look("scene_back_shader", true); }
    }

    // ---- looks tried for the pack ----
    static void shine(boolean on) {
        if (!net.neoforged.fml.ModList.get().isLoaded("shine")) return;
        run(() -> { try {
            Class<?> c = Class.forName("com.bloom.client.config.BloomConfig"); Object d = c.getMethod("copy").invoke(null); d.getClass().getField("enabled").setBoolean(d, on); c.getMethod("set", d.getClass()).invoke(null, d);
            Class<?> m = Class.forName("com.bloom.client.coloredlight.ColoredLightConfigManager"); Object l = m.getMethod("get").invoke(null); l.getClass().getField("enabled").setBoolean(l, on); m.getMethod("setAndSave", l.getClass()).invoke(null, l);
            Class<?> r = Class.forName("com.bloom.client.rimlight.config.RimLightConfigManager"); Object q = r.getMethod("get").invoke(null);
            for (var f : q.getClass().getDeclaredFields()) if (f.getName().toLowerCase().contains("enable") || f.getName().toLowerCase().contains("mode")) { f.setAccessible(true); log("rim " + f + " = " + f.get(q)); if (f.getType() == boolean.class) f.setBoolean(q, on); else if (f.getType() == int.class) f.setInt(q, on ? 1 : 0); }
            r.getMethod("setAndSave", q.getClass()).invoke(null, q);
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        sleep(1500);
    }
    /** Which of the resource packs being tried is on; none for "". */
    static void packs(String extra) {
        if (client(() -> mc.getResourcePackRepository().getAvailableIds().stream().noneMatch(i -> i.contains("Visual Effects") || i.contains("sunbathing")))) return;
        run(() -> {
            var r = mc.getResourcePackRepository(); var l = new ArrayList<>(r.getSelectedIds());
            l.removeIf(i -> i.contains("Visual Effects") || i.contains("sunbathing"));
            if (!extra.isEmpty()) l.add(extra);
            r.setSelected(l);
        });
        var f = client(() -> mc.reloadResourcePacks()); f.join(); sleep(4000);
    }
    static void extras() throws Exception {
        Light.shaders(false); boolean shine = net.neoforged.fml.ModList.get().isLoaded("shine");
        var there = client(() -> List.copyOf(mc.getResourcePackRepository().getAvailableIds())); log("packs " + there);
        if (shine) shine(false); packs(""); build();
        var tries = new ArrayList<>(List.of("none"));
        if (shine) tries.add("shine");
        for (String i : there) if (i.contains("Visual Effects") || i.contains("sunbathing")) tries.add(i);
        tries.add("none2");
        for (String t : tries) {
            String n = t.replace("file/", "").replaceAll("[^A-Za-z0-9]+.*", "").toLowerCase();
            if (t.equals("shine")) shine(true); else packs(t.startsWith("none") ? "" : t);
            for (String at : List.of("6000", "23500", "18000")) { Looks.cmd("time set " + at); eye(); if (at.equals("23500")) Vista.at(x + .5, y + 2, z + 2.5, -90, 0); sleep(4000); look("extra_" + n + "_" + at, !at.equals("18000")); if (!at.equals("23500")) Vista.cost("extra_" + n + "_" + at); }
            if (t.equals("shine")) shine(false);
        }
        packs("");
    }
}
