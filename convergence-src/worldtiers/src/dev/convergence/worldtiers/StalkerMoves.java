package dev.convergence.worldtiers;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Rift Stalker: two anchors heal it and carry it about until both are broken. */
final class StalkerMoves {
    private StalkerMoves() {}

    static Moves.Move create(String id, JsonObject o) {
        return switch (id) { case "anchors" -> new Anchors(o); case "leap" -> new Leap(o); case "trade" -> new Trade(o); default -> null; };
    }

    /** What is seen, and the box that can be hit. */
    private record Anchor(Display seen, Interaction box) {
        Vec3 at() { return box.position(); }
        void move(Vec3 to) { seen.teleportTo(to.x, to.y, to.z); box.teleportTo(to.x, to.y, to.z); }
    }

    /** They stand to its sides as soon as it fights, on firm ground only. One blow breaks one, for good. */
    static final class Anchors extends Moves.Move {
        private static final String BROKEN = "worldtiers:anchors_broken";
        private static final int COUNT = 2, FORGET = 200;
        private static final float SIZE = 1;
        private static final DustParticleOptions LINE = new DustParticleOptions(new Vector3f(0.7F, 0.35F, 0.95F), 1);
        private final double away;
        private final float heal;
        private final net.minecraft.world.level.block.state.BlockState block;
        final List<Anchor> whole = new ArrayList<>();
        private boolean placed;
        private int idle;

        Anchors(JsonObject o) {
            away = GsonHelper.getAsDouble(o, "away");
            heal = GsonHelper.getAsFloat(o, "heal");
            String id = GsonHelper.getAsString(o, "block");
            block = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalArgumentException("nothing is called " + id)).defaultBlockState();
        }

        @Override String id() { return "anchors"; }

        @Override void tick(Elite e, LivingEntity target) {
            e.lost = e.mob.getPersistentData().getInt(BROKEN);
            idle = target == null ? idle + 1 : 0;
            if (placed && idle > FORGET) { for (Anchor a : List.copyOf(whole)) take(e, a); placed = false; }
            if (!placed && target != null && e.mob.onGround()) place(e, target);
            for (Anchor a : List.copyOf(whole)) {
                if (a.box.isRemoved()) take(e, a);  // its chunk went to sleep: gone for this fight, but not broken
                else if (a.box.getLastAttacker() != null) broken(e, a);
            }
            if (whole.isEmpty() || e.mob.tickCount % 5 != 0) return;
            for (Anchor a : whole) Moves.line(e, LINE, a.at().add(0, SIZE / 2, 0), e.mob.position().add(0, e.mob.getBbHeight() / 2, 0), 1);
            if (e.mob.tickCount % 20 == 0) e.mob.heal(heal * whole.size());
        }

        private void place(Elite e, LivingEntity t) {
            placed = true;
            Vec3 to = t.position().subtract(e.mob.position()).multiply(1, 0, 1).normalize(), side = new Vec3(-to.z, 0, to.x);
            for (int i = e.lost; i < COUNT; i++) {
                Vec3 spot = null;
                for (double d = away; d >= 3 && spot == null; d--) {
                    Vec3 at = Moves.ground(e, e.mob.position().add(side.scale(i % 2 == 0 ? d : -d)));
                    if (at != null && Moves.room(e, e.mob, at)) spot = at;
                }
                if (spot != null) put(e, spot);
                else e.mob.getPersistentData().putInt(BROKEN, e.mob.getPersistentData().getInt(BROKEN) + 1);  // no place for it, so one less to break
            }
        }

