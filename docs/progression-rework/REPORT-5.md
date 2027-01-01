# Fifth brief: what was done

State of 31 December 2026. The brief is in `BRIEF-5.md`, every choice with its reason in `decisions/v7-fifth.md`, what players read in `CHANGELOG.md`. All but StructBlend was published, put on the PC and on the server on 31 December, 16:33; StructBlend followed the same evening.

**Words used here.** *Tested*: seen or measured in a running game on the test box. *Partly*: some of it. *Not verified*: built, but nobody has seen it work.

| # | Asked for | State |
|---|---|---|
| 1 | Voxy SeedGen, with Diorama | Tested in a single-player world and on a server |
| 2 | StructBlend | Done, published in the evening after the rest |
| 3 | Backpack augments | Tested |
| 4 | Chains on locked slots | Tested |
| 5 | Summon bar under Jade | Tested |
| 6 | Workstations in the look of Nexus | Tested for 23; four windows not opened |
| 7 | Pulling recipe lists | Tested |
| 8 | Own pets and spells | Tested |
| 9 | Wolfram Nugget quest | Done, looked at as a picture, not opened in the game |
| 10 | Clogger in explored land | Tested |
| 11 | Plainer 3D food | Tested |
| 12 | Missing blast pictures | Tested, but for the black hole and the smoke, which nobody has seen in the game |
| 13 | 3D resource pack | Tested |
| 14 | Wolfram mines mithril | Tested, also on a server |
| 15 | Mining power | Tested |
| 16 | Weather and sky events with shaders | **Partly.** The table in section 4 has each one |
| 17 | Boss waypoints and chat | Tested, also on a server |
| 18 | Molten alloys in a Basin | Tested |
| 19 | Everfull Urn and canteens | Tested, also on a server |
| 20 | Regression and report | Sections 9 and 10 |

## 1. Backpack augments: the audit

All 20 augments, with the changes earlier updates had made. There are no recipes: augments are picked in the bays of a backpack, and bays are opened as before.

| Augment | What it did | Problem or overlap | Decision | Now |
|---|---|---|---|---|
| Funnelling | What is picked up goes into the backpack, with a filter | None; the base for others | Keep | - |
| Lootbound | Drops of mining and killing go into the backpack | None since it works alone | Keep | - |
| Hopper Bridge | Hoppers reach the worn backpack | None; Create has nothing for a worn backpack | Keep | - |
| Immortal | Totems in the backpack work | None; has a cooldown | Keep | - |
| Lightweaver | Places torches | None; lamps on belts place nothing | Keep | - |
| Quiverlink | Arrows out of the backpack | None; guns do it by themselves, bows do not | Keep | - |
| Reforge | Experience repairs what is in the backpack | None since it also works without Mending | Keep | - |
| Imbued Hide | Backpack does not burn | Weak alone, but gives 2 points of thermal resistance since an earlier update | Keep | - |
| Seedflow | Sows seeds around the player | None; Create's machines stand still | Keep | - |
| Recall | At death the backpack goes to its shelf | Close to graves, but it keeps the backpack safe from others | Keep | - |
| Restock (`crafting`) | Next stack into the hand | None; was a second crafting grid, which Nexus has | Keep | - |
| Waterskin (`stealing`) | Drinks from the backpack | None; was an alarm nobody needed | Keep | - |
| Walkthrough (`recovery`) | Trail to the place of death, faster on the way | Close to the grave's waypoint, which has no speed | Keep | - |
| Hotpocket (`cooking`) | Cooks food slowly | None; pays with fuel | Keep | - |
| Giant | A bigger picture of the backpack | Did nothing | **New job** | **Ballast** |
| Savestate (`experience`) | Keeps levels at death | Graves keep all experience | **New job** | **Wellspring** |
| Wastebin (`trash`) | Threw listed items on the ground | They lay about, and Funnelling took them back | **New job** | **Cinderbin** |
| Switchup (`swapping`) | Took a matching tool | Any tool, not the best one, and it stayed in the hand | **Better** | Best tool, and back after three seconds |
| Farmhand | Replants a harvested crop | Less than a sickle does | **Better** | 3 by 3 with a hoe |
| Gutquench (`feeding`) | Eats when hungry | Ate golden apples, rotten flesh and wasted big meals | **Better** | Only food that fits and does no harm |

