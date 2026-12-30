package dev.convergence.settlements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Swaps blocks, loot tables and single items of a building while it is set into the world. Vanilla's rule processor cannot do it: it sees the block, not the chest's loot table,
 * and never the item frames and armor stands. An item that is swapped loses its enchantments and its potion. Villagers forget trades that were saved with the
 * building, so they get the trades of this pack like all others.
 */
public final class ByAge extends StructureProcessor {
    private static final Codec<Map<String, String>> NAMES = Codec.unboundedMap(Codec.STRING, Codec.STRING);
    public static final MapCodec<ByAge> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.unboundedMap(BuiltInRegistries.BLOCK.byNameCodec(), BuiltInRegistries.BLOCK.byNameCodec()).optionalFieldOf("blocks", Map.of()).forGetter(p -> p.blocks),
            NAMES.optionalFieldOf("loot", Map.of()).forGetter(p -> p.loot),
            NAMES.optionalFieldOf("items", Map.of()).forGetter(p -> p.items),
            Codec.floatRange(0, 1).optionalFieldOf("share", 1F).forGetter(p -> p.share),
            Codec.STRING.optionalFieldOf("rest", "").forGetter(p -> p.rest)).apply(i, ByAge::new));

    private final Map<Block, Block> blocks;
    private final Map<String, String> loot, items;
    /** This part of the chests keeps its table, the others get "rest": a village here has up to 130 chests, a vanilla one about ten. */
    private final float share;
    private final String rest;

    public ByAge(Map<Block, Block> blocks, Map<String, String> loot, Map<String, String> items, float share, String rest) { this.blocks = blocks; this.loot = loot; this.items = items; this.share = share; this.rest = rest; }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pivot, StructureTemplate.StructureBlockInfo raw, StructureTemplate.StructureBlockInfo now, StructurePlaceSettings settings) {
        Block other = blocks.get(now.state().getBlock());
        if (other != null) return new StructureTemplate.StructureBlockInfo(now.pos(), other.withPropertiesOf(now.state()), null);
        if (now.nbt() == null) return now;
        CompoundTag t = now.nbt().copy();
        boolean changed = refit(t);
        if (!rest.isEmpty() && t.contains("LootTable") && !kept(now.pos())) { t.putString("LootTable", rest); changed = true; }
        return changed ? new StructureTemplate.StructureBlockInfo(now.pos(), now.state(), t) : now;
    }

    /** By place alone, so a building that lies in two chunks is asked twice and answers the same. */
    private boolean kept(BlockPos pos) { return RandomSource.create(Mth.getSeed(pos) ^ 0x5E771E3L).nextFloat() < share; }

    @Override
    public StructureTemplate.StructureEntityInfo processEntity(LevelReader level, BlockPos seed, StructureTemplate.StructureEntityInfo raw, StructureTemplate.StructureEntityInfo now, StructurePlaceSettings settings, StructureTemplate template) {
        CompoundTag t = now.nbt.copy();
        boolean changed = refit(t);
        if (t.contains("VillagerData") && t.contains("Offers")) { t.remove("Offers"); changed = true; }
        // the people of the mushroom village were saved as children for the next 1200 hours: they would never work. Three of four are grown up now
        if (t.contains("VillagerData") && t.getInt("Age") < -1000000) { t.putInt("Age", RandomSource.create(Mth.getSeed(now.blockPos)).nextInt(4) == 0 ? -24000 : 0); changed = true; }
        return changed ? new StructureTemplate.StructureEntityInfo(now.pos, now.blockPos, t) : now;
    }

    private boolean refit(CompoundTag t) {
        boolean changed = false;
        String table = loot.get(t.getString("LootTable"));
        if (table != null) { t.putString("LootTable", table); changed = true; }
        String item = items.get(t.getString("id"));
        if (item != null) { t.putString("id", item); t.remove("components"); changed = true; }
        for (String k : t.getAllKeys().toArray(String[]::new)) changed |= inside(t.get(k));
        return changed;
    }

    private boolean inside(Tag t) {
        if (t instanceof CompoundTag c) return refit(c);
        boolean changed = false;
        if (t instanceof ListTag l && (l.getElementType() == Tag.TAG_COMPOUND || l.getElementType() == Tag.TAG_LIST)) for (Tag x : l) changed |= inside(x);
        return changed;
    }

    @Override protected StructureProcessorType<?> getType() { return Settlements.BY_AGE.get(); }
}
