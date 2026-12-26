"""One pot fills three bowls or bottles, like the fern teas. Kaleidoscope hands out one portion per bowl or bottle, so
nobody gets free containers. Juice made by hand or in a Create mixer follows: three clean bottles in, three juices out
(the mixer's own recipes are in 72_lso.py, Wild Orchard's jams and juices in wildorchard/data.py).
Runs after every module that writes or changes stockpot recipes."""
import re

REQUIRES = ["kaleidoscope_cookery"]
POT, LSO = "kaleidoscope_cookery:stockpot", "legendarysurvivaloverhaul:"
KEEP = {  # still one portion
    "ends_delight:food/dragon_meat_stew_block": "a whole feast already",
    "mynethersdelight:cooking/hotcream": "a bucket of cream from a bucket of lava",
    "kaleidoscope_nether:stockpot/star_stew": "one star dust",
    "kaleidoscope_nether:stockpot/corn_carrot_pork_rib_soup": "needs corn, which this pack does not have",
    "lendersdelight:maledictus_heart_stew": "one boss heart", "lendersdelight:red_coral_stew": "boss drop",
    "lendersdelight:void_custard": "boss drop",
}
# Recipes in steps of one to nine portions (rice_1, tea_egg_count_4) and skewers dipped in syrup, one for one
SERIES = re.compile(r"_\d+$")
JUICES = [LSO + f"{n}_juice" for n in ("apple", "beetroot", "cactus", "carrot", "chorus_fruit", "glistering_melon", "glow_berries",
                                       "golden_carrot", "pumpkin", "sweet_berries")]  # not golden apples: three would copy their blessing


def build(g):
    def put(rid, obj):
        if rid in g.written:
            ns, path = rid.split(":", 1)
            g.written[rid] = obj
            g.file(f"data/{ns}/recipe/{path}.json", obj)
        else:
            g.write(rid, obj)

    pots = 0
    for rid in sorted(set(g.orig_index) | set(g.written)):
        if rid.startswith("wildorchard:") or rid in KEEP or SERIES.search(rid) or (rid in g.written and not g.written[rid]):
            continue
        r = g.written.get(rid) or g.orig(rid)
        if r.get("type") != POT or r["result"].get("count", 1) != 1 or len(r["ingredients"]) < 2:
            continue
        put(rid, {**r, "result": {**r["result"], "count": 3}})
        pots += 1
    assert pots > 80, pots
    juices = 0
    for rid, bottle in [(j, LSO + "purified_water_bottle") for j in JUICES] + [("farmersdelight:melon_juice", "minecraft:glass_bottle")]:
        if not g.exists(rid):
            continue
        r = g.written.get(rid) or g.orig(rid)
        if r.get("type") != "minecraft:crafting_shapeless":
            continue
        assert r["ingredients"].count({"item": bottle}) == 1, rid
        put(rid, {**r, "ingredients": r["ingredients"] + [{"item": bottle}] * 2, "result": {**r["result"], "count": 3}})
        juices += 1
    print(f"  three portions: {pots} stockpot recipes, {juices} juices")