        private void put(Elite e, Vec3 at) {
            Display seen = EntityType.BLOCK_DISPLAY.create(e.level());
            Interaction box = EntityType.INTERACTION.create(e.level());
            if (seen == null || box == null) return;
            var tag = new CompoundTag();
            tag.put("transformation", Elite.shape(new float[]{SIZE, SIZE, SIZE}, SIZE / 2, 0, 0));
            tag.put("block_state", NbtUtils.writeBlockState(block));
            tag.put("brightness", Elite.brightness());
            seen.load(seen.saveWithoutId(new CompoundTag()).merge(tag));
            var size = new CompoundTag();
            size.putFloat("width", SIZE + 0.2F);
            size.putFloat("height", SIZE + 0.2F);
            size.putBoolean("response", true);
            box.load(box.saveWithoutId(new CompoundTag()).merge(size));
            seen.moveTo(at.x, at.y, at.z, 0, 0);
            box.moveTo(at.x, at.y, at.z, 0, 0);
            e.prop(seen);
            e.prop(box);
            whole.add(new Anchor(seen, box));
            e.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHORUS_FLOWER_GROW, e.mob.getSoundSource(), 1.5F, 0.6F);
        }

        private void take(Elite e, Anchor a) { whole.remove(a); e.remove(a.seen); e.remove(a.box); }

        private void broken(Elite e, Anchor a) {
            take(e, a);
            e.mob.getPersistentData().putInt(BROKEN, e.mob.getPersistentData().getInt(BROKEN) + 1);
            e.level().playSound(null, a.at().x, a.at().y, a.at().z, SoundEvents.CHORUS_FLOWER_DEATH, e.mob.getSoundSource(), 2, 0.8F);
            Moves.circle(e, ParticleTypes.REVERSE_PORTAL, a.at().add(0, 0.5, 0), 0.8, 16);
        }

        /** One of them, or null. */
        Anchor any(Elite e) { return whole.isEmpty() ? null : whole.get(e.mob.getRandom().nextInt(whole.size())); }
    }

    /** It jumps to an anchor, which sparks before. */
    static final class Leap extends Moves.Timed {
        private Anchor to;
        Leap(JsonObject o) { super(o); }
        @Override String id() { return "leap"; }
        @Override boolean ready(Elite e, LivingEntity t) { var a = e.move(Anchors.class); return a != null && !a.whole.isEmpty(); }
        @Override void begin(Elite e, LivingEntity t) { to = e.move(Anchors.class).any(e); e.sound(SoundEvents.ENDERMAN_STARE, 1, 1.4F); }
        @Override void warn(Elite e, int tick) { if (tick % 3 == 0) Moves.circle(e, ParticleTypes.PORTAL, to.at().add(0, 0.8, 0), 0.9, 10); }

        @Override void act(Elite e, int tick) {
            if (tick != 0 || !e.move(Anchors.class).whole.contains(to) || !Moves.room(e, e.mob, to.at())) return;
            e.mob.teleportTo(to.at().x, to.at().y, to.at().z);
            e.sound(SoundEvents.ENDERMAN_TELEPORT, 1.5F, 0.8F);
        }
    }

    /** Its bite sends the bitten to an anchor, and the anchor comes to where they stood. An anchor always stands on firm ground, so nobody lands over the void. */
    static final class Trade extends Moves.Move {
        private final int rest;
        private int wait;
        Trade(JsonObject o) { rest = GsonHelper.getAsInt(o, "rest"); }
        @Override String id() { return "trade"; }
        @Override void tick(Elite e, LivingEntity target) { if (wait > 0) wait--; }

        @Override void landed(Elite e, LivingEntity victim) {
            var anchors = e.move(Anchors.class);
            Anchor a = anchors == null ? null : anchors.any(e);
            if (a == null || wait > 0 || !victim.isAlive()) return;
            Vec3 here = Moves.ground(e, victim.position()), there = Moves.ground(e, a.at());
            if (here == null || there == null || !Moves.room(e, victim, there)) return;
            wait = rest;
            victim.stopRiding();
            victim.teleportTo(there.x, there.y, there.z);
            victim.fallDistance = 0;
            a.move(here);
            e.sound(SoundEvents.CHORUS_FRUIT_TELEPORT, 1.5F, 0.8F);
        }
    }
}
