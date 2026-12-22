"""Fossil armor is an upgrade of the matching wolfram piece."""
REQUIRES = ["ec_ad", "subterrous"]
SHAPES = {"helmet": ["OOO", "OWO"], "chestplate": ["OWO", "OOO", "OOO"], "leggings": ["OOO", "OWO", "O O"], "boots": ["OWO", "O O"]}


def build(g):
    for dino in ["therimoss", "lushsaur", "coralosaur", "sculksaur", "obsidiceratops", "chorusoatl"]:
        for piece, pat in SHAPES.items():
            rid = f"ec_ad:{dino}_{piece}"
            r = g.orig(rid)
            assert list(r["key"]) == ["O"], (rid, r["key"])
            r["pattern"] = pat
            r["key"]["W"] = g.I(f"subterrous:wolfram_{piece}")
            g.write(rid, g.mechify(r))  # wolfram armor upgrade: Mechanical Crafter
