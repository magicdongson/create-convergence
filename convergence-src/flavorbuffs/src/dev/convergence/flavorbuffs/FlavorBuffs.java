package dev.convergence.flavorbuffs;

import com.mojang.brigadier.Command;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Flavor Buffs: foods grant potion effects that fit what they are made of (fish → water breathing, chili → fire resistance...).
 * Works on modded foods through keywords in the item id and food tags. Config: config/flavorbuffs.json, /flavorbuffs reload.
 */
@Mod(FlavorBuffs.MODID)
public final class FlavorBuffs {
    public static final String MODID = "flavorbuffs";
    static final Logger LOG = LoggerFactory.getLogger("FlavorBuffs");
    static volatile Config config = new Config();

    public FlavorBuffs(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, Spec.SPEC);
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent e) -> {
            if (e.getConfig().getSpec() == Spec.SPEC && !(e instanceof net.neoforged.fml.event.config.ModConfigEvent.Unloading)) config = Config.fromSpec();
        });
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(() -> {
            perLevel("heat_resistance");
            perLevel("cold_resistance");
        }));
        Dishes.register(modBus);
        Overeating.register(modBus);
        Infusions.register(modBus);
        if (FMLEnvironment.dist.isClient()) FlavorBuffsClient.init(modBus, container);
        NeoForge.EVENT_BUS.addListener(FlavorBuffs::onEat);
        NeoForge.EVENT_BUS.addListener(FlavorBuffs::onCommands);
        NeoForge.EVENT_BUS.addListener(FlavorBuffs::onServerStarted);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent e) -> {
            if (e.getPlayer() == null) Sources.compute(e.getPlayerList().getServer());  // /reload
            Sources.Payload p = Sources.payload();
            e.getRelevantPlayers().forEach(pl -> net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(pl, p));
        });
        modBus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) ->
                e.registrar("2").optional().playToClient(Sources.Payload.TYPE, Sources.Payload.CODEC, (p, ctx) -> Sources.receive(p)));
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent e) -> config.cache.clear());
        if (FMLEnvironment.dist.isClient()) NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, FlavorBuffs::onTooltip);
    }

    record Eff(Holder<MobEffect> effect, int seconds, int amplifier, double chance) {
        MobEffectInstance on(FoodProperties food, Config c, Tier t, double time) {
            double scale = time;
            if (c.scaleWithNutrition) scale *= Math.max(0.5, Math.min(c.maxScale, 0.5 + food.nutrition() / 8.0));
            boolean flat = flat(effect);
            return new MobEffectInstance(effect, (int) Math.round(seconds * 20 * scale * (flat ? t.flat() : t.duration)), flat ? 0 : amplifier + t.bonusAmp, false, true, true);
        }
    }

    /** Degrees one level of heat or cold resistance takes off. Legendary Survival Overhaul's own 1 is lost in a Nether 25 degrees too hot. */
    private static final double DEGREES = 7.5;

    private static void perLevel(String name) {
        var id = ResourceLocation.fromNamespaceAndPath("legendarysurvivaloverhaul", name);
        var effect = BuiltInRegistries.MOB_EFFECT.getHolder(id);
        var attribute = BuiltInRegistries.ATTRIBUTE.getHolder(id);
        if (effect.isEmpty() || attribute.isEmpty()) return;
        // the same attribute again replaces what the effect had
        effect.get().value().addAttributeModifier(attribute.get(), id.withSuffix("_modifier"), DEGREES, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE);
    }

    /** Effects that do the same on every level: where a better food would raise the level, these last longer instead. */
    private static final Set<String> FLAT = Set.of("minecraft:fire_resistance", "minecraft:water_breathing", "minecraft:night_vision", "minecraft:invisibility", "minecraft:slow_falling", "minecraft:dolphins_grace",
            "farmersdelight:comfort", "farmersdelight:nourishment", "kaleidoscope_cookery:vigor", "kaleidoscope_cookery:preservation", "kaleidoscope_cookery:sulfur", "kaleidoscope_cookery:mustard",
            "kaleidoscope_cookery:tundra_strider", "ars_nouveau:magic_find",
            "legendarysurvivaloverhaul:heat_immunity", "legendarysurvivaloverhaul:cold_immunity", "legendarysurvivaloverhaul:temperature_immunity");

    static boolean flat(Holder<MobEffect> effect) { return FLAT.contains(effect.getRegisteredName()); }

    /** The flavor of an item: its effects, how much longer this kind of food holds them, and what cooking steps do to it. */
    record Flavor(List<Eff> effects, double time, String how) {}

    /**
     * What processing does to a food's flavor. Raw is weaker, one step is the base; from two steps a food gets EITHER a
     * longer effect OR a stronger one (which one is fixed per food), and only foods four or more steps deep get both.
     */
    record Tier(int depth, double duration, int bonusAmp, String label, int source) {
        Tier(int depth, double duration, int bonusAmp, String label) { this(depth, duration, bonusAmp, label, 0); }

        /** The mob behind the meat: uncommon x1.25 time, rare beast x1.5 and +1 level, boss x2 and +2 levels (bosses top). */
        Tier withSource(int s) {
            return switch (s) {
                case 1 -> new Tier(depth, duration * 1.25, bonusAmp, label, 1);
                case 2 -> new Tier(depth, duration * 1.5, bonusAmp + 1, label, 2);
                case 3 -> new Tier(depth, duration * 2.0, bonusAmp + 2, label, 3);
                default -> this;
            };
        }
        /** The time for an effect without levels. */
        double flat() {
            boolean either = depth == 2 || depth == 3;  // these got a level instead of double the time
            return duration * (label.equals("stronger") && either ? 2 * Math.pow(1.25, bonusAmp - 1) : Math.pow(1.25, bonusAmp));
        }

        static Tier of(int depth, String id, String how) {
            if (how.equals("fixed")) return new Tier(1, 1.0, 0, "");
            boolean stronger = !how.equals("longer") && (id.hashCode() & 1) == 1;
            return switch (Math.min(depth, 4)) {
                case 0 -> new Tier(0, 0.75, 0, "raw");
                case 1 -> new Tier(1, 1.0, 0, "");
                case 2 -> stronger ? new Tier(2, 0.75, 1, "stronger") : new Tier(2, 1.5, 0, "longer");
                case 3 -> stronger ? new Tier(3, 1.0, 1, "stronger") : new Tier(3, 2.0, 0, "longer");
                default -> new Tier(depth, 2.0, 1, "stronger and longer");
            };
        }
    }

    /** Steps behind a food, or -1 where they do not count: a coffee is as strong as its rule says, whatever went into it. */
    private static int steps(ItemStack stack) { return stack.is(Drinks.COFFEE) ? -1 : Sources.steps(stack.getItem()); }

    static Tier tierFor(ItemStack stack) {
        int src = config.sourceScaling ? Sources.of(stack.getItem()) : 0, steps = steps(stack);
        Tier t = !config.depthScaling || steps < 0 ? Tier.of(1, "", "") : Tier.of(steps, BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), config.flavorOf(stack).how);
        return t.withSource(src);
    }

    // ------------------------------------------------------------------ events
    private static void onEat(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer player)) return;
        flavor(player, e.getItem());
    }

    /** Gives the flavor of one food. Also for a dish eaten where it stands (Overeating.tick). */
    static void flavor(ServerPlayer player, ItemStack stack) {
        Config c = config;
        if (!c.enabled) return;
        FoodProperties food = Drinks.food(stack);
        if (food == null) return;
        Infusion by = Infusions.on(stack);
        // the food's own effects are there already, with their infusion; time adds up in Stacking
        for (Given g : given(stack, food, by)) if (g.chance >= 1 || player.getRandom().nextDouble() < g.chance) {
            MobEffect m = g.effect.getEffect().value();
            if (m.isInstantenous()) m.applyInstantenousEffect(null, null, player, g.effect.getAmplifier(), 1);  // like a potion, once; from nobody, or a server without PvP stops the damage
            else player.addEffect(new MobEffectInstance(g.effect));
        }
        if (by != null) Infusions.eaten(player, by);
    }

    private record Given(MobEffectInstance effect, double chance) {}

    /**
     * The flavor of a food and what its infusion adds. Where both give the same effect the better one counts; if one is stronger and
     * the other longer both do, the longer first, because the game goes back to it once the stronger one is over.
     */
    private static java.util.Collection<Given> given(ItemStack stack, FoodProperties food, Infusion by) {
        Map<Holder<MobEffect>, Given> all = new LinkedHashMap<>();
        Tier tier = tierFor(stack);
        Flavor flavor = config.flavorOf(stack);
        for (Eff eff : flavor.effects) all.put(eff.effect, new Given(Infusion.on(eff.on(food, config, tier, flavor.time), by), eff.chance));
        List<Given> out = new ArrayList<>();
        if (by != null) for (MobEffectInstance i : by.given()) {
            Given own = all.get(i.getEffect()), more = new Given(i, 1);
            if (own == null) { all.put(i.getEffect(), more); continue; }
            int stronger = Integer.compare(own.effect.getAmplifier(), i.getAmplifier()), longer = Integer.compare(own.effect.getDuration(), i.getDuration());
            if (stronger * longer < 0) {
                out.add(longer > 0 ? own : more);
                all.put(i.getEffect(), longer > 0 ? more : own);
            } else if (stronger < 0 || longer < 0) all.put(i.getEffect(), more);
        }
        out.addAll(all.values());
        return out;
    }

    private static void onTooltip(ItemTooltipEvent e) {
        Config c = config;
        if (!c.enabled || !c.showTooltips) return;
        ItemStack stack = e.getItemStack();
        List<Component> tip = e.getToolTip();
        MutableComponent makes = Component.empty();
        for (Infusion i : Infusion.ALL.values()) if (i.reagents().stream().anyMatch(stack::is))
            makes.append(makes.getSiblings().isEmpty() ? "" : ", ").append(Component.translatable("flavorbuffs.infusion." + i.id()).withColor(i.colour()));
        if (!makes.getSiblings().isEmpty()) tip.add(Component.translatable("flavorbuffs.reagent", makes).withStyle(ChatFormatting.GRAY));
        FoodProperties food = Drinks.food(stack);
        if (food == null) return;
        List<Component> add = new ArrayList<>();
        Infusion by = Infusions.on(stack);
        if (by != null) for (String part : List.of("", ".how", ".price")) {
            String key = "flavorbuffs.infusion." + by.id() + part;
            MutableComponent text = Component.translatable(key);
            if (net.minecraft.locale.Language.getInstance().has(key) && !text.getString().isEmpty())
                add.add(part.isEmpty() ? Component.literal("Infused: ").append(text).withColor(by.colour()) : Component.literal(" ").append(text).withStyle(part.equals(".price") ? ChatFormatting.RED : ChatFormatting.GRAY));
        }
        var effs = given(stack, food, by);
        if (!effs.isEmpty()) {
            Tier tier = tierFor(stack);
            String head = "Flavor:";
            if (c.depthScaling && steps(stack) >= 0) {
                String steps = tier.depth == 0 ? "raw, weaker" : tier.depth == 1 ? "1 step"
                        : tier.depth + (tier.depth >= Depth.MAX ? "+" : "") + " steps, " + tier.label;
                head = "Flavor (" + steps + (tier.source > 0 ? "; " + Sources.LABELS[tier.source] : "") + "):";
            }
            add.add(Component.literal(head).withStyle(ChatFormatting.GOLD));
            for (Given g : effs) add.add(line(g.effect.getEffect(), g.effect.getAmplifier(), g.effect.getDuration(), g.chance));
        }
        // what the food does by itself (golden apples and most modded meals), unless its own mod already says so
        String said = tip.stream().skip(1).map(Component::getString).collect(java.util.stream.Collectors.joining("\n"));
        List<Component> own = new ArrayList<>();
        for (var p : food.effects()) {
            MobEffectInstance i = Infusion.on(p.effect(), by);
            if (!said.contains(i.getEffect().value().getDisplayName().getString())) own.add(line(i.getEffect(), i.getAmplifier(), i.getDuration(), p.probability()));
        }
        if (!own.isEmpty()) {
            add.add(Component.literal("When eaten:").withStyle(ChatFormatting.GOLD));
            add.addAll(own);
        }
        tip.addAll(Math.min(1, tip.size()), add);
    }

    private static Component line(Holder<MobEffect> effect, int amp, int ticks, double chance) {
        MutableComponent line = Component.literal(" ").append(effect.value().getDisplayName());
        if (amp > 0) line.append(" ").append(Component.translatable("enchantment.level." + (amp + 1)));
        int t = ticks / 20;
        if (!effect.value().isInstantenous()) line.append(String.format(" (%d:%02d)", t / 60, t % 60));
        if (chance < 1.0) line.append(" " + Math.round(chance * 100) + "%");
        return line.withStyle(effect.value().getCategory().getTooltipFormatting());
    }

    /** One log line: how deep the pack's foods are, with samples, so the scaling can be checked without playing. */
    private static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent e) {
        Sources.compute(e.getServer());
        int[] hist = new int[Depth.MAX + 1];
        List<String> samples = new ArrayList<>();
        Set<String> want = Set.of("minecraft:beef", "minecraft:cooked_beef", "minecraft:bread", "minecraft:cake", "minecraft:rabbit_stew",
                "farmersdelight:beef_stew", "farmersdelight:hamburger", "naturalist:cooked_mammoth_meat",
                "flavorbuffs:mammoth_pot_roast", "flavorbuffs:megafauna_platter", "flavorbuffs:hunters_stew", "flavorbuffs:mammoth_jerky",
                "lendersdelight:cooked_netherite_monstrosity_meat", "lendersdelight:cooked_ender_golem_meat", "naturalist:cooked_venison",
                "flavorbuffs:primal_stew", "ends_delight:roasted_dragon_meat");
        for (Item it : BuiltInRegistries.ITEM) {
            if (!Drinks.consumable(it)) continue;
            int d = Sources.steps(it);
            hist[d]++;
            String id = BuiltInRegistries.ITEM.getKey(it).toString();
            if (want.contains(id)) samples.add(id + "=" + d + "(" + Tier.of(d, id, "").label + ")/src" + Sources.of(it));
        }
        StringBuilder h = new StringBuilder();
        for (int i = 0; i <= Depth.MAX; i++) h.append(i).append(i == Depth.MAX ? "+" : "").append(':').append(hist[i]).append(' ');
        LOG.info("Food processing depth (steps:foods) {}| {}", h, String.join(", ", samples));
    }

    private static void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal(MODID)
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("reload").executes(ctx -> {
                    config = Config.fromSpec();
                    ctx.getSource().sendSuccess(() -> Component.literal("[Flavor Buffs] reloaded: " + config.rules.size() + " rules"), true);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("list").executes(ctx -> {
                    Path f = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("flavorbuffs_foods.tsv");
                    int n = list(f);
                    ctx.getSource().sendSuccess(() -> Component.literal("[Flavor Buffs] " + n + " foods written to " + f.getFileName()), false);
                    return n;
                })));
    }

    /** Every food with its steps, creature, flavor and own effects, to look over in a table. */
    private static int list(Path file) {
        List<String> out = new ArrayList<>();
        out.add("id\tblock\tnutrition\tsteps\tsource\tdropped\tflavor\town\tmade by\tmakes\tgives");
        var made = Sources.last;
        for (Item it : BuiltInRegistries.ITEM) {
            FoodProperties food = Drinks.food(new ItemStack(it));
            if (food == null) continue;
            var route = made == null ? null : made.route().get(it);
            out.add(String.join("\t", BuiltInRegistries.ITEM.getKey(it).toString(), it instanceof net.minecraft.world.item.BlockItem ? "block" : "", "" + food.nutrition(), "" + Sources.steps(it), "" + Sources.of(it),
                    "" + Sources.lastDrops.getOrDefault(it, -1),
                    config.flavorOf(new ItemStack(it)).effects.stream().map(x -> x.effect.getRegisteredName()).collect(java.util.stream.Collectors.joining(",")),
                    food.effects().stream().map(x -> x.effect().getEffect().getRegisteredName()).collect(java.util.stream.Collectors.joining(",")),
                    route == null ? "" : route.type(),
                    made == null ? "" : made.steps().getOrDefault(it, Set.of()).stream().map(x -> BuiltInRegistries.ITEM.getKey(x).toString()).collect(java.util.stream.Collectors.joining(" ")),
                    given(new ItemStack(it), food, null).stream().map(g -> g.effect.getEffect().getRegisteredName() + ":" + g.effect.getDuration() / 20 + ":" + g.effect.getAmplifier()).collect(java.util.stream.Collectors.joining(","))));
        }
        if (made != null) made.unread().forEach((k, v) -> out.add("#unread\t" + k + "\t" + v));
        try { Files.write(file, out); } catch (java.io.IOException x) { LOG.warn("Could not write {}", file, x); }
        return out.size() - 1;
    }

    // ------------------------------------------------------------------ config
    static final class Rule {
        String name = "";
        boolean onlyIfNone;
        final Set<String> items = new HashSet<>();
        final List<TagKey<Item>> tags = new ArrayList<>();
        final List<String> keywords = new ArrayList<>();
        final List<String> requireKeywords = new ArrayList<>();
        final List<Eff> effects = new ArrayList<>();
        double time = 1;
        String how = "";

        /** Says something about a kind of food instead of giving an effect. */
        boolean isForm() { return effects.isEmpty() && (time != 1 || !how.isEmpty()); }

        boolean matches(ItemStack stack, String id, List<String> tokens) {
            if (items.contains(id)) return true;
            if (!requireKeywords.isEmpty() && requireKeywords.stream().noneMatch(k -> hit(tokens, k))) return false;
            for (TagKey<Item> t : tags) if (stack.is(t)) return true;
            for (String k : keywords) if (hit(tokens, k)) return true;
            return false;
        }

        /** Token match: exact token; for keywords of 4+ letters also as a token prefix/suffix (catfish, blueberries). */
        static boolean hit(List<String> tokens, String k) {
            for (String t : tokens) {
                if (t.equals(k) || k.equals("*")) return true;
                if (k.length() >= 4 && (t.endsWith(k) || t.startsWith(k))) return true;
            }
            return false;
        }
    }

    static final class Config {
        boolean enabled = true, showTooltips = true, scaleWithNutrition = true, depthScaling = true, sourceScaling = true;
        double maxScale = 2.0, stackTime = 2.0;
        boolean overeating = true;
        int maxEffectsPerFood = 2;
        final Set<String> exclude = new HashSet<>();
        final List<String> excludeKeywords = new ArrayList<>();
        final List<Rule> rules = new ArrayList<>();
        final Map<Item, Flavor> cache = new ConcurrentHashMap<>();
        final Map<String, Rule> dishRules = new LinkedHashMap<>();

        Flavor flavorOf(ItemStack stack) {
            return cache.computeIfAbsent(stack.getItem(), it -> compute(stack));
        }

        private Flavor compute(ItemStack stack) {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
            String id = key.toString();
            if (exclude.contains(id)) return new Flavor(List.of(), 1, "");
            List<String> tokens = List.of(key.getPath().split("[_/]"));
            for (String k : excludeKeywords) if (Rule.hit(tokens, k)) return new Flavor(List.of(), 1, "");
            Map<Holder<MobEffect>, Eff> out = new LinkedHashMap<>();
            // Exact-item rules take over completely.
            double time = 1;
            String how = "";
            for (Rule r : rules) if (r.items.contains(id)) {
                r.effects.forEach(e -> out.merge(e.effect, e, FlavorBuffs::stronger));
                time *= r.time;
                if (!r.how.isEmpty()) how = r.how;
            }
            // this mod's own dishes carry their flavor in flavorbuffs_foods.json (a config 'items=' rule still wins)
            if (out.isEmpty() && dishRules.containsKey(id)) dishRules.get(id).effects.forEach(e -> out.merge(e.effect, e, FlavorBuffs::stronger));
            if (out.isEmpty()) {
                for (Rule r : rules) if (r.isForm() && r.matches(stack, id, tokens)) {
                    time *= r.time;
                    if (!r.how.isEmpty()) how = r.how;
                }
                for (Rule r : rules) {
                    if (out.size() >= maxEffectsPerFood) break;
                    if (r.onlyIfNone && !out.isEmpty() || !r.matches(stack, id, tokens)) continue;
                    for (Eff e : r.effects) {
                        if (out.size() >= maxEffectsPerFood && !out.containsKey(e.effect)) break;
                        out.merge(e.effect, e, FlavorBuffs::stronger);
                    }
                }
            }
            return new Flavor(List.copyOf(out.values()), time, how);
        }

        static Config fromSpec() {
            Config c = new Config();
            c.enabled = Spec.ENABLED.get();
            c.showTooltips = Spec.TOOLTIPS.get();
            c.scaleWithNutrition = Spec.SCALE.get();
            c.depthScaling = Spec.DEPTH.get();
            c.sourceScaling = Spec.SOURCE.get();
            c.overeating = Spec.OVEREATING.get();
            c.maxScale = Spec.MAX_SCALE.get();
            c.stackTime = Spec.STACK.get();
            c.maxEffectsPerFood = Spec.MAX_EFFECTS.get();
            Spec.EXCLUDE.get().forEach(x -> c.exclude.add(x.trim()));
            Spec.EXCLUDE_KEYWORDS.get().forEach(x -> c.excludeKeywords.add(x.trim().toLowerCase()));
            for (String line : Spec.RULES.get()) {
                Rule r = parse(line);
                if (r != null && (!r.effects.isEmpty() || r.isForm())) c.rules.add(r);
            }
            Dishes.EFFECTS.forEach((id, effs) -> {
                Rule r = parse(id + " | effects=" + String.join(",", effs));
                if (r != null && !r.effects.isEmpty()) c.dishRules.put(id, r);
            });
            LOG.info("Loaded {} flavor rules, {} dishes", c.rules.size(), c.dishRules.size());
            return c;
        }

        static Rule parse(String line) {
            Rule r = new Rule();
            String[] parts = line.split("\\|");
            r.name = parts[0].trim();
            for (int i = 1; i < parts.length; i++) {
                String[] kv = parts[i].split("=", 2);
                if (kv.length < 2) continue;
                String key = kv[0].trim().toLowerCase();
                for (String v : kv[1].split(",")) {
                    v = v.trim();
                    if (v.isEmpty()) continue;
                    try {
                        switch (key) {
                            case "keywords" -> r.keywords.add(v.toLowerCase());
                            case "time" -> r.time = Double.parseDouble(v);
                            case "how" -> r.how = v.toLowerCase();
                            case "when" -> r.onlyIfNone = v.equals("none");
                            case "require" -> r.requireKeywords.add(v.toLowerCase());
                            case "items" -> r.items.add(ResourceLocation.parse(v).toString());
                            case "tags" -> r.tags.add(TagKey.create(Registries.ITEM, ResourceLocation.parse(v.startsWith("#") ? v.substring(1) : v)));
                            case "effects" -> {
                                String[] e = v.split(":");
                                int n = e.length;
                                // effect id may be namespaced: ns:path:seconds[:amp[:chance]]
                                boolean ns = n >= 3 && !e[1].matches("\\d+");
                                String id = ns ? e[0] + ":" + e[1] : e[0];
                                int k = ns ? 2 : 1;
                                Optional<Holder.Reference<MobEffect>> h = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id));
                                if (h.isEmpty()) { LOG.warn("Rule '{}': unknown effect {}", r.name, id); continue; }
                                int sec = n > k ? Integer.parseInt(e[k]) : 30;
                                int amp = n > k + 1 ? Integer.parseInt(e[k + 1]) : 0;
                                double ch = n > k + 2 ? Double.parseDouble(e[k + 2]) : 1.0;
                                r.effects.add(new Eff(h.get(), sec, amp, ch));
                            }
                            default -> LOG.warn("Rule '{}': unknown key '{}'", r.name, key);
                        }
                    } catch (Exception ex) {
                        LOG.warn("Rule '{}': bad value '{}' for {}", r.name, v, key);
                    }
                }
            }
            return r;
        }
    }

    static Eff stronger(Eff a, Eff b) {
        if (a.amplifier != b.amplifier) return a.amplifier > b.amplifier ? a : b;
        return a.seconds >= b.seconds ? a : b;
    }
}
