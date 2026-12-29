# Create: Convergence (this instance)

## Installed
- mods/convergence-1.0.0.jar: data-only progression (more than 3,000 recipes, plus tags, aspects and temperatures). It loads after every mod it changes.
- config/ftbquests/quests/: quest book, 50 chapters and 1,105 quests (open it with the FTB Quests book or the inventory button).
- mods/blockxp.jar: XP for breaking blocks. Edit config/blockxp.json, then run /blockxp reload. /blockxp check shows the block you're looking at.
- mods/flavorbuffs.jar: foods give effects that fit what they are. Edit config/flavorbuffs.json, then run /flavorbuffs reload. The effects show in food tooltips.
- mods/wildorchard.jar: trees rarely carry fruit. Chop it on the chopping board for slices and a seed, and grow that fruit's own tree. Slices make jams, juices, pies and dried fruit. A picked wild fruit may grow back after some days. Olives are pitted; coconuts, carrots, black apples, gildfruit, root fruit and golden, enchanted and honeyed apples are sliced and keep what is special about them. Edit config/wildorchard-common.toml.
- mods/builderlinks.jar: framed blocks of FramedBlocks around shafts, cogwheels and pipes in a Copycat Casing, and the Create wrench on panes and bars. It also joins glass in framed blocks with the glass around it (through Continuity, or Create for its own glass) and lets glass panes give framed blocks their glass. Needs Create: Copycat Casing and FramedBlocks. The framed blocks that fit are in its block tag `builderlinks:casing_frames`.
- mods/packpolish.jar: hover boxes in the look of Obscure Tooltips with a durability bar, the ore glow (masks from `convergence-src/tools/ore_glow.py`), and the changed augments of Backpacked and Augmented Backpacks.
- mods/zebras.jar: Naturalist's zebra as a breed of Icy's Better Horses. Needs both mods. `convergence-src/zebras/art.py` draws the coats.
- mods/supergear.jar: Convergence Armor, the last armor. Alt + C over a piece in the inventory opens its colors: plates, trim and glow. A dye in the crafting grid colors the plates, a water cauldron washes it. Edit supergear-server.toml.
- mods/tetheredcam.jar: freecam. F6 flies the camera up to 32 blocks away while your body stays put. The mouse wheel changes the speed. Settings: Mods > Freecam > Config.
- Death markers on the map stand on your gravestone, not where you died. `/graves` lists every grave you have not emptied yet and marks it on the map.
- Coffee: coffee bushes grow wild in jungles and savannas (new areas; traders also sell beans). Roast, grind and brew it for Speed, Haste and Quick Hands.
- Infusions: put any food or drink in the crafting grid with a reagent: redstone, glowstone, coffee, washed redstone, gold, blaze powder, packed ice, ghast tear, source gem, ender pearl, echo shard, wither rose, or blaze powder with gunpowder. Strong ones cost you something when they end. Coffee and washed redstone together are dangerous. See the quest chapter "Coffee & Infusions".
- mods/create_wizardry, ftb-quests/library/teams (copied from ATM10).

## Progression gates
- Precision Mechanism needs a wolfram nugget.
- C&A motors and alternators need wolfram rods. The Tesla Coil needs an Energized Core and two Precision Mechanisms.
- Electrum = 1 gold + 1 silver, mixed with heat, makes 2.
- Iron's Spells: every crafting recipe the pack changed also works the original way. Arcane Anvil, Scroll Forge, Alchemist Cauldron, rings, staffs and orbs can be made with Create or with Iron's own recipe.
- Gyroscopic Mechanism starts from a mithril ingot and needs arcane essence. Levitite needs amber.
- Fossil armor is crafted from wolfram armor. Wolfram and Bostrox gear need Precision Mechanisms.
- Clogger armor upgrades netherite armor; flaming ruby gear takes a netherite ingot.
- The 8 Cataclysm eyes are made in a Mechanical Crafter. The quest book orders the bosses from easiest to hardest: Harbinger, Leviathan, Ignis and Maledictus, Scylla, Ender Guardian, Ancient Remnant, Netherite Monstrosity.
- A school orb takes eight runes. With a boss or beast trophy it takes seven by hand, or four in a mixer.
- Creative Blaze Cake (5x5 mechanical craft) needs every boss trophy and a Kairite Gear from the Upfall, and leads to the creative motor, energy, tank and crate.
- Convergence Armor needs the best armor set of every big mod, plus a Creative Blaze Cake and boss trophies for each piece.

## How the mods connect
- Weather is regional (Create Atmospherics), so /weather rain shows nothing. Use /atmospherics weather rain 600 world, and /atmospherics weather reset world to undo it.
- Kitchen: Mechanical Arms load pots, stoves and cutting boards (Central Kitchen).
- Farming: roosts, contraption fishing nets and the vacuum harvester (Integrated Farming); the pack's own seeds feed chickens.
- Magic: salis mundus, arcane essence and source gems convert between Thaumaturge, Iron's and Ars. Each mod's elements work as Iron's school focuses.
- Monster drops: crush or fan-wash them into materials, or scan them for Thaumaturge aspects.
- Climate: engines, burners and nitor warm you, soul braziers cool you, and robes and fossil armor insulate you. Modded saplings follow the seasons.
- Fans: powder snow freezes, dragon's breath turns things to End materials (Dragons Plus).

## Rebuild sources
Generators and mod sources are in convergence-src/: gen/run.py, gen_quests.py, validate.py, package.py, tools/build.sh.
FTB Quests 2101.1.42 reads lang from quests/lang/en_us.snbt (one file).
