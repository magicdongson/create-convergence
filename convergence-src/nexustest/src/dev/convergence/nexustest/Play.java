package dev.convergence.nexustest;

import static dev.convergence.nexustest.Looks.cmd;
import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Sickles and bushes, the extra seed, double doors, fruit trees and rain in a house. --part takes some of them: "doors,rain". Screenshots play_*. */
final class Play {
    private static final int FLOOR = -60;

    static void main() {
        String only = System.getProperty("nexustest.part", "");
        create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); });
        for (String c : List.of("gamerule doWeatherCycle false", "gamerule randomTickSpeed 0", "gamerule sendCommandFeedback false", "gamerule commandModificationBlockLimit 2000000", "weather clear", "time set 6000")) cmd(c);
        for (var e : List.<Map.Entry<String, Runnable>>of(Map.entry("sickles", Play::sickles), Map.entry("seeds", Play::seeds), Map.entry("doors", Play::doors), Map.entry("roofs", Play::roofs),
                Map.entry("trees", Play::trees), Map.entry("rain", Play::rain))) {
            if (!only.isEmpty() && !only.contains(e.getKey())) continue;
            log("part " + e.getKey());
            try { e.getValue().run(); } catch (Throwable t) { check(e.getKey() + ": " + t, false); t.printStackTrace(); }
        }
    }

    private static BlockHitResult hit(BlockPos p) { return new BlockHitResult(p.getCenter(), Direction.UP, p, false); }
    private static List<ItemEntity> dropped(ServerLevel l, BlockPos at, double r) { return l.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(r)); }

    // ---- sickles ----
    private static BlockState aged(String id, int age) {
        BlockState s = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState();
        for (var p : s.getProperties()) if (p instanceof IntegerProperty i && p.getName().equals("age")) return s.setValue(i, Math.min(age, i.getPossibleValues().stream().max(Integer::compare).get()));
        return s;
    }
    private static int age(BlockState s) { for (var p : s.getProperties()) if (p instanceof IntegerProperty i && p.getName().equals("age")) return s.getValue(i); return -1; }

    private static void sickles() {
        srv(p -> p.setGameMode(GameType.SURVIVAL));
        for (String id : List.of("minecraft:sweet_berry_bush", "wildorchard:coffee_bush", "ars_nouveau:sourceberry_bush", "aeronauticswinds:wild_cotton", "subterrous:root_fruit", "farmersdelight:budding_tomatoes", "wildorchard:pear_sapling",
                "minecraft:wheat", "minecraft:dandelion")) {
            for (int age : new int[]{9, 0}) {
                String r = server(p -> {
                    ServerLevel l = p.serverLevel();
                    BlockPos at = new BlockPos(20, FLOOR, 20);
                    p.teleportTo(l, 20.5, FLOOR, 17.5, 0, 30);
                    BlockPos.betweenClosed(at.offset(-3, 0, -3), at.offset(3, 2, 3)).forEach(q -> l.setBlock(q, Blocks.AIR.defaultBlockState(), 18));
                    l.setBlock(at.below(), (id.endsWith("wheat") ? Blocks.FARMLAND : Blocks.GRASS_BLOCK).defaultBlockState(), 18);
                    BlockState s = aged(id, age);
                    if (s.isAir()) return "missing";
                    l.setBlock(at, s, 18);
                    dropped(l, at, 5).forEach(net.minecraft.world.entity.Entity::discard);
                    ItemStack sickle = item("kaleidoscope_cookery:sickle", 1);
                    p.setItemInHand(InteractionHand.MAIN_HAND, sickle);
                    p.getCooldowns().removeCooldown(sickle.getItem());
                    p.gameMode.useItemOn(p, l, sickle, InteractionHand.MAIN_HAND, hit(at.below()));
                    BlockState now = l.getBlockState(at);
                    int n = dropped(l, at, 5).stream().mapToInt(e -> e.getItem().getCount()).sum() + p.getInventory().items.stream().filter(i -> !i.is(sickle.getItem())).mapToInt(ItemStack::getCount).sum();
                    p.getInventory().clearContent();
                    l.setBlock(at, s, 18);
                    p.setItemInHand(InteractionHand.MAIN_HAND, item("kaleidoscope_cookery:sickle", 1));
                    p.gameMode.destroyBlock(at);
                    boolean blow = l.getBlockState(at).is(s.getBlock());
                    l.setBlock(at, s, 18);
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.IRON_AXE));
                    p.gameMode.destroyBlock(at);
                    boolean axe = l.getBlockState(at).is(s.getBlock());
                    p.getInventory().clearContent();
                    return (now.is(s.getBlock()) ? "stands" : "gone") + " age " + age(s) + " to " + age(now) + " drops " + n + (blow ? ", a blow leaves it" : ", a blow breaks it") + (axe ? ", an axe leaves it" : ", an axe breaks it");
                });
                log("sickle on " + id + ": " + r);
                boolean pick = !id.endsWith("wheat") && !id.endsWith("dandelion") && !id.endsWith("tomatoes") && !id.endsWith("sapling"), ripe = age == 9;
                if (r.equals("missing")) check(id + " exists", false);
                else if (pick) {
                    check("a sickle leaves " + id + (ripe ? ", ripe" : ", young"), r.startsWith("stands") && r.contains("a blow leaves it") && r.contains("an axe breaks it"));
                    check((ripe ? "and picks it: " : "and picks nothing: ") + id, ripe != r.contains("drops 0"));
                } else if (id.endsWith("dandelion")) check("a sickle still mows flowers", r.startsWith("gone"));
                else check("a sickle leaves " + id, r.startsWith("stands"));
            }
        }
    }

    // ---- one more seed ----
    private static void seeds() {
        int n = 400;
        Item knife = client(() -> BuiltInRegistries.ITEM.getTag(net.minecraft.tags.TagKey.create(Registries.ITEM, ResourceLocation.parse("kaleidoscope_cookery:kitchen_knife"))).orElseThrow().get(0).value());
        for (String[] f : new String[][]{{"minecraft:apple", "wildorchard:apple_seeds"}, {"wildorchard:pear", "wildorchard:pear_seeds"}, {"wildorchard:plum", "wildorchard:plum_pit"}, {"wildorchard:orange", "wildorchard:orange_seeds"},
                {"wildorchard:lemon", "wildorchard:lemon_seeds"}, {"wildorchard:cherries", "wildorchard:cherry_pit"}, {"natures_spirit:olives", "wildorchard:olive_pit"}, {"betternether:black_apple", "betternether:black_apple_seed"},
                {"upfall:gildfruit", "wildorchard:gildfruit_seeds"}, {"minecraft:carrot", null}}) {
            int[] got = server(p -> {
                ServerLevel l = p.serverLevel();
                BlockPos at = new BlockPos(40, FLOOR, 20);
                p.teleportTo(l, 40.5, FLOOR, 16.5, 0, 30);
                l.setBlock(at, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("kaleidoscope_cookery:chopping_board")).defaultBlockState(), 3);
                int seeds = 0, rest = 0;
                for (int i = 0; i < n; i++) {
                    var board = (com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity) l.getBlockEntity(at);
                    if (!board.onPutItem(l, p, item(f[0], 1))) return new int[]{-1, -1};
                    for (int c = 0; c < 9 && dropped(l, at, 2).isEmpty(); c++) board.onCutItem(l, p, new ItemStack(knife));
                    for (ItemEntity e : dropped(l, at, 2)) {
                        if (f[1] != null && e.getItem().is(item(f[1], 1).getItem())) seeds += e.getItem().getCount(); else rest += e.getItem().getCount();
                        e.discard();
                    }
                }
                l.removeBlock(at, false);
                return new int[]{seeds, rest};
            });
            log(f[0] + " cut " + n + " times: " + got[0] + " seeds, " + got[1] + " others");
            double extra = (got[0] - n) / (double) n;
            if (f[1] == null) check("nothing extra from " + f[0], got[0] == 0 && got[1] == 4 * n);
            else check(f[0] + " gives one more seed in " + Math.round(extra * 100) + "% of cuts", extra > .17 && extra < .33);
        }
        for (String r : List.of("apple_slice", "pear_slice", "plum_slice", "orange_slice", "lemon_slice", "pitted_cherries", "olive", "black_apple", "gildfruit")) {
            var out = server(p -> p.server.getRecipeManager().byKey(ResourceLocation.parse("wildorchard:create/" + r)).map(h -> ((com.simibubi.create.content.processing.recipe.ProcessingRecipe<?, ?>) h.value()).getRollableResults()).orElse(null));
            check("Create cuts " + r + " with the same chance", out != null && out.size() == 3 && Math.abs(out.get(2).getChance() - .25F) < .001F);
        }
    }

    // ---- doors ----
    private static BlockState door(Block b, DoorHingeSide hinge, DoubleBlockHalf half) { return b.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HINGE, hinge).setValue(DoorBlock.HALF, half); }
    /** Two wings that meet in the middle: facing south, the left hinge stands east. */
    private static void pair(ServerLevel l, BlockPos at, Block b, boolean mirrored) {
        for (int i = 0; i < 2; i++) for (int y = 0; y < 2; y++)
            l.setBlock(at.offset(-i, y, 0), door(b, i == 0 || !mirrored ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT, y == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER), 18);
    }
    private static String open(ServerLevel l, BlockPos at) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < 2; i++) for (int y = 0; y < 2; y++) { BlockState d = l.getBlockState(at.offset(-i, y, 0)); s.append(!(d.getBlock() instanceof DoorBlock) ? '?' : d.getValue(DoorBlock.OPEN) ? 'o' : 'c'); }
        return s.toString();
    }
    private static void use(ServerPlayer p, BlockPos at) { p.gameMode.useItemOn(p, p.serverLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(at.getCenter(), Direction.NORTH, at, false)); }

    private static void doors() {
        BlockPos at = new BlockPos(60, FLOOR, 20);
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); p.teleportTo(p.serverLevel(), 60, FLOOR, 17.5, 0, 10); });
        sleep(1500);
        List<Block> all = BuiltInRegistries.BLOCK.stream().filter(b -> b instanceof DoorBlock).toList();
        Map<String, List<String>> kinds = new TreeMap<>();
        for (Block b : all) {
            String r = server(p -> {
                ServerLevel l = p.serverLevel();
                pair(l, at, b, true);
                use(p, at); String one = open(l, at);
                use(p, at.offset(-1, 1, 0)); String two = open(l, at);
                p.setShiftKeyDown(true); use(p, at); String sneak = open(l, at); p.setShiftKeyDown(false);
                pair(l, at, b, false);
                use(p, at); String row = open(l, at);
                BlockPos.betweenClosed(at.offset(-1, 0, 0), at.above()).forEach(q -> l.setBlock(q, Blocks.AIR.defaultBlockState(), 18));
                return one + " " + two + " " + sneak + " " + row;
            });
            kinds.computeIfAbsent(r, k -> new ArrayList<>()).add(BuiltInRegistries.BLOCK.getKey(b).toString());
        }
        kinds.forEach((k, v) -> log("doors " + k + ": " + v.size() + " " + v.stream().limit(12).toList()));
        check("wooden doors: both open, both close, sneaking moves one, doors in a row move alone", kinds.getOrDefault("oooo cccc oocc oocc", List.of()).contains("minecraft:oak_door"));
        check("iron doors stay shut", kinds.entrySet().stream().filter(e -> e.getValue().contains("minecraft:iron_door")).allMatch(e -> e.getKey().equals("cccc cccc cccc cccc")));
        String power = server(p -> {
            ServerLevel l = p.serverLevel();
            pair(l, at, Blocks.OAK_DOOR, true);
            l.setBlock(at.offset(1, 0, 0), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            String s = open(l, at);
            use(p, at.offset(-1, 0, 0)); s += " " + open(l, at);
            use(p, at.offset(-1, 0, 0)); s += " " + open(l, at);
            l.removeBlock(at.offset(1, 0, 0), false); s += " " + open(l, at);
            return s;
        });
        log("redstone at one wing, then the other wing used twice, then the redstone taken: " + power);
        check("redstone moves one wing and keeps it", power.equals("oocc oooo oocc cccc"));
        srv(p -> pair(p.serverLevel(), at, Blocks.OAK_DOOR, true));
        srv(p -> BlockPos.betweenClosed(at.offset(-1, 0, 0), at.above()).forEach(q -> p.serverLevel().sendBlockUpdated(q, Blocks.AIR.defaultBlockState(), p.serverLevel().getBlockState(q), 3)));
        sleep(800);
        boolean both = client(() -> {
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(at.getCenter(), Direction.NORTH, at, false));
            return mc.level.getBlockState(at).getValue(DoorBlock.OPEN) && mc.level.getBlockState(at.west()).getValue(DoorBlock.OPEN);
        });
        check("the player sees both open at once", both);
        sleep(1200);
        check("and the server agrees", server(p -> open(p.serverLevel(), at)).equals("oooo") && client(() -> mc.level.getBlockState(at).getValue(DoorBlock.OPEN) && mc.level.getBlockState(at.west()).getValue(DoorBlock.OPEN)));
        shot("play_doors");
    }

    // ---- which roofs the game takes for one ----
    private static void roofs() {
        Map<String, TreeSet<String>> open = new TreeMap<>();
        run(() -> {
            for (Block b : BuiltInRegistries.BLOCK) for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                try {
                    var shape = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                    if (shape.isEmpty() || s.blocksMotion() || !s.getFluidState().isEmpty()) continue;
                    var box = shape.bounds();
                    if (box.getXsize() > .99 && box.getZsize() > .99) open.computeIfAbsent(BuiltInRegistries.BLOCK.getKey(b).getNamespace(), k -> new TreeSet<>()).add(BuiltInRegistries.BLOCK.getKey(b).getPath());
                } catch (Throwable ignored) {}
            }
        });
        open.forEach((k, v) -> log("rain falls through " + k + ": " + v.size() + " " + v.stream().limit(60).toList()));
    }

    // ---- fruit trees ----
    private static void trees() {
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities(); });
        run(() -> { mc.options.hideGui = true; mc.options.renderDistance().set(10); mc.options.bobView().set(false); });
        String[] fruit = {"apple", "pear", "plum", "orange", "lemon", "cherry"};
        for (int f = 0; f < fruit.length; f++) {
            String name = fruit[f];
            int z = 200 + 90 * f, n = 9;
            srv(p -> p.teleportTo(p.serverLevel(), 48, FLOOR + 9, z - 46, 0, 0));
            sleep(3500);
            int[] r = server(p -> {
                ServerLevel l = p.serverLevel();
                var tree = l.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.parse("wildorchard:" + name + "_tree")));
                int grown = 0, far = 0, tall = 0, small = 99, high = 0, least = 9999, most = 0;
                java.util.Set<Integer> shapes = new java.util.HashSet<>();
                for (int i = 0; i < n * 3; i++) {   // the first nine stay for the picture
                    BlockPos at = new BlockPos(i < n ? i * 12 : 48, FLOOR, i < n ? z : z + 40);
                    if (tree.place(l, l.getChunkSource().getGenerator(), RandomSource.create((1000L * z + i) * 0x9E3779B97F4A7C15L), at)) grown++;
                    int leaves = 0, low = 99, top = 0, sum = 0;
                    for (BlockPos q : BlockPos.betweenClosed(at.offset(-11, 0, -11), at.offset(11, 24, 11))) {
                        if (i < n && Math.abs(q.getX() - at.getX()) > 5) continue;
                        BlockState s = l.getBlockState(q);
                        if (s.is(BlockTags.LOGS)) top = Math.max(top, q.getY() - FLOOR);
                        if (!(s.getBlock() instanceof LeavesBlock)) continue;
                        leaves++; sum = sum * 31 + q.subtract(at).hashCode();
                        top = Math.max(top, q.getY() - FLOOR);
                        if (s.getValue(BlockStateProperties.DISTANCE) >= 7) far++;
                        if (l.isEmptyBlock(q.below())) low = Math.min(low, q.getY() - FLOOR);
                    }
                    shapes.add(sum); tall = Math.max(tall, top + 1); small = Math.min(small, top + 1); high = Math.max(high, low); least = Math.min(least, leaves); most = Math.max(most, leaves);
                    if (i >= n) BlockPos.betweenClosed(at.offset(-11, 0, -11), at.offset(11, 24, 11)).forEach(q -> l.setBlock(q, Blocks.AIR.defaultBlockState(), 18));
                }
                return new int[]{grown, far, small, tall, high, least, most, shapes.size()};
            });
            log(name + ": grown " + r[0] + " of " + n * 3 + ", " + r[2] + " to " + r[3] + " blocks high, " + r[5] + " to " + r[6] + " leaves, lowest leaf at most " + r[4] + " above ground, " + r[7] + " shapes");
            check(name + " trees grow", r[0] == n * 3);
            check("no leaf of a " + name + " tree would decay: " + r[1], r[1] == 0);
            check("the lowest leaves of every " + name + " tree can be reached", r[4] <= 5);
            check("no two " + name + " trees are alike", r[7] == n * 3);
            until(() -> mc.levelRenderer.hasRenderedAllSections(), 60000);
            sleep(12000);
            shot("play_trees_" + name);
        }
    }

    // ---- rain in a house ----
    /** 1 when the wall rain is kept out, by a switch in shaderfixes. */
    private static void keepOut(boolean on) { run(() -> { try { Class.forName("dev.convergence.shaderfixes.RainRoofs").getField("on").setBoolean(null, on); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }

    @SuppressWarnings("unchecked") private static int drops(AABB room) {
        return client(() -> {
            try {
                var f = net.minecraft.client.particle.ParticleEngine.class.getDeclaredField("particles"); f.setAccessible(true);
                var a = Particle.class.getDeclaredField("age"); a.setAccessible(true);   // one that was just made shows nothing yet
                int n = 0;
                for (var q : ((Map<?, java.util.Queue<Particle>>) f.get(mc.particleEngine)).values()) for (Particle p : q) if (p.getClass().getName().contains("RainStreak") && room.contains(p.getPos()) && a.getInt(p) > 0) {
                    n++;
                    var at = BlockPos.containing(p.getPos());
                    log("a drop in the room: " + p.getPos() + " age " + a.getInt(p) + " alive " + p.isAlive() + " roof " + mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ()));
                }
                return n;
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
    }

    private static void rain() {
        int x = 300, z = 20;
        run(() -> { mc.options.hideGui = true; mc.options.renderDistance().set(8); });
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), x + .5, FLOOR + 1, z + 3.5, 180, 0); });
        sleep(3000);
        String box = (x - 5) + " " + FLOOR + " " + (z - 5) + " " + (x + 5) + " " + (FLOOR + 5) + " " + (z + 5);
        for (String c : List.of("fill " + box + " minecraft:oak_planks hollow", "fill " + (x - 3) + " " + (FLOOR + 1) + " " + (z - 5) + " " + (x + 3) + " " + (FLOOR + 3) + " " + (z - 5) + " minecraft:glass",
                "fill " + (x - 5) + " " + (FLOOR + 1) + " " + (z - 3) + " " + (x - 5) + " " + (FLOOR + 3) + " " + (z + 3) + " minecraft:glass", "fill " + (x + 5) + " " + (FLOOR + 1) + " " + (z - 3) + " " + (x + 5) + " " + (FLOOR + 3) + " " + (z + 3) + " minecraft:glass",
                "fill " + (x - 5) + " " + (FLOOR + 5) + " " + (z - 5) + " " + (x + 5) + " " + (FLOOR + 5) + " " + (z + 5) + " minecraft:spruce_slab", "fill " + (x - 4) + " " + FLOOR + " " + (z - 4) + " " + (x + 4) + " " + FLOOR + " " + (z + 4) + " minecraft:stone",
                "atmospherics wind set 28 60", "atmospherics weather set thunderstorm 1 1200 world", "weather thunder")) cmd(c);
        srv(p -> p.teleportTo(p.serverLevel(), x + .5, FLOOR + 1, z + 3.5, 180, 0));
        sleep(25000);
        AABB room = new AABB(x - 4, FLOOR + 1, z - 4, x + 5, FLOOR + 5, z + 5);
        int[] inside = new int[2];
        for (int turn = 0; turn < 2; turn++) {
            boolean on = turn == 1;
            keepOut(on);
            sleep(3000);
            for (int i = 0; i < 40; i++) { inside[turn] += drops(room); sleep(100); }
            shot(on ? "play_rain_after" : "play_rain_before");
            for (int yaw : new int[]{90, 270}) { srv(p -> p.teleportTo(p.serverLevel(), x + .5, FLOOR + 1, z + .5, yaw, -10)); sleep(1500); shot((on ? "play_rain_after_" : "play_rain_before_") + yaw); }
            srv(p -> p.teleportTo(p.serverLevel(), x + .5, FLOOR + 1, z + 3.5, 180, 0));
        }
        log("lean " + client(() -> { try { var c = Class.forName("com.enzonic.aeronauticswinds.client.RainShape"); return c.getField("rainX").get(null) + " " + c.getField("rainZ").get(null); } catch (ReflectiveOperationException e) { return e.toString(); } }) + ", drops in the room, 40 looks: before " + inside[0] + ", after " + inside[1]);
        check("no drop flies in the room", inside[1] == 0);
        srv(p -> p.teleportTo(p.serverLevel(), x + 14.5, FLOOR + 3, z + 16.5, 140, 5));
        sleep(3000);
        shot("play_rain_outside");
        cmd("atmospherics weather reset world");
        cmd("weather clear");
    }
}
