"""Gear for the pack's alloys (Alloy Gear mod, stats in alloygear/res/alloygear_materials.json), each made the way its
metal's home mod works: bronze from pressed Alloyed sheets at a crafting table, brass on a Mechanical Crafter with shaft
handles (Brass Age), constantan from Immersive Engineering plates with treated-wood handles. Oreganized's silver gear,
which only came from loot, can be crafted from silver plates too."""
import json, os
REQUIRES = ["alloygear", "create", "alloyed", "immersiveengineering"]
SPEC = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "alloygear", "res", "alloygear_materials.json")

TOOLS = {"sword": ["P", "P", "H"], "pickaxe": ["PPP", " H ", " H "], "axe": ["PP", "PH", " H"], "shovel": ["P", "H", "H"], "hoe": ["PP", " H", " H"]}
ARMOR = {"helmet": ["PPP", "P P"], "chestplate": ["P P", "PPP", "PPP"], "leggings": ["PPP", "P P", "P P"], "boots": ["P P", "P P"]}
# alloy -> (plate tag, handle, machine)
HOW = {"bronze": ("#c:plates/bronze", "#c:rods/wooden", "table"),
       "brass": ("#c:plates/brass", "create:shaft", "mech"),
       "constantan": ("#c:plates/constantan", "#c:rods/treated_wood", "table")}


def build(g):
    spec = json.load(open(SPEC, encoding="utf-8"))["materials"]
    assert {m["id"] for m in spec} == set(HOW), "alloygear_materials.json and HOW disagree"

    def make(rid, pattern, key, result, machine):
        r = g.shaped(pattern, key, result) if machine == "table" else g.mech(pattern, key, result)
        r["category"] = "equipment"
        g.write(rid, r)

    for m in spec:
        plate, handle, machine = HOW[m["id"]]
        for piece, pattern in {**TOOLS, **ARMOR}.items():
            item = f"alloygear:{m['id']}_{piece}"
            g.need(item)
            key = {"P": plate, "H": handle} if piece in TOOLS else {"P": plate}
            make(f"convergence:alloygear/{m['id']}_{piece}", pattern, key, item, machine)

    if g.has("oreganized"):  # loot-only before; iron-tier gear with Oreganized's own undead perks
        for piece, pattern in {**TOOLS, **ARMOR}.items():
            item = f"oreganized:silver_{piece}"
            g.need(item)
            key = {"P": "#c:plates/silver", "H": "#c:rods/wooden"} if piece in TOOLS else {"P": "#c:plates/silver"}
            make(f"convergence:oreganized/silver_{piece}", pattern, key, item, "table")
