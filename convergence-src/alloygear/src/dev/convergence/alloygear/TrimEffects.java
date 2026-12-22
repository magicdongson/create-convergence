package dev.convergence.alloygear;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.EnderManAngerEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.TreeSet;

/**
 * Trim material effects. Each trimmed armour piece adds attribute modifiers for its material's effects, worth
 * base x effect weight x slot weight x armour tier; event handlers read this mod's own attributes for the effects
 * that are not plain stats. See DESIGN.md section 4.
 */
final class TrimEffects {
    static final ResourceLocation PATINA_ID = AlloyGear.rl("trim_patina");
    private static final ThreadLocal<Boolean> ARCING = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> SHORTENING = ThreadLocal.withInitial(() -> false);

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(TrimEffects::modifiers);
        bus.addListener(TrimEffects::incoming);
        bus.addListener(TrimEffects::afterArmour);
        bus.addListener(TrimEffects::crit);
        bus.addListener(TrimEffects::xp);
        bus.addListener(TrimEffects::death);
        bus.addListener(TrimEffects::armourWear);
        bus.addListener(TrimEffects::enderman);
        bus.addListener(TrimEffects::effectApplicable);
        bus.addListener(TrimEffects::tick);
        bus.addListener(TrimEffects::started);
    }

    // ---------------------------------------------------------------- the per-piece modifiers
    private static void modifiers(ItemAttributeModifierEvent e) {
        ItemStack stack = e.getItemStack();
        if (!(stack.getItem() instanceof ArmorItem armour)) return;
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim == null) return;
        var key = trim.material().unwrapKey();
        if (key.isEmpty()) return;
        Map<String, Double> fx = TrimData.effectsOf(key.get().location());
        if (fx.isEmpty()) return;
        EquipmentSlot slot = armour.getType().getSlot();
        double share = TrimData.slotWeight(slot) * TrimData.tier(stack.getItem());
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(slot);
        for (var en : fx.entrySet()) {
            TrimData.Effect effect = TrimData.EFFECTS.get(en.getKey());
            if (effect == null) continue;
            double s = share * en.getValue();
            int i = 0;
            for (TrimData.AttrPart p : effect.attrs) {
                int n = i++;
                TrimData.attribute(p.attribute()).ifPresent(h -> e.addModifier(h,
                        new AttributeModifier(AlloyGear.rl("trim/" + effect.key + "/" + n + "/" + slot.getName()), p.base() * s, p.op()), group));
            }
            if (effect.holder != null)
                e.addModifier(effect.holder, new AttributeModifier(AlloyGear.rl("trim/" + effect.key + "/" + slot.getName()), effect.custom * s,
                        AttributeModifier.Operation.ADD_VALUE), group);
        }
    }

    /** Total of one of this mod's trim attributes on an entity, capped. 0 for entities without it. */
    static double v(Entity entity, String key) {
        if (!(entity instanceof LivingEntity le)) return 0;
        TrimData.Effect fx = TrimData.EFFECTS.get(key);
        if (fx == null || fx.holder == null) return 0;
        AttributeInstance a = le.getAttribute(fx.holder);
        return a == null ? 0 : Math.min(fx.cap, a.getValue());
    }

    static boolean melee(DamageSource s) {
        return s.getEntity() != null && s.getEntity() == s.getDirectEntity() && !s.is(DamageTypeTags.IS_PROJECTILE);
    }

    // ---------------------------------------------------------------- damage
    private static void incoming(LivingIncomingDamageEvent e) {
        LivingEntity self = e.getEntity();
        DamageSource src = e.getSource();
        Entity attacker = src.getEntity();
        float amount = e.getAmount();
        // defence: the wearer
        if (self instanceof Player) {
            double g = v(self, "grounding");
            if (g > 0 && electric(src)) {
                amount *= (float) (1 - g);
                self.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
            }
            double f = v(self, "fire_ward");
            if (f > 0 && src.is(DamageTypeTags.IS_FIRE)) amount *= (float) (1 - f);
            double d = v(self, "deflect");
            if (d > 0 && (src.is(DamageTypeTags.IS_PROJECTILE) || src.getDirectEntity() instanceof Projectile)) amount *= (float) (1 - d);
            double b = v(self, "blast_ward");
            if (b > 0 && src.is(DamageTypeTags.IS_EXPLOSION)) amount *= (float) (1 - b);
            double gw = v(self, "grave_ward");
            if (gw > 0 && attacker instanceof LivingEntity le && le.getType().is(EntityTypeTags.UNDEAD)) amount *= (float) (1 - gw);
            double sw = v(self, "shadow_ward");
            if (sw > 0 && self.level().getMaxLocalRawBrightness(self.blockPosition()) < 7) amount *= (float) (1 - sw);
            if (melee(src) && attacker instanceof LivingEntity le) {
                double ev = v(self, "evasion");
                if (ev > 0 && self.getRandom().nextDouble() < ev) {
                    e.setCanceled(true);
                    self.level().playSound(null, self.blockPosition(), net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, self.getSoundSource(), 0.5f, 1.6f);
                    return;
                }
                double ir = v(self, "irradiated");
                if (ir > 0) le.addEffect(new MobEffectInstance(MobEffects.POISON, (int) (ir * 20), 0), self);
                double mo = v(self, "molten");
                if (mo > 0) le.igniteForTicks((int) (mo * 20));
            }
        }
        // offence: the attacker
        if (attacker instanceof Player p && !ARCING.get()) {
            double sm = v(p, "smite");
            if (sm > 0 && self.getType().is(EntityTypeTags.UNDEAD)) amount *= (float) (1 + sm);
            double nm = v(p, "nether_might");
            if (nm > 0 && melee(src) && p.level().dimension() == Level.NETHER) amount *= (float) (1 + nm);
            if (melee(src)) {
                double ig = v(p, "ignite");
                if (ig > 0) self.igniteForTicks((int) (ig * 20));
                double wt = v(p, "wither_touch");
                if (wt > 0) self.addEffect(new MobEffectInstance(MobEffects.WITHER, (int) (wt * 20), 0), p);
                double arc = v(p, "arc");
                if (arc > 0 && p.getRandom().nextDouble() < arc) arc(p, self);
            }
        }
        e.setAmount(amount);
    }

    private static boolean electric(DamageSource s) {
        if (s.is(DamageTypeTags.IS_LIGHTNING)) return true;
        String id = s.typeHolder().unwrapKey().map(k -> k.location().toString()).orElse("");
        return id.contains("shock") || id.contains("electr") || id.contains("tesla") || id.contains("lightning");
    }

    private static void arc(Player p, LivingEntity hit) {
        AABB box = hit.getBoundingBox().inflate(4);
        LivingEntity next = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity le : hit.level().getEntitiesOfClass(LivingEntity.class, box, x -> x != hit && x != p && x instanceof Enemy && x.isAlive())) {
            double d = le.distanceToSqr(hit);
            if (d < best) { best = d; next = le; }
        }
        if (next == null) return;
        ARCING.set(true);
        try {
            next.hurt(p.damageSources().indirectMagic(p, p), 3f);
        } finally {
            ARCING.set(false);
        }
        if (hit.level() instanceof ServerLevel sl)
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, next.getX(), next.getY(0.5), next.getZ(), 8, 0.2, 0.3, 0.2, 0.1);
    }

    /** Leech heals from the damage that actually landed. */
    private static void afterArmour(LivingDamageEvent.Post e) {
        if (e.getSource().getEntity() instanceof Player p && melee(e.getSource())) {
            double l = v(p, "leech");
            if (l > 0 && e.getNewDamage() > 0) p.heal((float) (e.getNewDamage() * l));
        }
    }

    private static void crit(CriticalHitEvent e) {
        double c = v(e.getEntity(), "precision");
        if (c > 0 && e.isCriticalHit()) e.setDamageMultiplier((float) (e.getDamageMultiplier() * (1 + c)));
    }

    private static void xp(LivingExperienceDropEvent e) {
        Player p = e.getAttackingPlayer();
        double m = v(p, "midas");
        if (m > 0) e.setDroppedExperience((int) Math.round(e.getDroppedExperience() * (1 + m)));
    }

    private static void death(LivingDeathEvent e) {
        LivingEntity self = e.getEntity();
        if (self instanceof Player p && !p.level().isClientSide) {
            double ls = v(p, "last_stand");
            long now = p.level().getGameTime();
            long ready = p.getPersistentData().getLong("alloygear_last_stand");
            if (ls > 0 && now >= ready) {
                e.setCanceled(true);
                p.setHealth(1f);
                p.removeAllEffects();
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 4));
                p.getPersistentData().putLong("alloygear_last_stand", now + (long) (12000 / ls));
                p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.TOTEM_USE, p.getSoundSource(), 0.6f, 0.7f);
                return;
            }
        }
        if (e.getSource().getEntity() instanceof Player killer) {
            double br = v(killer, "bloodrush");
            if (br > 0) killer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (int) (br * 20), 0));
        }
    }

    private static void armourWear(ArmorHurtEvent e) {
        double z = v(e.getEntity(), "galvanised");
        double steel = AlloyBonuses.pieces(e.getEntity(), "steel") >= 2 ? 0.25 : 0;
        double skip = 1 - (1 - z) * (1 - steel);
        if (skip <= 0) return;
        RandomSource r = e.getEntity().getRandom();
        for (EquipmentSlot s : e.getArmorMap().keySet()) if (r.nextDouble() < skip) e.setNewDamage(s, 0);
    }

    private static void enderman(EnderManAngerEvent e) {
        double c = v(e.getPlayer(), "ender_calm");
        if (c > 0 && e.getPlayer().getRandom().nextDouble() < c) e.setCanceled(true);
    }

    /** Lead shortens poison and wither; aeternium's 2-piece blocks levitation. */
    private static void effectApplicable(MobEffectEvent.Applicable e) {
        LivingEntity self = e.getEntity();
        MobEffectInstance inst = e.getEffectInstance();
        Holder<MobEffect> fx = inst.getEffect();
        if (fx.is(MobEffects.LEVITATION) && AlloyBonuses.pieces(self, "aeternium") >= 2) {
            e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            return;
        }
        if (SHORTENING.get() || !(fx.is(MobEffects.POISON) || fx.is(MobEffects.WITHER))) return;
        double l = v(self, "leaden");
        if (l <= 0 || inst.isInfiniteDuration()) return;
        e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        int dur = Math.max(1, (int) (inst.getDuration() * (1 - l)));
        SHORTENING.set(true);
        try {
            self.addEffect(new MobEffectInstance(fx, dur, inst.getAmplifier(), inst.isAmbient(), inst.isVisible(), inst.showIcon()), e.getEffectSource());
        } finally {
            SHORTENING.set(false);
        }
    }

    // ---------------------------------------------------------------- timed effects
    private static void tick(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (p.level().isClientSide) return;
        long t = p.level().getGameTime() + p.getId();
        if (t % 10 == 0) {
            // patina: armour while wet
            double pa = v(p, "patina");
            AttributeInstance armour = p.getAttribute(Attributes.ARMOR);
            if (armour != null) {
                if (pa > 0 && p.isInWaterOrRain()) armour.addOrUpdateTransientModifier(new AttributeModifier(PATINA_ID, pa, AttributeModifier.Operation.ADD_VALUE));
                else armour.removeModifier(PATINA_ID);
            }
            double th = v(p, "thermostat");
            if (th > 0 && p.getTicksFrozen() > 0) p.setTicksFrozen(Math.max(0, p.getTicksFrozen() - (int) Math.round(th * 10)));
            double f = v(p, "fire_ward");
            if (f > 0 && p.getRemainingFireTicks() > 0) p.setRemainingFireTicks(Math.max(0, p.getRemainingFireTicks() - (int) Math.round(f * 12)));
        }
        if (t % 5 == 0) {
            double mg = v(p, "magnet");
            if (mg > 0 && !p.isSpectator()) {
                for (ItemEntity it : p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(mg), i -> !i.hasPickUpDelay() && i.isAlive())) {
                    Vec3 to = p.position().add(0, 0.5, 0).subtract(it.position());
                    it.setDeltaMovement(to.normalize().scale(0.35));
                }
            }
        }
        if (t % 80 == 0) {
            double ss = v(p, "spirit_sight");
            if (ss > 0) for (LivingEntity le : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(ss), x -> x instanceof Enemy && x.isAlive()))
                le.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
        }
        if (t % 20 == 0) {
            // everlasting: each piece trimmed with it repairs itself, faster on higher-tier armour
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack s = p.getItemBySlot(slot);
                if (!s.isDamaged()) continue;
                ArmorTrim trim = s.get(DataComponents.TRIM);
                if (trim == null) continue;
                Double w = trim.material().unwrapKey().map(k -> TrimData.effectsOf(k.location()).get("everlasting")).orElse(null);
                if (w != null && p.getRandom().nextDouble() < TrimData.tier(s.getItem()) * w / 20.0) s.setDamageValue(s.getDamageValue() - 1);
            }
        }
    }

    /** Start-up audit: armour using the fallback tier and trim materials without an effect. */
    private static void started(ServerStartedEvent e) {
        TreeSet<String> fallback = new TreeSet<>();
        for (var item : BuiltInRegistries.ITEM) if (item instanceof ArmorItem) {
            TrimData.tier(item);
            if (TrimData.FALLBACK.containsKey(item)) fallback.add(BuiltInRegistries.ITEM.getKey(item) + "=" + String.format("%.2f", TrimData.tier(item)));
        }
        TreeSet<String> missing = new TreeSet<>();
        e.getServer().registryAccess().registryOrThrow(Registries.TRIM_MATERIAL).keySet().forEach(k -> {
            if (TrimData.effectsOf(k).isEmpty()) missing.add(k.toString());
        });
        AlloyGear.LOG.info("Trim effects: {} materials with effects; armour on the fallback tier: {}", TrimData.MATERIALS.size(), fallback.isEmpty() ? "none" : fallback);
        if (!missing.isEmpty()) AlloyGear.LOG.warn("Trim materials without an effect: {}", missing);
    }

    private TrimEffects() {}
}
