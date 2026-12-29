"""Spectral Hammer breaks the natural ground of every mod. Its tag only named vanilla ground and what other mods put into the
vanilla stone and dirt tags, so a mountain with Terrain Slabs on top, a kaolin cliff or half of BetterEnd stopped it.
The other digging spell of Iron's Spells, Touch Dig, takes any block its harvest level allows and needs no list.

Ores stay out, vanilla and modded alike, as Iron's Spells has it: the hammer checks no harvest level and drops without a tool, so
it would mine diamond and netherite scrap from the first day. It clears the stone around a vein and leaves the vein standing.
Nothing here may need more than a stone pickaxe, for the same reason, and nothing built is listed."""
REQUIRES = ["irons_spellbooks"]
COLOURS = "black blue brown cyan gray green light_blue light_gray lime magenta orange pink purple red white yellow".split()

GROUND = {
    "minecraft": "clay snow_block dripstone_block end_stone magma_block",
    "natures_spirit": "pink_sandstone white_chalk kaolin " + " ".join(c + "_kaolin" for c in COLOURS),
    "subterrous": "arkose shale marl grus marlstone " + " ".join(c + "_marlstone" for c in COLOURS),
    "betterend": "flavolite brimstone sulphuric_rock violecite umbralith azure_jadestone sandy_jadestone virid_jadestone end_mycelium endstone_dust",
    "betternether": "netherrack_moss soul_sandstone veined_sand bleached_gloomsculk veined_gloomsculk molten_gloomsculk",
    "upfall": "duskslate pearlstone rustslate lumen_rock verdigris_moss_block",
    "legendary_monsters": "enderstone",
}
# paths and packed mud are laid by villagers
BUILT = {"terrain_slabs:path_slab", "terrain_slabs:packed_mud_slab"}


def build(g):
    tag = "irons_spellbooks:spectral_hammer_mineable"
    for ns, names in GROUND.items():
        if ns != "minecraft" and not g.has(ns):
            continue
        ids = [f"{ns}:{n}" for n in names.split()]
        g.need(*(i for i in ids if i != "betternether:veined_sand"))  # its item model has another name
        g.tag("block", tag, ids)
    if g.has("terrain_slabs"):
        slabs = sorted(i for i in g.items if i.startswith("terrain_slabs:") and i.endswith("_slab") and i not in BUILT)
        if len(slabs) < 40:
            raise SystemExit(f"only {len(slabs)} terrain slabs found: were they renamed?")
        g.tag("block", tag, slabs)
