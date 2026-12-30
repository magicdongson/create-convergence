package dev.convergence.classes;

import net.mcreator.throwback.network.ThrowbackModVariables;
import net.mcreator.throwback.procedures.AmmoSwitchOnKeyPressedProcedure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Throwback's bows, slingshots and guns do nothing until a key has chosen what to shoot, and again when that runs out. Now a shot chooses by itself; the key still changes it. */
final class Ammunition {
    private static final TagKey<Item> SLINGSHOTS = tag("slingshots"), BOWS = tag("bows"), GUNS = tag("guns");

    private Ammunition() {}

    private static TagKey<Item> tag(String name) { return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("throwback", name)); }

    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickItem e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getHand() != InteractionHand.MAIN_HAND) return;
        ItemStack held = e.getItemStack();
        var v = p.getData(ThrowbackModVariables.PLAYER_VARIABLES);
        ItemStack now = held.is(SLINGSHOTS) ? v.ammoSlingshot : held.is(BOWS) ? v.ammoBow : held.is(GUNS) ? v.ammoGun : null;
        if (now == null || p.getCooldowns().isOnCooldown(held.getItem())) return;
        if (now.isEmpty() || !p.getInventory().contains(s -> ItemStack.isSameItemSameComponents(s, now))) AmmoSwitchOnKeyPressedProcedure.execute(p.level(), p);
    }
}
