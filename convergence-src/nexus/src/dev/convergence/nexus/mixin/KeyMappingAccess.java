package dev.convergence.nexus.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyMappingAccess {
    @Accessor("defaultKey") InputConstants.Key nexus$defaultKey();
    @Mutable @Accessor("defaultKey") void nexus$defaultKey(InputConstants.Key k);
    @Mutable @Accessor("keyModifierDefault") void nexus$defaultModifier(KeyModifier m);
}
