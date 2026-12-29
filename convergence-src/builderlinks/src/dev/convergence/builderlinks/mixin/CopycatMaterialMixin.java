package dev.convergence.builderlinks.mixin;

import com.kruf.createcopycatcasing.client.CopycatModelProperties;
import com.kruf.createcopycatcasing.copycat.CopycatMaterial;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import dev.convergence.builderlinks.ClientLinks;
import dev.convergence.builderlinks.Framed;
import dev.convergence.builderlinks.Frames;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.blockentity.FramedBlockEntity;

@Mixin(CopycatMaterial.class)
abstract class CopycatMaterialMixin implements Framed {
    @Shadow @Final private SmartBlockEntity owner;
    @Shadow private BlockState material;
    @Unique private CompoundTag links$tag;
    @Unique private FramedBlockEntity links$frame;

    @Override
    public void links$setFrame(CompoundTag tag) { links$tag = tag; links$frame = null; }

    @Override
    public FramedBlockEntity links$frame() {
        BlockState look = material;
        if (!Frames.framed(look) || owner.getLevel() == null) return null;
        FramedBlockEntity f = links$frame;
        if (f != null && f.getBlockState() == look) return f;
        if (!(((EntityBlock) look.getBlock()).newBlockEntity(owner.getBlockPos(), look) instanceof FramedBlockEntity made)) return null;
        if (links$tag != null) made.loadCustomOnly(links$tag, owner.getLevel().registryAccess());
        return links$frame = made;
    }

    @Inject(method = "set(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void links$other(BlockState state, ItemStack item, CallbackInfo ci) { if (!Frames.framed(state)) links$setFrame(null); }

    /** A slope is meant to face the way it was put, whatever the casing beside it does. */
    @Inject(method = "matchNeighbours", at = @At("HEAD"), cancellable = true)
    private void links$asPut(BlockState state, CallbackInfoReturnable<BlockState> cir) { if (Frames.framed(state)) cir.setReturnValue(state); }

    @Inject(method = "write", at = @At("TAIL"))
    private void links$write(CompoundTag tag, HolderLookup.Provider regs, CallbackInfo ci) { if (links$tag != null) tag.put("FramedCasing", links$tag); }

    @Inject(method = "read", at = @At("RETURN"), cancellable = true)
    private void links$read(CompoundTag tag, HolderLookup.Provider regs, CallbackInfoReturnable<Boolean> cir) {
        CompoundTag t = tag.contains("FramedCasing") ? tag.getCompound("FramedCasing") : null;
        if (Objects.equals(t, links$tag)) return;
        links$setFrame(t);
        cir.setReturnValue(true);
    }

    @WrapOperation(method = "applyLight", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I"))
    private int links$light(BlockState state, BlockGetter level, BlockPos pos, Operation<Integer> original) {
        FramedBlockEntity f = links$frame();
        return f == null ? original.call(state, level, pos) : Frames.light(f);
    }

    @Inject(method = "modelData", at = @At("HEAD"), cancellable = true)
    private void links$model(CallbackInfoReturnable<ModelData> cir) {
        FramedBlockEntity f = links$frame();
        if (f != null) cir.setReturnValue(ModelData.builder().with(CopycatModelProperties.MATERIAL, material).with(ClientLinks.FRAME, f.getModelData(false)).build());
    }
}
