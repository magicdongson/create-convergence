"""Every Cataclysm eye is built in a Create Mechanical Crafter from fossil, arcane and electric parts."""
REQUIRES = ["cataclysm", "create", "ec_ad", "irons_spellbooks", "createaddition", "subterrous", "aeronautics", "betterend", "betternether", "thaumaturge"]
EYES = {
    "desert_eye": (["SAS", "GEG", "SPS"], {"S": "minecraft:chiseled_sandstone", "A": "#c:gems/amber", "G": "#c:ingots/electrum", "E": "minecraft:ender_eye", "P": "create:precision_mechanism"}),
    "abyss_eye": (["CRC", "LEL", "CRC"], {"C": "minecraft:crying_obsidian", "R": "ec_ad:coral_rib", "L": "cataclysm:lacrima", "E": "minecraft:ender_eye"}),
    "mech_eye": (["RCR", "PEP", "RWR"], {"R": "minecraft:redstone_block", "C": "createaddition:capacitor", "P": "create:precision_mechanism", "E": "minecraft:ender_eye", "W": "subterrous:wolfram_ingot"}),
    "storm_eye": (["PZP", "RER", "PCP"], {"P": "minecraft:prismarine_shard", "Z": "irons_spellbooks:energized_core", "R": "ec_ad:coral_rib", "E": "minecraft:ender_eye", "C": "minecraft:prismarine_crystals"}),
    "cursed_eye": (["GBG", "TET", "GAG"], {"G": "#c:ingots/gold", "B": "cataclysm:black_steel_ingot", "T": "ec_ad:raptor_talon", "E": "minecraft:ender_eye", "A": "irons_spellbooks:arcane_ingot"}),
    "flame_eye": (["BHB", "NEN", "SFS"], {"B": "minecraft:blaze_powder", "H": "ec_ad:obsidian_horn", "N": "minecraft:netherite_scrap", "E": "minecraft:ender_eye", "S": "#c:gems/ruby", "F": "irons_spellbooks:fire_rune"}),
    "monstrous_eye": (["MHM", "NEN", "MWM"], {"M": "minecraft:magma_block", "H": "ec_ad:obsidian_horn", "N": "minecraft:netherite_scrap", "E": "minecraft:ender_eye", "W": "cataclysm:witherite_ingot"}),
    "void_eye": (["PSP", "CEC", "TLT"], {"T": "thaumaturge:ingot_void", "P": "minecraft:purpur_block", "S": "minecraft:shulker_shell", "C": "ec_ad:chorus_fossil", "E": "minecraft:ender_eye", "L": "aeronautics:levitite"}),
}


def build(g):
    for eye, (pat, key) in EYES.items():
        g.orig(f"cataclysm:{eye}")
        g.write(f"cataclysm:{eye}", g.mech(pat, key, f"cataclysm:{eye}"))
