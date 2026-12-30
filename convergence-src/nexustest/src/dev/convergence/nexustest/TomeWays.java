package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.hollingsworth.arsnouveau.common.block.tile.ArcanePedestalTile;
import com.hollingsworth.arsnouveau.common.block.tile.EnchantingApparatusTile;
import com.hollingsworth.arsnouveau.common.block.tile.SourceJarTile;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionInput;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** What the two tomes can be translated into: every way made at its own altar where that is possible in a flat world, and what comes out of it used. */
final class TomeWays {
    private static final String E = "irons_spellbooks:arcane_essence", S = "throwback:soul_tome", W = "throwback:tidal_tome";
    private static BlockPos o;

    static void main() throws Exception {
        o = server(p -> { p.setInvulnerable(true); p.server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true); p.serverLevel().setDayTime(6000); return p.blockPosition(); });
        apparatus("soul_to_fire_breath", S, List.of(E, "irons_spellbooks:rare_ink", E, "irons_spellbooks:fire_rune", E, E), "irons_spellbooks:scroll");
        apparatus("tidal_to_ray_of_frost", W, List.of(E, "irons_spellbooks:uncommon_ink", E, "irons_spellbooks:ice_rune", E), "irons_spellbooks:scroll");
        apparatus("soul_to_flare", S, List.of(E, "ars_nouveau:fire_essence", E, E, "ars_nouveau:fire_essence", E), "ars_nouveau:glyph_flare");
        apparatus("tidal_to_cold_snap", W, List.of(E, "ars_nouveau:water_essence", E, "minecraft:prismarine_crystals", E), "ars_nouveau:glyph_cold_snap");
        infusion("soul_to_focus", S, List.of(E, "thaumaturge:focus_1", E, "thaumaturge:crystal_ignis", E, E), 5);
        infusion("tidal_to_focus", W, List.of(E, "thaumaturge:focus_1", E, "thaumaturge:crystal_aqua", E), 8);
        viewers();
    }

    private static List<String> tip(ItemStack s) { return client(() -> s.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.NORMAL).stream().map(c -> c.getString()).toList()); }
    private static void set(net.minecraft.server.level.ServerPlayer p, BlockPos at, String id) { p.serverLevel().setBlock(at, block(id).defaultBlockState(), 3); }
    private static Block block(String id) { return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElseThrow(); }

    private static void apparatus(String name, String tome, List<String> parts, String out) {
        BlockPos a = o.offset(0, 1, 6);
        int[][] ring = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {2, 2}, {-2, -2}, {2, -2}, {-2, 2}};
        srv(p -> {
            set(p, a, "minecraft:air"); set(p, a.below(), "ars_nouveau:arcane_core"); set(p, a, "ars_nouveau:enchanting_apparatus"); set(p, a.offset(4, -1, 0), "ars_nouveau:source_jar");
            ((SourceJarTile) p.level().getBlockEntity(a.offset(4, -1, 0))).setSource(10000);
            for (int i = 0; i < ring.length; i++) { BlockPos q = a.offset(ring[i][0], -1, ring[i][1]); set(p, q, "ars_nouveau:arcane_pedestal"); ((ArcanePedestalTile) p.level().getBlockEntity(q)).setItem(0, i < parts.size() ? item(parts.get(i), 1) : ItemStack.EMPTY); }
        });
        sleep(400);
        boolean began = server(p -> { var t = (EnchantingApparatusTile) p.level().getBlockEntity(a); t.setItem(0, item(tome, 1)); return t.isCrafting; });
        check(name + ": the apparatus takes the tome", began);
        until(() -> server(p -> { var s = ((EnchantingApparatusTile) p.level().getBlockEntity(a)).getItem(0); return !s.isEmpty() && !s.is(item(tome, 1).getItem()); }), 20000);
        ItemStack got = server(p -> ((EnchantingApparatusTile) p.level().getBlockEntity(a)).getItem(0).copy());
        int left = server(p -> { int n = 0; for (int[] r : ring) if (!((ArcanePedestalTile) p.level().getBlockEntity(a.offset(r[0], -1, r[1]))).getItem(0).isEmpty()) n++; return n; });
        int source = server(p -> ((SourceJarTile) p.level().getBlockEntity(a.offset(4, -1, 0))).getSource());
        check(name + ": out comes " + BuiltInRegistries.ITEM.getKey(got.getItem()) + ", pedestals left full " + left + ", source left " + source, BuiltInRegistries.ITEM.getKey(got.getItem()).toString().equals(out) && left == 0 && source < 10000);
        if (got.isEmpty()) return;
        log(name + " tooltip " + String.join(" | ", tip(got)));
        check(name + ": says where it is from", tip(got).stream().anyMatch(l -> l.startsWith("Translated from a")));
        if (out.endsWith("scroll")) {
            var sp = client(() -> { var d = ISpellContainer.get(got).getSpellAtIndex(0); return d.getSpell().getSpellId() + " " + d.getLevel() + " " + d.getSpell().getRarity(d.getLevel()); });
            check(name + ": " + sp, sp.equals(name.startsWith("soul") ? "irons_spellbooks:fire_breath 6 RARE" : "irons_spellbooks:ray_of_frost 2 UNCOMMON"));
        } else {
            srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, got.copy()); p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND); });
            sleep(300); check(name + ": the glyph is learned and used up", server(p -> p.getMainHandItem().isEmpty()));
        }
    }

    private static void infusion(String name, String tome, List<String> parts, double z) {
        var in = new InfusionInput(item(tome, 1), parts.stream().map(i -> item(i, 1)).toList());
        ItemStack got = server(p -> {
            var r = p.level().getRecipeManager().byKey(ResourceLocation.parse("convergence:infusion/tome_" + name));
            if (r.isEmpty()) return ItemStack.EMPTY;
            var f = (InfusionRecipe) r.get().value();
            return f.matches(in, p.level()) ? f.assemble(in, p.registryAccess()) : ItemStack.EMPTY;
        });
        check(name + ": the infusion makes " + client(() -> got.getHoverName().getString()), !got.isEmpty());
        if (got.isEmpty()) return;
        log(name + " tooltip " + String.join(" | ", tip(got)));
        var gate = ResourceLocation.parse("convergence:tomes");
        boolean before = server(p -> com.leclowndu93150.thaumaturge.api.recipe.ResearchGate.passes(p, new com.leclowndu93150.thaumaturge.api.recipe.ResearchGate(gate, java.util.Optional.empty(), false)));
        // a player who knows everything the entry asks for
        String sum = server(p -> { for (String r : List.of("focus_beam", "focus_elemental", "focus_burst", "base_auromancy")) ResearchManager.complete(p, ResourceLocation.fromNamespaceAndPath("thaumaturge", r)); ResearchManager.complete(p, gate);
            var s = Spells.analyze(Spells.spellOf(got), Spells.tierOf(got).orElseThrow(), p.registryAccess(), p); return s.valid() + " complexity " + s.complexity() + " of " + s.budget() + ", vis " + s.vis() + ", every " + s.pulseInterval() + " ticks" + s.problems(); });
        check(name + ": a spell this focus can hold: " + sum, sum.startsWith("true"));
        if (name.startsWith("soul")) check(name + ": closed before the research, open after it", !before);
        check(name + ": open after the research", server(p -> com.leclowndu93150.thaumaturge.api.recipe.ResearchGate.passes(p, new com.leclowndu93150.thaumaturge.api.recipe.ResearchGate(gate, java.util.Optional.empty(), false))));
        Map<Integer, Float> hurt = new ConcurrentHashMap<>();
        java.util.function.Consumer<LivingDamageEvent.Post> ear = e -> hurt.merge(e.getEntity().getId(), e.getNewDamage(), Float::sum);
        NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Post.class, ear);
        BlockPos away = o.offset(-20, 0, 0);
        int m = server(p -> { p.teleportTo(p.serverLevel(), away.getX() + .5, away.getY(), away.getZ() + .5, 0, 8); var h = EntityType.HUSK.create(p.serverLevel()); h.setNoAi(true); h.setPersistenceRequired(); h.moveTo(away.getX() + .5, away.getY(), away.getZ() + .5 + z, 180, 0); p.serverLevel().addFreshEntity(h); return h.getId(); });
        sleep(800); srv(p -> Spells.cast(p, Spells.spellOf(got), 1)); sleep(1500);
        check(name + ": cast on a husk " + z + " blocks away it does " + hurt.get(m), hurt.getOrDefault(m, 0f) > 0);
        srv(p -> p.level().getEntity(m).discard()); NeoForge.EVENT_BUS.unregister(ear);
    }

    private static void viewers() throws Exception {
        boolean emi = until(() -> dev.emi.emi.api.EmiApi.getRecipeManager() != null && !dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().isEmpty(), 60000);
        check("EMI is ready", emi);
        for (String tome : List.of(S, W)) {
            var uses = client(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipesByInput(dev.emi.emi.api.stack.EmiStack.of(item(tome, 1))).stream().map(r -> r.getCategory().getId() + " > " + r.getOutputs().stream().map(x -> x.getItemStack().getHoverName().getString()).toList()).toList());
            log("EMI, uses of " + tome + ": " + uses);
            check("EMI shows three translations of " + tome, uses.stream().filter(u -> u.startsWith("ars_nouveau:enchanting_apparatus")).count() == 2 && uses.stream().filter(u -> u.contains("infusion")).count() == 1);
            run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); sleep(700);
            run(() -> dev.emi.emi.api.EmiApi.displayUses(dev.emi.emi.api.stack.EmiStack.of(item(tome, 1)))); sleep(1500);
            String n = "tome_emi_" + tome.substring(10);
            run(() -> Screenshot.grab(mc.gameDirectory, n + ".png", mc.getMainRenderTarget(), c -> {}));
            sleep(300); close();
        }
        for (String id : List.of("apparatus/tome_soul_to_fire_breath", "apparatus/tome_tidal_to_cold_snap", "infusion/tome_soul_to_focus", "infusion/tome_tidal_to_focus")) {
            run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); sleep(500);
            boolean there = client(() -> { var r = dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().stream().filter(x -> x.getId() != null && x.getId().toString().contains(id)).findFirst(); r.ifPresent(dev.emi.emi.api.EmiApi::displayRecipe); return r.isPresent(); });
            check("EMI opens " + id, there); sleep(1500);
            run(() -> Screenshot.grab(mc.gameDirectory, "tome_page_" + id.substring(id.indexOf('_') + 1) + ".png", mc.getMainRenderTarget(), c -> {})); sleep(300); close();
        }
        if (net.neoforged.fml.ModList.get().isLoaded("jei")) Jei.main();
    }

    /** JEI's own list, where the pack has it running. */
    static final class Jei {
        static void main() {
            var rt = client(() -> { try { return (mezz.jei.api.runtime.IJeiRuntime) Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null); } catch (Throwable x) { log("JEI: " + x); return null; } });
            if (rt == null) { log("JEI has no runtime here"); return; }
            for (String tome : List.of(S, W)) {
                var got = client(() -> { var f = rt.getJeiHelpers().getFocusFactory().createFocus(mezz.jei.api.recipe.RecipeIngredientRole.INPUT, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, item(tome, 1)); List<String> l = new ArrayList<>();
                    rt.getRecipeManager().createRecipeCategoryLookup().limitFocus(List.of(f)).get().forEach(c -> l.add(c.getRecipeType().getUid() + " " + rt.getRecipeManager().createRecipeLookup(c.getRecipeType()).limitFocus(List.of(f)).get().count())); return l; });
                log("JEI, all of Ars Nouveau: " + client(() -> rt.getRecipeManager().createRecipeCategoryLookup().includeHidden().get().filter(c -> c.getRecipeType().getUid().getNamespace().equals("ars_nouveau")).map(c -> c.getRecipeType().getUid().getPath() + " " + rt.getRecipeManager().createRecipeLookup(c.getRecipeType()).includeHidden().get().count()).toList()));
                log("JEI, uses of " + tome + ": " + got);
                check("JEI shows the infusion of " + tome, got.stream().anyMatch(g -> g.contains("infusion")));
            }
        }
    }
}
