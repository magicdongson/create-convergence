"""One kind of ring slot. Cataclysm alone brings its own type, "rings", next to Curios' "ring" that every other mod uses, so
its ring fitted nowhere else and no other ring fitted there. Its ring joins the common tag and the players' "rings" slots go.
The common type gets their two places, so nobody can wear fewer rings than before. Curios gives a ring that lay in a removed
slot back to the player when the world is loaded."""
import json, os, zipfile
REQUIRES = ["cataclysm", "curios"]
SLOTS = "data/cataclysm/curios/entities/slots.json"


def build(g):
    own, sizes = None, {"ring": 0, "rings": 0}
    for f in sorted(os.listdir(g.mods_dir)):
        if not f.endswith(".jar") or f.startswith("convergence"):
            continue
        z = zipfile.ZipFile(os.path.join(g.mods_dir, f))
        for n in z.namelist():
            if n == SLOTS:
                own = json.loads(z.read(n))
            elif "/curios/slots/" in n and n.rsplit("/", 1)[1] in ("ring.json", "rings.json"):
                k = n.rsplit("/", 1)[1][:-5]
                sizes[k] = max(sizes[k], json.loads(z.read(n)).get("size", 1))  # Curios takes the largest too
    assert own and "rings" in own["slots"] and sizes["rings"], "Cataclysm changed its ring slots, look again"
    own["slots"] = ["ring" if s == "rings" else s for s in own["slots"]]
    g.file(SLOTS, own)
    g.need("cataclysm:ring_of_grudged")
    g.tag("item", "curios:ring", ["cataclysm:ring_of_grudged"])
    g.file("data/convergence/curios/slots/ring.json", {"size": sizes["ring"] + sizes["rings"]})
