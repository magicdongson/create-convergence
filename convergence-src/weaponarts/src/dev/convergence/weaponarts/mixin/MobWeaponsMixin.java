package dev.convergence.weaponarts.mixin;

import dev.convergence.weaponarts.Danger;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zombies with longswords belong to world tier 1, not to the first night, and never drop one: a diamond longsword would skip an age. */
@Mixin(targets = "com.craisinlord.fightclub.combat.MobWeapons", remap = false)
abstract class MobWeaponsMixin {
    @Inject(method = "equipZombie", at = @At("HEAD"), cancellable = true, remap = false)
    private static void weaponarts$tier(Mob mob, RandomSource random, DifficultyInstance how, CallbackInfo back) { if (Danger.tier() < 1) back.cancel(); }

    @Inject(method = "equipZombie", at = @At("TAIL"), remap = false)
    private static void weaponarts$noDrop(Mob mob, RandomSource random, DifficultyInstance how, CallbackInfo back) {
        if (mob.getMainHandItem().getItem().getClass().getName().startsWith("com.craisinlord.fightclub.")) mob.setDropChance(EquipmentSlot.MAINHAND, 0);
    }
}
