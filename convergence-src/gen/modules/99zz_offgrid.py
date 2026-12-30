"""Offgrid: panes, bars, fences and walls go into every block of the tag offgrid:blockloggable, which takes the game's own lists of slabs and
stairs. These slabs and stairs were left off those lists by their mods."""
REQUIRES = ["offgrid"]
MISSING = {
    "cataclysm": ["stone_tile_slab"],
    "legendary_monsters": [f"{b}_{s}" for b in ("ancient_dripstone_brick", "ancient_dripstone_tile", "cobbled_enderstone", "enderstone_brick", "enderstone", "smooth_enderstone")
                           for s in ("slab", "stairs")],
    "natures_spirit": ["xeric_thatch_slab", "xeric_thatch_stairs"],
    "wan_ancient_beasts": ["straw_slab", "straw_stairs"],
}


def build(g):
    g.tag("block", "offgrid:blockloggable", [f"{m}:{b}" for m, l in MISSING.items() if g.has(m) for b in l])
