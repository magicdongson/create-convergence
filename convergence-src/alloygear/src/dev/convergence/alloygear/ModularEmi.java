package dev.convergence.alloygear;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;
import java.util.Set;

/** EMI: joining at an anvil and repairing in a press, and no page that promises another repair. */
@EmiEntrypoint
public final class ModularEmi implements EmiPlugin {
    private static final EmiRecipeCategory ASSEMBLY = new EmiRecipeCategory(AlloyGear.rl("tool_assembly"), EmiStack.of(Items.ANVIL));
    private static final EmiRecipeCategory REPAIR = new EmiRecipeCategory(AlloyGear.rl("press_repair"), EmiStack.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse("create:mechanical_press"))));
    private static final Set<String> OTHER_REPAIRS = Set.of("EmiAnvilRecipe", "EmiAnvilRepairItemRecipe", "EmiRepairItemRecipe", "EmiGrindstoneRecipe");

    private static final class Page extends BasicEmiRecipe {
        private final boolean note;
        Page(EmiRecipeCategory category, ResourceLocation id, EmiIngredient a, EmiIngredient b, EmiStack out, boolean note) {
            super(category, id, note ? 144 : 98, note ? 30 : 18);
            this.note = note;
            inputs.add(a);
            inputs.add(b);
            outputs.add(out);
        }
        @Override public void addWidgets(WidgetHolder w) {
            int x = (width - 98) / 2;
            w.addSlot(inputs.get(0), x, 0);
            w.addSlot(inputs.get(1), x + 22, 0);
            w.addTexture(EmiTexture.EMPTY_ARROW, x + 46, 1);
            w.addSlot(outputs.get(0), x + 78, 0).recipeContext(this);
            if (note) w.addText(Component.translatable("alloygear.emi.repair"), width / 2, 21, 0x808080, false).horizontalAlign(dev.emi.emi.api.widget.TextWidget.Alignment.CENTER);
        }
    }

    @Override public void register(EmiRegistry r) {
        r.addCategory(ASSEMBLY);
        for (var i : List.of(Items.ANVIL, Items.CHIPPED_ANVIL, Items.DAMAGED_ANVIL)) r.addWorkstation(ASSEMBLY, EmiStack.of(i));
        for (RecipeHolder<AssemblyRecipe> h : r.getRecipeManager().getAllRecipesFor(Modular.ASSEMBLY.get())) {
            AssemblyRecipe a = h.value();
            r.addRecipe(new Page(ASSEMBLY, h.id(), EmiIngredient.of(a.head()), EmiIngredient.of(a.handle()), EmiStack.of(a.result()), false));
        }
        Comparison byTool = Comparison.compareData(s -> {
            Modular.HeadData d = s.getItemStack().get(Modular.HEAD);
            return d == null ? null : d.tool();
        });
        r.setDefaultComparison(Modular.BROKEN.get(), byTool);
        r.setDefaultComparison(Modular.USED.get(), byTool);
        r.addCategory(REPAIR);
        for (String s : List.of("create:mechanical_press", "create:depot")) r.addWorkstation(REPAIR, EmiStack.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse(s))));
        for (Modular.Tool t : Modular.all()) {
            ItemStack broken = Modular.breakTool(new ItemStack(t.item()));
            int n = Modular.needed(Modular.subject(broken));
            ItemStack metal = broken.copy();
            Modular.lay(metal, n);
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(t.item());
            r.addRecipe(new Page(REPAIR, AlloyGear.rl("/press_repair/" + id.getNamespace() + "/" + id.getPath()), EmiStack.of(broken), EmiIngredient.of(t.metal(), n), EmiStack.of(Modular.pressed(metal)), true));
        }
        if (ModularConfig.get(ModularConfig.ONLY_PRESS)) r.removeRecipes(e -> OTHER_REPAIRS.contains(e.getClass().getSimpleName())
                && java.util.stream.Stream.concat(e.getInputs().stream(), e.getOutputs().stream()).flatMap(i -> i.getEmiStacks().stream()).anyMatch(s -> Modular.tool(s.getItemStack()) != null));
    }
}
