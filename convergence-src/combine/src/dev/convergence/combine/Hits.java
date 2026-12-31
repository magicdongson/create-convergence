package dev.convergence.combine;

import dev.convergence.combine.Fusions.Move;
import dev.convergence.combine.Fusions.Weapon;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/** What a combined weapon does by itself on swings, hits and kills. Server only. */
final class Hits {
    /** What a player's swings add up to. */
    private static final class Fighter { final Set<LivingEntity> struck = new HashSet<>(); long swungAt = -1; boolean spent; final Map<String, Integer> counts = new HashMap<>(); long guardUntil, softUntil; double guard; int element; }
    private static final Map<UUID, Fighter> FIGHTERS = new HashMap<>();
    private record Mark(int stacks, long until) {}
    private static final Map<LivingEntity, Map<String, Mark>> MARKS = new WeakHashMap<>();

    private static final ResourceLocation BLEEDING = ResourceLocation.fromNamespaceAndPath("legendary_monsters", "bleeding");

    private static Fighter fighter(Player p) { return FIGHTERS.computeIfAbsent(p.getUUID(), u -> new Fighter()); }
    static void left(PlayerEvent.PlayerLoggedOutEvent e) { FIGHTERS.remove(e.getEntity().getUUID()); }

    static Weapon weapon(ItemStack s) { return s.getItem() instanceof Fused f ? f.spec() : null; }

    /** Every n-th time, counted for each weapon and effect. */
    static boolean turn(Player p, String what, int every) {
        if (every <= 1) return true;
        var c = fighter(p).counts;
        int n = c.merge(what, 1, Integer::sum);
        if (n < every) return false;
        c.put(what, 0);
        return true;
    }

    // ------------------------------------------------------------ swings
    static void attack(AttackEntityEvent e) {
        if (e.isCanceled() || !(e.getEntity() instanceof ServerPlayer p)) return;
        Weapon w = weapon(p.getMainHandItem());
        if (w == null || w.shooting() != null || p.getAttackStrengthScale(0.5F) < 0.8F) return;
        Fighter f = fighter(p);
        long now = p.level().getGameTime();
        boolean first = f.swungAt != now;
        if (first) { f.struck.clear(); f.spent = false; }
        f.swungAt = now;
        if (e.getTarget() instanceof LivingEntity t) f.struck.add(t);
        // Better Combat strikes several foes in one go: this event comes for each of them, the swing was one
        if (first) swing(p, p.getMainHandItem(), w);
    }
    static void air(ServerPlayer p, boolean offhand) {
        ItemStack s = offhand ? p.getOffhandItem() : p.getMainHandItem();
        Weapon w = weapon(s);
        if (w == null || w.shooting() != null || p.isSpectator() || p.getAttackStrengthScale(0.5F) < 0.8F) return;
        p.resetAttackStrengthTicker();
        swing(p, s, w);
    }
    /** How many swings and how many blows with effects there were: the test game reads them. */
    static int swings, landed;

