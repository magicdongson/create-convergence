package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.duffopuffo.weatherglass.client.FilmSprites;
import com.duffopuffo.weatherglass.client.FogBlurRenderer;
import com.duffopuffo.weatherglass.client.FogCover;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import java.io.File;

/** Framed panes beside normal ones with the shader pack, in snow, rain, fog and lamp light. West half of each wall normal, east half framed. */
final class PaneWeather {
    private static BlockPos o;
    private static final String GP = "minecraft:glass_pane";

    /** @return mean colour of the left and of the right half of the window band */
    private static float[][] view(double x, double y, double z, float yaw, float pitch, String name) throws Exception {
        srv(p -> p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch));
        sleep(3500);
        NativeImage[] shot = {null};
        run(() -> shot[0] = Screenshot.takeScreenshot(mc.getMainRenderTarget()));
        NativeImage i = shot[0];
        new File(mc.gameDirectory, "screenshots").mkdirs();
        i.writeToFile(new File(mc.gameDirectory, "screenshots/" + name + ".png"));
        int w = i.getWidth(), h = i.getHeight();
        float[][] out = new float[2][3];
        for (int s = 0; s < 2; s++) {
            int n = 0;
            for (int yy = h * 40 / 100; yy < h * 60 / 100; yy++) for (int xx = 0; xx < w / 5; xx++) {
                int c = i.getPixelRGBA(s == 0 ? w / 2 - w / 20 - xx : w / 2 + w / 20 + xx, yy);
                for (int k = 0; k < 3; k++) out[s][k] += c >> 8 * k & 255;
                n++;
            }
            for (int k = 0; k < 3; k++) out[s][k] /= n;
        }
        i.close();
        return out;
    }

    private static void same(String name, float[][] m) {
        float d = 0; for (int k = 0; k < 3; k++) d = Math.max(d, Math.abs(m[0][k] - m[1][k]));
        check("%s: both halves alike, colours %.0f %.0f %.0f and %.0f %.0f %.0f".formatted(name, m[0][0], m[0][1], m[0][2], m[1][0], m[1][1], m[1][2]), d < 9);
    }

    private static void biome(String id) {
        srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withSuppressedOutput(),
            "fillbiome %d %d %d %d %d %d %s".formatted(o.getX() - 14, o.getY() - 4, o.getZ() - 14, o.getX() + 14, o.getY() + 14, o.getZ() + 14, id)));
    }
    private static void sky(int time, boolean wet) { srv(p -> { p.serverLevel().setDayTime(time); p.serverLevel().setWeatherParameters(wet ? 0 : 24000, wet ? 24000 : 0, wet, false); }); }
    private static void redraw() { run(() -> mc.levelRenderer.allChanged()); sleep(5000); }

    private static void room() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent();
            p.getAbilities().flying = true; p.onUpdateAbilities();
            var l = p.serverLevel(); var r = l.getGameRules();
            r.getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
            r.getRule(GameRules.RULE_RANDOMTICKING).set(0, p.server); r.getRule(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT).set(0, p.server);
            Hidden.o = o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 14, 14))) l.setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, -1, 14))) l.setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                l.setBlock(o.offset(x, 5, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
                if (Math.max(Math.abs(x), Math.abs(z)) == 5) for (int y = 0; y < 5; y++) if (Math.abs(z) != 5 || y == 0 || y == 4 || Math.abs(x) == 5) l.setBlock(o.offset(x, y, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
            }
            l.setBlock(o.offset(0, 4, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        });
        biome("minecraft:snowy_plains");
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); mc.getWindow().setWindowed(1280, 720); });
    }

    /** A pane into the slab or the stairs at a place, as Offgrid keeps it. */
    private static void slot(BlockPos at, String id) {
        srv(p -> {
            try {
                var l = p.serverLevel();
                var s = net.minecraft.world.level.block.Block.updateFromNeighbourShapes(Hidden.block(id).defaultBlockState(), l, at);
                Class.forName("dev.tazer.offgrid.world.Overlays").getMethod("add", net.minecraft.server.level.ServerLevel.class, BlockPos.class, net.minecraft.world.level.block.state.BlockState.class, net.minecraft.world.phys.Vec3.class, net.minecraft.nbt.CompoundTag.class).invoke(null, l, at, s, net.minecraft.world.phys.Vec3.ZERO, null);
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
    }
    private static void settle(BlockPos at) {
        srv(p -> { try { Class.forName("dev.tazer.offgrid.world.Connections").getMethod("update", net.minecraft.server.level.ServerLevel.class, BlockPos.class).invoke(null, p.serverLevel(), at); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
    }
    private static String slots(BlockPos at) { return client(() -> Offgrid.overlays(mc.level, at).stream().map(Offgrid::state).toList().toString()); }

    /** Panes in slabs and stairs, and panes at and in vertical stairs: joined, with edges, in snow, rain, fog and lamp light. */
    static void slabs() throws Exception {
        room();
        var cube = Hidden.one("framed_cube");
        var slab = Blocks.STONE_BRICK_SLAB.defaultBlockState();
        var top = slab.setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP);
        // north wall: glass between two rows of slabs whose free halves hold panes. Normal in the west, framed in the east
        for (int x = -4; x <= 4; x++) {
            Hidden.put(o.offset(x, 1, -5), slab); Hidden.put(o.offset(x, 3, -5), top);
            if (x < 0) Hidden.real(o.offset(x, 2, -5), GP); else Hidden.framed(o.offset(x, 2, -5), cube, GP);
        }
        for (int x = -4; x <= 4; x++) { slot(o.offset(x, 1, -5), GP); slot(o.offset(x, 3, -5), GP); }
        // south wall: vertical stairs. Framed glass beside wooden ones in the west, glass ones between panes in the east
        var vs = Hidden.one("framed_vertical_stairs");
        var f = net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;
        for (int y = 1; y < 4; y++) {
            Hidden.framed(o.offset(-4, y, 5), cube, GP);
            Hidden.framed(o.offset(-3, y, 5), vs.setValue(f, y == 2 ? Direction.EAST : Direction.WEST), "minecraft:spruce_planks");
            Hidden.framed(o.offset(-2, y, 5), cube, GP);
            Hidden.real(o.offset(-1, y, 5), GP);
            Hidden.framed(o.offset(0, y, 5), vs.setValue(f, Direction.from2DDataValue(y)), GP);
            Hidden.framed(o.offset(1, y, 5), cube, GP);
            Hidden.framed(o.offset(2, y, 5), vs.setValue(f, y == 1 ? Direction.SOUTH : y == 2 ? Direction.EAST : Direction.WEST), GP);
            Hidden.framed(o.offset(3, y, 5), Hidden.one("framed_vertical_double_stairs").setValue(f, y == 2 ? Direction.EAST : Direction.WEST), "minecraft:stone_bricks", GP);
            Hidden.framed(o.offset(4, y, 5), cube, GP);
        }
        // west wall: stairs with panes in what they leave
        for (int z = -4; z <= 4; z++) for (int y = 1; y < 4; y++) {
            BlockPos at = o.offset(-5, y, z);
            if (y != 2) Hidden.put(at, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, z < 0 ? Direction.NORTH : z == 0 ? Direction.WEST : Direction.SOUTH).setValue(net.minecraft.world.level.block.StairBlock.HALF, y == 1 ? net.minecraft.world.level.block.state.properties.Half.BOTTOM : net.minecraft.world.level.block.state.properties.Half.TOP));
            else Hidden.real(at, GP);
        }
        for (int z = -4; z <= 4; z++) { slot(o.offset(-5, 1, z), GP); slot(o.offset(-5, 3, z), GP); }
        for (BlockPos b : BlockPos.betweenClosed(o.offset(-5, 1, -5), o.offset(5, 3, 5))) settle(b.immutable());
        sleep(3000);
        for (BlockPos b : new BlockPos[] {o.offset(-2, 1, -5), o.offset(2, 1, -5), o.offset(2, 3, -5), o.offset(-5, 1, -3), o.offset(-5, 1, 0)}) { String t = slots(b); log("slot " + b + " " + t); check("a pane shares the block", t.contains("glass_pane")); }
        run(() -> { FogCover.devHeld = true; FogCover.set(0); FilmSprites.setFrost(0); });
        String tag = "sg_" + System.getProperty("nexustest.part", "");
        if (tag.equals("sg_vs")) { seam(); return; }
        sky(5000, false); redraw();
        same("slabs, day, inside", view(.5, .8, 0, 180, 0, tag + "day_in"));
        view(.5, .8, -10, 0, 0, tag + "day_out");
        view(-2, .8, -2.4, 180, 5, tag + "day_near_plain"); view(3, .8, -2.4, 180, 5, tag + "day_near_framed");
        view(-2, .8, 2, 0, 0, tag + "day_vs_wood"); view(2.5, .8, 1.8, 0, 0, tag + "day_vs_glass"); view(2.5, .8, 9.2, 180, 0, tag + "day_vs_glass_out");
        view(-2, .8, .5, 90, 0, tag + "day_stairs");
        sky(18000, false); sleep(1500); view(.5, .8, 0, 180, 0, tag + "night_in");
        sky(5000, true); run(() -> { FogCover.set(1); FilmSprites.setFrost(1); }); redraw();
        same("slabs, frost, inside", view(.5, .8, 0, 180, 0, tag + "frost_in"));
        log("fog faces " + FogBlurRenderer.lastFaces);
        view(.5, .8, -10, 0, 0, tag + "frost_out");
        view(-2, .8, .5, 90, 0, tag + "frost_stairs"); view(1, .8, 0, 0, 0, tag + "frost_vs"); view(1, .8, 10, 180, 0, tag + "frost_vs_out"); sky(18000, true); sleep(1500); view(1, .8, 0, 0, 0, tag + "frost_night"); sky(5000, true);
        run(() -> { FogCover.set(0); FilmSprites.setFrost(0); }); biome("minecraft:plains"); sleep(4000); redraw();
        same("slabs, rain, inside", view(.5, .8, 0, 180, 0, tag + "rain_in"));
        run(() -> { FogCover.devHeld = false; mc.options.hideGui = false; });
    }

    /** Where the thin line at the border of vertical stairs comes from. */
    private static void seam() throws Exception {
        for (int y = 1; y < 4; y++) for (int x : new int[] {0, 1, 2}) {
            BlockPos at = o.offset(x, y, 5);
            String t = client(() -> {
                var b = new StringBuilder();
                try {
                    var st = mc.level.getBlockState(at); var m = mc.getBlockRenderer().getBlockModel(st);
                    var data = m.getModelData(mc.level, at, st, mc.level.getModelData(at));
                    var r = net.minecraft.util.RandomSource.create(1);
                    for (var layer : m.getRenderTypes(st, r, data)) for (int i = -1; i < 6; i++) for (var q : m.getQuads(st, i < 0 ? null : Direction.from3DDataValue(i), r, data, layer)) {
                        int[] v = q.getVertices(); int n = v.length / 4; float x0 = 9, x1 = -9, y0 = 9, y1 = -9, z0 = 9, z1 = -9;
                        for (int k = 0; k < 4; k++) { float vx = Float.intBitsToFloat(v[k * n]), vy = Float.intBitsToFloat(v[k * n + 1]), vz = Float.intBitsToFloat(v[k * n + 2]); x0 = Math.min(x0, vx); x1 = Math.max(x1, vx); y0 = Math.min(y0, vy); y1 = Math.max(y1, vy); z0 = Math.min(z0, vz); z1 = Math.max(z1, vz); }
                        b.append("\n   cull ").append(i).append(" ").append(q.getDirection()).append(" %.3f-%.3f %.3f-%.3f %.3f-%.3f ".formatted(x0, x1, y0, y1, z0, z1)).append(q.getSprite().contents().name());
                    }
                } catch (Throwable e) { b.append(e); }
                return b.toString();
            });
            log("faces at x " + x + " y " + y + t);
        }
        sky(5000, true);
        run(() -> { FogCover.set(0); FilmSprites.setFrost(0); });
        // from here two block borders fall on the middle of a screen pixel, where a sprite without a margin shows a line of its neighbour
        for (int k = 0; k < 4; k++) {
            int kk = k; run(() -> { FogCover.set(kk & 1); FilmSprites.setFrost(kk >> 1); }); sleep(3000);
            view(1, .8, 0, 0, 0, "vs_fog" + (k & 1) + "_frost" + (k >> 1));
        }
    }

    /** Oak vertical stairs with a pane at each narrow end: every direction, normal and framed panes, the pane placed after or before the stairs. */
    static void tips() throws Exception {
        room();
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 14, 14))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); });
        biome("minecraft:plains");
        var f = net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;
        var cube = Hidden.one("framed_cube");
        String[] kinds = {"plain", "plain_first", "framed", "framed_first"};
        Direction[] faces = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        var ends = new Direction[4][];
        for (int i = 0; i < 4; i++) {
            var shape = Hidden.one("framed_vertical_stairs").setValue(f, faces[i]);
            var box = shape.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            ends[i] = Direction.Plane.HORIZONTAL.stream().filter(d -> !net.minecraft.world.level.block.Block.isFaceFull(box, d)).toArray(Direction[]::new);
            check("vertical stairs " + faces[i] + " have two narrow ends: " + java.util.Arrays.toString(ends[i]), ends[i].length == 2);
            for (int k = 0; k < 4; k++) for (int y = 0; y < 2; y++) {
                BlockPos c = o.offset(-9 + 6 * i, y, -9 + 6 * k);
                if (k % 2 == 0) Hidden.framed(c, shape, "minecraft:oak_planks");
                for (Direction d : ends[i]) if (k < 2) Hidden.real(c.relative(d), GP); else Hidden.framed(c.relative(d), cube, GP);
                if (k % 2 == 1) Hidden.framed(c, shape, "minecraft:oak_planks");
            }
        }
        sleep(3000);
        for (int i = 0; i < 4; i++) for (int k = 0; k < 4; k++) for (int y = 0; y < 2; y++) for (Direction d : ends[i]) {
            BlockPos at = o.offset(-9 + 6 * i, y, -9 + 6 * k).relative(d); int kk = k;
            Boolean joined = client(() -> {
                if (kk < 2) return mc.level.getBlockState(at).getValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(d.getOpposite()));
                var parts = dev.convergence.builderlinks.Thin.parts(dev.convergence.builderlinks.Thin.at(mc.level, at));
                return parts != null && (dev.convergence.builderlinks.Thin.mask(mc.level, at, parts, parts.get(0)) >> d.getOpposite().get2DDataValue() & 1) == 1;
            });
            check(kinds[k] + " pane holds on to stairs " + faces[i] + ", end " + d + ", height " + y, joined);
        }
        run(() -> { FogCover.devHeld = true; FogCover.set(0); FilmSprites.setFrost(0); });
        sky(5000, false); redraw();
        String tag = "tip" + System.getProperty("nexustest.part", "") + "_";
        for (int k = 0; k < 4; k += 2) for (int i = 0; i < 4; i++) near(i, k, ends[i], 1.9, tag + kinds[k] + "_" + faces[i].getName());
        for (int k = 0; k < 4; k += 2) { // straight down on the end, then level with it
            double x = -9 + .5, z = -9 + 6 * k + .5; Direction d = ends[0][0];
            view(x + d.getStepX() * .5, 1.7, z + d.getStepZ() * .5, 0, 90, tag + kinds[k] + "_above");
            Direction q = ends[0][1];
            view(x + d.getStepX() * .5 + q.getStepX() * 2.2, -.6, z + d.getStepZ() * .5 + q.getStepZ() * 2.2, q.getOpposite().toYRot(), 0, tag + kinds[k] + "_level");
        }
        biome("minecraft:snowy_plains"); sky(5000, true); run(() -> { FogCover.set(1); FilmSprites.setFrost(1); }); redraw();
        for (int k = 0; k < 4; k += 2) near(0, k, ends[0], 1.9, tag + kinds[k] + "_frost");
        run(() -> { FogCover.devHeld = false; mc.options.hideGui = false; });
    }
    /** From the corner that the stairs leave free, where both ends are seen. */
    private static void near(int i, int k, Direction[] ends, double far, String name) throws Exception {
        double x = ends[0].getStepX() + ends[1].getStepX(), z = ends[0].getStepZ() + ends[1].getStepZ();
        view(-9 + 6 * i + .5 + x * far, .9, -9 + 6 * k + .5 + z * far, (float) Math.toDegrees(Math.atan2(x, -z)), 30, name);
    }

    static void main() throws Exception {
        room();
        var cube = Hidden.one("framed_cube");
        // north wall: normal on the west, framed on the east. The south wall holds shapes
        for (int y = 1; y < 4; y++) for (int x = -4; x <= 4; x++) if (x < 0) Hidden.real(o.offset(x, y, -5), GP); else Hidden.framed(o.offset(x, y, -5), cube, GP);
        String[] south = {"framed_slab", "framed_stairs", "framed_slope", "framed_panel"};
        for (int i = 0; i < 4; i++) {
            Hidden.real(o.offset(-4 + 2 * i, 1, 5), GP);
            Hidden.framed(o.offset(-3 + 2 * i, 1, 5), Hidden.one(south[i]), GP);
            Hidden.real(o.offset(-4 + 2 * i, 3, 5), GP);
            Hidden.framed(o.offset(-3 + 2 * i, 3, 5), Hidden.one(new String[] {"framed_double_slab", "framed_double_stairs", "framed_double_slope", "framed_double_panel"}[i]).rotate(i == 2 ? Rotation.CLOCKWISE_90 : Rotation.NONE), "minecraft:stone_bricks", GP);
            Hidden.real(o.offset(-4 + 2 * i, 2, 5), GP); Hidden.real(o.offset(-3 + 2 * i, 2, 5), GP);
        }
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); mc.getWindow().setWindowed(1280, 720); });
        sleep(3000);
        // [view from inside looks north: the west is on the left], [from outside looks south: the west is on the right]
        run(() -> { FogCover.devHeld = true; FogCover.set(0); FilmSprites.setFrost(0); });
        sky(5000, false); redraw();
        same("day, inside", view(.5, .8, 0, 180, 0, "pw_day_in"));
        same("day, outside", view(.5, .8, -10, 0, 0, "pw_day_out"));
        view(-4, 1, -8, 40, 5, "pw_day_slant"); view(5, 1, -8, -40, 5, "pw_day_slant2");
        view(.5, .8, 0, 0, 0, "pw_day_shapes");
        sky(18000, false); sleep(1500);
        same("night, inside", view(.5, .8, 0, 180, 0, "pw_night_in"));
        same("night, outside", view(.5, .8, -10, 0, 0, "pw_night_out"));
        sky(5000, true);
        run(() -> { FogCover.set(1); FilmSprites.setFrost(1); }); redraw();
        same("frost, inside", view(.5, .8, 0, 180, 0, "pw_frost_in"));
        int faces = FogBlurRenderer.lastFaces;
        check("the fog covers framed panes too: " + faces + " faces", faces >= 27);
        same("frost, outside", view(.5, .8, -10, 0, 0, "pw_frost_out"));
        view(.5, .8, 0, 0, 0, "pw_frost_shapes"); view(-2, 2, 2.6, 0, 0, "pw_frost_shapes_near"); view(2.5, 2, 2.6, 0, 0, "pw_frost_shapes_near2");
        view(.5, .8, 10, 180, 0, "pw_frost_shapes_out");
        run(() -> { FogCover.set(0); FilmSprites.setFrost(0); }); biome("minecraft:plains"); sleep(4000); redraw();
        same("rain, inside", view(.5, .8, 0, 180, 0, "pw_rain_in"));
        same("rain, outside", view(.5, .8, -7.5, 0, 0, "pw_rain_out"));
        view(.5, .8, 7.5, 180, 0, "pw_rain_shapes");
        run(() -> { FogCover.devHeld = false; mc.options.hideGui = false; });
    }
}
