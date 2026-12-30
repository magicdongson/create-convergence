package dev.convergence.throwbackfit.mixin;

import dev.convergence.throwbackfit.Hearts;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.mcreator.throwback.procedures.LifeCrystalItemPlayerFinishesUsingItemProcedure;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** It would write the player's base health up to 40, beside and on top of the hearts of Legendary Survival Overhaul. */
@Mixin(value = LifeCrystalItemPlayerFinishesUsingItemProcedure.class, remap = false)
abstract class LifeCrystalMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void throwbackfit$heart(LevelAccessor l, double x, double y, double z, Entity who, ItemStack crystal, CallbackInfo ci) {
        if (who instanceof Player p && ModList.get().isLoaded("legendarysurvivaloverhaul") && Hearts.on()) { Hearts.use(p, crystal); ci.cancel(); }
    }
}
