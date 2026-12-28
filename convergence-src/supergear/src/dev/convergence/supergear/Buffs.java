package dev.convergence.supergear;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The full set's one big effect. It does nothing by itself: next to it the wearer has every good effect of every mod for real, because mods ask
 * the player for their own effects. Those are its parts. They have no icon and no particles, and Nexus lists them when the big one is clicked,
 * each with a switch.
 */
public final class Buffs {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, SuperGear.ID);
    static final DeferredHolder<MobEffect, MobEffect> ALL = EFFECTS.register("convergence", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xA98BFF) {});
    /** How often lost parts come back and instant effects, such as Saturation, are given again. */
    private static final int BEAT = 100;
    /** Always at level I: more of these makes walking hard to control. */
    private static final Set<String> GENTLE = Set.of("minecraft:speed", "minecraft:jump_boost", "occultism:step_height");

    private Buffs() {}

    static void register(IEventBus mod) { EFFECTS.register(mod); }

    /** Potions, beacons and the helmet's night vision never look like this, so nothing else has to be remembered about a part. */
    static boolean part(MobEffectInstance e) { return e.isInfiniteDuration() && hidden(e); }

    /** Not worth a line in a list of effects: the parts, and the helmet's night vision. */
    public static boolean hidden(MobEffectInstance e) { return e.isAmbient() && !e.isVisible() && !e.showIcon(); }

    /** One good effect in the wearer's list. */
    public record Buff(Holder<MobEffect> effect, int amplifier, boolean on) {}

    /** Client: what this player switched, as the server last said. */
    static Set<String> switchedHere = Set.of();

    private static List<Object> madeFrom = List.of();
    private static List<Buff> here = List.of();

    /** Client: every effect the player can switch, whether it is on or off. The same list again until a switch or the config changes, as a screen asks every frame. */
    public static List<Buff> here() {
        List<Object> from = List.of(switchedHere, Config.get(Config.NEVER), Config.get(Config.OFF_AT_FIRST), Config.get(Config.BUFF_LEVEL), Config.get(Config.FLIGHT), Config.get(Config.NIGHT_VISION));
        if (!from.equals(madeFrom)) { here = List.copyOf(list(switchedHere)); madeFrom = from; }
        return here;
    }

    /** Client: switches one effect. */
    public static void toggle(Holder<MobEffect> effect) {
        String id = effect.getRegisteredName();
        switchedHere = flipped(switchedHere, id); // shown at once, the server answers with its own list
        PacketDistributor.sendToServer(new Net.Toggle(id));
    }

    static Set<String> flipped(Set<String> switched, String id) {
        var s = new HashSet<>(switched);
        if (!s.remove(id)) s.add(id);
        return Set.copyOf(s);
    }

    /** switched: the effects that are not as the config has them at first. */
    static List<Buff> list(Set<String> switched) {
        var never = Config.get(Config.NEVER);
        var off = Config.get(Config.OFF_AT_FIRST);
        int level = Config.get(Config.BUFF_LEVEL) - 1;
        List<Buff> l = new ArrayList<>();
        for (Holder<MobEffect> h : BuiltInRegistries.MOB_EFFECT.holders().toList()) {
            String id = h.getRegisteredName();
            if (h.value().getCategory() != MobEffectCategory.BENEFICIAL || h.is(ALL.getKey()) || never.contains(id)) continue;
            if (id.equals("ars_nouveau:flight") && !Config.get(Config.FLIGHT) || h.is(MobEffects.NIGHT_VISION) && !Config.get(Config.NIGHT_VISION)) continue;
            l.add(new Buff(h, GENTLE.contains(id) || h.is(MobEffects.NIGHT_VISION) ? 0 : level, off.contains(id) == switched.contains(id)));
        }
        return l;
    }

    static void update(Player p, boolean on, Set<String> switched) {
        if (!on) { if (p.hasEffect(ALL)) stop(p); return; }
        boolean fresh = !p.hasEffect(ALL);
        if (!fresh && p.tickCount % BEAT != 0) return;
        if (fresh) p.addEffect(new MobEffectInstance(ALL, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
        for (Buff b : list(switched)) give(p, b);
    }

    private static void give(Player p, Buff b) {
        if (!b.on || b.effect.is(MobEffects.NIGHT_VISION)) return; // that one comes from the helmet
        if (b.effect.value().isInstantenous()) b.effect.value().applyInstantenousEffect(null, null, p, b.amplifier, 1);
        else if (!p.hasEffect(b.effect)) p.addEffect(new MobEffectInstance(b.effect, MobEffectInstance.INFINITE_DURATION, b.amplifier, true, false, false));
    }

    /** Server: brings one effect in line after it was switched. Nothing happens for an effect that cannot be switched. */
    static void switched(Player p, String id, Set<String> switched) {
        if (!p.hasEffect(ALL)) return;
        for (Buff b : list(switched)) {
            if (!b.effect.getRegisteredName().equals(id)) continue;
            var now = p.getEffect(b.effect);
            if (b.on) give(p, b);
            else if (now != null && part(now)) p.removeEffect(b.effect);
        }
    }

    static boolean known(String id) { return list(Set.of()).stream().anyMatch(b -> b.effect.getRegisteredName().equals(id)); }

    /** Also run now and then without the set: a part can hide below a stronger potion and come out when that ends. */
    static void stop(Player p) {
        List<Holder<MobEffect>> gone = new ArrayList<>();
        for (var e : p.getActiveEffects()) if (part(e) || e.is(ALL)) gone.add(e.getEffect());
        gone.forEach(p::removeEffect);
    }
}
