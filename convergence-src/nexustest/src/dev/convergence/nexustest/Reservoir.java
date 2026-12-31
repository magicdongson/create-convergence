package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.leclowndu93150.thaumaturge.api.aspect.AspectCapabilities;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.IAspectSource;
import com.leclowndu93150.thaumaturge.content.essentia.reservoir.BlockEntityEssentiaReservoir;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityPedestal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** The infusion altar takes its essentia out of an Essentia Reservoir that holds several aspects, with no jar near. --part before: the game without the fix. */
final class Reservoir {
    static BlockPos o, store;

    static Block block(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse("thaumaturge:" + id)); }
    static Holder<IAspect> aspect(net.minecraft.server.level.ServerLevel l, String id) {
        return l.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY).getHolderOrThrow(net.minecraft.resources.ResourceKey.create(IAspect.REGISTRY_KEY, ResourceLocation.parse("thaumaturge:" + id)));
    }
    /** 40 Terra and 30 Victus, through its open sides. */
    static void fill(net.minecraft.server.level.ServerLevel l, BlockPos at) {
        var r = (BlockEntityEssentiaReservoir) l.getBlockEntity(at);
        for (Direction d : Direction.values()) if (r.receivesOn(d)) { r.insert(aspect(l, "terra"), 40, d, false); r.insert(aspect(l, "victus"), 30, d, false); }
    }
    static int held(String id) { return server(p -> ((BlockEntityEssentiaReservoir) p.serverLevel().getBlockEntity(store)).contents().amountOf(aspect(p.serverLevel(), id))); }
    static BlockEntityInfusionMatrix matrix(net.minecraft.server.level.ServerPlayer p) { return (BlockEntityInfusionMatrix) p.serverLevel().getBlockEntity(o.above(2)); }

    /** A brass plate as the recipe wants it, by its tag: in the pack that is Create's Brass Sheet, Thaumaturge's own is taken out of the tag there. */
    static ItemStack plate() {
        var all = BuiltInRegistries.ITEM.getTag(net.minecraft.tags.ItemTags.create(ResourceLocation.parse("c:plates/brass"))).orElseThrow();
        return new ItemStack(all.get(0));
    }

    static final java.util.List<Float> creaks = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

    static void main() throws Exception {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.PlayLevelSoundEvent.AtPosition e) -> {
            if (!e.getLevel().isClientSide() && e.getSound() != null && e.getSound().value().getLocation().toString().equals("thaumaturge:creak")) creaks.add(e.getOriginalVolume());
        });
        boolean before = "before".equals(System.getProperty("nexustest.part"));
        create(); close();
        srv(p -> {
            p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "thaumaturge research " + p.getScoreboardName() + " everything");
            var l = p.serverLevel(); o = p.blockPosition().offset(0, 0, 5); store = o.offset(6, 0, 0);
            l.setBlock(o, block("pedestal_arcane").defaultBlockState(), 3);
            for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2) l.setBlock(o.offset(x, 0, z), block("pillar_arcane").defaultBlockState(), 3);
            l.setBlock(o.offset(3, 0, 0), block("pedestal_arcane").defaultBlockState(), 3);
            l.setBlock(o.above(2), block("infusion_matrix").defaultBlockState(), 3);
            l.setBlock(store, block("essentia_reservoir").defaultBlockState(), 3);
            ((BlockEntityPedestal) l.getBlockEntity(o)).setItem(new ItemStack(net.minecraft.world.item.Items.TOTEM_OF_UNDYING));
            ((BlockEntityPedestal) l.getBlockEntity(o.offset(3, 0, 0))).setItem(plate());
            fill(l, store);
        });
        check("the reservoir holds 40 Terra and 30 Victus: " + held("terra") + ", " + held("victus"), held("terra") == 40 && held("victus") == 30);
        boolean source = server(p -> p.serverLevel().getCapability(AspectCapabilities.CONTAINER, store, null) instanceof IAspectSource);
        check("the altar can see the reservoir: " + source, source != before);
        srv(p -> { matrix(p).onRightClick(p.serverLevel(), p); });
        sleep(1500);
        srv(p -> { if (!matrix(p).isCrafting()) matrix(p).onRightClick(p.serverLevel(), p); });
        log("the plate on the pedestal: " + server(p -> BuiltInRegistries.ITEM.getKey(((BlockEntityPedestal) p.serverLevel().getBlockEntity(o.offset(3, 0, 0))).getItem().getItem())));
        check("the infusion starts", until(() -> server(p -> matrix(p).isCrafting()), 5000));
        if (before) { sleep(15000); check("without the fix nothing is taken: " + held("victus"), held("victus") == 30); return; }
        shot("reservoir_01");
        String charm = "charm_undying";
        boolean done = until(() -> server(p -> BuiltInRegistries.ITEM.getKey(((BlockEntityPedestal) p.serverLevel().getBlockEntity(o)).getItem().getItem()).getPath().equals(charm)), 120000);
        check("the infusion finishes", done);
        check("it took the 25 Victus and no Terra: " + held("victus") + ", " + held("terra"), held("victus") == 5 && held("terra") == 40);
        srv(p -> {
            var s = (IAspectSource) p.serverLevel().getCapability(AspectCapabilities.CONTAINER, store, null); var v = aspect(p.serverLevel(), "victus");
            check("asking for more than there is takes nothing", !s.drain(v, 6) && s.getAspects().amountOf(v) == 5);
            check("devices that fill jars leave it alone", !s.accepts(v) && s.fill(v, 1) == 0);
        });
        shot("reservoir_02");
        // the creak comes at random: call it until it was heard ten times
        srv(p -> {
            try {
                var m = BlockEntityEssentiaReservoir.class.getDeclaredMethod("creak", net.minecraft.world.level.Level.class, BlockPos.class); m.setAccessible(true);
                creaks.clear();
                for (int i = 0; i < 200000 && creaks.size() < 10; i++) m.invoke(p.serverLevel().getBlockEntity(store), p.serverLevel(), store);
            } catch (ReflectiveOperationException x) { log("" + x); }
        });
        check("it creaks at a quarter of the volume: " + creaks, creaks.size() >= 10 && creaks.stream().allMatch(v -> v == .25F));
    }
}
