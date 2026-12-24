package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.google.gson.stream.JsonWriter;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.TagEmiIngredient;
import dev.emi.emi.api.widget.TextWidget;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.runtime.EmiReloadManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.fml.ModList;
import org.joml.Matrix4f;

/** Writes everything EMI knows for the website: recipes.json and pictures of the items (sheet_N.png). tools/recipe_book.py makes the web page's files from them. */
final class Recipes {
    private static final int ICON = 32, COLS = 64, PER = COLS * COLS;
    private static final Map<String, Integer> ids = new HashMap<>();
    private static final List<EmiStack> stacks = new ArrayList<>();
    private static final Map<String, Integer> listIds = new LinkedHashMap<>();
    private static final List<Object[]> lists = new ArrayList<>();
    private static final Map<Object, EmiStack> bare = new HashMap<>();
    private static final Path OUT = mc.gameDirectory.toPath().resolve("recipes");

    static void main() throws IOException {
        create();
        // Thaumaturge calls everything "Unknown Aspect" until the player has found it
        run(() -> { try {
            Class<?> k = Class.forName("com.leclowndu93150.thaumaturge.api.aspect.AspectKnowledge"), a = Class.forName("com.leclowndu93150.thaumaturge.api.aspect.AspectKnowledgeAccess");
            Object known = k.getField("KNOWN").get(null);
            a.getMethod("bind", java.util.function.Function.class).invoke(null, (java.util.function.Function<Object, Object>) x -> known);
        } catch (ReflectiveOperationException e) { log("aspects stay unknown: " + e); } });
        check("EMI is ready", until(EmiReloadManager::isLoaded, 400000));
        sleep(3000);
        Files.createDirectories(OUT);
        run(() -> { try { raw(); write(); } catch (IOException e) { throw new RuntimeException(e); } });
        for (int i = 0; i * PER < stacks.size(); i++) { int n = i; run(() -> { try { sheet(n); } catch (IOException e) { throw new RuntimeException(e); } }); sleep(100); }
        Guides.offhand(); // here because this is the one test with every mod
    }

    /** One number per item EMI tells apart; an item with other data counts as its own only where EMI says so. */
    private static int id(EmiStack s) {
        Object key = s.getKey();
        String k = s.getClass().getSimpleName() + "|" + s.getId();
        boolean plain = key instanceof Item && bare.computeIfAbsent(key, x -> EmiStack.of((Item) x)).isEqual(s) || s.getComponentChanges() == null || s.getComponentChanges().isEmpty();
        if (!plain) k += "|" + s.getComponentChanges();
        Integer n = ids.get(k);
        if (n == null) { ids.put(k, n = stacks.size()); stacks.add(plain && key instanceof Item ? bare.computeIfAbsent(key, x -> EmiStack.of((Item) x)) : s.copy().setAmount(1).setChance(1)); }
        return n;
    }

    private static int list(EmiIngredient i) {
        List<Integer> l = new ArrayList<>();
        for (EmiStack s : i.getEmiStacks()) if (!s.isEmpty()) { int n = id(s); if (!l.contains(n)) l.add(n); }
        String tag = i instanceof TagEmiIngredient t ? t.key.location().toString() : "";
        String k = tag + l;
        Integer n = listIds.get(k);
        if (n == null) { listIds.put(k, n = lists.size()); lists.add(new Object[]{tag, l}); }
        return n;
    }

    /** [number of the list, amount, chance] of each, or 0 for an empty place. */
    private static void ingredients(JsonWriter w, List<? extends EmiIngredient> all) throws IOException {
        w.beginArray();
        for (EmiIngredient i : all) {
            if (i == null || i.isEmpty()) { w.value(0); continue; }
            w.beginArray().value(list(i)).value(i.getAmount());
            if (i.getChance() != 1) w.value(Math.round(i.getChance() * 10000) / 10000.0);
            w.endArray();
        }
        w.endArray();
    }

    private static final java.lang.reflect.Field TEXT;
    static { try { TEXT = TextWidget.class.getDeclaredField("text"); TEXT.setAccessible(true); } catch (NoSuchFieldException e) { throw new RuntimeException(e); } }

