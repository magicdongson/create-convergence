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
                "ingredients": [g.I(fruit), g.I(fruit), g.I("legendarysurvivaloverhaul:purified_water_bottle")],
                "results": [g.res("farmersdelight:melon_juice" if juice == "melon_juice" and g.has("farmersdelight") else f"legendarysurvivaloverhaul:{juice}")]})
