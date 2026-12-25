package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** The Mana Siphon with one player and with two. */
final class Siphon {
    static float mana(ServerPlayer p) { return MagicData.getPlayerMagicData(p).getMana(); }

    static net.ttzplayz.create_wizardry.block.mana_siphon.ManaSiphonBlockEntity be(ServerPlayer p, BlockPos at) {
        return (net.ttzplayz.create_wizardry.block.mana_siphon.ManaSiphonBlockEntity) p.level().getBlockEntity(at);
    }

    static void main() {
        create();
        close();
        BlockPos at = server(p -> p.blockPosition().offset(0, 0, 4));
        var block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create_wizardry:mana_siphon"));
        srv(p -> {
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.setInvulnerable(true);
            p.serverLevel().setBlockAndUpdate(at, block.defaultBlockState());
        });
        log("siphon " + server(p -> p.level().getBlockState(at).toString()));
        srv(p -> { // it is a cogwheel itself, so another one beside it drives it
            p.level().setBlockAndUpdate(at.north().below(), AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(CreativeMotorBlock.FACING, Direction.UP));
            p.level().setBlockAndUpdate(at.north(), AllBlocks.COGWHEEL.getDefaultState());
        });
        sleep(1500);
        int[] rpm = {server(p -> (int) Math.abs(be(p, at).getSpeed()))};
        check("it turns", rpm[0] > 0);
        float[] one = run(at, false), two = run(at, true);
        check("one player in 2 s: " + one[0] + " mB for " + one[1] + " mana", one[0] >= 100 && Math.abs(one[0] - 4 * one[1]) <= 4);
        check("two players in 2 s: " + two[0] + " mB for " + two[1] + " and " + two[2] + " mana", two[2] > 0 && two[0] > one[0] * 1.6);
        srv(p -> { p.removeAllEffects(); be(p, at).internalTank.getPrimaryHandler().setFluid(new net.neoforged.neoforge.fluids.FluidStack(fluid(), 997)); MagicData.getPlayerMagicData(p).setMana(100); });
        sleep(1500);
        int amount = server(p -> be(p, at).storedMana());
        float left = server(Siphon::mana);
        check("a full tank takes only what fits: " + amount + " mB, " + left + " mana left", amount == 1000 && left >= 98);
    }

    static net.minecraft.world.level.material.Fluid fluid() { return BuiltInRegistries.FLUID.get(ResourceLocation.parse("create_wizardry:mana")); }

    /** mB gained, mana lost by the player, mana lost by the other. The siphon's own ticks are run here, so nothing regenerates in between. */
    static float[] run(BlockPos at, boolean both) {
        return server(p -> {
            p.teleportTo(at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5);
            var f = HealSpells.friend(p);
            f.setPos(both ? p.position().add(0.8, 0, 0) : p.position().add(30, 0, 0));
            for (var x : java.util.List.of(p, f)) { x.removeAllEffects(); MagicData.getPlayerMagicData(x).setMana(100); }
            var s = be(p, at);
            s.internalTank.getPrimaryHandler().setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY);
            for (int i = 0; i < 40; i++) { s.setSpeed(160); s.tick(); }
            return new float[]{s.storedMana(), 100 - mana(p), 100 - mana(f)};
        });
    }
}
