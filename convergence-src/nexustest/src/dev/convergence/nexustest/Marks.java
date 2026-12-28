package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** B17: Block XP forgets placed blocks that are gone, and only those. B19: Nexus' recipe book is built again after /reload. */
final class Marks {
    private static final int FAR = 3000;   // away from the spawn chunks, which never unload

    static void main() throws Exception {
        create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); });
        BlockPos home = server(ServerPlayer::blockPosition), base = new BlockPos(home.getX() + FAR, 200, home.getZ());
        BlockPos floor = new BlockPos((base.getX() >> 4 << 4) + 4, 200, (base.getZ() >> 4 << 4) + 4);
        there(floor);
        srv(p -> {
            for (BlockPos b : BlockPos.betweenClosed(floor, floor.offset(8, 0, 8))) p.level().setBlockAndUpdate(b, Blocks.OBSIDIAN.defaultBlockState());
            p.teleportTo(p.serverLevel(), floor.getX() + 4.5, 201, floor.getZ() + 4.5, 0, 0);
        });
        BlockPos stays = floor.offset(1, 1, 1), blown = floor.offset(7, 1, 7), wet = floor.offset(1, 1, 7);
        srv(p -> { for (BlockPos b : new BlockPos[]{stays, blown, wet}) {
            p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:dirt", 1));
            p.gameMode.useItemOn(p, p.serverLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(b.below()), Direction.UP, b.below(), false));
        } });
        check("three placed blocks have a mark", server(p -> marks(p, floor).size()) == 3);
        srv(p -> { p.level().explode(null, blown.getX() + .5, blown.getY() + 1, blown.getZ() + .5, 2, Level.ExplosionInteraction.BLOCK); p.level().setBlockAndUpdate(wet, Blocks.WATER.defaultBlockState()); });
        check("the explosion took one, one is water, one still stands", server(p -> p.level().getBlockState(blown).isAir() && p.level().getBlockState(wet).is(Blocks.WATER) && p.level().getBlockState(stays).is(Blocks.DIRT)));
        log("marks before the chunk is loaded again: " + server(p -> marks(p, floor).size()));
        there(new BlockPos(floor.getX() + FAR, 200, floor.getZ()));
        boolean away = false;
        for (int i = 0; i < 120 && !away; i++) { sleep(500); away = server(p -> p.serverLevel().getChunkSource().getChunkNow(floor.getX() >> 4, floor.getZ() >> 4) == null); }
        check("the chunk was unloaded", away);
        there(floor.above());
        Set<Long> left = server(p -> Set.copyOf(marks(p, floor)));
        check("only the block that still stands has its mark, " + left.size() + " left", left.equals(Set.of(stays.asLong())));
        book();
    }

    private static void there(BlockPos b) {
        srv(p -> { p.setNoGravity(true); p.teleportTo(p.serverLevel(), b.getX() + 4.5, b.getY() + 1, b.getZ() + 4.5, 0, 0); });
        sleep(4000);
    }

    @SuppressWarnings("unchecked")
    private static Set<Long> marks(ServerPlayer p, BlockPos b) {
        var type = (net.neoforged.neoforge.attachment.AttachmentType<Set<Long>>) NeoForgeRegistries.ATTACHMENT_TYPES.get(ResourceLocation.parse("blockxp:placed"));
        var chunk = p.serverLevel().getChunkAt(b);
        return chunk.hasData(type) ? chunk.getData(type) : Set.of();
    }

    private static void book() throws Exception {
        check("Nexus opens", open());
        var c = Class.forName("dev.convergence.nexus.client.RecipeBook");
        var all = c.getDeclaredField("all"); all.setAccessible(true);
        var tick = c.getDeclaredMethod("tick"); tick.setAccessible(true);
        var of = dev.convergence.nexus.client.NexusScreen.class.getDeclaredField("book"); of.setAccessible(true);
        java.util.function.Supplier<Object> list = () -> client(() -> { try { tick.invoke(of.get(nexus())); return all.get(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        Object before = list.get();
        check("the recipe book is kept while nothing changes", before == list.get());
        Elites.command("reload");
        check("the recipe book is built again after /reload", until(() -> list.get() != before, 120000));
        close();
    }
}
