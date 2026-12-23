package dev.convergence.flavorbuffs;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Drinks. Some mods' juices are no food to the game, so they would get no flavor: the list in flavorbuffs_drinks.json says
 * which items are drinks. Redstone makes a drink last longer, glowstone makes it stronger, like potions. The infusion is a
 * component on the drink, so every drink can have it. tools/drinks.py writes the recipes from the same list.
 */
final class Drinks {
    enum Infusion implements StringRepresentable {
        CAFFEINATED("caffeinated", 2.5, 0), POTENT("potent", 0.5, 1);

        static final Codec<Infusion> CODEC = StringRepresentable.fromEnum(Infusion::values);
        final String id;
        final double duration;
        final int amplifier;

        Infusion(String id, double duration, int amplifier) { this.id = id; this.duration = duration; this.amplifier = amplifier; }

        @Override public String getSerializedName() { return id; }
    }

    /** What a drink without food values counts as. */
    private static final FoodProperties SIP = new FoodProperties.Builder().nutrition(4).saturationModifier(0).alwaysEdible().build();
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, FlavorBuffs.MODID);
    static final DeferredHolder<DataComponentType<?>, DataComponentType<Infusion>> INFUSION = COMPONENTS.register("infusion", () ->
            DataComponentType.<Infusion>builder().persistent(Infusion.CODEC).networkSynchronized(ByteBufCodecs.idMapper(i -> Infusion.values()[i], Infusion::ordinal)).build());
    private static final List<String> IDS = read();
    private static Set<Item> all;

    static void register(IEventBus bus) { COMPONENTS.register(bus); InfusingRecipe.register(bus); }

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

    static Infusion infusion(ItemStack stack) { return stack.get(INFUSION.get()); }

    /** The effects a drink has of its own, changed by its infusion. */
    static MobEffectInstance infused(MobEffectInstance e, Infusion by) {
        return by == null ? new MobEffectInstance(e) : new MobEffectInstance(e.getEffect(), Math.max(1, (int) (e.getDuration() * by.duration)), e.getAmplifier() + by.amplifier, e.isAmbient(), e.isVisible(), e.showIcon());
    }

    private Drinks() {}
}
