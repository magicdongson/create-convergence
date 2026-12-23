package dev.convergence.flavorbuffs.mixin;

import dev.convergence.flavorbuffs.Overeating;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Counts the hunger points of a meal that do not fit. */
@Mixin(FoodData.class)
abstract class FoodDataMixin implements Overeating.Stomach {
    @Shadow private int foodLevel;
    @Unique private boolean flavorbuffs$sitting, flavorbuffs$ate;
    @Unique private int flavorbuffs$over;
    @Unique private Item flavorbuffs$dish;

    @Inject(method = "add", at = @At("HEAD"))
    private void flavorbuffs$count(int points, float saturation, CallbackInfo ci) {
        if (!flavorbuffs$sitting || points <= 0) return;
        flavorbuffs$ate = true;
        flavorbuffs$over += Math.max(0, foodLevel + points - 20);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void flavorbuffs$tick(Player p, CallbackInfo ci) { Overeating.tick(p); }

    @Override public void flavorbuffs$sit(Item dish) { flavorbuffs$sitting = true; flavorbuffs$dish = dish; }
    @Override public int flavorbuffs$over() { return flavorbuffs$over; }
    @Override public boolean flavorbuffs$ate() { return flavorbuffs$ate; }
    @Override public Item flavorbuffs$dish() { return flavorbuffs$dish; }
    @Override public void flavorbuffs$clear(boolean leave) {
        flavorbuffs$over = 0;
        flavorbuffs$ate = false;
        if (leave) { flavorbuffs$sitting = false; flavorbuffs$dish = null; }
    }
}
