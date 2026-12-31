package dev.convergence.finder;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The trades of Archie, the dinosaur hunter: his mod brings no page for them. Read from the recipes the server sent, so changes of the pack show. */
@EmiEntrypoint
public final class Trades implements EmiPlugin {
    private static final ResourceLocation KIND = ResourceLocation.parse("ec_ad:archie_trade");

    @Override
    public void register(EmiRegistry emi) {
        var type = BuiltInRegistries.RECIPE_TYPE.getOptional(KIND);
        if (type.isEmpty()) return;
        var egg = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("ec_ad:archie_spawn_egg")).orElse(Items.EMERALD);
        var tab = new EmiRecipeCategory(KIND, EmiStack.of(egg)) {
            @Override public Component getName() { return Component.literal("Archie's Trades"); }
        };
        emi.addCategory(tab);
        int n = 0;
        var ops = Minecraft.getInstance().level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        for (RecipeHolder<?> r : emi.getRecipeManager().getRecipes()) {
            if (r.value().getType() != type.get()) continue;
            try {
                emi.addRecipe(new Trade(tab, r.id(), Recipe.CODEC.encodeStart(ops, r.value()).getOrThrow().getAsJsonObject()));
                n++;
            } catch (RuntimeException x) { Finder.LOG.error("Finder cannot show the trade {}", r.id(), x); }
        }
        Finder.LOG.info("Finder: {} trades of Archie", n);
    }

    private static final class Trade extends BasicEmiRecipe {
        private final List<Component> lines = new ArrayList<>();

        Trade(EmiRecipeCategory tab, ResourceLocation id, JsonObject o) {
            super(tab, id, 160, 0);
            inputs.add(stack(o.getAsJsonObject("input"), true));
            if (o.has("addition") && o.get("addition").isJsonObject()) inputs.add(stack(o.getAsJsonObject("addition"), true));
            for (var e : o.getAsJsonArray("output")) outputs.add(stack(e.getAsJsonObject(), false));
            JsonObject first = o.getAsJsonArray("output").get(0).getAsJsonObject();
            if (outputs.size() > 1) lines.add(Component.literal("One of these"));
            else if (least(first) != most(first)) lines.add(Component.literal("Gives " + least(first) + " to " + most(first)));
            if (o.has("requirement")) {
                String key = "advancement." + ResourceLocation.parse(o.get("requirement").getAsString()).getPath() + ".title";
                lines.add(Component.literal("After: ").append(Component.translatable(key)));
            }
            height = 20 + 10 * lines.size();
        }

        private static int least(JsonObject o) { return o.has("min") ? o.get("min").getAsInt() : 1; }
        private static int most(JsonObject o) { return o.has("max") ? o.get("max").getAsInt() : least(o); }
        private static EmiStack stack(JsonObject o, boolean asked) {
            var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(o.get("item").getAsString())).orElseThrow();
            return EmiStack.of(new ItemStack(item), asked ? most(o) : least(o));
        }

        @Override public void addWidgets(WidgetHolder w) {
            int x = 0;
            for (EmiIngredient i : inputs) { w.addSlot(i, x, 1); x += 18; }
            w.addTexture(EmiTexture.EMPTY_ARROW, x + 4, 1);
            x += 32;
            for (EmiStack s : outputs) { w.addSlot(s, x, 1).recipeContext(this); x += 18; }
            for (int i = 0; i < lines.size(); i++) w.addText(lines.get(i), 0, 21 + 10 * i, 0x404040, false);
        }
    }
}
