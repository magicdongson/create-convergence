package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.auric.AuricBlockEntity;
import dev.convergence.auric.CondenserBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Both blocks on a server that is another program: run.py NAME AuricOnline --user Guest --server FOLDER --own-server --all ... */
final class AuricOnline {
    static final BlockPos LINK = new BlockPos(0, 200, 4), JAR = new BlockPos(2, 200, 4), MANA = new BlockPos(4, 200, 4);

    static void main() {
        hear("hosting");
        connect("joined the dedicated server");
        console("op Guest", "gamerule doMobSpawning false", "time set noon", "gamemode creative Guest", "forceload add -16 -16 16 16", "fill -8 199 -8 8 199 16 smooth_stone", "fill -8 200 -8 8 206 16 air", "tp Guest 1.5 200 0.5 0 10",
            "setblock 0 200 4 auric:auric_sourcelink", "setblock 2 200 4 ars_nouveau:source_jar", "setblock 4 200 4 auric:mana_condenser");
        check("the player sees the Sourcelink", until(() -> client(() -> mc.level.getBlockEntity(LINK) instanceof AuricBlockEntity), 15000));
        check("and the Condenser", until(() -> client(() -> mc.level.getBlockEntity(MANA) instanceof CondenserBlockEntity), 5000));
        check("the server tells the player why it waits", until(() -> client(() -> ((AuricBlockEntity) mc.level.getBlockEntity(LINK)).status()) == AuricBlockEntity.Status.NO_VIS, 8000));
        console("data merge block 2 200 4 {source:1000}"); log(console("data get block 2 200 4"));
        check("the Condenser works on the server and the player sees its light", until(() -> client(() -> mc.level.getBlockState(MANA).getValue(BlockStateProperties.LIT)), 8000));
        check("the player sees the mana", until(() -> client(() -> ((CondenserBlockEntity) mc.level.getBlockEntity(MANA)).fluid().getAmount()) >= 200, 15000));
        shot("auric_online"); log(console("data get block 4 200 4"));
    }
}
