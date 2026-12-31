package dev.convergence.combine.mixin;

import com.nukateam.ntgl.common.util.util.NbtUtils;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The gun library keeps lists as tags with the keys 0, 1, 2 and reads them back in the order of the tag's map. Lithium's map has another
 *  order, and the first entry is what a new gun starts with: the rocket launcher fired its whole magazine at once. */
@Mixin(value = NbtUtils.class, remap = false)
public class NtglOrderMixin {
    @Redirect(method = "deserializeSet", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;getAllKeys()Ljava/util/Set;"))
    private static Set<String> combine$inOrder(CompoundTag tag) {
        Set<String> keys = new TreeSet<>(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));
        keys.addAll(tag.getAllKeys());
        return keys;
    }
}
