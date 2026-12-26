package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.tetheredcam.Freecam;
import dev.convergence.tetheredcam.TetheredCam;
import dev.diorama.waypoint.Waypoint;
import dev.diorama.waypoint.WaypointStore;
import it.hurts.sskirillss.yagm.block.entity.GraveStoneBlockEntity;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The freecam (tetheredcam), and Diorama's death markers that move to the gravestone (worldrules). */
final class Flight {
    static void hold(KeyMapping k, boolean down) { run(() -> KeyMapping.set(k.getKey(), down)); }
    static void toggle() { run(() -> KeyMapping.click(TetheredCam.TOGGLE.getKey())); sleep(200); }
    static Vec3 camera() { return client(() -> mc.gameRenderer.getMainCamera().getPosition()); }
    static void cmd(String c) { srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), c)); sleep(300); }
    static double[] reach() {
        return client(() -> { Vec3 c = mc.gameRenderer.getMainCamera().getPosition(); return new double[]{c.distanceTo(mc.player.getEyePosition()), c.distanceTo(mc.player.position())}; });
    }
    static double furthest;
    static void fly(int ms) {
        for (long end = System.currentTimeMillis() + ms; System.currentTimeMillis() < end; sleep(15)) for (double d : reach()) furthest = Math.max(furthest, d);
    }

    static void main() {
        if (System.getProperty("nexustest.part", "").equals("server")) { dedicated(); return; }
        create();
        close();
        srv(p -> p.setInvulnerable(true));
        if (!System.getProperty("nexustest.part", "").equals("graves")) flight();
        if (!System.getProperty("nexustest.part", "").equals("flight")) graves();
    }

    static void flight() {
        var o = mc.options;
        cmd("fill ~6 ~ ~-4 ~14 ~8 ~4 stone");
        cmd("fill ~8 ~1 ~-2 ~12 ~5 ~2 air");
        cmd("setblock ~10 ~1 ~ glowstone");
        run(() -> { mc.player.setYRot(-90); mc.player.setXRot(0); });
        sleep(400);
        shot("01_before");
        Vec3 stood = client(() -> mc.player.position());
        Vec3 eye = camera();
        toggle();
        check("the key starts it", client(Freecam::active));
        check("it starts where the view was", camera().distanceTo(eye) < 0.05);
        run(() -> mc.player.turn(400, 200));
        check("the mouse turns the camera only", client(() -> Math.abs(mc.player.getYRot() + 90) < 0.01 && mc.player.getXRot() == 0 && Math.abs(Freecam.yaw() + 30) < 0.1 && Math.abs(Freecam.pitch() - 30) < 0.1));
        run(() -> mc.player.turn(-400, -200));
        hold(o.keyDown, true); sleep(500); hold(o.keyDown, false); sleep(500);
        shot("02_body_from_behind");
        hold(o.keyUp, true);
        check("nobody else sees the key", client(() -> !o.keyUp.isDown()));
        until(() -> mc.gameRenderer.getMainCamera().getPosition().x > stood.x + 7.2, 5000);
        hold(o.keyUp, false); sleep(400);
        shot("03_inside_the_stone");
        hold(o.keyUp, true); until(() -> mc.gameRenderer.getMainCamera().getPosition().x > stood.x + 8.2, 5000); hold(o.keyUp, false); sleep(400);
        shot("04_in_the_room");

        check("the wheel is taken while flying", client(() -> net.neoforged.neoforge.client.ClientHooks.onMouseScroll(mc.mouseHandler, 0, 20)));
        hold(o.keyUp, true); hold(o.keySprint, true);
        double[] looks = {0, 45, 90, 135, 180, 225, 270, 315};
        for (double y : looks) for (int x : new int[]{-90, 0, 90}) {
            run(() -> { Freecam.turn(Math.random() * 40, 0); mc.player.turn((y - Freecam.yaw()) / 0.15, (x - Freecam.pitch()) / 0.15); });
            KeyMapping v = x < 0 ? o.keyJump : x > 0 ? o.keyShift : null;
            if (v != null) hold(v, true);
            fly(500);
            if (v != null) hold(v, false);
        }
        check("never further than 32 blocks: " + furthest, furthest <= 32.0001 && furthest > 30.5);
        check("the body stood still", client(() -> mc.player.position()).distanceTo(stood) < 0.01 && server(p -> p.position()).distanceTo(stood) < 0.01);
        run(() -> mc.player.turn((90 - Freecam.yaw()) / 0.15, (30 - Freecam.pitch()) / 0.15));
        hold(o.keyJump, true); fly(1500); hold(o.keyJump, false);
        hold(o.keyUp, false); hold(o.keySprint, false); sleep(600);
        run(() -> { Vec3 d = mc.player.getEyePosition().subtract(Freecam.position()); double f = Math.sqrt(d.x * d.x + d.z * d.z);
            mc.player.turn((Math.toDegrees(Math.atan2(-d.x, d.z)) - Freecam.yaw()) / 0.15, (-Math.toDegrees(Math.atan2(d.y, f)) - Freecam.pitch()) / 0.15); });
        sleep(400);
        shot("05_from_the_end_of_the_tether");

        hold(o.keyUp, true); toggle();
        check("the key ends it", !client(Freecam::active));
        sleep(700);
        check("a key still held does not walk the body", client(() -> mc.player.position()).distanceTo(stood) < 0.01);
        check("the view is back", camera().distanceTo(eye) < 0.05);
        shot("06_after");
        hold(o.keyUp, false); sleep(150); hold(o.keyUp, true); sleep(500); hold(o.keyUp, false); sleep(300);
        check("pressed again, it walks", client(() -> mc.player.position()).distanceTo(stood) > 0.3);

        run(() -> o.toggleCrouch().set(true));
        hold(o.keyShift, true); hold(o.keyShift, false); sleep(300);
        check("toggled sneak is on", client(() -> mc.player.isShiftKeyDown()));
        toggle();
        hold(o.keyShift, true); sleep(300); hold(o.keyShift, false);
        check("the body keeps sneaking", client(() -> mc.player.isShiftKeyDown()));
        double low = camera().y; sleep(600);
        check("sneak is held, not toggled, to go down", Math.abs(camera().y - low) < 1);
        toggle(); sleep(200);
        check("sneak is still on after it", client(() -> mc.player.isShiftKeyDown()));
        hold(o.keyShift, true); hold(o.keyShift, false);
        run(() -> o.toggleCrouch().set(false));

        cmd("tp @s " + stood.x + " " + stood.y + " " + stood.z + " -90 0");
        run(() -> set("THROUGH_BLOCKS", false));
        toggle(); hold(o.keyUp, true); sleep(2000); hold(o.keyUp, false);
        double wall = camera().x - stood.x;
        check("walls stop it if they should: " + wall, wall > 4.5 && wall < 6);
        toggle();
        run(() -> set("THROUGH_BLOCKS", true));

        toggle(); cmd("tp @s ~200 ~ ~"); sleep(500);
        check("a teleport ends it", !client(Freecam::active));
        toggle();
        cmd("tp @s ~6 ~ ~"); sleep(300);
        check("a short push does not", client(Freecam::active));
        srv(p -> { p.setInvulnerable(false); p.hurt(p.damageSources().generic(), 2); }); sleep(500);
        check("damage ends it", !client(Freecam::active));
    }

    @SuppressWarnings("unchecked")
    static void set(String name, boolean v) {
        try { var f = TetheredCam.class.getDeclaredField(name); f.setAccessible(true); ((net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<Boolean>) f.get(null)).set(v); }
        catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }

    // ---- gravestones ----
    static final Set<BlockPos> seen = new HashSet<>();

    static BlockPos stone(BlockPos around) {
        return server(p -> {
            for (BlockPos b : BlockPos.betweenClosed(around.offset(-40, -40, -40), around.offset(40, 40, 40)))
                if (p.level().isInWorldBounds(b) && p.level().getBlockEntity(b) instanceof GraveStoneBlockEntity && !seen.contains(b)) return b.immutable();
            return null;
        });
    }
    static List<Waypoint> deaths() { return client(() -> List.copyOf(WaypointStore.get().all().stream().filter(w -> w.kind == Waypoint.Kind.DEATH && !w.deleted).toList())); }

    static String falling() {
        return server(p -> {
            var b = new StringBuilder();
            for (var e : p.serverLevel().getAllEntities()) if (e instanceof it.hurts.sskirillss.yagm.entity.FallingGraveEntity)
                b.append(e.position()).append(" ticks ").append(e.tickCount).append(" motion ").append(e.getDeltaMovement()).append(" ticking ").append(p.serverLevel().isPositionEntityTicking(e.blockPosition())).append("; ");
            return b + "server tick " + p.server.getTickCount() + ", player " + p.position() + " alive " + p.isAlive();
        });
    }

    static void die(String what) {
        srv(p -> { p.setInvulnerable(false); p.getInventory().add(new ItemStack(Items.DIAMOND, 3)); });
        BlockPos at = server(Player::blockPosition);
        srv(p -> p.hurt(p.damageSources().genericKill(), Float.MAX_VALUE));
        check(what + ": dead", until(() -> !mc.player.isAlive(), 5000));
        BlockPos[] g = {null};
        for (int i = 0; i < 60 && g[0] == null; i++) { sleep(250); g[0] = stone(at); if (g[0] == null && i % 8 == 7) log("  falling: " + falling()); }
        check(what + ": a gravestone stands at " + g[0] + ", died at " + at, g[0] != null);
        if (g[0] == null) { run(() -> mc.player.respawn()); until(() -> mc.player.isAlive() && mc.screen == null, 10000); return; }
        seen.add(g[0]);
        sleep(600);
        var d = deaths();
        var last = d.stream().max(java.util.Comparator.comparingLong(w -> w.created)).orElse(null);
        check(what + ": the newest marker is on it: " + (last == null ? "none" : last.x + " " + last.y + " " + last.z), last != null && new BlockPos(last.x, last.y, last.z).equals(g[0]));
        check(what + ": older markers stayed on theirs", d.stream().allMatch(w -> seen.contains(new BlockPos(w.x, w.y, w.z))));
        run(() -> mc.player.respawn());
        until(() -> mc.player.isAlive() && mc.screen == null, 10000);
        sleep(500);
    }

    static void graves() {
        die("on the ground");
        cmd("tp @s ~60 ~40 ~");
        die("high in the air");
        boolean falling = config("isFallingGraveEnabled");
        config("setFallingGraveEnabled", false);
        cmd("tp @s ~-70 ~ ~20");
        die("without the flight");
        config("setFallingGraveEnabled", falling);
        if (net.neoforged.fml.ModList.get().isLoaded("sable")) ship();
        lost();
        BlockPos g = seen.stream().findFirst().orElse(null);
        if (g != null) { cmd("tp @s " + (g.getX() + 6) + " " + g.getY() + " " + g.getZ() + " 90 5"); sleep(1500); shot("07_marker_and_stone"); }
    }

    /** The stone lands on an airship, whose blocks are stored millions of blocks away. */
    static void ship() {
        cmd("tp @s ~ ~ ~150");
        cmd("fill ~-14 ~ ~-14 ~14 ~1 ~14 oak_planks");
        cmd("tp @s ~ ~2 ~");
        cmd("sable assemble area ~-14 ~-2 ~-14 ~14 ~-1 ~14");
        sleep(3000);
        toggle();
        hold(mc.options.keyDown, true); hold(mc.options.keyJump, true);
        furthest = 0; fly(3500);
        hold(mc.options.keyDown, false); hold(mc.options.keyJump, false);
        check("on a ship the camera keeps to 32 blocks too: " + furthest, client(Freecam::active) && furthest > 15 && furthest <= 32.0001);
        shot("08_ship");
        toggle();
        BlockPos at = server(Player::blockPosition);
        long before = System.currentTimeMillis();
        srv(p -> { p.setInvulnerable(false); p.getInventory().add(new ItemStack(Items.DIAMOND, 3)); });
        srv(p -> p.hurt(p.damageSources().genericKill(), Float.MAX_VALUE));
        sleep(8000);
        var d = deaths().stream().filter(w -> w.created >= before - 1000).findFirst().orElse(null);
        BlockPos w = d == null ? null : new BlockPos(d.x, d.y, d.z);
        boolean stands = server(p -> p.level().getBlockEntity(w == null ? at : w) instanceof GraveStoneBlockEntity);
        check("on a ship: died at " + at + ", the marker is at " + w, w != null && !w.equals(at) && w.closerThan(at, 24));
        if (w != null) seen.add(w);
        log("the stone is " + (stands ? "in the world, not on the ship" : "on the ship"));
        run(() -> mc.player.respawn());
        until(() -> mc.player.isAlive() && mc.screen == null, 10000);
        cmd("tp @s " + (at.getX() + 0.5) + " " + (at.getY() + 1) + " " + (at.getZ() + 0.5));
        if (w != null) run(() -> { Vec3 v = Vec3.atCenterOf(w).subtract(mc.player.getEyePosition()); mc.player.setYRot((float) Math.toDegrees(Math.atan2(-v.x, v.z))); mc.player.setXRot(20); });
        sleep(1500);
        shot("09_ship_stone");
    }

    static void type(String command) { run(() -> mc.player.connection.sendCommand(command)); sleep(700); }
    /** The newest chat lines, the last one first. */
    @SuppressWarnings("unchecked")
    static List<String> chat(int n) {
        return client(() -> {
            try {
                var f = net.minecraft.client.gui.components.ChatComponent.class.getDeclaredField("allMessages"); f.setAccessible(true);
                return ((List<net.minecraft.client.GuiMessage>) f.get(mc.gui.getChat())).stream().limit(n).map(m -> m.content().getString()).toList();
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
    }

    /** /graves: every gravestone not emptied yet, on the map again although Diorama forgets all but three. */
    static void lost() {
        cmd("execute in minecraft:the_nether run forceload add 0 0 12 12");
        sleep(3000);
        cmd("execute in minecraft:the_nether run fill -8 98 -8 20 98 20 netherrack");
        cmd("execute in minecraft:the_nether run fill -8 99 -8 20 106 20 air");
        cmd("execute in minecraft:the_nether run tp @s 6 99 6");
        sleep(4000);
        die("in the Nether");
        run(() -> { for (var w : List.copyOf(WaypointStore.get().all())) if (w.kind == Waypoint.Kind.DEATH) WaypointStore.get().remove(w); });

        int all = seen.size();
        type("graves");
        var c = chat(all + 1);
        c.forEach(l -> log("  " + l));
        check("/graves counts all " + all, c.get(all).startsWith(all + " lost graves"));
        check("the Nether's is the last", c.get(0).contains("in the Nether"));
        check("no stone on a ship is given its storage place", c.stream().noneMatch(l -> l.matches("-?\\d{6,}.*")));
        shot("10_list");
        type("graves map");
        check("it says so: " + chat(1), chat(1).get(0).contains("Marked"));
        check("all are marked: " + deaths().size(), deaths().size() == all && deaths().stream().map(w -> new BlockPos(w.x, w.y, w.z)).toList().containsAll(seen));
        type("graves map");
        check("marking twice adds nothing", deaths().size() == all);
        BlockPos g = seen.stream().filter(b -> server(p -> p.serverLevel().getBlockEntity(b) instanceof GraveStoneBlockEntity)).findFirst().orElseThrow();
        cmd("tp @s " + (g.getX() + 1.5) + " " + g.getY() + " " + (g.getZ() + 0.5));
        sleep(1500);
        run(() -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(g), net.minecraft.core.Direction.EAST, g, false)));
        sleep(800);
        type("graves");
        check("an emptied grave is off the list: " + chat(all).get(all - 1), chat(all).get(all - 1).startsWith((all - 1) + " lost graves"));
        seen.remove(g);
    }

    /** On a dedicated server: once while watching, and once where the player leaves before the stone has landed. */
    static void dedicated() {
        Lan.hear("hosting");
        Lan.connect("joined the dedicated server");
        Lan.console("gamerule doImmediateRespawn true", "gamerule doMobSpawning false", "forceload add -32 -32 32 32", "tp Guest 0 -60 0");
        toggle();
        check("freecam on a server", client(Freecam::active));
        toggle();
        Lan.console("give Guest minecraft:diamond 3", "kill Guest");
        onStone("while watching", 6000);
        Lan.console("give Guest minecraft:diamond 3", "tp Guest 10 200 10", "kill Guest");
        Lan.disconnect();
        sleep(20000);
        Lan.connect("joined again");
        onStone("after leaving", 4000);
        type("graves map");
        check("/graves works for a player without rights: " + chat(1), chat(1).get(0).contains("Marked") && deaths().size() == 2);
        Lan.say("left");
    }
    static void onStone(String what, int ms) {
        sleep(ms);
        var last = deaths().stream().max(java.util.Comparator.comparingLong(w -> w.created)).orElse(null);
        BlockPos b = last == null ? null : new BlockPos(last.x, last.y, last.z);
        check(what + ": the marker is on the stone: " + b, b != null && Lan.console("data get block " + b.getX() + " " + b.getY() + " " + b.getZ() + " id").contains("yagm"));
    }

    static boolean config(String get) {
        try { var c = it.hurts.sskirillss.yagm.init.ConfigRegistry.CONFIG; return (boolean) c.getClass().getMethod(get).invoke(c); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    static void config(String set, boolean v) {
        try { var c = it.hurts.sskirillss.yagm.init.ConfigRegistry.CONFIG; c.getClass().getMethod(set, boolean.class).invoke(c, v); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
}
