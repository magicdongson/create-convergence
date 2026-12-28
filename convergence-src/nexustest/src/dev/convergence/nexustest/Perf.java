package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Tick time and memory of one build. perf.py runs this for the old and the new build on copies of one world and compares.
 * -Dnexustest.part=make    makes that world: normal terrain, fixed seed, night, everything around the player generated
 * otherwise                opens it and writes perf.tsv: name, value
 * Nothing here may use a class of worldtiers: the old build does not have it.
 */
final class Perf {
    private static final int SIDE = 16, MOBS = 100, MACHINES = 60;
    private static volatile List<Long> times;   // null: not recording
    private static long began;
    private static final List<String> OUT = new ArrayList<>();

    static void main() throws Exception {
        if (System.getProperty("nexustest.part", "").equals("make")) { make(); return; }
        put("start_s", ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, ServerTickEvent.Pre.class, e -> began = System.nanoTime());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ServerTickEvent.Post.class, e -> { var l = times; if (l != null) l.add(System.nanoTime() - began); });
        long t = System.nanoTime();
        run(() -> mc.createWorldOpenFlows().openWorld("nexustest", () -> {}));
        inWorld("the world of the old build opens");
        put("open_s", (System.nanoTime() - t) / 1e9);
        srv(p -> { p.setGameMode(GameType.SURVIVAL); command(p, "effect give @s minecraft:resistance infinite 4 true"); command(p, "effect give @s minecraft:saturation infinite 0 true"); command(p, "kill @e[type=!player]"); });
        sleep(30000);   // chunks, light and the just-in-time compiler
        put("heap_mb", heap());

        measure("quiet", 60);

