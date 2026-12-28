package dev.convergence.wildorchard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** The seed a fruit may give on top when it is sliced on a chopping board. Which fruit and how often: data map wildorchard:bonus_seed for items. */
public record BonusSeed(Item seed, float chance) {
    static final DataMapType<Item, BonusSeed> MAP = DataMapType.builder(WildOrchard.id("bonus_seed"), Registries.ITEM, RecordCodecBuilder.<BonusSeed>create(i -> i.group(
        BuiltInRegistries.ITEM.byNameCodec().fieldOf("seed").forGetter(BonusSeed::seed), Codec.floatRange(0, 1).fieldOf("chance").forGetter(BonusSeed::chance)).apply(i, BonusSeed::new))).build();

    /** One more seed, or nothing. */
    public static ItemStack roll(ItemStack fruit, RandomSource random) {
        BonusSeed bonus = fruit.getItemHolder().getData(MAP);
        return bonus != null && random.nextFloat() < bonus.chance ? new ItemStack(bonus.seed) : ItemStack.EMPTY;
    }
}
