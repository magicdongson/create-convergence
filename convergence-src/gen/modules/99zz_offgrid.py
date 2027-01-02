"""Offgrid: panes, bars, fences and walls go into every block of the tag offgrid:blockloggable, which takes the game's own lists of slabs and
stairs. These slabs and stairs were left off those lists by their mods.
NEVER: Offgrid cannot tell how these hang on their block and refuses them everywhere, so it has to leave them alone. Of all block items in the
pack only these two (nexustest B7Funnels, part every). Funnels are another matter: worldrules, OffgridCrowdsMixin."""
REQUIRES = ["offgrid"]
MISSING = {
    "cataclysm": ["stone_tile_slab"],
    "legendary_monsters": [f"{b}_{s}" for b in ("ancient_dripstone_brick", "ancient_dripstone_tile", "cobbled_enderstone", "enderstone_brick", "enderstone", "smooth_enderstone")
                           for s in ("slab", "stairs")],
    "natures_spirit": ["xeric_thatch_slab", "xeric_thatch_stairs"],
    "wan_ancient_beasts": ["straw_slab", "straw_stairs"],
}
NEVER = ["create:redstone_link", "create_thaumaturgy:funnel_mirror"]


def build(g):
    g.tag("block", "offgrid:blockloggable", [f"{m}:{b}" for m, l in MISSING.items() if g.has(m) for b in l])
    g.tag("block", "offgrid:never_offgrid", [b for b in NEVER if g.has(b.split(":")[0])])