    private static void swing(ServerPlayer p, ItemStack s, Weapon w) {
        swings++;
        Aim.take(p, 14); // so that a wave also hurts the animal it is sent at
        for (Move m : w.effects()) {
            if (!m.swing() || !turn(p, w.id() + "/" + m.kind(), m.count("every", 1))) continue;
            switch (m.kind()) {
                case "wave" -> wave(p, s, w, m);
                case "ghosts" -> ghosts(p, s, w, m);
                default -> {}
            }
        }
    }
    private static void wave(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        Vec3 look = p.getLookAngle();
        Strike x = Strike.of(p, s, Strike.WAVE, w.color(), 1.1 + 0.35 * w.step(), m.num("power", 0.5), m.text("status", ""));
        double speed = 0.9;
        x.pierce = m.count("pierce", 3);
        x.life = (int) (m.num("range", 9) / speed);
        x.launch(p.getEyePosition().add(look.scale(0.8)).add(0, -0.35, 0), look.scale(speed));
        x.setRoll(p.getRandom().nextFloat() * 50 - 25);
        Sounds.play(p.serverLevel(), p.position(), "wave", 0.7);
        if (m.text("status", "").equals("fire")) Sounds.play(p.serverLevel(), p.position(), "fissure.fire", 0.35, 1.2);
    }
    /** The blades a weapon was made of fly out in curves and meet where the player looks. */
    private static void ghosts(ServerPlayer p, ItemStack s, Weapon w, Move m) {
        Vec3 look = p.getLookAngle(), eye = p.getEyePosition();
        LivingEntity aim = Aim.foe(p, 22, 0.90);
        Vec3 side = look.cross(new Vec3(0, 1, 0)).normalize();
        if (side.lengthSqr() < 0.5) side = new Vec3(1, 0, 0);
        List<ItemStack> parts = Fusions.blades(w.slots());
        int n = m.count("count", 3);
        for (int i = 0; i < n; i++) {
            Strike x = Strike.of(p, s, Strike.BLADE, w.color(), 0.65, m.num("power", 0.3), "");
            x.setItem(parts.isEmpty() ? s : parts.get(p.getRandom().nextInt(parts.size())));
            x.pierce = 2; x.life = 26; x.ghost = true;
            x.homing = 0.24; x.target = aim;
            x.goal = eye.add(look.scale(14));
            double a = (i - (n - 1) / 2.0) * 1.1 + (p.getRandom().nextDouble() - 0.5) * 0.4;
            Vec3 out = look.scale(0.75).add(side.scale(a)).add(0, p.getRandom().nextDouble() * 0.5 - 0.1, 0);
            x.launch(eye.add(look.scale(1.3)).add(side.scale(a * 0.9)).add(0, -0.35, 0), out.normalize().scale(0.95));
        }
        Sounds.play(p.serverLevel(), eye, "ghosts", 0.45);
    }

