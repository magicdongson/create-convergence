package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;

/** Messages, map marks, bear armor and the lantern with two players on a dedicated flat server: run.py NAME MobsServer --user Guest --server FOLDER. The second player is a second game, started from here. */
final class MobsServer {
    static void main() throws Throwable {
        boolean second = System.getProperty("nexustest.second") != null;
        if (second) { second(); return; }
        Lan.hear("hosting");
        Process other = other();
        try {
            Lan.connect("joined the dedicated server");
            Lan.hear("other-in");
            Lan.console("gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "gamemode creative @a", "kill @e[type=!player]", "tp Guest 0 -60 0 -90 5", "tp Other 24 -60 0 90 5");
            sleep(3000);
            Lan.say("ready");
            // without its usual start, so it counts as called by something, not by the command
            Lan.console("summon undead_revamp2:clogger 12 -60 0 {NoAI:1b,PersistenceRequired:1b}");
            see("the first player", "east");
            shot("server_first");
            Lan.hear("other-saw");
            Lan.console("kill @e[type=!player]", "tp Other 600 -60 0 90 5");
            sleep(9000);
            Lan.say("far");
            Lan.console("summon cataclysm:ignis 12 -60 6 {NoAI:1b,PersistenceRequired:1b}");
            see("the first player, again", "east");
            Lan.hear("other-quiet");
            Lan.console("kill @e[type=!player]", "tp Other 8 -60 0 90 0", "curios replace belt 0 Other with minecraft:lantern");
            sleep(4000);
            Player p = client(() -> mc.level.players().stream().filter(x -> x != mc.player).findFirst().orElse(null));
            check("the other player is here", p != null);
            var lanterns = Class.forName("toni.immersivelanterns.lantern.Lanterns").getMethod("shown", Player.class);
            var shown = (net.minecraft.world.item.ItemStack) client(() -> { try { return lanterns.invoke(null, p); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
            check("their lantern is seen: " + shown, shown.is(net.minecraft.world.item.Items.LANTERN));
            int light = client(() -> mc.level.getBrightness(LightLayer.BLOCK, p.blockPosition().above()));
            check("and its light: " + light, light > 10);
            shot("server_lantern");
            Lan.console("curios replace belt 0 Other with minecraft:air");
            sleep(2000);
            check("and that it went out", client(() -> mc.level.getBrightness(LightLayer.BLOCK, p.blockPosition().above())) == 0);
            Lan.console("summon naturalist:bear 5 -60 3 {NoAI:1b,PersistenceRequired:1b,body_armor_item:{id:\"beararmor:steel_bear_armor\",count:1}}",
                    "summon minecraft:husk 5 -60 -3 {NoAI:1b,PersistenceRequired:1b,NeoForgeData:{\"worldtiers:elite\":\"slagback\"}}");
            sleep(2500);
            check("a bear's armor is seen", client(() -> all("naturalist:bear").stream().anyMatch(e -> ((LivingEntity) e).getItemBySlot(EquipmentSlot.BODY).getItem().toString().contains("steel_bear_armor"))));
            var of = Class.forName("dev.convergence.heralds.client.Marks").getMethod("of", Entity.class);
            check("an elite is marked for the client", client(() -> all("minecraft:husk").stream().anyMatch(e -> { try { return of.invoke(null, e).toString().equals("MINIBOSS"); } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } })));
            shot("server_bear");
            Lan.say("over");
            Lan.hear("other-out");
        } finally {
            Lan.say("over");
            sleep(3000);
            if (other.isAlive()) other.destroy();
            Path log = Path.of(other(false)[0], "out.txt");
            if (Files.exists(log)) for (String l : Files.readAllLines(log, java.nio.charset.StandardCharsets.ISO_8859_1)) if (l.startsWith("NXT PASS") || l.startsWith("NXT FAIL")) check("second player: " + l.substring(9), l.startsWith("NXT PASS"));
            Lan.say("left");
        }
    }

    private static List<Entity> all(String type) { var l = new ArrayList<Entity>(); for (Entity e : mc.level.entitiesForRendering()) if (net.minecraft.world.entity.EntityType.getKey(e.getType()).toString().equals(type)) l.add(e); return l; }

    /** What is told on this screen, and that the plate points the right way. */
    private static void see(String who, String point) throws Throwable {
        Class<?> banner = Class.forName("dev.convergence.heralds.client.Banner");
        Object[] n = {null};
        until(() -> { try { return (n[0] = banner.getMethod("now").invoke(null)) != null; } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }, 6000);
        if (n[0] == null) { check(who + " is told", false); return; }
        double dx = (float) n[0].getClass().getMethod("x").invoke(n[0]) - client(() -> mc.player.getX()), dz = (float) n[0].getClass().getMethod("z").invoke(n[0]) - client(() -> mc.player.getZ());
        Object says = banner.getMethod("point", double.class, double.class).invoke(null, dx, dz);
        check(who + " is told: " + ((net.minecraft.network.chat.Component) n[0].getClass().getMethod("name").invoke(n[0])).getString() + " in the " + says, says.toString().contains(point));
    }

    private static void second() throws Throwable {
        Lan.connect("the second player joined");
        Lan.say("other-in");
        Lan.hear("ready");
        see("the second player", "west");
        Lan.say("other-saw");
        Lan.hear("far");
        Class<?> banner = Class.forName("dev.convergence.heralds.client.Banner");
        until(() -> { try { return banner.getMethod("now").invoke(null) == null; } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }, 9000);
        boolean told = until(() -> { try { return banner.getMethod("now").invoke(null) != null; } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } }, 5000);
        check("600 blocks away nothing is told", !told);
        Lan.say("other-quiet");
        Lan.hear("over");
        Lan.disconnect();
        Lan.say("other-out");
    }

    private static String[] other(boolean unused) { return new String[]{mc.gameDirectory.getAbsoluteFile().toPath().resolve("second").toString()}; }

    /** This same game once more, with another name and folder. Works on the Linux test box only. */
    private static Process other() throws java.io.IOException {
        Path here = mc.gameDirectory.getAbsoluteFile().toPath().normalize(), there = Path.of(other(false)[0]);
        Files.createDirectories(there);
        Files.createSymbolicLink(there.resolve("mods"), here.resolve("mods"));
        try (var all = Files.walk(here.resolve("config"))) { for (Path p : (Iterable<Path>) all::iterator) { Path to = there.resolve(here.relativize(p).toString()); if (Files.isDirectory(p)) Files.createDirectories(to); else Files.copy(p, to); } }
        Files.copy(here.resolve("options.txt"), there.resolve("options.txt"));
        var cmd = new ArrayList<String>(List.of(Files.readString(Path.of("/proc/self/cmdline")).split("\0")));
        for (int i = 0; i < cmd.size(); i++) switch (cmd.get(i)) {
            case "--username" -> cmd.set(i + 1, "Other");
            case "--uuid" -> cmd.set(i + 1, "0".repeat(31) + "9");
            case "--gameDir" -> cmd.set(i + 1, there.toString());
            default -> { }
        }
        cmd.add(1, "-Dnexustest.second=1");
        return new ProcessBuilder(cmd).directory(there.toFile()).redirectErrorStream(true).redirectOutput(there.resolve("out.txt").toFile()).start();
    }
}
