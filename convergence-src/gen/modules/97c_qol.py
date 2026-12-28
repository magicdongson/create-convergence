"""Everyday conversions (the idea of Az's QoL Recipes), done the way this pack does things.
By hand: Kaleidoscope's chopping board with a kitchen knife, its bamboo tray, or the crafting grid; never better than vanilla.
By machine: Create saw, deployer, mixer, fan and spout; faster, and where it makes sense a better yield.
Nothing here gives back more than an item cost. Conversions the pack already had are left alone.
Slabs back to blocks and the woods are in 97d. Runs after 97b (which rewrites every cutting-board recipe) and before 98_dedupe."""
import board_models

REQUIRES = ["create", "kaleidoscope_cookery", "farmersdelight", "immersiveengineering"]
MC, KC, CR, IE = "minecraft:", "kaleidoscope_cookery:", "create:", "immersiveengineering:"
COLOURS = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split()

# chopping board: name, input, model texture of the input, result, count, cuts
BOARD = [
    ("wool_to_string", "#minecraft:wool", "block/white_wool", "string", 2, 4),
    ("carpet_to_string", "#minecraft:wool_carpets", "block/white_wool", "string", 1, 2),
    ("leather_horse_armor", MC + "leather_horse_armor", "item/leather_horse_armor", "leather", 3, 4),
    ("saddle", MC + "saddle", "item/saddle", "leather", 2, 4),
    ("nether_wart_block", MC + "nether_wart_block", "block/nether_wart_block", "nether_wart", 5, 4),
    ("honeycomb_block", MC + "honeycomb_block", "block/honeycomb_block", "honeycomb", 4, 4),
]
# raw block -> metal block in the blast furnace: same yield and the same time as nine single ones
RAW = [("iron", MC + "iron_block", 0.7), ("gold", MC + "gold_block", 1.0), ("copper", MC + "copper_block", 0.7),
       ("zinc", CR + "zinc_block", 0.7), ("lead", IE + "storage_lead", 0.7), ("silver", IE + "storage_silver", 1.0),
       ("nickel", IE + "storage_nickel", 1.0), ("aluminum", IE + "storage_aluminum", 0.3), ("uranium", IE + "storage_uranium", 1.0)]


