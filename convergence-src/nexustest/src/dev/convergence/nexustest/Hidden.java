package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.kruf.createcopycatcasing.copycat.ICopycatEncasedBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.convergence.builderlinks.Frames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;
import xfacthd.framedblocks.api.block.blockentity.IFramedDoubleBlockEntity;

/** Shafts in framed blocks (Copycat Casing with FramedBlocks) and panes that the wrench takes off a side. The pictures have to be looked at. */
final class Hidden {
    static BlockPos o;

    static Block block(String id) { return BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(id)); }
    static void put(BlockPos at, BlockState s) { srv(p -> p.serverLevel().setBlock(at, s, 3)); }
    static BlockState st(BlockPos at) { return server(p -> p.serverLevel().getBlockState(at)); }
    static BlockState cst(BlockPos at) { return client(() -> mc.level.getBlockState(at)); }
    static void hold(String main, int n, String off) { srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, main == null ? ItemStack.EMPTY : item(main, n)); p.setItemInHand(InteractionHand.OFF_HAND, off == null ? ItemStack.EMPTY : item(off, 1)); }); sleep(150); }
    static int held() { return server(p -> p.getMainHandItem().getCount()); }
    /** A real right click, dx dy dz from the corner of the block. */
    static void use(BlockPos at, Direction face, double dx, double dy, double dz) {
        run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(at.getX() + dx, at.getY() + dy, at.getZ() + dz), face, at, false)));
        sleep(350);
    }
    static void front(BlockPos at) { use(at, Direction.NORTH, .5, .5, 0); }
    static String look(BlockGetter l, BlockPos at) {
        FramedBlockEntity f = Frames.frame(l, at);
        BlockState m = ICopycatEncasedBlock.getMaterial(l, at);
        String s = BuiltInRegistries.BLOCK.getKey(m.getBlock()).getPath();
        if (f != null) s += "/" + BuiltInRegistries.BLOCK.getKey(f.getCamo().getContent().getAsBlockState().getBlock()).getPath();
        if (f instanceof IFramedDoubleBlockEntity t) s += "/" + BuiltInRegistries.BLOCK.getKey(t.getCamoTwo().getContent().getAsBlockState().getBlock()).getPath();
        return s;
    }
    static String slook(BlockPos at) { return server(p -> look(p.serverLevel(), at)); }
    static String clook(BlockPos at) { return client(() -> look(mc.level, at)); }
    static void gone() { srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(30))) e.discard(); p.getInventory().clearContent(); }); }

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.SURVIVAL); p.serverLevel().setDayTime(6000); p.getInventory().clearContent();
            o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-20, 0, -4), o.offset(20, 8, 24))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-20, -1, -4), o.offset(20, -1, 24))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 10);
        });
        sleep(600);
        shaft(); standing(); halves(); panes(); paneCamo(); thin(); every(); pictures(); glass(); thinPictures();
    }

    static void shaft() {
        BlockPos a = o.offset(0, 1, 3);
        BlockState sh = block("create:shaft").defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        put(a, sh); put(a.east(), sh);
        put(a.west(), block("create:creative_motor").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST));
        hold("createcopycatcasing:copycat_casing", 1, null);
        front(a);
        check("the casing goes on the shaft: " + st(a), BuiltInRegistries.BLOCK.getKey(st(a).getBlock()).getPath().equals("copycat_encased_shaft"));
        hold("framedblocks:framed_slope", 3, null);
        front(a);
        check("a framed slope goes on the casing: " + slook(a) + ", left " + held(), slook(a).equals("framed_slope/air") && held() == 2);
        check("nothing was placed beside it", st(a.north()).isAir());
        var before = server(p -> ICopycatEncasedBlock.getMaterial(p.serverLevel(), a));
        front(a);
        check("the same block again turns it and costs nothing: " + before + " to " + server(p -> ICopycatEncasedBlock.getMaterial(p.serverLevel(), a)) + ", left " + held(), server(p -> ICopycatEncasedBlock.getMaterial(p.serverLevel(), a)) != before && held() == 2);
        hold("minecraft:grass_block", 4, null);
        front(a);
        check("the frame takes a camo: " + slook(a) + ", left " + held(), slook(a).equals("framed_slope/grass_block") && held() == 3);
        check("the player's own game knows: " + clook(a), clook(a).equals(slook(a)));
        check("its shape is a slope", server(p -> !Block.isShapeFullBlock(p.serverLevel().getBlockState(a).getCollisionShape(p.serverLevel(), a))) && client(() -> !Block.isShapeFullBlock(mc.level.getBlockState(a).getShape(mc.level, a))));
        sleep(800);
        check("the power runs through", server(p -> p.serverLevel().getBlockEntity(a.east()) instanceof KineticBlockEntity k && k.getSpeed() != 0));
        String again = server(p -> {
            var be = p.serverLevel().getBlockEntity(a);
            var made = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(a, be.getBlockState(), be.saveWithFullMetadata(p.registryAccess()), p.registryAccess());
            made.setLevel(p.serverLevel());
            var f = ((dev.convergence.builderlinks.Framed) ((com.kruf.createcopycatcasing.copycat.ICopycatMaterialBlockEntity) made).getCopycatMaterial()).links$frame();
            return f == null ? "nothing" : f.getCamo().getContent().getAsBlockState().getBlock().getDescriptionId();
        });
        check("it is saved with the world: " + again, again.equals("block.minecraft.grass_block"));
        hold("create:wrench", 1, null);
        front(a);
        String got = server(p -> { var l = new java.util.TreeMap<String, Integer>(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty() && !s.is(item("create:wrench", 1).getItem())) l.merge(s.getHoverName().getString() + (s.getComponentsPatch().isEmpty() ? "" : "+"), s.getCount(), Integer::sum); return l.toString(); });
        check("the wrench gives the slope back with its camo: " + got + ", now " + slook(a), got.equals("{Framed Slope+=1}") && slook(a).equals("air"));
        // back on with that very item, then break it
        srv(p -> { for (ItemStack s : p.getInventory().items) if (s.is(item("framedblocks:framed_slope", 1).getItem())) { ItemStack c = s.copy(); s.setCount(0); p.setItemInHand(InteractionHand.MAIN_HAND, c); } });
        sleep(200);
        front(a);
        check("put back it still has the camo: " + slook(a), slook(a).equals("framed_slope/grass_block"));
        gone();
        hold("minecraft:iron_pickaxe", 1, null);
        srv(p -> p.gameMode.destroyBlock(a));
        sleep(300);
        String drops = server(p -> { var l = new java.util.TreeMap<String, Integer>(); for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(20))) l.merge(e.getItem().getHoverName().getString(), e.getItem().getCount(), Integer::sum); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) l.merge(s.getHoverName().getString(), s.getCount(), Integer::sum); return l.toString(); });
        check("broken it drops the shaft and the slope once: " + drops, drops.replace("Iron Pickaxe=1, ", "").equals("{Framed Slope=1, Shaft=1}"));
        gone();
        // the casing mod's own way still works
        put(a, sh); hold("createcopycatcasing:copycat_casing", 1, null); front(a);
        hold("minecraft:bricks", 1, null); front(a);
        check("a plain block works as before: " + slook(a), slook(a).equals("bricks") && server(p -> Block.isShapeFullBlock(p.serverLevel().getBlockState(a).getCollisionShape(p.serverLevel(), a))));
        hold("framedblocks:framed_chest", 1, null); front(a.east());
        for (int i = -1; i < 2; i++) put(a.offset(i, 0, 0), Blocks.AIR.defaultBlockState());
        put(a, sh); hold("createcopycatcasing:copycat_casing", 1, null); front(a);
        hold("framedblocks:framed_chest", 1, null); front(a);
        check("a framed chest is no look for a casing: " + slook(a), slook(a).equals("air"));
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(a.offset(-3, -1, -1), a.offset(3, 2, 3))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 3); });
        gone();
    }

    /** A framed block that already stands takes a shaft in. */
    static void standing() {
        BlockPos a = o.offset(0, 1, 3);
        put(a, block("framedblocks:framed_double_slope").defaultBlockState());
        hold("minecraft:stone_bricks", 2, null);
        use(a, Direction.UP, .5, 1, .5); use(a, Direction.DOWN, .5, 0, .5);
        String was = server(p -> { var b = (FramedBlockEntity) p.serverLevel().getBlockEntity(a); return b.getCamo().getContent() + " " + ((IFramedDoubleBlockEntity) b).getCamoTwo().getContent(); });
        log("standing: " + was);
        hold("create:shaft", 2, null);
        front(a);
        check("without a casing in hand the framed block stays what it is", st(a).is(block("framedblocks:framed_double_slope")));
        put(a.north(), Blocks.AIR.defaultBlockState());
        hold("create:shaft", 2, "createcopycatcasing:copycat_casing");
        front(a);
        check("with one the shaft goes through: " + st(a) + " " + slook(a) + ", left " + held(), slook(a).startsWith("framed_double_slope/stone_bricks") && held() == 1 && st(a).getValue(BlockStateProperties.AXIS) == Direction.Axis.Z);
        check("the casing is not used up", server(p -> p.getOffhandItem().getCount() == 1));
        put(a, block("framedblocks:framed_stairs").defaultBlockState());
        hold("create:cogwheel", 1, "createcopycatcasing:copycat_casing");
        front(a);
        check("a cogwheel too: " + slook(a), slook(a).equals("framed_stairs/air") && st(a).is(block("createcopycatcasing:copycat_encased_cogwheel")));
        put(a, block("create:fluid_pipe").defaultBlockState());
        hold("createcopycatcasing:copycat_casing", 1, null); front(a);
        hold("framedblocks:framed_slab", 1, null); front(a);
        check("a pipe in its casing too: " + slook(a), slook(a).equals("framed_slab/air"));
        put(a, Blocks.AIR.defaultBlockState());
        gone();
    }

    /** A double framed block in a casing takes another block on each half, by where it is clicked. */
    static void halves() {
        BlockPos a = o.offset(0, 1, 3);
        String[][] all = {{"framed_double_slab", "UP", "DOWN"}, {"framed_double_slope", "UP", "DOWN"}, {"framed_double_panel", "NORTH", "SOUTH"}, {"framed_double_stairs", "UP", "DOWN"}};
        for (String[] t : all) for (int turn = 0; turn < 2; turn++) {
            Direction one = Direction.valueOf(t[1 + turn]), two = one.getOpposite();
            srv(p -> { for (BlockPos b : BlockPos.betweenClosed(a.offset(-1, -1, -1), a.offset(1, 1, 1))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
            look(a, "copycat_encased_shaft", Direction.Axis.X, one(t[0]));
            sleep(250);
            hold("minecraft:stone_bricks", 4, null);
            use(a, one, .5 + one.getStepX() * .5, .5 + one.getStepY() * .5, (t[1].equals("UP") ? .75 : .5) + one.getStepZ() * .5);
            use(a, one, .5 + one.getStepX() * .5, .5 + one.getStepY() * .5, (t[1].equals("UP") ? .75 : .5) + one.getStepZ() * .5);
            check(t[0] + " " + one + " takes one block on that half, and the next goes beside it: " + slook(a) + ", left " + held(), held() == 2 && slook(a).contains("stone_bricks") && slook(a).contains("air"));
            hold("minecraft:oak_planks", 4, null);
            use(a, two, .5 + two.getStepX() * .5, .5 + two.getStepY() * .5, (t[1].equals("UP") ? .75 : .5) + two.getStepZ() * .5);
            check("  and another on the other: " + slook(a) + " " + clook(a) + ", left " + held(), held() == 3 && slook(a).contains("stone_bricks") && slook(a).contains("oak_planks") && slook(a).equals(clook(a)));
            String drawn = client(() -> {
                BlockState s = mc.level.getBlockState(a);
                var model = mc.getBlockRenderer().getBlockModel(s);
                var data = model.getModelData(mc.level, a, s, mc.level.getBlockEntity(a).getModelData());
                var rnd = net.minecraft.util.RandomSource.create(1);
                var names = new java.util.TreeSet<String>();
                for (var l : model.getRenderTypes(s, rnd, data)) for (int d = -1; d < 6; d++) for (var q : model.getQuads(s, d < 0 ? null : Direction.values()[d], rnd, data, l)) names.add(q.getSprite().contents().name().getPath());
                return names.toString();
            });
            check("  both are drawn: " + drawn, drawn.contains("stone_bricks") && drawn.contains("oak_planks"));
            hold("framedblocks:framed_hammer", 1, null);
            run(() -> mc.player.setShiftKeyDown(false));
            use(a, one, .5 + one.getStepX() * .5, .5 + one.getStepY() * .5, (t[1].equals("UP") ? .75 : .5) + one.getStepZ() * .5);
            check("  the hammer takes that one off again: " + slook(a), !slook(a).contains("stone_bricks") && slook(a).contains("oak_planks"));
            srv(p -> { for (BlockPos b : BlockPos.betweenClosed(a.offset(-1, -1, -1), a.offset(1, 1, 1))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
            gone();
        }
    }

    static net.minecraft.world.phys.shapes.VoxelShape touch(BlockPos at) { return server(p -> p.serverLevel().getBlockState(at).getCollisionShape(p.serverLevel(), at, net.minecraft.world.phys.shapes.CollisionContext.empty())); }
    static double volume(net.minecraft.world.phys.shapes.VoxelShape s) { double v = 0; for (var b : s.toAabbs()) v += b.getXsize() * b.getYsize() * b.getZsize(); return v; }
    static void real(BlockPos at, String id) { srv(p -> p.serverLevel().setBlock(at, Block.updateFromNeighbourShapes(block(id).defaultBlockState(), p.serverLevel(), at), 3)); }
    static BlockState one(String id) { return block("framedblocks:" + id).defaultBlockState(); }

    /** A pane in a frame is as thin as a pane, and the two kinds hold on to each other. */
    static void thin() {
        BlockPos a = o.offset(0, 1, 3);
        String gp = "minecraft:glass_pane";
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(a.offset(-3, -1, -2), a.offset(3, 3, 3))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
        for (String id : new String[] {"framed_cube", "framed_slab", "framed_double_slab", "framed_slope", "framed_double_slope"}) {
            real(a.west(), gp); real(a.east(), gp);
            BlockState s = one(id);
            framed(a, s, id.contains("double") ? new String[] {gp, gp} : new String[] {gp});
            sleep(250);
            check(id + ": the panes on both sides reach for it: " + side(st(a.west()), Direction.EAST) + side(st(a.east()), Direction.WEST), side(st(a.west()), Direction.EAST) && side(st(a.east()), Direction.WEST) && side(cst(a.west()), Direction.EAST));
            var t = touch(a);
            check("  it is thin and goes from side to side: " + t.bounds() + " " + volume(t), t.max(Direction.Axis.Z) - t.min(Direction.Axis.Z) < .13 && t.min(Direction.Axis.X) == 0 && t.max(Direction.Axis.X) == 1 && volume(t) < .126);
            check("  the player's game agrees", client(() -> mc.level.getBlockState(a).getShape(mc.level, a).bounds()).equals(t.bounds()));
            String d = drawn(a);
            check("  it is drawn thin: " + d, !d.startsWith("0") && d.contains("glass"));
            if (id.equals("framed_cube")) {
                hold("create:wrench", 1, null);
                use(a, Direction.NORTH, .9, .5, .4375);
                check("  the wrench parts them: " + touch(a).bounds(), touch(a).max(Direction.Axis.X) < .6 && !side(st(a.east()), Direction.WEST));
                use(a, Direction.EAST, .5625, .5, .5);
                check("  and joins them again", touch(a).max(Direction.Axis.X) == 1 && side(st(a.east()), Direction.WEST));
                put(a.east(), Blocks.AIR.defaultBlockState());
                hold(gp, 1, null);
                use(a.east().below().below(), Direction.UP, .5, 1, .5);
                real(a.east(), gp);
            }
            hold("framedblocks:framed_hammer", 1, null);
            srv(p -> ((FramedBlockEntity) p.serverLevel().getBlockEntity(a)).setCamo(xfacthd.framedblocks.api.camo.empty.EmptyCamoContainer.EMPTY, false));
            put(a, Blocks.AIR.defaultBlockState());
            check("  broken, they let go", !side(st(a.west()), Direction.EAST) && !side(st(a.east()), Direction.WEST));
        }
        framed(a, one("framed_double_slab"), "minecraft:stone_bricks", gp);
        var t = touch(a);
        check("only the half with the pane is thin: " + t.toAabbs(), volume(t) > .5 && volume(t) < .57);
        put(a, Blocks.AIR.defaultBlockState());
        framed(a, one("framed_slab"), "minecraft:glass");
        check("whole glass stays thick", Math.abs(volume(touch(a)) - .5) < 1e-6);
        put(a, Blocks.AIR.defaultBlockState()); put(a.west(), Blocks.AIR.defaultBlockState()); put(a.east(), Blocks.AIR.defaultBlockState());
        put(a.east().below().below().above(), Blocks.AIR.defaultBlockState());
        gone();
        // every shape in the list, with panes on both parts between two blocks
        var bad = new java.util.TreeSet<String>();
        put(a.west(), Blocks.STONE.defaultBlockState()); put(a.east(), Blocks.STONE.defaultBlockState());
        int n = 0;
        for (Block b : BuiltInRegistries.BLOCK) {
            if (!b.defaultBlockState().is(Frames.SHAPES)) continue;
            framed(a, b.defaultBlockState(), server(p -> { p.serverLevel().setBlock(a, b.defaultBlockState(), 2); return p.serverLevel().getBlockEntity(a) instanceof IFramedDoubleBlockEntity; }) ? new String[] {gp, gp} : new String[] {gp});
            sleep(60); n++;
            String id = BuiltInRegistries.BLOCK.getKey(b).getPath(), d = drawn(a);
            boolean chunky = dev.convergence.builderlinks.Thin.anyThin(server(p -> dev.convergence.builderlinks.Thin.parts((FramedBlockEntity) p.serverLevel().getBlockEntity(a))));
            if (d.startsWith("0")) bad.add(id + ": " + d); else if (!chunky) log("not thinned: " + id); else if (touch(a).isEmpty()) bad.add(id + ": no shape");
        }
        check("all " + n + " shapes are drawn with panes " + bad, bad.isEmpty());
        put(a, Blocks.AIR.defaultBlockState()); put(a.west(), Blocks.AIR.defaultBlockState()); put(a.east(), Blocks.AIR.defaultBlockState());
        gone();
        rims(a);
    }

    /** A rim where the glass is cut, on both large faces, and none where it goes on. Between two panes that run east and west. */
    static void rims(BlockPos a) {
        String gp = "minecraft:glass_pane", st = "minecraft:stone_bricks";
        var turned = one("framed_double_panel").rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_90);
        Object[][] all = {{"slab beside stone", one("framed_double_slab"), true, new String[] {st, gp}}, {"slab alone", one("framed_slab"), true, new String[] {gp}},
                {"panel beside stone", turned, true, new String[] {st, gp}}, {"stairs beside stone", one("framed_double_stairs"), true, new String[] {st, gp}},
                {"slope beside stone", one("framed_double_slope").rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_90), true, new String[] {st, gp}},
                {"whole block", one("framed_cube"), false, new String[] {gp}}, {"two glass slabs", one("framed_double_slab"), false, new String[] {gp, gp}},
                {"two glass panels", turned, false, new String[] {gp, gp}}};
        for (Object[] t : all) {
            real(a.west(), gp); real(a.east(), gp); framed(a, (BlockState) t[1], (String[]) t[3]); sleep(400);
            int[] n = rim(a);
            check("rim, " + t[0] + ": " + n[0] + " to the north, " + n[1] + " to the south", (Boolean) t[2] ? n[0] > 0 && n[1] > 0 : n[0] + n[1] == 0);
            for (BlockPos b : java.util.List.of(a, a.west(), a.east())) put(b, Blocks.AIR.defaultBlockState());
        }
        // panes hold on to the narrow ends of vertical stairs, plain ones and framed ones
        int tips = 0;
        for (Direction turn : Direction.Plane.HORIZONTAL) {
            put(a, block("framedblocks:framed_vertical_stairs").defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, turn));
            var full = dev.convergence.builderlinks.Thin.full(st(a));
            for (Direction d : Direction.Plane.HORIZONTAL) {
                boolean whole = Block.isFaceFull(full, d);
                real(a.relative(d), gp); sleep(150);
                boolean plain = side(st(a.relative(d)), d.getOpposite());
                framed(a.relative(d), one("framed_cube"), gp); sleep(150);
                var t = touch(a.relative(d)).move(d.getStepX(), 0, d.getStepZ());
                boolean thin = t.max(d.getAxis()) - t.min(d.getAxis()) > .5;
                check("vertical stairs " + turn + ", " + (whole ? "broad" : "narrow") + " side " + d + ": plain " + plain + ", framed " + thin, plain && thin);
                if (!whole) tips++;
                put(a.relative(d), Blocks.AIR.defaultBlockState());
            }
        }
        check("vertical stairs have two narrow ends each: " + tips, tips == 8);
        put(a, Blocks.AIR.defaultBlockState());
        gone();
    }

    /** Faces to the north and south that are marked as a rim. */
    static int[] rim(BlockPos a) {
        return client(() -> {
            BlockState s = mc.level.getBlockState(a);
            var model = mc.getBlockRenderer().getBlockModel(s);
            var data = model.getModelData(mc.level, a, s, mc.level.getBlockEntity(a).getModelData());
            var rnd = net.minecraft.util.RandomSource.create(1);
            int[] n = new int[2];
            for (var l : model.getRenderTypes(s, rnd, data)) for (int d = -1; d < 6; d++) for (var q : model.getQuads(s, d < 0 ? null : Direction.values()[d], rnd, data, l))
                if ((q.getVertices()[7] & 1 << 24) != 0) { if (q.getDirection() == Direction.NORTH) n[0]++; if (q.getDirection() == Direction.SOUTH) n[1]++; }
            return n;
        });
    }

    /** How many faces, and which pictures are on them. */
    static String drawn(BlockPos a) {
        return client(() -> {
            try {
                BlockState s = mc.level.getBlockState(a);
                var model = mc.getBlockRenderer().getBlockModel(s);
                var data = model.getModelData(mc.level, a, s, mc.level.getBlockEntity(a).getModelData());
                var rnd = net.minecraft.util.RandomSource.create(1);
                var names = new java.util.TreeSet<String>();
                int n = 0;
                for (var l : model.getRenderTypes(s, rnd, data)) for (int d = -1; d < 6; d++) for (var q : model.getQuads(s, d < 0 ? null : Direction.values()[d], rnd, data, l)) { n++; names.add(q.getSprite().contents().name().getPath()); }
                return n + " " + names;
            } catch (Throwable x) { x.printStackTrace(); return "0 " + x; }
        });
    }

    /** Normal panes on the left of each row, framed ones on the right. */
    static void thinPictures() {
        srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(60))) e.discard(); });
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent(); p.getAbilities().flying = true; p.onUpdateAbilities(); for (BlockPos b : BlockPos.betweenClosed(o.offset(-12, 0, 1), o.offset(12, 8, 12))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
        run(() -> mc.options.hideGui = true);
        String[] kinds = {"minecraft:glass_pane", "create:framed_glass_pane", "minecraft:red_stained_glass_pane"};
        for (int k = 0; k < 3; k++) for (int y = 0; y < 3; y++) {
            int x = 7 - k * 5;
            for (int i = 0; i < 2; i++) real(o.offset(x - i, y, 5), kinds[k]);
            for (int i = 2; i < 4; i++) framed(o.offset(x - i, y, 5), one("framed_cube"), kinds[k]);
        }
        look(.5, .6, -1.5, 0, 4, "thin_walls");
        look(4.5, 2.2, 1.5, 0, 28, "thin_near");
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-12, 0, 1), o.offset(12, 8, 12))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
        // a gable: stone below, pane above, and shapes between panes
        String gp = "minecraft:glass_pane";
        BlockState slope = one("framed_double_slope");
        framed(o.offset(6, 1, 5), slope.rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_90), "minecraft:stone_bricks", gp);
        real(o.offset(5, 1, 5), gp); real(o.offset(4, 1, 5), gp);
        framed(o.offset(3, 1, 5), slope.rotate(net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90), "minecraft:stone_bricks", gp);
        String[] ids = {"framed_double_slab", "framed_double_stairs", "framed_double_panel"};
        for (int i = 0; i < ids.length; i++) {
            BlockPos at = o.offset(0 - i * 3, 1, 5);
            real(at.east(), gp); framed(at, one(ids[i]), "minecraft:stone_bricks", gp); real(at.west(), gp);
        }
        String[] single = {"framed_slope", "framed_stairs", "framed_slab", "framed_panel", "framed_pane"};
        for (int i = 0; i < single.length; i++) { BlockPos at = o.offset(6 - i * 3, 3, 5); real(at.east(), gp); framed(at, one(single[i]), gp); real(at.west(), gp); }
        for (int x = 0; x < 3; x++) look(o.offset(1 - x, 5, 5), "copycat_encased_shaft", Direction.Axis.X, one("framed_cube"), gp);
        real(o.offset(2, 5, 5), gp); real(o.offset(-2, 5, 5), gp);
        look(.5, 1.6, -2.5, 0, 0, "thin_shapes");
        look(3.5, 3.4, 1.5, 0, 35, "thin_shapes_near");
        look(-3.5, 3.4, 1.5, 0, 35, "thin_shapes_near2");
        // a window: half a block of stone on each side and above, a step in the corner, glass between
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-12, 0, 1), o.offset(12, 8, 12))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
        String st = "minecraft:stone_bricks";
        var panel = one("framed_double_panel");
        for (int y = 0; y < 3; y++) {
            framed(o.offset(2, y, 5), panel.rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_90), st, gp);
            framed(o.offset(-2, y, 5), panel.rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_90), gp, st);
            for (int x = -1; x < 2; x++) framed(o.offset(x, y, 5), one("framed_cube"), gp);
        }
        for (int x = -1; x < 2; x++) framed(o.offset(x, 3, 5), one("framed_double_slab"), gp, st);
        framed(o.offset(1, 2, 5), one("framed_double_stairs"), st, gp);
        for (int k = 0; k < 4; k++) { BlockPos at = o.offset(8 - k * 5 - (k > 1 ? 1 : 0), 0, 9); put(at, block("framedblocks:framed_vertical_stairs").defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.from2DDataValue(k))); real(at.east(), gp); real(at.west(), gp); }
        look(.5, 1.2, 1.5, 0, 0, "rim_window");
        look(1.5, 2.2, 3.2, 0, -5, "rim_window_near");
        run(() -> mc.options.hideGui = false);
        srv(p -> p.setGameMode(GameType.SURVIVAL));
    }

    static boolean side(BlockState s, Direction d) { return s.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d)); }

    static void panes() {
        BlockPos a = o.offset(0, 1, 3);
        for (String id : new String[] {"minecraft:glass_pane", "minecraft:iron_bars", "create:framed_glass_pane", "minecraft:red_stained_glass_pane"}) {
            put(a.west(), Blocks.STONE.defaultBlockState()); put(a.east(), Blocks.STONE.defaultBlockState());
            srv(p -> p.serverLevel().setBlock(a, Block.updateFromNeighbourShapes(block(id).defaultBlockState(), p.serverLevel(), a), 3));
            hold("create:wrench", 1, null);
            use(a, Direction.NORTH, .85, .5, .4375);
            check(id + " lets go of the east side", !side(st(a), Direction.EAST) && side(st(a), Direction.WEST) && !side(cst(a), Direction.EAST));
            put(a.east(), Blocks.DIRT.defaultBlockState()); put(a.above(), Blocks.DIRT.defaultBlockState()); put(a.south(), Blocks.DIRT.defaultBlockState());
            sleep(250);
            check("  and stays off when the block changes, but takes a new one: " + st(a), !side(st(a), Direction.EAST) && side(st(a), Direction.SOUTH) && st(a) == cst(a));
            put(a.south(), Blocks.AIR.defaultBlockState()); put(a.above(), Blocks.AIR.defaultBlockState());
            check("  the player's own game remembers the side", client(() -> dev.convergence.builderlinks.Panes.isCut(mc.level, a, Direction.EAST)));
            use(a, Direction.EAST, .5625, .5, .5);
            check("  a click on the post's face joins it again", side(st(a), Direction.EAST) && side(cst(a), Direction.EAST));
            use(a, Direction.NORTH, .15, .5, .4375);
            put(a, Blocks.AIR.defaultBlockState());
            srv(p -> p.serverLevel().setBlock(a, Block.updateFromNeighbourShapes(block(id).defaultBlockState(), p.serverLevel(), a), 3));
            check("  a new pane there knows nothing of the old one", side(st(a), Direction.WEST) && side(st(a), Direction.EAST));
        }
        BlockState pane = Blocks.GLASS_PANE.defaultBlockState();
        put(a.west(), Blocks.AIR.defaultBlockState()); put(a.east(), Blocks.AIR.defaultBlockState()); put(a, Blocks.AIR.defaultBlockState());
        srv(p -> { for (int i = 0; i < 2; i++) { BlockPos b = a.offset(i, 0, 0); p.serverLevel().setBlock(b, Block.updateFromNeighbourShapes(pane, p.serverLevel(), b), 3); } });
        check("two panes hold on to each other", side(st(a), Direction.EAST) && side(st(a.east()), Direction.WEST));
        use(a, Direction.NORTH, .8, .5, .4375);
        check("and both let go", !side(st(a), Direction.EAST) && !side(st(a.east()), Direction.WEST));
        String saved = server(p -> { var c = p.serverLevel().getChunkAt(a); var t = c.writeAttachmentsToNBT(p.registryAccess()); return t == null ? "" : t.toString(); });
        check("the sides are saved with the chunk", saved.contains("builderlinks:cut_panes"));
        hold("minecraft:stick", 1, null);
        use(a, Direction.NORTH, .8, .5, .4375);
        check("only the wrench does it", !side(st(a), Direction.EAST));
        put(a, Blocks.AIR.defaultBlockState()); put(a.east(), Blocks.AIR.defaultBlockState());
        check("nothing is left behind", server(p -> !dev.convergence.builderlinks.Panes.isCut(p.serverLevel(), a, Direction.EAST) && !dev.convergence.builderlinks.Panes.isCut(p.serverLevel(), a.east(), Direction.WEST)));
        gone();
    }

    /** A pane in the hand gives a framed block the glass it is cut from, and the hammer gives the pane back. */
    static void paneCamo() {
        BlockPos a = o.offset(0, 1, 3);
        String[][] all = {{"minecraft:glass_pane", "glass"}, {"minecraft:red_stained_glass_pane", "red_stained_glass"}, {"create:framed_glass_pane", "framed_glass"}, {"create:oak_window_pane", "oak_window"}, {"minecraft:iron_bars", "air"}};
        for (String[] t : all) {
            put(a, block("framedblocks:framed_slab").defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
            hold(t[0], 2, null);
            use(a, Direction.UP, .5, .5, .5);
            boolean takes = !t[1].equals("air");
            String now = server(p -> p.serverLevel().getBlockEntity(a) instanceof FramedBlockEntity b ? BuiltInRegistries.BLOCK.getKey(b.getCamo().getContent().getAsBlockState().getBlock()).getPath() : "?");
            check(t[0] + " on a framed slab: " + now + ", left " + held(), now.equals(t[1]) && (!takes || held() == 1));
            if (takes) {
                hold("framedblocks:framed_hammer", 1, null);
                run(() -> mc.player.setShiftKeyDown(true));
                use(a, Direction.UP, .5, .5, .5);
                String got = server(p -> { var l = new java.util.TreeMap<String, Integer>(); for (ItemStack i : p.getInventory().items) if (!i.isEmpty() && !i.is(item("framedblocks:framed_hammer", 1).getItem())) l.merge(BuiltInRegistries.ITEM.getKey(i.getItem()).toString(), i.getCount(), Integer::sum); return l.toString(); });
                if (got.equals("{}")) { use(a, Direction.UP, .5, .5, .5); got = server(p -> p.getInventory().contains(item(t[0], 1)) ? "{" + t[0] + "=1}" : "{}"); }
                check("  the hammer gives the pane back: " + got, got.equals("{" + t[0] + "=1}"));
            }
            put(a, Blocks.AIR.defaultBlockState()); put(a.above(), Blocks.AIR.defaultBlockState());
            gone();
        }
    }

    static void framed(BlockPos at, BlockState shape, String... camos) {
        srv(p -> {
            p.serverLevel().setBlock(at, shape, 3);
            var b = (FramedBlockEntity) p.serverLevel().getBlockEntity(at);
            b.setCamo(camo(p, camos[0]), false);
            if (camos.length > 1) b.setCamo(camo(p, camos[1]), true);
        });
    }

    static void look(double x, double y, double z, float yaw, float pitch, String name) {
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch));
        sleep(2500); shot(name);
    }

    /** Framed glass beside real glass: there must be no line between them. */
    static void glass() {
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent(); p.getAbilities().flying = true; p.onUpdateAbilities(); for (BlockPos b : BlockPos.betweenClosed(o.offset(-12, 0, 1), o.offset(12, 8, 12))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
        run(() -> mc.options.hideGui = true);
        BlockState cube = block("framedblocks:framed_cube").defaultBlockState();
        String[] real = {"minecraft:glass", "create:framed_glass"};
        for (int g = 0; g < 2; g++) for (int y = 0; y < 3; y++) for (int x = 0; x < 6; x++) {
            BlockPos at = o.offset(6 - g * 7 - x, y, 5);
            if (x < 2) put(at, block(real[g]).defaultBlockState());
            else framed(at, cube, x < 4 ? real[g] : real[g] + "_pane");
        }
        look(.5, .6, -.5, 0, 4, "glass_walls");
        look(6.5, 1.5, 1.5, 30, 20, "glass_near");
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-12, 0, 1), o.offset(12, 8, 12))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
        String[] shapes = {"framed_slab", "framed_panel", "framed_double_slab", "framed_stairs", "framed_slope", "framed_pane"};
        for (int g = 0; g < 2; g++) for (int i = 0; i < shapes.length; i++) for (int x = 0; x < 2; x++) {
            BlockPos at = o.offset(8 - i * 3 - x, g * 2, 5);
            framed(at, block("framedblocks:" + shapes[i]).defaultBlockState(), i == 2 ? new String[] {real[g], real[g]} : new String[] {real[g]});
        }
        for (int x = 0; x < 3; x++) look(o.offset(1 - x, 4, 5), "copycat_encased_shaft", Direction.Axis.X, cube, "minecraft:glass");
        put(o.offset(-2, 4, 5), Blocks.GLASS.defaultBlockState());
        look(.5, 1.6, -2.5, 0, 6, "glass_shapes");
        look(4.5, 3.6, 1, 0, 45, "glass_shapes_near");
        look(-4.5, 3.6, 1, 0, 45, "glass_shapes_near2");
        run(() -> mc.options.hideGui = false);
        srv(p -> p.setGameMode(GameType.SURVIVAL));
    }

    /** The camo that a block in the hand would give. */
    static xfacthd.framedblocks.api.camo.CamoContainer<?, ?> camo(net.minecraft.server.level.ServerPlayer p, String id) {
        ItemStack s = item(id, 1);
        return xfacthd.framedblocks.api.camo.CamoContainerHelper.findCamoFactory(s).applyCamo(p.serverLevel(), p.blockPosition(), p, s);
    }

    static void look(BlockPos at, String kind, Direction.Axis axis, BlockState shape, String... camos) {
        srv(p -> {
            p.serverLevel().setBlock(at, block("createcopycatcasing:" + kind).defaultBlockState().setValue(BlockStateProperties.AXIS, axis), 3);
            var m = ICopycatEncasedBlock.copycatAt(p.serverLevel(), at);
            var t = new net.minecraft.nbt.CompoundTag();
            for (int i = 0; i < camos.length; i++) t.put(i == 0 ? "camo" : "camo_two", xfacthd.framedblocks.api.camo.CamoContainerHelper.writeToDisk(camo(p, camos[i])));
            ((dev.convergence.builderlinks.Framed) m).links$setFrame(t);
            m.set(shape, new ItemStack(shape.getBlock()));
        });
    }

    /** Each shape in the list, as it is drawn. */
    static void every() {
        var all = new java.util.ArrayList<Block>();
        for (Block b : BuiltInRegistries.BLOCK) if (b.defaultBlockState().is(Frames.SHAPES)) all.add(b);
        check("there are shapes in the list: " + all.size(), all.size() > 140);
        for (int i = 0; i < all.size(); i++) look(o.offset(i % 20 * 2 - 19, i / 20 * 2 / 2 * 1, 8 + i / 20 * 2), "copycat_encased_shaft", Direction.Axis.X, all.get(i).defaultBlockState(), "minecraft:oak_planks", "minecraft:stone_bricks");
        sleep(2500);
        var bad = new java.util.TreeSet<String>();
        for (int i = 0; i < all.size(); i++) {
            BlockPos at = o.offset(i % 20 * 2 - 19, i / 20, 8 + i / 20 * 2);
            Block b = all.get(i);
            String r = client(() -> {
                try {
                    BlockState s = mc.level.getBlockState(at);
                    var model = mc.getBlockRenderer().getBlockModel(s);
                    var data = model.getModelData(mc.level, at, s, mc.level.getBlockEntity(at).getModelData());
                    int n = 0; boolean planks = false;
                    var rnd = net.minecraft.util.RandomSource.create(1);
                    for (var t : model.getRenderTypes(s, rnd, data)) for (int d = -1; d < 6; d++) for (var q : model.getQuads(s, d < 0 ? null : Direction.values()[d], rnd, data, t)) { n++; planks |= q.getSprite().contents().name().getPath().contains("oak_planks"); }
                    return n == 0 ? "no faces" : !planks ? "no camo" : s.getShape(mc.level, at).isEmpty() ? "no shape" : "";
                } catch (Throwable x) { return x.toString(); }
            });
            if (!r.isEmpty()) bad.add(BuiltInRegistries.BLOCK.getKey(b).getPath() + ": " + r);
        }
        check("each of them is drawn with its camo " + bad, bad.isEmpty());
        run(() -> mc.options.hideGui = true);
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY() + 9, o.getZ() - 1, 0, 32); });
        sleep(2500); shot("hidden_every");
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-20, 0, 1), o.offset(20, 8, 24))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
    }

    static void pictures() {
        BlockState slope = block("framedblocks:framed_slope").defaultBlockState(), stairs = block("framedblocks:framed_stairs").defaultBlockState(), cube = block("framedblocks:framed_cube").defaultBlockState(), slab = block("framedblocks:framed_slab").defaultBlockState(), dbl = block("framedblocks:framed_double_slope").defaultBlockState();
        BlockState[] shapes = {cube, slope, stairs, slab, dbl, slope, cube, cube};
        String[][] camos = {{"minecraft:stone_bricks"}, {"minecraft:stone_bricks"}, {"minecraft:oak_planks"}, {"minecraft:grass_block"}, {"minecraft:grass_block", "minecraft:bricks"}, {}, {"minecraft:glass"}, {"minecraft:glass"}};
        for (int i = 0; i < shapes.length; i++) look(o.offset(3 - i, 1, 4), "copycat_encased_shaft", Direction.Axis.X, shapes[i], camos[i]);
        put(o.offset(4, 1, 4), block("create:creative_motor").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST));
        put(o.offset(-5, 1, 4), block("create:shaft").defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        look(o.offset(3, 3, 5), "copycat_encased_cogwheel", Direction.Axis.Z, stairs, "minecraft:stone_bricks");
        look(o.offset(1, 3, 5), "copycat_encased_large_cogwheel", Direction.Axis.Z, slab, "minecraft:oak_planks");
        put(o.offset(-1, 3, 5), block("framedblocks:framed_slope").defaultBlockState());
        srv(p -> { p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent(); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY() + 1.2, o.getZ() - .4, 0, 14); });
        run(() -> mc.options.hideGui = true);
        sleep(2500); shot("hidden_shafts");
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + 3.5, o.getY() + 1.2, o.getZ() + 8.4, 160, 14)); sleep(1500); shot("hidden_back");
        srv(p -> {
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, 0, 1), o.offset(9, 6, 9))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (int y = 0; y < 3; y++) for (int i = -4; i <= 4; i++) p.serverLevel().setBlock(o.offset(i, y, 4), i == -4 || i == 0 || i == 4 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            for (int y = 0; y < 3; y++) for (int i = -3; i <= 3; i++) if (i != 0) { BlockPos b = o.offset(i, y, 4); p.serverLevel().setBlock(b, Block.updateFromNeighbourShapes(Blocks.GLASS_PANE.defaultBlockState(), p.serverLevel(), b), 3); }
            for (int y = 0; y < 3; y++) { dev.convergence.builderlinks.Panes.toggle(p.serverLevel(), o.offset(1, y, 4), Direction.WEST); dev.convergence.builderlinks.Panes.toggle(p.serverLevel(), o.offset(2, y, 4), Direction.EAST); }
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY() + .5, o.getZ() - .6, 0, 8);
        });
        sleep(1800); shot("hidden_panes");
        run(() -> { mc.options.hideGui = false; });
        srv(p -> p.setGameMode(GameType.SURVIVAL));
    }
}
