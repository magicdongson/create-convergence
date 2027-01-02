package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import java.util.TreeMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Washing gravel as the fan does it: 25 % flint, 25 % one iron nugget, 1 % nine iron nuggets at once. */
final class B9Gravel {
    static void main() throws Exception {
        create(); close();
        srv(p -> {
            var fan = new AllFanProcessingTypes.SplashingType(); int runs = 100000;
            var seen = new TreeMap<String, Integer>();
            for (int i = 0; i < runs; i++) for (ItemStack s : fan.process(new ItemStack(Items.GRAVEL), p.level())) if (!s.isEmpty()) seen.merge(s.getCount() + " " + s.getItem(), 1, Integer::sum);
            log("GRAVEL x" + runs + " " + seen);
            check("25 % flint", near(seen, "1 minecraft:flint", 25000, 700));
            // both wins in one wash lie in one stack of ten
            int one = seen.getOrDefault("1 minecraft:iron_nugget", 0), nine = seen.getOrDefault("9 minecraft:iron_nugget", 0), both = seen.getOrDefault("10 minecraft:iron_nugget", 0);
            check("25 % one nugget: " + (one + both), Math.abs(one + both - 25000) < 700);
            check("1 % nine nuggets at once: " + (nine + both), Math.abs(nine + both - 1000) < 160);
            check("nothing else", seen.size() == 4 && both > 0);
            int flint = 0, iron = 0, other = 0, stacks = 1500;
            for (int i = 0; i < stacks; i++) for (ItemStack s : fan.process(new ItemStack(Items.GRAVEL, 64), p.level())) { if (s.is(Items.FLINT)) flint += s.getCount(); else if (s.is(Items.IRON_NUGGET)) iron += s.getCount(); else other += s.getCount(); }
            double n = stacks * 64;
            log("GRAVEL stacks of 64: flint " + flint / n + ", nuggets " + iron / n + ", other " + other);
            check("stacks of 64 give the same", Math.abs(flint / n - .25) < .01 && Math.abs(iron / n - .34) < .015 && other == 0);
            // outputs that are not rare are still rolled one by one
            var common = new ProcessingOutput(Items.GOLD_NUGGET, 3, .125f); var sizes = new TreeMap<Integer, Integer>();
            for (int i = 0; i < runs; i++) sizes.merge(common.rollOutput(p.getRandom()).getCount(), 1, Integer::sum);
            check("red sand's three nuggets as before: " + sizes, sizes.get(1) > sizes.get(2) && sizes.get(2) > sizes.get(3));
        });
        until(() -> client(() -> dev.emi.emi.api.EmiApi.getRecipeManager() != null && !dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().isEmpty()), 90000);
        var page = client(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().stream().filter(r -> String.valueOf(r.getId()).endsWith("splashing/gravel")).findFirst().orElse(null));
        check("EMI has the page", page != null);
        if (page != null) {
            log("EMI outputs " + client(() -> page.getOutputs().stream().map(o -> o.getAmount() + " " + o.getId() + " " + o.getChance()).toList()));
            run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); sleep(1500);
            run(() -> dev.emi.emi.api.EmiApi.displayRecipe(page)); sleep(2000); shot("b9_gravel"); close();
        }
    }
    static boolean near(TreeMap<String, Integer> m, String k, int want, int off) { return Math.abs(m.getOrDefault(k, 0) - want) < off; }
}
