"""Gear for the pack's alloys (Alloy Gear mod, stats in alloygear/res/alloygear_materials.json). Armour is made the way its
metal's home mod works: bronze from pressed Alloyed sheets at a crafting table, brass on a Mechanical Crafter (Brass Age),
constantan from Immersive Engineering plates. Tool heads are cast (85f_casting), or shaped from the same plates around a
head pattern, which needs no molten metal; 85i_modular_tools puts them on handles. Oreganized's silver gear, which only
came from loot, can be made from silver plates too."""
import json, os
REQUIRES = ["alloygear", "create", "create_wt", "alloyed", "immersiveengineering"]
SPEC = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "alloygear", "res", "alloygear_materials.json")

# X: Create Weaponry's head pattern
HEADS = {"sword": ["P", "P", "X"], "pickaxe": ["PPP", " X "], "axe": ["PP", "PX"], "shovel": ["P", "X"], "hoe": ["PP", " X"]}
ARMOR = {"helmet": ["PPP", "P P"], "chestplate": ["P P", "PPP", "PPP"], "leggings": ["PPP", "P P", "P P"], "boots": ["P P", "P P"]}
# alloy -> (plate tag, head, machine)
HOW = {"bronze": ("#c:plates/bronze", "alloygear:bronze_{}_head", "table"),
       "brass": ("#c:plates/brass", "create_wt:brass_{}_head", "mech"),
       "constantan": ("#c:plates/constantan", "alloygear:constantan_{}_head", "table")}


def build(g):
    spec = json.load(open(SPEC, encoding="utf-8"))["materials"]
    assert {m["id"] for m in spec} == set(HOW), "alloygear_materials.json and HOW disagree"

    def make(rid, pattern, key, result, machine):
        r = g.shaped(pattern, key, result) if machine == "table" else g.mech(pattern, key, result)
        r["category"] = "equipment"
        g.write(rid, r)

    def gear(plate, head, armour, folder, machine):
        for tool, pattern in HEADS.items():
            item, blank = head.format(tool), f"create_wt:{tool}_head_pattern"
            g.need(item, blank)
            make(f"{folder}_{tool}_head", pattern, {"P": plate, "X": blank}, item, machine)
        for piece, pattern in ARMOR.items():
            g.need(armour.format(piece))
            make(f"{folder}_{piece}", pattern, {"P": plate}, armour.format(piece), machine)

    for m in spec:
        plate, head, machine = HOW[m["id"]]
        gear(plate, head, f"alloygear:{m['id']}_{{}}", f"convergence:alloygear/{m['id']}", machine)

    if g.has("oreganized"):  # loot-only before; iron-tier gear with Oreganized's own undead perks
        gear("#c:plates/silver", "alloygear:silver_{}_head", "oreganized:silver_{}", "convergence:oreganized/silver", "table")
