package dev.convergence.worldrules.mixin;

import com.leclowndu93150.thaumaturge.api.items.ItemMatch;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "Same item or a shared tag" took any sheet for any other, as all are in c:plates: a void metal golem out of cardboard. Plates have to share the tag of their metal. */
@Mixin(ItemMatch.class)
abstract class GolemPlateMatchMixin {
    @Inject(method = "test", at = @At("HEAD"), cancellable = true)
    private void worldrules$sameMetal(ItemStack a, ItemStack b, CallbackInfoReturnable<Boolean> cir) {
        ItemMatch self = (ItemMatch) (Object) this;
        if (!self.sharedTag() || self.sameMod() || a.isEmpty() || b.isEmpty() || a.getItem() == b.getItem()) return;
        Set<TagKey<Item>> metal = worldrules$metals(a), other = worldrules$metals(b);
        if (!metal.isEmpty() || !other.isEmpty()) cir.setReturnValue(metal.stream().anyMatch(other::contains));
    }

    private static Set<TagKey<Item>> worldrules$metals(ItemStack s) {
        return s.getTags().filter(t -> t.location().getNamespace().equals("c") && t.location().getPath().startsWith("plates/")).collect(Collectors.toSet());
    }
}
