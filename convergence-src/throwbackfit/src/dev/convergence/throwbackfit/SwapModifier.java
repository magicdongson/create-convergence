package dev.convergence.throwbackfit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Now and then a find takes the place of an ordinary stack, so the chest holds something new but not more. */
public final class SwapModifier extends LootModifier {
    public static final MapCodec<SwapModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).and(i.group(
            ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(m -> m.table),
            Codec.floatRange(0, 1).fieldOf("chance").forGetter(m -> m.chance))).apply(i, SwapModifier::new));

    private final ResourceKey<LootTable> table;
    private final float chance;

    public SwapModifier(LootItemCondition[] conditions, ResourceKey<LootTable> table, float chance) { super(conditions); this.table = table; this.chance = chance; }

    @SuppressWarnings("deprecation")   // the plain roll: the other one would run every loot modifier on the find again
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext c) {
        if (c.getRandom().nextFloat() >= chance) return loot;
        List<Integer> plain = new ArrayList<>();
        for (int i = 0; i < loot.size(); i++) { ItemStack s = loot.get(i); if (s.getMaxStackSize() > 1 && s.getRarity() == Rarity.COMMON) plain.add(i); }
        if (plain.isEmpty()) return loot;
        int at = plain.get(c.getRandom().nextInt(plain.size()));
        c.getResolver().get(Registries.LOOT_TABLE, table).ifPresent(t -> { List<ItemStack> got = new ArrayList<>(); t.value().getRandomItemsRaw(c, got::add); if (!got.isEmpty()) loot.set(at, got.get(0)); });
        return loot;
    }

    @Override public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
