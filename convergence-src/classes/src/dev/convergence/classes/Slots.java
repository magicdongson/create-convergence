package dev.convergence.classes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** Throwback's accessories: one slot from the start, one more with world tier 2 and one with tier 4, instead of six at once. The advancements of worldtiers tell. */
final class Slots {
    static final int[] TIERS = {2, 4};

    private Slots() {}

    static void grant(ServerPlayer p) {
        for (int tier : TIERS) {
            var a = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("worldtiers", "tier_" + tier));
            if (a == null || !p.getAdvancements().getOrStartProgress(a).isDone()) continue;
            // kept with the player: a slot that came back only after the login would have dropped what was in it. The same name twice changes nothing
            CuriosApi.getCuriosInventory(p).ifPresent(c -> { if (c.getModifiers().get("accessory").stream().noneMatch(m -> m.is(Classes.id("tier_" + tier)))) c.addPermanentSlotModifier("accessory", Classes.id("tier_" + tier), 1, Operation.ADD_VALUE); });
        }
    }

    @SubscribeEvent
    static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) grant(p); }
    @SubscribeEvent
    static void respawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) grant(p); }
    @SubscribeEvent
    static void advancement(AdvancementEvent.AdvancementEarnEvent e) { if (e.getEntity() instanceof ServerPlayer p && e.getAdvancement().id().getNamespace().equals("worldtiers")) grant(p); }
}
