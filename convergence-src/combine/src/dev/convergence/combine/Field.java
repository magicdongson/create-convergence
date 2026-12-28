package dev.convergence.combine;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Something that stays for a while: blades around the player, or a whirl on the ground. Never saved. */
public final class Field extends Entity {
    public static final int ORBIT = 0, VORTEX = 1;
    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Field.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Field.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COUNT = SynchedEntityData.defineId(Field.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(Field.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(Field.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(Field.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(Field.class, EntityDataSerializers.ITEM_STACK);

    private ServerPlayer owner;
    private ItemStack weapon = ItemStack.EMPTY;
    private double power;
    private String status = "";
    double end;

    public Field(EntityType<? extends Field> type, Level level) { super(type, level); noPhysics = true; }

    static Field of(ServerPlayer owner, ItemStack weapon, int look, int color, double radius, int life, double power, String status) {
        Field f = new Field(Combine.FIELD.get(), owner.level());
        f.owner = owner; f.weapon = weapon; f.power = power; f.status = status;
        f.entityData.set(LOOK, look); f.entityData.set(COLOR, color); f.entityData.set(RADIUS, (float) radius); f.entityData.set(OWNER, owner.getId()); f.entityData.set(LIFE, life);
        f.moveTo(owner.getX(), owner.getY(), owner.getZ());
        return f;
    }
    void setCount(int n) { entityData.set(COUNT, n); }
    void setItem(ItemStack s) { entityData.set(ITEM, s.copyWithCount(1)); }

    public int look() { return entityData.get(LOOK); }
    public int color() { return entityData.get(COLOR); }
    public int count() { return entityData.get(COUNT); }
    public int life() { return entityData.get(LIFE); }
    public float radius() { return entityData.get(RADIUS); }
    public ItemStack item() { return entityData.get(ITEM); }
    public Entity ownerEntity() { return level().getEntity(entityData.get(OWNER)); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(LOOK, 0).define(COLOR, 0xFFFFFF).define(COUNT, 0).define(OWNER, 0).define(LIFE, 100).define(RADIUS, 2F).define(ITEM, ItemStack.EMPTY);
    }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}

    @Override
    public void tick() {
        super.tick();
        float r = radius();
        if (level().isClientSide) {
            if (look() == VORTEX) for (int i = 0; i < 3; i++) {
                double a = random.nextDouble() * Math.PI * 2, d = r * (0.3 + 0.7 * random.nextDouble());
                level().addParticle(color() == 0x6A8FD0 ? ParticleTypes.SPLASH : ParticleTypes.CLOUD, getX() + Math.cos(a) * d, getY() + 0.2 + random.nextDouble() * 1.5, getZ() + Math.sin(a) * d, -Math.sin(a) * 0.25, 0.08, Math.cos(a) * 0.25);
            }
            return;
        }
        if (owner == null || !owner.isAlive() || owner.isRemoved() || owner.level() != level() || tickCount > life() + 2) { discard(); return; }
        ServerLevel l = (ServerLevel) level();
        if (look() == ORBIT) {
            if (!owner.getMainHandItem().is(weapon.getItem())) { discard(); return; }
            setPos(owner.position());
            if (tickCount % 8 == 0) for (LivingEntity t : Harm.near(owner, position().add(0, 1, 0), r + 0.6)) Harm.share(owner, weapon, this, t, power, status);
            if (tickCount % 12 == 0) Hits.sound(l, position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.35F, 1.2F);
            return;
        }
        Vec3 c = position().add(0, 0.6, 0);
        boolean hurt = tickCount % 10 == 0;
        for (LivingEntity t : Harm.near(owner, c, r)) {
            Vec3 in = c.subtract(t.position()), flat = new Vec3(in.x, 0, in.z);
            double d = flat.length();
            if (d > 0.4) {
                Vec3 n = flat.scale(1 / d);
                Harm.push(t, n.scale(0.09).add(new Vec3(-n.z, 0, n.x).scale(0.07)).add(0, t.onGround() ? 0.03 : 0, 0));
            }
            if (hurt) Harm.share(owner, weapon, this, t, power, status);
        }
        if (tickCount % 14 == 0) Hits.sound(l, c, status.equals("soak") ? SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE : SoundEvents.BREEZE_IDLE_GROUND, 0.9F, 0.8F);
        if (tickCount >= life()) {
            for (LivingEntity t : Harm.near(owner, c, r)) {
                Harm.share(owner, weapon, this, t, end, status);
                Harm.push(t, t.position().subtract(c).normalize().scale(0.5).add(0, 0.45, 0));
            }
            Fx.send(l, Fx.BURST, color(), r * 0.9, 12, c);
            Fx.send(l, Fx.RING, color(), r * 1.2, 12, position().add(0, 0.12, 0));
            l.sendParticles(status.equals("soak") ? ParticleTypes.SPLASH : ParticleTypes.CLOUD, c.x, c.y, c.z, 60, r * 0.4, 0.4, r * 0.4, 0.25);
            Hits.sound(l, c, status.equals("soak") ? SoundEvents.GENERIC_SPLASH : SoundEvents.WIND_CHARGE_BURST.value(), 1.0F, 0.7F);
            discard();
        }
    }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 96 * 96; }
}
