package dev.convergence.flavorbuffs;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Eating again while a buff is still active adds the time of the food to it, up to stackTime (2x) of what that food gives.
 * The level never rises, and a buff that already lasts longer is left alone.
 * It covers everything a meal hands out, whichever mod does it: from the first bite to the end of the meal every good effect
 * is compared with what the player had before (LivingEntityMixin). So a food that gives an effect twice does not count twice.
 */
public final class Stacking {
    private static final Map<LivingEntity, Map<Holder<MobEffect>, MobEffectInstance>> MEALS = new WeakHashMap<>();

    /** A meal starts: remember what the player has. */
    public static void begin(LivingEntity who) {
        if (!(who instanceof ServerPlayer) || !FlavorBuffs.config.enabled || FlavorBuffs.config.stackTime <= 1) return;
        Map<Holder<MobEffect>, MobEffectInstance> had = new HashMap<>();
        for (MobEffectInstance e : who.getActiveEffects()) had.put(e.getEffect(), new MobEffectInstance(e));
        MEALS.put(who, had);
    }

    public static void end(LivingEntity who) { if (who instanceof ServerPlayer) MEALS.remove(who); }

    /** What a player really gets when something gives them an effect. */
    public static MobEffectInstance served(LivingEntity who, MobEffectInstance e) {
        var had = who instanceof ServerPlayer ? MEALS.get(who) : null;
        if (had == null || !buff(e)) return e;
        MobEffectInstance old = had.get(e.getEffect());
        if (old == null || old.getAmplifier() != e.getAmplifier() || old.isInfiniteDuration() || e.isInfiniteDuration()) return e;
        long most = Math.round(e.getDuration() * FlavorBuffs.config.stackTime);
        int ticks = (int) Math.max(old.getDuration(), Math.min((long) old.getDuration() + e.getDuration(), most));
        return new MobEffectInstance(e.getEffect(), ticks, e.getAmplifier(), e.isAmbient(), e.isVisible(), e.showIcon());
    }

    /** Good effects and the markers of the infusions; not the warmth or cold of a meal, which is the body's temperature. */
    private static boolean buff(MobEffectInstance e) {
        MobEffect m = e.getEffect().value();
        var id = BuiltInRegistries.MOB_EFFECT.getKey(m);
        if (m.isInstantenous() || id == null || id.getPath().matches("(hot|cold)_(food|drink)")) return false;
        return m.getCategory() == MobEffectCategory.BENEFICIAL || id.getNamespace().equals(FlavorBuffs.MODID) && m.getCategory() == MobEffectCategory.NEUTRAL;
    }

    /** The food's own effects, handed out by the game while the food is still in the hand: this is where its infusion counts. */
    public static MobEffectInstance infused(LivingEntity who, MobEffectInstance e) {
        return who instanceof ServerPlayer && FlavorBuffs.config.enabled ? Infusion.on(e, Infusions.on(who.getUseItem())) : e;
    }

    private Stacking() {}
}
