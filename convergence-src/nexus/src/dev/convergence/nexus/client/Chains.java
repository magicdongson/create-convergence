package dev.convergence.nexus.client;

import dev.convergence.nexus.Nexus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * The crossed chains and the padlock over a slot that is not bought yet, and how they shake, break and fall when it is. Only a picture: the slot can be used from the
 * moment it opens. The fall starts when a slot that was just seen locked on this very screen is open, so opening a screen shows nothing.
 */
public final class Chains {
    private static final long SHAKE = 320, LIFE = 2600, FRESH = 1000;
    private static final RandomSource RANDOM = RandomSource.create();
    /** Piece, the point it turns around, and which way it is thrown. */
    private record Piece(String sprite, float cx, float cy, float vx, float vy, float spin) {}
    private record Fall(float x, float y, long start, List<Piece> pieces) {}
    private static final class Of { final Map<Object, Long> locked = new HashMap<>(); final List<Fall> falls = new ArrayList<>(); }
    private static final Map<Screen, Of> SCREENS = new WeakHashMap<>();

    private Chains() {}

    private static Of of() { return SCREENS.computeIfAbsent(Minecraft.getInstance().screen, s -> new Of()); }

    /** The chains over a slot whose 16x16 inside starts here. */
    public static void draw(GuiGraphics g, int x, int y, float alpha) {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, alpha);
        g.blitSprite(Nexus.rl("lock/slot"), x, y, 16, 16);
        g.setColor(1f, 1f, 1f, 1f);
    }

    /** Tells every frame whether the thing with this key is locked, and where it lies. */
    public static void track(Object key, boolean locked, int x, int y) {
        Of o = of();
        if (locked) { o.locked.put(key, Util.getMillis()); return; }
        Long seen = o.locked.remove(key);
        if (seen == null || Util.getMillis() - seen > FRESH) return;
        fall(x, y);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CHAIN_BREAK, 1.1F, 0.8F));
    }

    public static void fall(int x, int y) {
        List<Piece> l = new ArrayList<>();
        l.add(new Piece("tl", 4, 4, -55 - RANDOM.nextInt(40), -95 - RANDOM.nextInt(50), -260 - RANDOM.nextInt(200)));
        l.add(new Piece("tr", 12, 4, 55 + RANDOM.nextInt(40), -95 - RANDOM.nextInt(50), 260 + RANDOM.nextInt(200)));
        l.add(new Piece("bl", 4, 12, -35 - RANDOM.nextInt(35), -30 - RANDOM.nextInt(40), -160 - RANDOM.nextInt(200)));
        l.add(new Piece("br", 12, 12, 35 + RANDOM.nextInt(35), -30 - RANDOM.nextInt(40), 160 + RANDOM.nextInt(200)));
        l.add(new Piece("shackle", 8, 5, 12 - RANDOM.nextInt(25), -150 - RANDOM.nextInt(40), 300 - RANDOM.nextInt(600)));
        l.add(new Piece("body", 8, 10, 10 - RANDOM.nextInt(21), -60 - RANDOM.nextInt(30), 90 - RANDOM.nextInt(180)));
        of().falls.add(new Fall(x, y, Util.getMillis(), l));
    }

    /** What is falling right now, over everything else on the screen. */
    public static void drawFalls(GuiGraphics g) {
        Of o = SCREENS.get(Minecraft.getInstance().screen);
        if (o == null || o.falls.isEmpty()) return;
        long now = Util.getMillis();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        for (Iterator<Fall> i = o.falls.iterator(); i.hasNext(); ) {
            Fall f = i.next();
            long age = now - f.start;
            if (age > LIFE) { i.remove(); continue; }
            float shake = Math.min(1f, age / (float) SHAKE), t = Math.max(0, age - SHAKE) / 1000f;
            // the chain is pulled harder and harder until it gives way
            float wiggle = t > 0 ? 0 : Mth.sin(age * 0.075f) * 9f * shake;
            for (Piece p : f.pieces) {
                g.pose().pushPose();
                g.pose().translate(f.x + p.cx + p.vx * t, f.y + p.cy + p.vy * t + 330 * t * t, 420);
                if (t > 0) g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(p.spin * t));
                else {
                    g.pose().translate(8 - p.cx, 8 - p.cy, 0);
                    g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(p.sprite.equals("body") || p.sprite.equals("shackle") ? -wiggle * 1.4f : wiggle));
                    g.pose().translate(p.cx - 8, p.cy - 8, 0);
                }
                g.blitSprite(Nexus.rl("lock/" + p.sprite), Math.round(-p.cx), Math.round(-p.cy), 16, 16);
                g.pose().popPose();
            }
        }
    }

    /** For tests. */
    public static int falling() { Of o = SCREENS.get(Minecraft.getInstance().screen); return o == null ? 0 : o.falls.size(); }
}
