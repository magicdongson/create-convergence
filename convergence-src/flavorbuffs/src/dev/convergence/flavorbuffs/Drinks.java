package dev.convergence.flavorbuffs;

import com.google.gson.JsonParser;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Some mods' juices are no food to the game, so they would get no flavor: flavorbuffs_drinks.json (from tools/infusions.py)
 * lists the drinks that count anyway.
 */
final class Drinks {
    /** Drinks and sweets that hold caffeine by themselves. */
    static final TagKey<Item> COFFEE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(FlavorBuffs.MODID, "coffee"));
    /** What a drink without food values counts as. */
    private static final FoodProperties SIP = new FoodProperties.Builder().nutrition(4).saturationModifier(0).alwaysEdible().build();
    private static final List<String> IDS = read();
    private static Set<Item> all;

    private static List<String> read() {
        try (var in = Drinks.class.getResourceAsStream("/flavorbuffs_drinks.json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray().asList().stream().map(e -> e.getAsString()).toList();
        } catch (IOException | RuntimeException e) {
            FlavorBuffs.LOG.warn("Could not read the drinks", e);
            return List.of();
        }
    }

    /** Only once every item is registered. */
    static Set<Item> all() {
        if (all == null) {
            Set<Item> found = new LinkedHashSet<>();
            for (String id : IDS) {
                Item i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
                if (i != Items.AIR) found.add(i);
            }
            all = found;
        }
        return all;
    }

    /** The food values that count for the flavor of an item; null if it is neither food nor one of the drinks. */
    static FoodProperties food(ItemStack stack) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (!all().contains(stack.getItem())) return food;
        if (food == null) return SIP;
        // a drink hardly feeds, which must not make its flavor shorter than that of a small meal
        return food.nutrition() >= SIP.nutrition() ? food
            : new FoodProperties(SIP.nutrition(), food.saturation(), food.canAlwaysEat(), food.eatSeconds(), food.usingConvertsTo(), food.effects());
    }

    static boolean consumable(Item item) { return item.components().has(DataComponents.FOOD) || all().contains(item); }

    private Drinks() {}
}