    /** What is written on EMI's page of the recipe: seconds, experience, chances, descriptions. */
    private static List<String> texts(EmiRecipe r) {
        List<String> out = new ArrayList<>();
        try {
            r.addWidgets(new WidgetHolder() {
                @Override public int getWidth() { return r.getDisplayWidth(); }
                @Override public int getHeight() { return r.getDisplayHeight(); }
                @Override public <T extends Widget> T add(T t) {
                    if (t instanceof TextWidget x) try {
                        StringBuilder b = new StringBuilder();
                        ((net.minecraft.util.FormattedCharSequence) TEXT.get(x)).accept((i, st, c) -> { b.appendCodePoint(c); return true; });
                        if (!b.toString().isBlank()) out.add(b.toString().strip());
                    } catch (IllegalAccessException e) { throw new RuntimeException(e); }
                    return t;
                }
            });
        } catch (Throwable t) { /* a page that cannot be drawn without a screen has no text for us */ }
        return out;
    }

    /** Heat of Create's mixing and compacting; its page only draws it. */
    private static String heat(Object recipe) {
        try {
            String h = String.valueOf(recipe.getClass().getMethod("getRequiredHeat").invoke(recipe));
            return h.equals("NONE") ? "" : h.toLowerCase(java.util.Locale.ROOT);
        } catch (ReflectiveOperationException | RuntimeException e) { return ""; }
    }
    private static int number(Object recipe, String method) {
        try { return ((Number) recipe.getClass().getMethod(method).invoke(recipe)).intValue(); } catch (ReflectiveOperationException | RuntimeException e) { return 0; }
    }

    /** Every recipe as its mod writes it: chances, energy, research, aspects and the steps of an assembly, which pages of other mods only draw. */
    private static void raw() throws IOException {
        var ops = mc.level.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        int bad = 0;
        try (JsonWriter w = new JsonWriter(Files.newBufferedWriter(OUT.resolve("raw.json")))) {
            w.beginObject();
            for (var h : mc.level.getRecipeManager().getRecipes()) {
                String j = null;
                try { j = net.minecraft.world.item.crafting.Recipe.CODEC.encodeStart(ops, h.value()).result().map(Object::toString).orElse(null); } catch (Throwable t) { /* counted below */ }
                if (j == null) { bad++; continue; }
                w.name(h.id().toString()).jsonValue(j);
            }
            w.endObject();
        }
        log("recipes that cannot be written: " + bad);
    }

