package dev.convergence.flavorbuffs;

import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.List;

/** In-game editable config (Mods > Flavor Buffs > Config, or config/flavorbuffs-common.toml). */
final class Spec {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ENABLED, TOOLTIPS, SCALE, DEPTH, SOURCE, OVEREATING;
    static final ModConfigSpec.DoubleValue MAX_SCALE, STACK;
    static final ModConfigSpec.IntValue MAX_EFFECTS;
    static final ModConfigSpec.ConfigValue<List<? extends String>> EXCLUDE, EXCLUDE_KEYWORDS, RULES;

    static {
        var b = new ModConfigSpec.Builder();
        b.comment("Flavor Buffs: foods give potion effects that fit their ingredients.").push("general");
        ENABLED = b.comment("Master switch.").define("enabled", true);
        TOOLTIPS = b.comment("Show the effects in food tooltips.").define("showTooltips", true);
        MAX_EFFECTS = b.comment("Most effects one food can give.").defineInRange("maxEffectsPerFood", 2, 1, 8);
        SCALE = b.comment("Bigger meals last longer (0.5x for a snack, up to maxDurationScale).").define("scaleWithNutrition", true);
        MAX_SCALE = b.defineInRange("maxDurationScale", 2.0, 0.5, 10.0);
        DEPTH = b.comment("Scale effects by processing depth (every different thing made on the way: slicing, milling, cooking, mixing): raw x0.75 time; 1 step base;",
                "2-3 steps longer OR stronger (fixed per food); 4+ steps both. Effects that have no levels (night vision) get the time instead.").define("depthScaling", true);
        SOURCE = b.comment("Scale meat foods by the mob they come from (spawn rarity, health; bosses on top):",
                "uncommon x1.25 time, rare beast x1.5 and +1 level, boss x2 and +2 levels.").define("sourceScaling", true);
        STACK = b.comment("Eating again adds the time of the food to a buff that is still active, up to this many times what the food gives. 1 = never adds up.").defineInRange("stackTime", 2.0, 1.0, 10.0);
        OVEREATING = b.comment("Eat with a full hunger bar too. You are then 10% slower and nauseous for 5 seconds per drumstick eaten. The food that fills the bar never counts.").define("overeating", true);
        b.pop().push("rules");
        EXCLUDE = b.comment("Foods that never get flavor effects.").defineListAllowEmpty("exclude", List.of(
                    "minecraft:pufferfish",
                    "minecraft:rotten_flesh",
                    "minecraft:spider_eye",
                    "minecraft:poisonous_potato",
                    "minecraft:golden_apple",
                    "minecraft:enchanted_golden_apple",
                    // these keep the effects of the apple itself
                    "wildorchard:golden_apple_slice",
                    "wildorchard:golden_apple_jam",
                    "wildorchard:golden_apple_jam_toast",
                    "wildorchard:dried_golden_apple",
                    "wildorchard:enchanted_golden_apple_slice",
                    "wildorchard:enchanted_golden_apple_jam",
                    "wildorchard:enchanted_golden_apple_jam_toast",
                    "wildorchard:enchanted_golden_apple_juice",
                    "wildorchard:dried_enchanted_golden_apple",
                    "wildorchard:golden_fruit_salad",
                    "minecraft:suspicious_stew",
                    "minecraft:ominous_bottle"
        ), () -> "minecraft:apple", o -> o instanceof String);
        EXCLUDE_KEYWORDS = b.comment("Foods whose id contains one of these words are skipped.").defineListAllowEmpty("excludeKeywords", List.of(
                    "rotten",
                    "poisonous",
                    "spoiled",
                    "rotting",
                    "moldy",
                    "toxic",
                    "dog"
        ), () -> "rotten", o -> o instanceof String);
        RULES = b.comment(
                "One rule per line: 'Name | keywords=a,b | tags=c:foods/x | require=a,b | items=mod:id | effects=effect:seconds[:amplifier[:chance]]'.",
                "Checked top to bottom; a food collects effects from every rule it matches up to maxEffectsPerFood.",
                "keywords match words in the item id (4+ letter keywords also match the start/end of a word: 'fish' -> catfish).",
                "require = at least one of these words must also be present. items = exact ids; these replace all other rules for that item.",
                "when=none: only for foods no rule above has an effect for. keywords=* fits every food.",
                "Effects without a namespace are minecraft: (water_breathing:40 = Water Breathing I for 40 s).",
                "A rule with time= or how= instead of effects is about a kind of food: time=1.5 makes its flavor last 1.5x as long,",
                "how=longer lets cooking steps add time and never a level, how=fixed ignores the steps.",
                "Do not edit by hand in the pack: tools/flavor_rules.py writes this list and the defaults of the mod.")
                .defineListAllowEmpty("rules", defaults(), () -> "New rule | keywords=example | effects=speed:20", o -> o instanceof String s && (s.contains("effects=") || s.contains("how=") || s.contains("time=")));
        b.pop();
        SPEC = b.build();
    }

    /** The rules the mod comes with, written by tools/flavor_rules.py together with the pack's config. */
    private static List<String> defaults() {
        try (var in = Spec.class.getResourceAsStream("/flavorbuffs_rules.json")) {
            return com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray().asList().stream().map(e -> e.getAsString()).toList();
        } catch (java.io.IOException | RuntimeException e) {
            FlavorBuffs.LOG.error("Could not read the rules", e);
            return List.of();
        }
    }
}
