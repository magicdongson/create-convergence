package dev.convergence.auric;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Auric.ID)
public final class Auric {
    public static final String ID = "auric";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    public static final DeferredHolder<Block, AuricBlock> BLOCK = BLOCKS.register("auric_sourcelink", () -> new AuricBlock(
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion()
            .lightLevel(s -> s.getValue(BlockStateProperties.LIT) ? 9 : 0)));
    public static final DeferredHolder<Item, BlockItem> ITEM = ITEMS.register("auric_sourcelink", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AuricBlockEntity>> TYPE =
        TYPES.register("auric_sourcelink", () -> BlockEntityType.Builder.of(AuricBlockEntity::new, BLOCK.get()).build(null));

    public static final DeferredHolder<Block, CondenserBlock> CONDENSER = BLOCKS.register("mana_condenser", () -> new CondenserBlock(
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion()
            .lightLevel(s -> s.getValue(BlockStateProperties.LIT) ? 7 : 0)));
    public static final DeferredHolder<Item, BlockItem> CONDENSER_ITEM = ITEMS.register("mana_condenser", () -> new BlockItem(CONDENSER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CondenserBlockEntity>> CONDENSER_TYPE =
        TYPES.register("mana_condenser", () -> BlockEntityType.Builder.of(CondenserBlockEntity::new, CONDENSER.get()).build(null));

    public Auric(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        bus.addListener((net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e) ->
            e.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, CONDENSER_TYPE.get(), (be, side) -> be.out));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().location().toString().equals("minecraft:functional_blocks")) { e.accept(ITEM.get()); e.accept(CONDENSER_ITEM.get()); }
        });
    }

    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }
}
