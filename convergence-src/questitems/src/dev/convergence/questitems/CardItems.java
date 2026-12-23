package dev.convergence.questitems;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Where the items are on each quest picture. The quest generator writes the list next to the pictures (quest_art.py). */
public final class CardItems {
    /** A square on a picture, as fractions of its width and height. */
    public record Spot(double x, double y, double w, double h, ItemStack stack) {}

    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath("convergence", "quest_items.json");
    private static Map<String, List<Spot>> pictures = Map.of();

    static void load(ResourceManager manager) {
        Map<String, List<Spot>> found = new HashMap<>();
        for (Resource res : manager.getResourceStack(FILE)) {
            try (Reader in = res.openAsReader()) {
                for (Map.Entry<String, JsonElement> e : JsonParser.parseReader(in).getAsJsonObject().entrySet()) {
                    JsonObject pic = e.getValue().getAsJsonObject();
                    double w = pic.get("w").getAsDouble(), h = pic.get("h").getAsDouble();
                    List<Spot> spots = new ArrayList<>();
                    for (JsonElement s : pic.getAsJsonArray("items")) {
                        JsonArray a = s.getAsJsonArray();
                        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(a.get(4).getAsString()));
                        if (item == Items.AIR) continue;
                        spots.add(new Spot(a.get(0).getAsDouble() / w, a.get(1).getAsDouble() / h, a.get(2).getAsDouble() / w, a.get(3).getAsDouble() / h, new ItemStack(item)));
                    }
                    found.put(e.getKey(), spots);
                }
            } catch (Exception ex) {
                QuestItems.LOG.warn("could not read {} from {}", FILE, res.sourcePackId(), ex);
            }
        }
        pictures = found;
        QuestItems.LOG.info("{} quest pictures with items", found.size());
    }

    /** The item under a point of a picture that is drawn at x, y with size w, h, or null. */
    public static Spot at(String picture, double mouseX, double mouseY, double x, double y, double w, double h) {
        int from = picture.lastIndexOf('/') + 1, to = picture.lastIndexOf('.');
        List<Spot> spots = to > from && picture.startsWith("convergence:textures/quests/") ? pictures.get(picture.substring(from, to)) : null;
        if (spots == null || w <= 0 || h <= 0) return null;
        double px = (mouseX - x) / w, py = (mouseY - y) / h;
        for (Spot s : spots) if (px >= s.x && px < s.x + s.w && py >= s.y && py < s.y + s.h) return s;
        return null;
    }
}
