#!/usr/bin/env python3
"""Writes recipes, tags, loot tables, world generation and drink values of Wild Orchard into res/data: python3 data.py"""
import json, os, shutil

HERE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(HERE, "res", "data")
W = "wildorchard:"
# Leaves that carry nothing: needles, palms with fruit of their own, the hanging ends of wisteria, magic trees, other dimensions.
# fruit item, slice, log of its own tree, wild leaves that can carry it ("?" = from a mod that may be missing)
FRUIT = {
    "apple": ("minecraft:apple", "apple_slice", "minecraft:oak_log", ["minecraft:oak_leaves", "?thaumaturge:leaves_greatwood"]),
    "pear": (W + "pear", "pear_slice", "minecraft:birch_log", ["minecraft:birch_leaves", "?natures_spirit:aspen_leaves", "?natures_spirit:yellow_aspen_leaves", "?natures_spirit:willow_leaves"]),
    "plum": (W + "plum", "plum_slice", "minecraft:dark_oak_log", ["minecraft:dark_oak_leaves", "?natures_spirit:red_maple_leaves", "?natures_spirit:orange_maple_leaves", "?natures_spirit:yellow_maple_leaves"] + [f"?natures_spirit:{c}wisteria_leaves" for c in ("", "white_", "blue_", "pink_", "purple_")]),
    "orange": (W + "orange", "orange_slice", "minecraft:jungle_log", ["minecraft:jungle_leaves", "minecraft:mangrove_leaves", "?natures_spirit:mahogany_leaves"]),
    "lemon": (W + "lemon", "lemon_slice", "minecraft:acacia_log", ["minecraft:acacia_leaves", "?natures_spirit:palo_verde_leaves", "?natures_spirit:ghaf_leaves"]),
    "cherry": (W + "cherries", "pitted_cherries", "minecraft:cherry_log", ["minecraft:cherry_leaves", "minecraft:azalea_leaves", "minecraft:flowering_azalea_leaves", "?subterrous:white_azalea_leaves", "?subterrous:yellow_azalea_leaves"]),
}
def blob(radius, height, offset=0): return dict(type="minecraft:blob_foliage_placer", radius=radius, offset=offset, height=height)
def ball(radius, height, offset=1): return dict(type="minecraft:fancy_foliage_placer", radius=radius, offset=offset, height=height)
def straight(base, a=1, b=0): return dict(type="minecraft:straight_trunk_placer", base_height=base, height_rand_a=a, height_rand_b=b)
def branched(base, a=2, b=0): return dict(type="minecraft:fancy_trunk_placer", base_height=base, height_rand_a=a, height_rand_b=b)
def forked(base, a=1, b=1): return dict(type="minecraft:forking_trunk_placer", base_height=base, height_rand_a=a, height_rand_b=b)


# Every fruit grows in three sizes: (chance, trunk, crown); the last one takes the rest. Low branches stay within reach of a player
# on the ground (6 blocks) on every size, and no leaf is more than 6 blocks from the trunk, or it would decay.
TREE = {
    "apple": [(.3, straight(4), ball(2, 3)), (.4, straight(6), ball(3, 5)), (1, branched(8, 3), ball(2, 6, 4))],     # round and broad, old ones branch
    "pear": [(.3, straight(5), ball(2, 5)), (.4, straight(7), ball(2, 7)), (1, straight(10, 2), ball(2, 10))],     # a slim column
    "plum": [(.35, forked(4, 1, 0), ball(2, 3)), (.4, forked(5), ball(2, 4)), (1, branched(8, 1), ball(2, 6, 3))],   # splits low, spreads
    "orange": [(.3, straight(4), ball(2, 4)), (.4, straight(6), ball(3, 5)), (1, straight(8), ball(3, 7))],          # a dense ball
    "lemon": [(.4, straight(3), blob(2, 3, 1)), (.4, straight(5), blob(2, 4, 1)), (1, forked(6), ball(2, 5))],       # small and pointed, old ones split
    "cherry": [(.3, straight(5), ball(2, 4)), (.4, forked(7, 1, 0), ball(2, 5)), (1, branched(11, 3), ball(2, 7, 4))],  # the biggest of all
}


