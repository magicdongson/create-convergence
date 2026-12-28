package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import noobanidus.mods.lootr.common.api.data.blockentity.ILootrBlockEntity;
import org.lwjgl.opengl.GL33C;

/**
 * Pictures of the resource packs and the shader's block list, old and new, from the same spots of the same world. Started by scenes.py.
 *   -Dnexustest.part=pictures   every scene with the old and the new look: SCENE_old.png, SCENE_new.png
 *   -Dnexustest.part=frames     frame times in the forest, old and new block list in turns: frames.tsv
 * The packs and the shader are changed inside the running game, so nothing else can differ. The file in -Dnexustest.script says
 * "oldshader ZIP" and "oldpacks FOLDER"; that folder holds the old packs under the names in OLD_NEW.
 * Every stage is a wall that faces east. The camera stands east of it and looks west, so the morning sun and the rising moon light what it sees.
 */
final class Scenes {
    /** Names as the game sees them: the old packs in the folder that scenes.py fills, the new ones in the pack. */
    private static final String[][] OLD_NEW = {{"file/Old Ashen Bundle.zip", "file/Ashen Bundle (dino magic).zip"}, {"file/Old Convergence Fixes", "file/Convergence Fixes"}};
    private static final String NEW_SHADER = "Eclipse Convergence.zip", OLD_SHADER = "Old Eclipse.zip";
    /** First free layer above the grass of the flat world. */
    private static final int GROUND = -60;
    private static final int MORNING = 3000, NIGHT = 15500, SUNSET = 12300, NOON = 6000;
    /** No reactions of neighbours: vines keep hanging and pipes keep the shape they are given. */
    private static final int QUIET = 2 | 16;

    /** Things on a stage: u to the right, v up, d towards the camera. */
    private record Stage(int x, int z) {
        BlockPos at(int u, int v, int d) { return new BlockPos(x + d, GROUND + v, z - u); }
    }
    private record Pose(String name, int time, double x, double y, double z, float yaw, float pitch, Runnable before, Runnable after, int burst) {}
    private static final List<Pose> POSES = new ArrayList<>();
    private static List<String> newPacks;

