# Create: Convergence (this instance)

## Installed
- mods/convergence-1.0.0.jar: data-only progression (73 recipes and tags). It loads after every mod it changes.
- config/ftbquests/quests/: quest book, 11 chapters and 107 quests (open it with the FTB Quests book or the inventory button).
- mods/blockxp.jar: XP for breaking blocks. Edit config/blockxp.json, then run /blockxp reload. /blockxp check shows the block you're looking at.
- mods/flavorbuffs.jar: foods give effects that fit what they are. Edit config/flavorbuffs.json, then run /flavorbuffs reload. The effects show in food tooltips.
- mods/create_wizardry, ftb-quests/library/teams (copied from ATM10).

## Progression gates
- Precision Mechanism needs a wolfram nugget.
- C&A motors and alternators need wolfram rods. The Tesla Coil needs an Energized Core.
- Electrum = 2 gold + crushed mithril, mixed with heat.
- Arcane Anvil, Scroll Forge and Alchemist Cauldron need Create parts.
- Gyroscopic Mechanism needs arcane essence. Levitite needs amber.
- Fossil armor is crafted from wolfram armor.
- The 8 Cataclysm eyes are made in a Mechanical Crafter.
- Each school orb needs a boss or beast trophy.
- Creative Blaze Cake (5x5 mechanical craft) leads to the creative motor, energy, tank and crate.

## Rebuild sources
Generators and mod sources are in convergence-src/: gen_data.py, conv/gen_quests.py, conv/validate.py, tools/build.sh.
FTB Quests 2101.1.42 reads lang from quests/lang/en_us.snbt (one file).
