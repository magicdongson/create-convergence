"""Ores Create could not crush: Nature's Spirit chert ores and Archie's amber ore."""
REQUIRES = ["create"]


def build(g):
    if g.has("natures_spirit"):
        for ore in ("coal", "copper", "diamond", "emerald", "gold", "iron", "lapis", "redstone"):
            r = g.orig(f"create:crushing/{ore}_ore")  # same yield as the stone ore, chert instead of cobblestone
            r["ingredients"] = [g.I(f"natures_spirit:chert_{ore}_ore")]
            for x in r["results"]:
                if x["id"] == "minecraft:cobblestone":
                    x["id"] = "natures_spirit:chert"
            g.write(f"convergence:crushing/chert_{ore}_ore", r)
    if g.has("ec_ad"):
        g.write("convergence:crushing/fossil_amber_ore", {"type": "create:crushing", "processing_time": 300,
            "ingredients": [g.I("ec_ad:amber_ore")],
            "results": [g.res("ec_ad:amber", 2), g.res("ec_ad:amber", 1, 0.75), g.res("create:experience_nugget", 1, 0.75),
                        g.res("minecraft:cobblestone", 1, 0.125)]})
