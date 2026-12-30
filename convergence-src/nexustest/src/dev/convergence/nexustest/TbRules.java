package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/** Throwback's things after our changes: what is merged, what makes what, the life crystal, trades. */
final class TbRules {
    private static final String TB = "throwback:";
    private static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }

    static void main() {
        TagKey<Item> hidden = TagKey.create(Registries.ITEM, TbWorld.id("c:hidden_from_recipe_viewers"));
        check("ruby, mahogany, bandage are out of the item list", server(p -> List.of("ruby", "ruby_ore", "ruby_tool_sword", "mahogany_planks", "bandage", "reptile_meat", "debug_acc").stream().allMatch(i -> item(TB + i, 1).is(hidden))));

        // recipes
        Set<String> made = new TreeSet<>(), wrong = new TreeSet<>(), types = new TreeSet<>();
        int count = server(p -> { int n = 0; for (var r : p.serverLevel().getRecipeManager().getRecipes()) {
            ItemStack out = ItemStack.EMPTY; try { out = r.value().getResultItem(p.registryAccess()); } catch (RuntimeException x) { }
            boolean theirs = r.id().getNamespace().equals("throwback") || out != null && !out.isEmpty() && id(out).startsWith(TB);
            if (!theirs) continue; n++;
            if (out != null && !out.isEmpty()) { made.add(id(out)); if (out.is(hidden)) wrong.add(r.id() + " makes " + id(out)); }
            types.add(String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(r.value().getType())));
            for (var i : r.value().getIngredients()) { var s = i.getItems(); if (s.length > 0 && java.util.Arrays.stream(s).allMatch(x -> x.is(hidden))) wrong.add(r.id() + " needs " + id(s[0])); if (s.length == 0 && !i.isEmpty()) wrong.add(r.id() + " has a slot nothing fits"); }
        } return n; });
        log(count + " recipes for Throwback's things, of the kinds " + types);
        check("no recipe makes or needs a merged thing: " + wrong, wrong.isEmpty());
        for (String i : List.of("blood_gold_bar", "blood_gold_armor_chestplate", "blood_gold_mask_helmet", "fossil_bar", "organic_mass", "musket_balls", "ap_rounds", "diamond_bullets", "frostbite_arrow_item", "cooked_bug_meat", "sturdy_fossil", "forbidden_idol", "tribal_armor_chestplate"))
            check("there is a way to make " + i, made.contains(TB + i));
        check("the tribal chestplate takes Nature's Spirit's mahogany", server(p -> p.serverLevel().getRecipeManager().byKey(TbWorld.id("throwback:tribal_plate")).map(r -> r.value().getIngredients().stream().anyMatch(i -> i.test(item("natures_spirit:mahogany_planks", 1)))).orElse(false)));

        // code of Throwback still drops them; on the ground they become the pack's own
        for (String[] m : new String[][]{{"ruby", "betternether:nether_ruby"}, {"bandage", "legendarysurvivaloverhaul:bandage"}, {"mahogany_log", "natures_spirit:mahogany_log"}, {"reptile_meat", "flavorbuffs:raw_reptile_meat"}}) {
            String got = server(p -> { ItemEntity e = new ItemEntity(p.serverLevel(), p.getX() + 30, p.getY() + 1, p.getZ(), item(TB + m[0], 3)); p.serverLevel().addFreshEntity(e); String s = id(e.getItem()) + " x" + e.getItem().getCount(); e.discard(); return s; });
            check("a dropped " + m[0] + " becomes " + got, got.equals(m[1] + " x3") || !TbWorld.loaded(m[1].split(":")[0]));
        }

        // life crystal
        check("the life crystal has the heart container's look: ", client(() -> {
            var a = mc.getItemRenderer().getModel(item(TB + "life_crystal_item", 1), null, null, 0).getParticleIcon().contents().name(); var b = mc.getItemRenderer().getModel(item("legendarysurvivaloverhaul:heart_container", 1), null, null, 0).getParticleIcon().contents().name();
            log("life crystal shows " + a + ", heart container " + b); return a.equals(b);
        }));
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.setItemInHand(InteractionHand.MAIN_HAND, item(TB + "life_crystal_item", 14)); });
        double before = server(p -> (double) p.getMaxHealth());
        List<String> steps = new ArrayList<>();
        for (int i = 0; i < 14; i++) steps.add(server(p -> { ItemStack s = p.getMainHandItem(); s.finishUsingItem(p.level(), p); return p.getMaxHealth() + "/" + p.getMainHandItem().getCount(); }));
        sleep(1500);
        double base = server(p -> p.getAttribute(Attributes.MAX_HEALTH).getBaseValue()), max = server(p -> (double) p.getMaxHealth());
        log("14 life crystals, max health before " + before + ", after each / crystals left: " + steps + "; at the end " + max + ", base " + base);
        check("10 hearts at most, the base value stays: " + max, max == before + 20 && base == 20);
        check("the other four crystals are not wasted", server(p -> p.getMainHandItem().getCount()) == 4);
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item("legendarysurvivaloverhaul:heart_container", 2)); p.getMainHandItem().use(p.level(), p, InteractionHand.MAIN_HAND); });
        check("a heart container gives nothing on top", server(p -> !p.isUsingItem() && p.getMainHandItem().getCount() == 2));

        // trades
        List<String> sold = new ArrayList<>();
        srv(p -> { VillagerTrades.TRADES.forEach((job, levels) -> levels.forEach((lv, l) -> { for (var t : l) look(sold, job + " level " + lv, t); })); VillagerTrades.WANDERING_TRADER_TRADES.forEach((lv, l) -> { for (var t : l) look(sold, "wandering trader", t); }); });
        log("Throwback's trades: " + sold);
        check("nobody sells a heart", sold.stream().noneMatch(s -> s.contains("life_crystal")) && !sold.isEmpty());
        // bats
        String wrong2 = server(p -> { StringBuilder b = new StringBuilder(); for (String c : List.of("ice_cavern", "underground_desert", "underground_jungle")) { var m = p.registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(net.minecraft.resources.ResourceKey.create(Registries.BIOME, TbWorld.id(TB + c))).getMobSettings();
            for (var k : net.minecraft.world.entity.MobCategory.values()) for (var s : m.getMobs(k).unwrap()) if (s.type.getCategory() != k) b.append(c).append(' ').append(s.type).append(" as ").append(k).append("; "); if (m.getMobs(net.minecraft.world.entity.MobCategory.AMBIENT).isEmpty()) b.append(c).append(" lost its bats; "); } return b.toString(); });
        check("no mob of the cave biomes is listed under the wrong kind " + wrong2, wrong2.isEmpty());

        // the two blocks whose models name a missing parent, on every side of a stone
        srv(p -> { var l = p.serverLevel(); var at = p.blockPosition().north(5).above(1); l.setBlockAndUpdate(at, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            var ice = BuiltInRegistries.BLOCK.get(TbWorld.id(TB + "ice_shard")).defaultBlockState(); var heart = BuiltInRegistries.BLOCK.get(TbWorld.id(TB + "life_crystal")).defaultBlockState();
            for (var d : net.minecraft.core.Direction.values()) l.setBlock(at.relative(d), ice.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, d), 18);
            l.setBlock(at.east(3).below(), heart, 18); l.setBlock(at.west(3).below(), ice, 18); p.setGameMode(GameType.CREATIVE); l.setDayTime(6000); p.teleportTo(l, at.getX() + .5, at.getY() - .5, at.getZ() + 4.5, 180, 8);
            p.setItemInHand(InteractionHand.MAIN_HAND, item(TB + "ice_shard", 1)); p.setItemInHand(InteractionHand.OFF_HAND, item(TB + "life_crystal_item", 1)); });
        sleep(4000); shot("tb_rules_models");
    }

    private static void look(List<String> sold, String who, VillagerTrades.ItemListing t) {
        if (!(t instanceof net.neoforged.neoforge.common.BasicItemListing)) return;
        var o = t.getOffer(null, net.minecraft.util.RandomSource.create(1));
        if (o != null && id(o.getResult()).startsWith(TB)) sold.add(who + ": " + id(o.getResult()) + " for " + o.getCostA().getCount());
    }
}
