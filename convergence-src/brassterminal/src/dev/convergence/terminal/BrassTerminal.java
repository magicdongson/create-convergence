package dev.convergence.terminal;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** Brass Terminal: a Create-styled storage network. Storage Links and Storage Pipes connect Item Vaults, chests and barrels to a terminal. */
@Mod(BrassTerminal.MODID)
public final class BrassTerminal {
    public static final String MODID = "brassterminal";

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);

    private static BlockBehaviour.Properties casing() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(2.5f, 6f).sound(SoundType.METAL);
    }

    public static final DeferredBlock<TerminalBlock> TERMINAL = BLOCKS.register("storage_terminal",
            () -> new TerminalBlock(casing().lightLevel(s -> 7), false));
    public static final DeferredBlock<TerminalBlock> CRAFTING_TERMINAL = BLOCKS.register("crafting_terminal",
            () -> new TerminalBlock(casing().lightLevel(s -> 7), true));
    public static final DeferredBlock<LinkBlock> LINK = BLOCKS.register("storage_link", () -> new LinkBlock(casing().noOcclusion()));
    public static final DeferredBlock<PipeBlock> PIPE = BLOCKS.register("storage_pipe", () -> new PipeBlock(casing().strength(1.5f, 6f).noOcclusion()));

    public static final DeferredItem<BlockItem> TERMINAL_ITEM = ITEMS.registerSimpleBlockItem(TERMINAL);
    public static final DeferredItem<BlockItem> CRAFTING_TERMINAL_ITEM = ITEMS.registerSimpleBlockItem(CRAFTING_TERMINAL);
    public static final DeferredItem<BlockItem> LINK_ITEM = ITEMS.registerSimpleBlockItem(LINK);
    public static final DeferredItem<BlockItem> PIPE_ITEM = ITEMS.registerSimpleBlockItem(PIPE);

    @SuppressWarnings("DataFlowIssue")
    public static final Supplier<BlockEntityType<TerminalBlockEntity>> TERMINAL_BE = BLOCK_ENTITIES.register("terminal",
            () -> BlockEntityType.Builder.of(TerminalBlockEntity::new, TERMINAL.get(), CRAFTING_TERMINAL.get()).build(null));

    public static final Supplier<MenuType<TerminalMenu>> TERMINAL_MENU = MENUS.register("terminal",
            () -> IMenuTypeExtension.create(TerminalMenu::fromNetwork));

    /** Blocks the terminal never reads or fills (machines, belts...). */
    public static final TagKey<Block> EXCLUDED = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(MODID, "excluded"));

    /** Storage without a screen of its own, which Sorted's nearby buttons and keys reach through this mod. */
    public static final TagKey<Block> NEARBY = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(MODID, "nearby_storage"));

    public BrassTerminal(IEventBus modBus, ModContainer container) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modBus.addListener(BrassTerminal::payloads);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Balance::attributes);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Pipes::loaded);
        modBus.addListener(BrassTerminal::tabs);
        if (FMLEnvironment.dist.isClient()) dev.convergence.terminal.client.ClientSetup.init(modBus, container);
    }

    private static void payloads(RegisterPayloadHandlersEvent e) {
        PayloadRegistrar r = e.registrar("1");
        r.playToClient(Payloads.Sync.TYPE, Payloads.Sync.CODEC, Payloads::handleSync);
        r.playToServer(Payloads.Click.TYPE, Payloads.Click.CODEC, Payloads::handleClick);
        PayloadRegistrar o = e.registrar("2").optional(); // a client or server with an older build of this mod can still connect
        o.playToServer(Payloads.Bulk.TYPE, Payloads.Bulk.CODEC, Payloads::handleBulk);
        o.playToServer(Payloads.Fill.TYPE, Payloads.Fill.CODEC, Payloads::handleFill);
        o.playToClient(Payloads.Delta.TYPE, Payloads.Delta.CODEC, Payloads::handleDelta);
        o.playToServer(Payloads.StockAsk.TYPE, Payloads.StockAsk.CODEC, Payloads::handleStockAsk);
        o.playToClient(Payloads.StockStats.TYPE, Payloads.StockStats.CODEC, Payloads::handleStockStats);
        o.playToClient(Payloads.Contents.TYPE, Payloads.Contents.CODEC, Payloads::handleContents);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("functional_blocks"))) {
            e.accept(TERMINAL_ITEM);
            e.accept(CRAFTING_TERMINAL_ITEM);
            e.accept(LINK_ITEM);
            e.accept(PIPE_ITEM);
        }
    }

    public static final class Config {
        static final ModConfigSpec SPEC;
        public static final ModConfigSpec.IntValue RANGE, MAX_INVENTORIES, REFRESH_TICKS;

        static {
            var b = new ModConfigSpec.Builder();
            b.comment("Brass Terminal storage network.").push("network");
            RANGE = b.comment("How far (in blocks, from the terminal) a network may reach through Storage Links and Storage Pipes.").defineInRange("range", 64, 4, 256);
            MAX_INVENTORIES = b.comment("Most inventories one terminal can use.").defineInRange("maxInventories", 256, 1, 4096);
            REFRESH_TICKS = b.comment("How often (ticks) an open terminal rescans the network and refreshes its view.").defineInRange("refreshTicks", 10, 2, 200);
            b.pop();
            SPEC = b.build();
        }
    }
}
