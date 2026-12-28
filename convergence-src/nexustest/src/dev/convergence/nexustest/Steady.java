package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.Util;

/** A game that hangs in the window's message queue for 150 s on a real server, as it did in the background. With server.py, --user Guest, --part steady. */
final class Steady {
    static void main() throws Exception {
        Lan.hear("hosting");
        Lan.connect("joined the server");
        run(() -> mc.options.framerateLimit().set(120));
        sleep(1500);
        boolean front = client(mc::isWindowActive);
        int fps = client(() -> { try { var m = net.minecraft.client.Minecraft.class.getDeclaredMethod("getFramerateLimit"); m.setAccessible(true); return (int) m.invoke(mc); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        log("window in front: " + front + ", frame limit " + fps + ", frames " + client(mc::getFps));
        if (!front) check("fewer frames in the background", fps == 30);
        var polling = RenderSystem.class.getDeclaredField("pollingEvents"); polling.setAccessible(true);
        var since = RenderSystem.class.getDeclaredField("pollEventsWaitStart"); since.setAccessible(true);
        long t = System.currentTimeMillis();
        mc.execute(() -> {
            try {
                ((AtomicLong) since.get(null)).set(Util.getMillis());
                ((AtomicBoolean) polling.get(null)).set(true);
                Thread.sleep(150000);
                ((AtomicBoolean) polling.get(null)).set(false);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        sleep(152000);
        boolean in = client(() -> mc.player != null && mc.getConnection() != null && mc.getConnection().getConnection().isConnected());
        log("stood still for " + (System.currentTimeMillis() - t) / 1000 + " s, connected: " + in + ", screen " + client(() -> mc.screen == null ? "none" : mc.screen.getTitle().getString()));
        check("still on the server after 150 s", in);
        sleep(20000);
        check("and 20 s later", client(() -> mc.player != null && mc.getConnection() != null && mc.getConnection().getConnection().isConnected()));
        Lan.say("left");
    }
}
