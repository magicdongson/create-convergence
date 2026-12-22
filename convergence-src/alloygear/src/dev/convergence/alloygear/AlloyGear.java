package dev.convergence.alloygear;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/** Armor and tools for the pack's alloys (bronze, brass, constantan), read from alloygear_materials.json. */
@Mod(AlloyGear.MODID)
public final class AlloyGear {
    public static final String MODID = "alloygear";
    static final Logger LOG = LoggerFactory.getLogger("AlloyGear");
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MODID);
    static final DeferredRegister<ArmorMaterial> ARMOR = DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);
    static final List<DeferredHolder<Item, ? extends Item>> TOOLS = new ArrayList<>();
    static final List<DeferredHolder<Item, ? extends Item>> ARMORS = new ArrayList<>();
    private static final ArmorItem.Type[] SLOTS = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};

    public AlloyGear(IEventBus modBus) {
        JsonObject root;
        try (var in = AlloyGear.class.getResourceAsStream("/alloygear_materials.json")) {
            root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            LOG.error("alloygear_materials.json missing or broken, no gear registered", e);
            return;
        }
        for (JsonElement el : root.getAsJsonArray("materials")) material(el.getAsJsonObject());
        ARMOR.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            String tab = e.getTabKey().location().toString();
            if (tab.equals("minecraft:combat")) {
                TOOLS.stream().filter(h -> h.getId().getPath().endsWith("_sword") || h.getId().getPath().endsWith("_axe")).forEach(h -> e.accept(h.get()));
                ARMORS.forEach(h -> e.accept(h.get()));
            } else if (tab.equals("minecraft:tools_and_utilities")) {
                TOOLS.stream().filter(h -> !h.getId().getPath().endsWith("_sword")).forEach(h -> e.accept(h.get()));
            }
        });
    }

    private static void material(JsonObject m) {
        String name = m.get("id").getAsString();
        TagKey<Item> repairTag = TagKey.create(Registries.ITEM, ResourceLocation.parse(m.get("repair").getAsString()));
        Supplier<Ingredient> repair = () -> Ingredient.of(repairTag);
        int ench = m.get("enchantability").getAsInt();

        JsonObject a = m.getAsJsonObject("armor");
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        for (ArmorItem.Type t : SLOTS) defense.put(t, a.get(t.getName()).getAsInt());
        defense.put(ArmorItem.Type.BODY, a.get("chestplate").getAsInt());
        float toughness = a.get("toughness").getAsFloat(), knockback = a.get("knockback").getAsFloat();
        int mult = a.get("durability").getAsInt();
        DeferredHolder<ArmorMaterial, ArmorMaterial> mat = ARMOR.register(name, () -> new ArmorMaterial(defense, ench, SoundEvents.ARMOR_EQUIP_IRON,
                repair, List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MODID, name))), toughness, knockback));
        for (ArmorItem.Type t : SLOTS)
            ARMORS.add(ITEMS.register(name + "_" + t.getName(), () -> new ArmorItem(mat, t, new Item.Properties().durability(t.getDurability(mult)))));

        JsonObject t = m.getAsJsonObject("tool");
        Tier tier = new SimpleTier(TagKey.create(Registries.BLOCK, ResourceLocation.parse(t.get("incorrect").getAsString())),
                t.get("uses").getAsInt(), t.get("speed").getAsFloat(), t.get("damage").getAsFloat(), ench, repair);
        // the same base damage and speed as vanilla's iron tools; the tier adds its own damage bonus
        TOOLS.add(ITEMS.register(name + "_sword", () -> new SwordItem(tier, new Item.Properties().attributes(SwordItem.createAttributes(tier, 3, -2.4F)))));
        TOOLS.add(ITEMS.register(name + "_pickaxe", () -> new PickaxeItem(tier, new Item.Properties().attributes(DiggerItem.createAttributes(tier, 1.0F, -2.8F)))));
        TOOLS.add(ITEMS.register(name + "_axe", () -> new AxeItem(tier, new Item.Properties().attributes(DiggerItem.createAttributes(tier, 6.0F, -3.1F)))));
        TOOLS.add(ITEMS.register(name + "_shovel", () -> new ShovelItem(tier, new Item.Properties().attributes(DiggerItem.createAttributes(tier, 1.5F, -3.0F)))));
        TOOLS.add(ITEMS.register(name + "_hoe", () -> new HoeItem(tier, new Item.Properties().attributes(DiggerItem.createAttributes(tier, -2.0F, -1.0F)))));
    }
}
