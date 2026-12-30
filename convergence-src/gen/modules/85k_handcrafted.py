"""Handcrafted: furniture. Its recipes are cheap decoration and stay in Age 0; this fits them into the pack.
The oven is a smoker with a door, so it warms the room as one. Counters, cupboards, desks, drawers, nightstands, shelves and side
tables hold 27 stacks each: the Storage Terminal finds them like chests, and Create may carry them on contraptions."""
REQUIRES = ["handcrafted"]
H = "handcrafted:"
WOODS = "oak spruce birch jungle acacia dark_oak mangrove cherry bamboo crimson warped".split()
STORAGE = "counter cupboard desk drawer nightstand shelf side_table".split()


def build(g):
    pieces = [f"{H}{w}_{s}" for w in WOODS for s in STORAGE]
    g.tag("block", "create:simple_mounted_storage", pieces)
    # the same ingredients gave two things: Thaumaturge needs its table (three slabs over two planks), Terrain Slabs its terracotta slab
    for w in WOODS:
        g.write(f"{H}{w}_dining_bench", g.shaped(["---", "/#/"], {"-": f"minecraft:{w}_slab", "#": f"minecraft:{w}_planks", "/": "minecraft:stick"}, f"{H}{w}_dining_bench", 2))
    g.write(H + "terracotta_plate", g.shaped(["##"], {"#": "minecraft:terracotta"}, H + "terracotta_plate", 2))
    if g.has("legendarysurvivaloverhaul"):
        g.file("data/handcrafted/legendarysurvivaloverhaul/temperature/blocks/oven.json",
               [{"properties": {"lit": "true"}, "temperature": 6.0}, {"properties": {"lit": "false"}, "temperature": 0.0}])
