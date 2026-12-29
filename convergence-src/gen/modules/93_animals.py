"""Animals in every modded surface biome. Naturalist finds its homes through shared climate tags plus lists that mostly name
Biomes O' Plenty and Terralith, so about twenty Nature's Spirit biomes got nothing. Each biome below joins the animals that
live in the closest vanilla one. Naturalist's own cold and hot blacklists still apply on top."""
REQUIRES = ["naturalist", "natures_spirit"]
NS = "natures_spirit:"

HOMES = {
    # grass plains with big animals
    "oak_savanna wooded_drylands": "elephant giraffe hippo lion rhino zebra ostrich vulture boar finch cardinal lizard rattlesnake komodo_dragon snail",
    # hot and wet
    "tropical_woods sparse_tropical_woods": "tiger capybara piranha jungle_scorpion coral_snake komodo_dragon hippo tortoise lizard snake butterfly snail",
    "tropical_basin bamboo_wetlands": "capybara hippo jungle_scorpion piranha",
    "marsh wisteria_forest": "capybara",
    # warm flower fields
    "carnation_fields cypress_fields lavender_fields": "butterfly firefly hedgehog mole rat robin finch sparrow snail snake duck deer",
    # mild and autumn fields
    "heather_fields marigold_meadows golden_wilds": "butterfly firefly hedgehog mole rat robin sparrow snail snake deer turkey boar",
    "alpine_clearings prairie": "hedgehog deer turkey",
    "floral_ridges blooming_highlands white_cliffs": "butterfly hedgehog robin sparrow",
    # dry scrub
    "shrubland flowering_shrubland chaparral": "butterfly hedgehog boar finch lizard mole rat robin sparrow snail snake",
    "cedar_thicket woody_highlands": "boar deer finch cardinal lizard rattlesnake vulture snail",
    "xeric_plains arid_highlands shrubby_highlands": "rattlesnake lizard tortoise vulture desert_scorpion cardinal",
    # deserts
    "drylands": "rattlesnake lizard tortoise vulture cardinal desert_scorpion komodo_dragon",
    "scorched_dunes lively_dunes blooming_dunes": "desert_scorpion komodo_dragon",
    # cool forests
    "aspen_forest maple_woodlands fir_forest redwood_forest coniferous_covert": "turkey hedgehog",
    "sugi_forest blooming_sugi_forest windswept_sugi_forest": "bear black_bear deer boar butterfly finch firefly mole rat robin snail snake turkey hedgehog",
    # snow
    "snowy_fir_forest snowy_redwood_forest boreal_taiga": "bear black_bear deer turkey bluejay",
    "tundra snowy_fir_forest sleeted_slopes": "mammoth bluejay",
}
OTHER = {"thaumaturge:magical_forest": "hedgehog turkey", "ars_nouveau:archwood_forest": "hedgehog turkey",
         "thaumaturge:tainted_lands": "rat snake", "streamsreflowing:stream": "dragonfly"}
# Icy's Better Horses skips these open grasslands
HORSES = {"oak_savanna": "mustang quarter arabian", "wooded_drylands": "mustang quarter", "cypress_fields": "andalusian arabian",
          "golden_wilds": "morgan thoroughbred", "chaparral": "mustang appaloosa", "xeric_plains": "mustang arabian"}

BANDITS = {"armor_chance": 0.4, "leather_weight": 40, "iron_weight": 20, "gold_weight": 12, "diamond_weight": 3, "ring_radius": 3.5,
           "hat_drop_chance": 0.05, "charge_cooldown": 160, "raid_first_wave": 2, "raid_leader_chance": 0.3}  # the mod's own numbers


def build(g):
    for biomes, animals in HOMES.items():
        for a in animals.split():
            g.tag("worldgen/biome", f"naturalist:has_{a}", [NS + b for b in biomes.split()])
    for biome, animals in OTHER.items():
        for a in animals.split():
            g.tag("worldgen/biome", f"naturalist:has_{a}", [biome])
    if g.has("icys_better_horses"):
        for biome, breeds in HORSES.items():
            for t in ["spawns_horses_modded"] + ["spawns_modded/" + b for b in breeds.split()]:
                g.tag("worldgen/biome", "icys-better-horses:" + t, [NS + biome])
        # its bandits ride down half of all pillager patrols from day 5 on: one in five is enough, and one of them per raid wave
        n = "data/icys-better-horses/better_horses/ability/bandits.json"
        g.file(n, {**BANDITS, "patrol_chance": 0.2, "raid_bandits_per_wave": 1})
