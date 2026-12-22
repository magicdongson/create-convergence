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