def save(path, data):
    p = os.path.join(DATA, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w") as f: json.dump(data, f, indent=1)


def recipe(name, data): save(f"wildorchard/recipe/{name}.json", data)
def tag(path, values):
    save(path + ".json", {"values": [{"id": v[1:], "required": False} if v[0] == "?" else v for v in values]})


def item(i): return {"tag": i[1:]} if i[0] == "#" else {"item": i}
def stack(i, n=1): return {"id": i, "count": n}
def shapeless(name, parts, out, n=1): recipe(name, {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item(p) for p in parts], "result": stack(out, n)})
def pot(name, parts, out): recipe("stockpot/" + name, {"type": "kaleidoscope_cookery:stockpot", "ingredients": [item(p) for p in parts], "result": stack(out, 3), "carrier": item("minecraft:glass_bottle")})
def drops(name, *pools): save(f"wildorchard/loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": list(pools)})
def pool(entry, *conditions): return {"rolls": 1, "entries": [entry], "conditions": list(conditions)}
def drink(name, water, rest): save(f"wildorchard/legendarysurvivaloverhaul/thirst/consumables/{name}.json", [{"effects": [], "hydration": water, "properties": {}, "saturation": rest}])


SHEARS = {"condition": "minecraft:any_of", "terms": [{"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}},
          {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}]}
WHOLE = {"condition": "minecraft:survives_explosion"}


def dry(what, out, mod=None):
    """Dried fruit is made from its own slices: in an oven, a smoker, over a campfire, or for free on a bamboo tray in the sun."""
    extra = {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": mod}]} if mod else {}
    for kind, time in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):
        recipe(f"dried/{out}_{kind}", {**extra, "type": "minecraft:" + kind, "category": "food", "ingredient": item(what), "result": {"id": W + out}, "experience": .1, "cookingtime": time})
    recipe(f"dried/{out}_tray", {**extra, "type": "kaleidoscope_cookery:bamboo_tray", "subtype": "drying", "duration": 1800, "ingredient": item(what), "result": stack(W + out)})


def guests(slices, jams, juices, dried, compost):
    """Fruit that other mods grow. Olives cannot be sliced, so the board takes out the stone instead."""
    def when(mod, name, data): recipe(name, {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": m} for m in mod.split()], **data})

    def cut(mod, fruit, model, *results):
        when(mod, "chopping_board/" + model, {"type": "kaleidoscope_cookery:chopping_board", "ingredient": item(fruit), "cut_count": 3, "model_id": W + model, "result": list(results)})
        when(mod + " create", "create/" + model, {"type": "create:cutting", "ingredients": [item(fruit)], "processing_time": 50, "results": list(results)})

    def cook(mod, name, station, parts, out, n=1, carrier=None):
        when(mod, f"{station}/{name}", {"type": "kaleidoscope_cookery:" + station, "ingredients": [item(p) for p in parts], "result": stack(out, n), **({"carrier": item(carrier)} if carrier else {})})

    def toast(mod, name): when(mod, name + "_jam_toast", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item("minecraft:bread"), item(f"{W}{name}_jam")], "result": stack(f"{W}{name}_jam_toast", 2)})

    olive, coconut, glass = W + "pitted_olives", W + "coconut_slice", "minecraft:glass_bottle"
    NS = "natures_spirit"
    cut(NS, NS + ":olives", "olive", stack(olive, 2), stack(W + "olive_pit"))
    cook(NS, "marinated_olives", "stockpot", [olive] * 4 + ["kaleidoscope_cookery:oil", "#c:crops/onion"], W + "marinated_olives", 3, glass)
    cook(NS, "olive_focaccia", "pot", ["#c:foods/dough"] * 2 + [olive] * 3 + ["#c:crops/tomato"], W + "olive_focaccia", 2)
    when(NS, "olive_salad", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item(i) for i in (olive, olive, "#c:crops/tomato", "#c:crops/cabbage", "#c:crops/onion", "minecraft:bowl")], "result": stack(W + "olive_salad")})
    # a coconut plants itself, so the board gives its two shells
    cut(NS, NS + ":coconut", "coconut", stack(coconut, 4), stack(NS + ":coconut_shell", 2))
    when(NS, "coconut_water", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item(NS + ":coconut"), item(glass), item(glass)], "result": stack(W + "coconut_water", 2)})
    when(NS, "coconut_macaroon", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item(i) for i in (coconut, coconut, "minecraft:sugar", "#c:eggs")], "result": stack(W + "coconut_macaroon", 4)})
    for mod, fruit, name, seed in (("betternether", "betternether:black_apple", "black_apple", "betternether:black_apple_seed"), ("upfall", "upfall:gildfruit", "gildfruit", W + "gildfruit_seeds")):
        s = f"{W}{name}_slice"
        cut(mod, fruit, name, stack(s, 4), stack(seed))
        cook(mod, name + "_jam", "stockpot", [s] * 4 + ["minecraft:sugar"] * 2, f"{W}{name}_jam", 3, glass)
        cook(mod, name + "_juice", "stockpot", [s] * 4 + ["minecraft:sugar"], f"{W}{name}_juice", 3, glass)
        slices.append(s); jams.append(f"{W}{name}_jam"); juices.append(f"{W}{name}_juice"); compost[s] = .3; drink(name + "_slice", 1, .25); drink(name + "_juice", 6, 3)
        toast(mod, name)
        dry(s, "dried_" + name, mod); dried.append(W + "dried_" + name)
    # variants of a fruit keep what is special about it. Juice of carrots and golden apples exists in Legendary Survival Overhaul.
    for mod, fruit, juice in (("minecraft", "minecraft:golden_apple", False), ("minecraft", "minecraft:enchanted_golden_apple", True), ("minecraft", "minecraft:carrot", False), ("minecraft", "minecraft:golden_carrot", False),
                              ("create", "create:honeyed_apple", False), ("subterrous", "subterrous:root_fruit", True), ("subterrous", "subterrous:golden_root_fruit", True)):
        name = fruit.split(":")[1]
        s = f"{W}{name}_slice"
        jars = 1 if name in ("golden_apple", "enchanted_golden_apple") else 3  # four slices hold the blessing of one apple, so one jar
        cut(mod, fruit, name, stack(s, 4))
        cook(mod, name + "_jam", "stockpot", [s] * 4 + ["minecraft:sugar"] * 2, f"{W}{name}_jam", jars, glass)
        if juice:
            cook(mod, name + "_juice", "stockpot", [s] * 4 + ["minecraft:sugar"], f"{W}{name}_juice", jars, glass)
            juices.append(f"{W}{name}_juice"); drink(name + "_juice", 10 if "golden" in name else 6, 12 if "golden" in name else 3)
        toast(mod, name)
        dry(s, "dried_" + name, mod); dried.append(W + "dried_" + name)
        slices.append(s); compost[s] = .3; drink(name + "_slice", 1, .25)
        jams.append(f"{W}{name}_jam")
    cook("minecraft", "honey_glazed_carrots", "pot", [W + "carrot_slice"] * 4 + ["minecraft:honey_bottle"], W + "honey_glazed_carrots", 1, "minecraft:bowl")
    cook("betternether", "black_apple_crumble", "pot", [W + "black_apple_slice"] * 3 + ["minecraft:wheat"] * 2 + ["minecraft:sugar"], W + "black_apple_crumble", 1, "minecraft:bowl")
    cook("subterrous", "root_fruit_stew", "stockpot", [W + "root_fruit_slice"] * 3 + [W + "carrot_slice"] * 2 + ["#c:crops/onion"], W + "root_fruit_stew", 3, "minecraft:bowl")
    shapeless("golden_fruit_salad", [W + "golden_apple_slice"] * 2 + [W + "golden_carrot_slice"] * 2 + [W + "apple_slice", W + "pear_slice", "minecraft:bowl"], W + "golden_fruit_salad")
    dry(coconut, "dried_coconut", NS); dried.append(W + "dried_coconut")
    slices.append(coconut)
    compost.update({olive: .3, W + "olive_pit": .3, coconut: .3, W + "gildfruit_seeds": .3})
    drink("coconut_slice", 1, .25); drink("coconut_water", 6, 2.5)


