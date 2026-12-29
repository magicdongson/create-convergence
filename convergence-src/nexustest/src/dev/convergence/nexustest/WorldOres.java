package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/**
 * The colour of glowing ores in full darkness, with and without a shader pack: each ore's light against the colour of its own texture.
 * Pictures: ores_dark_<shaders|plain>_<1, 2...>.png, 8 x 4 ores each; the same with a torch as ores_torch_*.
 */
final class WorldOres {
    private static final int W = 8, H = 4;
    /** Shown first, so that the first picture has the ores everybody knows. */
    private static final List<String> FIRST = List.of("coal_ore", "iron_ore", "copper_ore", "gold_ore", "redstone_ore", "lapis_ore", "emerald_ore", "diamond_ore",
        "deepslate_coal_ore", "deepslate_iron_ore", "deepslate_copper_ore", "deepslate_gold_ore", "deepslate_redstone_ore", "deepslate_lapis_ore", "deepslate_emerald_ore", "deepslate_diamond_ore");
    private static BlockPos o;

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        new File(mc.gameDirectory, "screenshots").mkdirs();
        List<String> all = new ArrayList<>();
        try (var in = new InputStreamReader(dev.convergence.packpolish.PackPolish.class.getResourceAsStream("/assets/packpolish/ore_glow.json"))) {
            JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("blocks").forEach(e -> all.add(e.getAsString()));
        }
        all.removeIf(id -> !BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(id)));
        List<String> known = FIRST.stream().map(s -> "minecraft:" + s).toList();
        all.removeAll(known); all.addAll(0, known);
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent(); p.serverLevel().setDayTime(18000);
            o = p.blockPosition().above(20);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, -5, -4), o.offset(9, 9, 9))) p.serverLevel().setBlock(b, Blocks.DEEPSLATE.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-7, -3, -2), o.offset(7, 7, 7))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
        });
        look(all);
        if (client(() -> IrisApi.getInstance().isShaderPackInUse())) { // and once more without
            run(() -> { IrisApi.getInstance().getConfig().setShadersEnabledAndApply(false); mc.levelRenderer.allChanged(); });
            sleep(4000);
            look(all);
        }
    }

    private static net.minecraft.world.level.block.Block block(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)); }

    private static void look(List<String> all) throws Exception {
        boolean shaders = client(() -> IrisApi.getInstance().isShaderPackInUse());
        String how = shaders ? "shaders" : "plain";
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); mc.options.fov().set(70); });
        log(all.size() + " ores, " + how);
        List<String> wrong = new ArrayList<>(), bright = new ArrayList<>(), unseen = new ArrayList<>(); int seen = 0;
        for (int page = 0; page * W * H < all.size(); page++) {
            List<String> some = all.subList(page * W * H, Math.min(all.size(), (page + 1) * W * H));
            // every second place, so that the light of one does not fall into the next
            srv(p -> {
                for (int i = 0; i < W * H; i++) p.serverLevel().setBlock(at(i), i < some.size() ? block(some.get(i)).defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState(), 2);
                p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY() - 3, o.getZ() + .5, 0, 0);
                p.serverLevel().setBlock(o.offset(0, -3, 3), Blocks.AIR.defaultBlockState(), 3);
            });
            sleep(shaders ? 14000 : 4000); // the eye of the shader needs time to get used to the dark
            NativeImage dark = take("ores_dark_" + how + "_" + (page + 1));
            for (int i = 0; i < some.size(); i++) {
                double[] want = texture(some.get(i)), rock = new double[3], got = light(dark, i, rock);
                if (want == null) { log("no mask for " + some.get(i)); continue; }
                double peak = Math.max(got[0], Math.max(got[1], got[2]));
                String s = "%-45s texture %s seen %s rock %s".formatted(some.get(i), hex(want), hex(got), hex(rock));
                double off = off(want, got);
                log(s + " strength %.4f, colour off by %.2f".formatted(lum(got), off));
                seen++;
                if (lum(got) < lum(rock) * 1.15 + .0004) unseen.add(some.get(i)); else if (off > .32 && lum(got) > .003 /* darker has no colour to judge */) wrong.add(some.get(i));
                if (peak > .2) bright.add(some.get(i));
            }
            dark.close();
            srv(p -> p.serverLevel().setBlock(o.offset(0, -3, 3), Blocks.TORCH.defaultBlockState(), 3));
            sleep(shaders ? 6000 : 1500);
            take("ores_torch_" + how + "_" + (page + 1)).close();
        }
        log("not brighter than the rock: " + unseen);
        check("ores were looked at: " + seen, seen > 15);
        check("every ore that glows has its own colour, wrong: " + wrong, wrong.isEmpty());
        check("none is a lamp: " + bright, bright.isEmpty());
        run(() -> mc.options.hideGui = false);
    }

    private static BlockPos at(int i) { return o.offset(7 - 2 * (i % W), 3 - 2 * (i / W), 8); }

    private static NativeImage take(String name) throws Exception {
        NativeImage i = client(() -> Screenshot.takeScreenshot(mc.getMainRenderTarget()));
        i.writeToFile(new File(mc.gameDirectory, "screenshots/" + name + ".png"));
        return i;
    }

    /** Mean of the ore's pixels in its texture, linear light. */
    private static double[] texture(String id) {
        return client(() -> {
            var sprite = mc.getBlockRenderer().getBlockModel(block(id).defaultBlockState()).getParticleIcon(net.neoforged.neoforge.client.model.data.ModelData.EMPTY).contents().name();
            var files = mc.getResourceManager();
            var pic = files.getResource(sprite.withPath("textures/" + sprite.getPath() + ".png")); var mask = files.getResource(sprite.withPath("textures/" + sprite.getPath() + "_s.png"));
            if (pic.isEmpty() || mask.isEmpty()) return null;
            try (var a = pic.get().open(); var b = mask.get().open(); NativeImage p = NativeImage.read(a); NativeImage m = NativeImage.read(b)) {
                double[] c = new double[3]; int n = 0;
                for (int y = 0; y < p.getHeight(); y++) for (int x = 0; x < p.getWidth(); x++)
                    if ((m.getPixelRGBA(x * m.getWidth() / p.getWidth(), y * m.getHeight() / p.getHeight()) >>> 24) != 0) { add(c, p.getPixelRGBA(x, y)); n++; }
                for (int k = 0; k < 3; k++) c[k] /= Math.max(1, n);
                return c;
            } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        });
    }

    /** The light of the brightest eighth of the block's face; into rock the darkest quarter. */
    private static double[] light(NativeImage s, int i, double[] rock) {
        double far = 7.5, scale = s.getHeight() / 2.0 / Math.tan(Math.toRadians(35)) / far;
        double eye = server(p -> p.getEyeY());
        BlockPos b = at(i);
        double x0 = s.getWidth() / 2.0 - (b.getX() + .5 - o.getX() - .5) * scale, y0 = s.getHeight() / 2.0 - (b.getY() + .5 - eye) * scale, half = scale * .46;
        List<double[]> px = new ArrayList<>();
        for (int y = (int) (y0 - half); y <= y0 + half; y++) for (int x = (int) (x0 - half); x <= x0 + half; x++)
            if (x >= 0 && y >= 0 && x < s.getWidth() && y < s.getHeight()) { double[] c = new double[3]; add(c, s.getPixelRGBA(x, y)); px.add(c); }
        px.sort(java.util.Comparator.comparingDouble(WorldOres::lum));
        double[] out = new double[3];
        for (int k = 0; k < 3; k++) {
            int n = px.size();
            for (int j = n - n / 8; j < n; j++) out[k] += px.get(j)[k] / (n / 8);
            for (int j = 0; j < n / 4; j++) rock[k] += px.get(j)[k] / (n / 4);
        }
        return out;
    }

    private static void add(double[] c, int abgr) { for (int k = 0; k < 3; k++) { double v = (abgr >> (8 * k) & 255) / 255.0; c[k] += v <= .04045 ? v / 12.92 : Math.pow((v + .055) / 1.055, 2.4); } }
    private static double lum(double[] c) { return .2126 * c[0] + .7152 * c[1] + .0722 * c[2]; }
    /** Difference of the shares of red, green and blue: 0 the same colour, 2 the opposite. */
    private static double off(double[] a, double[] b) { double sa = a[0] + a[1] + a[2], sb = Math.max(1e-9, b[0] + b[1] + b[2]), d = 0; for (int k = 0; k < 3; k++) d += Math.abs(a[k] / sa - b[k] / sb); return d; }
    private static String hex(double[] c) { StringBuilder s = new StringBuilder("#"); for (double v : c) s.append("%02x".formatted((int) Math.round(255 * (v <= .0031308 ? 12.92 * v : 1.055 * Math.pow(v, 1 / 2.4) - .055)))); return s.toString(); }
}
