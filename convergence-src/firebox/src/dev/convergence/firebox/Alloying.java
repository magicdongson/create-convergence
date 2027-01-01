package dev.convergence.firebox;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

/**
 * Molten metals in a heated Basin alloy by themselves, no matter which was poured in first. These are ordinary mixing recipes, and Create's own code does each step of them:
 * the heat, the filter, the amounts and the room for the result are what they are under a Mixer, and what is left over stays in the Basin. A Mixer above does the same recipes.
 */
public final class Alloying {
    private static RecipeManager of;
    private static List<RecipeHolder<?>> known;
    private static int size;

    private Alloying() {}

    /** Two or more fluids, all molten metal, and what comes out is molten metal too. */
    private static boolean alloys(RecipeHolder<?> h) {
        return h.value() instanceof BasinRecipe r && r.getFluidIngredients().size() >= 2 && r.getRollableResults().isEmpty() && !r.getFluidResults().isEmpty()
            && r.getFluidResults().stream().allMatch(f -> f.is(Firebox.MOLTEN))
            && r.getFluidIngredients().stream().allMatch(i -> i.getFluids().length > 0 && java.util.Arrays.stream(i.getFluids()).allMatch(f -> f.is(Firebox.MOLTEN)));
    }

    /** Those with the most ingredients first: with Cinder Flour in it, copper and zinc are bronze and not brass. Then by name, so that it is the same every time. */
    public static List<RecipeHolder<?>> recipes(ServerLevel level) {
        RecipeManager m = level.getRecipeManager();
        int n = m.getRecipes().size();
        if (known == null || m != of || n != size) {
            var all = new ArrayList<RecipeHolder<?>>();
            for (RecipeHolder<?> h : m.getRecipes()) if (h.value().getType() == AllRecipeTypes.MIXING.getType() && alloys(h)) all.add(h);
            all.sort(Comparator.<RecipeHolder<?>>comparingInt(h -> -((BasinRecipe) h.value()).getIngredients().size()).thenComparing(RecipeHolder::id));
            of = m;
            size = n;
            known = all;
        }
        return known;
    }

    /** After a reload, also one that changes recipes without changing their number. */
    static void forget() { known = null; of = null; }

    /** One step, twice a second. */
    public static void step(BasinBlockEntity basin) {
        if (!(basin.getLevel() instanceof ServerLevel level) || basin.inputTank == null || !basin.canContinueProcessing()) return;
        int metals = 0;
        var tanks = basin.inputTank.getCapability();
        for (int i = 0; i < tanks.getTanks(); i++) if (tanks.getFluidInTank(i).is(Firebox.MOLTEN)) metals++;
        if (metals == 0) return;
        for (RecipeHolder<?> h : recipes(level)) {
            if (!BasinRecipe.match(basin, h.value()) || !BasinRecipe.apply(basin, h.value())) continue;
            var p = basin.getBlockPos();
            basin.notifyChangeOfContents();
            basin.notifyUpdate();
            level.sendParticles(ParticleTypes.LAVA, p.getX() + 0.5, p.getY() + 0.9, p.getZ() + 0.5, 1, 0.15, 0, 0.15, 0);
            level.playSound(null, p, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.4F, 0.8F + level.random.nextFloat() * 0.3F);
            return;
        }
    }
}
