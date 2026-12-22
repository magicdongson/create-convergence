"""Kaleidoscope Cookery next to Farmer's Delight: every Farmer's Delight recipe stays. Where both mods grow or cook the
same thing (tomato, rice, cooked rice, fried egg, dough, noodles/pasta, lettuce/cabbage leaf) the c: tags hold both, and
recipes of either mod (and the Delight add-ons) that named one mod's item take the tag, so either works. What goes:
Kaleidoscope's millstone recipes that copy Create's millstone and crushing wheels (dyes, ores, stone, string, gunpowder
from flint), and its wok recipes for vanilla meats and vegetables (they already cook in a furnace, smoker, campfire and
the Farmer's Delight skillet). Its own dishes keep their wok, pot, stockpot, steamer and teapot recipes; Flavor Buffs
scales their buffs like any other food. Kaleidoscope Nether balance (balance()): no wither skulls from ribs or star dust,
no netherite scrap from gilded fragments, no millstone copies of Create milling, and every Nether dish needs a Nether
ingredient. 97b_one_kitchen then makes Kaleidoscope the only kitchen."""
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


# Kaleidoscope addons that repeat items the pack already has: both count, recipes take either
ADDON = [
         ("kaleidoscope_nether", "farmersdelight", "c:foods/ham", {"farmersdelight:ham", "kaleidoscope_nether:ham"}),
         ("kaleidoscope_nether", "mynethersdelight", "c:hides/hoglin", {"mynethersdelight:hoglin_hide", "kaleidoscope_nether:hoglin_hide"}),
         ("kaleidoscope_chinesefood", "betternether", "c:crops/eggplant", {"betternether:egg_plant", "kaleidoscope_chinesefood:eggplant"})]


def build(g):
    for a, b, tag, items in ADDON:
        if items and g.has(a, b):
            g.need(*items)
            g.tag("item", tag, sorted(items))
            for i in items:
                SWAP[i] = tag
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
    balance(g)


# ------------------------------------------------------------------ Kaleidoscope Nether and Chinese Food balance
NETHERY = re.compile(r"nether|blaze|magma|ghast|strider|hoglin|piglin|wither|soul|crimson|warped|weeping|twisting|shroomlight|"
                     r"star_dust|gilded|hot_spices|poisonous|ignitium|monstrous|quartz|basalt|blackstone|ruby|black_apple")
KN = "kaleidoscope_nether:"
KN_OFF = [KN + "wither_skeleton_skull",  # nine ribs -> a skull: about eight times the vanilla skull rate, a cheap Wither
          KN + "star_dust/skull",        # star dust turns skeleton skulls into wither skulls: one star summons more Withers
          KN + "ancient_debris",         # gilded fragments -> netherite scrap; piglins barter fragments, so gold farms made netherite
          KN + "millstone/blaze_rod",    # Create milling, Create crushing and the IE crusher already grind blaze rods
          KN + "millstone/sugar_cane"]   # Create milling already does this


def nether_ing(i):
    """True if every option of this ingredient comes from the Nether."""
    opts = i if isinstance(i, list) else [i]
    return all(NETHERY.search(o.get("item", "") + o.get("tag", "")) for o in opts if isinstance(o, dict))


def balance(g):
    if not g.has("kaleidoscope_nether"):
        return
    # Kaleidoscope Nether's dough dishes ask for #c:flour, which no mod fills: give it the pack's two flours
    g.tag("item", "c:flour", [KC + "flour", "create:wheat_flour"])

    def cur(rid):
        return g.written[rid] if rid in g.written else g.orig(rid)

    def put(rid, obj):
        if rid in g.written:
            g.written[rid] = obj
            ns, path = rid.split(":", 1)
            g.file(f"data/{ns}/recipe/{path}.json", obj)
        else:
            g.write(rid, obj)

    for rid in KN_OFF:
        if g.exists(rid) and rid not in g.written:
            g.disable(rid)
    # Kaleidoscope Nether's dishes wait for the Nether: any dish with no Nether ingredient takes a Nether spice
    # (#c:hot_spices: blaze powder or magma cream)
    n, spiced = 0, []
    for rid in sorted(g.orig_index):
        if not rid.startswith(KN) or (rid in g.written and g.written[rid] is None):
            continue
        r = cur(rid)
        if r.get("type") not in (KC + "pot", KC + "stockpot") or not str(r.get("result", {}).get("id", "")).startswith(KN):
            continue
        ings = r.get("ingredients", [])
        if any(nether_ing(i) for i in ings) or "c:crops/corn" in json.dumps(ings):  # no corn in this pack
            continue
        ings = ings[:8] + [{"tag": "c:hot_spices"}]  # a full pot swaps its last ingredient for the spice
        r = dict(r, ingredients=ings)
        put(rid, r)
        n += 1
        spiced.append(rid.split("/")[-1])
    assert n >= 5, n
    print("  Nether spice added to:", ", ".join(spiced))
