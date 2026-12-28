"""Tests a gate: take the gate item away and see whether the thing behind it can still be had.

    python gate_check.py <build folder>                    the claims of CONVERGENCE-README.md and DESIGN.md
    python gate_check.py <build folder> TARGET GATE...     one question, with the way around it

Two answers: "craft" uses recipes, mobs and natural blocks only (the Brass Colossus counts as a chest: it drops finished Create parts);
"chests" adds chest loot, structures and trades. A gate that holds only for "craft" is open to a lucky or patient explorer.
"""
import sys
import packdata, ways

FOUND = ("structure", "trade")


def made(way):
    """True for ways that are not a chest, a structure or a trader."""
    rid, kind = way[0], way[1]
    return kind not in FOUND and "brass_colossus" not in rid and not (kind == "loot" and "entities/" not in rid and "/fishing" not in rid and "piglin_bartering" not in rid)


def check(w, target, gates, first=False):
    out = {}
    for mode, ok in (("craft", made), ("chests", lambda x: True)):
        have = ways.reach(w, ok, ban=set(gates))
        out[mode] = have if target in have else None
        if first and mode == "craft" and out[mode]: return {"craft": have, "chests": have}
    return out


CLAIMS = [
    ("Precision Mechanism needs wolfram", "create:precision_mechanism", ["subterrous:wolfram_nugget"]),
    ("Precision Mechanism needs brass (Mechanical Crafter, Deployer)", "create:precision_mechanism", ["create:brass_ingot"]),
    ("Precision Mechanism needs a Blaze Burner", "create:precision_mechanism", ["create:blaze_burner"]),
    ("Brass needs a Blaze Burner", "create:brass_ingot", ["create:blaze_burner"]),
    ("Brass needs the Nether", "create:brass_ingot", ["dim:nether"]),
    ("Crushing Wheels need brass", "create:crushing_wheel", ["create:brass_ingot"]),
    ("Electric Motor needs wolfram rods", "createaddition:electric_motor", ["subterrous:wolfram_rod"]),
    ("Alternator needs wolfram rods", "createaddition:alternator", ["subterrous:wolfram_rod"]),
    ("Tesla Coil needs an Energized Core", "createaddition:tesla_coil", ["irons_spellbooks:energized_core"]),
    ("Energized Core needs the Electric Age (electrum)", "irons_spellbooks:energized_core", ["createaddition:electrum_ingot"]),
    ("Energized Core needs a machine (Mechanical Mixer)", "irons_spellbooks:energized_core", ["create:mechanical_mixer", "create:spout"]),
    ("Electrum needs mithril", "createaddition:electrum_ingot", ["create_wizardry:crushed_mithril"]),
    ("Electrum needs a Blaze Burner", "createaddition:electrum_ingot", ["create:blaze_burner"]),
    ("Mithril needs a netherite pickaxe", "irons_spellbooks:mithril_ingot", ["tier:netherite"]),
    ("Mithril needs the Nether", "irons_spellbooks:mithril_ingot", ["dim:nether"]),
    ("Arcane Anvil needs a Precision Mechanism", "irons_spellbooks:arcane_anvil", ["create:precision_mechanism"]),
    ("Scroll Forge needs brass casing", "irons_spellbooks:scroll_forge", ["create:brass_casing"]),
    ("Alchemist Cauldron needs a Fluid Tank", "irons_spellbooks:alchemist_cauldron", ["create:fluid_tank"]),
    ("Enchanting Apparatus needs a Precision Mechanism", "ars_nouveau:enchanting_apparatus", ["create:precision_mechanism"]),
    ("Imbuement Chamber needs brass", "ars_nouveau:imbuement_chamber", ["create:brass_ingot"]),
    ("Infusion Matrix needs brass or later", "thaumaturge:infusion_matrix", ["create:brass_ingot"]),
    ("Gyroscopic Mechanism needs arcane essence", "simulated:gyroscopic_mechanism", ["irons_spellbooks:arcane_essence"]),
    ("Gyroscopic Mechanism needs a Precision Mechanism", "simulated:gyroscopic_mechanism", ["create:precision_mechanism"]),
    ("Gyroscopic Mechanism needs electrum", "simulated:gyroscopic_mechanism", ["createaddition:electrum_ingot"]),
    ("Levitite needs amber", "aeronautics:levitite", ["thaumaturge:amber", "ec_ad:amber", "betterend:raw_amber", "betterend:amber_gem"]),
    ("Levitite needs the End", "aeronautics:levitite", ["dim:end"]),
    ("Levitite needs a Gyroscopic Mechanism", "aeronautics:levitite", ["simulated:gyroscopic_mechanism"]),
    ("Fossil armor needs wolfram armor", "ec_ad:lushsaur_chestplate", ["subterrous:wolfram_chestplate"]),
    ("Wolfram armor needs a Precision Mechanism", "subterrous:wolfram_chestplate", ["create:precision_mechanism"]),
    ("Bostrox armor needs a Precision Mechanism", "undead_revamp2:bostroxset_chestplate", ["create:precision_mechanism"]),
    ("Clogger armor needs netherite armor", "undead_revamp2:cloggerarmor_chestplate", ["minecraft:netherite_chestplate"]),
    ("Flaming ruby armor needs netherite", "betternether:flaming_ruby_chestplate", ["minecraft:netherite_ingot"]),
    ("Flaming ruby pickaxe needs netherite", "betternether:flaming_ruby_pickaxe", ["minecraft:netherite_ingot"]),
    ("Netherite needs ancient debris", "minecraft:netherite_ingot", ["minecraft:ancient_debris"]),
    ("Desert Eye needs a Mechanical Crafter", "cataclysm:desert_eye", ["create:mechanical_crafter"]),
    ("Harbinger needs its eye", "boss:the_harbinger", ["cataclysm:mech_eye"]),
    ("Ignis needs its eye", "boss:ignis", ["cataclysm:flame_eye"]),
    ("Leviathan needs its eye", "boss:the_leviathan", ["cataclysm:abyss_eye"]),
    ("Ancient Remnant needs its eye", "boss:ancient_remnant", ["cataclysm:desert_eye"]),
    ("Nether Star needs the Nether", "minecraft:nether_star", ["dim:nether"]),
    ("Chorus Fruit needs the End", "minecraft:chorus_fruit", ["dim:end"]),
    ("End Stone needs the End", "minecraft:end_stone", ["dim:end"]),
    ("Shulker Shells need the End", "minecraft:shulker_shell", ["dim:end"]),
    ("Elytra needs the End", "minecraft:elytra", ["dim:end"]),
    ("Iesnium needs the Nether", "occultism:iesnium_ingot", ["dim:nether"]),
    ("Dimensional Mineshaft needs a Precision Mechanism", "occultism:dimensional_mineshaft", ["create:precision_mechanism"]),
    ("Creative Blaze Cake needs every boss", "create:creative_blaze_cake", ["cataclysm:essence_of_the_storm"]),
    ("Creative Blaze Cake needs levitite", "create:creative_blaze_cake", ["aeronautics:levitite"]),
    ("Convergence Armor needs the Creative Blaze Cake", "supergear:convergence_chestplate", ["create:creative_blaze_cake"]),
    ("Convergence Armor needs the Upfall", "supergear:convergence_chestplate", ["dim:upfall"]),
    ("Convergence Armor needs the Outer Lands", "supergear:convergence_chestplate", ["dim:outer_lands"]),
    ("The Upfall needs a Nether Star", "dim:upfall", ["minecraft:nether_star"]),
    ("The Upfall needs the End", "dim:upfall", ["dim:end"]),
    ("The Upfall needs levitite", "dim:upfall", ["aeronautics:levitite"]),
    ("The End needs the Nether", "dim:end", ["dim:nether"]),
    ("The Outer Lands need infusion", "dim:outer_lands", ["thaumaturge:infusion_matrix"]),
    ("Electric Motor needs brass", "createaddition:electric_motor", ["create:brass_ingot"]),
    ("Electric Motor needs a Precision Mechanism", "createaddition:electric_motor", ["create:precision_mechanism"]),
    ("Heavy Engineering Block needs electrum", "immersiveengineering:heavy_engineering", ["createaddition:electrum_ingot"]),
    ("Steam Engine needs steel", "create:steam_engine", ["immersiveengineering:ingot_steel"]),
    ("Steel needs the blast furnace", "immersiveengineering:ingot_steel", ["immersiveengineering:blastbrick"]),
    ("Creative Motor needs a Tesla Coil", "create:creative_motor", ["createaddition:tesla_coil"]),
    ("Creative Motor needs the Creative Blaze Cake", "create:creative_motor", ["create:creative_blaze_cake"]),
    ("Heart of the Sea needs a monument or treasure", "minecraft:heart_of_the_sea", ["create:crushing_wheel"]),
    ("Aeternium needs the End", "betterend:aeternium_ingot", ["dim:end"]),
    ("Superheated mixing needs blaze cake", "betterend:aeternium_ingot", ["create:blaze_cake"]),
    ("Ignitium armor needs netherite armor", "cataclysm:ignitium_chestplate", ["minecraft:netherite_chestplate"]),
    ("Dimensional Mineshaft needs iesnium", "occultism:dimensional_mineshaft", ["occultism:iesnium_ingot"]),
    ("Arcane Ingot needs a machine", "irons_spellbooks:arcane_ingot", ["create:mechanical_mixer", "create:mechanical_press"]),
]


def main():
    w = ways.build(packdata.load(sys.argv[1]))
    if len(sys.argv) > 3:
        for mode, have in check(w, sys.argv[2], sys.argv[3:]).items():
            print(f"--- {mode}:", "gate holds" if have is None else "\n" + "\n".join(ways.trace(w, have, sys.argv[2], maxd=7)[:45]))
        return
    full = ways.reach(w)
    for text, target, gates in CLAIMS:
        if target not in full: print(f"??  {text}: {target} is not reachable at all"); continue
        r = check(w, target, gates, first=True)
        word = "HOLDS   " if r["craft"] is None and r["chests"] is None else "CHESTS  " if r["craft"] is None else "BYPASSED"
        way = "" if r["chests"] is None else w.all[(r["craft"] or r["chests"])[target]][0]
        print(f"{word} {text}" + (f"  <- {way}" if way else ""))


if __name__ == "__main__": main()
