package dev.convergence.throwbackfit;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Things of Throwback that the pack already has. Its code still drops some of them; what lies on the ground becomes the pack's own. */
public final class Merged {
    private static Map<Item, Item> map;

    private static void put(String theirs, String ours) {
        Item a = BuiltInRegistries.ITEM.get(ResourceLocation.parse("throwback:" + theirs)), b = BuiltInRegistries.ITEM.get(ResourceLocation.parse(ours));
        if (a != Items.AIR && b != Items.AIR) map.put(a, b);
    }

    public static Map<Item, Item> map() {
        if (map != null) return map;
        map = new HashMap<>();
        for (String s : new String[]{"", "_ore", "_block"}) put("ruby" + s, "betternether:nether_ruby" + s);
        for (String s : new String[]{"pickaxe", "axe", "shovel", "hoe", "sword"}) put("ruby_tool_" + s, "betternether:nether_ruby_" + s);
        for (String s : new String[]{"helmet", "chestplate", "leggings", "boots"}) put("ruby_armor_armor_" + s, "betternether:nether_ruby_" + s);
        for (String s : new String[]{"log", "wood", "planks", "leaves", "sapling", "stairs", "slab", "fence", "fence_gate", "button", "pressure_plate"}) put("mahogany_" + s, "natures_spirit:mahogany_" + s);
        for (String s : new String[]{"log", "wood"}) put("stripped_mahogany_" + s, "natures_spirit:stripped_mahogany_" + s);
        put("bandage", "legendarysurvivaloverhaul:bandage");
        put("reptile_meat", "flavorbuffs:raw_reptile_meat");
        put("cooked_reptile_meat", "flavorbuffs:cooked_reptile_meat");
        return map;
    }

    static void drop(ItemEntity e) {
        ItemStack s = e.getItem(); Item to = map().get(s.getItem());
        if (to != null) e.setItem(new ItemStack(to, s.getCount()));
    }
}
