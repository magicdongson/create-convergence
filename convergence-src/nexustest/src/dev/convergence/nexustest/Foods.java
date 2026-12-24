package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Flavor Buffs in the full pack: tooltips, steps, eating past a full hunger bar, and absorption that ends. */
final class Foods {
    static String tip(String id) {
        return client(() -> String.join(" / ", item(id, 1).getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.NORMAL).stream().map(c -> c.getString()).toList()));
    }
    static boolean tipHas(String id, String word) { return item(id, 1).getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, TooltipFlag.NORMAL).stream().anyMatch(c -> c.getString().contains(word)); }
    static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> stuffed() { return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse("flavorbuffs:overeaten")).orElseThrow(); }
    /** Drumsticks over the limit, read from the time left at 5 s each. */
    static int bars() { return server(p -> p.hasEffect(stuffed()) ? (p.getEffect(stuffed()).getDuration() + 99) / 100 : 0); }
    static boolean flat(double walk) { return Math.abs(server(p -> p.getAttributeValue(Attributes.MOVEMENT_SPEED)) / walk - 0.9) < 0.02; }
    static boolean near(int is, int want) { return is <= want && is > want - 60; }

    static void fresh(int food, String hand) {
        srv(p -> { p.removeAllEffects(); p.setAbsorptionAmount(0); p.getFoodData().setFoodLevel(food); p.getInventory().clearContent();
            if (hand != null) p.getInventory().setItem(0, item(hand, 8)); p.getInventory().selected = 0; });
        run(() -> mc.player.getInventory().selected = 0);
        sleep(600);
    }
    static void hold(int ms) {
        run(() -> mc.options.keyUse.setDown(true));
        sleep(ms);
        run(() -> mc.options.keyUse.setDown(false));
        sleep(400);
    }
    static int left() { return server(p -> p.getInventory().getItem(0).getCount()); }

    /** Some dish of Kaleidoscope Cookery that can be put down. */
    static final String DISH = BuiltInRegistries.ITEM.stream().filter(i -> i instanceof net.minecraft.world.item.BlockItem b && b.getBlock().getClass().getSimpleName().equals("FoodBiteBlock") && i.components().has(net.minecraft.core.component.DataComponents.FOOD))
            .map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).filter(i -> i.startsWith("kaleidoscope_cookery:")).sorted().findFirst().orElse("none:none");

    static void main() {
        create();
        close();
        eat();
    }
    static void eat() {
        srv(p -> { p.setInvulnerable(true); p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "flavorbuffs list"); });
        for (String id : new String[]{"minecraft:golden_apple", "minecraft:enchanted_golden_apple", "minecraft:glow_berries", "minecraft:bread", "minecraft:beef", "minecraft:cooked_beef", "minecraft:cake",
                "farmersdelight:minced_beef", "farmersdelight:beef_patty", "farmersdelight:hamburger", "farmersdelight:beef_stew", "flavorbuffs:mammoth_pot_roast", "naturalist:cooked_venison"})
            log("tip " + tip(id));
        String gold = tip("minecraft:golden_apple"), glow = tip("minecraft:glow_berries");
        check("golden apple shows its effects", gold.contains("Absorption") && gold.contains("Regeneration II"));
        check("glow berries come from no creature", glow.contains("Night Vision") && !glow.contains("creature") && !glow.contains("beast"));

        // hungry: nothing changes. bread fills 5 points
        fresh(10, "minecraft:bread");
        run(() -> mc.player.setXRot(-60)); // look at the sky, so the use key eats
        hold(1900);
        check("hungry: bread is eaten", left() == 7 && server(p -> p.getFoodData().getFoodLevel()) >= 14);
        check("hungry: not overeaten", bars() == 0);
        check("bread gives absorption", server(p -> p.hasEffect(MobEffects.ABSORPTION) && p.getAbsorptionAmount() >= 4));
        long start = System.currentTimeMillis();
        int secs = server(p -> p.getEffect(MobEffects.ABSORPTION).getDuration() / 20);
        log("absorption lasts " + secs + " s");

        while (server(p -> p.hasEffect(MobEffects.ABSORPTION)) && System.currentTimeMillis() - start < secs * 1000L + 9000) sleep(500);
        sleep(400);
        log("hearts after " + (System.currentTimeMillis() - start) / 1000 + " s: " + server(p -> p.getAbsorptionAmount() + " of " + p.getMaxAbsorption()));
        check("the absorption hearts end with the effect", server(p -> p.getAbsorptionAmount() == 0 && !p.hasEffect(MobEffects.ABSORPTION)));

        // full: 5 points over the limit are 3 drumsticks
        fresh(20, "minecraft:bread");
        double walk = server(p -> p.getAttributeValue(Attributes.MOVEMENT_SPEED));
        hold(1900);
        check("full: bread is eaten", left() == 7);
        check("full: 3 over (" + bars() + ")", bars() == 3);
        double slow = server(p -> p.getAttributeValue(Attributes.MOVEMENT_SPEED));
        check("10% slower (" + slow / walk + ")", flat(walk));
        check("15 s nausea", server(p -> p.hasEffect(MobEffects.CONFUSION) && near(p.getEffect(MobEffects.CONFUSION).getDuration(), 300) && near(p.getEffect(stuffed()).getDuration(), 300)));
        check("the buff comes too", server(p -> p.hasEffect(MobEffects.ABSORPTION)));
        shot("overeaten");
        hold(1900);
        int sum = server(p -> p.getEffect(stuffed()).getDuration());
        check("eating on adds time (" + sum + " ticks)", sum > 450 && sum <= 600);
        check("but no more slowness", flat(walk));

        fresh(18, "minecraft:bread");
        hold(1900);
        check("2 missing: the food that fills the bar is fine (" + bars() + ")", bars() == 0 && server(p -> !p.hasEffect(MobEffects.CONFUSION)));
        hold(1900);
        check("but the next one is too much (" + bars() + ")", bars() == 3);

        // dishes eaten where they stand
        for (String dish : new String[]{"minecraft:cake", DISH}) {
            var b = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(dish)).orElse(null);
            if (b == null) { log("no block " + dish); continue; }
            fresh(20, null);
            srv(p -> p.serverLevel().setBlockAndUpdate(p.blockPosition().south(2), b.defaultBlockState()));
            BlockPos at = client(() -> mc.player.blockPosition().south(2));
            sleep(500);
            run(() -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(at.getCenter(), net.minecraft.core.Direction.UP, at, false)));
            sleep(500);
            log(dish + ": over " + bars() + ", effects " + server(p -> p.getActiveEffects().toString()));
            check(dish + " can be eaten when full", bars() > 0);
            if (dish.equals(DISH)) check("a placed dish gives its flavor: " + tip(dish), server(p -> p.getActiveEffects().stream().anyMatch(x -> tipHas(dish, x.getEffect().value().getDisplayName().getString()))));
            srv(p -> p.serverLevel().removeBlock(at, false));
        }
        fresh(20, null);
        check("only a click lets you eat when full", !server(p -> p.canEat(false)));
    }
}
