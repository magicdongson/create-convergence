package dev.convergence.worldrules.mixin;

import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** YAGM keeps one record for each gravestone of a dimension until it is emptied, but has no way to list them. */
@Pseudo
@Mixin(targets = "it.hurts.sskirillss.yagm.data.gravedata.GraveDataManager", remap = false)
public interface GraveRecords {
    @Accessor(value = "graves", remap = false) Map<UUID, CompoundTag> worldrules$all();
}