        BlockPos ground = server(p -> p.serverLevel().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, p.blockPosition()));
        BlockPos hall = ground.above(30);
        int set = server(p -> machines(p, hall));
        check("machines stand: " + set + " of " + 2 * MACHINES, set == 2 * MACHINES);
        sleep(10000);
        measure("machines", 60);
        int busy = server(p -> made(p, hall));
        check("machines made something: " + busy + " of " + 2 * MACHINES, busy == 2 * MACHINES);
        fill(hall, "air");

        fill(hall, "stone");
        srv(p -> { for (int i = 0; i < MOBS; i++) command(p, "summon minecraft:" + List.of("zombie", "skeleton", "spider", "creeper").get(i % 4) + " " + (hall.getX() - 12 + i % 25) + " " + (hall.getY() + 1) + " " + (hall.getZ() - 12 + i * 7 % 25) + " {PersistenceRequired:1b}"); });
        sleep(10000);
        int before = server(Perf::mobs);
        measure("mobs", 60);
        int after = server(Perf::mobs);
        put("mobs_count", (before + after) / 2.0);
        check("the mobs stay: " + before + ", then " + after, before >= MOBS * .9 && after >= MOBS * .8);
        srv(p -> command(p, "kill @e[type=!player]"));
        fill(hall, "air");
        sleep(5000);

        srv(p -> command(p, "gamerule doMobSpawning true"));
        sleep(30000);   // until the caps are filled
        before = server(Perf::mobs);
        measure("spawning", 120);
        after = server(Perf::mobs);
        put("spawning_count", (before + after) / 2.0);
        check("mobs spawn by themselves: " + before + ", then " + after, after > 0);
        shot("perf_end");
        srv(p -> { command(p, "gamerule doMobSpawning false"); command(p, "kill @e[type=!player]"); });
        sleep(3000);

        for (int i = 0; i < 2; i++) {   // the first is the warm-up
            long r = System.nanoTime();
            var s = mc.getSingleplayerServer();
            s.submit(() -> s.reloadResources(s.getPackRepository().getSelectedIds())).join().get();
            if (i == 1) put("reload_s", (System.nanoTime() - r) / 1e9);
            sleep(5000);
        }
        put("recipes", server(p -> p.serverLevel().getRecipeManager().getRecipes().size()));
        put("heap_end_mb", heap());
        Files.write(mc.gameDirectory.toPath().resolve("perf.tsv"), OUT);
        check("numbers written", true);
    }

    private static void make() {
        run(() -> {
            GameRules r = new GameRules();
            r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null); r.getRule(GameRules.RULE_DAYLIGHT).set(false, null); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            mc.createWorldOpenFlows().createFreshLevel("nexustest", new LevelSettings("nexustest", GameType.CREATIVE, false, Difficulty.HARD, true, r, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(20261227L, true, false), a -> a.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen);
        });
        inWorld("world made");
        srv(p -> { command(p, "time set midnight"); command(p, "gamerule doFireTick false"); command(p, "gamerule randomTickSpeed 3"); });
        int[] last = {-1};
        long same = System.currentTimeMillis(), end = same + 300000;
        while (System.currentTimeMillis() - same < 20000 && System.currentTimeMillis() < end) {   // done when no new chunk came for 20 s
            int n = server(p -> p.serverLevel().getChunkSource().getLoadedChunksCount());
            if (n != last[0]) { last[0] = n; same = System.currentTimeMillis(); }
            sleep(1000);
        }
        check("all chunks are there: " + last[0], System.currentTimeMillis() < end);
        run(() -> { mc.level.disconnect(); mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(net.minecraft.network.chat.Component.empty())); mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen()); });
        sleep(2000);
    }

    private static void command(ServerPlayer p, String c) { p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), c); }
    private static void put(String name, double v) { OUT.add(name + "\t" + String.format(Locale.ROOT, "%.3f", v)); log(name + " " + String.format(Locale.ROOT, "%.3f", v)); }
    private static int mobs(ServerPlayer p) { int n = 0; for (var e : p.serverLevel().getAllEntities()) if (e instanceof Mob) n++; return n; }

    /** Used memory after a full collection, the smallest of three. */
    private static double heap() {
        double best = Double.MAX_VALUE;
        for (int i = 0; i < 3; i++) { System.gc(); sleep(1500); Runtime r = Runtime.getRuntime(); best = Math.min(best, (r.totalMemory() - r.freeMemory()) / 1048576.0); }
        return best;
    }

    private static void measure(String name, int seconds) {
        System.gc(); sleep(3000);
        List<Long> l = java.util.Collections.synchronizedList(new ArrayList<>(seconds * 20));
        times = l; sleep(seconds * 1000L); times = null;
        sleep(200);
        long[] a; synchronized (l) { a = l.stream().mapToLong(Long::longValue).sorted().toArray(); }
        check(name + ": " + a.length + " ticks in " + seconds + " s", a.length > seconds * 5);
        if (a.length == 0) return;
        put(name + "_ms", a[a.length / 2] / 1e6); put(name + "_mean_ms", Arrays.stream(a).average().orElse(0) / 1e6);
        put(name + "_p95_ms", a[(int) (a.length * .95)] / 1e6); put(name + "_p99_ms", a[(int) (a.length * .99)] / 1e6);
        put(name + "_tps", a.length / (double) seconds);
    }

    /** A closed hall in the air: its floor is at y, so both builds have the same place whatever the terrain. */
    private static void fill(BlockPos c, String block) {
        srv(p -> {
            String from = (c.getX() - SIDE) + " " + c.getY() + " " + (c.getZ() - SIDE) + " ", to = (c.getX() + SIDE) + " " + (c.getY() + 5) + " " + (c.getZ() + SIDE) + " ";
            command(p, "fill " + from + to + "minecraft:" + block + (block.equals("air") ? "" : " hollow"));
            command(p, "kill @e[type=item]");
        });
    }

    private static BlockPos spot(BlockPos hall, int i) { return hall.offset(-14 + i % 10 * 3, 1, -14 + i / 10 * 4); }

    /** Furnaces, and millstones that each have a creative motor below, all with a full stack to work on. */
    private static int machines(ServerPlayer p, BlockPos hall) {
        var w = p.serverLevel(); int n = 0;
        command(p, "fill " + (hall.getX() - SIDE) + " " + hall.getY() + " " + (hall.getZ() - SIDE) + " " + (hall.getX() + SIDE) + " " + hall.getY() + " " + (hall.getZ() + SIDE) + " minecraft:stone");
        for (int i = 0; i < MACHINES; i++) {
            BlockPos a = spot(hall, i), b = a.offset(1, 0, 2);
            command(p, "setblock " + a.getX() + " " + a.getY() + " " + a.getZ() + " minecraft:furnace");
            if (w.getBlockEntity(a) instanceof net.minecraft.world.Container f) { f.setItem(0, new ItemStack(Items.COBBLESTONE, 64)); f.setItem(1, new ItemStack(Items.COAL_BLOCK, 8)); n++; }
            command(p, "setblock " + b.getX() + " " + b.getY() + " " + b.getZ() + " create:creative_motor[facing=up]");
            command(p, "setblock " + b.getX() + " " + (b.getY() + 1) + " " + b.getZ() + " create:millstone");
            var h = w.getCapability(Capabilities.ItemHandler.BLOCK, b.above(), Direction.UP);
            if (h != null && h.getSlots() > 0) {
                ItemStack rest = new ItemStack(Items.WHEAT, 64);
                for (int s = 0; s < h.getSlots() && !rest.isEmpty(); s++) rest = h.insertItem(s, rest, false);
                if (rest.isEmpty()) n++;
            }
        }
        return n;
    }

    /** Machines that no longer hold only what they were given. */
    private static int made(ServerPlayer p, BlockPos hall) {
        var w = p.serverLevel(); int n = 0;
        for (int i = 0; i < MACHINES; i++) {
            BlockPos a = spot(hall, i);
            if (w.getBlockEntity(a) instanceof net.minecraft.world.Container f && !f.getItem(2).isEmpty()) n++;
            var h = w.getCapability(Capabilities.ItemHandler.BLOCK, a.offset(1, 1, 2), Direction.UP);
            boolean out = false;
            for (int s = 0; h != null && s < h.getSlots(); s++) out |= !h.getStackInSlot(s).isEmpty() && !h.getStackInSlot(s).is(Items.WHEAT);
            if (out) n++;
        }
        return n;
    }
}
