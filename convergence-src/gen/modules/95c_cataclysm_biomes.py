"""Cataclysm names one vanilla biome each for the Cursed Pyramid (desert) and the Frosted Prison (snowy plains). This
pack's overworld shares deserts and snow with Nature's Spirit, so both were very rare. The small desert and snow sites
use the same two tags and spread with them. Only new chunks are affected.
Named one by one: #c:is_desert also holds sandy rivers, #c:is_snowy also mountains and forests.
Without natures_spirit:drylands: its slopes are too steep for the pyramid."""
REQUIRES = ["cataclysm"]
HAS = "cataclysm:has_structure/"
DUNES = ["blooming_dunes", "lively_dunes", "scorched_dunes", "stratified_desert"]


def build(g):
    spirit = g.has("natures_spirit")
    if spirit:
        g.tag("worldgen/biome", HAS + "cursed_pyramid_biomes", ["natures_spirit:" + b for b in DUNES])
    g.tag("worldgen/biome", HAS + "frosted_prison_biomes", ["minecraft:ice_spikes"] + (["natures_spirit:tundra"] if spirit else []))
