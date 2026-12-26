"""A cooling or warming coat comes three at a time: level 2 takes three of level 1 and level 3 three of level 2, so one
craft feeds the next. Thermal coats, one of each, stay at one. Runs after the module that builds level 3 in Mechanical Crafters."""
REQUIRES = ["legendarysurvivaloverhaul"]
COATS = [f"legendarysurvivaloverhaul:{kind}_coat_{level}" for kind in ("cooling", "heating") for level in (1, 2, 3)]


def build(g):
    for rid in COATS:
        r = g.written.get(rid) or g.orig(rid)
        assert r["result"]["id"] == rid and r["result"].get("count", 1) == 1, rid
        r = {**r, "result": {**r["result"], "count": 3}}
        if rid in g.written:
            g.written[rid] = r
            g.file("data/{}/recipe/{}.json".format(*rid.split(":")), r)
        else:
            g.write(rid, r)
    print("  three coats: 6 recipes")
