package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.craisinlord.fightclub.combat.CombatProjectile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** The Blood Gold Spear between two players: this game opens its world to the network and starts a second game that joins and does what it is told. Linux test box only. */
final class BladesTwo {
    private static final String SPEAR = "throwback:blood_gold_spear";
    private static Path sync;
    private static int asked;
    private static BlockPos o;
    private static final Map<Integer, List<String>> BLOWS = new ConcurrentHashMap<>();

    static void main() throws Throwable {
        String second = System.getProperty("nexustest.second");
        if (second != null) { sync = Path.of(second); guest(); return; }
        sync = mc.gameDirectory.getAbsoluteFile().toPath().normalize().resolve("two"); Files.createDirectories(sync);
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> { if (!e.getEntity().level().isClientSide) BLOWS.computeIfAbsent(e.getEntity().getId(), x -> java.util.Collections.synchronizedList(new ArrayList<>())).add(e.getNewDamage() + " by " + (e.getSource().getEntity() == null ? "nobody" : e.getSource().getEntity().getName().getString())); });
        create(); close();
        on(s -> { s.setUsesAuthentication(false); s.setDifficulty(Difficulty.NORMAL, true); s.setPvpAllowed(true); return 0; });
        check("the world is open to the network", client(() -> mc.getSingleplayerServer().publishServer(GameType.SURVIVAL, true, Lan.PORT)));
        srv(p -> { o = p.blockPosition(); p.setInvulnerable(true); for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, 0, -9), o.offset(9, 6, 30))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2); for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, -1, -9), o.offset(9, -1, 30))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2); });
        Process other = other();
        try {
            check("the second player joined", until(() -> on(s -> s.getPlayerList().getPlayers().size()) == 2 && Files.exists(sync.resolve("in")), 400000));
            sleep(3000);
            play();
        } finally {
            try { if (other.isAlive()) ask("leave"); } catch (RuntimeException x) { log("" + x); }
            sleep(2000); if (other.isAlive()) other.destroy();
        }
    }

    // ---- this side
    private static <T> T on(java.util.function.Function<MinecraftServer, T> f) { var s = mc.getSingleplayerServer(); return s.submit(() -> f.apply(s)).join(); }
    private static ServerPlayer them(MinecraftServer s) { return s.getPlayerList().getPlayers().stream().filter(p -> !p.getUUID().equals(mc.player.getUUID())).findFirst().orElseThrow(); }
    private static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }
    private static String ask(String what) {
        try {
            int n = asked++; Files.writeString(sync.resolve("tmp"), what); Files.move(sync.resolve("tmp"), sync.resolve("do-" + n));
            Path did = sync.resolve("did-" + n); if (!until(() -> Files.exists(did), 60000)) throw new IllegalStateException("no answer to " + what);
            return Files.readString(did);
        } catch (java.io.IOException e) { throw new RuntimeException(e); }
    }
    /** Every such spear there is: with me, with them, in the air or stuck, on the ground. */
    private static Map<String, Integer> spears() {
        return on(s -> {
            var n = new TreeMap<String, Integer>(Map.of("me", 0, "them", 0, "flying", 0, "dropped", 0));
            for (var p : s.getPlayerList().getPlayers()) for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (id(p.getInventory().getItem(i)).equals(SPEAR)) n.merge(p.getUUID().equals(mc.player.getUUID()) ? "me" : "them", p.getInventory().getItem(i).getCount(), Integer::sum);
            for (Entity e : s.overworld().getAllEntities()) { if (e instanceof ItemEntity i && id(i.getItem()).equals(SPEAR)) n.merge("dropped", i.getItem().getCount(), Integer::sum); if (e instanceof CombatProjectile c && id(c.getItem()).equals(SPEAR)) n.merge("flying", 1, Integer::sum); }
            return n;
        });
    }
    private static int total(Map<String, Integer> n) { return n.values().stream().mapToInt(i -> i).sum(); }
    private static boolean toSpear(MinecraftServer s, ServerPlayer... who) {
        for (Entity e : s.overworld().getAllEntities()) if (e instanceof CombatProjectile || e instanceof ItemEntity) { for (var p : who) p.teleportTo(s.overworld(), e.getX(), o.getY(), e.getZ(), 0, 5); return true; }
        return false;
    }
    /** All clear, they stand at the start and hold a new spear, I stand aside. */
    private static void start(boolean loyal) {
        on(s -> {
            for (Entity e : new ArrayList<>(java.util.stream.StreamSupport.stream(s.overworld().getAllEntities().spliterator(), false).toList())) if (!(e instanceof Player)) e.discard();
            ServerPlayer t = them(s), me = s.getPlayerList().getPlayer(mc.player.getUUID());
            for (var p : List.of(t, me)) { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); p.getInventory().selected = 0; p.removeAllEffects(); p.setHealth(p.getMaxHealth()); }
            t.setInvulnerable(true); t.teleportTo(s.overworld(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 5); me.teleportTo(s.overworld(), o.getX() - 4.5, o.getY(), o.getZ() + 3.5, -110, 8);
            ItemStack w = item(SPEAR, 1); if (loyal) w.enchant(s.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOYALTY), 3);
            t.setItemInHand(InteractionHand.MAIN_HAND, w); return 0;
        });
        BLOWS.clear(); sleep(1500);
    }

    private static void play() {
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        // they throw, I watch
        start(false);
        int foe = on(s -> { LivingEntity m = EntityType.HUSK.create(s.overworld()); ((Mob) m).setNoAi(true); ((Mob) m).setPersistenceRequired(); m.moveTo(o.getX() + .5, o.getY(), o.getZ() + 9.5, 180, 0); m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); m.setHealth(1000); m.getAttribute(Attributes.ARMOR).setBaseValue(0); m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1); s.overworld().addFreshEntity(m); return m.getId(); });
        sleep(500); ask("press"); sleep(1000);
        check("I see them aim", client(() -> mc.level.players().stream().anyMatch(p -> p != mc.player && p.isUsingItem() && id(p.getUseItem()).equals(SPEAR)))); shot("two_they_aim"); ask("shot two_guest_aims");
        ask("release"); boolean seen = until(() -> client(() -> { for (Entity e : mc.level.entitiesForRendering()) if (e instanceof CombatProjectile c && id(c.getItem()).equals(SPEAR)) return true; return false; }), 1500); shot("two_flight");
        check("I see their spear fly, as a Blood Gold Spear", seen); sleep(1500);
        var n = spears(); check("it hits once, in their name: " + BLOWS.get(foe), BLOWS.getOrDefault(foe, List.of()).equals(List.of("13.0 by Other")));
        check("one spear, no longer with them: " + n, total(n) == 1 && n.get("them") == 0); check("their own game shows an empty hand: " + ask("held"), ask("held").equals("minecraft:air"));
        check("both games see it lie in the same place: " + ask("where") + " and " + where(), ask("where").equals(where()) && !where().equals("none"));

        // I walk over it, then they do
        on(s -> toSpear(s, s.getPlayerList().getPlayer(mc.player.getUUID()))); sleep(2000); var mine = spears(); log("after I walked over their spear: " + mine); check("still one spear when somebody else walks over it: " + mine, total(mine) == 1);
        if (mine.get("me") == 0) { on(s -> toSpear(s, them(s))); sleep(2000); var back = spears(); check("its thrower picks it up: " + back + ", in the hand there " + ask("held"), total(back) == 1 && back.get("them") == 1 && ask("held").equals(SPEAR)); }

        // both at once, five times
        boolean one = true; var runs = new ArrayList<String>();
        for (int i = 0; i < 5; i++) { start(false); ask("hold 900"); sleep(1800); on(s -> toSpear(s, them(s), s.getPlayerList().getPlayer(mc.player.getUUID()))); sleep(1500); var r = spears(); runs.add("" + r); one &= total(r) == 1; }
        check("both step on it at the same moment, five times: " + runs, one);

        // Loyalty finds its owner
        start(true); ask("hold 900"); boolean home = until(() -> spears().get("them") == 1, 9000); var l = spears(); check("with Loyalty it returns to its thrower: " + l + ", in the hand there " + ask("held"), home && total(l) == 1 && l.get("me") == 0 && ask("held").equals(SPEAR));

        // at me
        start(false); int meId = client(() -> mc.player.getId());
        on(s -> { var me = s.getPlayerList().getPlayer(mc.player.getUUID()); me.setInvulnerable(false); me.teleportTo(s.overworld(), o.getX() + .5, o.getY(), o.getZ() + 7.5, 180, 5); return 0; }); sleep(1500); BLOWS.clear();
        ask("hold 900"); sleep(1800); var hit = BLOWS.getOrDefault(meId, List.of()); double left = client(() -> (double) mc.player.getHealth()), real = on(s -> (double) s.getPlayerList().getPlayer(mc.player.getUUID()).getHealth());
        on(s -> { s.getPlayerList().getPlayer(mc.player.getUUID()).setInvulnerable(true); return 0; });
        check("it hits another player once: " + hit + ", health here " + left + ", on the server " + real, hit.size() == 1 && hit.get(0).endsWith("by Other") && Math.abs(left - real) < 0.6 && real < 20); check("  and is still one: " + spears(), total(spears()) == 1);

        // the thrower leaves while it is out
        start(false); ask("hold 900"); sleep(500); ask("leave"); until(() -> on(s -> s.getPlayerList().getPlayers().size()) == 1, 15000); sleep(3000);
        var gone = spears(); check("the thrower left, the spear is still there once: " + gone, total(gone) == 1);
    }

    private static String where() { return client(() -> { for (Entity e : mc.level.entitiesForRendering()) if (e instanceof CombatProjectile || e instanceof ItemEntity) return Math.round(e.getX() * 2) / 2.0 + " " + Math.round(e.getY() * 2) / 2.0 + " " + Math.round(e.getZ() * 2) / 2.0; return "none"; }); }

    // ---- the other side
    private static void guest() throws Exception {
        run(() -> ConnectScreen.startConnecting(new TitleScreen(), mc, new ServerAddress("127.0.0.1", Lan.PORT), new ServerData("lan", "127.0.0.1:" + Lan.PORT, ServerData.Type.OTHER), false, null));
        inWorld("the second game joined"); Files.writeString(sync.resolve("in"), "x");
        for (int n = 0; ; n++) {
            Path todo = sync.resolve("do-" + n); if (!until(() -> Files.exists(todo), 300000)) return;
            String[] w = Files.readString(todo).split(" "); String answer = "";
            switch (w[0]) {
                case "press" -> press();
                case "release" -> run(() -> mc.options.keyUse.setDown(false));
                case "hold" -> { press(); sleep(Long.parseLong(w[1])); run(() -> mc.options.keyUse.setDown(false)); }
                case "held" -> answer = client(() -> id(mc.player.getMainHandItem()));
                case "where" -> answer = where();
                case "shot" -> shot(w[1]);
                case "leave" -> Lan.disconnect();
                default -> answer = "?";
            }
            Files.writeString(sync.resolve("tmp-did"), answer); Files.move(sync.resolve("tmp-did"), sync.resolve("did-" + n));
            if (w[0].equals("leave")) return;
        }
    }
    private static void press() { run(() -> { mc.player.getInventory().selected = 0; KeyMapping.click(mc.options.keyUse.getKey()); mc.options.keyUse.setDown(true); }); }

    /** This same game once more, with another name and folder. */
    private static Process other() throws java.io.IOException {
        Path here = mc.gameDirectory.getAbsoluteFile().toPath().normalize(), there = here.resolve("second"); Files.createDirectories(there);
        Files.createSymbolicLink(there.resolve("mods"), here.resolve("mods")); Files.createDirectories(here.resolve("screenshots")); Files.createSymbolicLink(there.resolve("screenshots"), here.resolve("screenshots"));
        try (var all = Files.walk(here.resolve("config"))) { for (Path p : (Iterable<Path>) all::iterator) { Path to = there.resolve(here.relativize(p).toString()); if (Files.isDirectory(p)) Files.createDirectories(to); else Files.copy(p, to); } }
        Files.copy(here.resolve("options.txt"), there.resolve("options.txt"));
        var cmd = new ArrayList<String>(List.of(Files.readString(Path.of("/proc/self/cmdline")).split("\0")));
        for (int i = 0; i < cmd.size(); i++) switch (cmd.get(i)) { case "--username" -> cmd.set(i + 1, "Other"); case "--uuid" -> cmd.set(i + 1, "0".repeat(31) + "9"); case "--gameDir" -> cmd.set(i + 1, there.toString()); default -> { } }
        cmd.add(1, "-Dnexustest.second=" + sync);
        Files.createDirectories(here.resolve("logs"));
        return new ProcessBuilder(cmd).directory(there.toFile()).redirectErrorStream(true).redirectOutput(here.resolve("logs/second.txt").toFile()).start();
    }
}
