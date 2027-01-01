// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;

/** How something is eaten. Told by rules from the item itself, so that a new food needs no entry anywhere. */
public enum Kind {
    BITE, NIBBLE, SKEWER, SPOON, FORK, CHOPSTICKS, SIP, GULP;

    private static final Set<String>
        STICK = Set.of("skewer", "skewers", "kebab", "kebabs", "kabob", "kabobs", "stick", "popsicle", "lollipop", "chuan", "corndog", "tanghulu", "yakitori", "dango"),
        STICKS = Set.of("noodle", "noodles", "ramen", "udon", "rice", "dumpling", "dumplings", "sushi", "sashimi", "tofu", "wonton", "donburi", "jiaozi", "mochi", "bibimbap", "fried"),
        SOUP = Set.of("soup", "stew", "broth", "porridge", "congee", "chowder", "curry", "pudding", "yogurt", "custard", "chili", "jam", "honey", "hotpot", "goulash", "borscht", "gelato", "sorbet", "sundae", "cereal"),
        PLATE = Set.of("plate", "platter", "pasta", "spaghetti", "salad", "steak", "roast", "casserole", "lasagna", "omelette", "omelet", "ratatouille", "risotto", "feast", "pancakes", "pancake", "waffle", "cake", "pie", "cheesecake", "tart", "fillet"),
        CUP = Set.of("tea", "coffee", "cup", "mug", "cocoa", "latte", "espresso", "cappuccino", "mocha", "chocolate", "matcha"),
        SMALL = Set.of("berry", "berries", "seed", "seeds", "nut", "nuts", "candy", "cherry", "cherries", "grape", "grapes", "olive", "olives", "pill", "bean", "beans", "gummy", "raisin", "raisins", "popcorn", "caramel", "truffle");

    /** Food, or anything else that is eaten or drunk. */
    public static boolean edible(ItemStack s) {
        if (s.isEmpty()) return false;
        UseAnim a = s.getUseAnimation();
        return a == UseAnim.EAT || a == UseAnim.DRINK || s.has(DataComponents.FOOD) && a == UseAnim.NONE;
    }

    /** What is left in the hand afterwards, such as a bowl. */
    static Item left(ItemStack s) {
        var f = s.get(DataComponents.FOOD);
        if (f != null && f.usingConvertsTo().isPresent()) return f.usingConvertsTo().get().getItem();
        return s.hasCraftingRemainingItem() ? s.getCraftingRemainingItem().getItem() : Items.AIR;
    }
    private static boolean any(String[] words, Set<String> of) { for (String w : words) if (of.contains(w)) return true; return false; }

    /** Comes on a plate, by its name. */
    static boolean plate(ItemStack s) { String[] w = words(s); return any(w, PLATE) && !any(w, SOUP); }
    static boolean stick(ItemStack s) { return s.getUseAnimation() != UseAnim.DRINK && (any(words(s), STICK) || left(s) == Items.STICK); }
    static String[] words(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().split("[_/.]"); }

    public static Kind of(ItemStack s) {
        String[] w = words(s);
        Item left = left(s);
        String box = left == Items.AIR ? "" : BuiltInRegistries.ITEM.getKey(left).getPath();
        boolean bowl = box.contains("bowl"), glass = box.contains("bottle") || box.contains("glass") || box.contains("jar") || box.contains("bucket");
        if (s.getUseAnimation() == UseAnim.DRINK) return bowl || any(w, CUP) || box.contains("cup") || box.contains("mug") ? SIP : GULP;
        if (stick(s)) return SKEWER;
        if (glass) return SPOON;
        Food look = Food.of(s);
        // a dish: comes in a bowl or on a plate, or has a model of its own
        if (bowl || box.contains("plate") || look.solid()) {
            if (any(w, SOUP)) return SPOON;
            if (any(w, STICKS)) return CHOPSTICKS;
            if (any(w, PLATE)) return FORK;
            if (bowl) return SPOON;
            if (!box.isEmpty()) return FORK;
        } else if (any(w, SOUP) && any(w, Set.of("bowl", "soup", "stew"))) return SPOON;
        boolean quick = s.getUseDuration(net.minecraft.client.Minecraft.getInstance().player) <= 16;
        // a berry is small, a berry cake is not
        if (SMALL.contains(w[w.length - 1]) && !any(w, Set.of("with")) || look.cells() > 0 && look.share() < (quick ? 0.3F : 0.2F)) return NIBBLE;
        return BITE;
    }

    /** The food in one hand and a tool in the other. */
    boolean dish() { return this == SPOON || this == FORK || this == CHOPSTICKS; }
}
