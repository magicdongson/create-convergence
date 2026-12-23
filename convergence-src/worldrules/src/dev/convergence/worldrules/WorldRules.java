package dev.convergence.worldrules;

import java.nio.file.Files;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Natural waystones (origin wilderness/village/dungeon/unknown) need a netherite-tier pickaxe to break. No hard
 *  dependency: matched by the waystones:waystones block tag and the block's "origin" state property. */
@Mod("worldrules")
public final class WorldRules {
    private static final TagKey<Block> WAYSTONES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("waystones", "waystones"));
    public static final TagKey<Item> STEEL = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/steel"));

    public WorldRules(IEventBus modBus) {
        NeoForge.EVENT_BUS.register(this);
        modBus.addListener(WorldRules::packs);
    }

    public static final String TOP_PACK = "mod/worldrules_convergence_top";

    /** Kaleidoscope Compat adds data packs above every mod, so its files beat ours. package.py puts copies of the files both
     *  have in convergence.jar under packs/zz_top. PackRepositoryMixin opens them last. */
    private static void packs(AddPackFindersEvent e) {
        if (e.getPackType() != PackType.SERVER_DATA) return;
        var file = ModList.get().getModFileById("convergence");
        if (file == null) return;
        var dir = file.getFile().findResource("packs", "zz_top");
        if (!Files.exists(dir)) return;
        var info = new PackLocationInfo(TOP_PACK, Component.literal("Create: Convergence overrides"), PackSource.BUILT_IN, Optional.empty());
        var pack = Pack.readMetaAndCreate(info, new PathPackResources.PathResourcesSupplier(dir), PackType.SERVER_DATA, new PackSelectionConfig(true, Pack.Position.TOP, false));
        if (pack != null) e.addRepositorySource(c -> c.accept(pack));
    }

    static boolean natural(BlockState state) {
        if (!state.is(WAYSTONES)) return false;
        Property<?> origin = state.getBlock().getStateDefinition().getProperty("origin");
        return origin != null && !"player".equalsIgnoreCase(String.valueOf(state.getValue(origin)));
    }

    static boolean netheritePick(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (!stack.is(ItemTags.PICKAXES) && !stack.canPerformAction(ItemAbilities.PICKAXE_DIG)) return false;
        if (stack.getItem() instanceof TieredItem t) {
            var tier = t.getTier();
            return tier.getIncorrectBlocksForDrops().equals(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)
                || tier.getSpeed() >= 9.0F;   // modded tiers at or above netherite with their own tag
        }
        return false;
    }

    static boolean blocked(Player p, BlockState state) {
        return !p.isCreative() && natural(state) && !netheritePick(p.getMainHandItem());
    }

    @SubscribeEvent
    public void breakSpeed(PlayerEvent.BreakSpeed e) {
        if (blocked(e.getEntity(), e.getState())) e.setNewSpeed(0F);
    }

    @SubscribeEvent
    public void breakBlock(BlockEvent.BreakEvent e) {
        if (blocked(e.getPlayer(), e.getState())) {
            e.setCanceled(true);
            e.getPlayer().displayClientMessage(Component.literal("This ancient waystone needs a netherite pickaxe."), true);
        }
    }
}
