package dev.convergence.packpolish;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

/** Handcrafted's cupboards, drawers, shelves and its oven are containers, but the mod never says so to NeoForge: only hoppers reached
 *  them. With this, funnels, belts, contraptions and the Storage Terminal use them like a chest and a smoker. */
final class Furniture {
    static void init(IEventBus bus) { bus.addListener(Furniture::register); }

    private static void register(RegisterCapabilitiesEvent e) {
        for (String id : new String[]{"container", "oven"})
            BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath("handcrafted", id)).ifPresent(type ->
                    e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) ->
                            side != null && be instanceof WorldlyContainer w ? new SidedInvWrapper(w, side) : be instanceof BaseContainerBlockEntity c ? new InvWrapper(c) : null));
    }
}