## 2. Backpack augments: what changed

| Augment | Effect | Price and limits |
|---|---|---|
| Ballast | For each open bay 10% knockback resistance and 0.5 armor toughness | 2% less speed for each |
| Wellspring | 1 mana a second runs in while mana is full; below 25% it flows back, up to 60% | Holds 50 for each open bay |
| Cinderbin | Burns listed items; 64 give one charcoal, which Hotpocket burns | Never what is enchanted or named, never the hotbar |
| Switchup | Best tool out of the backpack for the block | Swords, staffs and guns stay in the hand |
| Farmhand | Ripe crops 3 by 3, each replanted from the backpack | Needs a hoe, one durability each; sneak for one |
| Gutquench | Picks the food that fills best without waste | No golden apples, no rare or harmful food |

Progress: Ballast and Wellspring grow with the bays, so they are small early and strong late. All icons are drawn anew, 16 by 16, in one set of colors (`tools/augment_icons.py`). Tested: each of the six in a world, 34 checks, and by eye in the bays, the list and the tooltips. The worn backpack's model is unchanged; Ballast still makes it bigger, as Giant did.

## 3. Voxy SeedGen, StructBlend, Diorama

**Voxy SeedGen 0.3.1** (NeoForge, 1.21.1, from Modrinth) is in the list of mods. The copy that was there did not fit.

- **Voxy World Gen V2 stays as it is** and makes real chunks up to 64 chunks away. SeedGen draws up to 256 chunks for Voxy, and leaves out every chunk that exists.
- **Diorama still gets its land.** It reads chunks, and those come from Voxy World Gen. With both mods in, 1,541 of 2,176 chunks between 8 and 24 chunks from the player were on the map after two minutes, and none of them had been visited. There is no conversion from SeedGen's pictures to Diorama: beyond the 64 chunks the map stays empty, as before.
- **Speed on the test box:** about 170 chunks a second, 26,176 of 213,376 after two minutes. The horizon is therefore ragged at first.
- **What it cannot draw:** some things of Thaumaturge (totems, wild nodes, hilltop stones). It also gave up on further buildings after 20 seconds, by its own limit. They appear when the real chunks are made.
- **On a server it draws the Overworld too**, because Christopher allows the seed to be shared. The seed is then on every player's PC, and whoever has it can find every ore and building. SeedGen refused this pack at first, since three mods change the ground rules while a server starts; `worldrules` lets it pass. Shape and coasts fit the real land; giant mushrooms are missing until the real chunks come. The Nether and the End are left as they were.
- **Tested on a dedicated server** with the whole pack and the live server's world type: all 212,608 chunks in 35 to 46 seconds, leaving, joining again, the Nether. The live server has to get `config/voxyseedgen-server.json` and all mods of the update, or SeedGen refuses.
- **Memory:** one test, with the server and the game together in 14 GB and no graphics card, ran out of memory with all the far land drawn. With less memory for the game it passed. How much it takes on a PC is not known; `fillRadius` in `config/voxyseedgen.json` makes it less.
- Tested in the whole pack in a normal new world, without a shader. Not tested: how the far land looks with a shader, the Nether and the End in a single-player world, and how it runs on the PC.

**StructBlend 1.1.1** came in an update of its own, in the evening after the rest. Only a Fabric file for 1.21.1 was found; Connector, already in the pack, runs it.

- **Untreated it stopped all land from being made:** Connector turns two of its method names into one, and Java refuses the double. `worldrules` (`StructBlendNamesMixin`) gets around it; the mod's file stays as it is.
- **Tested in the whole pack** (`B5Blend`): the same new world with and without it, 12 kinds of structures, pictures of both. Steps of 4 blocks or more around the mountain tower went from 35 to 0, around the pillager outpost from 26 to 9. Villages, the shrine and the digsite did not change; around the oak workshop (250 to 292) and the mossy temple (35 to 43) there were a few more.
- **Structures stay where they are:** all 47 starts in three pieces of land are the same with it (two runs) and without it. One of two runs without it had five more, so the pack itself is not fully repeatable; the cause was not looked for.
- It leaves out some small sandstone platforms in water, by its own design.
- **On a dedicated server** far land, leaving, joining again and the Nether passed (5 of 5) in the second run. In the first the player's game froze right after joining, while it closed Sodium's drawing threads for a new view distance. That part is not StructBlend's; the cause is not known. 384 changes of the view distance without StructBlend and 192 with it brought no second freeze.
- Not tested: the Nether and the End, and the seam between old and new land in an existing world.

