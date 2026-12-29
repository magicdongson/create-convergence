package dev.convergence.combine;

import dev.convergence.combine.Fusions.Move;
import dev.convergence.combine.Fusions.Weapon;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** A gun without ammunition: it fires while the button is held and must cool down when it gets too hot. */
public final class FusedGun extends Item implements Fused {
    private final Weapon spec;

    FusedGun(Weapon w) { super(Fused.properties(w.step(), w.durability())); spec = w; }
    @Override public Weapon spec() { return spec; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(s);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(s);
    }
    @Override public int getUseDuration(ItemStack s, LivingEntity e) { return 72000; }
    @Override public UseAnim getUseAnimation(ItemStack s) { return UseAnim.NONE; } // the arms are posed by the client half

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack s, int left) {
        Move m = spec.shooting();
        int used = getUseDuration(s, user) - left;
        if (!(user instanceof ServerPlayer p) || used % m.count("every", 5) != 0) return;
        fire(p, s, m);
        int heat = s.getOrDefault(Combine.CHARGE.get(), 0) + 1;
        if (heat < m.count("heat", 20)) { s.set(Combine.CHARGE.get(), heat); return; }
        s.remove(Combine.CHARGE.get());
        p.stopUsingItem();
        p.getCooldowns().addCooldown(this, (int) (60 * Config.get(Config.COOLDOWN)));
        vent(p, s, m.num("vent", 0));
    }

    private void fire(ServerPlayer p, ItemStack s, Move m) {
        ServerLevel l = p.serverLevel();
        Aim.take(p, m.num("range", 40)); // also an animal, when the crosshair is right on it
        Vec3 look = p.getLookAngle(), side = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 muzzle = p.getEyePosition().add(look.scale(1.1)).add(side.scale(0.3)).add(0, -0.22, 0);
        Vec3 aim = Aim.wall(p, p.getEyePosition(), p.getEyePosition().add(look.scale(40))).subtract(muzzle).normalize();
        double speed = m.num("speed", 2.5), by = Config.get(Config.WEAPON), flash = 1;
        if (m.count("scatter_every", 0) > 0 && Hits.turn(p, spec.id() + "/scatter", m.count("scatter_every", 8))) {
            for (int i = 0; i < m.count("scatter", 6); i++) {
                Strike x = bolt(p, s, m.num("bolt", 5) * m.num("scatter_power", 0.6) * by, 0.45, 10);
                x.launch(muzzle, spread(p, aim, 0.16).scale(speed));
            }
            flash = 1.8;
            Sounds.play(l, muzzle, "shot.scatter", 0.9);
        } else if (m.count("rocket_every", 0) > 0 && Hits.turn(p, spec.id() + "/rocket", m.count("rocket_every", 10))) {
            Strike x = Strike.of(p, s, Strike.ORB, spec.color(), 0.7, 0, "fire");
            x.fixed = m.num("rocket", 12) * by; x.burst = 3; x.homing = 0.2; x.seek = 14; x.life = 60; x.target = Aim.foe(p, 48, 0.94);
            x.launch(muzzle, aim.scale(1.2));
            flash = 1.6;
            Sounds.play(l, muzzle, "shot.rocket", 1);
        } else if (m.count("beam_every", 0) > 0 && Hits.turn(p, spec.id() + "/beam", m.count("beam_every", 15))) {
            flash = 2;
            FusedBow.beam(p, s, spec.color(), m.num("beam_range", 50), m.num("beam", 30) * by, true, false);
        } else {
            Strike x = bolt(p, s, m.num("bolt", 5) * by, 0.6, (int) (m.num("range", 40) / speed));
            if (m.data().has("homing")) { x.homing = 0.16; x.seek = 9; x.target = Aim.foe(p, 48, 0.97); x.pierce = 1; }
            x.straight = true;
            x.launch(muzzle, spread(p, aim, 0.012).scale(speed));
            Sounds.play(l, muzzle, "shot." + spec.id(), 0.6);
        }
        Fx.send(l, Fx.FLASH, spec.color(), 0.32 * flash, 2, muzzle, muzzle.add(aim));
        l.sendParticles(p, ParticleTypes.SMOKE, true, muzzle.x, muzzle.y, muzzle.z, 1, 0.02, 0.02, 0.02, 0.01);
        if (s.isDamageableItem()) s.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }
    private Strike bolt(ServerPlayer p, ItemStack s, double damage, double size, int life) {
        Strike x = Strike.of(p, s, Strike.BOLT, spec.color(), size, 0, "");
        x.fixed = damage; x.life = Math.max(4, life);
        return x;
    }
    private static Vec3 spread(ServerPlayer p, Vec3 v, double by) {
        var r = p.getRandom();
        return v.add(r.nextGaussian() * by, r.nextGaussian() * by, r.nextGaussian() * by).normalize();
    }
    private void vent(ServerPlayer p, ItemStack s, double damage) {
        ServerLevel l = p.serverLevel();
        Vec3 c = p.position().add(0, 1, 0);
        l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + 0.2, c.z, 10, 0.3, 0.2, 0.3, 0.02);
        Sounds.play(l, c, damage > 0 ? "vent.blast" : "vent", 0.9);
        if (damage <= 0) return;
        Fx.shake(l, c, 0.5);
        for (LivingEntity t : Harm.near(p, c, 4)) {
            Harm.hurt(p, p, t, damage, "stagger");
            Harm.push(t, t.position().subtract(p.position()).normalize().scale(0.8));
        }
        Fx.send(l, Fx.RING, spec.color(), 4, 11, p.position().add(0, 0.6, 0));
        Fx.send(l, Fx.BURST, spec.color(), 3, 9, c);
    }

    /** Cools while it rests. */
    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int slot, boolean selected) {
        if (level.isClientSide || level.getGameTime() % 4 != 0 || e instanceof LivingEntity x && x.isUsingItem() && x.getUseItem() == s) return;
        int heat = s.getOrDefault(Combine.CHARGE.get(), 0);
        if (heat > 1) s.set(Combine.CHARGE.get(), heat - 1); else if (heat == 1) s.remove(Combine.CHARGE.get());
    }
    @Override public boolean isBarVisible(ItemStack s) { return s.has(Combine.CHARGE.get()) || super.isBarVisible(s); }
    @Override public int getBarWidth(ItemStack s) { int h = s.getOrDefault(Combine.CHARGE.get(), 0); return h > 0 ? Math.min(13, Math.round(13F * h / spec.shooting().count("heat", 20))) : super.getBarWidth(s); }
    @Override public int getBarColor(ItemStack s) { return s.has(Combine.CHARGE.get()) ? 0xE0702C : super.getBarColor(s); }
    @Override public boolean canContinueUsing(ItemStack old, ItemStack now) { return old.is(now.getItem()); } // the heat changes while it fires
    @Override public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slotChanged) { return slotChanged || !old.is(now.getItem()); }

    @Override public int getEnchantmentValue() { return 18; }
    @Override public boolean isEnchantable(ItemStack stack) { return stack.getCount() == 1 && !stack.isEnchanted(); }
    @Override public boolean isValidRepairItem(ItemStack stack, ItemStack with) { return with.is(Fusions.stack(spec.repair()).getItem()); }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Fused.describe(spec.id(), spec.slots(), List.of(), 2, tooltip);
        tooltip.add(Component.translatable("combine.bolt", net.minecraft.world.item.component.ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(spec.shooting().num("bolt", 5) * Config.get(Config.WEAPON))).withStyle(net.minecraft.ChatFormatting.DARK_GREEN));
    }
}
