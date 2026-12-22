"""Ars Nouveau: core apparatus needs Create brass and precision parts (Brass Age gate), like Iron's stations."""
REQUIRES = ["ars_nouveau", "create"]


def build(g):
    g.replace_key("ars_nouveau:imbuement_chamber", "y", "#c:ingots/brass")
    g.replace_key("ars_nouveau:arcane_core", "y", "#c:ingots/brass")
    g.replace_key("ars_nouveau:enchanting_apparatus", "d", "create:precision_mechanism")
    # Amethyst crushing turns part of the block into source gems, but never more than its 4 shards (Ars progression via Create).
    g.write("convergence:crushing/amethyst_block_source", {"type": "create:crushing", "processing_time": 200,
        "ingredients": [g.I("minecraft:amethyst_block")],
        "results": [g.res("minecraft:amethyst_shard", 2), g.res("ars_nouveau:source_gem"), g.res("ars_nouveau:source_gem", 1, 0.5)]})
