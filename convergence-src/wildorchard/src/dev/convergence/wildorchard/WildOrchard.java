package dev.convergence.wildorchard;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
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
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import vectorwing.farmersdelight.common.block.PieBlock;

@Mod(WildOrchard.ID)
public final class WildOrchard {
    public static final String ID = "wildorchard";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final List<Supplier<Item>> SHOWN = new ArrayList<>();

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
            item(f == Fruit.LEMON ? "lemonade" : f.id + "_juice", p -> new Item(p.stacksTo(16).food(food(2, 0.4F).alwaysEdible().usingConvertsTo(Items.GLASS_BOTTLE).build())) {
                @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }
            });
        for (Fruit f : Fruit.values()) if (f != Fruit.APPLE) {
            var slice = DeferredHolder.<Item, Item>create(Registries.ITEM, id(f.id + "_pie_slice"));
            var pie = BLOCKS.register(f.id + "_pie", () -> new PieBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE), slice));
            item(f.id + "_pie", p -> new BlockItem(pie.get(), p));
            item(f.id + "_pie_slice", p -> new Item(p.food(food(3, 0.3F).fast().effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0, false, false), 1).build())));
        }
        // fruit of other mods: olives are pitted, the rest is sliced; what grows them already exists
        guest("natures_spirit", "pitted_olives", p -> new Item(p.food(food(1, 0.4F).fast().build())));
        guest("natures_spirit", "olive_pit", p -> new GuestSeedItem("natures_spirit:olive_sapling", p));
        guest("natures_spirit", "marinated_olives", p -> new Item(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(food(5, 0.7F).usingConvertsTo(Items.GLASS_BOTTLE).build())));
        guest("natures_spirit", "olive_focaccia", p -> new Item(p.food(food(8, 0.7F).build())));
        guest("natures_spirit", "olive_salad", p -> new Item(p.stacksTo(16).craftRemainder(Items.BOWL).food(food(7, 0.6F).usingConvertsTo(Items.BOWL).build())));
        guest("natures_spirit", "coconut_slice", p -> new Item(p.food(food(1, 0.4F).fast().build())));
        guest("natures_spirit", "coconut_water", p -> new Item(p.stacksTo(16).food(food(2, 0.4F).alwaysEdible().usingConvertsTo(Items.GLASS_BOTTLE).build())) {
            @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }
        });
        guest("natures_spirit", "coconut_macaroon", p -> new Item(p.food(food(3, 0.3F).fast().build())));
        guest("betternether", "black_apple_slice", p -> new Item(p.food(food(1, 0.4F).fast().build())));
        guest("betternether", "black_apple_jam", p -> new Item(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(food(4, 0.4F).usingConvertsTo(Items.GLASS_BOTTLE).build())));
        guest("upfall", "gildfruit_slice", p -> new Item(p.food(food(2, 0.5F).fast().build())));
        guest("upfall", "gildfruit_seeds", p -> new GuestSeedItem("upfall:gildroot_sapling", p));
        guest("upfall", "gildfruit_jam", p -> new Item(p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(food(6, 0.6F).usingConvertsTo(Items.GLASS_BOTTLE).build())));
        item("dried_fruit", p -> new Item(p.food(food(2, 0.8F).fast().build())));
        item("jam_toast", p -> new Item(p.food(food(7, 0.6F).build())));
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.wildorchard")).icon(() -> new ItemStack(Fruit.PEAR.item()))
            .displayItems((params, out) -> SHOWN.forEach(i -> out.accept(i.get()))).build());
    }

    public WildOrchard(IEventBus bus, ModContainer container) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        FEATURES.register(bus);
        TABS.register(bus);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener(Wild::tick);
    }

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }

    private static FoodProperties.Builder food(int nutrition, float saturation) { return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation); }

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