def build(g):
    I = g.I
    water = {"type": "neoforge:single", "amount": 250, "fluid": MC + "water"}

    def add(kind, name, obj):
        g.write(f"convergence:qol/{kind}/{name}", obj)

    def shapeless(name, ings, result, count=1):
        add("crafting", name, {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [I(i) for i in ings],
                               "result": {"id": result, "count": count}})

    # ---- by hand: the chopping board and a kitchen knife
    for name, ing, tex, out, n, cuts in BOARD:
        add("chopping_board", name, {"type": KC + "chopping_board", "cut_count": cuts, "ingredient": I(ing),
                                     "model_id": "convergence:qol_" + name, "result": [{"id": MC + out, "count": n}]})
        if tex.startswith("block/"):  # carpets are as thin here as on the floor
            board_models.write(g, "qol_" + name, board_models.block(cuts, MC + tex, MC + tex, MC + "item/" + out, height=1 if name.startswith("carpet") else 10))
            continue
        for i in range(cuts + 1):  # one model per cut: the piece gets smaller, the last one shows the result
            t, s = (MC + "item/" + out, 4) if i == cuts else (MC + tex, 3 + min(i, 3))
            face, edge = {"uv": [0, 0, 16, 16], "texture": "#0"}, {"uv": [0, 0, 16, 1], "texture": "#0"}
            g.file(f"assets/convergence/models/chopping_board/qol_{name}/{i}.json", {
                "textures": {"0": t, "particle": t},
                "elements": [{"from": [s, 0, s], "to": [16 - s, 0.5, 16 - s],
                              "faces": {"up": face, "down": face, "north": edge, "south": edge, "east": edge, "west": edge}}]})

    # ---- washing out dye: slowly on a wet bamboo tray, in bulk with a fan (Create washes wool and glass already, Ultimate Factory terracotta)
    for name, item, plain, tray, fan in (
            ("wool", "{}_wool", "white_wool", True, False), ("carpet", "{}_carpet", "white_carpet", True, True),
            ("terracotta", "{}_terracotta", "terracotta", True, False), ("glass", "{}_stained_glass", "glass", True, False),
            ("glass_pane", "{}_stained_glass_pane", "glass_pane", True, False),
            ("bed", "{}_bed", "white_bed", False, True), ("candle", "{}_candle", "candle", False, True)):
        ids = [MC + item.format(c) for c in COLOURS]
        g.tag("item", f"convergence:dyed/{name}", [i for i in ids if i != MC + plain])
        if tray:
            add("bamboo_tray", "wash_" + name, {"type": KC + "bamboo_tray", "subtype": "wetting", "duration": 900,
                                                "ingredient": I(f"#convergence:dyed/{name}"), "result": {"id": MC + plain, "count": 1}})
        if fan:
            add("splashing", name, {"type": "create:splashing", "ingredients": [I(f"#convergence:dyed/{name}")], "results": [g.res(MC + plain)]})
    add("bamboo_tray", "dead_bush", {"type": KC + "bamboo_tray", "subtype": "drying", "duration": 1800,
                                     "ingredient": I("#minecraft:saplings"), "result": {"id": MC + "dead_bush", "count": 1}})

    # ---- by hand: fewer trips through the crafting grid, at the price vanilla asks
    add("crafting", "sticks_from_logs", g.shaped(["#", "#"], {"#": "#minecraft:logs"}, MC + "stick", 16))
    add("crafting", "chests_from_logs", g.shaped(["###", "# #", "###"], {"#": "#minecraft:logs"}, MC + "chest", 4))
    add("crafting", "bone_blocks", g.shaped(["###", "###", "###"], {"#": MC + "bone"}, MC + "bone_block", 3))
    # bread and paper fit the 2x2 grid; same price, so these replace the vanilla shapes
    for name, ing, n in (("bread", "wheat", 1), ("paper", "sugar_cane", 3)):
        g.write(MC + name, {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [I(MC + ing)] * 3,
                            "result": {"id": MC + name, "count": n}})

    # ---- by hand: things vanilla has no recipe for
    for c in ("brown", "red"):
        add("crafting", c + "_mushroom_block", g.shaped(["##", "##"], {"#": f"{MC}{c}_mushroom"}, f"{MC}{c}_mushroom_block"))
    add("crafting", "mushroom_stem", g.shaped(["RB", "BR"], {"R": MC + "red_mushroom", "B": MC + "brown_mushroom"}, MC + "mushroom_stem"))
    for name, plant in (("podzol", "spruce_sapling"), ("mycelium", "brown_mushroom"), ("mycelium_from_red", "red_mushroom")):
        shapeless(name, [MC + "dirt"] * 3 + [MC + plant], MC + name.split("_")[0], 3)
    add("crafting", "cobweb", g.shaped([" S ", "SBS", " S "], {"S": "#c:strings", "B": "#c:slime_balls"}, MC + "cobweb"))
    # a millstone gets one from every gravel. In an L: three in a row are gravel slabs, and a square of four would be pressed in a basin
    add("crafting", "flint", g.shaped(["GG", "G "], {"G": MC + "gravel"}, MC + "flint"))
    add("crafting", "saddle", g.shaped(["LLL", "LSL", "P P"], {"L": MC + "leather", "S": "#c:strings", "P": "#c:plates/iron"}, MC + "saddle"))
    add("crafting", "sticky_piston_from_honeycomb", g.shaped(["H", "P"], {"H": MC + "honeycomb", "P": MC + "piston"}, MC + "sticky_piston"))
    add("stonecutting", "pointed_dripstone", {"type": "minecraft:stonecutting", "ingredient": I(MC + "dripstone_block"),
                                              "result": {"id": MC + "pointed_dripstone", "count": 4}})

    # ---- horse armor: five plates around leather armor. Crushing it gives about half back
    P = ["  P", "PLP", "P P"]
    for m, name in (("iron", "iron"), ("gold", "golden")):
        add("crafting", name + "_horse_armor", g.shaped(P, {"P": "#c:plates/" + m, "L": MC + "leather_horse_armor"}, f"{MC}{name}_horse_armor"))
    add("mechanical_crafting", "diamond_horse_armor", g.mech(P, {"P": "#c:gems/diamond", "L": MC + "golden_horse_armor"}, MC + "diamond_horse_armor"))

    # ---- by machine
    add("deploying", "wool_to_string", {"type": "create:deploying", "ingredients": [I("#minecraft:wool"), I("#c:tools/shear")],
                                        "keep_held_item": True, "results": [g.res(MC + "string", 3)]})
    add("cutting", "sticks", {"type": "create:cutting", "ingredients": [I("#minecraft:planks")], "processing_time": 50,
                              "results": [g.res(MC + "stick", 3)]})  # the saw's usual half more, like planks from logs
    add("mixing", "packed_mud", {"type": "create:mixing", "ingredients": [I(MC + "mud")] * 4 + [I("farmersdelight:straw")],
                                 "results": [g.res(MC + "packed_mud", 4)]})
    add("mixing", "tanned_leather", {"type": "create:mixing", "ingredients": [I(MC + "rotten_flesh"), I("farmersdelight:tree_bark"), water],
                                     "results": [g.res(MC + "leather")]})
    add("mixing", "honey_from_honeycomb", {"type": "create:mixing", "heat_requirement": "heated", "ingredients": [I(MC + "honeycomb")] * 3,
                                           "results": [{"id": CR + "honey", "amount": 250}]})  # a hive gives three combs or one bottle
    add("filling", "sticky_piston", {"type": "create:filling", "ingredients": [I(MC + "piston"), {"type": "neoforge:tag", "amount": 250, "tag": "c:honey"}],
                                     "results": [g.res(MC + "sticky_piston")]})
    for piece, n in (("helmet", 10), ("chestplate", 16), ("leggings", 14), ("boots", 8)):  # a furnace gives one nugget for any piece
        add("crushing", "chainmail_" + piece, {"type": "create:crushing", "ingredients": [I(f"{MC}chainmail_{piece}")], "processing_time": 200,
                                               "results": [g.res(MC + "iron_nugget", n)]})
    for m, block, xp in RAW:
        add("blasting", f"raw_{m}_block", {"type": "minecraft:blasting", "category": "blocks", "cookingtime": 900, "experience": round(xp * 9, 1),
                                           "ingredient": I("#c:storage_blocks/raw_" + m), "result": {"id": block, "count": 1}})
