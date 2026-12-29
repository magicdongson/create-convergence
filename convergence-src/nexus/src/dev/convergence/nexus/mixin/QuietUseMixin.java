package dev.convergence.nexus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.convergence.nexus.Quiet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

/** The click that only looks into a container, see {@link Quiet}. */
@Mixin(ServerPlayerGameMode.class)
abstract class QuietUseMixin {
    @WrapMethod(method = "useItemOn")
    private InteractionResult nexus$look(ServerPlayer p, Level level, ItemStack stack, InteractionHand hand, BlockHitResult hit, Operation<InteractionResult> use) {
        var before = p.containerMenu;
        Quiet.useStart(p, hit.getBlockPos());
        try { return use.call(p, level, stack, hand, hit); } finally { Quiet.useEnd(p, before); }
    }
}
