package dev.convergence.weaponarts;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Right click with a weapon that does something: whatever the other hand can use (shield, food, pearl, bow) goes first, and the weapon while sneaking. Otherwise nobody could eat with a sword in the hand. */
public final class OffHand {
    private static final ClassValue<Boolean> USES = new ClassValue<>() {
        @Override protected Boolean computeValue(Class<?> c) {
            try { return c.getMethod("use", Level.class, Player.class, InteractionHand.class).getDeclaringClass() != Item.class; } catch (NoSuchMethodException e) { return false; }
        }
    };

    public static boolean first(Player p) {
        ItemStack off = p.getItemInHand(InteractionHand.OFF_HAND);
        if (p.isShiftKeyDown() || off.isEmpty() || off.getItem() instanceof SwordItem || p.getCooldowns().isOnCooldown(off.getItem())) return false;
        var food = off.getFoodProperties(p);
        // not Player.canEat: Flavor Buffs lets a full player eat too, and then nobody could block beside a loaf of bread
        if (food != null) return food.canAlwaysEat() || p.getFoodData().needsFood();
        return off.getUseAnimation() != UseAnim.NONE || USES.get(off.getItem().getClass());
    }

    private OffHand() {}
}
