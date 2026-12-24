package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/** Fern teas, no more fern potions, and the essences: brewing, crafting, eating. */
final class Teas {
    static final String LSO = "legendarysurvivaloverhaul:";
    static ItemStack potion(String id) { return PotionContents.createItemStack(Items.POTION, BuiltInRegistries.POTION.getHolder(ResourceLocation.parse(id)).orElseThrow()); }
    static ItemStack craft(ItemStack... in) {
        var grid = CraftingInput.of(3, 1, java.util.stream.Stream.concat(java.util.Arrays.stream(in), java.util.stream.Stream.generate(() -> ItemStack.EMPTY)).limit(3).toList());
        return server(p -> p.level().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, p.level()).map(r -> r.value().assemble(grid, p.registryAccess())).orElse(ItemStack.EMPTY));
    }
    /** What eating it gives: id:seconds:level from 0. */
    static List<String> eat(ItemStack s) {
        srv(p -> { p.removeAllEffects(); p.getInventory().clearContent(); p.getFoodData().setFoodLevel(10); p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, s.copy()); });
        return server(p -> {
            var hand = p.getMainHandItem();
            var before = hand.copy();
            var after = hand.finishUsingItem(p.level(), p);
            net.neoforged.neoforge.event.EventHooks.onItemUseFinish(p, before, 0, after);
            var all = p.getActiveEffects().stream().map((MobEffectInstance e) -> e.getEffect().getRegisteredName() + ":" + Math.round(e.getDuration() / 20.0) + ":" + e.getAmplifier()).sorted().toList();
            p.removeAllEffects();
            return all;
        });
    }

    static void main() {
        create();
        close();
        for (String leaf : List.of("sun_fern_leaf", "ice_fern_leaf", "sun_fern_gold_leaf", "ice_fern_gold_leaf"))
            check(leaf + " does not brew", !server(p -> p.level().potionBrewing().hasMix(potion("minecraft:awkward"), item(LSO + leaf, 1))));
        check("other potions still brew", server(p -> p.level().potionBrewing().hasMix(potion("minecraft:awkward"), new ItemStack(Items.BLAZE_POWDER))));
        String[][] teas = {{"sun_fern_tea", "heat_resistance:180:1"}, {"ice_fern_tea", "cold_resistance:180:1"}, {"golden_sun_tea", "heat_immunity:240:0"}, {"golden_ice_tea", "cold_immunity:240:0"}, {"twin_fern_tea", "temperature_immunity:180:0"}};
        for (String[] t : teas) {
            var got = eat(item("wildorchard:" + t[0], 1));
            check(t[0] + " gives " + got, got.equals(List.of(LSO + t[1])));
            for (String way : List.of("stockpot/", "create/"))
                check("recipe " + way + t[0], server(p -> p.level().getRecipeManager().byKey(ResourceLocation.parse("wildorchard:" + way + t[0])).isPresent()));
        }
        var chai = eat(item("wildorchard:iraqi_chai", 1));
        check("iraqi_chai gives " + chai, chai.equals(List.of("farmersdelight:comfort:120:0", "minecraft:haste:60:0")));
        for (String way : List.of("stockpot/", "create/"))
            check("recipe " + way + "iraqi_chai", server(p -> p.level().getRecipeManager().byKey(ResourceLocation.parse("wildorchard:" + way + "iraqi_chai")).isPresent()));
        var plain = eat(new ItemStack(Items.BREAD));
        log("plain bread " + plain);
        String[][] essences = {{"strength", "strong_strength", "strength:240:1"}, {"strength", "long_strength", ""}, {"swiftness", "strong_swiftness", "speed:240:1"}, {"regeneration", "strong_regeneration", "regeneration:60:1"},
            {"fire_resistance", "long_fire_resistance", "fire_resistance:480:0"}, {"night_vision", "long_night_vision", "night_vision:480:0"}};
        for (String[] e : essences) {
            var out = craft(potion("minecraft:" + e[1]), new ItemStack(Items.DRAGON_BREATH), new ItemStack(Items.NETHERITE_SCRAP));
            check(e[1] + " makes " + out, out.is(item("flavorbuffs:" + e[0] + "_essence", 1).getItem()) && out.getCount() == 2);
            if (e[2].isEmpty()) continue;
            var food = craft(new ItemStack(Items.BREAD), out.copyWithCount(1));
            var got = eat(food);
            check(food.getHoverName().getString() + " gives " + got, got.contains("minecraft:" + e[2]) && got.size() == 2);
        }
        var cookie = craft(item("farmersdelight:honey_cookie", 1), item("flavorbuffs:swiftness_essence", 1));
        var both = server(p -> {
            p.removeAllEffects();
            var hand = cookie.copy();
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, hand);
            var was = hand.copy();
            net.neoforged.neoforge.event.EventHooks.onItemUseFinish(p, was, 0, hand.finishUsingItem(p.level(), p));
            var e = p.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED);
            String r = e == null ? "none" : e.save().toString();
            p.removeAllEffects();
            return r;
        });
        check("a food with speed of its own keeps the essence's too: " + both, both.contains("hidden_effect") && both.contains("4800"));
        check("a plain potion makes no essence", craft(potion("minecraft:strength"), new ItemStack(Items.DRAGON_BREATH), new ItemStack(Items.NETHERITE_SCRAP)).isEmpty());
        check("a plain long potion of another kind makes no essence", craft(potion("minecraft:long_slowness"), new ItemStack(Items.DRAGON_BREATH), new ItemStack(Items.NETHERITE_SCRAP)).isEmpty());
        try {
            Script.tips("tips teas wildorchard:sun_fern_tea wildorchard:ice_fern_tea wildorchard:golden_sun_tea wildorchard:golden_ice_tea wildorchard:twin_fern_tea wildorchard:iraqi_chai".split(" "));
            Script.tips("tips essences flavorbuffs:strength_essence flavorbuffs:swiftness_essence flavorbuffs:regeneration_essence flavorbuffs:fire_resistance_essence flavorbuffs:night_vision_essence minecraft:bread[flavorbuffs:infusion=\"mighty\"] minecraft:bread[flavorbuffs:infusion=\"nocturnal\"]".split(" "));
            for (String l : List.of("open", "recipes flavorbuffs:strength_essence", "wait 800", "shot emi_essence", "close", "open", "recipes wildorchard:twin_fern_tea", "wait 800", "shot emi_tea", "close")) Script.line(l);
        } catch (Exception x) { check("pictures: " + x, false); }
    }
}
