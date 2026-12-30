# Villages Unbound

Villages Unbound 1.0.2 (`mr_villages_unbound`, NeoForge 1.21.1, all rights reserved). Decisions: WORLD-062 to WORLD-071 in `../decisions/world.md`. Test: `convergence-src/nexustest`, `Villages`.

## Recommendation

**Adopt with modifications.** The mod goes in only together with our own mod `settlements` (`convergence-src/settlements`), on both sides. It needs Lithostitched, which the pack has. As shipped the mod is not fit for this pack; repaired, all five villages are worth walking to.

## What the mod is

Five village structures from 124 building files, in one structure set (one place in a grid of 75 chunks, at least 16 apart). Plain blocks only, no blocks, items, creatures, trades or code of its own. It goes on both sides.

| Village | Looks like | Where, after our change |
|---|---|---|
| Cold ocean | Dark spruce town on stilts and piers, slate roofs, market stalls, a tall stave church in the middle | cold ocean, deep cold ocean |
| Cold taiga | Low houses with grass roofs between the trees, dirt paths, ponds, farms | the four taigas; boreal taiga, fir forest, redwood forest |
| Jungle | Round huts with mossy roofs under the canopy | jungle, bamboo and sparse jungle, bamboo wetlands; tropical woods, sparse tropical woods, tropical basin |
| Mushroom | Houses in red and brown caps, blue witch hats, a great tree in the middle | mushroom fields |
| Nether | Walled brick castle on basalt columns with small houses around it, in a hall of its own | every Nether biome |

Good ideas for our own buildings: roofs in two materials with ragged edges, a landmark in the middle that shows from far away, stalls that show what a place lives from, foundations that reach into the ground.

## What was wrong, and what is done

Every fault was first seen in a fresh world with the untouched mod (seed 20261229).

| Fault | Before | Now |
|---|---|---|
| Old names in 49 joints | jungle: 1 building, no streets | 37 streets and houses |
| Pools of villagers that do not exist | 9 joints | our own small pools |
| Ground | taiga: 33% over a drop, 25% buried. Nether: 23% over lava. Mushroom: 26% over water, 25% over a drop | taiga 0% and 0%, 10% water. Nether 0%. Mushroom 0% |
| Other buildings inside | 23 of 60 villages, for example fortresses, a bastion, a taiga village | none in 60 planned and 5 built |
| Icebergs through houses | frozen oceans | cold oceans, no icebergs |
| Rich blocks | enchanting tables, ender chest, gold, raw gold (8 in the Nether village), diamond in a frame, diamond boots on a stand | none |
| Books | 37 enchanted books lying in the mushroom village and 7 in frames | plain books |
| Chests | 70 to 126 a village, with dungeon, wreck, stronghold and fortress loot | village loot in about three of ten, household things in the rest |
| People | 60 for 26 beds (ocean), 27 for 13 (Nether); every mushroom villager a child for ever | 31 for 23, 12 for 14; mushroom 28 adults and 10 children |
| Saved offers | a jungle villager sold Frost Walker II at level 1 | offers are rolled by the game |

## Progression and loot

- The chests give what the pack's other villages give, tables `minecraft:chests/village/*`, so later changes to those tables count here too. Lootr took over the barrels without help.
- Nothing in the villages closes or skips an age.
- **Trades.** All offers of all professions of the whole pack were listed (337 goods). These villages hold only workplaces of the plain game, so they add no offer the pack's villages lack. One thing older than this mod is for the lead: the Immersive Engineering machinist sells `immersiveengineering:heavy_engineering` at level 4, a part of Age III, for emeralds. The ages stay closed by the Tesla Coil and the Precision Mechanism, which nobody sells.
- No quest is needed. If the quest book wants one, the castle in the Nether is the natural goal; the mushroom village is too rare to ask for.

## Do they work?

After 12,000 ticks in the whole pack, with a player near by (before the ground rule on land was made stricter; the taiga village there was a more uneven one):

| Village | People | With a trade | With a bed |
|---|---|---|---|
| Cold ocean | 28 | 21 | 16 |
| Cold taiga | 29 | 11 | 10 |
| Jungle | 39 | 24 | 13 |
| Mushroom | 38 | 13 | 32 |
| Nether | 10 | 6 | 2 |

