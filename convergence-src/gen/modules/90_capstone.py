"""Convergence capstone: the Creative Blaze Cake (every boss trophy) unlocks creative items."""
REQUIRES = ["create", "cataclysm", "ec_ad", "irons_spellbooks", "createaddition", "simulated", "aeronautics", "subterrous", "betterend", "create_wizardry", "upfall"]
CAKE = "create:creative_blaze_cake"


def build(g):
    g.write("convergence:mechanical_crafting/creative_blaze_cake", g.mech(
        ["AIWCB", "SLGFV", "TPKJO", "RMDEU", "HNYXZ"],
        {"A": "cataclysm:ancient_metal_ingot", "I": "cataclysm:ignitium_ingot", "W": "cataclysm:witherite_ingot",
         "C": "cataclysm:cursium_ingot", "B": "cataclysm:black_steel_ingot", "S": "cataclysm:essence_of_the_storm",
         "L": "cataclysm:abyssal_egg", "G": "cataclysm:gauntlet_of_guard", "F": "cataclysm:monstrous_horn",
         "V": "cataclysm:void_core", "T": "ec_ad:raptor_talon", "P": "create:precision_mechanism",
         "J": "upfall:kairite_gear",  # only from the Upfall, so the Upfall comes before the cake
         "K": "create:blaze_cake",
         "O": "ec_ad:obsidian_horn", "R": "ec_ad:coral_rib", "M": "irons_spellbooks:divine_soulshard",
         "D": "irons_spellbooks:upgrade_orb", "E": "irons_spellbooks:energized_core", "U": "ec_ad:chorus_fossil",
         "H": "ec_ad:lush_core", "N": "createaddition:electrum_ingot", "Y": "simulated:gyroscopic_mechanism",
         "X": "aeronautics:levitite", "Z": "subterrous:wolfram_block"}, CAKE))
    g.write("convergence:creative_motor", g.mech(["MTM", "TCT", "MTM"], {"M": "createaddition:electric_motor", "T": "createaddition:tesla_coil", "C": CAKE}, "create:creative_motor"))
    g.write("convergence:creative_energy", g.mech(["AXA", "XCX", "AXA"], {"A": "createaddition:modular_accumulator", "X": "createaddition:tesla_coil", "C": CAKE}, "createaddition:creative_energy"))
    g.write("convergence:creative_fluid_tank", g.mech(["TST", "SCS", "TST"], {"T": "create:fluid_tank", "S": "create_wizardry:mana_siphon", "C": CAKE}, "create:creative_fluid_tank"))
    g.write("convergence:creative_crate", g.mech(["VPV", "PCP", "VPV"], {"V": "create:item_vault", "P": "betterend:aeternium_ingot", "C": CAKE}, "create:creative_crate"))
