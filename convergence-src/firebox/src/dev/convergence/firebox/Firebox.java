package dev.convergence.firebox;

import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Firebox.ID)
public final class Firebox {
    public static final String ID = "firebox";
    public static final TagKey<Item> FUEL = TagKey.create(Registries.ITEM, id("fuel"));
    /** Fluids whose heat-free mixing recipes need a hot Firebox or a Blaze Burner. */
    public static final TagKey<Fluid> MELTS = TagKey.create(Registries.FLUID, id("melts"));
    /** Molten metals. Two of them in a hot Basin alloy by themselves where there is a recipe for it. */
    public static final TagKey<Fluid> MOLTEN = TagKey.create(Registries.FLUID, id("molten_metals"));

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    public static final DeferredHolder<Block, FireboxBlock> BLOCK = BLOCKS.register("firebox", () -> new FireboxBlock(
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)
            .lightLevel(FireboxBlock::light)));
    public static final DeferredHolder<Item, BlockItem> ITEM = ITEMS.register("firebox", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireboxBlockEntity>> TYPE =
        TYPES.register("firebox", () -> BlockEntityType.Builder.of(FireboxBlockEntity::new, BLOCK.get()).build(null));

    public Firebox(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        bus.addListener((RegisterCapabilitiesEvent e) -> e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TYPE.get(), (be, side) -> be.fuel));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent e) -> { if (e.getPlayer() == null) Alloying.forget(); });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> Alloying.forget());
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().location().toString().equals("minecraft:functional_blocks")) e.accept(ITEM.get());
        });
    }

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }

    /**
     * Hot enough for the Firebox recipes: a hot Firebox, or any burner with a blaze in it, fed or not. Create calls the heat of both
     * "smouldering". Only blocks with Create's own heat level count. Campfires, lava and an empty burner that was set alight warm a
     * boiler too, but they cost nothing and would make the Firebox pointless.
     */
    public static boolean hotEnough(BlockState s) {
        return s.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) && s.getValue(BlazeBurnerBlock.HEAT_LEVEL).isAtLeast(BlazeBurnerBlock.HeatLevel.SMOULDERING);
    }

    /** A recipe that melts a soft metal over a Firebox: no heat as far as Create knows. */
    public static boolean needsFirebox(BasinRecipe recipe) {
        return recipe.getRequiredHeat() == HeatCondition.NONE && recipe.getFluidResults().stream().anyMatch(f -> f.is(MELTS));
    }
}
