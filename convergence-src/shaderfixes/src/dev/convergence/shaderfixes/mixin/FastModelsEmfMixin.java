package dev.convergence.shaderfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Entity Model Features looks for Sodium's methods as sodium$tryOf and sodium$push, or else as tryOf and push. Sodium 0.8.15 has tryOf and sodium$push, so its
 *  fast way of writing the models was switched off with one line in the log. */
@Pseudo
@Mixin(targets = "traben.entity_model_features.models.parts.EMFSodiumVertexWriter$Bridge", remap = false)
abstract class FastModelsEmfMixin {
    @ModifyConstant(method = "<clinit>", constant = @Constant(stringValue = "push"), require = 0)
    private static String shaderfixes$name(String name) {
        try {
            for (var m : Class.forName("net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter", false, FastModelsEmfMixin.class.getClassLoader()).getMethods()) if (m.getName().equals(name)) return name;
        } catch (ClassNotFoundException e) { return name; }
        return "sodium$push";
    }
}
