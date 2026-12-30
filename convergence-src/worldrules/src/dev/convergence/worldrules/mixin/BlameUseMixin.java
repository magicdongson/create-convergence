package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.convergence.worldrules.Blame;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

/** A player's right click: hammers and staffs that act around them. */
@Mixin(ServerPlayerGameMode.class)
public abstract class BlameUseMixin {
    @WrapMethod(method = "useItem")
    private InteractionResult worldrules$use(ServerPlayer p, Level level, ItemStack item, InteractionHand hand, Operation<InteractionResult> use) {
        int mark = Blame.begin(p, null);
        try { return use.call(p, level, item, hand); } finally { Blame.end(mark); }
    }

    @WrapMethod(method = "useItemOn")
    private InteractionResult worldrules$useOn(ServerPlayer p, Level level, ItemStack item, InteractionHand hand, BlockHitResult hit, Operation<InteractionResult> use) {
        int mark = Blame.begin(p, null);
        try { return use.call(p, level, item, hand, hit); } finally { Blame.end(mark); }
    }
}
