package dev.convergence.wildorchard;

import dev.convergence.wildorchard.mixin.CrownTypeAccess;
import dev.convergence.wildorchard.mixin.TrunkTypeAccess;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import vectorwing.farmersdelight.common.block.PieBlock;

@Mod(WildOrchard.ID)
public final class WildOrchard {
    public static final String ID = "wildorchard";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final DeferredRegister<TrunkPlacerType<?>> TRUNKS = DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, ID);
    private static final DeferredRegister<FoliagePlacerType<?>> CROWNS = DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, ID);
    static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<OrchardTrunk>> TRUNK = TRUNKS.register("orchard_trunk", () -> TrunkTypeAccess.create(OrchardTrunk.CODEC));
    static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<OrchardCrown>> CROWN = CROWNS.register("orchard_crown", () -> CrownTypeAccess.create(OrchardCrown.CODEC));
    private static final List<Supplier<Item>> SHOWN = new ArrayList<>();
    static final DeferredHolder<Block, CoffeeBushBlock> COFFEE_BUSH = BLOCKS.register("coffee_bush", () -> new CoffeeBushBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
        .noCollission().noOcclusion().instabreak().randomTicks().sound(SoundType.SWEET_BERRY_BUSH).ignitedByLava().pushReaction(PushReaction.DESTROY)));
    static final DeferredHolder<Item, Item> COFFEE_CHERRIES = item("coffee_cherries", p -> new Item(p.food(food(1, 0.2F).fast().build())));
    static final DeferredHolder<Item, Item> COFFEE_BEANS = item("coffee_beans", p -> new ItemNameBlockItem(COFFEE_BUSH.get(), p));

    static {
        FEATURES.register("wild_fruit", Wild.FruitFeature::new);
        for (Fruit f : Fruit.values()) {
            f.hanging = BLOCKS.register("hanging_" + f.fruitId, () -> new HangingFruitBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().noOcclusion()
                .instabreak().randomTicks().sound(SoundType.CAVE_VINES).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.DESTROY), f));
            f.leaves = BLOCKS.register(f.id + "_tree_leaves", () -> new FruitLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES), f));
            f.sapling = BLOCKS.register(f.id + "_sapling", () -> new SaplingBlock(f.grower, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)) {});
        }
        for (Fruit f : Fruit.values()) {
            if (f != Fruit.APPLE) f.own = item(f.fruitId, p -> new Item(p.food(f.food)));
            else SHOWN.add(() -> Items.APPLE);
        }
        for (Fruit f : Fruit.values()) f.slice = item(f.sliceId, p -> new Item(p.food(food(1, 0.3F).fast().build())));
        for (Fruit f : Fruit.values()) item(f.id + (f == Fruit.PLUM || f == Fruit.CHERRY ? "_pit" : "_seeds"), p -> new ItemNameBlockItem(f.sapling.get(), p));
        for (Fruit f : Fruit.values()) item(f.id + "_tree_leaves", p -> new BlockItem(f.leaves.get(), p));
        for (Fruit f : Fruit.values()) item(f.id + "_jam", p -> new Item(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(food(4, 0.4F).usingConvertsTo(Items.GLASS_BOTTLE).build())));
        for (Fruit f : Fruit.values()) if (f != Fruit.APPLE)  // apples have Farmer's Delight cider and pie
            item(f == Fruit.LEMON ? "lemonade" : f.id + "_juice", p -> new Drink(p, bottled(2, 0.4F)));
        for (Fruit f : Fruit.values()) if (f != Fruit.APPLE) {
            var slice = DeferredHolder.<Item, Item>create(Registries.ITEM, id(f.id + "_pie_slice"));
            var pie = BLOCKS.register(f.id + "_pie", () -> new PieBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE), slice));
            item(f.id + "_pie", p -> new BlockItem(pie.get(), p));
            item(f.id + "_pie_slice", p -> new Item(p.food(food(3, 0.3F).fast().build())));
        }
        // fruit of other mods: olives are pitted, the rest is sliced; what grows them already exists
        guest("natures_spirit", "pitted_olives", p -> new Item(p.food(food(1, 0.4F).fast().build())));
        guest("natures_spirit", "olive_pit", p -> new GuestSeedItem("natures_spirit:olive_sapling", p));
        guest("natures_spirit", "marinated_olives", p -> new Item(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(food(5, 0.7F).usingConvertsTo(Items.GLASS_BOTTLE).build())));
        guest("natures_spirit", "olive_focaccia", p -> new Item(p.food(food(8, 0.7F).build())));
        guest("natures_spirit", "olive_salad", p -> new Item(p.stacksTo(16).craftRemainder(Items.BOWL).food(food(7, 0.6F).usingConvertsTo(Items.BOWL).build())));
        guest("natures_spirit", "coconut_slice", p -> new Item(p.food(food(1, 0.4F).fast().build())));
        guest("natures_spirit", "coconut_water", p -> new Drink(p, bottled(2, 0.4F)));
        guest("natures_spirit", "coconut_macaroon", p -> new Item(p.food(food(3, 0.3F).fast().build())));
        guest("betternether", "black_apple_slice", p -> new Item(p.food(food(1, 0.4F).fast().build())));
        guest("betternether", "black_apple_jam", p -> new Item(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(food(4, 0.4F).usingConvertsTo(Items.GLASS_BOTTLE).build())));
        guest("upfall", "gildfruit_slice", p -> new Item(p.food(food(2, 0.5F).fast().build())));
        guest("upfall", "gildfruit_seeds", p -> new GuestSeedItem("upfall:gildroot_sapling", p));
        guest("upfall", "gildfruit_jam", p -> new Item(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(food(6, 0.6F).usingConvertsTo(Items.GLASS_BOTTLE).build())));
        for (String f : List.of("black_apple", "gildfruit")) {
            String mod = f.equals("gildfruit") ? "upfall" : "betternether";
            guest(mod, f + "_juice", p -> new Drink(p, bottled(3, 0.5F)));
            guest(mod, "dried_" + f, p -> new Item(p.food(food(3, 0.8F).fast().build())));
        }
        // variants: a slice holds a quarter of what the whole fruit does
        variant("minecraft", "golden_apple", 2, 0.6F, 1, 0, false);
        variant("minecraft", "enchanted_golden_apple", 2, 0.6F, 0, 1, true);
        variant("minecraft", "carrot", 1, 0.4F, 0, 0, false);
        variant("minecraft", "golden_carrot", 2, 0.8F, 0, 0, false);
        variant("create", "honeyed_apple", 2, 0.5F, 0, 0, false);
        variant("subterrous", "root_fruit", 1, 0.4F, 0, 0, true);
        variant("subterrous", "golden_root_fruit", 2, 0.8F, 0, 0, true);
        guest("natures_spirit", "dried_coconut", p -> new Item(p.food(food(2, 0.8F).fast().build())));
        for (Fruit f : Fruit.values()) item("dried_" + f.fruitId, p -> new Item(p.food(food(2, 0.8F).fast().build())));
        ITEMS.addAlias(id("dried_fruit"), id("dried_apple"));  // before every fruit had its own
        item("honey_glazed_carrots", p -> new Item(p.stacksTo(16).craftRemainder(Items.BOWL).food(food(8, 0.6F).usingConvertsTo(Items.BOWL).build())));
        guest("betternether", "black_apple_crumble", p -> new Item(p.stacksTo(16).craftRemainder(Items.BOWL).food(food(8, 0.6F).usingConvertsTo(Items.BOWL).build())));
        guest("subterrous", "root_fruit_stew", p -> new Item(p.stacksTo(16).craftRemainder(Items.BOWL).food(food(9, 0.7F).usingConvertsTo(Items.BOWL).build())));
        item("golden_fruit_salad", p -> new Item(p.stacksTo(16).craftRemainder(Items.BOWL).food(blessed(food(9, 1F).alwaysEdible().usingConvertsTo(Items.BOWL), 2, 0).build())));
        for (String n : List.of("roasted_coffee_beans", "ground_coffee")) item(n, Item::new);
        for (String n : List.of("coffee", "espresso", "iced_coffee", "iraqi_chai")) item(n, p -> new Drink(p, bottled(1, 0.2F)));
        for (String n : List.of("sun_fern_tea", "ice_fern_tea", "golden_sun_tea", "golden_ice_tea", "twin_fern_tea")) guest("legendarysurvivaloverhaul", n, p -> new Drink(p, bottled(1, 0.2F)));
        item("latte", p -> new Drink(p, bottled(3, 0.4F)));
        item("mocha", p -> new Drink(p, bottled(4, 0.4F)));
        item("chocolate_coffee_beans", p -> new Item(p.food(food(2, 0.3F).fast().alwaysEdible().build())));
        item("tiramisu", p -> new Item(p.food(food(8, 0.6F).build())));
        for (Fruit f : Fruit.values()) item(f.id + "_jam_toast", p -> new Item(p.food(food(7, 0.6F).build())));
        guest("betternether", "black_apple_jam_toast", p -> new Item(p.food(food(7, 0.6F).build())));
        guest("upfall", "gildfruit_jam_toast", p -> new Item(p.food(food(8, 0.7F).build())));
        ITEMS.addAlias(id("jam_toast"), id("cherry_jam_toast"));  // before every jam had its own toast, all of it was red
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.wildorchard")).icon(() -> new ItemStack(Fruit.PEAR.item()))
            .displayItems((params, out) -> SHOWN.forEach(i -> out.accept(i.get()))).build());
    }

    public WildOrchard(IEventBus bus, ModContainer container) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        FEATURES.register(bus);
        TABS.register(bus);
        TRUNKS.register(bus);
        CROWNS.register(bus);
        bus.addListener((RegisterDataMapTypesEvent e) -> e.register(BonusSeed.MAP));
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener(Wild::tick);
        // coffee only grows wild in new chunks; an old world gets it from the trader
        NeoForge.EVENT_BUS.addListener((WandererTradesEvent e) -> e.getGenericTrades().add(new BasicItemListing(3, new ItemStack(COFFEE_BEANS.get(), 2), 6, 1)));
    }

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }

    private static FoodProperties.Builder food(int nutrition, float saturation) { return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation); }

    private static FoodProperties.Builder bottled(int nutrition, float saturation) { return food(nutrition, saturation).alwaysEdible().usingConvertsTo(Items.GLASS_BOTTLE); }

    /** Adds as many quarters of a golden apple and of an enchanted golden apple as asked. */
    private static FoodProperties.Builder blessed(FoodProperties.Builder food, int golden, int enchanted) {
        int part = golden + enchanted;
        if (part == 0) return food;
        food.effect(() -> new MobEffectInstance(MobEffects.REGENERATION, (enchanted > 0 ? 100 : 25) * part, 1), 1);
        food.effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 600 * part, enchanted > 0 ? part - 1 : 0), 1);
        if (enchanted > 0) {
            food.effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1500 * part), 1);
            food.effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1500 * part), 1);
        }
        return food;
    }

    /** Slice, jam, jam toast, dried slice and perhaps juice of a special kind of fruit; golden and enchanted are the blessing of one slice. */
    private static void variant(String mod, String name, int nutrition, float saturation, int golden, int enchanted, boolean juice) {
        boolean special = golden + enchanted > 0;
        UnaryOperator<Item.Properties> look = p -> enchanted > 0 ? p.rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true) : golden > 0 ? p.rarity(Rarity.RARE) : p;
        UnaryOperator<FoodProperties.Builder> any = b -> special ? b.alwaysEdible() : b;
        guest(mod, name + "_slice", p -> new Item(look.apply(p).food(blessed(any.apply(food(nutrition, saturation).fast()), golden, enchanted).build())));
        guest(mod, name + "_jam", p -> new Item(look.apply(p).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
            .food(blessed(any.apply(food(nutrition + 3, saturation).usingConvertsTo(Items.GLASS_BOTTLE)), golden * 4, enchanted * 4).build())));
        // one jar covers two toasts, so each holds half of its blessing
        guest(mod, name + "_jam_toast", p -> new Item(look.apply(p).food(blessed(any.apply(food(nutrition + 6, Math.max(0.6F, saturation))), golden * 2, enchanted * 2).build())));
        if (juice) guest(mod, name + "_juice", p -> new Drink(look.apply(p), blessed(bottled(nutrition + 1, saturation), golden * 4, enchanted * 4)));
        guest(mod, "dried_" + name, p -> new Item(look.apply(p).food(blessed(any.apply(food(nutrition + 1, saturation + 0.4F).fast()), golden, enchanted).build())));
    }

    /** Something drunk from a bottle. */
    private static final class Drink extends Item {
        Drink(Item.Properties p, FoodProperties.Builder food) { super(p.stacksTo(16).food(food.build())); }

        @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }
    }

    /** An item made from another mod's fruit. It always exists, so data that names it stays valid, but it only shows up with that mod. */
    private static void guest(String mod, String name, Function<Item.Properties, Item> make) {
        DeferredHolder<Item, Item> held = ITEMS.register(name, () -> make.apply(new Item.Properties()));
        if (ModList.get().isLoaded(mod)) SHOWN.add(held::get);
    }

    private static DeferredHolder<Item, Item> item(String name, Function<Item.Properties, Item> make) {
        DeferredHolder<Item, Item> held = ITEMS.register(name, () -> make.apply(new Item.Properties()));
        SHOWN.add(held::get);
        return held;
    }
}
