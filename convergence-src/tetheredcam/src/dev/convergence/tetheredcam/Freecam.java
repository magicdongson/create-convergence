package dev.convergence.tetheredcam;

import dev.convergence.tetheredcam.mixin.KeyMappingAccess;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Where the camera is. The camera entity stays the player: only the place and direction it draws from change (CameraMixin),
 *  so the HUD, status effects, packets and other mods go on as if nothing happened. */
public final class Freecam {
    static final double SLOWEST = 1, FASTEST = 60;
    /** A body that moves further than this between two pictures was teleported. */
    private static final double TELEPORTED = 16;

    private static final Minecraft mc = Minecraft.getInstance();
    private static LocalPlayer body;
    private static Level level;
    private static Vec3 pos = Vec3.ZERO, velocity = Vec3.ZERO, anchor = Vec3.ZERO;
    private static float yaw, pitch;
    private static double speed;
    private static long lastFrame;
    private static float health;
    private static boolean sneaking, sneakKey, sprintKey;
    private static final boolean SHOULDER = net.neoforged.fml.ModList.get().isLoaded("shouldersurfing");
    /** The view was over the shoulder before the flight. */
    private static boolean shoulder;
    /** Keys that flew the camera and are still down: they must not move the body before they are let go. */
    private static final Set<KeyMapping> held = new HashSet<>();

    private Freecam() {}

    public static boolean active() { return body != null; }
    public static boolean active(Entity e) { return e != null && e == body; }
    public static Vec3 position() { return pos; }
    public static float yaw() { return yaw; }
    public static float pitch() { return pitch; }

    static void tick() {
        while (TetheredCam.TOGGLE.consumeClick()) {
            if (active()) stop(true); else start();
        }
        held.removeIf(k -> !down(k));
        if (!active()) return;
        if (mc.player != body || mc.level != level || !body.isAlive()) { stop(false); return; }
        if (TetheredCam.EXIT_ON_DAMAGE.get() && body.getHealth() < health - 0.001F) { stop(true); return; }
        health = body.getHealth();
        // these would act on the body, or change the view it comes back to
        for (KeyMapping k : List.of(mc.options.keyTogglePerspective, mc.options.keyAttack, mc.options.keyPickItem)) while (k.consumeClick()) { }
    }

