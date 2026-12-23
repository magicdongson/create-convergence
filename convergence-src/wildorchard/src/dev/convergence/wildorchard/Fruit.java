package dev.convergence.wildorchard;

import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;

/** One kind of fruit with everything that belongs to it. The blocks and items are filled in while WildOrchard registers them. */
public enum Fruit {
    APPLE("apple", "apple", "apple_slice", 4, 0.3F, 6),
    PEAR("pear", "pear", "pear_slice", 4, 0.3F, 7),
    PLUM("plum", "plum", "plum_slice", 3, 0.4F, 6),
    ORANGE("orange", "orange", "orange_slice", 4, 0.4F, 6),
    LEMON("lemon", "lemon", "lemon_slice", 2, 0.2F, 6),
    CHERRY("cherry", "cherries", "pitted_cherries", 3, 0.3F, 7);

    public final String id, fruitId, sliceId;
    /** How far the ripe fruit reaches down from the leaves, in pixels. */
    final int length;
    final FoodProperties food;
    /** Ordinary leaves that can carry this fruit in the wild. */
    public final TagKey<Block> hosts;
    public final TreeGrower grower;

    DeferredHolder<Item, Item> own;
    public DeferredHolder<Item, Item> slice;
    public DeferredHolder<Block, HangingFruitBlock> hanging;
    public DeferredHolder<Block, FruitLeavesBlock> leaves;
    public DeferredHolder<Block, ? extends Block> sapling;

    Fruit(String id, String fruitId, String sliceId, int nutrition, float saturation, int length) {
        this.id = id;
        this.fruitId = fruitId;
        this.sliceId = sliceId;
        this.length = length;
        food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
        hosts = TagKey.create(Registries.BLOCK, WildOrchard.id("bears/" + id));
        grower = new TreeGrower(WildOrchard.ID + ":" + id, Optional.empty(),
            Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, WildOrchard.id(id + "_tree"))), Optional.empty());
    }

    public Item item() { return own == null ? Items.APPLE : own.get(); }

    /** The fruit these wild leaves carry, or null. */
    static Fruit on(BlockState leaves) {
        for (Fruit f : values()) if (leaves.is(f.hosts)) return f;
        return null;
    }
}