    private static void write() throws IOException {
        var m = EmiApi.getRecipeManager();
        int broken = 0, count = 0;
        Map<EmiRecipeCategory, Integer> cats = new LinkedHashMap<>();
        try (JsonWriter w = new JsonWriter(Files.newBufferedWriter(OUT.resolve("recipes.json")))) {
            w.beginObject().name("categories").beginArray();
            for (EmiRecipeCategory c : m.getCategories()) {
                cats.put(c, cats.size());
                w.beginObject().name("id").value(c.getId().toString()).name("name").value(c.getName().getString()).name("at");
                ingredients(w, m.getWorkstations(c));
                w.endObject();
            }
            w.endArray().name("recipes").beginArray();
            for (EmiRecipe r : m.getRecipes()) {
                if (!cats.containsKey(r.getCategory())) continue;
                java.io.StringWriter one = new java.io.StringWriter();
                try {
                    JsonWriter o = new JsonWriter(one);
                    o.beginObject().name("c").value(cats.get(r.getCategory())).name("id").value(r.getId() == null ? "" : r.getId().toString());
                    var back = r.getBackingRecipe();
                    if (back != null && back.value() instanceof ShapedRecipe s) {
                        o.name("w").value(s.getWidth()).name("i");
                        ingredients(o, s.getIngredients().stream().map(EmiIngredient::of).toList());
                    } else { o.name("i"); ingredients(o, r.getInputs()); }
                    o.name("k"); ingredients(o, r.getCatalysts());
                    o.name("o"); ingredients(o, r.getOutputs());
                    if (back != null) {
                        String h = heat(back.value());
                        if (!h.isEmpty()) o.name("heat").value(h);
                        int t = number(back.value(), "getProcessingDuration");
                        if (t > 0) o.name("ticks").value(t);
                    }
                    var text = texts(r);
                    if (!text.isEmpty()) { o.name("t").beginArray(); for (String t : text) o.value(t); o.endArray(); }
                    o.endObject();
                    o.flush();
                } catch (Throwable t) { if (broken++ < 5) log("broken recipe " + r.getId() + ": " + t); continue; }
                w.jsonValue(one.toString());
                count++;
            }
            w.endArray().name("lists").beginArray();
            for (Object[] l : lists) { w.beginArray().value((String) l[0]); for (Object n : (List<?>) l[1]) w.value((Integer) n); w.endArray(); }
            w.endArray().name("items").beginArray();
            for (EmiStack s : stacks) {
                w.beginObject().name("id").value(String.valueOf(s.getId())).name("kind").value(s.getClass().getSimpleName());
                String name;
                try { name = s.getName().getString(); } catch (Throwable t) { name = String.valueOf(s.getId()); }
                w.name("name").value(name);
                if (s.getKey() instanceof Item) try {
                    ItemStack st = s.getItemStack();
                    w.name("tip").beginArray();
                    var tip = st.getTooltipLines(Item.TooltipContext.of(mc.level), null, TooltipFlag.NORMAL);
                    for (int i = 1; i < tip.size(); i++) { String t = tip.get(i).getString(); if (!t.isBlank()) w.value(t); }
                    w.endArray();
                    w.name("stack").value(st.getMaxStackSize());
                    if (st.getMaxDamage() > 0) w.name("uses").value(st.getMaxDamage());
                    var f = st.getFoodProperties(null);
                    if (f != null) { w.name("food").value(f.nutrition()); w.name("sat").value(Math.round(f.saturation() * 10) / 10.0); }
                } catch (Throwable t) { throw new IOException("tooltip of " + s.getId(), t); }
                w.endObject();
            }
            w.endArray().name("mods").beginObject();
            for (var c : ModList.get().getMods()) w.name(c.getModId()).value(c.getDisplayName());
            w.endObject().endObject();
        }
        log("recipes " + count + ", broken " + broken + ", items " + stacks.size() + ", lists " + lists.size() + ", kinds " + cats.size());
        check("few recipes are broken", broken * 100 < count);
    }

    private static void sheet(int n) throws IOException {
        int size = ICON * COLS;
        TextureTarget t = new TextureTarget(size, size, true, false);
        t.setClearColor(0, 0, 0, 0);
        t.clear(false);
        t.bindWrite(true);
        var oldP = RenderSystem.getProjectionMatrix();
        var oldS = RenderSystem.getVertexSorting();
        float gui = COLS * 16;
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, gui, gui, 0, 1000, 21000), VertexSorting.ORTHOGRAPHIC_Z);
        var mv = RenderSystem.getModelViewStack();
        mv.pushMatrix().identity().translate(0, 0, -11000);
        RenderSystem.applyModelViewMatrix();
        Lighting.setupFor3DItems();
        int bad = 0;
        for (int i = n * PER; i < Math.min(stacks.size(), (n + 1) * PER); i++) {
            GuiGraphics g = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            int k = i - n * PER;
            try { stacks.get(i).render(g, k % COLS * 16, k / COLS * 16, 0, EmiIngredient.RENDER_ICON); } catch (Throwable x) { if (bad++ < 3) log("no picture of " + stacks.get(i).getId() + ": " + x); }
            try { g.flush(); } catch (Throwable x) { bad++; }
        }
        mv.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(oldP, oldS);
        try (NativeImage img = new NativeImage(size, size, false)) {
            RenderSystem.bindTexture(t.getColorTextureId());
            img.downloadTexture(0, false);
            img.flipY();
            img.writeToFile(OUT.resolve("sheet_" + n + ".png"));
        }
        t.destroyBuffers();
        mc.getMainRenderTarget().bindWrite(true);
        log("sheet " + n + ", without picture " + bad);
    }
}