    public static void start() {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || !p.isAlive() || active()) return;
        var camera = mc.gameRenderer.getMainCamera();
        sneaking = p.input != null && p.input.shiftKeyDown;
        sneakKey = down(mc.options.keyShift);
        sprintKey = down(mc.options.keySprint);
        health = p.getHealth();
        speed = TetheredCam.SPEED.get();
        velocity = Vec3.ZERO;
        anchor = Anchor.of(p, 1);
        pos = tether(camera.isInitialized() ? camera.getPosition() : anchor);
        yaw = camera.getYRot();
        pitch = Mth.clamp(camera.getXRot(), -90, 90);
        lastFrame = Util.getNanos();
        shoulder = SHOULDER && Shoulder.pause();
        level = mc.level;
        body = p;
        say(Component.translatable("tetheredcam.on"));
    }

    public static void stop(boolean tell) {
        if (!active()) return;
        body = null;
        level = null;
        if (shoulder) { shoulder = false; Shoulder.resume(); }
        var o = mc.options;
        // a toggled sneak or sprint is again what it was before the flight
        if (o.toggleCrouch().get()) ((KeyMappingAccess) o.keyShift).tetheredcam$set(sneakKey);
        if (o.toggleSprint().get()) ((KeyMappingAccess) o.keySprint).tetheredcam$set(sprintKey);
        for (KeyMapping k : List.of(o.keyUp, o.keyDown, o.keyLeft, o.keyRight, o.keyJump, o.keyAttack)) if (down(k)) held.add(k);
        if (!o.toggleCrouch().get() && !sneaking && down(o.keyShift)) held.add(o.keyShift);
        if (tell) say(Component.translatable("tetheredcam.off"));
    }

    private static void say(Component text) { if (mc.player != null) mc.player.displayClientMessage(text, true); }

    // ---- keys ----
    private static boolean down(KeyMapping k) { return ((KeyMappingAccess) k).tetheredcam$down(); }

    /** True for keys that everyone else, vanilla or mod, must see as not pressed. The use key stays: a drawn bow or a meal goes on. */
    public static boolean hides(KeyMapping k) {
        if (!active()) return !held.isEmpty() && held.contains(k);
        var o = mc.options;
        return k == o.keyUp || k == o.keyDown || k == o.keyLeft || k == o.keyRight || k == o.keyJump || k == o.keyShift || k == o.keySprint || k == o.keyAttack;
    }

    /** The body keeps sneaking if it did, so it does not slip off a ladder or an edge. */
    static void input(Input in) {
        if (!active()) return;
        in.leftImpulse = in.forwardImpulse = 0;
        in.up = in.down = in.left = in.right = in.jumping = false;
        in.shiftKeyDown = sneaking;
    }

    static void scroll(double amount) {
        speed = Mth.clamp(speed * Math.pow(1.15, amount), SLOWEST, FASTEST);
        say(Component.translatable("tetheredcam.speed", speed < 10 ? String.format(java.util.Locale.ROOT, "%.1f", speed) : Math.round(speed)));
    }

    /** The mouse, in the units of Entity.turn. */
    public static void turn(double x, double y) {
        yaw += (float) x * 0.15F;
        pitch = Mth.clamp(pitch + (float) y * 0.15F, -90, 90);
    }

    // ---- flight ----
    /** Once for each picture, so the flight is as smooth as the frame rate. */
    public static void frame(float partialTick) {
        long now = Util.getNanos();
        double dt = Math.min((now - lastFrame) / 1e9, 0.1);
        lastFrame = now;
        Vec3 at = Anchor.of(body, partialTick);
        if (at.distanceToSqr(anchor) > TELEPORTED * TELEPORTED) { anchor = at; stop(true); return; }
        anchor = at;

        Vec3 wish = mc.screen == null ? wish() : Vec3.ZERO;
        velocity = velocity.lerp(wish, 1 - Math.exp(-14 * dt));
        if (wish == Vec3.ZERO && velocity.lengthSqr() < 1e-4) velocity = Vec3.ZERO;
        Vec3 step = velocity.scale(dt);
        if (!TetheredCam.THROUGH_BLOCKS.get() && step != Vec3.ZERO) {
            step = Entity.collideBoundingBox(null, step, AABB.ofSize(pos, 0.3, 0.3, 0.3), level, List.of());
        }
        Vec3 want = pos.add(step);
        pos = tether(want);
        if (pos != want) { // at the end of the tether: slide along it instead of pushing against it
            Vec3 out = want.subtract(centre()).normalize();
            double push = velocity.dot(out);
            if (push > 0) velocity = velocity.subtract(out.scale(push));
        }
    }

    private static Vec3 wish() {
        var o = mc.options;
        double forward = axis(o.keyUp, o.keyDown), left = axis(o.keyLeft, o.keyRight), up = axis(o.keyJump, o.keyShift);
        if (forward == 0 && left == 0 && up == 0) return Vec3.ZERO;
        double r = Math.toRadians(yaw), sin = Math.sin(r), cos = Math.cos(r);
        return new Vec3(left * cos - forward * sin, up, forward * cos + left * sin).normalize().scale(speed * (down(o.keySprint) ? 2.5 : 1));
    }

    private static double axis(KeyMapping plus, KeyMapping minus) { return (down(plus) ? 1 : 0) - (down(minus) ? 1 : 0); }

    /** Halfway between the eyes and the feet. */
    private static Vec3 centre() { return anchor.subtract(0, half(), 0); }
    private static double half() { LocalPlayer p = body != null ? body : mc.player; return p.getEyeHeight() / 2; }

    /** The same place, or the nearest one within reach. Measured so that neither eyes nor feet are further away than the limit. */
    private static Vec3 tether(Vec3 to) {
        double reach = Math.min(TetheredCam.MAX_DISTANCE.get(), TetheredCam.LIMIT) - half();
        Vec3 c = centre(), d = to.subtract(c);
        return d.lengthSqr() <= reach * reach ? to : c.add(d.normalize().scale(reach));
    }
}
