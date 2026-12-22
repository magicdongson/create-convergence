"""Legendary Monsters lairs list vanilla, Biomes O' Plenty and BWG biomes only; this pack's overworld comes from Tectonic
plus Nature's Spirit and its Nether/End from BetterNether/BetterEnd, so most lairs could not generate. Add the matching
biome-type tags (so every mod's biome of that type counts) and the BetterNether biomes. Only new chunks are affected."""
REQUIRES = ["legendary_monsters"]
HAS = "legendary_monsters:has_structure/"
TYPES = {
    "abandoned_crypt_biomes": ["#c:is_mountain"],
    "cloudy_temple_biomes": ["#c:is_mountain"],
    "ancient_stronghold_biomes": ["#minecraft:is_taiga"],
    "collapsed_kingdom_biomes": ["#c:is_plains", "#minecraft:is_forest"],
    "frostbitten_temple_biomes": ["#c:is_snowy_plains", "#c:is_icy"],
    "mossy_temple_biomes": ["#minecraft:is_jungle"],
    "ruined_pyramid_biomes": ["#c:is_desert"],
}
NETHER = {
    "lava_eater_spawn_biomes": ["magma_land", "gravel_desert", "nether_jungle"],
    "soul_fortress_remains_biomes": ["soul_plain", "old_swampland", "poor_nether_grasslands"],
    "skeletosaurus_nest_biomes": ["soul_plain"],
}


def build(g):
    for tag, vals in TYPES.items():
        g.tag("worldgen/biome", HAS + tag, vals)
    if g.has("betternether"):
        for tag, vals in NETHER.items():
            g.tag("worldgen/biome", HAS + tag, ["betternether:" + v for v in vals])
