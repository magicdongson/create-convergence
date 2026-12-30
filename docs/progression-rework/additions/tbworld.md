# Throwback: materials, world, hearts, installer

Owner: tbworld. The choices are explained in `decisions/tbworld.md`. Classes, weapons' numbers, mana, slots, portals and bosses are in tbclass's part.

| Piece | Where | Side |
|---|---|---|
| Recipes, hidden items, aspects, climate | `gen/modules/85j_throwback.py`, `hidden_items.json`, `77_aspects.py`, `78_climate.py` | in `convergence-1.0.0.jar`, both |
| World, chests, hearts, hands, events, names, looks | mod `throwbackfit` (its `res/data` and `res/assets` are plain data packs) | both |
| Getting Throwback's file | `tools/fetch_mods.py`, `setup.py`, `lock_mods.py`, `install.ps1`, `install.sh`, `mods.lock.json` | player and server owner |

Nothing in it is a copy of Throwback's files. Our data names its things by id; its recipes are read from the player's own jar when the generator runs.

## Every material

**Merged**: the pack has it already. Its recipes are gone, the item list does not show it, it does not generate, and if Throwback's code still drops one it turns into the pack's own on the ground (`Merged.java`).

| Throwback | Becomes | Why |
|---|---|---|
| Ruby, ore, block, 5 tools, 4 armor pieces | `betternether:nether_ruby` and its set | Same red gem from the same netherrack, and the user asked for it. The nether ruby stays in the Nether with BetterNether's own veins; Throwback's four extra veins a chunk are gone |
| Mahogany (13 blocks) | `natures_spirit:mahogany_*` | Same name, same red-brown wood. Its tree left the sparse jungle; the trees in the jungle caves are grown from Nature's Spirit's blocks |
| Bandage | `legendarysurvivaloverhaul:bandage` | Same purpose, and that one works with limb damage |
| Reptile meat, raw and cooked | `flavorbuffs:raw_reptile_meat`, `cooked_reptile_meat` | Same food twice. Flavor Buffs' is in the pack's dishes |

**Set apart**: looks different, so both stay, and the name says which is which.

| Throwback | Name now | Why not merged |
|---|---|---|
| Limestone and 7 forms | Ochre Limestone | Create's limestone is pale grey, this one is deep orange. Its fossil and thunderstone blocks are painted on the orange stone and would look wrong in grey |
| Polished basalt and 8 forms | Honed Basalt | Vanilla already has a "Polished Basalt" (a pillar). BetterNether's basalt bricks have another pattern and no pillar |
| Jungle rose | Jungle Rose | Two plants were both called "Jungle Spore" |

**Kept**: nothing in the pack does the same.

| Material | From | Age | Made with | Good for |
|---|---|---|---|---|
| Desert fossil, sturdy fossil, fossil bar | fossil blocks in the desert caves | II | crushing wheels (4 to 5 a block) or a pickaxe, washing by fan, press on a basin | fossil armor in the Mechanical Crafter. Ends there, like bostrox |
| Thunderstone | thunderstone ore, desert caves | II | crushing (2 to 3) or a pickaxe | Glintblade |
| Frigid scraps | frostbitten, ice cave cabins | II | drop | frigid armor. Crushing a piece gives about half back; before, any worn piece gave everything back by hand |
| Redstone geode | Redstone Golem | II | drop | redstone armor, coil, forbidden idol (with nether ruby) |
| Organic mass | eight odds and ends and milk | II | mixer | tribal armor (with Nature's Spirit's mahogany) |
| Blood gold | Hellmuncher's blood and gold | IV | heated mixer, 4 and 4 for 2 bars | tools, repeater, spear, wand, and its armor, which had **no recipe at all**. Outside its own gear: one bar and a blank rune make a Blood Rune |
| Mana crystal | lapis, amethyst | IV | Mechanical Crafter, with an arcane ingot instead of gold | more mana for ever; tbclass owns what it does |
| Life crystal | caves, rare | any | found only | one heart, see below |
| Ice shard, frigid pear, mantis eye, spores, acorn, rocks | their caves, trees | 0 to I | by hand | ammunition and small things |
| Boulder rod, billow rod, their charges | their mobs | I to II | drop | seismic blade, tidal tome, power scarf (Nether Star: Age V) |
| Ashwood (14 blocks), ember nylium, fungus, roots | basalt deltas | I | by hand, saw | a wood of its own colour in a place without trees. Works wherever any wood works |
| Niveus, ferralsol, mudstones | their caves | 0 | by hand, stonecutter; niveus and ochre limestone also crush | building |
| Bug meat, spiketail leg | their mobs | 0 | furnace, smoker, campfire | food. Cooked bug meat had no recipe |

**Hidden, no source**: 13 dungeon blocks, iron grate, 6 whisperwood blocks (for a dungeon the mod does not have yet), a test item and a joke item.