def coffee(compost):
    """Bush to cup: cherry, green bean, roasted bean, grounds, and what the stockpot makes of them."""
    B = {n: W + n for n in ("coffee_cherries", "coffee_beans", "roasted_coffee_beans", "ground_coffee", "coffee", "espresso", "latte", "mocha", "iced_coffee", "chocolate_coffee_beans", "tiramisu")}
    grounds, milk, cocoa, sugar = B["ground_coffee"], "#c:drinks/milk", "minecraft:cocoa_beans", "minecraft:sugar"
    when = lambda mod, name, data: recipe(name, {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": mod}], **data})
    shapeless("coffee_beans", [B["coffee_cherries"]], B["coffee_beans"])
    for kind, time in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):
        recipe("coffee/roasted_" + kind, {"type": "minecraft:" + kind, "category": "food", "ingredient": item(B["coffee_beans"]), "result": {"id": B["roasted_coffee_beans"]}, "experience": .1, "cookingtime": time})
    recipe("coffee/ground_millstone", {"type": "kaleidoscope_cookery:millstone", "ingredient": item(B["roasted_coffee_beans"]), "result": stack(grounds)})
    when("create", "coffee/ground_milling", {"type": "create:milling", "ingredients": [item(B["roasted_coffee_beans"])], "processing_time": 60, "results": [stack(grounds), {**stack(grounds), "chance": .25}]})
    when("create", "coffee/beans_milling", {"type": "create:milling", "ingredients": [item(B["coffee_cherries"])], "processing_time": 50, "results": [stack(B["coffee_beans"]), {**stack(B["coffee_beans"]), "chance": .25}]})
    for name, base, parts, n in (("coffee", "water", [grounds] * 3, 3), ("espresso", "water", [grounds] * 4, 2), ("latte", "milk", [grounds] * 3 + [sugar], 3), ("mocha", "milk", [grounds] * 3 + [cocoa, cocoa, sugar], 3)):
        recipe("stockpot/" + name, {"type": "kaleidoscope_cookery:stockpot", "soup_base": "minecraft:" + base, "ingredients": [item(p) for p in parts], "result": stack(B[name], n), "carrier": item("minecraft:glass_bottle")})
        drink(name, 2 if name == "espresso" else 5, 2)
    shapeless("iced_coffee", [B["coffee"], "minecraft:ice", sugar], B["iced_coffee"]); drink("iced_coffee", 7, 3)
    shapeless("chocolate_coffee_beans", [B["roasted_coffee_beans"]] * 2 + [cocoa, sugar], B["chocolate_coffee_beans"], 4)
    shapeless("tiramisu", [grounds, grounds, milk, "#c:eggs", sugar, "minecraft:bread", cocoa], B["tiramisu"], 2)
    compost.update({B["coffee_cherries"]: .3, B["coffee_beans"]: .3, grounds: .3})
    age = lambda **a: {"condition": "minecraft:block_state_property", "block": W + "coffee_bush", "properties": a}
    ripe = age(age="4")
    drops("coffee_bush", pool({"type": "minecraft:item", "name": B["coffee_beans"]}),
          pool({"type": "minecraft:item", "name": B["coffee_cherries"], "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 3}}]}, ripe))
    tag("c/tags/item/crops", ["#c:crops/coffee"]); tag("c/tags/item/crops/coffee", [B["coffee_cherries"]])
    tag("minecraft/tags/block/bee_growables", [W + "coffee_bush"])
    # a few ripe bushes in warm, green places
    save("wildorchard/worldgen/configured_feature/wild_coffee.json", {"type": "minecraft:random_patch", "config": {"tries": 24, "xz_spread": 4, "y_spread": 2, "feature": {
        "feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": W + "coffee_bush", "Properties": {"age": "4"}}}}},
        "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of", "predicates": [{"type": "minecraft:matching_blocks", "blocks": ["minecraft:air", "minecraft:short_grass", "minecraft:fern"]},
                      {"type": "minecraft:matching_blocks", "offset": [0, -1, 0], "blocks": "minecraft:grass_block"}]}}]}}})
    save("wildorchard/worldgen/placed_feature/wild_coffee.json", {"feature": W + "wild_coffee", "placement": [{"type": "minecraft:rarity_filter", "chance": 12}, {"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"}, {"type": "minecraft:biome"}]})
    tag("wildorchard/tags/worldgen/biome/has_coffee", ["#minecraft:is_jungle", "#minecraft:is_savanna", "?#c:is_jungle", "?#c:is_savanna"])
    save("wildorchard/neoforge/biome_modifier/wild_coffee.json", {"type": "neoforge:add_features", "biomes": "#wildorchard:has_coffee", "features": W + "wild_coffee", "step": "vegetal_decoration"})
    return [B["coffee_beans"]], [B[n] for n in ("coffee", "espresso", "latte", "mocha", "iced_coffee", "chocolate_coffee_beans", "tiramisu", "coffee_cherries")]


