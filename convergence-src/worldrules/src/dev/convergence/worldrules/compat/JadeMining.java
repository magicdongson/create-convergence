package dev.convergence.worldrules.compat;

import dev.convergence.worldrules.MiningPower;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** The mining power a block asks for, green if the tool in the hand has it. Jade's own settings can turn it off. */
@WailaPlugin
public final class JadeMining implements IWailaPlugin {
    @Override public void registerClient(IWailaClientRegistration r) { r.registerBlockComponent(new Line(), Block.class); }

    static final class Line implements IBlockComponentProvider {
        @Override public ResourceLocation getUid() { return ResourceLocation.fromNamespaceAndPath("worldrules", "mining_power"); }

        @Override public void appendTooltip(ITooltip tip, BlockAccessor a, IPluginConfig config) {
            int need = MiningPower.of(a.getBlockState());
            if (need == 0 || a.getBlockState().getDestroySpeed(a.getLevel(), a.getPosition()) < 0) return;
            ItemStack hand = a.getPlayer().getMainHandItem();
            // the game's own answer, with every mod's say in it; it is also the one the tick beside the name shows
            boolean gets = MiningPower.pickaxe(hand) && hand.isCorrectToolForDrops(a.getBlockState());
            tip.add(Component.translatable("worldrules.mining.needs", Component.literal(String.valueOf(need)).withStyle(gets ? ChatFormatting.GREEN : ChatFormatting.RED), MiningPower.name(need).withStyle(MiningPower.colour(need))).withStyle(ChatFormatting.GRAY));
        }
    }
}