## 4. Looks

| Part | What changed | State |
|---|---|---|
| Food models | Bowls, plates, bottles, cups, loaves and lumps are made of up to six plain boxes with pieces of the food's own picture. 305 of 307 foods in the test have a body, with 69 faces on average and 198 at most. Flat in slots by default; Options, Accessibility has the choice | Tested in the hand in both views, on the ground, in frames, while eating, and with two players. Models are made by rules, not by hand, so a few odd ones are likely among the more than 900 foods |
| 3D resource pack | Convergence Voxel Items is made anew with the same boxes: ingots, gems, buckets, books and bottles have shapes, tools an even thickness. Off by default as before | Tested in the hand in both views, on the ground, in frames and in slots; 4 items were looked at closely |
| Tools and Utilities | Only its pictures on Modrinth were looked at. The download was asked for and not answered. Nothing of it is in the pack | - |
| Blast pictures | Ten pictures that three mods name and do not bring are drawn by us, see below | Tested: the game warned of nine missing pictures before and of none now. Geyser and citrine glow were looked at. The black hole did not show with a plain command, and the smoke was not set off |
| Weather with shaders | See below | **Partly**: the main ones tested, many small ones not |

**Blast pictures.** Every particle file of every mod was compared with the pictures in all jars. Missing were `annihilation_geyser_0` to `6` and `black_hole_5` (Legendary Monsters), `citrine_glow` (Subterrous) and the smoke of Archie's Dinos. One effect icon of Undead Revamped has a wrong name; it belongs to no blast and was left.

**Weather and sky events.** Tested without a shader, with Eclipse Convergence as shipped, and with both Complementary packs, unchanged. The pack's shader files were not touched for this; `shaderfixes` draws what Complementary leaves out after it.

| Event | Without shader | Eclipse Convergence | Complementary Unbound, Reimagined |
|---|---|---|---|
| Fog, sandstorm, heat, deep freeze, blizzard, monsoon, thunderstorm | Shows | Shows; the blizzard is a dark grey | Shows, new: before there was no haze. In rain the haze is thinner, so that the drops can be seen |
| Rainbow, sun halo | Shows | Shows | Shows, new; the rainbow is faint in Reimagined |
| Solar eclipse | Shows | Shows: dark, with stars | Shows, new: dusk and a ring of fire around a dark disc |
| Geomagnetic storm | Shows | Shows between the clouds | Shows, new |
| Night clouds | Shows | Not seen: other clouds were before them | Shows, new |
| Red sprites | Next to nothing in the test | Not seen | A flash of a moment: caught once in Reimagined, not in Unbound. **Not verified** |
| Haboob, derecho, supercell, tornado, sea of clouds, red dust storm, red morning sky | Shows | Shows | Shows; measured before the last change to the haze |
| Crepuscular rays, fire rainbow, circumzenithal arc, Brocken spectre, nacreous clouds, white squall, fog bank, ice fog, downburst, fata morgana | Weak, or depends on where one stands | Measured only, not looked at | Measured only, not looked at |
| Morning glory, lenticular and billow clouds, mammatus, fallstreak hole, green flash, meteor shower, moonbow, heat lightning, great comet, light pillars, gigantic jet, foo fighters, will-o'-the-wisp, Catatumbo lightning, St. Elmo's fire, ball lightning, Hy-Brasil | Next to nothing in the test | **Not verified** | **Not verified** |

The last row needs a place, an hour or a moment the test did not hit. As these events show nothing there even without a shader, nothing can be said about them with one.

## 5. Windows and HUD