def teas():
    """Tea of Legendary Survival's ferns, in a stockpot or a heated Create mixer; the gold leaves are rare, so one is enough for three cups."""
    L, honey = "legendarysurvivaloverhaul:", "minecraft:honey_bottle"
    names = []
    for name, parts in (("sun_fern_tea", [L + "sun_fern_leaf"] * 3 + ["minecraft:sugar"]), ("ice_fern_tea", [L + "ice_fern_leaf"] * 3 + ["minecraft:sugar"]),
                        ("golden_sun_tea", [L + "sun_fern_gold_leaf", honey]), ("golden_ice_tea", [L + "ice_fern_gold_leaf", honey]),
                        ("twin_fern_tea", [L + "sun_fern_gold_leaf", L + "ice_fern_gold_leaf", honey]),
                        ("iraqi_chai", ["kaleidoscope_cookery:dried_tea_leaves"] * 3 + ["minecraft:sugar"] * 3)):
        on = lambda *mods: {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": m} for m in (() if name == "iraqi_chai" else ("legendarysurvivaloverhaul",)) + mods]} if mods or name != "iraqi_chai" else {}
        recipe("stockpot/" + name, {**on(), "type": "kaleidoscope_cookery:stockpot", "soup_base": "minecraft:water", "ingredients": [item(p) for p in parts], "result": stack(W + name, 3), "carrier": item("minecraft:glass_bottle")})
        recipe("create/" + name, {**on("create"), "type": "create:mixing", "heat_requirement": "heated", "ingredients": [item(p) for p in parts + ["minecraft:glass_bottle"] * 3] + [{"type": "fluid_stack", "amount": 750, "fluid": "minecraft:water"}], "results": [stack(W + name, 3)]})
        drink(name, 6, 3)
        names.append(W + name)
    return names


def main():
    shutil.rmtree(DATA, ignore_errors=True)
    seeds_all, slices, jams, juices, pies, fruits, leaves, saplings, hanging, dried, compost = [], [], [], [], [], [], [], [], [], [], {}
    for name, (fruit, cut, log, hosts) in FRUIT.items():
        s = W + cut
        seeds = W + name + ("_pit" if name in ("plum", "cherry") else "_seeds")
        tree = W + name + "_tree_leaves"
        fid = fruit.split(":")[1]
        seeds_all.append(seeds); slices.append(s); leaves.append(tree); saplings.append(W + name + "_sapling"); hanging.append(W + "hanging_" + fid)
        compost.update({s: .3, seeds: .3, tree: .3})
        tag(f"wildorchard/tags/block/bears/{name}", hosts)
        # chopping: four pieces and always something to plant
        recipe("chopping_board/" + cut, {"type": "kaleidoscope_cookery:chopping_board", "ingredient": item(fruit), "cut_count": 3, "model_id": W + name, "result": [stack(s, 4), stack(seeds)]})
        recipe("create/" + cut, {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "create"}], "type": "create:cutting", "ingredients": [item(fruit)], "processing_time": 50, "results": [stack(s, 4), stack(seeds)]})
        jam = W + name + "_jam"
        jams.append(jam)
        pot(name + "_jam", [s] * 4 + ["minecraft:sugar"] * 2, jam)
        shapeless(name + "_jam_toast", ["minecraft:bread", jam], jam + "_toast", 2)
        drink(cut, 1, .25)
        dry(s, "dried_" + fid); dried.append(W + "dried_" + fid)
        if name != "apple":
            fruits.append(fruit); compost[fruit] = .65
            drink(fid, 2, .5)
            juice = "lemonade" if name == "lemon" else name + "_juice"
            juices.append(W + juice)
            pot(juice, [s] * (3 if name == "lemon" else 4) + ["minecraft:sugar"] * (2 if name == "lemon" else 1), W + juice)
            drink(juice, 5, 2)
            pie = W + name + "_pie"
            pies.append(pie); compost[pie] = 1; compost[pie + "_slice"] = .85
            recipe(name + "_pie", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["sss", "sws", "xcx"],
                                   "key": {"s": item(s), "w": item("#c:crops/wheat"), "x": item("minecraft:sugar"), "c": item("farmersdelight:pie_crust")}, "result": stack(pie)})
            recipe(name + "_pie_from_slices", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["ss", "ss"], "key": {"s": item(pie + "_slice")}, "result": stack(pie)})
            drops(name + "_pie", pool({"type": "minecraft:item", "name": pie}, {"condition": "minecraft:block_state_property", "block": pie, "properties": {"bites": "0"}}, WHOLE))
        # blocks
        drops("hanging_" + fid, pool({"type": "minecraft:item", "name": fruit}, {"condition": "minecraft:block_state_property", "block": W + "hanging_" + fid, "properties": {"age": "3"}}))
        drops(name + "_sapling", pool({"type": "minecraft:item", "name": seeds}, WHOLE))
        drops(name + "_tree_leaves", pool({"type": "minecraft:item", "name": tree}, SHEARS),
              pool({"type": "minecraft:item", "name": seeds}, {"condition": "minecraft:inverted", "term": SHEARS}, {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": [.04, .05, .0625, .08]}),
              pool({"type": "minecraft:item", "name": "minecraft:stick"}, {"condition": "minecraft:inverted", "term": SHEARS}, {"condition": "minecraft:random_chance", "chance": .02}))
        # the planted tree
        state = lambda n, **p: {"type": "minecraft:simple_state_provider", "state": {"Name": n, **({"Properties": p} if p else {})}}
        sizes = [{"chance": chance, "feature": {"placement": [], "feature": {"type": "minecraft:tree", "config": {
            "trunk_provider": state(log, axis="y"), "foliage_provider": state(tree, distance="7", persistent="false", waterlogged="false"), "dirt_provider": state("minecraft:dirt"),
            "trunk_placer": trunk, "foliage_placer": crown,
            "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 1, "lower_size": 0, "upper_size": 1}, "decorators": [], "ignore_vines": True, "force_dirt": False}}}} for chance, trunk, crown in TREE[name]]
        save(f"wildorchard/worldgen/configured_feature/{name}_tree.json", {"type": "minecraft:random_selector", "config": {"features": sizes[:-1], "default": sizes[-1]["feature"]}})

    # apple pie, apple cider, apple juice and fruit salad already have a recipe elsewhere in the pack: no second one here
    guests(slices, jams, juices, dried, compost)
    coffee_seeds, coffee_foods = coffee(compost)
    coffee_foods += teas()
    tag("wildorchard/tags/item/dried_fruit", dried)
    tag("wildorchard/tags/item/slices", slices); tag("wildorchard/tags/item/jams", jams)
    toasts = [j + "_toast" for j in jams]
    tag("wildorchard/tags/item/jam_toasts", toasts)
    compost.update({d: .3 for d in dried})
    save("neoforge/data_maps/item/compostables.json", {"values": {k: {"chance": v} for k, v in compost.items()}})

    for t, v in {"c/tags/item/foods/fruit": fruits, "c/tags/item/foods/pie": [p + "_slice" for p in pies], "c/tags/item/foods/edible_when_placed": pies, "c/tags/item/drinks/juice": juices, "c/tags/item/seeds": seeds_all + [W + "olive_pit", W + "gildfruit_seeds"] + coffee_seeds,
                 "c/tags/item/foods": coffee_foods + slices + jams + toasts + juices + dried + [p + "_slice" for p in pies] + [W + n for n in ("honey_glazed_carrots", "black_apple_crumble", "root_fruit_stew", "golden_fruit_salad", "pitted_olives", "marinated_olives", "olive_focaccia", "olive_salad", "coconut_water", "coconut_macaroon")], "minecraft/tags/item/leaves": leaves,
                 "minecraft/tags/block/leaves": leaves, "minecraft/tags/block/saplings": saplings, "minecraft/tags/block/mineable/hoe": leaves, "minecraft/tags/block/sword_efficient": hanging + saplings}.items(): tag(t, v)

    # wild fruit: in one of six chunks, after all plants and trees; it only looks for leaves and never touches the ground
    save("wildorchard/worldgen/configured_feature/wild_fruit.json", {"type": W + "wild_fruit", "config": {}})
    save("wildorchard/worldgen/placed_feature/wild_fruit.json", {"feature": W + "wild_fruit", "placement": [{"type": "minecraft:rarity_filter", "chance": 6}, {"type": "minecraft:in_square"}]})
    save("wildorchard/neoforge/biome_modifier/wild_fruit.json", {"type": "neoforge:add_features", "biomes": "#minecraft:is_overworld", "features": W + "wild_fruit", "step": "top_layer_modification"})


if __name__ == "__main__": main()