    static void main() throws Exception {
        boolean frames = System.getProperty("nexustest.part", "").equals("frames");
        create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities(); });
        for (String c : List.of("gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule randomTickSpeed 0", "gamerule doMobSpawning false", "gamerule mobGriefing false",
                "gamerule sendCommandFeedback false", "gamerule commandModificationBlockLimit 2000000", "weather clear", "difficulty easy")) Looks.cmd(c);
        run(() -> {
            mc.options.hideGui = true;
            mc.options.fov().set(70);
            mc.options.bobView().set(false);
            mc.options.renderDistance().set(8);
            mc.options.framerateLimit().set(260);   // the runner asks for 30, which would hide every difference
            mc.options.enableVsync().set(false);
            mc.getToasts().clear();
        });
        prepare();
        if (frames) { part("forest", Scenes::forest); frames(); return; }
        for (var s : List.<java.util.Map.Entry<String, Runnable>>of(java.util.Map.entry("ores", Scenes::ores), java.util.Map.entry("forest", Scenes::forest), java.util.Map.entry("hanging", Scenes::hanging),
                java.util.Map.entry("copper", Scenes::copper), java.util.Map.entry("mobs", Scenes::mobs), java.util.Map.entry("lootr", Scenes::lootr), java.util.Map.entry("bread", Scenes::bread))) part(s.getKey(), s.getValue());
        for (String look : List.of("old", "new")) {
            packs(look);
            shader(look);
            for (Pose q : POSES) part(q.name + " " + look, () -> take(q, look));
        }
    }

    private static void part(String name, Runnable r) { try { log("scene " + name); r.run(); } catch (Throwable t) { check(name + ": " + t, false); t.printStackTrace(); } }

    // ---- old and new look ----
    private static void prepare() throws Exception {
        Path packs = mc.gameDirectory.toPath().resolve("shaderpacks");
        for (String l : Files.readAllLines(Path.of(System.getProperty("nexustest.script")))) {
            if (l.startsWith("oldpacks ")) run(() -> {
                var all = mc.getResourcePackRepository();
                all.addPackFinder(new FolderRepositorySource(Path.of(l.substring(9).strip()), PackType.CLIENT_RESOURCES, PackSource.DEFAULT, mc.directoryValidator()));
                all.reload();     // only looks for packs, loads nothing
            });
            if (l.startsWith("oldshader ")) Files.copy(Path.of(l.substring(10).strip()), packs.resolve(OLD_SHADER), StandardCopyOption.REPLACE_EXISTING);
        }
        Files.copy(packs.resolve(NEW_SHADER + ".txt"), packs.resolve(OLD_SHADER + ".txt"), StandardCopyOption.REPLACE_EXISTING);   // the same settings
        newPacks = client(() -> List.copyOf(mc.getResourcePackRepository().getSelectedIds()));
        log("resource packs " + newPacks);
        for (String[] p : OLD_NEW) {
            check("the new pack is on: " + p[1], newPacks.contains(p[1]));
            check("the old pack is there: " + p[0], client(() -> mc.getResourcePackRepository().isAvailable(p[0])));
        }
    }

    private static void packs(String look) {
        List<String> want = new ArrayList<>(newPacks);
        if (look.equals("old")) want.replaceAll(s -> Arrays.stream(OLD_NEW).filter(p -> p[1].equals(s)).map(p -> p[0]).findFirst().orElse(s));
        if (client(() -> List.copyOf(mc.getResourcePackRepository().getSelectedIds())).equals(want)) return;
        CompletableFuture<Void> done = client(() -> { mc.getResourcePackRepository().setSelected(want); return mc.reloadResourcePacks(); });
        done.join();
        check(look + " packs loaded", until(() -> mc.getOverlay() == null, 120000) && client(() -> List.copyOf(mc.getResourcePackRepository().getSelectedIds())).equals(want));
        sleep(3000);
    }

    private static void shader(String look) {
        String want = look.equals("old") ? OLD_SHADER : NEW_SHADER;
        run(() -> { try { Object c = iris("getIrisConfig");
            c.getClass().getMethod("setShaderPackName", String.class).invoke(c, want);
            c.getClass().getMethod("setShadersEnabled", boolean.class).invoke(c, true);
            c.getClass().getMethod("save").invoke(c);
            iris("reload");
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        sleep(2000);
        boolean on = client(() -> !(boolean) iris("isFallback") && ((java.util.Optional<?>) iris("getCurrentPack")).isPresent() && iris("getCurrentPackName").equals(want));
        check(look + " shader runs", on);
        // the one thing that differs between the two: which blocks have an id
        int leaves = client(() -> { var m = blockIds(); return m == null ? -9 : m.getOrDefault(state("natures_spirit:yellow_aspen_leaves"), -1); });
        check(look + " block list is in use, aspen leaves have id " + leaves, look.equals("old") ? leaves != 56 && leaves != -9 : leaves == 56);
    }

    /** Iris is not among the jars the tests are compiled with. */
    private static Object iris(String method) {
        try { return Class.forName("net.irisshaders.iris.Iris").getMethod(method).invoke(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    @SuppressWarnings("unchecked")
    private static it.unimi.dsi.fastutil.objects.Object2IntMap<BlockState> blockIds() {
        try {
            Class<?> c = Class.forName("net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings");
            return (it.unimi.dsi.fastutil.objects.Object2IntMap<BlockState>) c.getMethod("getBlockStateIds").invoke(c.getField("INSTANCE").get(null));
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    // ---- taking pictures ----
    private static void pose(Pose q) {
        Looks.cmd("time set " + q.time);
        srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), q.x, q.y, q.z, q.yaw, q.pitch); });
        sleep(400);
        run(() -> { mc.player.setDeltaMovement(0, 0, 0); mc.player.setYRot(q.yaw); mc.player.setXRot(q.pitch); mc.options.hideGui = true; mc.getToasts().clear(); });
        until(() -> mc.levelRenderer.hasRenderedAllSections(), 20000);
    }

    private static void take(Pose q, String look) {
        pose(q);
        if (q.before != null) q.before.run();
        sleep(4500);   // the shader's exposure and its frame blending need some seconds to settle
        double off = client(() -> mc.player.position().distanceTo(new net.minecraft.world.phys.Vec3(q.x, q.y, q.z)));
        check(q.name + " " + look + ": the camera stands still, " + off + " off", off < .01);
        if (q.burst == 0) shot(q.name + "_" + look);
        for (int i = 0; i < q.burst; i++) shot(q.name + "_" + look + String.format("_%02d", i));   // shot() waits 250 ms
        if (q.after != null) q.after.run();
    }

    /** A picture of a stage: uc and vc are the middle of what should be seen, far the distance to the wall. */
    private static void see(String name, int time, Stage s, double uc, double vc, double far, Runnable before, Runnable after, int burst) {
        POSES.add(new Pose(name, time, s.x + 1 + far, GROUND + vc - 1.62, s.z + .5 - uc, 90, 0, before, after, burst));
    }
    private static void see(String name, int time, Stage s, double uc, double vc, double far) { see(name, time, s, uc, vc, far, null, null, 0); }

    // ---- building ----
    private static BlockState state(String text) {
        try { return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), text, false).blockState(); }
        catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { throw new IllegalArgumentException(text + ": " + e.getMessage()); }
    }
    private static void put(BlockPos at, String block, int flags) {
        BlockState s;
        try { s = state(block); } catch (IllegalArgumentException e) { check("block " + e.getMessage(), false); return; }
        srv(p -> p.level().setBlock(at, s, flags));
    }
    private static void fill(BlockPos a, BlockPos b, String block) {
        BlockState s = state(block);
        srv(p -> { for (BlockPos q : BlockPos.betweenClosed(a, b)) p.level().setBlock(q, s, QUIET); });
    }
    private static void go(Stage s) { srv(p -> p.teleportTo(p.serverLevel(), s.x + 8, GROUND + 3, s.z, 90, 0)); sleep(2500); }

    // ---- 1: modded ore beside Ashen's ore ----
    private record Rock(String name, String stone, String ashen, String modded) {}
    private static final List<Rock> ROCKS = List.of(
            new Rock("stone", "minecraft:stone", "minecraft:iron_ore minecraft:coal_ore minecraft:gold_ore minecraft:copper_ore minecraft:lapis_ore minecraft:redstone_ore minecraft:diamond_ore minecraft:emerald_ore",
                    "create:zinc_ore irons_spellbooks:mithril_ore subterrous:wolfram_ore thaumaturge:ore_amber thaumaturge:ore_cinnabar thaumaturge:ore_quartz immersiveengineering:ore_aluminum immersiveengineering:ore_lead immersiveengineering:ore_silver "
                            + "immersiveengineering:ore_nickel immersiveengineering:ore_uranium occultism:silver_ore oreganized:silver_ore oreganized:lead_ore cgs:lead_ore ec_ad:amber_ore undead_revamp2:bostroxore"),
            new Rock("deepslate", "minecraft:deepslate", "minecraft:deepslate_iron_ore minecraft:deepslate_coal_ore minecraft:deepslate_gold_ore minecraft:deepslate_copper_ore minecraft:deepslate_lapis_ore minecraft:deepslate_redstone_ore minecraft:deepslate_diamond_ore minecraft:deepslate_emerald_ore",
                    "create:deepslate_zinc_ore irons_spellbooks:deepslate_mithril_ore subterrous:deepslate_wolfram_ore thaumaturge:deepslate_ore_amber thaumaturge:deepslate_ore_cinnabar thaumaturge:deepslate_ore_quartz immersiveengineering:deepslate_ore_aluminum "
                            + "immersiveengineering:deepslate_ore_lead immersiveengineering:deepslate_ore_silver immersiveengineering:deepslate_ore_nickel immersiveengineering:deepslate_ore_uranium occultism:silver_ore_deepslate oreganized:deepslate_silver_ore "
                            + "oreganized:deepslate_lead_ore cgs:deepslate_lead_ore"),
            new Rock("nether", "minecraft:netherrack", "minecraft:nether_gold_ore minecraft:nether_quartz_ore", "betternether:cincinnasite_ore betternether:nether_lapis_ore betternether:nether_redstone_ore betternether:nether_ruby_ore cgs:sulfur_ore occultism:iesnium_ore"),
            new Rock("end", "minecraft:end_stone", "", "betterend:amber_ore betterend:ender_ore betterend:thallasium_ore legendary_monsters:enderitium_ore"));

    /** 13 wide, 9 high, every ore alone in its rock. Ashen's ores and modded ones take turns. */
    private static void wall(Stage s, Rock r) {
        fill(s.at(0, 0, 0), s.at(12, 8, 0), r.stone);
        List<String> a = new ArrayList<>(Arrays.asList(r.ashen.split(" "))), m = new ArrayList<>(Arrays.asList(r.modded.split(" "))), all = new ArrayList<>();
        a.removeIf(String::isEmpty);
        while (!a.isEmpty() || !m.isEmpty()) { if (!a.isEmpty()) all.add(a.remove(0)); if (!m.isEmpty()) all.add(m.remove(0)); if (m.size() > a.size() * 2) all.add(m.remove(0)); }
        for (int i = 0; i < Math.max(all.size(), 24); i++) {
            if (i >= 24) { log("no room for " + all.subList(24, all.size())); break; }
            put(s.at(1 + i % 6 * 2, 7 - i / 6 * 2, 0), all.get(i % all.size()), QUIET);
        }
        log("ores in " + r.name + ", from the top left: " + all);
    }

    private static void ores() {
        for (int i = 0; i < ROCKS.size(); i++) {
            Rock r = ROCKS.get(i);
            Stage out = new Stage(0, i * 60), cave = new Stage(400, i * 60);
            go(out);
            wall(out, r);
            see("ore_" + r.name + "_day", MORNING, out, 6, 4.5, 7.5);
            see("ore_" + r.name + "_night", NIGHT, out, 6, 4.5, 7.5);
            go(cave);
            fill(cave.at(-2, -1, -1), cave.at(14, 10, 10), r.stone);
            fill(cave.at(-1, 0, 1), cave.at(13, 9, 9), "minecraft:air");
            wall(cave, r);
            put(cave.at(-1, 0, 2), "minecraft:lantern", QUIET);   // light from the lower left, dark towards the right: glow shows there
            see("ore_" + r.name + "_cave", MORNING, cave, 6, 4.5, 7.5);
        }
    }

    // ---- 2: forest at sunset ----
    private static final String[] TREES = "aspen_tree red_maple_tree larch_tree purple_wisteria_tree yellow_aspen_tree fir_tree willow_tree orange_maple_tree sugi_tree cedar_tree".split(" ");
    private static final String[] PLANTS = ("natures_spirit:frigid_grass natures_spirit:melic_grass natures_spirit:lush_fern natures_spirit:aspen_sapling natures_spirit:bluebell natures_spirit:red_maple_sapling betterend:bushy_grass "
            + "wildorchard:cherry_sapling natures_spirit:purple_heather betternether:nether_grass").split(" ");
    private static final int FX = 900, FZ = 0;

    /** 9 x 9 trees, a path of three blocks through the middle, plants on the ground. One world serves both looks, so chance in the trees does no harm. */
    private static void forest() {
        go(new Stage(FX, FZ));
        sleep(5000);   // commands only reach chunks that are loaded
        Looks.cmd("execute at @a run fillbiome ~-48 ~-8 ~-48 ~48 ~40 ~48 natures_spirit:aspen_forest");
        int n = 0;
        for (int i = -4; i <= 4; i++) for (int k = -4; k <= 4; k++) if (k != 0) {
            int x = FX + i * 7, z = FZ + k * 7 + (k < 0 ? 2 : -2);
            Looks.cmd("place feature natures_spirit:" + TREES[Math.floorMod(n++ * 3 + k, TREES.length)] + " " + x + " " + GROUND + " " + z);
        }
        List<BlockState> plants = new ArrayList<>();
        for (String s : PLANTS) try { plants.add(state(s)); } catch (IllegalArgumentException e) { log("WARN no plant " + e.getMessage()); }
        int[] made = server(p -> {
            var r = new java.util.Random(5);
            int leaves = 0, ground = 0, kinds;
            var names = new java.util.TreeSet<String>();
            for (BlockPos q : BlockPos.betweenClosed(FX - 34, GROUND, FZ - 34, FX + 34, GROUND + 40, FZ + 34)) {
                BlockState s = p.level().getBlockState(q);
                if (s.is(net.minecraft.tags.BlockTags.LEAVES)) { leaves++; names.add(BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString()); }
                if (q.getY() == GROUND && s.isAir() && Math.abs(q.getZ() - FZ) > 1 && r.nextInt(3) == 0) { p.level().setBlock(q, plants.get(r.nextInt(plants.size())), QUIET); ground++; }
            }
            log("leaves in the forest: " + names);
            kinds = names.size();
            return new int[]{leaves, kinds, ground};
        });
        check("the forest has " + made[0] + " leaves of " + made[1] + " kinds and " + made[2] + " plants", made[0] > 3000 && made[1] >= 6 && made[2] > 500);
        sleep(4000);
        double y = GROUND + .4;
        POSES.add(new Pose("forest_into_the_sunset", SUNSET, FX + 24.5, y, FZ + .5, 90, -8, null, null, 0));
        POSES.add(new Pose("forest_sun_behind", SUNSET, FX - 24.5, y, FZ + .5, -90, -8, null, null, 0));
        POSES.add(new Pose("forest_leaves_from_below", SUNSET, FX + 3.5, y, FZ + .5, 90, -50, null, null, 0));
        POSES.add(new Pose("forest_noon", NOON, FX + 24.5, y, FZ + .5, 90, -8, null, null, 0));
    }

    // ---- 3: hanging plants must not sway, plants on the ground may ----
    private static final String[] VINES = ("natures_spirit:purple_wisteria_vines natures_spirit:willow_vines betterend:dense_vine betterend:bulb_vine betterend:jungle_vine betterend:twisted_vine betternether:black_vine betternether:blooming_vine "
            + "betternether:golden_vine betternether:lumabus_vine upfall:glowvine upfall:wirevine").split(" ");
    private static final String[] STANDING = "minecraft:short_grass natures_spirit:frigid_grass betterend:bushy_grass betternether:bone_grass natures_spirit:lush_fern betterend:cave_grass".split(" ");

    private static void hanging() {
        Stage s = new Stage(1300, 0);
        go(s);
        fill(s.at(-1, 0, -2), s.at(VINES.length, 8, -2), "minecraft:smooth_stone");
        fill(s.at(-1, 8, -1), s.at(VINES.length, 8, 1), "minecraft:oak_planks");
        for (int i = 0; i < VINES.length; i++) for (int v = 7; v >= 4; v--) hang(s.at(i, v, 0), VINES[i], v == 7, v == 4);
        for (int i = 0; i < VINES.length; i++) put(s.at(i, 0, 0), STANDING[i % STANDING.length], QUIET);
        see("hanging", MORNING, s, 5.5, 4, 6.5, null, null, 12);
    }
    /** One link of a vine: vanilla's kind has a block of its own for all but the tip, others a property. */
    private static void hang(BlockPos at, String vine, boolean top, boolean tip) {
        var body = ResourceLocation.parse(vine + "_plant");
        BlockState s;
        try { s = state(!tip && BuiltInRegistries.BLOCK.containsKey(body) ? body.toString() : vine); } catch (IllegalArgumentException e) { check("vine " + e.getMessage(), false); return; }
        for (var q : s.getProperties()) {
            if (q.getName().equals("shape")) s = with(s, q, top ? "top" : tip ? "bottom" : "middle");
            if (q.getName().equals("bottom")) s = with(s, q, String.valueOf(tip));
        }
        BlockState end = s;
        srv(p -> p.level().setBlock(at, end, QUIET));
    }
    private static <T extends Comparable<T>> BlockState with(BlockState s, net.minecraft.world.level.block.state.properties.Property<T> q, String v) { return q.getValue(v).map(x -> s.setValue(q, x)).orElse(s); }

    // ---- 4: copper ----
    private static void copper() {
        Stage s = new Stage(1600, 0);
        go(s);
        // tanks grow together and casings connect only when their neighbours are told
        srv(p -> { for (int v = 0; v < 4; v++) for (int u = 0; u < 3; u++) for (int d = -2; d <= 0; d++) p.level().setBlockAndUpdate(s.at(u, v, d), state("create:fluid_tank")); });
        srv(p -> { for (int v = 0; v < 2; v++) p.level().setBlockAndUpdate(s.at(4, v, 0), state("create:fluid_tank")); });
        for (int v = 0; v < 3; v++) for (int u = 6; u < 9; u++) put(s.at(u, v, 0), "create:copper_casing", 3);
        for (int u = 3; u <= 9; u++) put(s.at(u, 4, 0), "create:fluid_pipe[north=true,south=true,east=false,west=false,up=false,down=false]", QUIET);
        put(s.at(10, 4, 0), "create:fluid_pipe[north=false,south=true,east=false,west=false,up=false,down=true]", QUIET);
        for (int v = 1; v < 4; v++) put(s.at(10, v, 0), v == 2 ? "create:glass_fluid_pipe[axis=y]" : "create:fluid_pipe[north=false,south=false,east=false,west=false,up=true,down=true]", QUIET);
        put(s.at(10, 0, 0), "create:item_drain", QUIET);
        put(s.at(6, 3, 0), "create:hose_pulley[facing=east]", QUIET);
        put(s.at(8, 3, 0), "create:copper_backtank[facing=east]", QUIET);
        put(s.at(5, 0, 0), "minecraft:copper_block", QUIET);
        put(s.at(5, 1, 0), "minecraft:cut_copper", QUIET);
        put(s.at(9, 0, 0), "immersiveengineering:generator", QUIET);
        put(s.at(9, 1, 0), "immersiveengineering:radiator", QUIET);
        put(s.at(9, 2, 0), "immersiveengineering:coil_lv", QUIET);
        see("copper_tanks_and_pipes", MORNING, s, 5, 2.5, 5.5);
        Stage r = new Stage(1600, 60);
        go(r);
        int u = 0;
        for (String age : new String[]{"", "exposed_", "weathered_", "oxidized_"}) {
            for (int n = 0; n < 3; n++) {
                for (int v = 0; v < 3; v++) { put(r.at(u + n, v, 0), "create:" + age + "copper_shingles", 3); put(r.at(u + n, v + 3, -1), "create:" + age + "copper_tiles", 3); }
                put(r.at(u + n, 3, 0), "create:" + age + "copper_shingle_stairs[facing=west]", 3);
                put(r.at(u + n, 6, -1), "create:" + age + "copper_tile_slab", 3);
                put(r.at(u + n, 0, 1), age.isEmpty() ? "minecraft:copper_block" : "minecraft:" + age + "copper", 3);
            }
            u += 3;
        }
        see("copper_roofs", MORNING, r, 5.5, 3.3, 6.5);
        POSES.add(new Pose("copper_roofs_from_above", MORNING, r.x + 7.5, GROUND + 8, r.z + .5 - 5.5, 90, 45, null, null, 0));
    }

    // ---- 5: Undead Revamped ----
    private static final String[] MOBS = ("thebidy thepregnant bomber clogger theheavy thespitter sucker bigsucker thehorrors thewolf thebeartamer thehunter theordure thelurker thegliter "
            + "therod thesmoker theskeeper theimmortal lechery theswarmer thesomnolence thespectre the_moonflower deadclogger").split(" ");

    private static void mobs() {
        for (int i = 0; i < MOBS.length; i += 5) {
            Stage s = new Stage(1900, i * 12);
            String[] row = Arrays.copyOfRange(MOBS, i, Math.min(i + 5, MOBS.length));
            go(s);
            fill(s.at(-2, 0, -3), s.at(18, 9, -3), "minecraft:stone");
            fill(s.at(-2, 9, -3), s.at(18, 9, 12), "minecraft:stone");   // most of them burn in the sun
            for (int u = 0; u <= 16; u += 4) for (int d = 3; d <= 9; d += 3) put(s.at(u, 8, d), "minecraft:light[level=15]", QUIET);
            see("mobs_" + (i / 5 + 1), NOON, s, 8, 2.6, 8.5, () -> spawn(s, row), Scenes::clear, 0);
        }
    }
    private static void spawn(Stage s, String[] row) {
        for (int k = 0; k < row.length; k++) {
            var id = ResourceLocation.fromNamespaceAndPath("undead_revamp2", row[k]);
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) { check("mob " + id, false); continue; }
            BlockPos at = s.at(k * 4, 0, 0);
            srv(p -> {
                Entity e = BuiltInRegistries.ENTITY_TYPE.get(id).create(p.serverLevel());
                if (e == null) { check("mob " + id + " can be made", false); return; }
                e.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, -90, 0);
                if (e instanceof LivingEntity l) { l.yBodyRot = l.yBodyRotO = l.yHeadRot = l.yHeadRotO = -90; }
                if (e instanceof Mob m) { m.setNoAi(true); m.setPersistenceRequired(); }
                e.setInvulnerable(true);
                e.setSilent(true);
                p.serverLevel().addFreshEntity(e);
            });
        }
    }
    private static void clear() {
        srv(p -> { var l = new ArrayList<Entity>(); p.serverLevel().getAllEntities().forEach(l::add); for (Entity e : l) if (e != null && !(e instanceof ServerPlayer)) e.discard(); });
        sleep(500);
    }

    // ---- 6 and 7: Lootr, coffin bread ----
    private static void lootr() {
        Stage s = new Stage(2200, 0);
        String[] kinds = {"lootr:lootr_chest", "lootr:lootr_trapped_chest", "lootr:lootr_barrel", "lootr:lootr_shulker", "minecraft:chest", "minecraft:barrel"};
        go(s);
        fill(s.at(-1, 0, -1), s.at(11, 4, -1), "minecraft:stone_bricks");
        fill(s.at(-1, 1, 0), s.at(11, 1, 0), "minecraft:stone_bricks");
        List<BlockPos> open = new ArrayList<>();
        for (int i = 0; i < kinds.length; i++) for (int v = 0; v <= 2; v += 2) {
            BlockPos at = s.at(i * 2, v, 0);
            BlockState b = east(state(kinds[i]));
            srv(p -> p.level().setBlock(at, b, 3));
            if (v == 0) open.add(at);
        }
        see("lootr_opened_below", MORNING, s, 5, 1.9, 5, () -> run(() -> open.forEach(at -> {
            if (!(mc.level.getBlockEntity(at) instanceof ILootrBlockEntity e)) return;
            e.setClientOpened(true);
            ((net.minecraft.world.level.block.entity.BlockEntity) e).requestModelDataUpdate();
            mc.levelRenderer.setBlocksDirty(at.getX(), at.getY(), at.getZ(), at.getX(), at.getY(), at.getZ());
        })), null, 0);
    }
    private static BlockState east(BlockState s) {
        if (s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) return s.setValue(BlockStateProperties.HORIZONTAL_FACING, net.minecraft.core.Direction.EAST);
        return s.hasProperty(BlockStateProperties.FACING) ? s.setValue(BlockStateProperties.FACING, net.minecraft.core.Direction.EAST) : s;
    }

    private static void bread() {
        Stage s = new Stage(2400, 0);
        go(s);
        String[] stages = {"coffinbroad", "coffinbreadstage_2", "coffinbreadstage_3", "coffinbreadstage_4"};
        for (int i = 0; i < stages.length; i++) { put(s.at(i * 2, 0, 0), "minecraft:smooth_stone", QUIET); BlockState b = east(state("undead_revamp2:" + stages[i])); BlockPos at = s.at(i * 2, 1, 0); srv(p -> p.level().setBlock(at, b, QUIET)); }
        POSES.add(new Pose("coffin_bread", MORNING, s.x + 4.5, GROUND + 2, s.z + .5 - 3, 90, 35, null, null, 0));
        // from below: the missing texture was on the underside
        for (int i = 0; i < stages.length; i++) { BlockState b = east(state("undead_revamp2:" + stages[i])); BlockPos at = s.at(i * 2, 4, 0); srv(p -> p.level().setBlock(at, b, QUIET)); }
        POSES.add(new Pose("coffin_bread_from_below", MORNING, s.x + 4.5, GROUND, s.z + .5 - 3, 90, -40, null, null, 0));
    }

    // ---- frame times ----
    private static final int WARM = 60_000, SETTLE = 15_000, BLOCK = 20_000;
    /** Drift, for example from heat or from another program, hits both looks alike in this order. */
    private static final String ORDER = "ABBAABBAABBA";
    private static final int QUERIES = 8;   // the graphics card answers some frames later
    private static final int[] BEGIN = new int[QUERIES], END = new int[QUERIES];
    private static final boolean[] WAITS = new boolean[QUERIES];
    private static volatile boolean measuring;
    private static long last;
    private static int turn;
    private static final List<double[]> FRAMES = new ArrayList<>();   // whole frame, processor, in ms
    private static final List<Double> GPU = new ArrayList<>();
    private static long begun;

    private static void frames() throws Exception {
        run(() -> { GL33C.glGenQueries(BEGIN); GL33C.glGenQueries(END); });
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Pre e) -> before());
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Post e) -> after());
        Pose q = POSES.stream().filter(x -> x.name.equals("forest_into_the_sunset")).findFirst().orElseThrow();
        List<String> out = new ArrayList<>(List.of("block\tlook\tframes\tframe_median\tframe_mean\tframe_p95\tframe_p99\tcpu_median\tgpu_frames\tgpu_median\tgpu_p95"));
        shader("new");
        pose(q);
        sleep(WARM);
        for (int i = 0; i < ORDER.length(); i++) {
            String look = ORDER.charAt(i) == 'A' ? "old" : "new";
            shader(look);
            pose(q);
            sleep(SETTLE);
            run(() -> { FRAMES.clear(); GPU.clear(); last = 0; Arrays.fill(WAITS, false); measuring = true; });
            sleep(BLOCK);
            String line = client(() -> { measuring = false; return i(FRAMES, 0) + "\t" + String.format(java.util.Locale.ROOT, "%.3f", at(column(FRAMES, 1), .5)) + "\t" + GPU.size() + "\t" + String.format(java.util.Locale.ROOT, "%.3f\t%.3f", at(sorted(GPU), .5), at(sorted(GPU), .95)); });
            out.add(i + "\t" + look + "\t" + line);
            log("frames " + out.get(out.size() - 1).replace('\t', ' '));
            if (i < 2) shot("frames_" + look);   // proof that the scene was there
        }
        Files.write(mc.gameDirectory.toPath().resolve("frames.tsv"), out);
        check("frame times written, " + ORDER.length() + " blocks", true);
    }
    private static String i(List<double[]> f, int c) {
        double[] a = column(f, c);
        return a.length + String.format(java.util.Locale.ROOT, "\t%.3f\t%.3f\t%.3f\t%.3f", at(a, .5), Arrays.stream(a).average().orElse(-1), at(a, .95), at(a, .99));
    }
    private static double[] column(List<double[]> f, int c) { return f.stream().mapToDouble(x -> x[c]).sorted().toArray(); }
    private static double[] sorted(List<Double> l) { return l.stream().mapToDouble(x -> x).sorted().toArray(); }
    private static double at(double[] a, double q) { return a.length == 0 ? -1 : a[(int) Math.min(a.length - 1, q * a.length)]; }

    private static void before() {
        if (!measuring) return;
        if (WAITS[turn]) {   // eight frames old: ready, or it is left out rather than waited for
            if (GL33C.glGetQueryObjecti(END[turn], GL33C.GL_QUERY_RESULT_AVAILABLE) != 0) GPU.add((GL33C.glGetQueryObjecti64(END[turn], GL33C.GL_QUERY_RESULT) - GL33C.glGetQueryObjecti64(BEGIN[turn], GL33C.GL_QUERY_RESULT)) / 1e6);
            WAITS[turn] = false;
        }
        GL33C.glQueryCounter(BEGIN[turn], GL33C.GL_TIMESTAMP);
        begun = System.nanoTime();
    }
    private static void after() {
        if (!measuring || begun == 0) return;
        long now = System.nanoTime();
        GL33C.glQueryCounter(END[turn], GL33C.GL_TIMESTAMP);
        WAITS[turn] = true;
        turn = (turn + 1) % QUERIES;
        if (last != 0) FRAMES.add(new double[]{(now - last) / 1e6, (now - begun) / 1e6});
        last = now;
    }
}