| Part | What it does now | State |
|---|---|---|
| Workstations | Furnace, Blast Furnace, Smoker, Anvil, Smithing Table, Grindstone, Stonecutter, Cartography Table, Loom, Enchanting Table, Brewing Stand, Crafting Table, Crafter, End Stone Smelter, Cooking Pot, Alloy Forge, Arcane Anvil, Inscription Table, Scroll Forge, Sewing Table, Heater and Cooler, both Framing Saws have the frame, slots and colors of Nexus. Slots, buttons and progress are the station's own, so nothing about how it works has changed | Tested: each was opened and looked at; a furnace smelted, a stonecutter cut, an anvil renamed. Not opened: Sail Loft and the three of Immersive Engineering |
| Pulling recipes | The recipe book and the search results follow the mouse; the backpack list and long info pages move by rows, run on when thrown, and choose nothing while pulled. Letting go outside the list or the window ends it. The wheel goes row by row as before | Tested in the recipe book at GUI scales 1 to 3: following, throwing, letting go outside, wheel, a click, a list with one recipe. Search results at the same three sizes. **Not verified:** the backpack list and long info pages |
| Bar of Iron's Spells | Right below Jade's box, however high the box is; below a boss bar; where Iron puts it if there is no box | Tested: GUI scales 1 to 4, with a boss bar, with and without Jade's box |
| Chains | A locked slot or bay of the backpack wears a chain with a lock. When it opens the chain shakes, breaks and falls; the slot works at once | Tested: 34 checks for section 3 and 4 together, and by eye |

## 6. Gameplay

| Part | What it does now | State |
|---|---|---|
| Own animals and spells | A caster's spells, projectiles, fields, blasts, fire and slowness spare the caster's own animals and summons. Decided on the server. Another player's animals, wild ones and mobs are hurt as before, and so is the own animal by a sword | Tested: 7 kinds of magic damage and 8 spells cast at a wolf (Iron's Spells), with Ars Nouveau's and Thaumaturge's kinds of damage. On a dedicated server with the whole pack Lightning Bolt and Fire Breath killed another's wolf and left the own one at full health; Fireball and Icicle hurt neither there, so they prove nothing for the server |
| Clogger | About one an hour digs itself in on land that is already there: Overworld, 40 to 96 blocks from a player, natural ground without lamps, not beside chests, machines, beds or in a village, not within 160 blocks of another, within the game's limit for monsters. Before, one in 700 *new* chunks had one and old land never | Tested: 10 checks |
| Wolfram and mithril | Wolfram tools mine mithril ore and its deepslate form at their own speed, and it drops raw mithril | Tested, also on a dedicated server: of all blocks that ask for netherite wolfram gets only these two |
| Mining power | Every pickaxe tells its number (wood 1, stone 2, iron 3, diamond 4, netherite 5) and what it mines beyond that; Jade tells what the block needs, red if the tool in the hand is not enough | Tested: 12 pickaxes in a small set of mods, and blocks of each step |
| Boss waypoints | A waypoint that moves with the boss and one line in the chat with the coordinates, for everybody who is told of it. Gone when the boss is dead or gone, follows it into another dimension, is there once after joining again | Tested: 13 checks with several bosses at once. Also on a dedicated server with the whole pack: two bosses, joining again, death of each |

## 7. Recipes and processing

| Part | What was wrong | Now | State |
|---|---|---|---|
| Wolfram Nugget quest | Showed the recipe without its lava | Shows a lava bucket, the same as EMI | Done: the new picture was looked at, and the static check of quests and recipes passes. Not opened in the game |
| Molten alloys | Create stopped at the first recipe that fitted what was poured in first | Brass, bronze, electrum, aeternium and both netherite alloys form in a heated Basin in either order, also under a Mixer | Tested: 24 checks with both orders, amounts, heat, no loss and no doubling, other recipes unchanged. The Alloyed, Immersive and Thaumaturge crucibles were not touched |
| Everfull Urn | Did not fill canteens | Fills both canteens, purified, with Reservoir, and keeps name and enchantments | Tested, table below; both canteens also on a dedicated server |

| Everfull Urn | Canteen | Large Canteen |
|---|---|---|
| Empty | 10 of 10, purified | 20 of 20, purified |
| Partly full | 10 of 10, purified | 20 of 20, purified |
| With dirty water | 10 of 10, purified | 20 of 20, purified |
| Full and purified | Left alone | Left alone |
| With Reservoir | 12 of 12 | 22 of 22 |
| Name, enchantments, other data | Kept | Kept |

Glass bottles and buckets work as before. The questbook has no text about the urn, so none was changed. Pipes: the urn's own tank is untouched; filling by pipe was not tried again.

## 8. Changed files

