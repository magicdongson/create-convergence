package dev.convergence.finder;

import com.google.gson.JsonParser;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Pages for things no recipe or loot table leads to: caught, laid, sheared, traded. The texts come from finder/info.py. */
@EmiEntrypoint
public final class Notes implements EmiPlugin {
    @Override
    public void register(EmiRegistry emi) {
        int pages = 0;
        try (var in = new InputStreamReader(Notes.class.getResourceAsStream("/assets/finder/notes.json"), StandardCharsets.UTF_8)) {
            for (var e : JsonParser.parseReader(in).getAsJsonArray()) {
                List<EmiIngredient> of = new ArrayList<>();
                String first = null;
                for (var i : e.getAsJsonObject().getAsJsonArray("items")) {
                    var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(i.getAsString()));
                    if (item.isEmpty()) continue;
                    if (first == null) first = i.getAsString();
                    of.add(EmiStack.of(item.get()));
                }
                if (first == null) continue;
                emi.addRecipe(new EmiInfoRecipe(of, List.of(Component.literal(e.getAsJsonObject().get("text").getAsString())), ResourceLocation.fromNamespaceAndPath("finder", "/notes/" + first.replace(':', '/'))));
                pages++;
            }
        } catch (Exception x) {
            Finder.LOG.error("Finder could not read its notes", x);
        }
        Finder.LOG.info("Finder: {} notes on where things come from", pages);
    }
}
