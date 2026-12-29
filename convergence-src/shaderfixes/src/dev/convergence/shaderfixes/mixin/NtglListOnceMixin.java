package dev.convergence.shaderfixes.mixin;

import com.nukateam.ntgl.modules.datapack.ConfigUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** For every gun and every ammunition the library listed its folder in all packs again, to find one file in it. The list is made once
 *  for each load and searched for each item. */
@Mixin(value = ConfigUtils.class, remap = false)
abstract class NtglListOnceMixin {
    @Unique private static final ThreadLocal<Map<String, Map<ResourceLocation, Resource>>> shaderfixes$lists = new ThreadLocal<>();

    @Inject(method = "getConfigMap", at = @At("HEAD"))
    private static void shaderfixes$begin(CallbackInfoReturnable<Map<?, ?>> cir) { shaderfixes$lists.set(new HashMap<>()); }

    @Inject(method = "getConfigMap", at = @At("RETURN"))
    private static void shaderfixes$end(CallbackInfoReturnable<Map<?, ?>> cir) { shaderfixes$lists.remove(); }

    @Redirect(method = "getJsonResources", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/ResourceManager;listResources(Ljava/lang/String;Ljava/util/function/Predicate;)Ljava/util/Map;"))
    private static Map<ResourceLocation, Resource> shaderfixes$once(ResourceManager packs, String folder, Predicate<ResourceLocation> wanted) {
        Map<String, Map<ResourceLocation, Resource>> lists = shaderfixes$lists.get();
        if (lists == null) return packs.listResources(folder, wanted);
        Map<ResourceLocation, Resource> found = new HashMap<>();
        lists.computeIfAbsent(folder, f -> packs.listResources(f, id -> id.getPath().endsWith(".json"))).forEach((id, file) -> { if (wanted.test(id)) found.put(id, file); });
        return found;
    }
}
