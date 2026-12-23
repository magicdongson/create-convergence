"""Ars Nouveau's plants on Create machines. Create already mills or crushes everything Ars's Crush glyph does (dyes, sand,
sugar, glowstone; quartz blocks go in the Immersive Engineering crusher), so only magebloom and parchment were missing."""
REQUIRES = ["ars_nouveau", "create", "cataclysm"]


def build(g):
    g.need("ars_nouveau:magebloom", "ars_nouveau:magebloom_fiber", "ars_nouveau:blank_parchment", "create:powdered_obsidian",
           "cataclysm:obsidian_bricks", "cataclysm:crystallized_coral_fragments", "cataclysm:frosted_stone_bricks", "cataclysm:void_stone", "ars_nouveau:void_prism")
    # by hand: 4 fiber a flower
    g.write("convergence:milling/magebloom", {"type": "create:milling", "processing_time": 100, "ingredients": [g.I("ars_nouveau:magebloom")],
        "results": [g.res("ars_nouveau:magebloom_fiber", 4), g.res("ars_nouveau:magebloom_fiber", 1, 0.5)]})
    # by hand: 8 fiber a sheet. The machine weaves with half of that.
    paper = g.I("minecraft:paper")
    g.write("convergence:sequenced_assembly/blank_parchment", {"type": "create:sequenced_assembly", "ingredient": paper, "loops": 4,
        "results": [{"id": "ars_nouveau:blank_parchment"}], "transitional_item": {"id": "minecraft:paper"},
        "sequence": [{"type": "create:deploying", "ingredients": [paper, g.I("ars_nouveau:magebloom_fiber")], "results": [{"id": "minecraft:paper"}]},
                     {"type": "create:pressing", "ingredients": [paper], "results": [{"id": "minecraft:paper"}]}]})

    # Cataclysm's building stone and coral leftovers (no boss drops, metals or gear)
    for item, out in {
        "cataclysm:obsidian_bricks": [("create:powdered_obsidian", 1, None)],
        "cataclysm:crystallized_coral_fragments": [("minecraft:prismarine_crystals", 1, None), ("minecraft:prismarine_shard", 1, 0.5)],
        "cataclysm:frosted_stone_bricks": [("minecraft:gravel", 1, None), ("minecraft:snowball", 1, 0.5)],
    }.items():
        g.write(f"convergence:crushing/{item.split(':')[1]}", {"type": "create:crushing", "processing_time": 200, "ingredients": [g.I(item)],
                "results": [g.res(*o) for o in out]})
    # a second way to a Void Prism: two stones from Cataclysm's End ruins instead of eight obsidian
    g.write("convergence:apparatus/void_prism", {"type": "ars_nouveau:enchanting_apparatus", "keepNbtOfReagent": False, "reagent": g.I("ars_nouveau:spell_prism"),
        "pedestalItems": [g.I("cataclysm:void_stone")] * 2, "result": {"count": 1, "id": "ars_nouveau:void_prism"}, "sourceCost": 500})
