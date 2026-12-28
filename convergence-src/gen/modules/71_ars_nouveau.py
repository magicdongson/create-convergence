"""Ars Nouveau: core apparatus needs Create brass, a precision part, electrum and mithril, like Iron's stations."""
REQUIRES = ["ars_nouveau", "create", "create_wizardry"]


def build(g):
    g.replace_key("ars_nouveau:imbuement_chamber", "y", "#c:ingots/brass")
    g.replace_key("ars_nouveau:arcane_core", "y", "#c:ingots/brass")
    r = g.orig("ars_nouveau:enchanting_apparatus")
    assert r["key"]["g"] == {"tag": "c:ingots/gold"}, r["key"]
    r["key"]["d"] = g.I("create:precision_mechanism")
    r["key"]["g"] = g.I("#c:ingots/electrum")
    assert r["key"]["n"] == {"tag": "c:nuggets/gold"}, r["key"]
    r["key"]["n"] = g.I("create_wizardry:mithril_nugget")  # mithril opens the Arcane Age, the apparatus closes it
    g.write("ars_nouveau:enchanting_apparatus", r)
    # Amethyst crushing turns part of the block into source gems, but never more than its 4 shards (Ars progression via Create).
    g.write("convergence:crushing/amethyst_block_source", {"type": "create:crushing", "processing_time": 200,
        "ingredients": [g.I("minecraft:amethyst_block")],
        "results": [g.res("minecraft:amethyst_shard", 2), g.res("ars_nouveau:source_gem"), g.res("ars_nouveau:source_gem", 1, 0.5)]})
