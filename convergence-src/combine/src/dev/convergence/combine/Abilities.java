package dev.convergence.combine;

import dev.convergence.combine.Fusions.Move;
import dev.convergence.combine.Fusions.Weapon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What a right click does. Every method says whether something happened; only then the waiting time starts. No ability changes a block. */
final class Abilities {
    static boolean run(ServerPlayer p, ItemStack s, Weapon w) {
        Move m = w.ability();
        Aim.take(p, m.num("range", m.num("length", 14))); // the thing under the crosshair is fair game, an animal too
        return switch (m.kind()) {
            case "orbit" -> orbit(p, s, w, m);
            case "grind" -> grind(p, s, w, m);
            case "fissure" -> fissure(p, s, w, m);
            case "nova" -> nova(p, s, w, m);
            case "rite" -> rite(p, s, w, m);
            case "dash" -> dash(p, s, w, m);
            case "vortex" -> vortex(p, s, w, m);
            case "slam" -> slam(p, s, w, m);
            case "riftstep" -> riftstep(p, s, w, m);
            case "anchor" -> anchor(p, s, w, m);
            case "meteors" -> meteors(p, s, w, m);
            case "storm" -> storm(p, s, w, m);
            case "reap" -> reap(p, s, w, m);
            case "converge" -> converge(p, s, w, m);
            default -> false;
        };
    }
    /** The ability ends when its user dies, leaves or puts the weapon away. */
    private static boolean holds(ServerPlayer p, ItemStack s) { return p.isAlive() && !p.isRemoved() && p.getMainHandItem().is(s.getItem()); }

    private static boolean orbit(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        int ticks = m.count("ticks", 100);
        Field f = Field.of(p, s, Field.ORBIT, w.color(), m.num("radius", 2.4), ticks, m.num("power", 0.4), "");
        f.setCount(m.count("count", 6));
        f.setItem(new ItemStack(s.getItem()));
        p.serverLevel().addFreshEntity(f);
        Hits.protect(p, ticks, m.num("guard", 0.3));
        Net.pose(p, "raise");
        Sounds.play(p.serverLevel(), p.position(), "orbit", 0.9);
        return true;
    }

