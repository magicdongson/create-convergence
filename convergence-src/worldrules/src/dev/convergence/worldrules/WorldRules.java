package dev.convergence.worldrules;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Natural waystones (origin wilderness/village/dungeon/unknown) need a netherite-tier pickaxe to break. No hard
 *  dependency: matched by the waystones:waystones block tag and the block's "origin" state property. */
@Mod("worldrules")
public final class WorldRules {
    private static final TagKey<Block> WAYSTONES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("waystones", "waystones"));

    public WorldRules() {
        NeoForge.EVENT_BUS.register(this);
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
