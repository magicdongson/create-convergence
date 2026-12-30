package dev.convergence.settlements.mixin;

import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Villages Unbound was once called Beyond the Village, and 49 joints in its buildings still say so. A joint names the pool it draws from, the joint it wants to meet
 * and itself; all three must be right, so a pool under the old name would not be enough: the middle of the jungle village asks for a joint "villages_unbound:streets"
 * and its streets are called "beyond_the_village:streets".
 */
@Mixin(StructureTemplate.class)
abstract class StructureTemplateMixin {
    private static final String SETTLEMENTS_OLD = "beyond_the_village:", SETTLEMENTS_NEW = "villages_unbound:";

    @Inject(method = "load", at = @At("HEAD"))
    private void settlements$newName(HolderGetter<Block> blocks, CompoundTag tag, CallbackInfo ci) {
        for (Tag b : tag.getList("blocks", Tag.TAG_COMPOUND)) {
            CompoundTag joint = ((CompoundTag) b).getCompound("nbt");
            if (!joint.contains("pool")) continue;
            for (String k : new String[]{"pool", "target", "name"}) {
                String v = joint.getString(k);
                if (v.startsWith(SETTLEMENTS_OLD)) joint.putString(k, SETTLEMENTS_NEW + v.substring(SETTLEMENTS_OLD.length()));
            }
        }
    }
}
