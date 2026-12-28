package dev.convergence.pairdoors;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Two matching doors side by side move together when a player uses one. Runs on the server, and on the client so that nothing lags behind. */
@Mod("pairdoors")
public final class PairDoors {
    private static final ModConfigSpec.BooleanValue ON;
    private static final ModConfigSpec SPEC;

    static {
        var b = new ModConfigSpec.Builder();
        ON = b.comment("Matching double doors open and close together. Sneak while using a door to move only that one.").define("doubleDoors", true);
        SPEC = b.build();
    }

    public PairDoors(ModContainer container) { container.registerConfig(ModConfig.Type.COMMON, SPEC); }

    /** Lets the player use the block as always. If that moved a door, the other wing is used the same way, so locked and warded doors keep their say. */
    public static InteractionResult use(Level level, Player player, BlockHitResult hit, Supplier<InteractionResult> vanilla) {
        BlockPos pos = hit.getBlockPos();
        BlockState before = level.getBlockState(pos);
        InteractionResult result = vanilla.get();
        if (!(before.getBlock() instanceof DoorBlock) || !SPEC.isLoaded() || !ON.get() || player.isSecondaryUseActive()) return result;
        BlockState now = level.getBlockState(pos);
        if (!now.is(before.getBlock()) || now.getValue(DoorBlock.OPEN) == before.getValue(DoorBlock.OPEN)) return result;
        BlockPos other = other(pos, now);
        BlockState wing = level.getBlockState(other);
        if (matches(now, wing) && wing.getValue(DoorBlock.OPEN) != now.getValue(DoorBlock.OPEN) && !wing.getValue(DoorBlock.POWERED) && level.mayInteract(player, other))
            wing.useWithoutItem(level, player, new BlockHitResult(hit.getLocation().add(other.getX() - pos.getX(), 0, other.getZ() - pos.getZ()), hit.getDirection(), other, hit.isInside()));
        return result;
    }

    private static BlockPos other(BlockPos pos, BlockState door) {
        Direction facing = door.getValue(DoorBlock.FACING);
        return pos.relative(door.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
    }

    private static boolean matches(BlockState door, BlockState wing) {
        return wing.is(door.getBlock()) && wing.getValue(DoorBlock.FACING) == door.getValue(DoorBlock.FACING)
            && wing.getValue(DoorBlock.HALF) == door.getValue(DoorBlock.HALF) && wing.getValue(DoorBlock.HINGE) != door.getValue(DoorBlock.HINGE);
    }
}
