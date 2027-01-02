package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem;
import com.simibubi.create.content.logistics.funnel.AbstractFunnelBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Funnels go on everything a player clicks with them: as a real right click, sent by the game. */
final class B7Funnels {
    static final List<String> ON = List.of("minecraft:stone", "minecraft:chest", "minecraft:barrel", "minecraft:hopper", "minecraft:furnace", "create:item_vault", "create:depot", "create:basin", "create:andesite_casing", "create:chute", "create:millstone", "farmersdelight:oak_cabinet", "BELT");
    static volatile String seen = "";
    static BlockPos at;

    /** Every step of placing, asked one by one on the server. */
    static void steps(String funnel, String on, Direction f) {
        if (!set(on)) return;
        srv(p -> {
            ItemStack st = item(funnel, 4); p.getInventory().selected = 0; p.getInventory().setItem(0, st);
            var l = p.serverLevel(); Vec3 hit = Vec3.atCenterOf(at).add(f.getStepX() * .5, f.getStepY() * .5, f.getStepZ() * .5);
            var c = new net.minecraft.world.item.context.BlockPlaceContext(p, InteractionHand.MAIN_HAND, st, new BlockHitResult(hit, f, at, false));
            var bi = (net.minecraft.world.item.BlockItem) st.getItem(); String out = "";
            try {
                out += "pos " + c.getClickedPos().subtract(at) + " canPlace " + c.canPlace() + " enabled " + bi.getBlock().isEnabled(l.enabledFeatures());
                var up = bi.updatePlacementContext(c); out += " ctx " + (up != null);
                BlockState own = bi.getBlock().getStateForPlacement(c); out += " own " + own + " survives " + own.canSurvive(l, c.getClickedPos()) + " free " + l.isUnobstructed(own, c.getClickedPos(), net.minecraft.world.phys.shapes.CollisionContext.of(p));
                var m = net.minecraft.world.item.BlockItem.class.getDeclaredMethod("getPlacementState", net.minecraft.world.item.context.BlockPlaceContext.class); m.setAccessible(true);
                out += " state " + m.invoke(bi, c);
                var k = net.minecraft.world.item.BlockItem.class.getDeclaredMethod("canPlace", net.minecraft.world.item.context.BlockPlaceContext.class, BlockState.class); k.setAccessible(true);
                out += " may " + k.invoke(bi, c, own);
                out += " place " + bi.place(c) + " then " + l.getBlockState(c.getClickedPos());
            } catch (Throwable t) { out += " THREW " + (t.getCause() == null ? t : t.getCause()); }
            log("STEPS " + funnel + " on " + on + " " + f + ": " + out);
        });
    }

