package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Offgrid in this pack: a survival player places, uses and breaks with the game's own clicks, and after everything that can happen to a
 * building the same things must still be there: in the world, in a cell of Offgrid, on the ground or in the bag.
 * -Dnexustest.part is a list of: place, slabs, panes, layers, paint, break, piston, blast, drill, deploy, water, bearing, ship, edge, tools, again (all by default), and rush, and looks (pictures; with --shaders also with the shader).
 * Without Offgrid in the game the same steps run and only what the game itself promises is checked.
 */
final class Offgrid {
    static final boolean ON = net.neoforged.fml.ModList.get().isLoaded("offgrid");
    private static final int FLOOR = -61;   // the grass of a flat world
    private static BlockPos o;              // the middle of the current stand, one above its floor
    private static int stand;

    static void main() throws Exception {
        log("offgrid " + ON);
        if (mc.player == null) create();
        close();
        ready();
        String part = System.getProperty("nexustest.part", "");
        for (String s : part.isEmpty() ? List.of("place", "slabs", "panes", "layers", "paint", "break", "piston", "blast", "drill", "deploy", "water", "bearing", "ship", "edge", "tools", "again") : List.of(part.split(","))) {
            log("part " + s);
            try {
                switch (s) {
                    case "place" -> place(); case "slabs" -> slabs(); case "panes" -> panes(); case "layers" -> layers(); case "paint" -> paint();
                    case "break" -> breaking(); case "piston" -> pistons(); case "blast" -> blast(); case "drill" -> drill(); case "water" -> water();
                    case "bearing" -> bearing(); case "ship" -> ship(false); case "rush" -> ship(true); case "edge" -> edge(); case "tools" -> tools(); case "again" -> again(); case "looks" -> looks(); case "deploy" -> deploy();
                    default -> check("no part " + s, false);
                }
            } catch (Throwable t) { check(s + ": " + t, false); t.printStackTrace(); }
        }
    }

    static void ready() {
        srv(p -> {
            p.setInvulnerable(true); p.getInventory().clearContent();
            p.getAbilities().mayfly = true; p.getAbilities().flying = true; p.onUpdateAbilities();
        });
        for (String c : List.of("gamerule spawnChunkRadius 0", "gamerule sendCommandFeedback false", "gamerule doWeatherCycle false", "gamerule randomTickSpeed 0", "gamerule blockExplosionDropDecay false", "gamerule tntExplosionDropDecay false", "gamerule mobExplosionDropDecay false", "time set 3500", "attribute @s minecraft:player.block_break_speed base set 20", "effect give @s minecraft:saturation infinite 0 true")) Looks.cmd(c);
        run(() -> { mc.options.hideGui = true; mc.options.fov().set(70); mc.options.bobView().set(false); mc.getToasts().clear(); });
    }

