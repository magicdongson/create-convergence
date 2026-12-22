"""Ars Nouveau: core apparatus needs Create brass and precision parts (Brass Age gate), like Iron's stations."""
REQUIRES = ["ars_nouveau", "create"]


def build(g):
    g.replace_key("ars_nouveau:imbuement_chamber", "y", "#c:ingots/brass")
    g.replace_key("ars_nouveau:arcane_core", "y", "#c:ingots/brass")
    g.replace_key("ars_nouveau:enchanting_apparatus", "d", "create:precision_mechanism")
    # Amethyst crushing has a chance of a source gem (Ars progression via Create).
    g.write("convergence:crushing/amethyst_block_source", {"type": "create:crushing", "processing_time": 200,
        "ingredients": [g.I("minecraft:amethyst_block")],
        "results": [g.res("minecraft:amethyst_shard", 3), g.res("ars_nouveau:source_gem", 1, 0.25)]})
