package dev.convergence.combine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Many small bolts must not each carry a whole Sharpness V: a third of it is what a sword gains in the same time. */
final class EnchantPower {
    static double extra(ServerPlayer p, ItemStack weapon, LivingEntity t) {
        return (EnchantmentHelper.modifyDamage((ServerLevel) p.level(), weapon, t, Harm.source(p, p), 10) - 10) * 0.3;
    }
    /** Power on a bow, for what flies beside the arrow: 0.6 for each level. */
    static double bow(ServerPlayer p, ItemStack weapon) {
        return 0.6 * p.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(net.minecraft.world.item.enchantment.Enchantments.POWER)
                .map(e -> EnchantmentHelper.getTagEnchantmentLevel(e, weapon)).orElse(0);
    }
    private EnchantPower() {}
}
