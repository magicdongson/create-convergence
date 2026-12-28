package dev.convergence.worldtiers;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Raises the tier when a deed is done, and tells the players. */
final class Deeds {
    private Deeds() {}

    /** Last, so a death another mod called off does not count. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void death(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel level) || !Config.DEEDS.get()) return;
        String deed = "kill:" + BuiltInRegistries.ENTITY_TYPE.getKey(e.getEntity().getType());
        if (!known(deed) || Tiers.now.last().contains(deed) && others(level, e.getEntity())) return;
        ServerPlayer who = killer(level, e.getEntity());
        if (who != null) done(level.getServer(), deed, who.getGameProfile().getName());
    }

    @SubscribeEvent
    static void advancement(AdvancementEvent.AdvancementEarnEvent e) {
        String deed = "advancement:" + e.getAdvancement().id();
        if (e.getEntity() instanceof ServerPlayer p && Config.DEEDS.get() && known(deed)) done(p.server, deed, p.getGameProfile().getName());
    }

    /** A swarm that ends a maze is beaten when the last of it falls. */
    private static boolean others(ServerLevel level, LivingEntity dead) {
        return !level.getEntitiesOfClass(LivingEntity.class, dead.getBoundingBox().inflate(64), x -> x != dead && x.getType() == dead.getType() && x.isAlive()).isEmpty();
    }

    private static boolean known(String deed) { return Tiers.now.list().stream().anyMatch(t -> t.deeds().contains(deed)); }

    /** The player who gets the kill, or the nearest one in sight of the fight. A machine alone does no deeds. */
    private static ServerPlayer killer(ServerLevel level, LivingEntity dead) {
        if (dead.getKillCredit() instanceof ServerPlayer p && !(p instanceof FakePlayer)) return p;
        double near = Config.WITNESS.get();
        return near > 0 && level.getNearestPlayer(dead.getX(), dead.getY(), dead.getZ(), near, p -> !p.isSpectator() && !(p instanceof FakePlayer)) instanceof ServerPlayer p ? p : null;
    }

    static void done(MinecraftServer server, String deed, String who) {
        var data = TierData.of(server);
        boolean first = !data.deeds().containsKey(deed);
        data.add(deed, who + ", day " + (server.overworld().getDayTime() / 24000 + 1));
        int before = data.tier(), after = TierRules.climb(Tiers.now.deeds(), before, data.done());
        if (after > before) {
            data.tier(after);
            announce(server, before, after, Component.literal(who + " defeated ").append(Tiers.words(deed)).append(". "));
        } else if (first && !Tiers.now.get(before).deeds().contains(deed) && early(deed, before)) {
            server.getPlayerList().broadcastSystemMessage(Component.literal(who + " defeated ").append(Tiers.words(deed)).append(" before its time. The world will remember.").withStyle(ChatFormatting.GRAY), false);
        }
    }

    private static boolean early(String deed, int tier) {
        var list = Tiers.now.list();
        for (int n = tier + 1; n < list.size(); n++) if (list.get(n).deeds().contains(deed)) return true;
        return false;
    }

    static void announce(MinecraftServer server, int before, int after, MutableComponent why) {
        var tier = Tiers.now.get(after);
        server.getPlayerList().broadcastSystemMessage(why.append(line(after)), false);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            TierData.of(server).told(p.getUUID());
            reward(p, after);
            if (!Config.TITLE.get() || after <= before) continue;
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(tier.line())));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(tier.name()).withStyle(ChatFormatting.GOLD)));
            p.playNotifySound(SoundEvents.END_PORTAL_SPAWN, SoundSource.MASTER, 0.5F, 0.8F);
        }
    }

    static MutableComponent line(int n) {
        var tier = Tiers.now.get(n);
        return Component.literal("World tier " + n + ": " + tier.name() + ". " + tier.line()).withStyle(ChatFormatting.GOLD);
    }

    /** What opens the next tier, or null at the top. */
    static MutableComponent next(int n) {
        if (n + 1 >= Tiers.now.list().size()) return null;
        List<Component> foes = Tiers.now.get(n + 1).deeds().stream().map(Tiers::words).toList();
        return Component.literal("Next: defeat ").append(ComponentUtils.formatList(foes, Component.literal(" or ")));
    }

    @SubscribeEvent
    static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var data = TierData.of(p.server);
        int before = data.told(p.getUUID());
        reward(p, data.tier());
        if (data.tier() > Math.max(0, before)) p.sendSystemMessage(before < 0 ? line(data.tier()) : Component.literal("While you were away: ").append(line(data.tier())));
    }

    /** The advancements worldtiers:tier_1 and up, which the quest book reads. */
    private static void reward(ServerPlayer p, int upTo) {
        for (int n = 1; n <= upTo; n++) {
            var holder = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(WorldTiers.ID, "tier_" + n));
            if (holder == null) continue;
            var progress = p.getAdvancements().getOrStartProgress(holder);
            for (String c : progress.getRemainingCriteria()) p.getAdvancements().award(holder, c);
        }
    }
}
