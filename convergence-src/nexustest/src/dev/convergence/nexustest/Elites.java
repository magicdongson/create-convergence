package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum;
import sfiomn.legendarysurvivaloverhaul.registry.MobEffectRegistry;

/** The elites of worldtiers in a flat world: looks, both moves of each, wind-ups counted in server ticks, drops, limits, Peaceful. Reads only commands and the mob's own data. */
final class Elites {
    /** What was seen in one server tick. */
    record Seen(String phase, int arrows, boolean open) {}

    static final List<Seen> SEEN = new ArrayList<>();
    static final List<String> HITS = new ArrayList<>();
    private static volatile Mob watched;
    /** Legendary Survival Overhaul doubles every hit on a player whose chest is badly hurt (its Vulnerability). A test takes far more than a player would, so its limbs are kept whole. */
    static volatile boolean whole = true;
    /** The last hit on the player from anything, before armor. */
    static volatile float took;

    static void main() {
        BlockPos home = arena();
        limits(home.offset(40, 0, 0));
        slagback(home);
        blocks(home);
        marshal(home);
        peaceful(home);
    }

    /** A dark flat world with the player ready to fight. Returns where they stand. */
    static BlockPos arena() {
        NeoForge.EVENT_BUS.addListener(Elites::watch);
        NeoForge.EVENT_BUS.addListener(Elites::fired);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Elites::hit);
        if (net.neoforged.fml.ModList.get().isLoaded("legendarysurvivaloverhaul")) NeoForge.EVENT_BUS.addListener(Elites::heal);
        create();
        close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true);
            p.serverLevel().setDayTime(18000);
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
            p.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            p.setHealth(1000);
        });
        return server(ServerPlayer::blockPosition);
    }

    // ---- where one may come ----
    private static void limits(BlockPos at) {
        String ask = "worldtiers elite slagback " + at.getX() + " " + at.getY() + " " + at.getZ() + " check";
        command("worldtiers set 0");
        refused(ask, "the tier is too low");
        command("worldtiers set 1");
        refused(ask, "a player in the first hour");
        srv(p -> p.getStats().setValue(p, Stats.CUSTOM.get(Stats.PLAY_TIME), 100_000));
        srv(p -> p.serverLevel().setDefaultSpawnPos(at, 0));
        refused(ask, "the world spawn");
        srv(p -> p.serverLevel().setDefaultSpawnPos(at.offset(5000, 0, 0), 0));
        String free = command(ask);
        check("dark and far from homes it may come: " + free, free.contains("elite=ALLOWED"));
        srv(p -> p.serverLevel().setBlockAndUpdate(at.offset(6, 1, 0), Blocks.TORCH.defaultBlockState()));
        srv(p -> p.serverLevel().setBlockAndUpdate(at.offset(6, 0, 0), Blocks.TORCH.defaultBlockState()));
        sleep(1000);
        refused(ask, "block light");
        srv(p -> { p.serverLevel().setBlockAndUpdate(at.offset(6, 1, 0), Blocks.AIR.defaultBlockState()); p.serverLevel().setBlockAndUpdate(at.offset(6, 0, 0), Blocks.AIR.defaultBlockState()); });
        sleep(1000);
        command("setblock " + at.getX() + " " + at.getY() + " " + (at.getZ() + 30) + " minecraft:red_bed[part=head]");
        refused(ask, "a bed");
        command("setblock " + at.getX() + " " + at.getY() + " " + (at.getZ() + 30) + " minecraft:air");
    }

    private static void refused(String ask, String why) { String a = command(ask); check("refused, " + why + ": " + a, a.contains("REFUSED because: " + why)); }

    // ---- the two ----
    private static void slagback(BlockPos home) {
        Mob m = call("slagback", home.offset(0, 0, 3));
        check("a Slagback: " + m.getName().getString() + ", " + m.getMaxHealth() + " health", m.getName().getString().equals("Slagback") && m.getMaxHealth() == 160);
        check("a slab is on its back", sign(m) != null);
        double[] slab = server(p -> {
            var at = sign(p, m).saveWithoutId(new CompoundTag()).getCompound("transformation").getList("translation", 5);
            return new double[]{sign(p, m).getY() + at.getFloat(1) + 0.4 - m.getY(), at.getFloat(2)};
        });
        check("the slab's middle is " + slab[0] + " above its feet, wanted 1.35, and its back " + slab[1] + " behind, wanted -0.95", Math.abs(slab[0] - 1.35) < 0.1 && Math.abs(slab[1] + 0.95) < 0.01);
        float[] took = server(p -> {
            m.yBodyRot = 0;
            return new float[]{strike(p, m, 2), strike(p, m, -2)};
        });
        check("a hit of 20 from the front takes " + took[0] + ", from behind " + took[1], took[1] > 5 && took[0] < took[1] * 0.35);
        shot("elite_slagback");
        fight(home, "pour");
        int up = longest("pour:windup");
        check("the wind-up of the pour lasts " + up + " ticks", up >= 20);
        check("the plates are open after it, and the slab glows", seen(s -> s.phase.equals("pour:active") && s.open));
        check("the heat burns: " + HITS, HITS.contains("fire"));
        check("it does not hit during its wind-up", !HITS.contains("early"));
        shot("elite_slagback_pour");
        List<String> got = kill(m);
        check("its drops: " + got, got.contains("undead_revamp2:heavyupgrade") && got.contains("undead_revamp2:heavytooth") && got.stream().anyMatch(i -> i.startsWith("thaumaturge:loot_bag_")));
        sleep(7000); // a Heavy falls for five seconds
        check("the slab is gone with it", server(p -> signs(p)) == 0);
    }

    /** A Heavy blocks for a moment after a hit. Until a hit from behind stuns it, its own mod makes it immune while it blocks; an elite must not be. */
    private static void blocks(BlockPos home) {
        Mob m = call("slagback", home.offset(0, 0, 6));
        srv(p -> { m.getPersistentData().putDouble("capped", 0); m.getPersistentData().putDouble("BLOCKIN", 1); });
        sleep(400);
        String state = server(p -> m.getPersistentData().getDouble("BLOCKIN") + ", " + m.getActiveEffects());
        float back = server(p -> { m.yBodyRot = 0; return strike(p, m, -2); });
        check("a hit of 20 from behind while it blocks takes " + back + ", blocking " + state, back > 5);
        srv(p -> m.discard());
        int alive = 0, tries = 12;
        for (int i = 0; i < tries; i++) {
            Mob one = call("slagback", home.offset(0, 0, 6));
            srv(p -> { p.setHealth(1000); one.setTarget(p); one.yBodyRot = 0; strike(p, one, -2); });
            sleep(400 + i * 250);
            srv(p -> { p.setHealth(1000); one.yBodyRot = 0; strike(p, one, -2); });
            sleep(300);
            kill(one);
            if (!server(p -> one.isDeadOrDying())) alive++;
            srv(p -> one.discard());
        }
        check(alive + " of " + tries + " Slagbacks lived through a killing blow in the middle of a fight", alive == 0);
    }

    private static void marshal(BlockPos home) {
        Mob m = call("hollow_marshal", home.offset(0, 0, 6));
        List<Mob> guards = server(p -> guards(p, m));
        check("a Hollow Marshal with " + guards.size() + " guards, " + m.getMaxHealth() + " health", guards.size() == 3 && m.getMaxHealth() == 100);
        float safe = server(p -> strike(p, m, 2));
        check("no damage behind the shield line: " + safe, safe == 0);
        shot("elite_marshal");
        fight(home, "mark");
        int up = longest("mark:windup");
        check("the wind-up of the mark lasts " + up + " ticks", up >= 20);
        String volleys = server(p -> VOLLEYS.toString());
        check("every guard shoots at the spot, arrows by tick: " + volleys, server(p -> VOLLEYS.containsValue(3)));
        check("it does not hit during its wind-up", !HITS.contains("early"));
        srv(p -> guards.forEach(Entity::discard));
        float open = server(p -> strike(p, m, 2));
        check("without guards it can be hurt: " + open, open > 5);
        List<String> got = kill(m);
        check("its drops: " + got, got.contains("cataclysm:black_steel_ingot") && got.stream().anyMatch(i -> i.startsWith("thaumaturge:loot_bag_")));
    }

    private static void peaceful(BlockPos home) {
        Mob m = call("slagback", home.offset(0, 0, 12));
        srv(p -> p.server.setDifficulty(Difficulty.PEACEFUL, true));
        sleep(1500);
        check("it vanishes in Peaceful, with its slab", m.isRemoved() && server(p -> signs(p)) == 0);
    }

    // ---- tools ----
    static Mob call(String id, BlockPos at) {
        String said = command("worldtiers elite " + id + " " + at.getX() + " " + at.getY() + " " + at.getZ());
        Mob m = server(p -> p.serverLevel().getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(at).inflate(8), x -> x.getPersistentData().getString("worldtiers:elite").equals(id)).stream().findFirst().orElse(null));
        if (m == null) throw new IllegalStateException("no " + id + ": " + said);
        for (int i = 0; i < 40 && !server(p -> m.getPersistentData().getBoolean("worldtiers:dressed")); i++) sleep(50);
        return m;
    }

    /** Health lost by a hit of 20 from a player who stands this far to its positive z. */
    static float strike(ServerPlayer p, Mob m, double z) {
        p.teleportTo(m.getX(), m.getY(), m.getZ() + z);
        float before = m.getHealth();
        m.invulnerableTime = 0;
        m.hurt(p.damageSources().playerAttack(p), 20);
        float lost = before - m.getHealth();
        m.setHealth(before);
        return lost;
    }

    /** Stands near the elite until it has done its move once. */
    static void fight(BlockPos home, String move) {
        Mob m = server(p -> p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(32), x -> x.getPersistentData().contains("worldtiers:elite")).stream().filter(Entity::isAlive).findFirst().orElseThrow());
        // a move that is under way already would be seen without its beginning
        until(() -> server(p -> { p.setHealth(1000); return m.getPersistentData().getString("worldtiers:phase").isEmpty(); }), 20000);
        srv(p -> { SEEN.clear(); HITS.clear(); VOLLEYS.clear(); watched = m; });
        for (int i = 0; i < 160; i++) { // 40 s at most
            boolean quiet = server(p -> {
                p.setHealth(1000);
                p.removeAllEffects();
                boolean at = m.getPersistentData().getString("worldtiers:phase").isEmpty();
                if (at) p.teleportTo(m.getX(), home.getY(), m.getZ() + 2.5);
                m.setTarget(p);
                return at;
            });
            if (quiet && server(p -> SEEN.stream().anyMatch(s -> s.phase.equals(move + ":active")))) break;
            sleep(250);
        }
        check("it did its move: " + move, seen(s -> s.phase.equals(move + ":active")));
        srv(p -> watched = null);
    }

    /** From now on SEEN and HITS are about this one. */
    static void follow(Mob m) { watched = m; }

    static List<String> kill(Mob m) {
        return server(p -> {
            var box = m.getBoundingBox().inflate(6);
            p.serverLevel().getEntitiesOfClass(ItemEntity.class, box).forEach(Entity::discard);
            m.setHealth(1);
            float yaw = m.yBodyRot;
            p.teleportTo(m.getX() + 2 * Math.sin(Math.toRadians(yaw)), m.getY(), m.getZ() - 2 * Math.cos(Math.toRadians(yaw))); // behind it
            m.invulnerableTime = 0;
            boolean gone = m.isRemoved(), hurt = m.hurt(p.damageSources().playerAttack(p), 200);
            if (!m.isDeadOrDying()) log("NOT KILLED: the blow counted " + hurt + ", removed before " + gone + " (" + m.getRemovalReason() + "), health " + m.getHealth() + ", invulnerable " + m.isInvulnerable()
                    + ", " + m.position() + ", player " + p.position() + ", phase '" + m.getPersistentData().getString("worldtiers:phase") + "', effects " + m.getActiveEffects() + ", signs " + signsOf(m).size() + ", data " + m.getPersistentData());
            return p.serverLevel().getEntitiesOfClass(ItemEntity.class, box).stream().map(i -> BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).toString()).toList();
        });
    }

    static List<Mob> guards(ServerPlayer p, Mob m) {
        return p.serverLevel().getEntitiesOfClass(Mob.class, m.getBoundingBox().inflate(24), x -> x.getPersistentData().hasUUID("worldtiers:guard") && x.getPersistentData().getUUID("worldtiers:guard").equals(m.getUUID()));
    }

    static Display sign(Mob m) { return server(p -> sign(p, m)); }

    private static Display sign(ServerPlayer p, Mob m) { return signsOf(m).stream().findFirst().orElse(null); }

    /** The signs of this one. They stand where it stands. */
    static List<Display> signsOf(Mob m) { return m.level().getEntitiesOfClass(Display.class, m.getBoundingBox().inflate(1), d -> d.getPersistentData().getBoolean("worldtiers:sign")); }

    static int signs(ServerPlayer p) { return p.serverLevel().getEntitiesOfClass(Display.class, p.getBoundingBox().inflate(64), d -> d.getPersistentData().getBoolean("worldtiers:sign")).size(); }

    static boolean seen(Predicate<Seen> what) { return server(p -> SEEN.stream().anyMatch(what)); }

    /** Ticks in a row in this phase; the last run may have been cut off, so the longest counts. */
    static int longest(String phase) {
        return server(p -> { int best = 0, now = 0; for (Seen s : SEEN) { now = s.phase.equals(phase) ? now + 1 : 0; best = Math.max(best, now); } return best; });
    }

    /** Arrows of guards by the tick in which they were shot. One from close by hits before the next look at the world, so they are counted here. */
    static final java.util.Map<Long, Integer> VOLLEYS = new java.util.HashMap<>();

    private static void fired(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof AbstractArrow a && a.getOwner() instanceof Mob o && o.getPersistentData().hasUUID("worldtiers:guard")) VOLLEYS.merge(e.getLevel().getGameTime(), 1, Integer::sum);
    }

    private static void watch(ServerTickEvent.Post e) {
        Mob m = watched;
        if (m == null) return;
        int arrows = m.level().getEntitiesOfClass(AbstractArrow.class, m.getBoundingBox().inflate(32), a -> a.tickCount < 12 && a.getOwner() instanceof Mob o && o.getPersistentData().hasUUID("worldtiers:guard")).size();
        boolean open = signsOf(m).stream().map(d -> d.saveWithoutId(new CompoundTag()))
                .anyMatch(t -> t.getCompound("block_state").getString("Name").equals("minecraft:magma_block") && t.getCompound("brightness").getInt("block") == 15);
        SEEN.add(new Seen(m.getPersistentData().getString("worldtiers:phase"), arrows, open));
    }

    private static void heal(ServerTickEvent.Pre e) {
        if (whole) for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            for (BodyPartEnum part : BodyPartEnum.values()) BodyDamageUtil.healBodyPart(p, part, BodyDamageUtil.getMaxHealth(p, part));
            p.removeEffect(MobEffectRegistry.VULNERABILITY);
        }
    }

    private static void hit(LivingIncomingDamageEvent e) {
        if (e.getEntity() instanceof ServerPlayer) took = e.getAmount();
        Mob m = watched;
        if (m == null || !(e.getEntity() instanceof ServerPlayer)) return;
        if (e.getSource().is(DamageTypes.IN_FIRE)) HITS.add("fire");
        else if (e.getSource().getDirectEntity() == m) HITS.add(m.getPersistentData().getString("worldtiers:phase").endsWith(":windup") ? "early" : "own " + e.getAmount());
    }

    /** Runs a console command and returns what it says. */
    static String command(String line) {
        return server(p -> {
            var said = new StringBuilder();
            var ear = new CommandSource() {
                @Override public void sendSystemMessage(Component c) { said.append(c.getString()).append('\n'); }
                @Override public boolean acceptsSuccess() { return true; }
                @Override public boolean acceptsFailure() { return true; }
                @Override public boolean shouldInformAdmins() { return false; }
            };
            p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withSource(ear), line);
            return said.toString().trim();
        });
    }
}
