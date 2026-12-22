package dev.convergence.flavorbuffs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Dishes for modded animal drops, read from flavorbuffs_foods.json (also the source of their recipes, art and lang). */
final class Dishes {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, FlavorBuffs.MODID);
    static final List<DeferredHolder<Item, Item>> ALL = new ArrayList<>();
    /** item id -> effect specs ("effect:seconds[:amp]"), the dish's base flavor before processing-depth scaling */
    static final Map<String, List<String>> EFFECTS = new LinkedHashMap<>();

    static void register(IEventBus modBus) {
        JsonObject root;
        try (var in = Dishes.class.getResourceAsStream("/flavorbuffs_foods.json")) {
            root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            FlavorBuffs.LOG.error("flavorbuffs_foods.json missing or broken, no dishes registered", e);
            return;
        }
        for (JsonElement el : root.getAsJsonArray("foods")) {
            JsonObject f = el.getAsJsonObject();
            String id = f.get("id").getAsString();
            boolean bowl = f.has("bowl") && f.get("bowl").getAsBoolean();
            FoodProperties.Builder food = new FoodProperties.Builder()
                    .nutrition(f.get("nutrition").getAsInt())
                    .saturationModifier(f.get("saturation").getAsFloat());
            if (f.has("fast") && f.get("fast").getAsBoolean()) food.fast();
            if (bowl) food.usingConvertsTo(Items.BOWL);
            Item.Properties props = new Item.Properties().food(food.build());
            if (bowl) props.stacksTo(16).craftRemainder(Items.BOWL);
            ALL.add(ITEMS.register(id, () -> new Item(props)));
            List<String> effs = new ArrayList<>();
            f.getAsJsonArray("effects").forEach(e -> effs.add(e.getAsString()));
            EFFECTS.put(FlavorBuffs.MODID + ":" + id, effs);
        }
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().location().equals(net.minecraft.resources.ResourceLocation.withDefaultNamespace("food_and_drinks"))) ALL.forEach(h -> e.accept(h.get()));
        });
    }
}