| Mod or folder | What |
|---|---|
| `packpolish` | Augments, chains, icons |
| `nexus` | Workstations, pulling |
| `heralds` | Boss waypoints, chat, summon bar |
| `worldrules` | Pets and spells, wolfram and mithril, mining power, urn, seed for the far land |
| `worldtiers` | Clogger |
| `firebox`, `gen/modules/85h_alloying.py`, `build-data` | Molten alloys and their recipes |
| `mealtime`, `minecraft/resourcepacks/Convergence Voxel Items` | Food and 3D items |
| `shaderfixes` | Weather and sky with other shaders, one notice of SeedGen |
| `minecraft/resourcepacks/Convergence Fixes`, `tools/boom_art.py` | Blast pictures |
| `quest_art.py`, `minecraft/config/ftbquests`, quest pictures | Lava in the Wolfram Nugget quest; seven more quest pictures were drawn anew by the same step |
| `mods.lock.json`, `minecraft/config/voxyseedgen.json` | Voxy SeedGen |
| `minecraft/mods` | Nine built mods of our own |
| `nexustest` | The tests |
| `docs/progression-rework`, `CHANGELOG.md` | This report, the brief, 19 decisions, the changelog |

All of it is on the branch `claude/brief5`, not pushed.

## 9. Tests

Every test ran on the box, in small sets of mods or in the whole pack. None ran on the PC or on the live server.

| Test | Set of mods | Result |
|---|---|---|
| Pets and spells, mining power, wolfram, urn, Jade (`B5Rules`) | Small | 66 of 66 |
| Boss waypoints, chat, summon bar (`B5Hunt`) | Small | 13 of 13 |
| Clogger (`B5Mounds`) | Small | 10 of 10 |
| Augments, bays, chains, quest pictures (`B5Packs`) | Small | 34 of 34 |
| Molten alloys (`B5Basin`) | Small | 24 of 24 |
| Food and 3D items (`Larder`) | Small | 56 of 56; the first run had one failure, a picture taken too late |
| Workstations (`B5Stations`) | Small | 28 of 28 without pulling |
| Pulling recipe lists (`B5Stations`, parts `pull` and `find`) | Small | 32 of 32, 8 of 8 |
| Blast pictures (`B5Boom`) | Small | 3 of 3 |
| Sky and weather (`B5Sky`), four ways | Small | Looked at, see section 4 |
| Whole pack with the final builds and the Eclipse shader (`B5Sky`, part `x`) | Whole pack | Starts, plays, seen |
| Voxy SeedGen and Diorama (`B5Seed`) | Whole pack, new normal world | 6 of 6 |
| Far land on a dedicated server (`B5Share`), two parts | Whole pack on both sides | 5 of 5, 4 of 4 |
| Dedicated server (`B5Online`) | Whole pack on both sides | 17 of 17 |
| Static checks: ids, gates, loops, conflicts, chances, rulings, quests, book, route | - | All pass, nothing new wrong |

The whole pack starts, makes worlds, and a player can join a server, leave and come back. In both logs no hook of our own mods failed.

## 10. Limits and what is open

**Not verified**

- Workstations: Sail Loft and the three windows of Immersive Engineering were not opened.
- The black hole and the smoke of Archie's Dinos were not seen in the game.
- The Wolfram Nugget quest was not opened in the game.
- Sky events that show next to nothing in the test even without a shader; section 4 names them.
- With the Eclipse pack the lower half of the thunderstorm picture was bright blue. That is the empty space below the test's platform, probably lit by a flash.
- How the changes run on the PC: every test ran on the box, which draws without a graphics card. Nothing can be said about frames per second.
- A long game with several people. Two players were tested for food only.

**Worth knowing**

- The built mods in git are the ones that were tested. SeedGen's test and the dedicated server came before the last change to `shaderfixes`, which concerns only the picture with other shaders. The whole pack ran once more after it, with the Eclipse shader.
- In that last run the sun halo stood around a large, plain white glare. In the small set of mods it did not, with the same shader. Our late drawing is off with the Eclipse pack, so it is probably not from this work, but that was not measured.

**Seen, and older than this work**

- `dioramaframed` reports that one of its hooks does not fit this Diorama (`MapSessionMixin`). It did so in earlier runs too.
- Fight Club ignores the settings of 14 old guns that lack a field.

## 11. Changelog

`CHANGELOG.md`, the two entries of 31 December 2026, afternoon and evening.