    /** Every block item of the pack on a stone: what the block itself allows must also go down. */
    static void every() {
        List<net.minecraft.world.item.BlockItem> all = BuiltInRegistries.ITEM.stream().filter(i -> i instanceof net.minecraft.world.item.BlockItem).map(i -> (net.minecraft.world.item.BlockItem) i).toList();
        var bad = new java.util.TreeMap<String, String>(); int[] n = {0, 0};
        var l0 = new java.util.concurrent.atomic.AtomicInteger();
        srv(p -> p.setGameMode(GameType.CREATIVE));
        for (int from = 0; from < all.size(); from += 150) {
            var part = all.subList(from, Math.min(all.size(), from + 150));
            srv(p -> {
                var l = p.serverLevel();
                for (var bi : part) for (Direction f : List.of(Direction.NORTH, Direction.UP, Direction.DOWN)) {
                    String id = BuiltInRegistries.ITEM.getKey(bi).toString();
                    try {
                        for (BlockPos b : BlockPos.betweenClosed(at.offset(-2, -2, -2), at.offset(2, 3, 2))) if (!l.getBlockState(b).isAir()) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2 | 16 | 32);
                        l.setBlock(at, Blocks.STONE.defaultBlockState(), 2 | 16);
                        ItemStack st = new ItemStack(bi); p.getInventory().setItem(0, st);
                        Vec3 hit = Vec3.atCenterOf(at).add(f.getStepX() * .5, f.getStepY() * .5, f.getStepZ() * .5);
                        var c = new net.minecraft.world.item.context.BlockPlaceContext(p, InteractionHand.MAIN_HAND, st, new BlockHitResult(hit, f, at, false));
                        var m = net.minecraft.world.item.BlockItem.class.getDeclaredMethod("getPlacementState", net.minecraft.world.item.context.BlockPlaceContext.class); m.setAccessible(true);
                        BlockState own = (BlockState) m.invoke(bi, c);
                        n[0]++;
                        if (own == null || !c.canPlace()) continue;
                        n[1]++;
                        var r = bi.place(c); BlockState now = l.getBlockState(c.getClickedPos());
                        if (!r.consumesAction()) bad.merge(id, f + "", (a, b) -> a + "," + b);
                        else if (now.isAir()) bad.merge(id, f + "(gone)", (a, b) -> a + "," + b);
                    } catch (Throwable t) { l0.incrementAndGet(); }
                }
                p.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(12)).forEach(net.minecraft.world.entity.Entity::discard);
            });
        }
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(at.offset(-2, -2, -2), at.offset(2, 3, 2))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2 | 16 | 32); });
        for (var e : bad.entrySet()) {
            String in = server(p -> { var s = ((net.minecraft.world.item.BlockItem) BuiltInRegistries.ITEM.get(ResourceLocation.parse(e.getKey()))).getBlock().defaultBlockState(); return s.getTags().map(t -> t.location().toString()).filter(t -> t.startsWith("offgrid:")).toList() + " " + s.getBlock().getClass().getSimpleName(); });
            log("REFUSED " + e.getKey() + " " + e.getValue() + " " + in);
        }
        log("EVERY items " + all.size() + ", clicks " + n[0] + ", allowed by the block " + n[1] + ", refused items " + bad.size() + ", errors " + l0.get());
        check("no block the pack has is refused", bad.isEmpty());
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); });
    }

    static void main() {
        create(); close();
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, PlayerInteractEvent.RightClickBlock.class, e -> seen += (e.getLevel().isClientSide ? " client:" : " server:") + (e.isCanceled() ? "CANCELED " + e.getCancellationResult() : "ok") + "/block " + e.getUseBlock() + "/item " + e.getUseItem());
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); p.getInventory().clearContent(); at = p.blockPosition().offset(0, 1, 3);
            for (BlockPos b : BlockPos.betweenClosed(at.offset(-4, -1, -2), at.offset(4, 4, 4))) p.level().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState()); });
        for (String m : List.of("getPlacementState", "canPlace", "place", "placeBlock")) for (Class<?> k : List.of(net.minecraft.world.item.BlockItem.class, com.simibubi.create.content.logistics.funnel.FunnelItem.class)) for (var d : k.getDeclaredMethods()) if (d.getName().contains(m)) log("METHOD " + k.getSimpleName() + " " + d.getName());
        if ("links".equals(System.getProperty("nexustest.part"))) { links(); return; }
        if ("every".equals(System.getProperty("nexustest.part"))) { every(); return; }
        for (String on : List.of("minecraft:stone", "minecraft:chest", "create:depot")) for (Direction f : List.of(Direction.NORTH, Direction.UP)) steps("create:andesite_funnel", on, f);
        if ("steps".equals(System.getProperty("nexustest.part"))) return;
        for (String funnel : List.of("create:andesite_funnel", "create:brass_funnel")) for (String on : ON) for (Direction f : List.of(Direction.NORTH, Direction.UP, Direction.DOWN)) {
            if (on.equals("BELT") && f == Direction.DOWN) continue;
            for (boolean sneak : new boolean[]{false, true}) one(funnel, on, f, sneak);
        }
        shot("b7_funnels");
        behind();
        aim();
    }

    static boolean set(String on) {
        if (!on.equals("BELT") && !BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(on))) { log("not here: " + on); return false; }
        srv(p -> {
            var l = p.serverLevel();
            for (BlockPos b : BlockPos.betweenClosed(at.offset(-3, -1, -2), at.offset(3, 2, 2))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2 | 16);
            if (on.equals("BELT")) {
                BlockState s = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:shaft")).defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
                l.setBlockAndUpdate(at.west(2), s); l.setBlockAndUpdate(at.east(2), s); BeltConnectorItem.createBelts(l, at.west(2), at.east(2));
            } else l.setBlockAndUpdate(at, BuiltInRegistries.BLOCK.get(ResourceLocation.parse(on)).defaultBlockState());
        });
        sleep(on.equals("BELT") ? 500 : 120); return true;
    }

    static void one(String funnel, String on, Direction f, boolean sneak) {
        if (!set(on)) return;
        srv(p -> { p.getInventory().selected = 0; p.getInventory().setItem(0, item(funnel, 4)); });
        until(() -> mc.player.getMainHandItem().is(item(funnel, 1).getItem()) && mc.player.getMainHandItem().getCount() == 4, 2000);
        run(() -> { mc.options.keyShift.setDown(sneak); }); if (sneak) sleep(150);
        seen = "";
        Vec3 hit = Vec3.atCenterOf(at).add(f.getStepX() * .5, f.getStepY() * .5, f.getStepZ() * .5);
        String res = client(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, f, at, false)).toString());
        sleep(200);
        report(funnel + " on " + on + " " + f + (sneak ? " sneaking" : ""), at.relative(f), res);
        run(() -> { mc.options.keyShift.setDown(false); if (mc.screen != null) mc.screen.onClose(); });
    }

    static void report(String what, BlockPos want, String res) {
        BlockState s = server(p -> p.level().getBlockState(want)), c = client(() -> mc.level.getBlockState(want));
        int left = server(p -> p.getInventory().getItem(0).getCount());
        boolean ok = s.getBlock() instanceof AbstractFunnelBlock && c == s && left == 3;
        check(what + (ok ? "" : ": server " + s + ", client " + c + ", left " + left + ", " + res + "," + seen + ", screen " + client(() -> mc.screen == null ? "none" : mc.screen.getClass().getSimpleName())), ok);
    }

    /** Redstone Links and others that hang on a side, clicked at nine spots of each face, by the game's own click. */
    static void links() {
        for (String id : List.of("create:redstone_link", "create_thaumaturgy:funnel_mirror", "create:nixie_tube", "create:analog_lever", "create:placard", "minecraft:lever")) {
            if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id))) { log("not here: " + id); continue; }
            for (String on : List.of("minecraft:stone", "create:andesite_casing")) for (Direction f : List.of(Direction.NORTH, Direction.UP, Direction.DOWN)) {
                int ok = 0; String why = "";
                for (int k = 0; k < 9; k++) {
                    set(on); double a = (k % 3 - 1) * .3, b = (k / 3 - 1) * .3;
                    srv(p -> p.getInventory().setItem(0, item(id, 4))); sleep(120); seen = "";
                    Vec3 hit = Vec3.atCenterOf(at).add(f.getAxis() == Direction.Axis.Y ? a : a, f.getAxis() == Direction.Axis.Y ? f.getStepY() * .5 : b, f.getAxis() == Direction.Axis.Y ? b : -.5);
                    run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, f, at, false))); sleep(150);
                    BlockState s = server(p -> p.level().getBlockState(at.relative(f))); int left = server(p -> p.getInventory().getItem(0).getCount());
                    if (left == 3) ok++; else why = s + seen;
                    run(() -> { if (mc.screen != null) mc.screen.onClose(); });
                }
                check("LINK " + id + " on " + on + " " + f + ": " + ok + " of 9 " + why, ok == 9);
            }
        }
    }

    /** The other way round: the funnel hangs already, the block comes behind it. */
    static void behind() {
        for (String on : List.of("minecraft:stone", "minecraft:chest", "create:item_vault", "create:andesite_casing")) {
            set("minecraft:air");
            srv(p -> { var l = p.serverLevel();
                l.setBlockAndUpdate(at.north(), BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:andesite_funnel")).defaultBlockState().setValue(BlockStateProperties.FACING, Direction.NORTH));
                l.setBlockAndUpdate(at.below(), Blocks.STONE.defaultBlockState()); p.getInventory().setItem(0, item(on, 4)); });
            sleep(300);
            run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at.below()).add(0, .5, 0), Direction.UP, at.below(), false))); sleep(300);
            String s = server(p -> BuiltInRegistries.BLOCK.getKey(p.level().getBlockState(at).getBlock()).toString());
            check(on + " behind a funnel that hangs: " + s, s.equals(on));
        }
    }

    /** The whole way: look at it and press the use key. */
    static void aim() {
        for (boolean top : new boolean[]{true, false}) for (String on : List.of("minecraft:stone", "minecraft:chest", "create:item_vault", "create:depot", "BELT")) for (String funnel : List.of("create:andesite_funnel", "create:brass_funnel")) {
            if (!set(on)) continue;
            srv(p -> { p.getInventory().setItem(0, item(funnel, 4)); if (top) p.level().setBlockAndUpdate(at.offset(0, 0, -3), Blocks.STONE.defaultBlockState()); else p.level().setBlockAndUpdate(at.offset(0, 0, -3), Blocks.AIR.defaultBlockState());
                p.connection.teleport(at.getX() + .5, at.getY() + (top ? 1 : -1), at.getZ() - 2.5, 0, top ? 30 : 3); });
            sleep(700); seen = "";
            BlockHitResult h = client(() -> mc.hitResult instanceof BlockHitResult b ? b : null);
            String look = h == null ? "nothing" : h.getBlockPos().subtract(at) + " " + h.getDirection() + " " + h.getType();
            run(() -> net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey())); sleep(600);
            check("it looks at the " + on, h != null && h.getBlockPos().equals(at));
            if (h == null) { check("use key, " + funnel + " on " + on + ": looks at it", false); continue; }
            report("use key, " + (top ? "top, " : "side, ") + funnel + " on " + on + " (looks at " + look + ")", h.getBlockPos().relative(h.getDirection()), ""); shot("b7_key_" + on.replace(':', '_'));
            run(() -> { if (mc.screen != null) mc.screen.onClose(); }); sleep(200);
        }
    }
}
