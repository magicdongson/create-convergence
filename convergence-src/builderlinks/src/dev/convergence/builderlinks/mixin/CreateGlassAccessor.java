package dev.convergence.builderlinks.mixin;

import com.simibubi.create.foundation.block.connected.CTModel;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CTModel.class)
public interface CreateGlassAccessor {
    @Accessor("CT_PROPERTY") static ModelProperty<?> links$property() { throw new AssertionError(); }
}
