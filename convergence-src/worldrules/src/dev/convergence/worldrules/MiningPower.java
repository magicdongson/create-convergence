package dev.convergence.worldrules;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * How hard a block is to mine and what a pickaxe is good for, in one number from 1 (wood) to 5 (netherite). Nothing is listed here: a block's number comes from the tags
 * that say which tools get nothing from it, and a pickaxe's from asking it about every block there is.
 */
public final class MiningPower {
    /** Gold is as weak as wood. */
    private static final List<TagKey<Block>> TOO_WEAK = List.of(BlockTags.INCORRECT_FOR_WOODEN_TOOL, BlockTags.INCORRECT_FOR_STONE_TOOL, BlockTags.INCORRECT_FOR_IRON_TOOL, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, BlockTags.INCORRECT_FOR_NETHERITE_TOOL);
    /** One more than netherite: no tier of the game itself gets it. */
    public static final int BEYOND = TOO_WEAK.size() + 1;
    /** What wolfram gets although netherite is asked for. */
    private static final TagKey<Block> WOLFRAM = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("worldrules", "wolfram_mines_too"));
    private static final ResourceLocation WOLFRAM_PICKAXE = ResourceLocation.fromNamespaceAndPath("subterrous", "wolfram_pickaxe");

    /** The level a pickaxe has, 0 for none, and what it gets beyond that. */
    public record Power(int level, List<Component> extra) {}

    private static List<List<BlockState>> blocks;
    private static final Map<Tool, Power> KNOWN = new IdentityHashMap<>();

    private MiningPower() {}

    static void register(IEventBus bus) {
        bus.addListener(MiningPower::wolfram);
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent e) -> forget());
    }

    private static synchronized void forget() { blocks = null; KNOWN.clear(); }

    /** Wolfram stays at diamond's level and also gets mithril. As part of the item itself it holds for hands, machines and every display alike. */
    private static void wolfram(ModifyDefaultComponentsEvent e) {
        BuiltInRegistries.ITEM.getOptional(WOLFRAM_PICKAXE).ifPresent(i -> {
            Tool t = i.components().get(DataComponents.TOOL);
            if (t == null) return;
            float speed = 0;
            for (Tool.Rule r : t.rules()) if (r.correctForDrops().orElse(false) && r.speed().isPresent()) speed = Math.max(speed, r.speed().get());
            List<Tool.Rule> rules = new ArrayList<>(t.rules());
            rules.addFirst(Tool.Rule.minesAndDrops(WOLFRAM, speed > 0 ? speed : 7));
            e.modify(i, b -> b.set(DataComponents.TOOL, new Tool(List.copyOf(rules), t.defaultMiningSpeed(), t.damagePerBlock())));
        });
    }

    /** 1 to 5, {@link #BEYOND}, or 0 if it takes no pickaxe to get this block. */
    public static int of(BlockState s) {
        if (WorldRules.natural(s)) return TOO_WEAK.size();
        if (!s.requiresCorrectToolForDrops() || !s.is(BlockTags.MINEABLE_WITH_PICKAXE)) return 0;
        for (int i = 0; i < TOO_WEAK.size(); i++) if (!s.is(TOO_WEAK.get(i))) return i + 1;
        return BEYOND;
    }

    public static boolean pickaxe(ItemStack s) { return !s.isEmpty() && (s.is(ItemTags.PICKAXES) || s.canPerformAction(ItemAbilities.PICKAXE_DIG)); }

    public static synchronized Power of(ItemStack s) {
        Tool t = s.get(DataComponents.TOOL);
        if (t == null) return ask(s);
        Power p = KNOWN.get(t);
        if (p == null) {
            if (KNOWN.size() > 500) KNOWN.clear();
            KNOWN.put(t, p = ask(s));
        }
        return p;
    }

    private static Power ask(ItemStack s) {
        if (blocks == null) {
            List<List<BlockState>> all = new ArrayList<>();
            for (int i = 0; i <= BEYOND; i++) all.add(new ArrayList<>());
            for (Block b : BuiltInRegistries.BLOCK) { int n = of(b.defaultBlockState()); if (n > 0 && !WorldRules.natural(b.defaultBlockState())) all.get(n).add(b.defaultBlockState()); }
            blocks = all;
        }
        // the level is what the tool gets by its tier; what it gets by exception stands in its own line
        ItemStack tier = s;
        Tool t = s.get(DataComponents.TOOL);
        if (t != null && t.rules().stream().anyMatch(MiningPower::exception)) {
            tier = s.copy();
            tier.set(DataComponents.TOOL, new Tool(t.rules().stream().filter(r -> !exception(r)).toList(), t.defaultMiningSpeed(), t.damagePerBlock()));
        }
        int level = 0;
        for (int n = 1; n <= BEYOND; n++) {
            List<BlockState> at = blocks.get(n);
            // a level nothing asks for says nothing about the tool
            if (at.isEmpty()) continue;
            if (at.stream().filter(tier::isCorrectToolForDrops).count() < at.size() * 0.95) break;
            level = n;
        }
        LinkedHashSet<Component> extra = new LinkedHashSet<>();
        if (level > 0) for (int n = level + 1; n <= BEYOND; n++) for (BlockState b : blocks.get(n)) if (s.isCorrectToolForDrops(b)) extra.add(b.getBlock().getName());
        return new Power(level, List.copyOf(extra));
    }

    private static boolean exception(Tool.Rule r) { return r.blocks().unwrapKey().filter(WOLFRAM::equals).isPresent(); }

    public static MutableComponent name(int level) { return Component.translatable("worldrules.mining.level." + level); }

    public static ChatFormatting colour(int level) {
        return switch (level) { case 1 -> ChatFormatting.GOLD; case 2 -> ChatFormatting.GRAY; case 3 -> ChatFormatting.WHITE; case 4 -> ChatFormatting.AQUA; default -> ChatFormatting.LIGHT_PURPLE; };
    }

    public static void tooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        if (!pickaxe(s)) return;
        Power p = of(s);
        if (p.level == 0) return;
        List<Component> tip = e.getToolTip();
        int at = Math.min(1, tip.size());
        tip.add(at++, Component.translatable("worldrules.mining.power", p.level, name(p.level).withStyle(colour(p.level))).withStyle(ChatFormatting.GRAY));
        if (p.extra.isEmpty()) return;
        MutableComponent also = Component.empty();
        for (int i = 0; i < Math.min(2, p.extra.size()); i++) also.append(i == 0 ? "" : ", ").append(p.extra.get(i));
        tip.add(at, (p.extra.size() > 2 ? Component.translatable("worldrules.mining.also_more", also, p.extra.size() - 2) : Component.translatable("worldrules.mining.also", also)).withStyle(ChatFormatting.DARK_AQUA));
    }
}
