package dev.convergence.alloygear;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tools made of a head and a handle. The tool is its head: the tool's own item, wear, enchantments and every other piece
 * of data belong to the head, and the handle is one id next to them ({@link #HANDLE}). So a tool from before this system,
 * from a chest or from another mod's recipe is a head with an ordinary handle and needs no conversion.
 *
 * A head that has been on a tool is never the plain "..._head" item again, because recipes take that one as new. It is
 * {@link #BROKEN} or, once a press has worked on it, {@link #USED}: two items that no recipe takes, with the tool's id and
 * all its data in {@link #HEAD}.
 */
final class Modular {
    /** What a head off its handle remembers: the tool it was and everything that was stored on it. */
    record HeadData(ResourceLocation tool, DataComponentPatch data) {
        static final Codec<HeadData> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("tool").forGetter(HeadData::tool),
                DataComponentPatch.CODEC.optionalFieldOf("data", DataComponentPatch.EMPTY).forGetter(HeadData::data)).apply(i, HeadData::new));
        static final StreamCodec<RegistryFriendlyByteBuf, HeadData> STREAM = StreamCodec.composite(
                ResourceLocation.STREAM_CODEC, HeadData::tool, DataComponentPatch.STREAM_CODEC, HeadData::data, HeadData::new);
    }

    /** The tool is named because a smithing table turns it into another one: diamonds laid on are no netherite. */
    record Laid(ResourceLocation tool, int count) {
        static final Codec<Laid> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("tool").forGetter(Laid::tool), Codec.intRange(1, 64).fieldOf("count").forGetter(Laid::count)).apply(i, Laid::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Laid> STREAM = StreamCodec.composite(ResourceLocation.STREAM_CODEC, Laid::tool, ByteBufCodecs.VAR_INT, Laid::count, Laid::new);
    }

    /** One tool: its fresh head, its metal and how many ingots are in the head. */
    record Tool(Item item, Item head, String shape, Ingredient metal, int units, boolean selfRepair) {}

    record Handle(ResourceLocation id, ResourceLocation attribute, AttributeModifier.Operation operation, double amount, double spare, double xp) {}

    static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, AlloyGear.MODID);
    static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> HANDLE = COMPONENTS.register("handle",
            () -> DataComponentType.<ResourceLocation>builder().persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC).build());
    static final DeferredHolder<DataComponentType<?>, DataComponentType<HeadData>> HEAD = COMPONENTS.register("head",
            () -> DataComponentType.<HeadData>builder().persistent(HeadData.CODEC).networkSynchronized(HeadData.STREAM).cacheEncoding().build());
    /** Ingots laid on the tool or head, waiting for the press. */
    static final DeferredHolder<DataComponentType<?>, DataComponentType<Laid>> LAID = COMPONENTS.register("laid_metal",
            () -> DataComponentType.<Laid>builder().persistent(Laid.CODEC).networkSynchronized(Laid.STREAM).build());

    static final DeferredHolder<Item, HeadItem> BROKEN = AlloyGear.ITEMS.register("broken_tool_head", () -> new HeadItem(new Item.Properties().stacksTo(1)));
    static final DeferredHolder<Item, HeadItem> USED = AlloyGear.ITEMS.register("repaired_tool_head", () -> new HeadItem(new Item.Properties().stacksTo(1)));
    static final List<DeferredHolder<Item, Item>> HANDLE_ITEMS = new ArrayList<>();
    static final Map<ResourceLocation, Handle> HANDLES = new LinkedHashMap<>();

    static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, AlloyGear.MODID);
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, AlloyGear.MODID);
    static final DeferredHolder<RecipeType<?>, RecipeType<AssemblyRecipe>> ASSEMBLY = RECIPE_TYPES.register("tool_assembly", () -> RecipeType.simple(AlloyGear.rl("tool_assembly")));
    static final DeferredHolder<RecipeSerializer<?>, AssemblyRecipe.Serializer> ASSEMBLY_SERIALIZER = SERIALIZERS.register("tool_assembly", AssemblyRecipe.Serializer::new);

    private static JsonObject spec;
    private static volatile Map<Item, Tool> tools = Map.of();

    static void register(IEventBus bus, JsonObject root) {
        spec = root;
        for (JsonElement e : root.getAsJsonArray("handles")) {
            JsonObject h = e.getAsJsonObject();
            ResourceLocation id = ResourceLocation.parse(h.get("id").getAsString());
            AttributeModifier.Operation op = AttributeModifier.Operation.ADD_VALUE;
            if (h.has("operation")) for (AttributeModifier.Operation o : AttributeModifier.Operation.values()) if (o.getSerializedName().equals(h.get("operation").getAsString())) op = o;
            HANDLES.put(id, new Handle(id, h.has("attribute") ? ResourceLocation.parse(h.get("attribute").getAsString()) : null, op, number(h, "amount"), number(h, "spare"), number(h, "xp")));
            if (id.getNamespace().equals(AlloyGear.MODID)) HANDLE_ITEMS.add(AlloyGear.ITEMS.register(id.getPath(), () -> new Item(new Item.Properties())));
        }
        COMPONENTS.register(bus);
        RECIPE_TYPES.register(bus);
        SERIALIZERS.register(bus);
        bus.addListener((FMLLoadCompleteEvent e) -> tools = resolve());
    }

    private static double number(JsonObject o, String key) { return o.has(key) ? o.get(key).getAsDouble() : 0; }

    /** The tools of the mods that are here. */
    private static Map<Item, Tool> resolve() {
        Map<Item, Tool> out = new IdentityHashMap<>();
        JsonObject counts = spec.getAsJsonObject("types");
        for (JsonElement el : spec.getAsJsonArray("tools")) {
            JsonObject t = el.getAsJsonObject();
            JsonElement types = t.has("types") ? t.get("types") : spec.get("usual");
            JsonArray list = types.isJsonArray() ? types.getAsJsonArray() : spec.getAsJsonArray(types.getAsString());
            String metal = t.get("metal").getAsString();
            Ingredient with = metal.startsWith("#") ? Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(metal.substring(1)))) : Ingredient.of(item(metal));
            for (JsonElement ty : list) {
                String type = ty.getAsString();
                String head = t.has("heads") && t.getAsJsonObject("heads").has(type) ? t.getAsJsonObject("heads").get(type).getAsString() : t.get("head").getAsString().replace("{}", type);
                Item tool = item(t.get("tool").getAsString().replace("{}", type)), h = item(head);
                if (tool == Items.AIR || h == Items.AIR) continue;
                int units = t.has("units") && t.getAsJsonObject("units").has(type) ? t.getAsJsonObject("units").get(type).getAsInt() : counts.get(type).getAsInt();
                out.put(tool, new Tool(tool, h, type, with, units, t.has("self_repair")));
            }
        }
        AlloyGear.LOG.info("{} modular tools, {} handles", out.size(), HANDLES.size());
        return out;
    }

    private static Item item(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); }

    static Collection<Tool> all() { return tools.values(); }

    static Tool tool(Item item) { return tools.get(item); }

    static Tool tool(ItemStack stack) { return tools.get(stack.getItem()); }

    static boolean isHead(ItemStack stack) { return stack.getItem() instanceof HeadItem && stack.has(HEAD); }

    /** The bonus of the handle a tool was given at an anvil, or null. */
    static Handle handle(ItemStack tool) {
        ResourceLocation id = tool.get(HANDLE);
        return id == null || tool(tool) == null ? null : HANDLES.get(id);
    }

    static boolean isHandle(ItemStack stack) { return HANDLES.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem())); }

    static double bonus(double amount) { return amount * ModularConfig.get(ModularConfig.HANDLE_BONUS); }

    // ---------------------------------------------------------------- head off, head on
    /** The head of a tool that wore out. The handle is not part of it. */
    static ItemStack breakTool(ItemStack tool) {
        ItemStack bare = tool.copyWithCount(1);
        bare.set(DataComponents.DAMAGE, bare.getMaxDamage());
        return toHead(bare);
    }

    /** A tool's data as a loose head: broken at full wear, usable below. */
    private static ItemStack toHead(ItemStack tool) {
        ItemStack bare = tool.copy();
        Laid laid = bare.remove(LAID);
        bare.remove(HANDLE);
        ItemStack head = new ItemStack(bare.getDamageValue() >= bare.getMaxDamage() ? BROKEN.get() : USED.get());
        head.set(HEAD, new HeadData(BuiltInRegistries.ITEM.getKey(bare.getItem()), bare.getComponentsPatch()));
        if (laid != null) head.set(LAID, laid);
        return head;
    }

    /** The tool a loose head belongs to, with all its data and no handle. Empty when that item no longer exists. */
    static ItemStack toTool(ItemStack head) {
        HeadData d = head.get(HEAD);
        Item item = d == null ? Items.AIR : BuiltInRegistries.ITEM.get(d.tool());
        if (item == Items.AIR) return ItemStack.EMPTY;
        ItemStack tool = new ItemStack(item);
        tool.applyComponents(d.data());
        if (head.has(LAID)) tool.set(LAID, head.get(LAID));
        if (head.has(DataComponents.CUSTOM_NAME)) tool.set(DataComponents.CUSTOM_NAME, head.get(DataComponents.CUSTOM_NAME));
        return tool;
    }

    // ---------------------------------------------------------------- repair
    /** The tool itself, or the tool inside a loose head. Empty for anything a press cannot repair. */
    static ItemStack subject(ItemStack stack) {
        ItemStack tool = isHead(stack) ? toTool(stack) : stack;
        return tool(tool) != null && tool.isDamageableItem() ? tool : ItemStack.EMPTY;
    }

    static boolean mending(ItemStack tool) {
        for (var e : tool.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet())
            if (e.getKey().value().effects().has(EnchantmentEffectComponents.REPAIR_WITH_XP)) return true;
        return false;
    }

    /** Durability one ingot gives back: the head's full durability over the ingots it was cast from. */
    static double perIngot(ItemStack tool) {
        double units = tool(tool).units() * ModularConfig.get(ModularConfig.COST);
        double each = tool.getMaxDamage() / units;
        return ModularConfig.get(ModularConfig.ONLY_PRESS) && mending(tool) ? each * (1 + ModularConfig.get(ModularConfig.MENDING)) : each;
    }

    /** Ingots a full repair takes, at most a stack. */
    static int needed(ItemStack tool) {
        return Math.min(64, (int) Math.ceil(tool.getDamageValue() / perIngot(tool) - 1e-6));
    }

    /** Ingots laid on this tool or head. */
    static int laid(ItemStack stack) {
        Laid l = stack.get(LAID);
        ItemStack tool = l == null ? ItemStack.EMPTY : subject(stack);
        return tool.isEmpty() || !BuiltInRegistries.ITEM.getKey(tool.getItem()).equals(l.tool()) ? 0 : l.count();
    }

    static void lay(ItemStack stack, int count) {
        if (count > 0) stack.set(LAID, new Laid(BuiltInRegistries.ITEM.getKey(subject(stack).getItem()), count)); else stack.remove(LAID);
    }

    /** Whether this is the metal of the tool or head. */
    static boolean matches(ItemStack stack, ItemStack metal) {
        ItemStack tool = subject(stack);
        return !tool.isEmpty() && !metal.isEmpty() && tool(tool).metal().test(metal);
    }

    static boolean takes(ItemStack stack, ItemStack metal) { return matches(stack, metal) && laid(stack) < needed(subject(stack)); }

    /** What the press makes of a tool or head with metal on it. Empty when there is nothing to do. */
    static ItemStack pressed(ItemStack stack) {
        ItemStack tool = subject(stack);
        int laid = laid(stack);
        if (tool.isEmpty() || laid <= 0 || !tool.isDamaged()) return ItemStack.EMPTY;
        ItemStack out = tool.copyWithCount(1);
        int rest = Math.max(0, laid - needed(out)); // metal laid on before the tool was enchanted with Mending, say
        // the plain component: setDamageValue is closed to repairs
        out.set(DataComponents.DAMAGE, Math.max(0, out.getDamageValue() - (int) Math.ceil(laid * perIngot(out) - 1e-6)));
        lay(out, rest);
        return isHead(stack) ? toHead(out) : out;
    }

    /** Whether something other than the press may take wear off this tool. */
    static boolean refuses(ItemStack stack, int damage) {
        if (tools.isEmpty()) return false;
        Tool t = tool(stack);
        return t != null && ModularConfig.get(ModularConfig.ONLY_PRESS) && !(t.selfRepair() && stack.getDamageValue() - damage == 1);
    }

    static boolean onlyPress(ItemStack stack) { return tool(stack) != null && ModularConfig.get(ModularConfig.ONLY_PRESS); }

    private Modular() {}
}
