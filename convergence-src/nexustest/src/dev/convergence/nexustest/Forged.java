package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

/** Longswords and spears step by step, the way Deployer and Press look their recipes up. */
final class Forged {
    static void check(String result, String start, String... steps) {
        String got = server(p -> {
            ItemStack s = item(start, 1);
            for (String step : steps) {
                if (step.equals("press")) {
                    var r = SequencedAssemblyRecipe.getRecipe(p.level(), s, AllRecipeTypes.PRESSING.<net.minecraft.world.item.crafting.SingleRecipeInput, PressingRecipe>getType(), PressingRecipe.class);
                    if (r.isEmpty()) return "nothing at the press";
                    s = r.get().value().rollResults(p.getRandom()).getFirst(); continue;
                }
                var inv = new ItemStackHandler(2); inv.setStackInSlot(0, s); inv.setStackInSlot(1, item(step, 1));
                var r = SequencedAssemblyRecipe.getRecipe(p.level(), new RecipeWrapper(inv), AllRecipeTypes.DEPLOYING.<RecipeWrapper, DeployerApplicationRecipe>getType(), DeployerApplicationRecipe.class);
                if (r.isEmpty()) return "nothing for " + step;
                s = r.get().value().rollResults(p.getRandom()).getFirst();
            }
            return BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        });
        NexusTest.check("deployers and press make " + result + ": " + got, got.equals(result));
    }
    static void all() {
        for (String m : new String[]{"iron", "diamond"}) {
            String b = "create_wt:" + m + "_sword_head", h = "create_wt:handle";
            check("fight_club:" + m + "_longsword", b, b, "press", h);
            check("fight_club:" + m + "_spear", h, b, h, "press");
        }
    }
    private Forged() {}
}
