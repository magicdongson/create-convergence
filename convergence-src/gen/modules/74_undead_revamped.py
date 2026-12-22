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
