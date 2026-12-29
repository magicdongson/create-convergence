package dev.convergence.shaderfixes.mixin;

import com.nukateam.ntgl.modules.datapack.managers.NetworkProjectileManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The gun library makes its list of projectiles only where a world is loaded, so a player who joins a server had none: the server's list
 *  ended in an error at each join and was lost. */
@Mixin(value = NetworkProjectileManager.class, remap = false)
abstract class NtglProjectilesMixin {
    @Shadow private static NetworkProjectileManager instance;

    @Inject(method = "get", at = @At("HEAD"))
    private static void shaderfixes$onServers(CallbackInfoReturnable<NetworkProjectileManager> cir) {
        if (instance == null) instance = new NetworkProjectileManager();
    }
}
