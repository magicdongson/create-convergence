package dev.convergence.worldtiers;

import dev.convergence.worldtiers.MoveClock.Phase;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A loaded elite. What has to last is in the mob's own data; the rest starts anew when it is loaded. */
final class Elite {
    /** In the mob's data: which elite it is, whether it is dressed, its guards, and what it does right now ("pour:windup"), which tests read. */
    static final String KIND = "worldtiers:elite", DRESSED = "worldtiers:dressed", GUARDS = "worldtiers:guards", PHASE = "worldtiers:phase";
    /** In a guard's data: whom it guards. In a display's data: that it belongs to an elite. */
    static final String GUARD = "worldtiers:guard", SIGN = "worldtiers:sign";
    /** In the data of a thing that a move put into the world. It lasts as long as its elite is loaded and is never read back from disk. */
    static final String PROP = "worldtiers:prop";

    final Mob mob;
    final Tiers.Kind kind;
    private final List<Moves.Move> moves;
    private final List<UUID> guards = new ArrayList<>();
    private final List<Display> signs = new ArrayList<>();
    private final List<Entity> props = new ArrayList<>();
    /** Ticks its protection stays open: the plates of one, the ring of another. */
    int open;
    /** Of a sign with several blocks, how many are broken. */
    int lost;
    /** A move deals this hit, with its own damage. */
    boolean striking;
    /** Who killed the last of its guards, until a move answers that. */
    LivingEntity mourned;
    private boolean ready, noticed;
    private int shown;

    Elite(Mob mob, Tiers.Kind kind) {
        this.mob = mob;
        this.kind = kind;
        moves = kind.moves().stream().map(Moves::create).toList();
        for (var t : mob.getPersistentData().getList(GUARDS, net.minecraft.nbt.Tag.TAG_INT_ARRAY)) guards.add(NbtUtils.loadUUID(t));
        mob.goalSelector.removeAllGoals(g -> g instanceof RemoveBlockGoal);  // no elite breaks a block, not even a turtle egg
        mob.goalSelector.addGoal(0, new Hold());
    }

    ServerLevel level() { return (ServerLevel) mob.level(); }

    void tick() {
        if (!mob.isAlive() || mob.isRemoved()) return;
        if (!ready) { ready = true; dress(); }
        if (open > 0) open--;
        if (signs.stream().anyMatch(Entity::isRemoved)) { List.copyOf(signs).forEach(this::remove); signs.clear(); hang(); }  // someone removed one
        if (!signs.isEmpty() && shown != broken()) paint();
        for (int i = 0; i < signs.size(); i++) {
            float yaw = kind.sign().ring() > 0 ? Mth.wrapDegrees(mob.tickCount * 4 + i * 360F / signs.size()) : mob.yBodyRot;
            signs.get(i).moveTo(mob.getX(), mob.getY(), mob.getZ(), yaw, 0);
        }
        LivingEntity has = mob.getTarget(), target = has;
        for (var m : moves) target = m.target(this, target);
        if (target != has) mob.setTarget(target);
        if (target == null) noticed = false;
        else if (!noticed) { noticed = true; if (kind.notice() != null) sound(kind.notice(), 1.5F, 0.7F); }
        String doing = "";
        for (var m : moves) {
            m.tick(this, target);
            if (m.phase() != Phase.REST) doing = m.id() + ":" + m.phase().name().toLowerCase(java.util.Locale.ROOT);
        }
        say(doing);
    }

    /** Written as soon as a move goes on, before it does anything: a blow in its first tick is no longer one of the wind-up. */
    void say(String doing) { if (!doing.equals(mob.getPersistentData().getString(PHASE))) mob.getPersistentData().putString(PHASE, doing); }

    /** Another move is under way. */
    boolean busy(Moves.Move with) { return moves.stream().anyMatch(m -> m != with && m.phase() != Phase.REST); }

    boolean winding() { return moves.stream().anyMatch(m -> m.phase() == Phase.WINDUP); }

    /** What is left of a hit against this elite. */
    float shield(DamageSource source, float amount) {
        for (var m : moves) amount = m.hurt(this, source, amount);
        return amount;
    }

    /** Its guards that live, are loaded and stand within this distance. */
    List<Mob> guards(double within) {
        List<Mob> near = new ArrayList<>();
        for (UUID id : guards) if (level().getEntity(id) instanceof Mob m && m.isAlive() && m.distanceToSqr(mob) <= within * within) near.add(m);
        return near;
    }

    /** Its own hit against a player or mob, before the difficulty counts. */
    float hits(float amount) {
        for (var m : moves) amount = m.strikes(this, amount);
        return amount;
    }

    /** Its own hit went through. */
    void landed(LivingEntity victim) { for (var m : moves) m.landed(this, victim); }

    /** A move hurts someone. False if a shield or anything else stopped it. */
    boolean strike(LivingEntity victim, float damage) {
        striking = true;
        try {
            return victim.hurt(level().damageSources().mobAttack(mob), damage);
        } finally {
            striking = false;
        }
    }

    <T extends Moves.Move> T move(Class<T> which) { return moves.stream().filter(which::isInstance).map(which::cast).findFirst().orElse(null); }

    /** Puts a thing into the world that vanishes with the elite. */
    void prop(Entity e) {
        e.getPersistentData().putBoolean(PROP, true);
        level().addFreshEntity(e);
        props.add(e);
    }

