package dev.convergence.blockxp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.Command;
import com.mojang.serialization.Codec;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Block XP: configurable experience for breaking any block, vanilla or modded.
 * Config: config/blockxp.json — reload in game with /blockxp reload.
 */
@Mod(BlockXp.MODID)
public final class BlockXp {
    public static final String MODID = "blockxp";
    static final Logger LOG = LoggerFactory.getLogger("BlockXP");
    static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
    /** Packed positions of player-placed blocks in a chunk (anti place-and-break farming). */
    static final Supplier<AttachmentType<Set<Long>>> PLACED = ATTACHMENTS.register("placed",
            () -> AttachmentType.<Set<Long>>builder(() -> new HashSet<>())
                    .serialize(Codec.LONG.listOf().<Set<Long>>xmap(HashSet::new, ArrayList::new))
                    .build());

    static volatile Config config = new Config();

    public BlockXp(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        ATTACHMENTS.register(modBus);
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, Spec.SPEC);
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent e) -> {
            if (e.getConfig().getSpec() == Spec.SPEC && !(e instanceof net.neoforged.fml.event.config.ModConfigEvent.Unloading)) config = Config.fromSpec();
        });
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) BlockXpClient.init(container);
        NeoForge.EVENT_BUS.addListener(BlockXp::onDrops);
        NeoForge.EVENT_BUS.addListener(BlockXp::onPlace);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BlockXp::onBreak);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BlockXp::onPiston);
        NeoForge.EVENT_BUS.addListener(BlockXp::onCommands);
        NeoForge.EVENT_BUS.addListener(BlockXp::onLoad);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TagsUpdatedEvent e) -> config.forget()); // rules may name tags
    }

    // ------------------------------------------------------------------ events
    private static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!config.ignorePlayerPlaced || !(e.getEntity() instanceof Player)) return;
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        mark(level, e.getPos());
    }

    private static void mark(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkAt(pos);
        chunk.getData(PLACED).add(pos.asLong());
        chunk.setUnsaved(true);
    }

    /** Unmark a placed block that is broken without drops (wrong tool), so the set never grows stale. */
    private static void onBreak(BlockEvent.BreakEvent e) {
        if (e.isCanceled() || !(e.getLevel() instanceof ServerLevel level)) return;
        if (!e.getPlayer().hasCorrectToolForDrops(e.getState()) || e.getPlayer().isCreative()) {
            unmark(level, e.getPos());
        }
    }

    /** Explosions, fire, falling sand, commands and machines take a block without telling us. Its mark goes when the chunk is loaded the next time. */
    private static void onLoad(ChunkEvent.Load e) {
        if (!(e.getLevel() instanceof ServerLevel) || !(e.getChunk() instanceof LevelChunk chunk) || !chunk.hasData(PLACED)) return;
        Set<Long> marks = chunk.getData(PLACED);
        boolean gone = marks.removeIf(p -> { BlockState s = chunk.getBlockState(BlockPos.of(p)); return s.isAir() || s.getBlock() instanceof LiquidBlock; });
        if (marks.isEmpty()) chunk.removeData(PLACED);
        else if (!gone) return;
        chunk.setUnsaved(true);
    }

    private static boolean isMarked(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkAt(pos);
        return chunk.hasData(PLACED) && chunk.getData(PLACED).contains(pos.asLong());
    }

    private static boolean unmark(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkAt(pos);
        if (!chunk.hasData(PLACED)) return false;
        boolean removed = chunk.getData(PLACED).remove(pos.asLong());
        if (removed) chunk.setUnsaved(true);
        return removed;
    }

    /** A pushed or pulled block keeps its mark, or a piston would turn a placed block into a fresh one. */
    private static void onPiston(PistonEvent.Pre e) {
        if (e.isCanceled() || !(e.getLevel() instanceof ServerLevel level)) return;
        boolean push = e.getPistonMoveType().isExtend;
        if (!push && !level.getBlockState(e.getPos()).is(Blocks.STICKY_PISTON)) return; // a plain piston pulls nothing
        PistonStructureResolver moved = e.getStructureHelper();
        if (moved == null || !moved.resolve()) return;
        List<BlockPos> marked = new ArrayList<>();
        // a sticky piston may let go of its block on a short pulse, so a pull leaves the old mark in place too
        for (BlockPos p : moved.getToPush()) if (push ? unmark(level, p) : isMarked(level, p)) marked.add(p.relative(moved.getPushDirection()));
        for (BlockPos p : marked) mark(level, p);
    }

    private static void onDrops(BlockDropsEvent e) {
        ServerLevel level = e.getLevel();
        boolean wasPlaced = unmark(level, e.getPos());
        Config c = config;
        if (!c.enabled || !(e.getBreaker() instanceof ServerPlayer player)) return;
        if (player instanceof FakePlayer || player.isCreative() || player.isSpectator()) return; // machines earn nothing
        if (wasPlaced && c.ignorePlayerPlaced) return;
        if (e.getDroppedExperience() > 0 && !c.stackWithExisting) return;
        BlockState state = e.getState();
        if (c.requireCorrectTool && !player.hasCorrectToolForDrops(state)) return;
        ItemStack tool = e.getTool();
        if (!c.allowSilkTouch && !tool.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), tool) > 0) return;
        int xp = c.xpFor(state, level, e.getPos(), level.random);
        if (xp > 0) e.setDroppedExperience(e.getDroppedExperience() + xp);
    }

    private static void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal(MODID)
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("reload").executes(ctx -> {
                    config = Config.fromSpec();
                    ctx.getSource().sendSuccess(() -> Component.literal("[Block XP] reloaded: " + config.summary()), true);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("check").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    var hit = p.pick(6, 0, false);
                    if (!(hit instanceof net.minecraft.world.phys.BlockHitResult bh)) return 0;
                    BlockState st = p.level().getBlockState(bh.getBlockPos());
                    Rule r = config.ruleFor(st);
                    String id = BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
                    String what = r != null ? r.describe()
                            : config.hardness.enabled ? String.format("hardness fallback (%.2f avg)",
                                    Math.min(config.hardness.maxXp, Math.max(0, st.getDestroySpeed(p.level(), bh.getBlockPos())) * config.hardness.xpPerHardness))
                            : "no xp";
                    ctx.getSource().sendSuccess(() -> Component.literal(id + " → " + what), false);
                    return Command.SINGLE_SUCCESS;
                })));
    }

    // ------------------------------------------------------------------ config
    static final class Rule {
        final String match;
        final int min, max;
        final double chance;
        final ResourceLocation id;
        final TagKey<Block> tag;
        final String namespace;

        Rule(String match, int min, int max, double chance) {
            this.match = match;
            this.min = Math.max(0, min);
            this.max = Math.max(this.min, max);
            this.chance = chance;
            if (match.startsWith("#")) {
                tag = TagKey.create(Registries.BLOCK, ResourceLocation.parse(match.substring(1)));
                id = null;
                namespace = null;
            } else if (match.endsWith(":*")) {
                namespace = match.substring(0, match.length() - 2);
                id = null;
                tag = null;
            } else {
                id = ResourceLocation.parse(match);
                tag = null;
                namespace = null;
            }
        }

        int roll(RandomSource r) {
            if (chance < 1.0 && r.nextDouble() >= chance) return 0;
            return min + (max > min ? r.nextInt(max - min + 1) : 0);
        }

        String describe() {
            return match + " " + min + (max != min ? "-" + max : "") + " xp" + (chance < 1 ? " @" + Math.round(chance * 100) + "%" : "");
        }
    }

    static final class Hardness {
        boolean enabled = true;
        double xpPerHardness = 0.04;
        double maxXp = 3;
    }

    static final class Config {
        boolean enabled = true;
        boolean requireCorrectTool = true;
        boolean allowSilkTouch = false;
        boolean ignorePlayerPlaced = true;
        boolean stackWithExisting = false;
        Hardness hardness = new Hardness();
        final List<Rule> exact = new ArrayList<>(), tags = new ArrayList<>(), namespaces = new ArrayList<>();
        final Set<String> blacklist = new HashSet<>();
        final List<TagKey<Block>> blacklistTags = new ArrayList<>();
        private final Map<Block, Rule> cache = new HashMap<>();
        private final Set<Block> cachedNone = new HashSet<>();

        String summary() {
            return (exact.size() + tags.size() + namespaces.size()) + " rules, hardness fallback " + (hardness.enabled ? "on" : "off")
                    + (enabled ? "" : " (DISABLED)");
        }

        synchronized void forget() { cache.clear(); cachedNone.clear(); }

        synchronized Rule ruleFor(BlockState st) {
            Block b = st.getBlock();
            Rule cached = cache.get(b);
            if (cached != null) return cached;
            if (cachedNone.contains(b)) return null;
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(b);
            Rule found = null;
            for (Rule r : exact) if (r.id.equals(key)) { found = r; break; }
            if (found == null) for (Rule r : tags) if (st.is(r.tag)) { found = r; break; }
            if (found == null) for (Rule r : namespaces) if (r.namespace.equals(key.getNamespace())) { found = r; break; }
            if (found == null) cachedNone.add(b); else cache.put(b, found);
            return found;
        }

        boolean blacklisted(BlockState st) {
            if (blacklist.contains(BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString())) return true;
            for (TagKey<Block> t : blacklistTags) if (st.is(t)) return true;
            return false;
        }

        int xpFor(BlockState st, Level level, BlockPos pos, RandomSource rnd) {
            if (blacklisted(st)) return 0;
            Rule r = ruleFor(st);
            if (r != null) return r.roll(rnd);
            if (!hardness.enabled) return 0;
            float h = st.getDestroySpeed(level, pos);
            if (h <= 0) return 0;
            double v = Math.min(hardness.maxXp, h * hardness.xpPerHardness);
            int whole = (int) v;
            return whole + (rnd.nextDouble() < v - whole ? 1 : 0);
        }

        /** Build from the in-game/TOML config (config/blockxp-common.toml). */
        static Config fromSpec() {
            Config c = new Config();
            c.enabled = Spec.ENABLED.get();
            c.requireCorrectTool = Spec.CORRECT_TOOL.get();
            c.allowSilkTouch = Spec.SILK.get();
            c.ignorePlayerPlaced = Spec.PLACED.get();
            c.stackWithExisting = Spec.STACK.get();
            c.hardness.enabled = Spec.H_ENABLED.get();
            c.hardness.xpPerHardness = Spec.H_PER.get();
            c.hardness.maxXp = Spec.H_MAX.get();
            for (String s : Spec.BLACKLIST.get()) {
                s = s.trim();
                if (s.isEmpty()) continue;
                try {
                    if (s.startsWith("#")) c.blacklistTags.add(TagKey.create(Registries.BLOCK, ResourceLocation.parse(s.substring(1))));
                    else c.blacklist.add(ResourceLocation.parse(s).toString());
                } catch (Exception ex) {
                    LOG.warn("Bad blacklist entry '{}'", s);
                }
            }
            for (String line : Spec.RULES.get()) {
                Rule r = parseRule(line);
                if (r != null) (r.id != null ? c.exact : r.tag != null ? c.tags : c.namespaces).add(r);
            }
            LOG.info("Loaded {}", c.summary());
            return c;
        }

        /** "match = min-max @chance", e.g. "#c:ores = 1-4", "#minecraft:logs = 0-1 @0.15", "create:* = 1". */
        static Rule parseRule(String line) {
            try {
                String[] kv = line.split("=", 2);
                String match = kv[0].trim();
                String rest = kv[1].trim();
                double chance = 1.0;
                int at = rest.indexOf('@');
                if (at >= 0) {
                    chance = Double.parseDouble(rest.substring(at + 1).trim());
                    rest = rest.substring(0, at).trim();
                }
                String[] mm = rest.split("-", 2);
                int min = Integer.parseInt(mm[0].trim());
                int max = mm.length > 1 ? Integer.parseInt(mm[1].trim()) : min;
                return new Rule(match, min, max, chance);
            } catch (Exception ex) {
                LOG.warn("Skipping bad rule '{}' (format: match = min-max @chance)", line);
                return null;
            }
        }

        static boolean validRule(Object o) {
            return o instanceof String s && s.matches("\\s*#?[a-z0-9_.\\-]+:([a-z0-9_./\\-]+|\\*)\\s*=\\s*\\d+(\\s*-\\s*\\d+)?(\\s*@\\s*[0-9.]+)?\\s*");
        }
    }

    static final class Spec {
        static final net.neoforged.neoforge.common.ModConfigSpec SPEC;
        static final net.neoforged.neoforge.common.ModConfigSpec.BooleanValue ENABLED, CORRECT_TOOL, SILK, PLACED, STACK, H_ENABLED;
        static final net.neoforged.neoforge.common.ModConfigSpec.DoubleValue H_PER, H_MAX;
        static final net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<List<? extends String>> BLACKLIST, RULES;

        static {
            var b = new net.neoforged.neoforge.common.ModConfigSpec.Builder();
            b.comment("Block XP: experience for breaking blocks, vanilla or modded. '/blockxp check' shows what the block you look at gives.").push("general");
            ENABLED = b.comment("Master switch.").define("enabled", true);
            CORRECT_TOOL = b.comment("Only give XP when the block is mined with a tool that harvests it.").define("requireCorrectTool", true);
            SILK = b.comment("Give XP when mining with Silk Touch.").define("allowSilkTouch", false);
            PLACED = b.comment("Blocks placed by players give no XP (stops place-and-break farming).").define("ignorePlayerPlaced", true);
            STACK = b.comment("Add XP on top of blocks that already drop XP (coal, diamond, sculk...). Off = they keep vanilla XP only.").define("stackWithExisting", false);
            b.pop().comment("Blocks with no rule give hardness x xpPerHardness XP on average (fractions roll as a chance), capped at maxXp.").push("hardnessFallback");
            H_ENABLED = b.define("enabled", true);
            H_PER = b.defineInRange("xpPerHardness", 0.04, 0.0, 10.0);
            H_MAX = b.defineInRange("maxXp", 3.0, 0.0, 1000.0);
            b.pop().push("rules");
            BLACKLIST = b.comment("Blocks or #tags that never give XP.").defineListAllowEmpty("blacklist",
                    List.of("#minecraft:leaves", "minecraft:short_grass", "minecraft:tall_grass", "minecraft:snow", "minecraft:torch"),
                    () -> "minecraft:dirt", o -> o instanceof String);
            RULES = b.comment("One rule per line: 'match = min-max @chance'. match = block id, #tag, or modid:* (whole mod).",
                    "First match wins, checked as: exact ids, then tags, then whole-mod rules. @chance is optional (0-1).").defineListAllowEmpty("rules", List.of(
                    "minecraft:ancient_debris = 6-10", "minecraft:reinforced_deepslate = 25", "minecraft:budding_amethyst = 3-5",
                    "minecraft:amethyst_cluster = 1-2", "minecraft:crying_obsidian = 2-4", "minecraft:suspicious_sand = 1-3",
                    "minecraft:suspicious_gravel = 1-3", "minecraft:trial_spawner = 15-25", "minecraft:vault = 5-10",
                    "#c:ores = 1-4", "#c:budding_blocks = 2-4", "#c:clusters = 1-2", "#c:obsidians = 1-2",
                    "#minecraft:logs = 0-1 @0.15", "#minecraft:crops = 0-1 @0.05", "#minecraft:base_stone_overworld = 1 @0.04",
                    "#minecraft:base_stone_nether = 1 @0.05", "#c:end_stones = 1 @0.08", "#c:storage_blocks = 0", "#c:glass_blocks = 0"),
                    () -> "minecraft:stone = 1 @0.05", Config::validRule);
            b.pop();
            SPEC = b.build();
        }
    }
}
