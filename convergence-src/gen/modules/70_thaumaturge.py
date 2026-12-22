"""Thaumaturge: Create processes its ores; Create: Thaumaturgy machines stay as the arcane-tech bridge."""
REQUIRES = ["thaumaturge", "create"]


def build(g):
    r = g.res
    ores = {"cinnabar": ("thaumaturge:raw_cinnabar", 1), "amber": ("thaumaturge:amber", 2), "quartz": ("minecraft:quartz", 2)}
    for ore, (drop, n) in ores.items():
        for stone, rest in (("ore", "minecraft:cobblestone"), ("deepslate_ore", "minecraft:cobbled_deepslate")):
            other = f"create_thaumaturgy:crushing/{stone}_{ore}"  # that add-on crushes them too: replace its recipe, not double it
            g.write(other if g.exists(other) else f"convergence:crushing/thaumaturge_{stone}_{ore}", {"type": "create:crushing", "processing_time": 300,
                "ingredients": [g.I(f"thaumaturge:{stone}_{ore}")],
                "results": [r(drop, n + (stone == "deepslate_ore")), r(drop, 1, 0.75), r("create:experience_nugget", 1, 0.75), r(rest, 1, 0.125)]})
    # Cinnabar -> quicksilver in a heated basin (alternative to the Thaumaturge smelter route).
    g.write("convergence:mixing/quicksilver", {"type": "create:mixing", "heat_requirement": "heated",
        "ingredients": [g.I("thaumaturge:raw_cinnabar"), g.I("thaumaturge:raw_cinnabar")],
        "results": [r("thaumaturge:quicksilver", 2), r("thaumaturge:nugget_quicksilver", 3, 0.5)]})
    # Native clusters wash into extra nuggets like Create's crushed ores.
    for metal, nug in {"iron": "minecraft:iron_nugget", "gold": "minecraft:gold_nugget", "copper": "create:copper_nugget"}.items():
        g.write(f"convergence:splashing/thaumaturge_cluster_{metal}", {"type": "create:splashing",
            "ingredients": [g.I(f"thaumaturge:cluster_{metal}")], "results": [r(nug, 18), r(nug, 4, 0.5)]})
