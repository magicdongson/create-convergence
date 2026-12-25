package dev.convergence.alloygear;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** What the mixins call. */
public final class ModularHooks {
    /** Whether taking wear off this stack down to this value is refused. */
    public static boolean refuses(ItemStack stack, int damage) { return Modular.refuses(stack, damage); }
    public static boolean onlyPress(ItemStack stack) { return Modular.onlyPress(stack); }
    public static void broke(ItemStack stack, LivingEntity holder) { ModularEvents.broke(stack, holder); }
    public static int wear(ItemStack stack, int amount, ServerLevel level) { return ModularEvents.wear(stack, amount, level.random); }
    private ModularHooks() {}
}
