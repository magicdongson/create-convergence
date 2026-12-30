package dev.convergence.throwbackfit;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import sfiomn.legendarysurvivaloverhaul.config.Config;
import sfiomn.legendarysurvivaloverhaul.registry.SoundRegistry;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** A life crystal is a heart container of Legendary Survival Overhaul: one heart, stored there, within its limit. In a class of its own because that mod may be absent. */
public final class Hearts {
    public static boolean on() { return Config.Baked.healthOverhaulEnabled; }

    public static boolean full(Player p) { double max = Config.Baked.maxAdditionalHealth; return max >= 0 && AttachmentUtil.getHealthAttachment(p).getAdditionalHealth() >= max; }

    public static void use(Player p, ItemStack crystal) {
        if (p.level().isClientSide()) return;
        if (full(p)) { p.displayClientMessage(Component.translatable("message.legendarysurvivaloverhaul.heart_container.additional_health_full"), true); return; }
        AttachmentUtil.getHealthAttachment(p).addAdditionalHealth(2);
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        p.level().playSound(null, p, SoundRegistry.HEART_CONTAINER.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
        if (p instanceof ServerPlayer s) {
            award(s, "how_to_be_a_heartbreaker");
            if (full(p)) award(s, "boys_they_like_a_little_danger");
        }
        crystal.consume(1, p);
    }

    private static void award(ServerPlayer p, String name) {
        AdvancementHolder a = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("throwback", name));
        if (a != null) for (String c : p.getAdvancements().getOrStartProgress(a).getRemainingCriteria()) p.getAdvancements().award(a, c);
    }
}
