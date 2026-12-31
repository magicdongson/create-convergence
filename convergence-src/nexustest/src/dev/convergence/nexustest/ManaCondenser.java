package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.hollingsworth.arsnouveau.common.block.tile.SourceJarTile;
import dev.convergence.auric.Auric;
import dev.convergence.auric.CondenserBlockEntity;
import dev.convergence.auric.CondenserBlockEntity.Status;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** The Mana Condenser: one Source for one mB, nothing made or lost on the way, every reason to stop, the bucket, and the tank below. */
final class ManaCondenser {
    static BlockPos at, jar;

    static CondenserBlockEntity be(net.minecraft.server.level.ServerPlayer p) { return (CondenserBlockEntity) p.serverLevel().getBlockEntity(at); }
    static int mana() { return server(p -> be(p).fluid().getAmount()); }
    static int source() { return server(p -> ((SourceJarTile) p.serverLevel().getBlockEntity(jar)).getSource()); }
    static void source(int n) { srv(p -> ((SourceJarTile) p.serverLevel().getBlockEntity(jar)).setSource(n)); }
    static void drain() { srv(p -> be(p).out.drain(99999, FluidAction.EXECUTE)); }
    static boolean becomes(Status s) { return until(() -> server(p -> be(p).status()) == s, 6000); }
    static void put(BlockPos b, Block x) { srv(p -> p.serverLevel().setBlock(b, x.defaultBlockState(), 3)); }
    static int below() { return server(p -> { var h = p.serverLevel().getCapability(Capabilities.FluidHandler.BLOCK, at.below(), Direction.UP); return h == null ? -1 : h.getFluidInTank(0).getAmount(); }); }

    static void main() throws Exception {
        create(); close();
        srv(p -> { BlockPos o = p.blockPosition().offset(0, 2, 5); at = o; jar = o.offset(3, -2, 0); p.setInvulnerable(true); });
        put(at, Auric.CONDENSER.get());
        check("there is liquid mana", server(p -> CondenserBlockEntity.mana() != net.minecraft.world.level.material.Fluids.EMPTY));
        check("the recipe loads", server(p -> p.server.getRecipeManager().byKey(ResourceLocation.parse("auric:mana_condenser")).isPresent()));
        check("alone it finds no Source", becomes(Status.NO_SOURCE));
        put(jar, AuricLink.b("ars_nouveau:source_jar"));
        source(1000); check("with a filled jar it works", becomes(Status.RUNNING));
        long t = server(p -> p.serverLevel().getGameTime()); int m0 = mana(); sleep(6000);
        double secs = (server(p -> p.serverLevel().getGameTime()) - t) / 20.0; int got = mana() - m0;
        check("it makes " + got + " mB in " + secs + " s, wanted 50 a second", Math.abs(got / secs - 50) <= 10);
        AuricLink.look(Vec3.atBottomCenterOf(at).add(1.4, -2, -2.8), at); shot("mana_01_working");
        check("the jar runs dry", until(() -> source() == 0, 30000)); check("and it stops", becomes(Status.NO_SOURCE));
        check("1000 Source made exactly 1000 mB: " + mana(), mana() == 1000);
        // a bucket
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            p.gameMode.useItemOn(p, p.serverLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.NORTH, at, false)); });
        check("a bucket takes all of it: " + server(p -> p.getMainHandItem().toString()), mana() == 0 && server(p -> BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).toString().equals("create_wizardry:mana_bucket")));
        srv(p -> { check("nothing can be poured in", be(p).out.fill(new FluidStack(CondenserBlockEntity.mana(), 1000), FluidAction.EXECUTE) == 0); p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); });
        // a little left in the jar
        source(7); check("the last 7 Source make 7 mB", until(() -> mana() == 7 && source() == 0, 5000)); drain();
        // redstone
        put(at.north(), Blocks.REDSTONE_BLOCK); check("redstone stops it", becomes(Status.REDSTONE)); source(500); sleep(3000); check("and it takes no Source", source() == 500 && mana() == 0);
        put(at.north(), Blocks.AIR); check("it goes on", becomes(Status.RUNNING));
        // full
        srv(p -> p.server.tickRateManager().setTickRate(100)); source(9000);
        check("it fills up", until(() -> server(p -> be(p).status()) == Status.FULL, 60000)); int s = source(); sleep(3000);
        check("full at " + mana() + ", and the Source stays in the jar", mana() == CondenserBlockEntity.CAPACITY && source() == s);
        srv(p -> p.server.tickRateManager().setTickRate(20));
        AuricLink.look(Vec3.atBottomCenterOf(at).add(1.4, -2, -2.8), at); shot("mana_02_full");
        // a tank below
        source(0); put(at.below(), AuricLink.b("create:fluid_tank"));
        check("a tank below takes it: " + below(), until(() -> mana() == 0 && below() == 4000, 8000)); sleep(1500);
        AuricLink.look(Vec3.atBottomCenterOf(at).add(2, -2, -3.5), at.below()); shot("mana_03_tank"); check("and nothing leaks away there", below() == 4000);
        // saving
        srv(p -> { var l = p.serverLevel(); be(p).out.drain(99999, FluidAction.EXECUTE); });
        put(at.below(), Blocks.AIR); source(120); check("mana again", until(() -> mana() == 120, 8000));
        srv(p -> { var l = p.serverLevel(); var tag = be(p).saveWithFullMetadata(l.registryAccess()); l.setBlock(at, Blocks.AIR.defaultBlockState(), 3); l.setBlock(at, Auric.CONDENSER.get().defaultBlockState(), 3); be(p).loadWithComponents(tag, l.registryAccess()); });
        check("saving keeps the mana: " + mana(), mana() == 120);
        srv(p -> { var l = p.serverLevel(); var d = Block.getDrops(l.getBlockState(at), l, at, be(p)); check("it drops itself", d.size() == 1 && d.get(0).is(Auric.CONDENSER_ITEM.get())); });
        // the two blocks together through the same jar: no Source is lost
        source(200); drain(); check("ends as one for one", until(() -> source() == 0 && mana() == 200, 10000));
    }
}
