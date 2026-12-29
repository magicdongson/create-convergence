package dev.convergence.packpolish;

import com.mrcrayfish.backpacked.inventory.BackpackInventory;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.UseAnim;
import sfiomn.legendarysurvivaloverhaul.api.data.manager.ThirstDataManager;
import sfiomn.legendarysurvivaloverhaul.api.thirst.ThirstUtil;
import sfiomn.legendarysurvivaloverhaul.common.items.drink.CanteenItem;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** Drinks from the backpack. Apart from Augments, because it needs Legendary Survival Overhaul. */
final class Waterskin {
    static boolean drink(ServerPlayer p, BackpackInventory pack) {
        if (p.getAbilities().invulnerable || !ThirstUtil.isThirstActive(p)) return false;
        int missing = 20 - AttachmentUtil.getThirstAttachment(p).getHydrationLevel();
        if (missing < 4) return false;
        for (int i = 0; i < pack.getContainerSize(); i++) {
            ItemStack s = pack.getItem(i);
            if (!plain(s)) continue;
            var d = ThirstDataManager.getConsumable(s);
            // dirty water makes ill, and a big drink waits until none of it is wasted, unless the need is great
            if (d == null || d.hydration <= 0 || !d.effects.isEmpty() || d.hydration > missing && missing < 12) continue;
            Augments.consume(p, pack, i);
            p.level().playSound(null, p.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.5F, 1);
            return true;
        }
        return false;
    }

    /** Water and juice. Potions, teas and coffee are for the player to choose. */
    private static boolean plain(ItemStack s) {
        if (s.isEmpty() || s.getUseAnimation() != UseAnim.DRINK) return false;
        if (s.getItem() instanceof CanteenItem) return CanteenItem.canDrink(s);
        if (s.getItem() instanceof PotionItem) {
            var potion = s.get(DataComponents.POTION_CONTENTS);
            return potion != null && !potion.hasEffects();
        }
        return BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("legendarysurvivaloverhaul");
    }
}