    private static boolean grind(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        int turns = m.count("ticks", 40) / 4;
        double range = m.num("range", 3.5);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, m.count("ticks", 40), 1, false, false));
        Net.pose(p, "grind");
        Later.repeat(l, 0, 4, n -> {
            if (!holds(p, s)) return false;
            Aim.take(p, range);
            Vec3 look = p.getLookAngle(), at = p.getEyePosition().add(look.scale(range * 0.6)).add(0, -0.3, 0);
            for (LivingEntity t : Harm.near(p, at, range * 0.62)) {
                Harm.share(p, s, p, t, m.num("power", 0.3), "");
                Harm.push(t, look.scale(-0.05));
            }
            Vec3 side = look.cross(new Vec3(0, 1, 0)).normalize().scale(range * 0.45);
            double tilt = n % 2 == 0 ? 0.5 : -0.5;
            Fx.send(l, Fx.SLASH, w.color(), range * 0.5, 5, at.add(side).add(0, tilt, 0), at.subtract(side).add(0, -tilt, 0));
            l.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 6, 0.5, 0.4, 0.5, 0.3);
            Sounds.play(l, at, "grind", 0.7);
            return n + 1 < turns;
        });
        return true;
    }

    private static boolean fissure(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        int length = m.count("length", 10), lines = m.count("lines", 1);
        String status = m.text("status", "");
        Vec3 from = p.position();
        float yaw = p.getYRot();
        Net.pose(p, "plant");
        Fx.shake(l, from, 0.35);
        Set<LivingEntity> seen = new HashSet<>();
        double[] y = new double[lines];
        java.util.Arrays.fill(y, from.y);
        boolean[] stopped = new boolean[lines];
        Later.repeat(l, 0, 1, n -> {
            List<Vec3> spikes = new ArrayList<>();
            for (int i = 0; i < lines; i++) {
                if (stopped[i]) continue;
                Vec3 dir = Vec3.directionFromRotation(0, yaw + (i - (lines - 1) / 2F) * 16);
                Vec3 at = Aim.ground(l, new Vec3(from.x + dir.x * (n + 1.5), y[i] + 0.6, from.z + dir.z * (n + 1.5)), 4);
                if (at.y > y[i] + 1.7) { stopped[i] = true; continue; } // a wall
                y[i] = at.y;
                spikes.add(at);
                for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.1, 1.8, 1.1), t -> Harm.foe(p, t) && !seen.contains(t))) {
                    seen.add(t);
                    Harm.share(p, s, p, t, m.num("power", 1), status);
                    Harm.push(t, new Vec3(0, 0.32, 0));
                }
                if (status.equals("fire")) l.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 7, 0.3, 0.4, 0.3, 0.04);
                else l.sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.5, at.z, 2, 0.3, 0.4, 0.3, 0.02);
                if (n % 2 == 0) Hits.dust(l, at, 0.3, 6);
            }
            Fx.send(l, Fx.SPIKES, w.color(), status.equals("frost") ? 1.25 : 1.05, 15, spikes);
            if (n % 2 == 0 && !spikes.isEmpty()) Sounds.play(l, spikes.getFirst(), status.equals("fire") ? "fissure.fire" : "fissure.ice", 0.75, 0.85 + n * 0.03);
            return n + 1 < length;
        });
        return true;
    }

    private static boolean nova(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        double radius = m.num("radius", 5);
        Vec3 at = p.position();
        Net.pose(p, "plant");
        Fx.shake(l, at, 0.4);
        Set<LivingEntity> seen = new HashSet<>();
        Later.repeat(l, 0, 3, n -> {
            double r = radius * (n + 1) / 3;
            int k = 6 + n * 5;
            List<Vec3> spikes = new ArrayList<>();
            for (int i = 0; i < k; i++) {
                double a = (i + n * 0.5) * Math.PI * 2 / k;
                spikes.add(Aim.ground(l, at.add(Math.cos(a) * r * 0.9, 0.6, Math.sin(a) * r * 0.9), 3));
            }
            Fx.send(l, Fx.SPIKES, w.color(), 0.9 + n * 0.2, 20, spikes);
            for (LivingEntity t : Harm.near(p, at.add(0, 0.5, 0), r, x -> !seen.contains(x))) {
                seen.add(t);
                Harm.share(p, s, p, t, m.num("power", 1), "freeze");
                Harm.push(t, t.position().subtract(at).normalize().scale(0.35).add(0, 0.2, 0));
            }
            l.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 0.5, at.z, 25, r * 0.5, 0.3, r * 0.5, 0.05);
            if (n == 0) Sounds.play(l, at, "nova", 1); else Sounds.play(l, at, "fissure.ice", 0.5, 0.9 + n * 0.12);
            return n < 2;
        });
        return true;
    }

    private static boolean rite(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        int n = s.getOrDefault(Combine.CHARGE.get(), 0);
        if (n == 0) { p.displayClientMessage(Component.translatable("combine.no_blood"), true); return false; }
        s.remove(Combine.CHARGE.get());
        Vec3 look = p.getLookAngle();
        for (int i = 0; i < n; i++) {
            Strike x = Strike.of(p, s, Strike.BOLT, w.color(), 0.8, m.num("power", 0.45), "");
            x.life = 50; x.homing = 0.3; x.seek = 14; x.wait = 3 + i; x.heal = m.num("heal", 0.5);
            double a = i * Math.PI * 2 / n;
            Vec3 side = look.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(look).normalize();
            Vec3 ring = side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
            x.launch(p.getEyePosition().add(ring.scale(0.9)), look.scale(0.55).add(ring.scale(0.45)));
        }
        Net.pose(p, "rite");
        Sounds.play(p.serverLevel(), p.position(), "rite", 1);
        return true;
    }

    private static boolean dash(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        Vec3 look = p.getLookAngle();
        double speed = m.num("range", 8) / 6.2;
        p.setDeltaMovement(look.x * speed, Math.max(0.18, look.y * speed * 0.7), look.z * speed);
        p.hurtMarked = true;
        Hits.soften(p, 40);
        Hits.protect(p, 9, 0.5);
        Set<LivingEntity> seen = new HashSet<>();
        Vec3[] last = {p.position()};
        Later.repeat(l, 0, 1, n -> {
            if (!holds(p, s)) return false;
            Vec3 now = p.position();
            AABB path = p.getBoundingBox().expandTowards(last[0].subtract(now)).inflate(1.3, 0.6, 1.3);
            for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, path, t -> Harm.foe(p, t) && !seen.contains(t))) {
                seen.add(t);
                Harm.share(p, s, p, t, m.num("power", 1), "");
                Harm.dispel(t);
                Vec3 c = t.getBoundingBox().getCenter(), side = look.cross(new Vec3(0, 1, 0)).normalize().scale(1.1);
                Fx.send(l, Fx.SLASH, w.color(), 1.3, 7, c.add(side).add(0, 0.5, 0), c.subtract(side).add(0, -0.5, 0));
            }
            if (now.distanceToSqr(last[0]) > 0.04) Fx.send(l, Fx.BEAM, w.color(), 0.14, 9, last[0].add(0, 1, 0), now.add(0, 1, 0));
            last[0] = now;
            return n < 8;
        });
        Net.pose(p, "lunge");
        Sounds.play(l, p.position(), "dash", 0.9);
        return true;
    }

    private static boolean vortex(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        Vec3 at = Aim.ground(p.level(), Aim.point(p, m.num("range", 14)).add(0, 0.2, 0), 10);
        Field f = Field.of(p, s, Field.VORTEX, w.color(), m.num("radius", 4), m.count("ticks", 80), m.num("power", 0.25), m.text("water", "").isEmpty() ? "" : "soak");
        f.end = m.num("end", 1);
        f.moveTo(at.x, at.y, at.z);
        p.serverLevel().addFreshEntity(f);
        Net.pose(p, "raise");
        Sounds.play(p.serverLevel(), at, "vortex", 1);
        return true;
    }

    private static boolean slam(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        Vec3 look = p.getLookAngle();
        p.setDeltaMovement(look.x * 0.75, 0.85, look.z * 0.75);
        p.hurtMarked = true;
        Hits.soften(p, 80);
        Later.repeat(l, 5, 1, n -> {
            if (!holds(p, s)) return false;
            if (!p.onGround() && !p.isInWater() && n < 60) {
                if (n == 6) { p.setDeltaMovement(p.getDeltaMovement().add(0, -0.9, 0)); p.hurtMarked = true; }
                return true;
            }
            land(p, s, w, m, p.position());
            return false;
        });
        Net.pose(p, "leap");
        Sounds.play(l, p.position(), "leap", 0.9);
        return true;
    }
    private static void land(ServerPlayer p, ItemStack s, Weapon w, Move m, Vec3 at) {
        ServerLevel l = p.serverLevel();
        Net.pose(p, "land");
        int rings = m.count("rings", 1);
        double first = m.num("radius", 5);
        Later.repeat(l, 0, 7, n -> {
            double r = first * (1 + n * 0.45), inner = n == 0 ? 0 : first * (1 + (n - 1) * 0.45) * 0.5;
            Fx.send(l, Fx.RING, w.color(), r, 11, at.add(0, 0.12, 0));
            List<Vec3> rocks = new ArrayList<>();
            int k = 7 + n * 5;
            for (int i = 0; i < k; i++) {
                double a = (i + n * 0.4) * Math.PI * 2 / k;
                rocks.add(Aim.ground(l, at.add(Math.cos(a) * r * 0.75, 0.6, Math.sin(a) * r * 0.75), 3));
            }
            Fx.send(l, Fx.SPIKES, w.color(), 0.8 + n * 0.15, 14, rocks);
            for (LivingEntity t : Harm.near(p, at.add(0, 0.5, 0), r, x -> Harm.dist(x, at) >= inner)) {
                Harm.share(p, s, p, t, m.num("power", 1), m.text("status", ""));
                Harm.push(t, new Vec3(0, 0.4, 0));
            }
            Hits.dust(l, at, r * 0.45, 60);
            Fx.shake(l, at, 0.9 - n * 0.15);
            Sounds.play(l, at, "slam", 1.1, 1 - n * 0.1);
            return n + 1 < rings;
        });
    }

    /** Asks the server's other mods first, as an ender pearl does. */
    private static boolean teleport(ServerPlayer p, Vec3 to) {
        if (!Config.get(Config.TELEPORT) || p.isPassenger() || !Aim.free(p, to)) return false;
        var e = new EntityTeleportEvent.EnderEntity(p, to.x, to.y, to.z);
        if (NeoForge.EVENT_BUS.post(e).isCanceled()) return false;
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 24, 0.3, 0.6, 0.3, 0.3);
        p.teleportTo(e.getTargetX(), e.getTargetY(), e.getTargetZ());
        p.resetFallDistance();
        l.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 24, 0.3, 0.6, 0.3, 0.3);
        Sounds.play(l, p.position(), "blink", 0.8);
        return true;
    }
    private static void face(ServerPlayer p, LivingEntity t) { p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, t.getBoundingBox().getCenter()); }
    /** A free place beside a foe: behind it first, then around it. */
    private static Vec3 beside(ServerPlayer p, LivingEntity t, float yaw) {
        double r = t.getBbWidth() / 2 + 1.0;
        for (int i = 0; i < 8; i++) {
            Vec3 side = Vec3.directionFromRotation(0, yaw + 180 + (i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * 45);
            for (double y : new double[]{0, 0.6, 1.1, -0.6}) {
                Vec3 at = t.position().add(side.x * r, y, side.z * r);
                if (Aim.free(p, at) && Aim.ground(p.level(), at, 4) != at) return at;
            }
        }
        return null;
    }

    private static boolean riftstep(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        LivingEntity t = Aim.foe(p, m.num("range", 18), 0.96);
        Vec3 from = p.position();
        if (t != null) {
            Vec3 to = beside(p, t, t.getYRot());
            if (to == null || !teleport(p, to)) return false;
            face(p, t);
        } else {
            Vec3 eye = p.getEyePosition(), hit = Aim.wall(p, eye, eye.add(p.getLookAngle().scale(m.num("range", 18) / 2)));
            Vec3 to = hit.subtract(p.getLookAngle().scale(0.8)).add(0, -p.getEyeHeight() * 0.6, 0);
            if (!teleport(p, to) && !teleport(p, to.add(0, 1, 0))) return false;
        }
        ServerLevel l = p.serverLevel();
        Fx.send(l, Fx.BEAM, w.color(), 0.1, 10, from.add(0, 1, 0), p.position().add(0, 1, 0));
        Hits.protect(p, 12, 0.5);
        Later.in(l, 2, () -> { if (holds(p, s)) circle(p, s, w, m.num("radius", 3), m.num("power", 1), "void"); });
        return true;
    }
    static void circle(ServerPlayer p, ItemStack s, Weapon w, double radius, double power, String status) {
        ServerLevel l = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        Net.pose(p, "whirl_quick");
        for (LivingEntity t : Harm.near(p, c, radius)) Harm.share(p, s, p, t, power, status);
        Vec3[] ring = new Vec3[13];
        for (int i = 0; i < 13; i++) ring[i] = c.add(Math.cos(i * Math.PI / 6) * radius * 0.85, 0, Math.sin(i * Math.PI / 6) * radius * 0.85);
        Fx.send(l, Fx.RING, w.color(), radius, 8, c.add(0, -0.1, 0));
        Fx.send(l, Fx.BEAM, w.color(), 0.12, 7, List.of(ring));
        l.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y, c.z, 5, radius * 0.4, 0.1, radius * 0.4, 0);
        Sounds.play(l, c, "spin", 1);
    }

    private static boolean anchor(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        Vec3 look = p.getLookAngle();
        Strike x = Strike.of(p, s, Strike.BLADE, w.color(), 1.5, m.num("power", 1), "soak");
        x.setItem(new ItemStack(s.getItem()));
        x.life = (int) (m.num("range", 20) / 1.15); x.gravity = 0.025; x.drag = m.num("radius", 5);
        x.launch(p.getEyePosition().add(look.scale(0.7)), look.scale(1.25));
        Net.pose(p, "hurl");
        Sounds.play(p.serverLevel(), p.position(), "anchor.throw", 1);
        return true;
    }

    private static boolean meteors(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        Vec3 at = Aim.ground(l, Aim.point(p, m.num("range", 24)).add(0, 0.2, 0), 16);
        double radius = m.num("radius", 4.5);
        int count = m.count("count", 6);
        Fx.send(l, Fx.RING, w.color(), radius, 24, at.add(0, 0.12, 0));
        Later.repeat(l, 6, 4, n -> {
            double a = n * 2.4, r = n == 0 ? 0 : radius * Math.sqrt(n / (double) count) * 0.9;
            Vec3 to = at.add(Math.cos(a) * r, 0, Math.sin(a) * r), from = to.add(-3 + a % 2, 16, -3);
            Strike x = Strike.of(p, s, Strike.ORB, w.color(), 1.1, m.num("power", 0.9), "fire");
            x.life = 40; x.burst = 3; x.floor = to.y + 0.6; // falls past roofs, the way lightning from a weapon does
            x.launch(from, to.subtract(from).normalize().scale(1.2));
            return n + 1 < count;
        });
        Net.pose(p, "raise");
        Sounds.play(l, p.position(), "meteor.call", 1);
        return true;
    }

    private static boolean storm(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        double radius = m.num("radius", 9);
        int turns = m.count("ticks", 120) / 10;
        Later.repeat(l, 0, 10, n -> {
            if (!holds(p, s)) return false;
            var foes = Harm.near(p, p.position().add(0, 1, 0), radius);
            Fx.send(l, Fx.RING, w.color(), 1.6, 9, p.position().add(0, 2.3, 0));
            for (int i = 0; i < Math.min(2, foes.size()); i++) {
                LivingEntity t = foes.get(l.random.nextInt(foes.size()));
                Harm.share(p, s, p, t, m.num("power", 0.5), "");
                Hits.thunder(l, t.position(), w.color());
            }
            if (foes.isEmpty()) {
                double a = l.random.nextDouble() * Math.PI * 2, r = radius * (0.4 + 0.5 * l.random.nextDouble());
                Hits.thunder(l, Aim.ground(l, p.position().add(Math.cos(a) * r, 1, Math.sin(a) * r), 6), w.color());
            }
            return n + 1 < turns;
        });
        Net.pose(p, "raise");
        Sounds.play(l, p.position(), "storm.call", 1);
        return true;
    }

    private static boolean reap(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        var foes = Harm.near(p, p.position().add(0, 1, 0), m.num("range", 12), p::hasLineOfSight).stream().limit(m.count("targets", 6)).toList();
        if (foes.isEmpty()) { p.displayClientMessage(Component.translatable("combine.no_foe"), true); return false; }
        Vec3 home = p.position();
        float yaw = p.getYRot(), pitch = p.getXRot();
        Hits.protect(p, foes.size() * 4 + 10, 0.8);
        Later.repeat(l, 0, 4, n -> {
            if (!holds(p, s)) return false;
            if (n >= foes.size()) {
                if (home.distanceToSqr(p.position()) < 32 * 32) teleport(p, home);
                p.connection.teleport(p.getX(), p.getY(), p.getZ(), yaw, pitch);
                circle(p, s, w, 3, m.num("power", 1) * 0.5, "void");
                return false;
            }
            LivingEntity t = foes.get(n);
            if (!t.isAlive()) return true;
            Vec3 from = p.position(), to = beside(p, t, t.getYRot());
            if (to != null && teleport(p, to)) face(p, t);
            Harm.share(p, s, p, t, m.num("power", 1), "void");
            Vec3 c = t.getBoundingBox().getCenter(), side = Vec3.directionFromRotation(0, p.getYRot() + 90).scale(1.2);
            Fx.send(l, Fx.BEAM, w.color(), 0.1, 10, from.add(0, 1, 0), p.position().add(0, 1, 0));
            Net.pose(p, n % 2 == 0 ? "reap_quick" : "reap_return");
            Sounds.play(l, c, "swing.scythe", 0.9, 1.1);
            Sounds.play(l, c, "impact.scythe", 0.8);
            Fx.send(l, Fx.SLASH, w.color(), 1.7, 8, c.add(side).add(0, 0.8, 0), c.subtract(side).add(0, -0.8, 0));
            return true;
        });
        return true;
    }

    private static boolean converge(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        ServerLevel l = p.serverLevel();
        Vec3 at = Aim.ground(l, Aim.point(p, m.num("range", 24)).add(0, 0.2, 0), 12);
        int count = m.count("count", 18);
        double radius = m.num("radius", 6);
        List<ItemStack> parts = Fusions.blades(w.slots());
        for (int i = 0; i < count; i++) {
            double a = i * Math.PI * 2 / count;
            Vec3 from = at.add(Math.cos(a) * radius, 2.5 + (i % 3) * 1.3, Math.sin(a) * radius);
            Strike x = Strike.of(p, s, Strike.BLADE, w.color(), 1.35, m.num("power", 0.5), i % 3 == 0 ? "fire" : i % 3 == 1 ? "frost" : "void");
            x.setItem(parts.isEmpty() ? s : parts.get(i % parts.size()));
            x.ghost = true; x.wait = 14 + i; x.life = 34 + i; x.pierce = 3;
            Vec3 to = at.add(0, 0.8, 0).subtract(from);
            x.goal = null;
            x.launch(from, to.normalize().scale(1.1));
        }
        Fx.send(l, Fx.RING, w.color(), radius, 26, at.add(0, 0.12, 0));
        Later.in(l, 16 + count + 4, () -> {
            for (LivingEntity t : Harm.near(p, at.add(0, 0.8, 0), radius * 0.7)) Harm.share(p, s, p, t, m.num("power", 0.5) * 3, "stagger");
            Fx.send(l, Fx.BURST, w.color(), radius * 0.8, 14, at.add(0, 1, 0));
            Fx.send(l, Fx.RING, w.color(), radius * 1.2, 14, at.add(0, 0.15, 0));
            Fx.shake(l, at, 1);
            Sounds.play(l, at, "converge.end", 1.3);
        });
        Net.pose(p, "raise");
        Sounds.play(l, at, "converge.call", 1.1);
        return true;
    }

    private Abilities() {}
}
