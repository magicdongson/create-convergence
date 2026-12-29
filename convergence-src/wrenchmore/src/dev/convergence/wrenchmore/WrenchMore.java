package dev.convergence.wrenchmore;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Create's wrench on blocks of its addons that do not know the wrench. Two block tags say which: wrenchmore:turn and wrenchmore:pick_up.
 * Turning and picking up are Create's own, so both sound, drop and ask for permission as on a block of Create. Blocks that know the
 * wrench are never touched.
 */
@Mod("wrenchmore")
public final class WrenchMore {
    private static final TagKey<Block> TURN = tag("turn"), PICK_UP = tag("pick_up");
    private static final IWrenchable CREATE = new IWrenchable() {};

    private static TagKey<Block> tag(String name) { return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("wrenchmore", name)); }

    public WrenchMore() { NeoForge.EVENT_BUS.addListener(EventPriority.LOW, WrenchMore::use); }

    private static void use(PlayerInteractEvent.RightClickBlock e) {
        var p = e.getEntity();
        var stack = e.getItemStack();
        if (!AllItems.WRENCH.isIn(stack) || !p.mayBuild() || p.isSpectator()) return;
        var level = e.getLevel();
        var state = level.getBlockState(e.getPos());
        if (state.getBlock() instanceof IWrenchable) return;
        boolean sneak = p.isShiftKeyDown();
        if (!state.is(sneak ? PICK_UP : TURN)) return;
        if (!level.mayInteract(p, e.getPos())) return;
        var at = new UseOnContext(p, e.getHand(), e.getHitVec());
        if (sneak) CREATE.onSneakWrenched(state, at);
        else {
            BlockState turned = CREATE.getRotatedBlockState(state, at.getClickedFace());
            // a block that only knows north, east, south and west turns from its sides too, not only from above
            if (turned == state) turned = CREATE.getRotatedBlockState(state, Direction.UP);
            if (turned == state || !turned.canSurvive(level, e.getPos())) return; // the click does what it always did
            KineticBlockEntity.switchToBlockState(level, e.getPos(), CREATE.updateAfterWrenched(turned, at));
            if (!level.isClientSide) IWrenchable.playRotateSound(level, e.getPos());
        }
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
    }
}