**Machines by age.** By hand in Age 0 and I: wooden, copper and iron slingshots, wooden, copper and golden wands, rocks, wizard robes, pauldron (iron sheets now). From Age II on in the Mechanical Crafter: 33 recipes, listed in `MACHINE`. Musket balls: 8 by hand, 16 by press; diamond bullets by press; armor-piercing rounds by heated press from a scrap instead of an ingot. Frostbite arrows had no recipe and got one. Stairs of honed basalt gave 1 for 6 blocks, now 4; its walls gave 2 for 1 on the stonecutter, now 1.

## The world

| What | Throwback | Now |
|---|---|---|
| Life crystal | one try on every cave floor, twice, in a third of all chunks | one try in one chunk of 12 |
| Surface chest | 1 chunk in 25 of forests, plains, savannas | 1 in 200 |
| Underground cabin | tries in 1 chunk of 6 | 1 of 60 |
| Desert cabin, ice cabin, jungle shrine | 1 of 8, on every floor | 1 of 20, one floor |
| Chest structure of the jungle caves | every 5 chunks | every 20 |

**Ores.** `underground_desert` and `underground_jungle` were not in `#minecraft:is_overworld`, so no ore of Create, Immersive Engineering, Subterrous, Iron's, Occultism, Thaumaturge or Oreganized reached them. They are now. The four rocks of the caves replaced deepslate before the ores came, and ores could not sit in them: they are in `#minecraft:deepslate_ore_replaceables` now.

**Chests.** Same finds, one of them for sure as before, less filling: no diamond tools, no golden apple, fewer diamonds and emeralds. The additions to other mods' and vanilla chests went down: Nether fortress 1 in 8 (was every chest), woodland mansion lamp 1 in 4 and hammer 1 in 6 (hammer was every chest), bastion musket 1 in 10, satchels 2 in 100 catches (was 17).
**Finds elsewhere.** `throwbackfit:swap`, a loot modifier of ours, now and then puts a find in the place of one ordinary stack, so a chest never holds more than before: shipwrecks 5%, dungeons 6%, mineshafts 3%, desert pyramids 8%, jungle temples 15%, igloos 15%, strongholds 8%, their libraries 15%, mansions 5%, End cities 4%. Six accessories had no source at all and are among them (juice, chocolate, mana brew, reagents, Eye of the Prophet, shadow rose).

**Trades.** Clerics and wandering traders sold hearts for emeralds, every day anew. Gone. The blade charm (toolsmith, first day) and the red balloon (armorer) moved to level 4.

**Mobs.** Zombies and skeletons were armed again at every loading of their chunk, whatever they held, and 15% dropped a weapon they never had. Now: only new ones with an empty hand or a plain bow, 1 in 100, and they drop it 1 time in 4. Bats of two cave biomes were listed as monsters and filled the monsters' limit; they are ambient again.

## Hearts

A life crystal does what a heart container of Legendary Survival Overhaul does: one heart, stored by that mod, inside its limit (`Maximum Additional Health`, 20 = ten hearts), reset by the same rules. A crystal that would go over the limit is not used up. The item shows that mod's model by naming it as parent. If the health overhaul is switched off in its config, Throwback's own rule holds.

## Installer

`mods.lock.json` has an entry with `"manual": true`: no download address, only the page. `fetch_mods.py` gets everything else first, then opens the page, says what to do and waits up to 15 minutes. It looks in the downloads folder (Windows: the folder's real place, also on another drive; Linux: the desktop's own name for it) and in `minecraft/mods`, by size and SHA-1, so `name (1).jar` is found. The file is copied, the player's download stays. Another version or a half download is named. Missing at the end: a clear sentence, the rest of the setup is done anyway, and the same command finishes it later.

If the file is still missing, the game stops on NeoForge's own screen: `throwbackfit` requires Throwback and gives the reason and the page.

**Server:** `python3 tools/fetch_mods.py --manual-into SERVER/mods [FILE]`. Throwback and `throwbackfit.jar` are needed on both sides. A server zip that others can download must not contain Throwback's file.

**New version of Throwback:** put it into `minecraft/mods`, run `tools/lock_mods.py --manual FILE.jar https://www.curseforge.com/minecraft/mc-mods/throwback/files/all`, then the tests below.

## Tests

Small games on 2026-12-29, without and with our changes:

| Measured | Throwback alone | Now |
|---|---|---|
| Zombies with a Throwback weapon, of 4000 | 14.9% | 1.0% |
| Skeletons, strays, wither skeletons | 12.0%, 11.8%, 11.4% | 1.0%, 1.0%, 0% |
| Skeletons that lose their bow when the chunk loads | 223 of 2000 | 0 |
| Its seven events, 1000 entities | 0.216 ms a tick | 0.136 ms |
| Items in a surface, underground chest | 30.0, 42.4 | 11.0, 13.8 |
| Desert cabin, ice cabin, jungle chest | 48.4, 24.7, 15.6 | 19.2, 20.8, 10.2 |

The installer: `tools/test_by_hand.py`, 14 checks on Windows, 15 on Linux. Recipes, hearts, trades, cave biomes and ores need the whole pack: `TbWorld --part rules` and `--part survey,look/9`.
