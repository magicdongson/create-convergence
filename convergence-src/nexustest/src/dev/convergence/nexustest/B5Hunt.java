package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.diorama.waypoint.Waypoint;
import dev.diorama.waypoint.WaypointStore;
import java.util.List;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;

/** Brief 5: a boss that comes has a waypoint and a line in the chat until it is dead or gone. */
final class B5Hunt {
    static List<Waypoint> pins() { return client(() -> WaypointStore.get() == null ? List.of() : WaypointStore.get().all().stream().filter(w -> w.kind == Waypoint.Kind.TEMPORARY).toList()); }
    static boolean count(int n) { return until(() -> WaypointStore.get() != null && WaypointStore.get().all().stream().filter(w -> w.kind == Waypoint.Kind.TEMPORARY).count() == n, 9000); }
    static String text() { return pins().stream().map(w -> w.name + " " + w.x + "," + w.y + "," + w.z + " " + w.dimension).toList().toString(); }
    static java.util.UUID call(String id, int dx, int dz) {
        return server(p -> {
            var t = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id));
            var m = (LivingEntity) t.spawn(p.serverLevel(), p.blockPosition().offset(dx, 0, dz), MobSpawnType.MOB_SUMMONED);
            if (m instanceof Mob x) { x.setPersistenceRequired(); x.setNoAi(true); }
            m.setInvulnerable(false);
            return m.getUUID();
        });
    }
    static List<String> chat() {
        return client(() -> {
            try { for (var f : net.minecraft.client.gui.components.ChatComponent.class.getDeclaredFields()) if (List.class.isAssignableFrom(f.getType())) { f.setAccessible(true); var l = (List<?>) f.get(mc.gui.getChat()); if (!l.isEmpty() && l.get(0) instanceof net.minecraft.client.GuiMessage) return l.stream().map(x -> ((net.minecraft.client.GuiMessage) x).content().getString()).toList(); } }
            catch (ReflectiveOperationException e) { log("chat: " + e); }
            return List.of();
        });
    }
    static Entity find(net.minecraft.server.level.ServerPlayer p, java.util.UUID id) { for (var l : p.server.getAllLevels()) { var e = l.getEntity(id); if (e != null) return e; } return null; }

    static net.minecraft.core.BlockPos home;

    /** Two hundred blocks: nearer is shown, farther not, and it comes back. */
    static void far(java.util.UUID w) {
        srv(p -> { var e = find(p, w); var c = new net.minecraft.world.level.ChunkPos(e.blockPosition()); p.serverLevel().setChunkForced(c.x, c.z, true); });
        int n = chat().size();
        for (int d : new int[]{195, 215, 190, 400}) {
            srv(p -> { var e = find(p, w); p.getAbilities().mayfly = p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), e.getX(), e.getY(), e.getZ() + d, 0, 0); }); sleep(2500);
            var at = server(p -> find(p, w).position()); boolean want = d < 200;
            check(d + " blocks away it is " + (want ? "shown" : "not shown") + ": " + text(), until(() -> pins().stream().anyMatch(x -> Math.abs(x.x - at.x) < 3 && Math.abs(x.z - at.z) < 3) == want, 8000));
        }
        check("the chat still has the place: ", chat().stream().anyMatch(s -> s.contains("Wither")));
        srv(p -> p.teleportTo(p.serverLevel(), home.getX(), home.getY(), home.getZ(), 0, 0)); sleep(2500);
    }

    static void main() {
        if (mc.player == null) create(); close();
        home = server(p -> p.blockPosition());
        srv(p -> { p.setInvulnerable(true); p.server.setDifficulty(Difficulty.NORMAL, true); });
        check("none at first: " + text(), count(0));
        var a = call("minecraft:warden", 12, 12); boolean one = count(1); log(text());
        if (!one) { log("the warden is no boss of ours"); }
        srv(p -> { var e = find(p, a); if (e != null) e.discard(); }); check("discarded, it is off the map: " + text(), count(0));
        var w = call("minecraft:wither", 20, 0); check("the Wither has one: " + text(), count(1));
        var said = chat(); log("chat " + said); check("the chat says where", said.stream().anyMatch(s -> s.contains("Wither") && s.matches(".*-?\\d+, -?\\d+, -?\\d+.*")));
        shot("b5_boss_chat");
        srv(p -> find(p, w).teleportTo(p.getX() + 60, p.getY() + 3, p.getZ())); check("it moved, the waypoint too: " + text(), until(() -> { var l = pins(); return l.size() == 1 && Math.abs(l.get(0).x - mc.player.getX() - 60) < 3; }, 9000));
        var x = call("cataclysm:ignis", -16, 8); check("a second boss, two waypoints: " + text(), count(2));
        far(w);
        // leaving and coming back
        run(() -> { mc.level.disconnect(); mc.disconnect(new GenericMessageScreen(Component.empty())); mc.setScreen(new TitleScreen()); }); sleep(4000);
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {})); inWorld("back in the world"); close();
        check("after coming back both are there once: " + text(), count(2));
        srv(p -> { var e = (LivingEntity) find(p, w); e.kill(); }); check("the dead one is off the map: " + text(), count(1));
        srv(p -> { var e = find(p, x); var n = p.server.getLevel(net.minecraft.world.level.Level.NETHER); e.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(n, new net.minecraft.world.phys.Vec3(8, 200, 8), net.minecraft.world.phys.Vec3.ZERO, 0, 0, net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING));
            n.setChunkForced(0, 0, true); });
        check("it went to the Nether, so nothing is shown here: " + text(), count(0));
        srv(p -> p.teleportTo(p.server.getLevel(net.minecraft.world.level.Level.NETHER), 30, 200, 8, 0, 0)); check("in the Nether its waypoint is there: " + text(), until(() -> { var l = pins(); return l.size() == 1 && l.get(0).dimension.contains("nether"); }, 15000)); close();
        srv(p -> p.teleportTo(p.server.overworld(), home.getX(), home.getY(), home.getZ(), 0, 0)); check("and back it is not: " + text(), count(0));
        srv(p -> { for (var l : p.server.getAllLevels()) for (var e : l.getAllEntities()) if (e != p && e instanceof LivingEntity) e.discard(); }); check("all gone: " + text(), count(0));
        bar();
    }

    /** The bar of a summon spell under Jade's box, in several sizes. */
    static void bar() {
        srv(p -> { var o = p.blockPosition().offset(0, 1, 3); p.serverLevel().setBlock(o, B5.b("minecraft:furnace").defaultBlockState(), 3);
            var m = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p);
            for (String s : List.of("summon_horse", "summon_vex")) m.getPlayerRecasts().addRecast(new io.redspace.ironsspellbooks.capabilities.magic.RecastInstance("irons_spellbooks:" + s, 1, 3, 20 * 600, io.redspace.ironsspellbooks.api.spells.CastSource.COMMAND, null), m); });
        var o = server(p -> p.blockPosition().offset(0, 1, 3)); B5.look(server(p -> p.position()), o);
        for (int s : new int[]{1, 2, 3, 4}) { run(() -> { mc.options.guiScale().set(s); mc.resizeDisplay(); }); sleep(1500); shot("b5_bar_gui" + s); }
        run(() -> { mc.options.guiScale().set(2); mc.resizeDisplay(); });
        srv(p -> p.teleportTo(p.serverLevel(), p.getX(), p.getY(), p.getZ(), 0, -60)); sleep(1200); shot("b5_bar_no_jade_yet"); sleep(3500); shot("b5_bar_no_jade");
        call("minecraft:wither", 0, 25); sleep(2500); shot("b5_bar_with_boss");
        B5.look(server(p -> p.position()), o); shot("b5_bar_boss_jade");
    }
}
