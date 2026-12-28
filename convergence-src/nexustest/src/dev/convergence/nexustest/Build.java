package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Compares a running game with what the build promises. The promises are lines of the file in -Dnexustest.script, made by expect.py:
 *   recipe ID            the game must have it
 *   off ID               the game must not have it
 *   model ID             a recipe of another mod the static checks count with; listed when the game does not have it, never a failure
 *   roll MACHINE ID INPUT TICKS ITEM=COUNTxCHANCE[+COUNTxCHANCE]...      MACHINE is crush, haunt or basin
 */
final class Build {
    private static final int RUNS = 128_000; // 1% then comes out as 1280 +- 36
    /** Five standard deviations: a correct chance fails about once in two million tests. */
    private static final double SIGMAS = 5;

    static void main() throws Exception {
        create();
        close();
        List<String> lines = Files.readAllLines(Path.of(System.getProperty("nexustest.script")));
        recipes(lines);
        for (String l : lines) if (l.startsWith("roll ")) try { roll(l.split(" ")); } catch (Exception x) { check(l + ": " + x, false); }
    }

    /** Shared with the test on a dedicated server: there the client's own list is compared, which is what the server sent. */
    static void compare(List<String> lines, java.util.Set<String> have, String who) {
        List<String> missing = new ArrayList<>(), alive = new ArrayList<>(), believed = new ArrayList<>();
        int n = 0;
        for (String l : lines) {
            String[] p = l.split(" ");
            if (p[0].equals("recipe")) { n++; if (!have.contains(p[1])) missing.add(p[1]); }
            if (p[0].equals("model") && !have.contains(p[1])) believed.add(p[1]);
            if (p[0].equals("off") && have.contains(p[1])) alive.add(p[1]);
        }
        for (String s : missing.subList(0, Math.min(60, missing.size()))) log("missing " + s);
        check(who + ": all " + n + " recipes of the build are loaded, missing " + missing.size() + ", all together " + have.size(), n > 0 && missing.isEmpty());
        log(who + ": recipes the static checks count with and the game does not have: " + believed.size());
        for (String s : believed) log("only in the model: " + s);
        check(who + ": switched off recipes are gone, still there: " + alive, alive.isEmpty());
    }

    private static void recipes(List<String> lines) {
        compare(lines, server(p -> { var s = new java.util.HashSet<String>(); p.server.getRecipeManager().getRecipes().forEach(h -> s.add(h.id().toString())); return s; }), "server");
    }

    private static void roll(String[] l) {
        String machine = l[1], id = l[2];
        ItemStack in = item(l[3], 1);
        int ticks = Integer.parseInt(l[4]);
        if (in.isEmpty()) { check(id + ": the input " + l[3] + " exists", false); return; }
        Map<String, Integer> got = new TreeMap<>();
        String[] ran = {null};
        srv(p -> {
            switch (machine) {
                case "crush" -> ran[0] = crush(p, in, ticks, id, got);
                case "haunt" -> ran[0] = haunt(p, in, got);
                default -> ran[0] = basin(p, id, got);
            }
        });
        check(id + ": the machine picks this recipe for " + l[3] + ", it picked " + ran[0], id.equals(ran[0]));
        for (int i = 5; i < l.length; i++) {
            String[] w = l[i].split("=");
            double mean = 0, var = 0;
            for (String part : w[1].split("\\+")) {
                String[] c = part.split("x");
                int n = Integer.parseInt(c[0]); double chance = Double.parseDouble(c[1]);
                mean += n * chance; var += n * chance * (1 - chance); // Create rolls for every single item of a result
            }
            Integer have = got.remove(w[0]);
            double want = mean * RUNS, slack = SIGMAS * Math.sqrt(var * RUNS);
            int n = have == null ? 0 : have;
            check(String.format(java.util.Locale.ROOT, "%s: %s %.4f per run, wanted %.4f +- %.4f", id, w[0], (double) n / RUNS, mean, slack / RUNS), Math.abs(n - want) <= slack + 1e-6);
        }
        check(id + ": nothing else comes out: " + got, got.isEmpty());
    }

    private static void count(Map<String, Integer> got, ItemStack s) { if (!s.isEmpty()) got.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum); }

    /** The controller between two crushing wheels does the work. Its own insert and result steps are called, without waiting for the time in between. */
    private static String crush(ServerPlayer p, ItemStack in, int ticks, String id, Map<String, Integer> got) {
        BlockPos at = p.blockPosition().offset(3, 2, 3);
        p.serverLevel().setBlockAndUpdate(at, AllBlocks.CRUSHING_WHEEL_CONTROLLER.getDefaultState());
        try {
            var be = (CrushingWheelControllerBlockEntity) p.level().getBlockEntity(at);
            var apply = CrushingWheelControllerBlockEntity.class.getDeclaredMethod("applyRecipe");
            apply.setAccessible(true);
            String ran = null;
            for (int done = 0; done < RUNS; done += 64) {
                be.inventory.clear();
                ItemStack rest = be.inventory.insertItem(0, in.copyWithCount(64), false);
                if (!rest.isEmpty()) { rest = rest.copy(); throw new IllegalStateException("the wheels took " + (64 - rest.getCount()) + " of 64"); }
                if (done == 0) {
                    ran = be.findRecipe().map(h -> h.id().toString()).orElse("nothing");
                    check(id + ": takes " + be.inventory.remainingTime + " ticks, wanted " + ticks, Math.abs(be.inventory.remainingTime - ticks) < 0.5);
                }
                apply.invoke(be);
                for (int i = 0; i < be.inventory.getSlots(); i++) count(got, be.inventory.getStackInSlot(i));
            }
            be.inventory.clear();
            return ran;
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        finally { p.serverLevel().setBlockAndUpdate(at, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); }
    }

    private static String haunt(ServerPlayer p, ItemStack in, Map<String, Integer> got) {
        for (int done = 0; done < RUNS; done += 64) {
            var out = AllFanProcessingTypes.HAUNTING.process(in.copyWithCount(64), p.level());
            if (out != null) out.forEach(s -> count(got, s));
        }
        return com.simibubi.create.AllRecipeTypes.HAUNTING.find(new net.minecraft.world.item.crafting.SingleRecipeInput(in), p.level()).map(h -> h.id().toString()).orElse("nothing");
    }

    /** Only the recipe's own dice, not the basin around it: what a basin prefers has to be seen in the game. */
    private static String basin(ServerPlayer p, String id, Map<String, Integer> got) {
        var h = p.server.getRecipeManager().byKey(ResourceLocation.parse(id)).orElse(null);
        if (h == null || !(h.value() instanceof ProcessingRecipe<?, ?> r)) return "nothing";
        for (int i = 0; i < RUNS; i++) r.rollResults(p.level().random).forEach(s -> count(got, s));
        return id;
    }
}