    // ------------------------------------------------------------ hits
    static void dealt(LivingDamageEvent.Post e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getSource().getDirectEntity() != p || !e.getSource().is(DamageTypes.PLAYER_ATTACK) || e.getNewDamage() <= 0) return;
        ItemStack s = p.getMainHandItem();
        Weapon w = weapon(s);
        Fighter f = fighter(p);
        LivingEntity t = e.getEntity();
        if (w == null || f.spent || f.swungAt != p.level().getGameTime() || !f.struck.contains(t)) return;
        landed++;
        f.spent = true; // the first one hurt gets the effects of the swing, once
        float dealt = e.getNewDamage();
        for (Move m : w.effects()) if (m.kind().equals("leech")) leech(p, dealt, m);
        Later.in(p.serverLevel(), 0, () -> { if (p.isAlive()) hit(p, s, w, t); }); // not inside the hit itself
    }
    static void leech(ServerPlayer p, float dealt, Move m) {
        double heal = Math.min(dealt * m.num("share", 0.05), m.num("cap", 1)) * Config.get(Config.LEECH);
        if (heal > 0 && p.getHealth() < p.getMaxHealth()) p.heal((float) heal);
    }

    private static void hit(ServerPlayer p, ItemStack s, Weapon w, LivingEntity t) {
        ServerLevel level = p.serverLevel();
        Vec3 at = t.getBoundingBox().getCenter();
        for (Move m : w.effects()) {
            if (m.swing() || m.kill() || m.kind().equals("leech") || !turn(p, w.id() + "/" + m.kind(), m.count("every", 1))) continue;
            double power = m.num("power", 0.5);
            switch (m.kind()) {
                case "blades" -> blades(p, s, w, t, m.count("count", 2), power);
                case "mark" -> mark(p, s, w, t, m);
                case "chain" -> chain(p, s, w, t, m.count("jumps", 3), m.num("range", 6), power);
                case "erupt" -> erupt(p, s, w, t.position(), m.num("radius", 3), power, m.text("status", ""), t);
                case "bolt" -> bolt(p, s, w, t, power);
                case "pull" -> { if (t.isAlive() && p.distanceTo(t) > 2.2) Harm.pull(t, p.position(), m.num("strength", 0.5)); }
                case "dispel" -> { if (t.isAlive()) Harm.dispel(t); }
                case "store" -> s.set(Combine.CHARGE.get(), Math.min(m.count("max", 10), s.getOrDefault(Combine.CHARGE.get(), 0) + 1));
                case "status" -> BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(m.text("effect", "minecraft:wither")))
                        .ifPresent(x -> { if (t.isAlive()) t.addEffect(new MobEffectInstance(x, m.count("ticks", 60), m.count("level", 0)), p); });
                case "cycle" -> cycle(p, s, w, t, m);
                default -> {}
            }
        }
        Sounds.play(level, at, impact(w), 0.8);
        Fx.send(level, Fx.HIT, w.color(), (w.damage() >= 14 ? 1.25 : 0.95) + 0.15 * w.step(), 6, at, at.add(p.getLookAngle()));
        if (w.kind().equals("hammer") || w.kind().equals("anchor")) Fx.shake(level, at, 0.25);
    }

    static void blades(ServerPlayer p, ItemStack s, Weapon w, LivingEntity t, int count, double power) {
        Vec3 look = p.getLookAngle(), side = look.cross(new Vec3(0, 1, 0)).normalize();
        for (int i = 0; i < count; i++) {
            Strike x = Strike.of(p, s, Strike.BLADE, w.color(), 0.75, power, w.id().equals("soulwinter") ? "frost" : "");
            x.setItem(new ItemStack(s.getItem())); x.ghost = true;
            x.homing = 0.3; x.target = t; x.life = 40; x.wait = 4 + i * 3;
            double a = count == 1 ? 0 : (i / (count - 1.0) - 0.5) * 2;
            x.launch(p.getEyePosition().add(side.scale(a * 1.1)).add(0, 0.7 - Math.abs(a) * 0.35, 0).subtract(look.scale(0.3)), look.scale(0.9).add(side.scale(a * 0.25)));
        }
        Sounds.play(p.serverLevel(), p.position(), "ghosts", 0.6, 0.85);
    }

    private static void mark(ServerPlayer p, ItemStack s, Weapon w, LivingEntity t, Move m) {
        ServerLevel level = p.serverLevel();
        String kind = m.text("kind", "bleed");
        Vec3 at = t.getBoundingBox().getCenter();
        var own = MARKS.computeIfAbsent(t, x -> new HashMap<>());
        long now = level.getGameTime();
        Mark old = own.get(kind);
        int n = (old == null || old.until < now ? 0 : old.stacks) + 1, full = m.count("stacks", 4);
        switch (kind) {
            case "ember" -> { t.igniteForSeconds(3); level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 3 + n * 2, 0.3, 0.4, 0.3, 0.02); }
            case "chill" -> { Harm.status(t, "frost", p); level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 3 + n * 2, 0.3, 0.4, 0.3, 0.02); }
            default -> {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), at.x, at.y, at.z, 2 + n * 2, 0.25, 0.35, 0.25, 0.05);
                // the pack's one bleeding (mod `classes` says what it does), as long as the mark lasts
                if (t.isAlive()) BuiltInRegistries.MOB_EFFECT.getHolder(BLEEDING).ifPresent(x -> t.addEffect(new MobEffectInstance(x, 120, 0), p));
            }
        }
        if (n < full) { own.put(kind, new Mark(n, now + 120)); return; }
        own.remove(kind);
        double radius = m.num("radius", 0), power = m.num("power", 1);
        if (kind.equals("chill")) Harm.status(t, "freeze", p);
        if (radius <= 0) Harm.share(p, s, p, t, power, "");
        else for (LivingEntity x : Harm.near(p, at, radius)) Harm.share(p, s, p, x, power, kind.equals("ember") ? "fire" : "frost");
        switch (kind) {
            case "ember" -> {
                Fx.send(level, Fx.BURST, w.color(), radius, 9, at);
                level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 10, 0.4, 0.4, 0.4, 0.1);
                Sounds.play(level, at, "ember", 0.9);
            }
            case "chill" -> {
                Fx.send(level, Fx.BURST, w.color(), radius, 9, at);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), at.x, at.y, at.z, 26, 0.5, 0.6, 0.5, 0.2);
                Sounds.play(level, at, "chill", 0.9);
            }
            default -> {
                Vec3 side = p.getLookAngle().cross(new Vec3(0, 1, 0)).normalize().scale(0.9);
                Fx.send(level, Fx.SLASH, 0xC0392F, 1.6, 7, at.add(side).add(0, 0.7, 0), at.subtract(side).add(0, -0.7, 0));
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), at.x, at.y, at.z, 24, 0.35, 0.5, 0.35, 0.15);
                Sounds.play(level, at, "bleed", 0.9);
            }
        }
    }

    static void chain(ServerPlayer p, ItemStack s, Weapon w, LivingEntity from, int jumps, double range, double power) {
        Set<LivingEntity> seen = new HashSet<>(Set.of(from));
        List<Vec3> way = new ArrayList<>(List.of(from.getBoundingBox().getCenter()));
        LivingEntity at = from;
        for (int i = 0; i < jumps; i++) {
            LivingEntity last = at;
            var next = Harm.near(p, last.getBoundingBox().getCenter(), range, t -> !seen.contains(t) && last.hasLineOfSight(t));
            if (next.isEmpty()) break;
            at = next.getFirst();
            seen.add(at);
            way.add(at.getBoundingBox().getCenter());
            Harm.share(p, s, p, at, power, "");
        }
        if (way.size() == 1) { // nobody else near: the spark goes back into the target
            Harm.share(p, s, p, from, power * 0.5, "");
            way.add(way.getFirst().add(0, from.getBbHeight() * 0.7 + 0.4, 0));
        }
        Fx.send(p.serverLevel(), Fx.ARC, w.color(), 0.09, 8, way);
        Sounds.play(p.serverLevel(), way.getFirst(), "chain", 0.6);
    }

    static void erupt(ServerPlayer p, ItemStack s, Weapon w, Vec3 at, double radius, double power, String status, LivingEntity first) {
        ServerLevel level = p.serverLevel();
        Vec3 ground = Aim.ground(level, at, 3);
        for (LivingEntity t : Harm.near(p, ground.add(0, 0.5, 0), radius)) {
            Harm.share(p, s, p, t, t == first ? power * 0.6 : power, status);
            if (status.equals("soak") && t != first) Harm.push(t, t.position().subtract(at).normalize().scale(0.4).add(0, 0.2, 0));
        }
        if (status.equals("soak")) {
            Fx.send(level, Fx.RING, w.color(), radius, 10, ground.add(0, 0.15, 0));
            level.sendParticles(ParticleTypes.SPLASH, ground.x, ground.y + 0.4, ground.z, 40, radius * 0.4, 0.2, radius * 0.4, 0.2);
            Sounds.play(level, ground, "splash", 0.8);
        } else {
            List<Vec3> spikes = new ArrayList<>();
            for (int i = 0; i < 9; i++) {
                double a = i * Math.PI * 2 / 8, r = i == 8 ? 0 : radius * (0.45 + 0.35 * p.getRandom().nextDouble());
                spikes.add(Aim.ground(level, ground.add(Math.cos(a) * r, 0.6, Math.sin(a) * r), 3));
            }
            Fx.send(level, Fx.SPIKES, w.color(), 1.0, 16, spikes);
            dust(level, ground, radius * 0.5, 30);
            Sounds.play(level, ground, "roots", 0.9);
        }
    }

    static void bolt(ServerPlayer p, ItemStack s, Weapon w, LivingEntity t, double power) {
        Vec3 foot = t.position();
        for (LivingEntity x : Harm.near(p, foot.add(0, 0.5, 0), 2)) Harm.share(p, s, p, x, power, "");
        thunder(p.serverLevel(), foot, w.color());
    }
    static void thunder(ServerLevel level, Vec3 foot, int color) {
        Fx.send(level, Fx.ARC, color, 0.2, 9, foot, foot.add(level.random.nextDouble() * 2 - 1, 6, level.random.nextDouble() * 2 - 1), foot.add(level.random.nextDouble() * 4 - 2, 14, level.random.nextDouble() * 4 - 2));
        Fx.send(level, Fx.RING, color, 1.8, 7, foot.add(0, 0.1, 0));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, foot.x, foot.y + 0.4, foot.z, 14, 0.5, 0.3, 0.5, 0.3);
        Sounds.play(level, foot, "thunder", 0.7);
    }

    private static final int[] ELEMENTS = {0xF09040, 0x9CDDEB, 0xB9D8F5, 0x9A6FD8};
    private static void cycle(ServerPlayer p, ItemStack s, Weapon w, LivingEntity t, Move m) {
        Fighter f = fighter(p);
        int e = f.element++ & 3;
        double radius = m.num("radius", 4), power = m.num("power", 0.8);
        Vec3 at = t.getBoundingBox().getCenter();
        ServerLevel level = p.serverLevel();
        if (e == 2) { chain(p, s, w, t, 5, 8, power * 0.6); thunder(level, t.position(), ELEMENTS[e]); Harm.share(p, s, p, t, power, ""); return; }
        for (LivingEntity x : Harm.near(p, at, radius)) Harm.share(p, s, p, x, power, e == 0 ? "fire" : e == 1 ? "freeze" : "void");
        Fx.send(level, Fx.BURST, ELEMENTS[e], radius, 10, at);
        level.sendParticles(e == 0 ? ParticleTypes.FLAME : e == 1 ? ParticleTypes.SNOWFLAKE : ParticleTypes.PORTAL, at.x, at.y, at.z, 30, 0.6, 0.6, 0.6, 0.12);
        Sounds.play(level, at, e == 0 ? "ember" : e == 1 ? "chill" : "void", 0.9);
    }

    // ------------------------------------------------------------ kills
    static void killed(LivingDeathEvent e) {
        if (e.isCanceled() || !(e.getSource().getEntity() instanceof ServerPlayer p) || e.getEntity() == p) return;
        ItemStack s = p.getMainHandItem();
        Weapon w = weapon(s);
        if (w == null) return;
        LivingEntity t = e.getEntity();
        for (Move m : w.effects()) {
            if (!m.kill()) continue;
            switch (m.kind()) {
                case "heal" -> p.heal((float) (m.num("amount", 2) * Config.get(Config.LEECH)));
                case "refresh" -> p.getCooldowns().removeCooldown(s.getItem());
                case "burst" -> {
                    if (e.getSource().getDirectEntity() instanceof Strike) break; // shards do not breed shards
                    Vec3 at = t.getBoundingBox().getCenter();
                    int n = m.count("count", 6);
                    Later.in(p.serverLevel(), 1, () -> {
                        for (int i = 0; i < n; i++) {
                            Strike x = Strike.of(p, s, Strike.BOLT, w.color(), 0.55, m.num("power", 0.4), "");
                            double a = i * Math.PI * 2 / n;
                            x.life = 24; x.homing = 0.18; x.wait = 0; x.seek = 7;
                            x.launch(at, new Vec3(Math.cos(a) * 0.45, 0.28, Math.sin(a) * 0.45));
                        }
                        Sounds.play(p.serverLevel(), at, "shards", 0.9);
                    });
                }
                default -> {}
            }
        }
    }

    // ------------------------------------------------------------ protection while an ability runs
    /** Takes this share off every hit for a while. */
    static void protect(ServerPlayer p, int ticks, double share) { Fighter f = fighter(p); f.guard = share; f.guardUntil = p.level().getGameTime() + ticks; }
    static void soften(ServerPlayer p, int ticks) { fighter(p).softUntil = p.level().getGameTime() + ticks; }
    static void guard(LivingIncomingDamageEvent e) {
        // a sweep, or a slip of the hand, does not hurt the own pets
        if (e.getEntity() instanceof net.minecraft.world.entity.OwnableEntity pet && e.getSource().getEntity() instanceof Player o && o.getUUID().equals(pet.getOwnerUUID())
                && weapon(o.getMainHandItem()) != null && e.getSource().isDirect()) { e.setCanceled(true); return; }
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Fighter f = FIGHTERS.get(p.getUUID());
        if (f != null && f.guardUntil >= p.level().getGameTime()) e.setAmount((float) (e.getAmount() * (1 - f.guard)));
    }
    static void fall(LivingFallEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Fighter f = FIGHTERS.get(p.getUUID());
        if (f != null && f.softUntil >= p.level().getGameTime()) e.setCanceled(true);
    }

    /** The damage factor of the config, also in the tooltip. */
    static void attributes(ItemAttributeModifierEvent e) {
        double by = Config.get(Config.WEAPON);
        Weapon w = weapon(e.getItemStack());
        if (by == 1 || w == null || w.shooting() != null) return;
        e.replaceModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, w.damage() * by - 1, AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND);
    }

    // ------------------------------------------------------------ small things
    private static String impact(Weapon w) {
        return "impact." + switch (w.kind()) { case "axe" -> "bone"; case "sword" -> w.speed() < 1.4 ? "heavy" : "blade"; default -> w.kind(); };
    }
    /** Dust of the block that lies there. */
    static void dust(ServerLevel l, Vec3 ground, double spread, int n) {
        var b = l.getBlockState(net.minecraft.core.BlockPos.containing(ground.x, ground.y - 0.2, ground.z));
        if (!b.isAir()) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), ground.x, ground.y + 0.2, ground.z, n, spread, 0.15, spread, 0.15);
    }

    private Hits() {}
}
