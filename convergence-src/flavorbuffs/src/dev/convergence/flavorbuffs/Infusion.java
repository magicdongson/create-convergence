package dev.convergence.flavorbuffs;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a reagent does to a food it is crafted with, read from flavorbuffs_infusions.json (written by tools/infusions.py).
 * last and level change the food's own effects, gives comes on top. Some have a price: once the marker effect of the same
 * name runs out, after and special follow.
 */
record Infusion(String id, List<TagKey<Item>> reagents, double last, int level, int colour, String gives, int lasts, String after, String special) {
    static final Map<String, Infusion> ALL = read();
    static final Codec<Infusion> CODEC = Codec.STRING.comapFlatMap(s -> ALL.containsKey(s) ? DataResult.success(ALL.get(s)) : DataResult.error(() -> "No infusion " + s), Infusion::id);
    static final StreamCodec<ByteBuf, Infusion> STREAM = ByteBufCodecs.STRING_UTF8.map(ALL::get, Infusion::id);

    private static Map<String, Infusion> read() {
        Map<String, Infusion> all = new LinkedHashMap<>();
        try (var in = Infusion.class.getResourceAsStream("/flavorbuffs_infusions.json")) {
            for (var e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().entrySet()) {
                JsonObject o = e.getValue().getAsJsonObject();
                all.put(e.getKey(), new Infusion(e.getKey(), list(o.getAsJsonArray("reagents")).stream().map(t -> TagKey.create(Registries.ITEM, ResourceLocation.parse(t))).toList(),
                        o.get("last").getAsDouble(), o.get("level").getAsInt(), Integer.parseInt(o.get("colour").getAsString(), 16), String.join(",", list(o.getAsJsonArray("gives"))),
                        o.get("lasts").getAsInt(), String.join(",", list(o.getAsJsonArray("after"))), o.get("special").getAsString()));
            }
        } catch (Exception e) {
            FlavorBuffs.LOG.error("Could not read the infusions", e);
        }
        return all;
    }

    private static List<String> list(JsonArray a) { return a.asList().stream().map(x -> x.getAsString()).toList(); }

    static Infusion of(String id) { return ALL.get(id); }

    boolean hasPrice() { return lasts > 0; }

    List<MobEffectInstance> given() { return effects(gives); }
    List<MobEffectInstance> aftermath() { return effects(after); }

    private List<MobEffectInstance> effects(String specs) {
        if (specs.isEmpty()) return List.of();
        return FlavorBuffs.Config.parse("Infusion " + id + " | effects=" + specs).effects.stream().map(e -> new MobEffectInstance(e.effect(), e.effect().value().isInstantenous() ? 1 : e.seconds() * 20, e.amplifier())).toList();
    }

    /** A food's own effect as this infusion changes it. */
    static MobEffectInstance on(MobEffectInstance e, Infusion by) {
        if (by == null || e.getEffect().value().isInstantenous()) return new MobEffectInstance(e);
        boolean flat = FlavorBuffs.flat(e.getEffect());  // no level to gain: at least it does not get shorter for it
        double last = flat && by.level > 0 ? Math.max(1, by.last) : by.last;
        int ticks = e.isInfiniteDuration() ? e.getDuration() : Math.max(1, (int) (e.getDuration() * last));
        int level = flat ? e.getAmplifier() : e.getAmplifier() + by.level;
        if (e.getEffect().is(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)) level = Math.max(e.getAmplifier(), Math.min(level, 3)); // at V nothing could hurt any more
        return new MobEffectInstance(e.getEffect(), ticks, level, e.isAmbient(), e.isVisible(), e.showIcon());
    }

    /** What comes of a food when this is added to it, or null if that would change nothing. Caffeine and energy add up. */
    Infusion addedTo(Infusion old, boolean coffee) {
        Infusion over = of("overcharged");
        boolean caffeine = coffee || old == of("caffeinated"), energy = old == of("energized");
        if (this == of("caffeinated") && energy || this == of("energized") && caffeine && old != over) return over;
        if (this == old || this == of("caffeinated") && coffee || old == over && (this == of("caffeinated") || this == of("energized"))) return null;
        return this;
    }
}
