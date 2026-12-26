package dev.convergence.supergear;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;

@Mod(SuperGear.ID)
public final class SuperGear {
    public static final String ID = "supergear";
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ID);
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GearColors>> COLORS = COMPONENTS.register("colors",
            () -> DataComponentType.<GearColors>builder().persistent(GearColors.CODEC).networkSynchronized(GearColors.STREAM).build());

    /** Players have at most 30 armor and 20 toughness: the set fills both, and three pieces fill the armor. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MATERIAL = MATERIALS.register("convergence", () -> new ArmorMaterial(
            Map.of(ArmorItem.Type.HELMET, 8, ArmorItem.Type.CHESTPLATE, 14, ArmorItem.Type.LEGGINGS, 11, ArmorItem.Type.BOOTS, 8, ArmorItem.Type.BODY, 14),
            45, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(SuperGear.ALLOY.get()), List.of(new ArmorMaterial.Layer(id("convergence"))), 5, 0.25F));

    public static final DeferredItem<ConvergenceArmor> HELMET = ITEMS.register("convergence_helmet", () -> new ConvergenceArmor(ArmorItem.Type.HELMET));
    public static final DeferredItem<ConvergenceArmor> CHESTPLATE = ITEMS.register("convergence_chestplate", () -> new ConvergenceArmor(ArmorItem.Type.CHESTPLATE));
    public static final DeferredItem<ConvergenceArmor> LEGGINGS = ITEMS.register("convergence_leggings", () -> new ConvergenceArmor(ArmorItem.Type.LEGGINGS));
    public static final DeferredItem<ConvergenceArmor> BOOTS = ITEMS.register("convergence_boots", () -> new ConvergenceArmor(ArmorItem.Type.BOOTS));
    public static final DeferredItem<Item> ALLOY = ITEMS.registerSimpleItem("convergent_alloy", new Item.Properties().fireResistant().rarity(Rarity.EPIC));
    public static final DeferredItem<Item> CORE = ITEMS.registerSimpleItem("convergence_core", new Item.Properties().fireResistant().rarity(Rarity.EPIC));
    /** The pieces halfway through: metal sets go into the frame, mage sets turn it into an infused one. */
    public static final java.util.List<DeferredItem<Item>> FRAMES = java.util.stream.Stream.of("helmet", "chestplate", "leggings", "boots")
            .map(n -> ITEMS.registerSimpleItem("convergence_" + n + "_frame", new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC))).toList();

    static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DyePlates>> DYE = RECIPES.register("dye_plates", () -> new SimpleCraftingRecipeSerializer<>(DyePlates::new));

    static {
        TABS.register("convergence", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.supergear")).icon(() -> CHESTPLATE.get().getDefaultInstance())
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
    }

    public SuperGear(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        ITEMS.register(bus);
        COMPONENTS.register(bus);
        MATERIALS.register(bus);
        RECIPES.register(bus);
        TABS.register(bus);
        Powers.register(bus);
        Buffs.register(bus);
        bus.addListener(Net::register);
        bus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(SuperGear::washing));
    }

    /** A water cauldron gives a piece its first colors back, as it does with leather. */
    private static void washing() {
        for (var piece : List.of(HELMET, CHESTPLATE, LEGGINGS, BOOTS)) CauldronInteraction.WATER.map().put(piece.get(), (state, level, pos, player, hand, stack) -> {
            if (!stack.has(COLORS.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!level.isClientSide) {
                stack.remove(COLORS.get());
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        });
    }

    static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }

    public static GearColors colors(ItemStack s) { return s.getOrDefault(COLORS.get(), GearColors.DEFAULT); }
}
