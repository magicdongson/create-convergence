package dev.convergence.shaderfixes.mixin;

import java.util.function.Supplier;
import net.hecco.nexuslib.platform.NeoForgeRegistryHelper;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nexus Lib looked up its items by name again at each use, and it uses all of them for every item that is drawn: with the inventory
 *  open that was half of all memory the game made. What was found once is kept. */
@Mixin(value = NeoForgeRegistryHelper.class, remap = false)
abstract class NexusLibNamesMixin {
    @Inject(method = "register", at = @At("RETURN"), cancellable = true)
    private void shaderfixes$once(String mod, String name, Registry<Object> registry, Supplier<Object> make, CallbackInfoReturnable<Supplier<Object>> cir) {
        Supplier<Object> find = cir.getReturnValue();
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(mod, name);
        cir.setReturnValue(new Supplier<>() {
            private Object found;
            @Override public Object get() {
                if (found != null) return found;
                Object o = find.get();
                if (registry.containsKey(id)) found = o;   // before that it is the registry's default
                return o;
            }
        });
    }
}
