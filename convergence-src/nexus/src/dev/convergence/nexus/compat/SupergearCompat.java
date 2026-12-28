package dev.convergence.nexus.compat;

import dev.convergence.supergear.Buffs;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

/** Client: the Convergence Armor's one big effect and the good effects it is made of. */
public final class SupergearCompat {
    private SupergearCompat() {}

    private static final boolean ON = ModList.get().isLoaded("supergear");
    private static final ResourceLocation BIG = ResourceLocation.fromNamespaceAndPath("supergear", "convergence");

    public record Buff(Holder<MobEffect> effect, int amplifier, boolean on) {
        public MobEffectInstance shown() { return new MobEffectInstance(effect, 1, amplifier); }
    }

    public static boolean isBig(MobEffectInstance e) { return e.getEffect().is(BIG); }

    /** The player's big effect, or null. */
    public static MobEffectInstance big(Player p) { return ON ? p.getActiveEffects().stream().filter(SupergearCompat::isBig).findFirst().orElse(null) : null; }

    /** All effects a player is shown: the big one first and in place of its parts. */
    public static List<MobEffectInstance> shown(Player p) {
        if (big(p) == null) return List.copyOf(p.getActiveEffects());
        return p.getActiveEffects().stream().filter(e -> !Impl.hidden(e)).sorted(Comparator.comparing(e -> !isBig(e))).toList();
    }

    /** Everything the big effect can hold, by name. */
    public static List<Buff> buffs() { return Impl.buffs(); }

    public static void toggle(Buff b) { Impl.toggle(b); }

    private static final class Impl {
        static boolean hidden(MobEffectInstance e) { return Buffs.hidden(e); }
        private static List<Buffs.Buff> from;
        private static String language;
        private static List<Buff> sorted;

        /** Sorted again only when Supergear hands out another list, or the names are in another language. */
        static List<Buff> buffs() {
            List<Buffs.Buff> now = Buffs.here();
            String lang = net.minecraft.client.Minecraft.getInstance().getLanguageManager().getSelected();
            if (now != from || !lang.equals(language)) { sorted = sort(now); from = now; language = lang; }
            return sorted;
        }
        private static List<Buff> sort(List<Buffs.Buff> l) {
            return l.stream().map(b -> new Buff(b.effect(), b.amplifier(), b.on())).sorted(Comparator.comparing(b -> b.effect.value().getDisplayName().getString())).toList();
        }
        static void toggle(Buff b) { Buffs.toggle(b.effect); }
    }
}
