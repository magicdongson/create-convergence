"""Combined weapons and accessories (own mod combine): Create's Mechanical Crafters join the pack's unique weapons step by step.
The items, their parts and their materials stand in combine/res/combine_fusions.json, which the mod itself reads too.
A slot may take one of several parts. The crafter hands enchantments, upgrades and parts on (CrafterMixin in the mod)."""
import json, os
REQUIRES = ["combine", "create", "curios"]
HERE = os.path.dirname(os.path.abspath(__file__))
DATA = json.load(open(os.path.join(HERE, "..", "..", "combine", "res", "combine_fusions.json"), encoding="utf-8"))

# M metal, G second material, X heart, a to g the parts. Later steps take a larger wall of crafters
SMALL = {3: ["MaM", "bXc", "MGM"], 4: ["GaG", "bXc", "MdM"]}
LARGE = {2: [" MGM ", "MaXbM", " MGM "], 3: ["GMaMG", "MbXcM", "GMMMG"], 4: ["GMaMG", "bMXMc", "GMdMG"], 5: ["GMaMG", "bMXMc", "GdMeG"],
         7: ["MGaGM", "GbMcG", "dMXMe", "GfMgG", "MGMGM"]}


def pattern(o):
    return (SMALL if o["step"] == 1 else LARGE)[len(o["slots"])]


def build(g):
    for o in DATA["weapons"] + DATA["curios"]:
        mine = "combine:" + o["id"]
        parts = {"abcdefg"[i]: s for i, s in enumerate(o["slots"])}
        g.need(mine, o["metal"], o["extra"], o["heart"], *(i for s in o["slots"] for i in s))
        r = g.mech(pattern(o), {"M": o["metal"], "G": o["extra"], "X": o["heart"]}, mine)
        for k, s in parts.items():
            r["key"][k] = g.I(s[0]) if len(s) == 1 else [g.I(i) for i in s]
        g.write(f"convergence:combine/{o['id']}", r)
