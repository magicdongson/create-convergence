"""Create Weaponry (create_wt): molten metal cast into heads with a Spout, so its weapons and the vanilla tools it takes
over come from the pack's own metals (steel = Immersive Engineering's, by tag) and Create's machines. Materials from
mods this pack does not have (Ad Astra's calorite and desh; Blue Skies' gems already switch themselves off) leave the
recipes and JEI, and so do its recipes for absent mods. Cataclysm Weaponery's ignitium tools and Legendary Monsters'
boss gear already need the boss drops (Ignis' ignitium, the Obliterator's portal shard), so they stay as they are."""
import json, re
REQUIRES = ["create_wt", "create"]
W = "create_wt:"
ABSENT = ("calorite", "desh")  # no mod_loaded condition on these, unlike the Blue Skies ones


def build(g):
    hide = set()
    for rid in sorted(g.orig_index):
        if not rid.startswith(W) or rid in g.written:
            continue
        r = g.orig(rid)
        if r.get("neoforge:conditions") == [{"type": "neoforge:false"}]:
            continue
        s = json.dumps(r)
        conds = {c.get("modid") for c in r.get("neoforge:conditions", []) if c.get("type") == "neoforge:mod_loaded"}
        missing = [m for m in g.mods_in(r) if m not in g.loaded and m not in conds]
        if any(re.search(rf"[:_/]{a}[_\"]", s) for a in ABSENT) or missing:
            g.disable(rid)
    for i in g.items:
        if i.startswith(W) and any(re.search(rf"(^|_){a}(_|$)", i.split(":")[1]) for a in ABSENT + ("aquite", "charoite", "diopside", "horizonite", "pyrope")):
            hide.add(i)
    g.tag("item", "c:hidden_from_recipe_viewers", sorted(hide))
