"""Subterrous wolfram becomes Create's precision metal (the Brass Age gate)."""
REQUIRES = ["create", "subterrous"]


def build(g):
    r = g.res
    g.write("convergence:crushing/raw_wolfram", {"type": "create:crushing", "processing_time": 300,
        "ingredients": [g.I("subterrous:raw_wolfram")],
        "results": [r("subterrous:wolfram_nugget", 9), r("subterrous:wolfram_nugget", 3, 0.5), r("create:experience_nugget", 1, 0.75)]})
    g.write("convergence:crushing/wolfram_ore", {"type": "create:crushing", "processing_time": 350,
        "ingredients": [g.I("subterrous:wolfram_ore")],
        "results": [r("subterrous:raw_wolfram"), r("subterrous:raw_wolfram", 1, 0.75), r("create:experience_nugget", 1, 0.75), r("minecraft:cobblestone", 1, 0.125)]})
    g.write("convergence:crushing/deepslate_wolfram_ore", {"type": "create:crushing", "processing_time": 450,
        "ingredients": [g.I("subterrous:deepslate_wolfram_ore")],
        "results": [r("subterrous:raw_wolfram", 2), r("subterrous:raw_wolfram", 1, 0.25), r("create:experience_nugget", 1, 0.75), r("minecraft:cobbled_deepslate", 1, 0.125)]})
    if g.has("createaddition"):
        g.write("convergence:rolling/wolfram_rod", {"type": "createaddition:rolling",
            "ingredients": [g.I("subterrous:wolfram_ingot")], "results": [r("subterrous:wolfram_rod", 4)]})
        rod = g.mechify(g.orig("subterrous:wolfram_rod"))
        rod["result"]["count"] = 1  # by hand 3 rods an ingot, rolled 4
        g.write("subterrous:wolfram_rod", rod)
    p = g.orig("create:sequenced_assembly/precision_mechanism")
    step = p["sequence"][2]
    assert step["ingredients"][1] == {"tag": "c:nuggets/iron"}, step
    step["ingredients"][1] = g.I("subterrous:wolfram_nugget")
    g.write("create:sequenced_assembly/precision_mechanism", p)
    # Wolfram gear matches netherite (20 armor, toughness 3, sword 8), so it waits for the Brass Age:
    # every piece takes Precision Mechanisms (two in the chestplate and leggings).
    gear = {"helmet": ["###", "#P#"], "chestplate": ["#P#", "###", "###", " P "], "leggings": ["###", "#P#", "#P#"],
            "boots": ["#P#", "# #"], "sword": ["#", "#", "P", "@"], "axe": ["##", "#@", "P@"], "pickaxe": ["###", "P@ ", " @ "]}
    for piece, pattern in gear.items():
        rid = f"subterrous:wolfram_{piece}"
        r = g.mechify(g.orig(rid))
        w = max(len(x) for x in pattern)
        r["pattern"] = [x.ljust(w) for x in pattern]
        r["key"]["P"] = g.I("create:precision_mechanism")
        assert set("".join(pattern)) - {" "} <= set(r["key"]), (rid, r["key"])
        g.write(rid, r)
