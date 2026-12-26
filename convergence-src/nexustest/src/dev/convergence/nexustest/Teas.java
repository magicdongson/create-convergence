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

    /** Tenths of damage ever taken, golden hearts included. */
    private static int hurt() {
        return server(p -> p.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DAMAGE_TAKEN)) + p.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DAMAGE_ABSORBED)));
    }

    /** Every Essence: all its recipes, and what bread infused with it gives. Reads the recipes and infusions of the mod itself. */
    private static void essences() {
        var all = server(p -> p.level().getRecipeManager().getRecipes().stream().filter(r -> r.id().toString().startsWith("flavorbuffs:essence/")).toList());
        check("essence recipes: " + all.size(), all.size() == Integer.getInteger("nexustest.essences", all.size()) && !all.isEmpty());
        var infusions = new com.google.gson.JsonObject();
        try (var in = Class.forName("dev.convergence.flavorbuffs.FlavorBuffs").getResourceAsStream("/flavorbuffs_infusions.json")) {
            infusions = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject();
        } catch (Exception x) { check("infusions: " + x, false); }
        var gives = new java.util.HashMap<String, List<String>>();
        for (var e : infusions.entrySet()) {
            var o = e.getValue().getAsJsonObject();
            gives.put(o.getAsJsonArray("reagents").get(0).getAsString().replace("reagents/", ""), o.getAsJsonArray("gives").asList().stream().map(x -> x.getAsString()).toList());
        }
        for (var r : all) {
            var made = server(p -> r.value().getResultItem(p.registryAccess()).copy());
            String id = BuiltInRegistries.ITEM.getKey(made.getItem()).toString();
            for (ItemStack base : r.value().getIngredients().get(0).getItems()) {
                var out = craft(base.copyWithCount(1), new ItemStack(Items.DRAGON_BREATH), new ItemStack(Items.NETHERITE_SCRAP));
                check(id + " from " + base.getHoverName().getString() + " x" + out.getCount(), out.is(made.getItem()) && out.getCount() == 6);
            }
            var food = craft(new ItemStack(Items.BREAD), made.copyWithCount(1));
            srv(p -> { p.invulnerableTime = 0; p.setHealth(id.contains("healing") ? 2 : p.getMaxHealth()); });
            float before = server(p -> p.getHealth());
            int hurtBefore = hurt();
            var got = eat(food);
            float after = server(p -> p.getHealth());
            int hurt = hurt() - hurtBefore;  // golden hearts from the bread take some of it
            boolean ok = true;
            for (String g : gives.getOrDefault(id, List.of("none"))) {
                String[] w = g.split(":");
                boolean named = !w[1].matches("\\d+");
                String effect = named ? w[0] + ":" + w[1] : "minecraft:" + w[0], rest = String.join(":", java.util.Arrays.copyOfRange(w, named ? 2 : 1, w.length));
                var type = BuiltInRegistries.MOB_EFFECT.get(ResourceLocation.parse(effect));
                if (type == null) ok = false;
                else if (type.isInstantenous()) ok &= id.contains("healing") ? after - before >= 16 : id.contains("harming") ? hurt >= 100 && after > 0 : got.stream().noneMatch(x -> x.startsWith(effect));
                else ok &= got.contains(effect + ":" + rest + (rest.contains(":") ? "" : ":0"));
            }
            check(food.getHoverName().getString() + " gives " + got + (before == after ? "" : " health " + before + " to " + after) + (hurt > 0 ? " hurt " + hurt / 10.0 : ""), ok);
        }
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
        essences();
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
        check("a food with speed of its own keeps the essence's too: " + both, both.contains("hidden_effect") && both.contains("9600"));
        check("a plain potion makes no essence", craft(potion("minecraft:strength"), new ItemStack(Items.DRAGON_BREATH), new ItemStack(Items.NETHERITE_SCRAP)).isEmpty());
        check("a plain potion of a leveled kind makes no essence", craft(potion("minecraft:slowness"), new ItemStack(Items.DRAGON_BREATH), new ItemStack(Items.NETHERITE_SCRAP)).isEmpty());
        try {
            Script.tips("tips teas wildorchard:sun_fern_tea wildorchard:ice_fern_tea wildorchard:golden_sun_tea wildorchard:golden_ice_tea wildorchard:twin_fern_tea wildorchard:iraqi_chai".split(" "));
            Script.tips("tips essences flavorbuffs:strength_essence flavorbuffs:swiftness_essence flavorbuffs:regeneration_essence flavorbuffs:fire_resistance_essence flavorbuffs:night_vision_essence minecraft:bread[flavorbuffs:infusion=\"mighty\"] minecraft:bread[flavorbuffs:infusion=\"nocturnal\"]".split(" "));
            for (String l : List.of("open", "recipes flavorbuffs:strength_essence", "wait 800", "shot emi_essence", "close", "open", "recipes wildorchard:twin_fern_tea", "wait 800", "shot emi_tea", "close")) Script.line(l);
        } catch (Exception x) { check("pictures: " + x, false); }
    }
}
