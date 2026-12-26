"""Legendary Survival Overhaul: thirst values for this pack's drinks/soups; Create makes purified water and juices."""
REQUIRES = ["legendarysurvivaloverhaul"]

# item: (hydration, saturation, effects)  — soups/stews hydrate a little, real drinks more.
DRINKS = {
    "farmersdelight:melon_juice": (6, 3.0), "farmersdelight:apple_cider": (5, 2.0), "farmersdelight:hot_cocoa": (4, 2.0),
    "farmersdelight:milk_bottle": (4, 1.5), "farmersdelight:bone_broth": (5, 2.0),
    "farmersdelight:chicken_soup": (4, 1.5), "farmersdelight:vegetable_soup": (4, 1.5), "farmersdelight:pumpkin_soup": (4, 1.5),
    "farmersdelight:noodle_soup": (3, 1.0), "farmersdelight:onion_soup": (3, 1.0), "farmersdelight:beef_stew": (2, 1.0),
    "farmersdelight:fish_stew": (3, 1.0), "farmersdelight:baked_cod_stew": (2, 1.0),
    "mynethersdelight:egg_soup": (3, 1.0), "mynethersdelight:rock_soup": (2, 0.5), "mynethersdelight:spicy_noodle_soup": (2, 1.0),
    "mynethersdelight:spicy_hoglin_stew": (1, 0.5), "mynethersdelight:strider_stew": (3, 1.0),
    "ends_delight:chorus_fruit_milk_tea": (6, 3.0), "ends_delight:bubble_tea": (6, 3.0), "ends_delight:chorus_flower_tea": (6, 2.5),
    "ends_delight:shulker_soup": (3, 1.0), "ends_delight:dragon_breath_and_chorus_soup": (4, 2.0),
    "ends_delight:dragon_meat_stew": (2, 1.0), "ends_delight:enderman_gristle_stew": (2, 1.0),
    "oceansdelight:guardian_soup": (4, 1.5), "oceansdelight:bowl_of_guardian_soup": (4, 1.5),
    "lendersdelight:red_coral_stew": (3, 1.0), "lendersdelight:maledictus_heart_stew": (2, 1.0), "ec_ad:coral_stew": (3, 1.0),
    "create:builders_tea": (6, 3.0),
    "farmers_spell:goodberry_juice": (6, 3.0), "farmers_spell:pumpkin_juice": (6, 3.0), "farmers_spell:arcane_cocoa": (4, 2.0), "farmers_spell:butter_beer": (5, 2.0),
    "farmers_spell:evasion_milk": (4, 2.0), "farmers_spell:holy_milkshake": (4, 2.0), "farmers_spell:ink_beer": (4, 1.5), "farmers_spell:amethyst_tequila": (3, 1.0),
    "farmers_spell:catacombs_wine": (3, 1.0), "farmers_spell:ice_venom_wine": (4, 1.5), "farmers_spell:original_nectar": (5, 2.0), "farmers_spell:bowl_of_pumpkin_soup": (4, 1.5),
    **{f"arsdelight:{b}_tea": (6, 3.0) for b in ("source_berry", "mendosteen", "bastion", "frostaya", "bombegrante")},
    "arsdelight:arch_soup": (4, 1.5), "arsdelight:wilden_stew": (3, 1.0),
    # drinks that had no water in them, and the soups of the Kaleidoscope kitchens
    **{f"arsdelight:{b}_hornbeer": (5, 2.0) for b in ("source_berry", "mendosteen", "bastion", "frostaya", "bombegrante")}, "arsdelight:unstable_cocktail": (4, 1.5), "betterend:umbrella_cluster_juice": (6, 3.0),
    "betternether:agave_medicine": (3, 1.0), "betternether:herbal_medicine": (3, 1.0), "undead_revamp2:spittea": (4, 1.0), "farmers_spell:wine_beef_stew": (2, 1.0),
    **{f"kaleidoscope_nether:{s}": (3, 1.0) for s in ("star_stew", "soul_soup", "wither_bone_soup", "strider_nether_wart_stew", "blaze_soup", "magma_cream_soup", "crimson_magma_stew", "nether_reed_stew",
       "warped_hoglin_tenderloin_stew", "forgetfulness_soup", "pepper_pork_belly_chicken_soup", "corn_carrot_pork_rib_soup")},
    **{f"kaleidoscope_cookery:{s}": (3, 1.0) for s in ("pork_bone_soup", "seafood_miso_soup", "fearsome_thick_soup", "lamb_and_radish_soup", "wild_mushroom_rabbit_soup", "pufferfish_soup", "beef_meatball_soup",
       "chicken_and_mushroom_stew", "dough_drop_soup", "four_joy_meatball_soup", "spicy_blood_stew", "brown_mushroom_pot_soup", "red_mushroom_pot_soup", "warped_fungus_pot_soup", "crimson_fungus_pot_soup", "borscht")},
    **{f"kaleidoscope_chinesefood:{s}": (3, 1.0) for s in ("yellow_croaker_tofu_soup", "yellow_croaker_soup", "seaweed_egg_drop_soup", "tomato_egg_drop_soup")},
    **{f"flavorbuffs:{s}": (3, 1.0) for s in ("primal_stew", "hunters_stew", "cloudgrazer_stew", "shark_fin_soup", "clam_chowder")},
    "minecraft:mushroom_stew": (3, 1.0), "minecraft:rabbit_stew": (2, 1.0), "minecraft:beetroot_soup": (4, 1.5),
}


def build(g):
    for item, (h, s) in DRINKS.items():
        ns, path = item.split(":")
        if g.has(ns):
            g.file(f"data/{ns}/legendarysurvivaloverhaul/thirst/consumables/{path}.json",
                   [{"effects": [], "hydration": h, "properties": {}, "saturation": s}])
    if g.has("create"):
        # Purified water: fill bottles from a basin that boils water (heated mixing), the industrial route.
        g.write("convergence:mixing/purified_water_bottle", {"type": "create:mixing", "heat_requirement": "heated",
            "ingredients": [g.I("minecraft:glass_bottle"), g.I("minecraft:glass_bottle"), g.I("minecraft:glass_bottle"),
                            {"type": "fluid_stack", "amount": 750, "fluid": "minecraft:water"}],
            "results": [g.res("legendarysurvivaloverhaul:purified_water_bottle", 3)]})
        for fruit, juice in {"minecraft:apple": "apple_juice", "minecraft:carrot": "carrot_juice", "minecraft:beetroot": "beetroot_juice",
                             "minecraft:melon_slice": "melon_juice", "minecraft:sweet_berries": "sweet_berries_juice",
                             "minecraft:glow_berries": "glow_berries_juice", "minecraft:pumpkin": "pumpkin_juice"}.items():
            g.write(f"convergence:mixing/{juice}", {"type": "create:mixing",
                "ingredients": [g.I(fruit)] * 3 + [g.I("legendarysurvivaloverhaul:purified_water_bottle")] * 3,
                "results": [g.res("farmersdelight:melon_juice" if juice == "melon_juice" and g.has("farmersdelight") else f"legendarysurvivaloverhaul:{juice}", 3)]})
