package dev.convergence.worldtiers;

import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** Hexbound Cantor: weapons break its wards, then spells reach it. It trades places with its dead. */
final class CantorMoves {
    private CantorMoves() {}

    static Moves.Move create(String id, JsonObject o) {
        return switch (id) { case "wards" -> new Wards(o); case "exchange" -> new Exchange(o); default -> null; };
    }

    /** While one bone is whole, spells do nothing. Every hit with a weapon breaks one. They grow back some time after the last one broke. */
    static final class Wards extends Moves.Move {
        private final int count, back;
        private int since;

        Wards(JsonObject o) { count = GsonHelper.getAsInt(o, "count"); back = GsonHelper.getAsInt(o, "back"); }

        @Override String id() { return "wards"; }

        /** Iron's Spells and Ars Nouveau fill NeoForge's tag, Thaumaturge does not. */
        private static boolean spell(DamageSource s) {
            return s.is(Tags.DamageTypes.IS_MAGIC) || s.typeHolder().unwrapKey().filter(k -> k.isFor(Registries.DAMAGE_TYPE) && k.location().getNamespace().equals("thaumaturge")).isPresent();
        }

        @Override void tick(Elite e, LivingEntity target) {
            if (e.lost == 0 || ++since < back) return;
            e.lost = 0;
            e.sound(SoundEvents.SKELETON_AMBIENT, 1.5F, 0.6F);
        }

        @Override float hurt(Elite e, DamageSource source, float amount) {
            if (e.lost >= count || source.getEntity() == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
            if (spell(source)) {
                e.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.5F, 0.6F);
                e.particle(ParticleTypes.ENCHANTED_HIT, e.mob.getEyePosition());
                return 0;
            }
            e.lost++;
            since = 0;
            e.sound(SoundEvents.BONE_BLOCK_BREAK, 1.5F, 0.8F);
            return amount;
        }
    }

    /** One of its dead glows, then the two change places. */
    static final class Exchange extends Moves.Timed {
        private final double range;
        private Mob with;

        Exchange(JsonObject o) { super(o); range = GsonHelper.getAsDouble(o, "range"); }

        @Override String id() { return "exchange"; }
        @Override boolean ready(Elite e, LivingEntity t) { return e.mob.distanceToSqr(t) < range * range && !e.guards(range).isEmpty(); }

        @Override void begin(Elite e, LivingEntity t) {
            List<Mob> dead = e.guards(range);
            with = dead.get(e.mob.getRandom().nextInt(dead.size()));
            with.addEffect(new MobEffectInstance(MobEffects.GLOWING, windup + 10, 0, false, false));
            e.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 0.8F);
        }

        @Override void warn(Elite e, int tick) {
            if (tick % 3 != 0) return;
            e.particle(ParticleTypes.SOUL, e.mob.position().add(0, 0.3, 0));
            e.particle(ParticleTypes.SOUL, with.position().add(0, 0.3, 0));
        }

        @Override void act(Elite e, int tick) {
            if (tick != 0 || !with.isAlive() || with.level() != e.level()) return;
            Vec3 here = e.mob.position(), there = with.position();
            if (!Moves.room(e, e.mob, there) || !Moves.room(e, with, here)) return;
            e.mob.teleportTo(there.x, there.y, there.z);
            with.teleportTo(here.x, here.y, here.z);
            e.sound(SoundEvents.ENDERMAN_TELEPORT, 1.5F, 0.6F);
        }
    }
}