Work and trade function everywhere. **Beds do not:** in the taiga, the jungle and the Nether fewer than half found one, though there are enough. The likely reason is that the way to many beds is one villagers cannot walk (ladders, stilts, castle floors); this was not looked into further. Such a village grows slowly and is no place for an iron farm. In 12,000 ticks 2 to 3 people were lost in the ocean, jungle and Nether villages; the cause was not looked for.

## Fit with Ashen

Looked at in pictures of all five villages with the pack's textures. The mod has only plain blocks, all of which Ashen paints, so there is nothing to draw. Ocean and Nether villages look as if made for it: dark wood, slate, brown brick. The mushroom village is the loudest, in the red of the giant mushrooms around it. The taiga and jungle villages hide under their trees and show from near by only.

## Generation time

Small game with the terrain mods, milliseconds a chunk, without and with both mods. Other test games ran at the same time, one more during the second run, so the first two rows are rough.

| | Without | With |
|---|---|---|
| Overworld, 1,728 chunks made whole | 75 | 81 |
| Nether, 1,728 chunks made whole | 33 | 40 |
| Overworld, 22,500 chunks, only planning structures | 1.00 | 1.26 |
| Nether, 22,500 chunks, only planning structures | 0.30 | 0.28 |

Planning is where our rules cost: about a quarter of a millisecond for each Overworld chunk. It does not come evenly. One place in the grid that lies in a fitting biome took about 2 to 4 seconds in the survey below, because everything that could stand near by is planned too; all other chunks cost nothing. C2ME does this beside the game's own thread. A player flying fast over new land may see that one spot load late.

## How often

Survey of 12 villages of each kind, in a small game with the terrain mods and eight of the pack's mods that add structures (Cataclysm, Ancient Remnants, Legendary Shrines, Undead Revamp, ec_ad, Wan's Ancient Beasts, Legendary Monsters, Iron's Spells). Only planned, not built.

| Village | Untouched: villages with a fault | Now: villages with a fault | Now: built at so many of the places in or near its biomes |
|---|---|---|---|
| Cold ocean | 6 of 12 | 0 of 12 | 12 of 14 |
| Cold taiga | 9 of 12 | 0 of 12 | 12 of 27 |
| Jungle | 12 of 12 | 0 of 12 | 12 of 51 |
| Mushroom | 5 of 12 | 0 of 12 | 12 of 37 |
| Nether | 10 of 12 | 0 of 12 | 12 of 105 |

The 56 failed checks of the untouched mod: 17 villages with no street or house at all (12 jungle, 5 ocean), 16 on bad ground (8 in Nether lava), 23 through another building. With `settlements` all 187 checks pass.

The price is rarity. In the Nether nine places of ten are refused, most for lava; and big enough mushroom islands are rare. Distance from the middle of the test world to the nearest village found, in blocks: ocean 300, Nether 2,200, jungle 2,300, taiga 4,500, mushroom 19,000. If more are wanted, raise `WORST` in Ground.

## An existing server world

- Villages appear only in chunks nobody has made yet. Made land, buildings and existing villages do not change, and there is nothing to convert.
- The place of a village depends on the seed alone. A place whose chunk was made before the mod came stays empty for ever, and a village that would reach from new land into old land is cut off at the border. That is rare, but possible at the edge of the explored land.
- Land made ahead by a world generator counts as made.
- Taking the mods out again should do no harm, because the buildings are plain blocks. This was not tried.

## Limits

- The ground rule looks at the plan of the land, not at trees, caves or lakes made later.
- Villages are up to 160 blocks wide; now and then a single house stands on its own block of earth in shallow water.
- Not tested: several players, a server of its own, the shader, a world made before the mod, the stricter ground rule together with all structure mods of the pack.

## Tests

`agent.sh small <name> Villages 2 --only mr_villages_unbound,tectonic,natures_spirit,betternether,lithostitched,c2me,sodium,iris,emi,ftbquests,curios --jar convergence-src/settlements/settlements.jar --part <part>` with `all/build`, `all/sites/12`, `all/live` or `all/time`; in the whole pack `agent.sh full <name> Villages --jar convergence-src/settlements/settlements.jar --part all/pack --timeout 3000`.
