"""The Undead Revamped: fix its asset/recipe bugs.
- models/custom/*.json are Blockbench exports with a bogus self-named "parent" (e.g. "toothmace" -> minecraft:toothmace),
  so the item/block models fail to load. Re-ship them without that parent.
- smokebombrep crafts 8 sleeping smoke bombs, which stack to 1: the recipe fails to parse. Make it 1."""
import json, os, zipfile
REQUIRES = ["undead_revamp2"]


def build(g):
    jar = next(os.path.join(g.mods_dir, f) for f in os.listdir(g.mods_dir) if f.lower().startswith("theundeadrevamped") and f.endswith(".jar"))
    z = zipfile.ZipFile(jar)
    pre = "assets/undead_revamp2/models/custom/"
    for n in z.namelist():
        if n.startswith(pre) and n.endswith(".json"):
            m = json.loads(z.read(n))
            if ":" not in m.get("parent", ":") and m.get("elements"):
                del m["parent"]
                g.file(n, m)
    r = json.loads(z.read("data/undead_revamp2/recipe/smokebombrep.json"))
    r["result"]["count"] = 1
    g.write("undead_revamp2:smokebombrep", r)
    # Bostrox: two ore in one try per chunk was never enough for a set of armor
    f = "data/undead_revamp2/worldgen/placed_feature/bostroxore.json"
    r = json.loads(z.read(f))
    n = [p for p in r["placement"] if p["type"] == "minecraft:count"]
    if n:
        n[0]["count"] = 5
    else:
        r["placement"].insert(0, {"type": "minecraft:count", "count": 5})
    g.file(f, r)
    # Clogger armor (20 armor, toughness 3.2) was golden armor plus one diamond: it now upgrades netherite armor.
    for piece, rid in (("boots", "clogbootsupgrade"), ("chestplate", "clogchestupgrade"), ("helmet", "cloghelupgrade"), ("leggings", "cloglegupgrade")):
        r = g.orig("undead_revamp2:" + rid)
        assert r["base"] == {"item": f"minecraft:golden_{piece}"}, r
        r["base"] = {"item": f"minecraft:netherite_{piece}"}
        g.write("undead_revamp2:" + rid, r)
    # Bostrox armor has 23 armor from plain ore: Mechanical Crafter and a Precision Mechanism, like wolfram.
    if g.has("create"):
        for rid, pattern in (("bostroxhel", ["aaa", "aPa"]), ("bostroxchest", ["aPa", "aaa", "aaa"]), ("bostroxboots", ["aPa", "a a"])):
            r = g.mechify(g.orig("undead_revamp2:" + rid))
            r["pattern"] = pattern
            r["key"]["P"] = g.I("create:precision_mechanism")
            g.write("undead_revamp2:" + rid, r)
