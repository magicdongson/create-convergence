package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.brigadier.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.client.Screenshot;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.registries.BuiltInRegistries;

/** Brief 6, part 9: no particle asks for a picture that is not there, and every blast and muzzle flash is seen on the screen. SOFT=1 in front: on Mesa, which Linux uses for AMD cards too. */
final class B6Boom {
    static void main() throws Exception {
        create(); close();
        log("GL " + client(() -> org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_VENDOR) + " | " + org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER) + " | " + org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_VERSION)));
        srv(p -> p.setInvulnerable(true)); Looks.cmd("time set 6000"); Looks.cmd("weather clear"); Looks.cmd("gamerule doDaylightCycle false"); Looks.cmd("gamerule doMobSpawning false");
        run(() -> { mc.options.hideGui = true; mc.options.bobView().set(false); });
        srv(p -> p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), 0, 0)); sleep(3000);
        sprites(); blasts(); real();
    }

    /** All the pictures that particles can take, of every mod. */
    static void sprites() throws Exception {
        var f = ParticleEngine.class.getDeclaredField("spriteSets"); f.setAccessible(true); var bad = new TreeMap<String, Integer>(); int[] n = {0};
        run(() -> { try { for (var e : ((java.util.Map<?, ?>) f.get(mc.particleEngine)).entrySet()) for (var g : e.getValue().getClass().getDeclaredFields()) { g.setAccessible(true); if (g.get(e.getValue()) instanceof List<?> l) for (Object o : l) { n[0]++; if (((TextureAtlasSprite) o).contents().name().getPath().equals("missingno")) bad.merge(e.getKey().toString(), 1, Integer::sum); } } } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        bad.remove("subtle_effects:compost"); bad.remove("immersiveengineering:fluid_splash"); // these name no picture: they take it from the block or the fluid
        log("SPRITES " + n[0]); check("no particle has a missing picture: " + bad, n[0] > 500 && bad.isEmpty());
    }

    static NativeImage look() { return client(() -> Screenshot.takeScreenshot(mc.getMainRenderTarget())); }
    static int[] differ(NativeImage a, NativeImage b) { // pixels that changed, and the purple ones of a missing picture among them
        int n = 0, purple = 0; for (int y = a.getHeight() / 5; y < a.getHeight() * 4 / 5; y++) for (int x = a.getWidth() / 4; x < a.getWidth() * 3 / 4; x++) { int p = a.getPixelRGBA(x, y), q = b.getPixelRGBA(x, y);
            if (Math.abs((p & 255) - (q & 255)) + Math.abs((p >> 8 & 255) - (q >> 8 & 255)) + Math.abs((p >> 16 & 255) - (q >> 16 & 255)) > 40) { n++; if ((q & 255) > 200 && (q >> 8 & 255) < 40 && (q >> 16 & 255) > 200) purple++; } }
        return new int[]{n, purple};
    }

    static void blasts() {
        var ids = new ArrayList<String>(); for (var id : BuiltInRegistries.PARTICLE_TYPE.keySet()) if (id.getPath().matches(".*(explo|blast|boom|flash|nuke|bomb|shockwave|geyser|black_hole|citrine).*") && !id.getPath().contains("emitter")) ids.add(id.toString());
        ids.sort(null); var unseen = new TreeSet<String>(); var not = new TreeSet<String>(); var purple = new TreeSet<String>(); int seen = 0;
        for (String id : ids) {
            Particle[] made = {null}; String[] why = {""};
            NativeImage before = look();
            run(() -> { for (String o : new String[]{"", "{r:-1.0f,g:-1.0f,b:-1.0f,scale:1.0f}", "{r:1.0f,g:0.5f,b:0.2f,scale:1.0f}", "{scale:2.0f}", "{color:[1.0,0.4,0.2],scale:2.0}", "{color:[1.0,0.4,0.2,1.0]}"}) try {
                var opt = ParticleArgument.readParticle(new StringReader(id + o), mc.level.registryAccess()); var at = mc.gameRenderer.getMainCamera().getPosition().add(0, 0, 4);
                made[0] = mc.particleEngine.createParticle(opt, at.x, at.y, at.z, 0, 0, 0); if (made[0] != null) { made[0].setLifetime(400); break; } } catch (Exception e) { why[0] = e.toString(); } });
            if (made[0] == null) { not.add(id + " " + why[0].replaceAll(".*: ", "")); before.close(); continue; }
            int[] best = {0, 0}; for (int i = 0; i < 4; i++) { sleep(250); NativeImage after = look(); int[] d = differ(before, after); after.close(); if (d[0] > best[0]) best = d; if (i == 0) shot("b6_boom_" + id.replace(':', '_')); }
            run(() -> mc.particleEngine.setLevel(mc.level)); sleep(300); before.close();
            log("BLAST " + id + " " + made[0].getClass().getSimpleName() + " " + made[0].getRenderType() + " " + best[0] + " pixels, purple " + best[1]);
            if (best[0] < 150) unseen.add(id); else seen++; if (best[1] > 50) purple.add(id);
        }
        log("NOT MADE " + not); check("every blast is seen, " + seen + " of them; not: " + unseen, seen > 5 && unseen.isEmpty()); check("none is purple: " + purple, purple.isEmpty());
    }

    /** Real ones: TNT power and a big one, beside the player. */
    static void real() {
        for (float r : new float[]{2, 4, 8}) {
            NativeImage before = look(); srv(p -> p.serverLevel().explode(null, p.getX(), p.getY() + 1.5, p.getZ() + 9, r, net.minecraft.world.level.Level.ExplosionInteraction.NONE)); int most = 0;
            for (int i = 0; i < 5; i++) { sleep(90); NativeImage after = look(); most = Math.max(most, differ(before, after)[0]); after.close(); if (i == 1) shot("b6_boom_real_" + (int) r); }
            before.close(); check("a blast of power " + r + " is seen: " + most + " pixels", most > 400); sleep(2500);
        }
    }
}
