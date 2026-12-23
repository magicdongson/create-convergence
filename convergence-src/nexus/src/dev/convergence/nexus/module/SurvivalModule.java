package dev.convergence.nexus.module;

import dev.convergence.nexus.Locks;
import dev.convergence.nexus.NexusMenu;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum;
import sfiomn.legendarysurvivaloverhaul.api.data.json.JsonHealingConsumable;
import sfiomn.legendarysurvivaloverhaul.api.data.manager.BodyDamageDataManager;
import sfiomn.legendarysurvivaloverhaul.common.items.heal.BodyHealingItem;
import sfiomn.legendarysurvivaloverhaul.config.Config;
import sfiomn.legendarysurvivaloverhaul.registry.MobEffectRegistry;
import sfiomn.legendarysurvivaloverhaul.registry.SoundRegistry;

/**
 * Legendary Survival Overhaul: treating body parts with a healing item from the inventory. Adds no slots. The mod's own message
 * heals with whatever is held and trusts the client; here the server checks the item, the number of uses and the body parts.
 */
public final class SurvivalModule implements SlotModule {
    /** The same time the item takes when it is used by hand. */
    private static final int USE_TICKS = 20;

    @Override public String id() { return "body_healing"; }
    @Override public CompoundTag describe(ServerPlayer p) { return new CompoundTag(); }
    @Override public void addSlots(NexusMenu menu, Player p, CompoundTag desc) {}

    /** The item's healing data, or null when it does not treat body parts. */
    public static JsonHealingConsumable healing(ItemStack s) {
        if (!Config.Baked.localizedBodyDamageEnabled || s.isEmpty() || !(s.getItem() instanceof BodyHealingItem)) return null;
        return BodyDamageDataManager.getHealingItem(BuiltInRegistries.ITEM.getKey(s.getItem()));
    }

    public static boolean hurt(Player p, BodyPartEnum part) { return BodyDamageUtil.getHealthRatio(p, part) < 1f; }

    @Override
    public boolean action(ServerPlayer p, String kind, String group, CompoundTag d) {
        if (!kind.equals("body_heal")) return false;
        int slot = d.getInt("slot");
        if (slot < 0 || slot > 40 || slot > 35 && slot < 40 || Locks.locked(p, slot) || !p.isAlive() || p.isSpectator()) return true;
        ItemStack s = p.getInventory().getItem(slot);
        JsonHealingConsumable h = healing(s);
        if (h == null || p.getCooldowns().isOnCooldown(s.getItem())) return true;
        var item = s.getItem();
        if (h.healingCharges <= 0) { // treats everything at once
            boolean any = p.getHealth() < p.getMaxHealth();
            for (BodyPartEnum b : BodyPartEnum.values()) any |= hurt(p, b);
            if (!any) return true;
            BodyDamageUtil.applyConsumableHealing(p, s, p.isCreative());
        } else {
            Set<BodyPartEnum> parts = new LinkedHashSet<>();
            for (int i : d.getIntArray("parts"))
                if (i >= 0 && i < BodyPartEnum.values().length && hurt(p, BodyPartEnum.values()[i])) parts.add(BodyPartEnum.values()[i]);
            if (parts.isEmpty() || parts.size() > h.healingCharges) return true;
            for (BodyPartEnum b : parts) BodyDamageUtil.applyHealingTimeBodyPart(p, b, h.healingValue, h.healingTime);
            if (h.recoveryEffectDuration > 0)
                p.addEffect(new MobEffectInstance(MobEffectRegistry.RECOVERY, h.recoveryEffectDuration, h.recoveryEffectAmplifier, false, false, true));
            p.serverLevel().playSound(null, p, SoundRegistry.HEAL_BODY_PART.get(), SoundSource.PLAYERS, 1f, 1f);
            if (!p.isCreative()) s.shrink(1);
        }
        p.getCooldowns().addCooldown(item, USE_TICKS);
        p.getInventory().setChanged();
        return true;
    }
}
