"""Kaleidoscope's stockpot and wok do not take buckets, but the milk tag names a bucket next to the bottle, and the recipe viewer
showed it. Their recipes ask for the bottle. Hotcream wanted a bucket of lava; it now cooks in lava as its broth. Stops when one asks only for things the pots refuse."""
REQUIRES = ["kaleidoscope_cookery", "farmersdelight"]
POTS = ("kaleidoscope_cookery:stockpot", "kaleidoscope_cookery:pot")
MILK, BOTTLE = {"tag": "c:drinks/milk"}, {"item": "farmersdelight:milk_bottle"}
REFUSED = {f"minecraft:{b}" for b in ("bucket", "milk_bucket", "water_bucket", "lava_bucket", "powder_snow_bucket", "bowl", "glass_bottle", "bundle")}


def build(g):
    n = 0
    for rid in sorted(set(g.orig_index) | set(g.written)):
        r = g.written[rid] if rid in g.written else None
        if r is None and b"kaleidoscope_cookery:" not in g.orig_index[rid]:
            continue
        r = r if r is not None else g.orig(rid)
        if not r or r.get("type") not in POTS:
            continue
        new = r
        if {"item": "minecraft:lava_bucket"} in r["ingredients"] and "soup_base" not in r:
            new = {**r, "soup_base": "minecraft:lava", "ingredients": [i for i in r["ingredients"] if i != {"item": "minecraft:lava_bucket"}]}
        bad = [i for i in new["ingredients"] if isinstance(i, dict) and i.get("item") in REFUSED]
        if bad:
            raise SystemExit(f"{rid}: the pot does not take {bad}")
        new = {**new, "ingredients": [BOTTLE if i == MILK else i for i in new["ingredients"]]}
        if new != r:
            if rid in g.written:
                ns, path = rid.split(":", 1)
                g.written[rid] = new
                g.file(f"data/{ns}/recipe/{path}.json", new)
            else:
                g.write(rid, new)
            n += 1
    assert n, "no pot recipe uses milk any more"
    print(f"  pots without buckets: {n} recipes")
