"""Waystones are made on Create's mechanical crafter with one material from each of three magic mods, in place of the
crafting table. Pattern kept from the original: the stone variant on top and sides, warp stone in the middle, obsidian
at the base; the magic materials take the side and base-centre slots."""
REQUIRES = ["waystones", "create", "ars_nouveau", "irons_spellbooks", "thaumaturge"]
MAGIC = {"A": {"item": "ars_nouveau:source_gem"}, "B": {"item": "irons_spellbooks:arcane_essence"},
         "T": {"item": "thaumaturge:salis_mundus"}}


def build(g):
    g.need(*[v["item"] for v in MAGIC.values()])
    n = 0
    for rid in sorted(g.orig_index):
        if not rid.startswith("waystones:") or not rid.split(":")[1].endswith("waystone"):
            continue
        r = g.orig(rid)
        if r.get("type") != "minecraft:crafting_shaped" or r["key"].get("W", {}).get("item") != "waystones:warp_stone":
            continue
        key = {"S": r["key"]["S"], "W": r["key"]["W"], "O": r["key"]["O"], **MAGIC}
        g.write(rid, {"type": "create:mechanical_crafting", "accept_mirrored": True,
                      "pattern": [" S ", "AWB", "OTO"], "key": key, "result": r["result"]})
        n += 1
    assert n >= 8, n