    // ---- what Offgrid keeps, read without compiling against it ----
    static List<?> overlays(Level l, BlockPos pos) {
        if (!ON) return List.of();
        try { return (List<?>) Class.forName("dev.tazer.offgrid.api.OffgridApi").getMethod("getOverlays", net.minecraft.world.level.BlockGetter.class, BlockPos.class).invoke(null, l, pos); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    static BlockState state(Object overlay) { return (BlockState) call(overlay, "getState"); }
    static Vec3 offset(Object overlay) { return (Vec3) call(overlay, "getOffset"); }
    static Vec3 offset(Level l, BlockPos pos) {
        if (!ON) return Vec3.ZERO;
        try { return (Vec3) Class.forName("dev.tazer.offgrid.api.OffgridApi").getMethod("getOffset", net.minecraft.world.level.BlockGetter.class, BlockPos.class).invoke(null, l, pos); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    private static Object call(Object of, String name) { try { var m = of.getClass().getMethod(name); m.setAccessible(true); return m.invoke(of); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }

    // ---- counting ----
    private static void put(TreeMap<String, Integer> m, ItemStack s) { if (!s.isEmpty()) m.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum); }
    static void count(TreeMap<String, Integer> m, Level l, BlockPos pos, BlockState s) {
        if (s.isAir() || !s.getFluidState().isEmpty() && s.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) return;
        if (s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) return;
        if (BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString().equals("offgrid:mixed_slab")) {
            var be = l.getBlockEntity(pos);
            if (be == null || call(be, "getFirst") == null) { m.merge("BROKEN mixed slab", 1, Integer::sum); return; }
            count(m, l, pos, (BlockState) call(be, "getFirst")); count(m, l, pos, (BlockState) call(be, "getSecond"));
            return;
        }
        int n = s.hasProperty(BlockStateProperties.SLAB_TYPE) && s.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE ? 2 : s.hasProperty(BlockStateProperties.CANDLES) ? s.getValue(BlockStateProperties.CANDLES) : 1;
        put(m, new ItemStack(s.getBlock().asItem(), n));
    }
    /** Everything within r blocks of the stand, whatever form it has. Stone, the floor of a stand, is left out. */
    static TreeMap<String, Integer> census(ServerPlayer p, int r) {
        TreeMap<String, Integer> m = new TreeMap<>();
        ServerLevel l = p.serverLevel();
        for (BlockPos b : BlockPos.betweenClosed(o.offset(-r, -1, -r), o.offset(r, 9, r))) {
            count(m, l, b, l.getBlockState(b));
            for (Object v : overlays(l, b)) count(m, l, b, state(v));
        }
        for (var e : l.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(r + 6))) put(m, e.getItem());
        for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.decoration.HangingEntity.class, new AABB(o).inflate(r))) m.merge(e instanceof net.minecraft.world.entity.decoration.Painting ? "minecraft:painting" : "minecraft:item_frame", 1, Integer::sum);
        for (ItemStack s : p.getInventory().items) put(m, s);
        for (ItemStack s : p.getInventory().offhand) put(m, s);
        m.keySet().removeIf(k -> k.equals("minecraft:stone") || k.equals("minecraft:grass_block") || k.equals("minecraft:dirt") || k.equals("minecraft:cobblestone") || k.equals("minecraft:netherite_pickaxe"));
        return m;
    }
    static TreeMap<String, Integer> census(int r) { return server(p -> census(p, r)); }
    static void same(String what, TreeMap<String, Integer> before, TreeMap<String, Integer> after) {
        TreeMap<String, String> d = new TreeMap<>();
        for (String k : before.keySet()) if (!before.get(k).equals(after.get(k))) d.put(k, before.get(k) + " -> " + after.getOrDefault(k, 0));
        for (String k : after.keySet()) if (!before.containsKey(k)) d.put(k, "0 -> " + after.get(k));
        check(what + (d.isEmpty() ? ": nothing doubled, nothing lost (" + before.values().stream().mapToInt(i -> i).sum() + " things)" : ": CHANGED " + d), d.isEmpty());
    }
    /** What stands at a place: the real block and Offgrid's, in words. */
    static String at(BlockPos pos) {
        return server(p -> {
            var l = p.serverLevel();
            StringBuilder b = new StringBuilder(name(l.getBlockState(pos)));
            Vec3 f = offset(l, pos);
            if (f.lengthSqr() > 0) b.append(vec(f));
            if (l.getBlockEntity(pos) != null && name(l.getBlockState(pos)).equals("mixed_slab")) b.append("(" + name((BlockState) call(l.getBlockEntity(pos), "getFirst")) + " + " + name((BlockState) call(l.getBlockEntity(pos), "getSecond")) + ")");
            for (Object v : overlays(l, pos)) b.append(" + ").append(name(state(v))).append(vec(offset(v)));
            return b.toString();
        });
    }
    private static String name(BlockState s) { return s == null ? "null" : BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); }
    private static String vec(Vec3 v) { return String.format(java.util.Locale.ROOT, "[%.2f %.2f %.2f]", v.x, v.y, v.z); }
    /** The same with every property of the blocks. */
    static String full(BlockPos pos) { return server(p -> { StringBuilder b = new StringBuilder(p.serverLevel().getBlockState(pos).toString()); for (Object v : overlays(p.serverLevel(), pos)) b.append(" + ").append(state(v)).append(vec(offset(v))); return b.toString(); }); }
    static int over(BlockPos pos) { return server(p -> overlays(p.serverLevel(), pos).size()); }
    /** Server and client see the same blocks and the same cells. */
    static void agree(String what, int r) {
        sleep(400);
        java.util.function.Function<Level, TreeMap<String, String>> see = l -> {
            TreeMap<String, String> m = new TreeMap<>();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-r, -1, -r), o.offset(r, 7, r))) {
                List<String> v = new ArrayList<>();
                for (Object x : overlays(l, b)) v.add(state(x) + vec(offset(x)));
                java.util.Collections.sort(v);
                m.put(b.toShortString(), l.getBlockState(b) + vec(offset(l, b)) + v);
            }
            return m;
        };
        var a = server(p -> see.apply(p.serverLevel())); var b = client(() -> see.apply(mc.level));
        String d = a.keySet().stream().filter(k -> !a.get(k).equals(b.get(k))).limit(3).map(k -> k + " server " + a.get(k) + " client " + b.get(k)).reduce("", (x, y) -> x + "; " + y);
        check(what + ": server and client agree" + d, d.isEmpty());
    }

    // ---- the player ----
    static void next() {
        stand++;
        o = new BlockPos(8 + 16 * (stand % 12), FLOOR + 4, 24 + 16 * (stand / 12));
        fresh();
    }
    static void fresh() {
        srv(p -> {
            var l = p.serverLevel();
            for (var e : l.getEntities((net.minecraft.world.entity.Entity) null, new AABB(o).inflate(12), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, -1, -7), o.offset(7, 10, 7))) l.setBlock(b, b.getY() < o.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16);
            p.getInventory().clearContent();
        });
        stay(new Vec3(o.getX() + .5, o.getY() + 1, o.getZ() - 2.5));
        sleep(500);
    }
    static void stay(Vec3 at) { srv(p -> { p.setGameMode(GameType.SURVIVAL); p.getAbilities().mayfly = true; p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), at.x, at.y, at.z, 0, 0); p.setDeltaMovement(Vec3.ZERO); }); sleep(300); run(() -> { mc.player.setDeltaMovement(Vec3.ZERO); mc.player.getAbilities().flying = true; mc.player.getAbilities().setFlyingSpeed(0); }); }   // who sneaks in the air sinks
    static void hold(String item, int n) { srv(p -> p.getInventory().add(NexusTest.item(item, n))); pick(item); }
    /** Takes what is already in the bag into the hand. */
    static void pick(String item) {
        srv(p -> {
            var inv = p.getInventory();
            var it = item.isEmpty() ? Items.AIR : NexusTest.item(item, 1).getItem();
            int at = -1;
            for (int i = 0; i < 36; i++) if (it == Items.AIR ? inv.getItem(i).isEmpty() : inv.getItem(i).is(it)) { at = i; break; }
            if (at < 0) { log("WARN not in the bag: " + item); return; }
            ItemStack a = inv.getItem(at), b = inv.getItem(0);
            inv.setItem(at, b); inv.setItem(0, a); inv.selected = 0;
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(0));
            p.inventoryMenu.broadcastFullState();
        });
        run(() -> mc.player.getInventory().selected = 0);
        until(() -> item.isEmpty() ? mc.player.getMainHandItem().isEmpty() : BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(item), 3000);
    }
    /** Looks at a point of the world and says what is under the crosshair there. */
    static HitResult aim(Vec3 at) {
        run(() -> {
            Vec3 d = at.subtract(mc.player.getEyePosition());
            float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
            mc.player.setYRot(yaw); mc.player.setXRot(pitch); mc.player.yRotO = yaw; mc.player.xRotO = pitch; mc.player.setYHeadRot(yaw);
        });
        sleep(160);   // the server has to know it too
        return client(() -> { mc.gameRenderer.pick(1); return mc.hitResult; });
    }
    static Vec3 v(double x, double y, double z) { return new Vec3(o.getX() + x, o.getY() + y, o.getZ() + z); }
    static void sneak(boolean on) { srv(p -> p.setShiftKeyDown(on)); run(() -> mc.options.keyShift.setDown(on)); sleep(150); }
    static void use(Vec3 at, boolean sneaking) { if (sneaking) sneak(true); use(at); if (sneaking) sneak(false); }
    /** The use key with the crosshair on that point. */
    static void use(Vec3 at) {
        aim(at);
        run(() -> { mc.gameRenderer.pick(1); if (mc.hitResult instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK) { if (!mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, h).consumesAction()) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); } else log("WARN nothing under the crosshair at " + at); });
        sleep(220);
    }
    /** Holds the attack key on that point until the thing there is gone. */
    static void dig(Vec3 at) {
        HitResult h = aim(at);
        if (!(h instanceof BlockHitResult b) || h.getType() != HitResult.Type.BLOCK) { log("WARN nothing to break at " + at); return; }
        run(() -> mc.gameMode.startDestroyBlock(b.getBlockPos(), b.getDirection()));
        String what = client(() -> under());
        for (int i = 0; i < 100; i++) {
            sleep(50);
            if (!client(() -> { mc.gameRenderer.pick(1); return under(); }).equals(what)) break;
            run(() -> { if (mc.hitResult instanceof BlockHitResult n) mc.gameMode.continueDestroyBlock(n.getBlockPos(), n.getDirection()); });
        }
        run(() -> mc.gameMode.stopDestroyBlock());
        sleep(300);
    }
    private static String under() {
        if (!(mc.hitResult instanceof BlockHitResult h) || h.getType() != HitResult.Type.BLOCK) return "";
        String id = ""; try { id = "#" + h.getClass().getMethod("getOverlayId").invoke(h); } catch (ReflectiveOperationException e) { /* a block of the grid */ }
        String half = ""; var be = mc.level.getBlockEntity(h.getBlockPos());
        return h.getBlockPos().toShortString() + id + BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(h.getBlockPos()).getBlock()) + half + (be == null ? "" : be.getClass().getSimpleName());
    }
    static void silk() {
        srv(p -> { ItemStack s = new ItemStack(Items.NETHERITE_PICKAXE); s.enchant(p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH), 1); s.enchant(p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY), 5); p.getInventory().add(s); });
        pick("minecraft:netherite_pickaxe");
    }
    static void block(int x, int y, int z, String s) { Looks.cmd("setblock " + (o.getX() + x) + " " + (o.getY() + y) + " " + (o.getZ() + z) + " " + s); }
    static void look(String name, double x, double y, double z, Vec3 to) { stay(v(x, y, z)); aim(to); sleep(1200); shot(name); }

    // ---- parts ----
    private static final String[] SMALL = {"minecraft:torch", "minecraft:lantern", "minecraft:oak_button", "minecraft:flower_pot", "minecraft:candle", "minecraft:lever", "minecraft:stone_pressure_plate", "minecraft:skeleton_skull"};

    private static void place() {
        next();
        for (String t : SMALL) { srv(p -> p.getInventory().add(NexusTest.item(t, 6))); }
        String[] under = {"minecraft:oak_slab", "minecraft:oak_stairs[facing=south]", "minecraft:oak_fence", "terrain_slabs:grass_slab"};
        for (int i = 0; i < SMALL.length; i++) for (int z = 0; z < under.length; z++) block(i - 4, 0, z, under[z]);
        var before = census(7);
        int off = 0, none = 0;
        for (int z = under.length - 1; z >= 0; z--) for (int i = 0; i < SMALL.length; i++) {
            stay(v(i - 3.5, 1.2, z - 1.7));
            pick(SMALL[i]);
            use(v(i - 3.5, z == 2 ? 1 : .5, z + (z == 1 ? .25 : .5)));
            String is = at(o.offset(i - 4, 0, z)) + " / above " + at(o.offset(i - 4, 1, z));
            log(SMALL[i] + " on " + under[z] + ": " + is);
            if (is.contains("[") ) off++; else if (is.endsWith("above air")) none++;
        }
        log("off the grid " + off + ", not placed " + none + " of " + SMALL.length * under.length);
        check("small things sit on slabs and stairs instead of over them: " + off, !ON || off >= 16);
        same("placing small things", before, census(7));
        agree("placing", 6);
        look("og_place", 0, 2.6, -2.6, v(0, 0, 1.5));
        // a hole of one block: a button on each of its five sides, which the game alone cannot do
        fresh();
        for (int x = -1; x <= 1; x++) for (int z = 0; z <= 2; z++) for (int y = 0; y < 2; y++) if (x != 0 || z != 1) block(x, y, z, "minecraft:stone");
        srv(p -> p.getInventory().add(NexusTest.item("minecraft:stone_button", 20)));
        stay(v(.5, .6, 1.5));
        pick("minecraft:stone_button");
        before = census(7);
        stay(v(.5, 2.2, 1.5));
        for (double[] c : new double[][]{{.5, 0, 1.5}, {0, .5, 1.5}, {1, .5, 1.5}, {.5, .5, 1}, {.5, .5, 2}, {.3, .2, 2}, {.8, .8, 2}, {0, .8, 1.8}}) use(v(c[0], c[1], c[2]));
        log("buttons in one hole: " + at(o.offset(0, 0, 1)));
        check("several buttons share one block: " + (1 + over(o.offset(0, 0, 1))), !ON || over(o.offset(0, 0, 1)) >= 3);
        same("filling one block with buttons", before, census(7));
        agree("the hole", 6);
        look("og_hole", .5, 2.2, .9, v(.5, .2, 1.6));
    }

    private static void slabs() {
        next();
        List<String> kinds = new ArrayList<>(List.of("minecraft:oak_slab", "minecraft:stone_brick_slab", "minecraft:cut_copper_slab"));
        for (String s : new String[]{"terrain_slabs:grass_slab", "terrain_slabs:dirt_slab", "terrain_slabs:sand_slab", "framedblocks:framed_slab", "create_connected:copycat_slab", "copycats:copycat_slab"}) if (BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse(s))) kinds.add(s);
        log("slabs: " + kinds);
        for (String k : kinds) srv(p -> p.getInventory().add(NexusTest.item(k, 40)));
        silk();
        var before = census(7);
        int i = 0;
        List<String> odd = new ArrayList<>();
        for (int a = 0; a < kinds.size(); a++) for (int b = 0; b < kinds.size(); b++) {
            if (a == b || i >= 24 && a > 2) continue;
            int x = i % 6 - 3, z = i / 6 % 5; i++;
            BlockPos at = o.offset(x, 0, z);
            stay(v(x + .5, 1.2, z - 1.6));
            pick(kinds.get(a)); use(v(x + .5, 0, z + .5));
            pick(kinds.get(b)); use(v(x + .5, .5, z + .5));
            String full = at(at), above = at(at.above());
            stay(v(x + .5, 1.2, z - 1.6));
            pick("minecraft:netherite_pickaxe"); dig(v(x + .5, full.startsWith("mixed") ? 1 : 1.5, z + .5));
            String left = at(at);
            log(kinds.get(a) + " under " + kinds.get(b) + ": " + full + " / above " + above + " / one broken: " + left);
            if (full.startsWith("mixed") && !kinds.get(a).endsWith(":" + left)) odd.add(kinds.get(a) + "+" + kinds.get(b) + "=" + left);
        }
        check("breaking the upper half leaves the lower one " + odd, odd.isEmpty());
        same("mixing slabs and breaking a half", before, census(7));
        agree("slabs", 6);
        look("og_slabs", 0, 3, -4, v(0, 0, 2));
    }

    private static final String[] HOSTS = {"minecraft:oak_slab", "minecraft:oak_slab[type=top]", "minecraft:oak_stairs[facing=south]", "minecraft:oak_trapdoor[half=bottom]", "terrain_slabs:dirt_slab", "cataclysm:stone_tile_slab"};
    private static final String[] PANES = {"minecraft:glass_pane", "minecraft:iron_bars", "minecraft:oak_fence", "minecraft:cobblestone_wall", "minecraft:chain", "create:brass_bars", "framedblocks:framed_pane"};

    private static void panes() {
        next();
        silk();
        for (String s : PANES) srv(p -> p.getInventory().add(NexusTest.item(s, 6)));
        for (int h = 0; h < HOSTS.length; h++) for (int k = 0; k < PANES.length; k++) block(k * 2 - 6, HOSTS[h].contains("type=top") ? 2 : 0, h, HOSTS[h]);
        sleep(300);
        var before = census(7);
        int logged = 0;
        for (int h = HOSTS.length - 1; h >= 0; h--) for (int k = 0; k < PANES.length; k++) {
            stay(v(k * 2 - 5.5, 1.3, h - 1.8));
            pick(PANES[k]);
            boolean top = HOSTS[h].contains("type=top");
            if (top) stay(v(k * 2 - 5.5, .1, h - 1.5));   // from below, at the lower side of it
            use(top ? v(k * 2 - 5.5, 2.5, h + .5) : v(k * 2 - 5.5, HOSTS[h].contains("trapdoor") ? .1875 : .5, HOSTS[h].contains("stairs") ? h + .25 : h + .5), true);
            String is = at(o.offset(k * 2 - 6, top ? 2 : 0, h));
            log(PANES[k] + " in " + HOSTS[h] + ": " + is + " / above " + at(o.offset(k * 2 - 6, top ? 3 : 1, h)));
            if (is.contains(" + ")) logged++;
        }
        check("panes and bars share a block with slabs and stairs: " + logged + " of " + HOSTS.length * PANES.length, !ON || logged > 12);
        same("panes in slabs", before, census(7));
        agree("panes", 7);
        look("og_panes", 0, 4, -4, v(0, 0, 2));
        // take the slabs away: what stood in them stays or falls, but never vanishes
        pick("minecraft:netherite_pickaxe");
        for (int k = 0; k < PANES.length; k++) { stay(v(k * 2 - 5.5, 1.3, -1.8)); dig(v(k * 2 - 5.2, .25, 0)); }
        sleep(800);
        same("the slab under a pane broken with silk touch", before, census(7));
        look("og_panes_broken", 0, 4, -4, v(0, 0, 2));
    }

    private static void layers() {
        next();
        for (String s : List.of("minecraft:red_carpet", "minecraft:moss_carpet")) srv(p -> p.getInventory().add(NexusTest.item(s, 8)));
        String[] on = {"minecraft:oak_slab", "minecraft:oak_stairs[facing=south]", "terrain_slabs:dirt_slab", "minecraft:oak_fence", "minecraft:lantern"};
        for (int i = 0; i < on.length; i++) block(i * 2 - 4, 0, 1, on[i]);
        silk();
        var before = census(7);
        for (int i = 0; i < on.length; i++) {
            stay(v(i * 2 - 3.5, 1.4, -.8));
            pick("minecraft:red_carpet");
            use(on[i].contains("slab") ? v(i * 2 - 3.5, .5, 1.5) : on[i].contains("stairs") ? v(i * 2 - 3.5, .5, 1.25) : v(i * 2 - 3.5, on[i].contains("fence") ? 1 : .5, 1.5));
            log("carpet on " + on[i] + ": " + at(o.offset(i * 2 - 4, 0, 1)) + " / above " + at(o.offset(i * 2 - 4, 1, 1)));
        }
        same("carpets on slabs and stairs", before, census(7));
        agree("carpets", 6);
        look("og_layers", 0, 2.5, -2.5, v(0, 0, 1));
        // snow falls on slabs, melts again
        fresh();
        for (int x = -3; x < 4; x++) for (int z = 0; z < 5; z++) block(x, 0, z, List.of("minecraft:oak_slab", "terrain_slabs:grass_slab", "minecraft:oak_stairs", "framedblocks:framed_slab").get(Math.floorMod(x, 4)));
        Looks.cmd("fillbiome " + (o.getX() - 7) + " " + (o.getY() - 1) + " " + (o.getZ() - 7) + " " + (o.getX() + 7) + " " + (o.getY() + 9) + " " + (o.getZ() + 7) + " minecraft:snowy_plains");
        Looks.cmd("gamerule snowAccumulationHeight 3"); Looks.cmd("weather rain"); sleep(4000);
        int snow = 0;
        srv(p -> { var l = p.serverLevel(); for (int i = 0; i < 6000; i++) for (var c : List.of(new BlockPos(o.getX() - 7, 0, o.getZ() - 7), o.offset(7, 0, 7))) l.tickPrecipitation(new BlockPos(o.getX() - 7 + l.random.nextInt(15), 0, o.getZ() - 7 + l.random.nextInt(15))); });
        sleep(1500);
        snow = server(p -> { int n = 0; for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, 0, -7), o.offset(7, 2, 7))) { if (p.serverLevel().getBlockState(b).is(Blocks.SNOW)) n++; for (Object x : overlays(p.serverLevel(), b)) if (state(x).is(Blocks.SNOW)) n++; } return n; });
        log("snow lies in " + snow + " places; on a slab: " + at(o.offset(-3, 0, 1)) + ", " + at(o.offset(-2, 0, 1)) + ", " + at(o.offset(-1, 0, 1)) + ", " + at(o.offset(0, 0, 1)));
        check("snow falls", snow > 50);
        agree("snow", 7);
        look("og_snow", 0, 2.5, -3.5, v(0, 0, 1.5));
        Looks.cmd("weather clear");
    }

    private static void paint() {
        next();
        for (String s : List.of("minecraft:painting", "minecraft:item_frame")) srv(p -> p.getInventory().add(NexusTest.item(s, 6)));
        block(3, 0, 1, "minecraft:oak_slab"); block(3, 0, 2, "minecraft:oak_slab");
        for (int x = -4; x < 0; x++) for (int z = 0; z < 4; z++) block(x, 3, z, "minecraft:stone");
        var before = census(7);
        pick("minecraft:painting");
        stay(v(.5, .6, -1.5)); use(v(.5, 0, 1.5));
        stay(v(-1.5, 0, .5)); use(v(-1.5, 3, 2));
        stay(v(3.5, 1.5, -1)); pick("minecraft:item_frame"); use(v(3.5, .5, 1.5));
        sleep(500);
        String is = server(p -> p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.decoration.HangingEntity.class, new AABB(o).inflate(7)).stream().map(e -> e.getType().toShortString() + " " + e.getDirection() + " y " + String.format("%.2f", e.getY() - o.getY())).toList().toString());
        log("hangs: " + is);
        check("paintings lie on a floor and hang under a ceiling: " + is, !ON || is.contains("painting up") && is.contains("painting down"));
        same("paintings and frames", before, census(7));
        look("og_paint", 0, 2.4, -3, v(.5, .5, 1.5));
        // what holds them goes
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, -1, -7), o.offset(7, -1, 7))) p.serverLevel().setBlock(b, Blocks.BARRIER.defaultBlockState(), 3); });
        Looks.cmd("fill " + (o.getX() - 7) + " " + (o.getY() - 1) + " " + (o.getZ() - 7) + " " + (o.getX() + 7) + " " + (o.getY() - 1) + " " + (o.getZ() + 7) + " air");
        sleep(7000);
        var after = census(7); after.remove("minecraft:barrier");
        same("the floor under a painting taken away", before, after);
    }

    /** A little of everything, put there by hand: slabs of two kinds, panes in slabs, things off the grid, a carpet on stairs. All of it drops itself. */
    private static TreeMap<String, Integer> rig() {
        for (String s : List.of("minecraft:oak_slab", "minecraft:birch_slab", "minecraft:oak_fence", "minecraft:torch", "minecraft:oak_button", "minecraft:lantern", "minecraft:red_carpet", "minecraft:oak_planks", "minecraft:oak_stairs")) srv(p -> p.getInventory().add(NexusTest.item(s, 8)));
        stay(v(.5, 1.6, -2.2));
        pick("minecraft:oak_planks"); use(v(-.5, 0, .5)); use(v(1.5, 0, .5));
        pick("minecraft:oak_slab"); use(v(.5, 0, .5)); pick("minecraft:birch_slab"); use(v(.5, .5, .5));          // two kinds in one block
        stay(v(1.9, 1.2, -1.7)); pick("minecraft:oak_slab"); use(v(2.5, 0, .5)); pick("minecraft:oak_fence"); use(v(2.5, .5, .5));          // a fence in a slab
        stay(v(-.9, 1.2, -1.7)); pick("minecraft:oak_stairs"); use(v(-1.5, 0, .5)); pick("minecraft:red_carpet"); use(v(-1.5, .5, .25));   // a carpet on the step
        stay(v(.5, 1.6, -2.2));
        pick("minecraft:torch"); use(v(-.7, 1, .3)); pick("minecraft:oak_button"); use(v(1.3, 1, .3));
        pick("minecraft:lantern"); use(v(.5, 1, .5)); pick("minecraft:torch"); use(v(-1.5, 1, .75)); stay(v(.5, .4, -2.2)); pick("minecraft:oak_button"); use(v(2.5, .75, .375)); use(v(-.5, .5, 0)); stay(v(.5, 1.6, -2.2));
        sleep(300);
        return census(7);
    }
    private static String rigged() { return at(o.offset(-2, 0, 0)) + " | " + at(o.offset(-1, 1, 0)) + " | " + at(o) + " | " + at(o.above()) + " | " + at(o.offset(1, 1, 0)) + " | " + at(o.offset(2, 0, 0)); }

    private static void breaking() {
        next();
        silk();
        var before = rig();
        log("rig: " + rigged());
        agree("the rig", 5);
        look("og_rig", .5, 2.2, -2.6, v(.5, .6, .5));
        stay(v(.5, 1.6, -2.2));
        pick("minecraft:netherite_pickaxe");
        dig(v(.5, .75, 0)); String half = at(o);
        dig(v(-.5, .5, 0)); dig(v(1.5, .5, 0)); stay(v(1.9, 1.2, -1.7)); dig(v(2.5, .25, 0)); stay(v(-.9, 1.2, -1.7)); dig(v(-1.5, .25, 0));
        sleep(1200);
        log("after: " + rigged() + "; the slab was " + half);
        same("breaking what other things stand on", before, census(7));
        agree("after breaking", 5);
        // in creative nothing drops, but nothing may stay either
        next();
        rig();
        Looks.cmd("gamemode creative @s");
        srv(p -> { p.getInventory().clearContent(); for (BlockPos b : BlockPos.betweenClosed(o.offset(-3, 0, -1), o.offset(3, 0, 1))) p.gameMode.destroyBlock(b); });
        sleep(1200);
        int left = server(p -> { int n = 0; for (BlockPos b : BlockPos.betweenClosed(o.offset(-4, 0, -2), o.offset(4, 3, 2))) n += overlays(p.serverLevel(), b).size(); return n; });
        log("after a creative player: " + rigged() + ", " + left + " overlays left");
    }

    private static void power(int x, int y, int z, boolean on) { block(x, y, z, on ? "minecraft:redstone_block" : "minecraft:air"); sleep(900); }

    private static void pistons() {
        for (String kind : new String[]{"piston", "sticky_piston"}) {
            next();
            var before = rig();
            // each of the five columns is pushed two blocks away by its own piston, and pulled back
            for (int x = -2; x <= 2; x++) block(x, 0, 1, "minecraft:" + kind + "[facing=north]");
            var with = census(7);
            log(kind + " before: " + rigged());
            for (int x = -2; x <= 2; x++) block(x, 0, 2, "minecraft:redstone_block");
            sleep(1200);
            var out = census(7); out.remove("minecraft:redstone_block"); out.remove("minecraft:piston_head");
            String moved = server(p -> { StringBuilder s = new StringBuilder(); return ""; });
            log(kind + " pushed: " + at(o.offset(-2, 0, -1)) + " | " + at(o.offset(-1, 1, -1)) + " | " + at(o.offset(0, 0, -1)) + " | " + at(o.offset(0, 1, -1)) + " | " + at(o.offset(1, 1, -1)) + " | " + at(o.offset(2, 0, -1)) + moved);
            same(kind + " pushes the rig", with, out);
            for (int round = 0; round < 4; round++) { for (int x = -2; x <= 2; x++) block(x, 0, 2, "minecraft:air"); sleep(round == 3 ? 900 : 120); for (int x = -2; x <= 2; x++) block(x, 0, 2, "minecraft:redstone_block"); sleep(round == 3 ? 900 : 120); }
            for (int x = -2; x <= 2; x++) block(x, 0, 2, "minecraft:air");
            sleep(1500);
            out = census(7);
            log(kind + " back: " + rigged());
            same(kind + " after nine strokes, some cut short", with, out);
            agree(kind, 5);
        }
        // a slab pushed into the half of another that is free
        next();
        block(0, 0, 0, "minecraft:oak_slab[type=bottom]"); block(0, 0, -1, "minecraft:birch_slab[type=top]"); block(0, 0, 1, "minecraft:sticky_piston[facing=north]");
        block(2, 0, 0, "minecraft:oak_slab[type=bottom]"); block(2, 0, -1, "minecraft:oak_slab[type=top]"); block(2, 0, 1, "minecraft:sticky_piston[facing=north]");
        var before = census(7);
        for (int i = 0; i < 3; i++) {
            block(0, 0, 2, "minecraft:redstone_block"); block(2, 0, 2, "minecraft:redstone_block"); sleep(900);
            String in = at(o.offset(0, 0, -1)) + " and " + at(o.offset(2, 0, -1)) + ", behind " + at(o) + " and " + at(o.offset(2, 0, 0));
            block(0, 0, 2, "minecraft:air"); block(2, 0, 2, "minecraft:air"); sleep(900);
            log("slabs pushed together: " + in + "; pulled: " + at(o.offset(0, 0, -1)) + ", " + at(o) + "; " + at(o.offset(2, 0, -1)) + ", " + at(o.offset(2, 0, 0)));
        }
        same("slabs pushed into each other", before, census(7));
        agree("pushed slabs", 5);
    }

    private static void blast() {
        next();
        var before = rig();
        srv(p -> p.serverLevel().explode(null, o.getX() + .5, o.getY() + 2.2, o.getZ() + .5, 5, Level.ExplosionInteraction.BLOCK));
        sleep(1500);
        log("after the blast: " + rigged());
        var after = census(7);
        same("an explosion beside the rig (no drop decay)", before, after);
        agree("after the blast", 5);
        // only things off the grid, with nothing real in their blocks but air
        next();
        for (int i = 0; i < 6; i++) { srv(p -> p.getInventory().add(NexusTest.item("minecraft:torch", 1))); }
        for (int i = 0; i < 6; i++) block(i - 3, 0, 1, "minecraft:stone_slab");
        pick("minecraft:torch"); for (int i = 0; i < 6; i++) { stay(v(-2.5 + i, 1.2, -.7)); use(v(-2.5 + i, .5, 1.5)); }
        log("torches: " + at(o.offset(0, 0, 1)) + " / " + at(o.offset(0, 1, 1)));
        before = census(7);
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, -1, -7), o.offset(7, -1, 7))) p.serverLevel().setBlock(b, Blocks.OBSIDIAN.defaultBlockState(), 2 | 16); });
        srv(p -> p.serverLevel().explode(null, o.getX() + .5, o.getY() + 1, o.getZ() + 1.5, 4, Level.ExplosionInteraction.BLOCK));
        sleep(1200);
        after = census(7); after.remove("minecraft:obsidian");
        same("an explosion among torches off the grid", before, after);
        int left = server(p -> { int n = 0; for (BlockPos b : BlockPos.betweenClosed(o.offset(-3, 0, 0), o.offset(3, 1, 3))) { n += overlays(p.serverLevel(), b).size(); if (p.serverLevel().getBlockState(b).is(Blocks.TORCH)) n++; } return n; });
        check("the blast took all of them: " + left + " left", left == 0);
    }

    private static void drill() {
        next();
        var before = rig();
        for (int x = -2; x <= 2; x++) { block(x, 0, 1, "create:mechanical_drill[facing=north]"); block(x, 0, 2, "create:creative_motor[facing=north]"); block(x, 1, 1, "create:mechanical_drill[facing=north]"); block(x, 1, 2, "create:creative_motor[facing=north]"); }
        sleep(12000);
        log("drilled: " + rigged());
        var after = census(7); after.remove("create:mechanical_drill"); after.remove("create:creative_motor");
        same("Create drills", before, after);
        agree("drilled", 5);
    }

    /** Deployers set slabs, torches and panes on slabs, and break them again. */
    private static void deploy() {
        for (String[] c : new String[][]{{"minecraft:birch_slab", "minecraft:oak_slab"}, {"minecraft:oak_slab", "minecraft:oak_slab"}, {"minecraft:torch", "minecraft:oak_slab"}, {"minecraft:glass_pane", "minecraft:oak_slab"}, {"minecraft:oak_planks", "minecraft:oak_slab"}}) {
            next();
            block(0, -1, 1, c[1]);   // a deployer places into the free block two away, on what lies under it
            block(0, 2, 1, "create:deployer[facing=down]");
            srv(p -> { var h = p.serverLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, o.offset(0, 2, 1), Direction.UP); if (h == null) { log("WARN no way into the deployer"); return; } var rest = net.neoforged.neoforge.items.ItemHandlerHelper.insertItem(h, NexusTest.item(c[0], 4), false); if (!rest.isEmpty()) log("WARN the deployer did not take " + rest); });
            java.util.function.Supplier<Integer> held = () -> server(p -> { var h = p.serverLevel().getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, o.offset(0, 2, 1), Direction.UP); int n = 0; for (int i = 0; h != null && i < h.getSlots(); i++) if (h.getStackInSlot(i).is(NexusTest.item(c[0], 1).getItem())) n += h.getStackInSlot(i).getCount(); return n; });
            int had = held.get();
            var before = census(7);
            // the motor stands where the deployer has its shaft
            Direction side = server(p -> { var l = p.serverLevel(); BlockPos d = o.offset(0, 2, 1); var b = l.getBlockState(d); for (Direction x : Direction.values()) if (((com.simibubi.create.content.kinetics.base.IRotate) b.getBlock()).hasShaftTowards(l, d, b, x)) return x; return null; });
            log("shaft: " + side);
            if (side == null) { check("the deployer has a shaft", false); return; }
            block(side.getStepX(), 2, 1 + side.getStepZ(), "create:creative_motor[facing=" + side.getOpposite().getName() + "]");
            sleep(9000);
            int left = held.get();
            check("the deployer turns", server(p -> p.serverLevel().getBlockEntity(o.offset(0, 2, 1)) instanceof com.simibubi.create.content.kinetics.base.KineticBlockEntity k && k.getSpeed() != 0));
            var after = census(7); after.remove("create:creative_motor");
            before.merge(c[0], had, Integer::sum); if (left > 0) after.merge(c[0], left, Integer::sum);
            log("a deployer with " + c[0] + " over " + c[1] + ": " + at(o.offset(0, -1, 1)) + " / " + at(o.offset(0, 0, 1)) + ", keeps " + left + " of " + had);
            // no torch: a deployer cannot set one on a slab, with or without Offgrid
            check("the deployer " + (c[0].endsWith("torch") ? "keeps" : "used") + " its " + c[0], c[0].endsWith("torch") == (left == had));
            same("a deployer with " + c[0], before, after);
        }
    }

    private static void water() {
        next();
        var before = rig();
        block(0, 3, 0, "minecraft:water");
        sleep(9000);
        log("under water: " + rigged());
        block(0, 3, 0, "minecraft:air");
        sleep(6000);
        same("water over the rig", before, census(7));
        agree("after the water", 5);
        look("og_water", .5, 2.2, -2.6, v(.5, .6, .5));
    }

    /** The rig on a plate that a bearing turns. */
    private static void bearing() throws Exception {
        next();
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, -1, -7), o.offset(7, -1, 7))) p.serverLevel().setBlock(b, Blocks.STONE.defaultBlockState(), 2); });
        BlockPos floor = o;
        o = o.above(3);
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-3, -1, -1), o.offset(3, -1, 1))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 3); });
        rig();
        block(0, -2, 0, "create:mechanical_bearing[facing=up]");
        srv(p -> p.serverLevel().addFreshEntity(new com.simibubi.create.content.contraptions.glue.SuperGlueEntity(p.serverLevel(), new AABB(o.getX() - 3, o.getY() - 1, o.getZ() - 1, o.getX() + 4, o.getY() + 2, o.getZ() + 2))));
        sleep(500);
        var before = census(7);
        log("on the plate: " + rigged());
        for (int turn = 0; turn < 3; turn++) {
            int t = turn;
            block(0, -3, 0, "create:creative_motor[facing=up]");   // turns it, and with that takes it
            boolean up = until(() -> server(p -> ((com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity) p.serverLevel().getBlockEntity(o.offset(0, -2, 0))).getMovedContraption() != null), 8000);
            check("the bearing takes the rig, time " + turn, up);
            sleep(1500);
            if (turn == 0) {
                var gone = census(7);
                log("left in the world: " + gone.entrySet().stream().filter(e -> !e.getKey().startsWith("create:")).toList());
                look("og_bearing", .5, 3.2, -3.4, v(.5, .6, .5));
            }
            srv(p -> { var be = (com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity) p.serverLevel().getBlockEntity(o.offset(0, -2, 0)); be.setAngle(90 * t); p.serverLevel().setBlock(o.offset(0, -3, 0), Blocks.AIR.defaultBlockState(), 3); });
            boolean down = until(() -> server(p -> ((com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity) p.serverLevel().getBlockEntity(o.offset(0, -2, 0))).getMovedContraption() == null), 8000);
            if (!down) { srv(p -> ((com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity) p.serverLevel().getBlockEntity(o.offset(0, -2, 0))).disassemble()); log("set down by hand"); }
            sleep(1500);
            log("landed after " + 90 * turn + " degrees: " + rigged());
            same("a bearing, turned by " + 90 * turn, before, census(7));
        }
        agree("after the bearing", 5);
        look("og_bearing_landed", .5, 3.2, -4.4, v(.5, .3, .5));
        o = floor;
    }

    /** The same rig as an airship: taken off by a Physics Assembler and set down again. */
    private static void ship(boolean rush) throws Exception {
        if (!net.neoforged.fml.ModList.get().isLoaded("simulated")) { log("no simulated"); return; }
        next();
        BlockPos floor = o;
        o = o.above(3);
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-3, -1, -1), o.offset(3, -1, 1))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 3); });
        rig();
        srv(p -> p.serverLevel().addFreshEntity(new com.simibubi.create.content.contraptions.glue.SuperGlueEntity(p.serverLevel(), new AABB(o.getX() - 3, o.getY() - 1, o.getZ() - 1, o.getX() + 4, o.getY() + 2, o.getZ() + 2))));
        sleep(500);
        var before = census(7);
        log("before it flies: " + rigged());
        Class<?> help = Class.forName("dev.simulated_team.simulated.util.SimAssemblyHelper");
        var up = Arrays.stream(help.getMethods()).filter(m -> m.getName().equals("assembleFromSingleBlock")).findFirst().orElseThrow();
        var down = Arrays.stream(help.getMethods()).filter(m -> m.getName().equals("disassembleSubLevel")).findFirst().orElseThrow();
        for (int turn = 0; turn < 3; turn++) {
            BlockPos root = o.offset(0, -1, 0);
            Object[] got = new Object[1];
            srv(p -> { try { got[0] = up.invoke(null, p.serverLevel(), root, root, true, true); } catch (ReflectiveOperationException e) { throw new RuntimeException(e.getCause() == null ? e : e.getCause()); } });
            Object sub = null; BlockPos[] shift = new BlockPos[1];
            for (var m : got[0].getClass().getMethods()) if (m.getParameterCount() == 0) {
                if (Class.forName("dev.ryanhcode.sable.sublevel.SubLevel").isAssignableFrom(m.getReturnType())) sub = m.invoke(got[0]);
                if (m.getReturnType() == BlockPos.class) shift[0] = (BlockPos) m.invoke(got[0]);
            }
            check("the rig becomes a ship, time " + turn + ": " + sub, sub != null);
            Object ship = sub;
            if (turn == 0) {
                sleep(300);
                look("og_ship", .5, 2.2, -4.4, v(.5, -.5, .5));
            }
            if (!rush) sleep(2500);   // "rush": taken off and set down within a tick or two
            BlockPos plot = shift[0] == null ? centre(ship) : root.offset(shift[0]);
            BlockPos in = server(p -> { var b = plot; for (BlockPos c : BlockPos.betweenClosed(plot.offset(-9, -9, -9), plot.offset(9, 9, 9))) if (p.serverLevel().getBlockState(c).is(Blocks.SMOOTH_STONE)) return c.immutable(); return b; });
            // the lowest corner of the plate goes back to where it was
            srv(p -> { try { down.invoke(null, p.serverLevel(), ship, in, o.offset(-3, -1, -1), net.minecraft.world.level.block.Rotation.NONE, true); } catch (ReflectiveOperationException e) { throw new RuntimeException(e.getCause() == null ? e : e.getCause()); } });
            sleep(1500);
            log("set down: " + rigged());
            same("a ship, flight " + (turn + 1), before, census(7));
        }
        agree("after the ship", 5);
        look("og_ship_landed", .5, 2.2, -4.4, v(.5, .3, .5));
        o = floor;
    }
    private static BlockPos centre(Object ship) throws ReflectiveOperationException {
        Object plot = ship.getClass().getMethod("getPlot").invoke(ship);
        for (var m : plot.getClass().getMethods()) if (m.getReturnType() == BlockPos.class && m.getParameterCount() == 0) return (BlockPos) m.invoke(plot);
        Object b = plot.getClass().getMethod("getBoundingBox").invoke(plot);
        java.util.function.Function<String, Integer> g = n -> { try { return ((Number) b.getClass().getMethod(n).invoke(b)).intValue(); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } };
        return new BlockPos((g.apply("minX") + g.apply("maxX")) / 2, (g.apply("minY") + g.apply("maxY")) / 2, (g.apply("minZ") + g.apply("maxZ")) / 2);
    }

    /** On the seam between two chunks, and with the neighbour chunk unloaded and loaded again. */
    private static void edge() {
        next();
        o = new BlockPos((o.getX() >> 4 << 4) + 16, o.getY(), o.getZ());   // x of the rig runs over the border
        fresh();
        silk();
        for (String s : List.of("minecraft:torch", "minecraft:oak_button")) srv(p -> p.getInventory().add(NexusTest.item(s, 12)));
        for (int z = 0; z < 4; z++) { block(-1, 0, z, "minecraft:oak_slab"); block(0, 0, z, "minecraft:oak_stairs[facing=" + (z < 2 ? "east" : "west") + "]"); }
        var before = census(7);
        pick("minecraft:torch"); for (double z : new double[]{.5, 1.5}) { stay(v(0, 1.2, z - 2)); use(v(-.5, .5, z)); use(v(.25, .5, z)); }
        pick("minecraft:oak_button"); for (double z : new double[]{2.5, 3.5}) { stay(v(0, 1.2, z - 2)); use(v(-.5, .5, z)); use(v(0, .75, z)); }
        log("on the border: " + at(o) + " | " + at(o.west()) + " | " + at(o.offset(0, 0, 1)) + " | " + at(o.offset(-1, 0, 1)));
        same("placing on a chunk border", before, census(7));
        agree("on the border", 5);
        BlockPos here = o;
        srv(p -> p.teleportTo(p.serverLevel(), 3000, 100, 3000, 0, 0));
        until(() -> mc.getSingleplayerServer().overworld().getChunkSource().getChunkNow(here.getX() >> 4, here.getZ() >> 4) == null, 60000);
        check("the chunks were unloaded", server(p -> p.serverLevel().getChunkSource().getChunkNow(here.getX() >> 4, here.getZ() >> 4) == null));
        stay(v(.5, 1.6, -2.2)); sleep(4000);
        same("chunks unloaded and loaded again", before, census(7));
        agree("after unloading", 5);
        pick("minecraft:netherite_pickaxe");
        for (double z : new double[]{.5, 1.5}) { stay(v(0, 1.2, z - 2)); dig(v(-.5, .8, z)); dig(v(.25, .8, z)); }
        for (double z : new double[]{2.5, 3.5}) { stay(v(0, 1.2, z - 2)); dig(v(-.5, .55, z)); dig(v(-.05, .75, z)); }
        sleep(500);
        log("broken on the border: " + at(o) + " | " + at(o.west()) + " | " + at(o.offset(0, 0, 1)) + " | " + at(o.offset(-1, 0, 1)));
        same("breaking on a chunk border", before, census(7));
    }

    /** The wrench, the framed hammer, buckets and hands on things that share a block. */
    private static void tools() {
        next();
        String[] things = {"create:nixie_tube", "create:analog_lever", "create:brass_bars", "create:white_seat", "create:placard", "minecraft:torch"};
        for (String s : things) if (BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse(s))) srv(p -> p.getInventory().add(NexusTest.item(s, 2)));
        srv(p -> p.getInventory().add(NexusTest.item("create:wrench", 1)));
        for (int x = -3; x <= 3; x++) block(x, 0, 1, "minecraft:oak_slab");
        var before = census(7);
        double x = -2.5;
        for (String s : things) { if (!server(p -> p.getInventory().hasAnyMatching(i -> BuiltInRegistries.ITEM.getKey(i.getItem()).toString().equals(s)))) continue; stay(v(x, 1.7, -.7)); pick(s); use(v(x + .1, .5, 1.6)); log(s + " on a slab: " + at(BlockPos.containing(v(x, .1, 1.5))) + " / above " + at(BlockPos.containing(v(x, 1.1, 1.5)))); x += 1; }
        same("Create's small blocks on slabs", before, census(7));
        look("og_tools", 0, 2.4, -2, v(0, .5, 1.5));
        pick("create:wrench");
        x = -2.5;
        for (int i = 0; i < 6; i++, x += 1) {
            stay(v(x, 1.7, -.7));
            srv(p -> p.setShiftKeyDown(true)); run(() -> { mc.player.input.shiftKeyDown = true; mc.options.keyShift.setDown(true); }); sleep(200);
            use(v(x + .1, .6, 1.6)); use(v(x + .1, .55, 1.6));
            run(() -> mc.options.keyShift.setDown(false)); sleep(200);
        }
        sleep(500);
        StringBuilder left = new StringBuilder();
        for (int i = -3; i <= 3; i++) left.append(at(o.offset(i, 0, 1))).append(" / ").append(at(o.offset(i, 1, 1))).append(" | ");
        log("after the wrench: " + left);
        same("sneaking with the wrench", before, census(7));
        agree("tools", 5);
        // builderlinks: the wrench cuts a pane off its neighbour; here the pane shares its block with a slab
        fresh();
        for (int i = -1; i <= 1; i++) block(i, 0, 1, "minecraft:oak_slab");
        block(-2, 0, 1, "minecraft:stone"); block(2, 0, 1, "minecraft:stone");
        srv(p -> { p.getInventory().add(NexusTest.item("minecraft:glass_pane", 3)); p.getInventory().add(NexusTest.item("create:wrench", 1)); });
        before = census(7);
        pick("minecraft:glass_pane"); stay(v(.5, 1.5, -1)); for (int i = -1; i <= 1; i++) use(v(i + .5, .5, 1.5));
        log("panes in slabs: " + full(o.offset(-1, 0, 1)) + " | " + full(o.offset(0, 0, 1)) + " | " + full(o.offset(1, 0, 1)));
        look("og_pane_row", .5, 1.5, -1, v(.5, .5, 1.5));
        pick("create:wrench");
        use(v(.8, .85, 1.45));
        log("after the wrench on the middle one: " + full(o.offset(-1, 0, 1)) + " | " + full(o.offset(0, 0, 1)) + " | " + full(o.offset(1, 0, 1)));
        same("the wrench on panes in slabs", before, census(7));
        agree("panes and wrench", 5);
        look("og_pane_cut", .5, 1.5, -1, v(.5, .5, 1.5));
    }

    /** The world is closed and opened again. */
    private static void again() {
        next();
        silk();
        rig();
        for (int x = -3; x <= 3; x++) block(x, 0, 3, "minecraft:oak_slab");
        pick("minecraft:torch"); for (int x = -3; x < 3; x++) { stay(v(x + .5, 1.2, 1.2)); use(v(x + .5, .5, 3.4)); }
        var before = census(7);
        String was = rigged();
        int light = server(p -> p.serverLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, o.offset(0, 1, 3)));
        run(() -> { mc.level.disconnect(); mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(net.minecraft.network.chat.Component.empty())); mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen()); });
        sleep(3000);
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {}));
        inWorld("the world opens again");
        sleep(3000);
        log("was " + was); log("is  " + rigged());
        check("everything stands where it stood", was.equals(rigged()));
        same("the world closed and opened again", before, census(7));
        agree("after opening", 5);
        int now = server(p -> p.serverLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, o.offset(0, 1, 3)));
        check("torches off the grid still light: " + light + " -> " + now, now == light && now > 8);
        look("og_again", .5, 2.4, -3, v(.5, .3, 1.5));
    }

    /** A small terrace with everything on it, by day and at night, with and without the shader, and on Diorama's map. */
    private static void looks() {
        next();
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, -1, -7), o.offset(7, -1, 7))) p.serverLevel().setBlock(b, Blocks.GRASS_BLOCK.defaultBlockState(), 3); });
        for (String s : List.of("minecraft:oak_slab", "minecraft:stone_brick_slab", "minecraft:cut_copper_slab", "minecraft:torch", "minecraft:lantern", "minecraft:glass_pane", "minecraft:red_carpet", "minecraft:candle", "minecraft:oak_fence", "minecraft:flower_pot")) srv(p -> p.getInventory().add(NexusTest.item(s, 32)));
        String[] below = {"minecraft:oak_slab", "minecraft:stone_brick_slab", "minecraft:cut_copper_slab"};
        for (int x = -2; x <= 2; x++) for (int z = 0; z <= 2; z++) {
            stay(v(x + .5, 1.2, z - 1.5));
            pick(below[z]); use(v(x + .5, 0, z + .5));
            if (z != 1) { pick(below[(z + 1) % 3]); use(v(x + .5, .5, z + .5)); }
        }
        for (int x = -2; x <= 2; x++) { stay(v(x + .5, 1.2, -.5)); pick(x == 0 ? "minecraft:oak_fence" : "minecraft:glass_pane"); use(v(x + .5, .5, 1.5)); }
        for (int x = 3; x <= 5; x++) { block(x, 0, 1, "terrain_slabs:grass_slab"); stay(v(x + .5, 1.2, -.5)); pick(x == 3 ? "minecraft:torch" : x == 4 ? "minecraft:flower_pot" : "minecraft:lantern"); use(v(x + .5, .5, 1.5)); }
        for (int x = -5; x <= -3; x++) { block(x, 0, 1, "minecraft:stone_brick_stairs[facing=south]"); stay(v(x + .5, 1.2, -.5)); pick(x == -5 ? "minecraft:red_carpet" : x == -4 ? "minecraft:candle" : "minecraft:lantern"); use(v(x + .5, .5, 1.25)); }
        // two torches in one block: on the floor of a hole and on its wall
        for (int[] c : new int[][]{{-1, 4}, {1, 4}, {0, 5}}) block(c[0], 0, c[1], "minecraft:stone_bricks");
        agree("the terrace", 6);
        String name = "og_look";
        for (boolean on : java.nio.file.Files.exists(mc.gameDirectory.toPath().resolve("shaderpacks/Eclipse Convergence.zip")) ? new boolean[]{false, true} : new boolean[]{false}) {
            Light.shaders(on);
            for (int t : new int[]{3500, 18000}) {
                Looks.cmd("time set " + t);
                stay(v(.5, 1.6, -4)); aim(v(.5, .3, 1.5)); sleep(on ? 6000 : 1500);
                shot(name + (t > 9000 ? "_night" : "_day") + (on ? "_shader" : ""));
                stay(v(3.5, .9, -1.6)); aim(v(3.5, .5, 1.5)); sleep(on ? 4000 : 800);
                shot(name + "_near" + (t > 9000 ? "_night" : "_day") + (on ? "_shader" : ""));
            }
        }
        Light.shaders(false);
        Looks.cmd("time set 3500");
        if (net.neoforged.fml.ModList.get().isLoaded("diorama")) {
            stay(v(.5, 1.6, -4)); sleep(8000);
            run(() -> { for (var k : mc.options.keyMappings) if (k.getName().equals("key.diorama.open_map")) { k.setKey(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(302)); net.minecraft.client.KeyMapping.resetMapping(); net.minecraft.client.KeyMapping.click(k.getKey()); } });
            sleep(6000);
            log("screen: " + client(() -> mc.screen == null ? "none" : mc.screen.getClass().getName()));
            for (int i = 0; i < 12; i++) { run(() -> { if (mc.screen != null) mc.screen.mouseScrolled(mc.screen.width / 2.0, mc.screen.height / 2.0, 0, 1); }); sleep(200); }
            sleep(5000);
            shot("og_map");
            run(() -> mc.setScreen(null));
        }
    }
}
