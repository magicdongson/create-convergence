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
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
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

/**
 * Armor and tools for the pack's alloys (bronze, brass, constantan), read from alloygear_materials.json; alloy set
 * bonuses and tool perks (alloygear_bonuses.json); tools made of a head and a handle (alloygear_modular.json); molten metals and cast heads for Create Weaponry
 * (alloygear_casting.json); trim material effects scaled by armour tier (alloygear_trims.json). See DESIGN.md.
 */
@Mod(AlloyGear.MODID)
public final class AlloyGear {
    public static final String MODID = "alloygear";
    static final Logger LOG = LoggerFactory.getLogger("AlloyGear");
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MODID);
    static final DeferredRegister<ArmorMaterial> ARMOR = DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);
    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    /** Black steel's Rend: -1 armour per level. */
    static final Holder<MobEffect> RENDED = EFFECTS.register("rended", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x3A2F3F) {}
            .addAttributeModifier(Attributes.ARMOR, rl("rended"), -1.0, AttributeModifier.Operation.ADD_VALUE));
    static final List<DeferredHolder<Item, ? extends Item>> TOOLS = new ArrayList<>();
    static final List<DeferredHolder<Item, ? extends Item>> ARMORS = new ArrayList<>();
    private static final ArmorItem.Type[] SLOTS = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};

    static ResourceLocation rl(String path) { return ResourceLocation.fromNamespaceAndPath(MODID, path); }

    static JsonObject json(String name) {
        try (var in = AlloyGear.class.getResourceAsStream("/" + name)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException("alloygear: " + name + " missing or broken", e);
        }
    }

    public AlloyGear(IEventBus modBus, ModContainer container) {
        JsonObject root = json("alloygear_materials.json");
        for (JsonElement el : root.getAsJsonArray("materials")) material(el.getAsJsonObject());
        Casting.register(modBus, json("alloygear_casting.json"), json("alloygear_fluid_colours.json"));
        Modular.register(modBus, json("alloygear_modular.json"));
        TrimData.load(json("alloygear_trims.json"));
        AlloyBonuses.load(json("alloygear_bonuses.json"));
        ARMOR.register(modBus);
        ITEMS.register(modBus);
        EFFECTS.register(modBus);
        TrimData.ATTRIBUTES.register(modBus);
        modBus.addListener((EntityAttributeModificationEvent e) -> TrimData.EFFECTS.values().forEach(fx -> {
            if (fx.holder != null) e.add(EntityType.PLAYER, fx.holder);
        }));
        TrimEffects.register();
        AlloyBonuses.register();
        ModularEvents.register();
        ItemBalance.register();
        MagicArmor.register();
        if (ModList.get().isLoaded("create")) DepotRepair.register();
        container.registerConfig(ModConfig.Type.SERVER, ModularConfig.SPEC);
        if (FMLEnvironment.dist == Dist.CLIENT) AlloyClient.init(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            String tab = e.getTabKey().location().toString();
            if (tab.equals("minecraft:combat")) {
                TOOLS.stream().filter(h -> h.getId().getPath().endsWith("_sword") || h.getId().getPath().endsWith("_axe")).forEach(h -> e.accept(h.get()));
                ARMORS.forEach(h -> e.accept(h.get()));
            } else if (tab.equals("minecraft:tools_and_utilities")) {
                TOOLS.stream().filter(h -> !h.getId().getPath().endsWith("_sword")).forEach(h -> e.accept(h.get()));
            } else if (tab.equals("minecraft:ingredients")) {
                Casting.HEADS.forEach(h -> e.accept(h.get()));
                Modular.HANDLE_ITEMS.forEach(h -> e.accept(h.get()));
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
