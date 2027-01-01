// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.worldrules.mixin;

import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** StructBlend lists the height methods by their Fabric and their plain names. Connector turns both into the same one, Set.of refuses doubles, and no land can be made. */
@Pseudo
@Mixin(targets = "cn.star.structblend.terrain.ChunkHeightBatch", remap = false)
public abstract class StructBlendNamesMixin {
    @Redirect(method = "<clinit>", at = @At(value = "INVOKE", target = "Ljava/util/Set;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Set;", remap = false), remap = false)
    private static Set<Object> worldrules$once(Object a, Object b, Object c, Object d) { return Set.copyOf(java.util.Arrays.asList(a, b, c, d)); }
}
