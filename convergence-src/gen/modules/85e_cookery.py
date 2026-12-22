"""Kaleidoscope Cookery next to Farmer's Delight: every Farmer's Delight recipe stays. Where both mods grow or cook the
same thing (tomato, rice, cooked rice, fried egg, dough, noodles/pasta, lettuce/cabbage leaf) the c: tags hold both, and
recipes of either mod (and the Delight add-ons) that named one mod's item take the tag, so either works. What goes:
Kaleidoscope's millstone recipes that copy Create's millstone and crushing wheels (dyes, ores, stone, string, gunpowder
from flint), and its wok recipes for vanilla meats and vegetables (they already cook in a furnace, smoker, campfire and
the Farmer's Delight skillet). Its own dishes keep their wok, pot, stockpot, steamer and teapot recipes; Flavor Buffs
scales their buffs like any other food."""
import json, re
REQUIRES = ["kaleidoscope_cookery", "farmersdelight", "create"]
KC, FD = "kaleidoscope_cookery:", "farmersdelight:"

TAGS = {"c:vegetables/tomato": [FD + "tomato"], "c:grain/rice": [FD + "rice"], "c:seeds/rice": [FD + "rice"],
        "c:foods/cooked_eggs": [FD + "fried_egg"], "c:foods/cooked_egg": [KC + "fried_egg"],
        "c:foods/dough": [KC + "raw_dough"], "c:foods/pasta": [KC + "raw_noodles"],
        "c:vegetables/lettuce": [FD + "cabbage_leaf"], "c:crops/lettuce": [FD + "cabbage_leaf"]}
# item -> tag, for ingredients of dishes (not storage crates, seeds or crop plantings)
SWAP = {FD + "tomato": "c:crops/tomato", FD + "rice": "c:grain/rice", FD + "cooked_rice": "c:foods/cooked_rice",
        FD + "fried_egg": "c:foods/cooked_eggs", KC + "tomato": "c:crops/tomato", KC + "rice": "c:grain/rice",
        KC + "cooked_rice": "c:foods/cooked_rice", KC + "flour": "c:flours/wheat"}
NOT_DISHES = re.compile(r"crate|_bag|seed|integration/|haunting/|cabbage_from_leaves|sticky_rice_cake|straw")
MILL_KEEP = {KC + "millstone/flour_from_wheat", KC + "millstone/oil_from_seeds", KC + "millstone/rice_from_rice_panicle"}


def build(g):
    for tag, items in TAGS.items():
        g.need(*items)
        g.tag("item", tag, items)
    g.untag("item", "c:eggs", [KC + "fried_egg"])  # a fried egg was an egg again: it fried twice and made dough

    def swap(o):
        if isinstance(o, dict):
            if isinstance(o.get("item"), str) and o["item"] in SWAP and len(o) == 1:
                return {"tag": SWAP[o["item"]]}
            return {k: (v if k in ("result", "results", "container") else swap(v)) for k, v in o.items()}
        if isinstance(o, list):
            return [swap(v) for v in o]
        return o

    n = 0
    for rid in sorted(g.orig_index):
        if rid in g.written or NOT_DISHES.search(rid):
            continue
        raw = g.orig_index[rid].decode("utf-8-sig", "replace")
        if not any(f'"{i}"' in raw for i in SWAP):
            continue
        r = g.orig(rid)
        new = swap(r)
        if new != r:
            g.write(rid, new)
            n += 1
    assert n > 10, n

    for rid in sorted(g.orig_index):
        if rid in g.written:
            continue
        if rid.startswith(KC + "millstone/") and rid not in MILL_KEEP:
            g.disable(rid)
        elif rid.startswith(KC + "pot/") and re.search(r"_to_", rid):
            out = g.orig(rid).get("result", {}).get("id", "")
            if out.startswith("minecraft:"):
                g.disable(rid)
