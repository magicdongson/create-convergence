package dev.convergence.combine;

import dev.convergence.combine.Fusions.Move;
import dev.convergence.combine.Fusions.Weapon;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** A bow whose full draw sends more than its arrow. */
public final class FusedBow extends BowItem implements Fused {
    private final Weapon spec;

    FusedBow(Weapon w) { super(Fused.properties(w.step(), w.durability())); spec = w; }
    @Override public Weapon spec() { return spec; }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectile, ItemStack weapon) {
        arrow.setBaseDamage(arrow.getBaseDamage() + (spec.damage() - 2) * Config.get(Config.WEAPON)); // a plain bow gives 2
        return arrow;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        var r = super.use(level, player, hand);
        if (r.getResult().consumesAction() && player instanceof ServerPlayer p) Sounds.play(p.serverLevel(), p.getEyePosition(), "bow.draw", 0.7);
        return r;
    }
    /** A small light and a chime say when the bow is fully drawn. */
    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (!(user instanceof ServerPlayer p) || getUseDuration(stack, user) - left != 20) return;
        Sounds.play(p.serverLevel(), p.getEyePosition(), "bow.ready", 0.6);
        Fx.send(p.serverLevel(), Fx.FLASH, spec.color(), 0.16, 4, p.getEyePosition().add(p.getLookAngle().scale(1.2)).add(0, -0.12, 0), p.getEyePosition().add(p.getLookAngle().scale(2.2)).add(0, -0.12, 0));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int left) {
        boolean ammo = user instanceof ServerPlayer p && !p.getProjectile(stack).isEmpty();
        float power = getPowerForTime(getUseDuration(stack, user) - left);
        super.releaseUsing(stack, level, user, left);
        if (!ammo || power < 1) return;
        ServerPlayer p = (ServerPlayer) user;
        Move m = spec.shooting();
        Vec3 look = p.getLookAngle(), eye = p.getEyePosition(), side = look.cross(new Vec3(0, 1, 0)).normalize();
        Aim.take(p, 40);
        Sounds.play(p.serverLevel(), eye, "bow.loose", 0.9);
        Sounds.play(p.serverLevel(), eye, "echo", 0.6);
        LivingEntity aim = Aim.foe(p, 40, 0.96);
        int n = m.count("echoes", 2);
        for (int i = 0; i < n; i++) {
            Strike x = Strike.of(p, stack, Strike.BOLT, spec.color(), 0.8, 0, "");
            x.fixed = m.num("echo_power", 4) + EnchantPower.bow(p, stack);
            x.homing = 0.12; x.seek = 12; x.life = 50; x.wait = 2 + i * 2; x.target = aim;
            double a = (i - (n - 1) / 2.0);
            x.launch(eye.add(side.scale(a * 0.5)).add(0, 0.25, 0), look.scale(1.3).add(side.scale(a * 0.4)).add(0, 0.12, 0));
        }
        if (Hits.turn(p, spec.id() + "/beam", m.count("beam_every", 4)))
            beam(p, stack, spec.color(), m.num("beam_range", 24), m.num("beam_power", 10) + EnchantPower.bow(p, stack) * 2, spec.step() > 1, spec.step() == 1);
    }

    /** Hits everything in a line up to the first wall. */
    static void beam(ServerPlayer p, ItemStack weapon, int color, double range, double damage, boolean dispel, boolean sonic) {
        ServerLevel l = p.serverLevel();
        Aim.take(p, range);
        Vec3 eye = p.getEyePosition(), end = Aim.wall(p, eye, eye.add(p.getLookAngle().scale(range)));
        for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(eye, end).inflate(1.5), t -> Harm.foe(p, t))) {
            if (t.getBoundingBox().inflate(0.8).clip(eye, end).isEmpty() && !t.getBoundingBox().inflate(0.8).contains(eye)) continue;
            if (Harm.hurt(p, p, t, damage, "") && dispel) Harm.dispel(t);
        }
        Vec3 from = eye.add(p.getLookAngle().scale(1.2)).add(0, -0.25, 0);
        Fx.send(l, Fx.BEAM, color, sonic ? 0.28 : 0.4, 14, from, end);
        if (sonic) {
            double d = from.distanceTo(end);
            for (int i = 1; i < d; i += 2) { Vec3 q = from.lerp(end, i / d); l.sendParticles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM, q.x, q.y, q.z, 1, 0, 0, 0, 0); }
        } else Fx.send(l, Fx.BURST, color, 1.6, 10, end);
        Fx.shake(l, eye, 0.35);
        Sounds.play(l, eye, sonic ? "beam.echo" : "beam", 1);
    }

    @Override public int getEnchantmentValue() { return 20; }
    @Override public boolean isEnchantable(ItemStack stack) { return stack.getCount() == 1 && !stack.isEnchanted(); }
    @Override public boolean isValidRepairItem(ItemStack stack, ItemStack with) { return with.is(Fusions.stack(spec.repair()).getItem()); }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) { Fused.describe(spec.id(), spec.slots(), List.of(), 2, tooltip); }
}
