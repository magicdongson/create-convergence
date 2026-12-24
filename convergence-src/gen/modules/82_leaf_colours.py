"""Leaves whose textures already have their real colour.

Create Atmospherics tints everything in #minecraft:leaves with seasonal foliage green, which turned silverwood and
wisteria green. Its own exclusion tag gives these blocks their colour back. Leaves with grey textures (greatwood, oak,
...) are not listed: they need the tint.
"""
REQUIRES = ["aeronauticswinds"]
COLOURED = {
    "ars_nouveau": (
        "blue_archwood_leaves green_archwood_leaves purple_archwood_leaves red_archwood_leaves "
    ),
    "natures_spirit": (
        "blue_wisteria_leaves cedar_leaves cypress_leaves fir_leaves frosty_fir_leaves frosty_larch_leaves "
        "frosty_redwood_leaves ghaf_leaves joshua_leaves olive_leaves orange_maple_leaves palo_verde_leaves "
        "part_blue_wisteria_leaves part_pink_wisteria_leaves part_purple_wisteria_leaves "
        "part_white_wisteria_leaves pink_wisteria_leaves purple_wisteria_leaves red_maple_leaves "
        "redwood_leaves saxaul_leaves white_wisteria_leaves willow_leaves wisteria_leaves yellow_aspen_leaves "
        "yellow_maple_leaves "
    ),
    "subterrous": (
        "white_azalea_leaves yellow_azalea_leaves "
    ),
    "thaumaturge": (
        "leaves_silverwood "
    ),
    "wildorchard": (
        "apple_tree_leaves cherry_tree_leaves lemon_tree_leaves orange_tree_leaves pear_tree_leaves "
        "plum_tree_leaves "
    ),
}


def build(g):
    ids = [f"{ns}:{n}" for ns, names in COLOURED.items() if g.has(ns) for n in names.split()]
    g.need(*ids)
    g.tag("block", "aeronauticswinds:seasonal_excluded", ids)
