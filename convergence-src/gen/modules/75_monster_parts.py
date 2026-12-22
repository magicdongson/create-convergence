"""Drops with no other use feed Create: undead and ancient-beast parts are crushed, washed or milled into materials."""
REQUIRES = ["create"]

CRUSH = {  # item: [(result, count, chance)]
    "undead_revamp2:heavytooth": [("minecraft:bone_meal", 6, None), ("minecraft:quartz", 1, 0.25)],
    "undead_revamp2:cloogerribs": [("minecraft:bone_meal", 4, None), ("minecraft:bone", 1, 0.5)],
    "cataclysm:koboleton_bone": [("minecraft:bone_meal", 4, None), ("cataclysm:ancient_metal_nugget", 1, 0.25)],
    "cataclysm:chitin_claw": [("minecraft:prismarine_shard", 3, None), ("minecraft:prismarine_crystals", 2, 0.5)],
    "cataclysm:coral_chunk": [("minecraft:bone_meal", 3, None), ("minecraft:prismarine_crystals", 1, 0.5)],
    "wan_ancient_beasts:crusher_spike": [("minecraft:bone_meal", 5, None), ("minecraft:flint", 1, 0.5)],
    "wan_ancient_beasts:eater_tooth": [("minecraft:bone_meal", 5, None), ("minecraft:quartz", 1, 0.25)],
    "ars_nouveau:wilden_horn": [("minecraft:bone_meal", 5, None), ("ars_nouveau:source_gem", 1, 0.25)],
    "ars_nouveau:wilden_spike": [("minecraft:bone_meal", 3, None), ("minecraft:flint", 1, 0.5)],
}
WASH = {
    "undead_revamp2:suckermemebrane": [("minecraft:leather", 1, None), ("minecraft:slime_ball", 1, 0.25)],
    "undead_revamp2:acidsack": [("minecraft:slime_ball", 2, None), ("minecraft:green_dye", 1, 0.5)],
    "undead_revamp2:huntereye": [("minecraft:spider_eye", 1, None), ("minecraft:ender_pearl", 1, 0.15)],
}


def build(g):
    for kind, table, time in (("crushing", CRUSH, 200), ("splashing", WASH, None)):
        for item, out in table.items():
            ns, path = item.split(":")
            if not g.has(ns):
                continue
            g.need(item, *[o[0] for o in out])
            r = {"type": f"create:{kind}", "ingredients": [g.I(item)], "results": [g.res(*o) for o in out]}
            if time:
                r["processing_time"] = time
            g.write(f"convergence:{kind}/{path}", r)
    if g.has("undead_revamp2"):
        # Bostrox behaves like the other modded metals: tagged, crushable, and worth Block XP.
        g.need("undead_revamp2:bostroxore", "undead_revamp2:rawbostrox", "undead_revamp2:bostroxingot")
        g.tag("item", "c:ores/bostrox", ["undead_revamp2:bostroxore"])
        g.tag("block", "c:ores", ["undead_revamp2:bostroxore"])
        g.tag("item", "c:raw_materials/bostrox", ["undead_revamp2:rawbostrox"])
        g.tag("item", "c:ingots/bostrox", ["undead_revamp2:bostroxingot"])
        g.write("convergence:crushing/raw_bostrox", {"type": "create:crushing", "processing_time": 350,
            "ingredients": [g.I("undead_revamp2:rawbostrox")],
            "results": [g.res("undead_revamp2:bostroxingot"), g.res("undead_revamp2:bostroxingot", 1, 0.5),
                        g.res("create:experience_nugget", 1, 0.75)]})
    if g.has("wan_ancient_beasts"):
        # Ancient meat and toxlacanth work in every recipe that takes generic meat or fish.
        for tag, item in (("raw_meat", "raw_ancient_meat"), ("cooked_meat", "cooked_ancient_meat"),
                          ("raw_fish", "toxlacanth"), ("cooked_fish", "cooked_toxlacanth")):
            g.need(f"wan_ancient_beasts:{item}")
            g.tag("item", f"c:foods/{tag}", [f"wan_ancient_beasts:{item}"])