    void remove(Entity prop) { props.remove(prop); prop.discard(); }

    // ---- looks ----
    private void dress() {
        var data = mob.getPersistentData();
        if (!data.getBoolean(DRESSED)) {
            data.putBoolean(DRESSED, true);
            attribute(Attributes.MAX_HEALTH, kind.health());
            attribute(Attributes.SCALE, kind.scale());
            mob.refreshDimensions();
            mob.setHealth(mob.getMaxHealth());
            mob.setCustomName(Component.literal(kind.name()));
            kind.equipment().forEach((slot, item) -> { mob.setItemSlot(slot, item.copy()); mob.setDropChance(slot, 0); });
            for (int i = 0; i < kind.guardCount(); i++) {
                if (!(kind.guard().spawn(level(), mob.blockPosition(), MobSpawnType.REINFORCEMENT) instanceof Mob g)) continue;
                g.goalSelector.removeAllGoals(x -> x instanceof RemoveBlockGoal);
                g.getPersistentData().putUUID(GUARD, mob.getUUID());
                guards.add(g.getUUID());
            }
            var list = new ListTag();
            guards.forEach(g -> list.add(NbtUtils.createUUID(g)));
            data.put(GUARDS, list);
        }
        if (kind.sign() == null) return;
        hang();
    }

    private void attribute(net.minecraft.core.Holder<Attribute> which, double value) {
        var a = mob.getAttribute(which);
        if (a != null) a.setBaseValue(value);
    }

    /** Its block displays. They do not ride: some mobs take no damage while anything rides them, and on others a rider was seen tipped over or not at all. */
    private void hang() {
        for (int i = 0; i < Math.max(1, kind.sign().ring()); i++) {
            Display sign = (kind.sign().item() ? EntityType.ITEM_DISPLAY : EntityType.BLOCK_DISPLAY).create(level());
            if (sign == null) return;
            var tag = new CompoundTag();
            tag.putInt("teleport_duration", 2);
            sign.load(sign.saveWithoutId(new CompoundTag()).merge(tag));
            sign.getPersistentData().putBoolean(SIGN, true);
            sign.moveTo(mob.getX(), mob.getY(), mob.getZ(), mob.yBodyRot, 0);
            prop(sign);
            signs.add(sign);
        }
        paint();
    }

    private int broken() { return open > 0 ? signs.size() : Math.min(lost, signs.size()); }

    private void paint() {
        shown = broken();
        var shape = shape(kind.sign().size(), kind.sign().height(), -kind.sign().behind(), kind.sign().turn());
        if (kind.sign().item()) shape.put("translation", floats(0, kind.sign().height(), -kind.sign().behind()));  // an item is drawn around its middle, not from its corner
        // displays have no public setters, so changes go through their save format
        for (int i = 0; i < signs.size(); i++) {
            boolean isOpen = i < shown;
            var tag = signs.get(i).saveWithoutId(new CompoundTag());
            tag.put("transformation", shape);
            var block = isOpen ? kind.sign().open() : kind.sign().closed();
            if (kind.sign().item()) tag.put("item", new ItemStack(block.getBlock()).saveOptional(mob.registryAccess())); else tag.put("block_state", NbtUtils.writeBlockState(block));
            if (isOpen == kind.sign().shineOpen()) tag.put("brightness", brightness()); else tag.remove("brightness");
            signs.get(i).load(tag);
        }
    }

    /** Where a display's block is drawn, counted from its middle, and tipped about that middle by degrees around the side axis. */
    static CompoundTag shape(float[] size, float up, float along, float tip) {
        var turn = new Quaternionf().rotateX((float) Math.toRadians(tip));
        var corner = turn.transform(new Vector3f(size[0] / 2, size[1] / 2, size[2] / 2));
        var shape = new CompoundTag();
        shape.put("translation", floats(-corner.x, up - corner.y, along - corner.z));
        shape.put("scale", floats(size));
        shape.put("left_rotation", floats(turn.x, turn.y, turn.z, turn.w));
        shape.put("right_rotation", floats(0, 0, 0, 1));
        return shape;
    }

    /** Full light, wherever it is. */
    static CompoundTag brightness() {
        var light = new CompoundTag();
        light.putInt("sky", 15);
        light.putInt("block", 15);
        return light;
    }

    private static ListTag floats(float... v) {
        var l = new ListTag();
        for (float f : v) l.add(FloatTag.valueOf(f));
        return l;
    }

    /** The mob left the world or was unloaded. When it is loaded again it gets a new sign. */
    void gone() {
        List.copyOf(props).forEach(this::remove);
    }

    void sound(SoundEvent s, float volume, float pitch) { level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), s, mob.getSoundSource(), volume, pitch); }

    void particle(ParticleOptions p, Vec3 at) { level().sendParticles(p, at.x, at.y, at.z, 1, 0.05, 0.02, 0.05, 0); }

    void face(Vec3 way) {
        float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    /** Its own mind rests during a wind-up, so it can be read, and while a move moves it. */
    private final class Hold extends Goal {
        Hold() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }
        @Override public boolean canUse() { return moves.stream().anyMatch(Moves.Move::still); }
        @Override public void start() { mob.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() { mob.getNavigation().stop(); }
    }

    static BlockPos[] around(BlockPos p, int far) { return new BlockPos[]{p, p.north(far), p.south(far), p.east(far), p.west(far)}; }
}
