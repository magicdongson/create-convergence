package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import dev.convergence.firebox.Alloying;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** Brief 5: molten metals in a hot Basin. Every alloy, both orders, no heat, wrong things, and the books: nothing made, nothing lost. */
final class B5Basin {
    static BlockPos at;
    static final String W = "create_wt:molten_", A = "alloygear:molten_";

    static IFluidHandler tank(ServerPlayer p) { return p.serverLevel().getCapability(Capabilities.FluidHandler.BLOCK, at, null); }
    static int pour(String f, int n) { return server(p -> tank(p).fill(new FluidStack(BuiltInRegistries.FLUID.get(ResourceLocation.parse(f)), n), FluidAction.EXECUTE)); }
    static int of(String f) { return server(p -> { int n = 0; for (int i = 0; i < tank(p).getTanks(); i++) if (BuiltInRegistries.FLUID.getKey(tank(p).getFluidInTank(i).getFluid()).toString().equals(f)) n += tank(p).getFluidInTank(i).getAmount(); return n; }); }
    static String all() { return server(p -> { var b = new StringBuilder(); for (int i = 0; i < tank(p).getTanks(); i++) b.append(tank(p).getFluidInTank(i)).append("; "); return b.toString(); }); }
    static void fresh(BlazeBurnerBlock.HeatLevel h) {
        srv(p -> { var l = p.serverLevel(); l.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
            l.setBlock(at.below(), h == null ? Blocks.STONE.defaultBlockState() : B5.b("create:blaze_burner").defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, h), 2);
            lit(l); l.setBlock(at, B5.b("create:basin").defaultBlockState(), 3); });
        sleep(300);
    }
    static void hold(BlazeBurnerBlock.HeatLevel h) { srv(p -> { p.serverLevel().setBlock(at.below(), B5.b("create:blaze_burner").defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, h), 2); lit(p.serverLevel()); }); }
    /** Without fuel a burner is cold again a tick later; a creative one keeps its fire. */
    static void lit(net.minecraft.server.level.ServerLevel l) { if (l.getBlockEntity(at.below()) instanceof com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity b) b.isCreative = true; }
    static void put(String id, int n) { srv(p -> net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(((BasinBlockEntity) p.serverLevel().getBlockEntity(at)).getInputInventory(), item(id, n), false)); }

    /** name, first metal, mB, second metal, mB, the alloy, mB, the heat, an item of it and how many */
    static void alloy(String name, String a, int na, String b, int nb, String out, int n, BlazeBurnerBlock.HeatLevel h, String extra, int ne) {
        for (boolean turned : new boolean[]{false, true}) {
            fresh(h);
            if (extra != null) put(extra, ne);
            int got = turned ? pour(b, nb) + pour(a, na) : pour(a, na) + pour(b, nb);
            boolean ok = until(() -> of(out) == n, 9000);
            check(name + (turned ? " the other way round: " : ": ") + got + " mB in, " + all(), ok && got == na + nb && of(a) == 0 && of(b) == 0);
        }
    }

    static void main() {
        create(); close();
        srv(p -> { p.setInvulnerable(true); at = p.blockPosition().offset(0, 1, 3); });
        var H = BlazeBurnerBlock.HeatLevel.KINDLED; var S = BlazeBurnerBlock.HeatLevel.SEETHING;
        srv(p -> log("alloys: " + Alloying.recipes(p.serverLevel()).stream().map(r -> r.id().toString()).toList()));
        fresh(H); pour(W + "copper", 300); pour(W + "zinc", 300);
        srv(p -> { try {
            var b = (BasinBlockEntity) p.serverLevel().getBlockEntity(at); var r = (com.simibubi.create.content.processing.basin.BasinRecipe) p.server.getRecipeManager().byKey(ResourceLocation.parse("convergence:alloying/brass")).get().value();
            var hm = BasinBlockEntity.class.getDeclaredMethod("getHeatLevel"); hm.setAccessible(true);
            log("why: below " + p.serverLevel().getBlockState(at.below()) + " heat " + hm.invoke(b) + " needs " + r.getRequiredHeat() + " state " + b.getBlockState() + " filter " + b.getFilter() + " result " + r.getFluidResults() + " passes " + (b.getFilter() != null && b.getFilter().test(r.getFluidResults().get(0)))
                + " continue " + b.canContinueProcessing() + " fluids " + r.getFluidIngredients().stream().map(i -> i.amount() + "x" + java.util.Arrays.toString(i.getFluids()) + " " + i.test(tank(p).getFluidInTank(2)) + i.test(tank(p).getFluidInTank(3))).toList()
                + " out " + b.acceptOutputs(List.of(), List.of(r.getFluidResults().get(0)), true) + " match " + com.simibubi.create.content.processing.basin.BasinRecipe.match(b, r));
            Alloying.step(b); log("after a step by hand: " + b.getTanks()); } catch (Exception e) { log("why failed: " + e); } });
        log("after a step by hand: " + all());
        check("six of them", server(p -> Alloying.recipes(p.serverLevel()).size()) == 6);
        alloy("brass", W + "copper", 300, W + "zinc", 300, W + "brass", 600, H, null, 0);
        B5.look(server(p -> p.position()).add(0, 1.2, 0.6), at); shot("b5_brass");
        alloy("electrum", W + "gold", 200, A + "silver", 200, A + "electrum", 400, H, null, 0);
        alloy("bronze", W + "copper", 600, W + "zinc", 200, A + "bronze", 600, H, "create:cinder_flour", 6);
        alloy("aeternium", A + "terminite", 200, W + "netherite", 200, A + "aeternium", 200, S, null, 0);
        alloy("netherite and iron", W + "netherite", 200, W + "iron", 800, A + "netherite_iron", 200, S, null, 0);
        alloy("netherite and gold", A + "netherite_iron", 200, W + "gold", 600, A + "netherite_gold", 200, S, "irons_spellbooks:mithril_ingot", 2);
        // cold, or not hot enough
        fresh(null); pour(W + "copper", 300); pour(W + "zinc", 300); sleep(4000);
        check("cold it stays two metals: " + all(), of(W + "copper") == 300 && of(W + "zinc") == 300 && of(W + "brass") == 0);
        hold(H); check("then it is heated: " + all(), until(() -> of(W + "brass") == 600, 9000));
        fresh(H); pour(A + "terminite", 200); pour(W + "netherite", 200); sleep(3000);
        check("aeternium wants the blue fire: " + all(), of(A + "aeternium") == 0 && of(A + "terminite") == 200);
        // unequal amounts leave the rest
        fresh(H); pour(W + "copper", 350); pour(W + "zinc", 120); sleep(4000);
        check("the rest stays: " + all(), of(W + "brass") == 200 && of(W + "copper") == 250 && of(W + "zinc") == 20);
        // more than fits
        fresh(H); pour(W + "copper", 1000); pour(W + "zinc", 1000); sleep(9000);
        check("a full Basin stops and keeps the rest: " + all(), of(W + "brass") == 1000 && of(W + "copper") == 500 && of(W + "zinc") == 500);
        srv(p -> { for (int i = 0; i < 4; i++) if (BuiltInRegistries.FLUID.getKey(tank(p).getFluidInTank(i).getFluid()).getPath().equals("molten_brass")) { tank(p).drain(tank(p).getFluidInTank(i).copy(), FluidAction.EXECUTE); break; } });
        check("emptied, it goes on: " + all(), until(() -> of(W + "brass") == 1000 && of(W + "copper") == 0, 9000));
        // no alloy of these
        fresh(H); pour(W + "iron", 300); pour(W + "copper", 300); sleep(3000); check("iron and copper stay apart: " + all(), of(W + "iron") == 300 && of(W + "copper") == 300);
        fresh(H); pour("minecraft:water", 500); pour("minecraft:lava", 500); sleep(3000); check("water and lava are left alone: " + all(), of("minecraft:water") == 500 && of("minecraft:lava") == 500);
        // the filter
        fresh(H); srv(p -> ((BasinBlockEntity) p.serverLevel().getBlockEntity(at)).getFilter().setFilter(item("minecraft:apple", 1))); pour(W + "copper", 300); pour(W + "zinc", 300); sleep(3000);
        check("a filter for something else holds it back: " + all(), of(W + "brass") == 0 && of(W + "copper") == 300);
        // over a Firebox
        srv(p -> { var l = p.serverLevel(); l.setBlock(at, Blocks.AIR.defaultBlockState(), 3); log("recipe for mixers: " + p.server.getRecipeManager().byKey(ResourceLocation.parse("convergence:alloying/brass")).isPresent()); });
    }
}
