# Quests, washing, terminal, Blaze Burner (brief 4, sections 1, 2, 32, 33, 34)

Choices and reasons: `decisions/v6-quests.md`. Test class: `nexustest/V6Quests.java` (`v6quests`; parts void, repaired, sweep, terminal, wash, heat).

## 1. Void Metal Ingot

| Point | Found |
|---|---|
| Item | `thaumaturge:ingot_void`, plain, no components. Quest `th.void`, id 2837CD6FF6BA2B79, one ingot |
| Detection | FTB Quests looks at the 36 slots of the bag about a second after a change. An ingot that is gone again within that second does not count |
| Ways to get one | crucible (Void Seed, 10 Metallum, 5 Vitium), 9 nuggets, a block |
| Hidden condition | the crucible recipe waits for the research `thaumaturge:base_eldritch` ("Void Seeds"). Before it come `unlock_eldritch`, with a scanned Void Seed, The Crimson Rites, Auromancy and Metallurgy. Without it the seed dissolves and nothing comes out |

The quest text and its hint named the seed and the crucible, and not the research. They do now.

The detection itself had no fault. In a running game the quest finished in every one of these ways, each time after a full reset: put into the bag, picked up, given by a command, added to a stack, crafted from nuggets, crafted from a block, made in the crucible with the research, in a new party, after leaving the party. Used up afterwards it stays finished, and the reward comes once. Without the research the same hot crucible with the same aspects ate the seed and gave nothing: that is what looks like a broken quest.

## 2. The quest book

`tools/quest_audit.py <build> <quests> [--registries logs/registries.json]` reads the finished book as the game does. `static_check.py` runs it as the check `book`; `test_quest_audit.py` breaks a copy in nine places and expects each to be found.

| Quest | Id | Reference | Cause | Correction | Limit that remains |
|---|---|---|---|---|---|
| 36 quests with an amount (list below) | - | `item.count` | FTB Quests reads the count of the task and drops the one in the item, so one piece finished them | the amount is written to the task | who finished one with a single piece keeps it |
| Gunslinger, now Drowned Pirates | 3BD5165DC7511F7B | `irons_artifice:gunslinger` | registered, but nothing in the pack brings it into a world | asks for a drowned pirate (loot table `irons_artifice:entities/drowned_pirate`) | one treasure chest in four calls them |
| Power Trip | 025BBD9D0E274D25 | `immersiveengineering:watermill`, `:windmill` | taken out of use by the pack | hand crank and alternator | - |
| Void Metal Ingot | 2837CD6FF6BA2B79 | research `base_eldritch` | not explained | text | - |
| Roast Stuffed Hoglin | 52C747B5293BFF5C | the two fungus colonies | not explained, no recipe page shows them | text | - |
| Arabic Chai | 7540B9AFB1E25C19 | tea leaves | source not named | text | - |

Amounts that work now: 64 sourcestone, 64 deepslate, 64 nether bricks, 36 bark, 32 glance, 27 blast bricks, 16 nails, 12 Eyes of Ender, 8 of convergent alloy, torches, andesite, three kinds of rounds, treated wood and kiln bricks, 5 nether wart, 4 of coffee beans, washed redstone, sticks, paper cartridges, dripstone, hemp fabric, generator blocks, two kinds of IE cartridges, sacrificial bowls and fold shards, 3 iron, 2 of crushing wheels, string, slabs, LV connectors, duroplast, cannon shells and research tables.

18 items have a source that no data file shows (fluids, plants that change by code, special recipe types). Each was looked up in its mod; `SEEN` in `quest_audit.py` says where it comes from. 57 advancements are given by code: `GIVES` names the class.

By design and not a fault: every quest is open from the start (`open_book`), so an arrow is advice and not a lock.

### Asked twice, skipped, cut off

`tools/quest_paths.py <build> <quests>` reads the finished book; `static_check.py` runs it as a part of `book`.

| Question | Number | Repair |
|---|---|---|
| Objectives asked for twice | 63 of 1,023. Each stands once alone and once in a quest that collects several things (The Collection, Convergence, Unkillable). No two quests have the same list, no thing is asked for by two quests alone | none: a collection repeats on purpose, and a piece counts once for both |
| Rewards that finish another quest | 1 of 2,031: the last armor set gives the Creative Blaze Cake, whose quest is meant to follow | none |
| Rewards ahead of the way to the quest | 276 of 2,031 need something that no quest before them needs. 267 are meals, drinks and remedies; 8 are pipes and casings that need no more than copper; 1 is four Blaze Rods for the Unbound Afrit, whose ritual takes netherrack, so the player has been in the Nether | none skips a step |
| Quests cut off from the rest | 30 of 1,075, the whole chapter Ancient Beasts | its first quest now follows the Dinosaur Guidebook. Now 0 |
| A missing arrow at a chapter's start | Andesite Alloy, the first quest of the main line, followed nothing, though Grey Matter names it as next | now follows Grey Matter |

The generator looks at the stage of a reward too, but not of rewards picked by hand; this check looks at all. "Needs" means that every way the recipe model knows passes there. Trades and rewards given by code are not in the model. The 62 pages of the Mod Map and of "What Do You Want to Do?" have no arrows by design: they hold 312 links to the chapters.

Not done: reading every recipe of the pack for whether a text introduces it. The audit only knows that each item a quest asks for has a source or a text that names one.

## 32. Washing

Expected pieces for one input, measured with `tools/yields.py` over 200,000 runs with the chain followed to the end; the measured mean lies within its spread of the promised one.

| Input | Before | Now | Inputs for an ingot | One full fan lane, ingots a minute |
|---|---|---|---|---|
| Gravel | flint .25, iron nugget .125 | flint .25, iron nugget .25, iron ore .005; with the ore crushed and washed .329 nugget | 72 before, 27 now | 4.7 |
| Sand | clay .25 | clay .25, copper nugget .1 | 89 | 1.4 |
| Red sand (as it was) | gold nugget .375, dead bush .05 | - | 24 | 5.3 |
| Tuff, crushed (as it was) | five metals .1 each | - | 90 each | - |
| Crushed lead / silver / nickel / aluminium / uranium | 9 nuggets | and silver .25 / lead .5 / copper .5 / iron .5 / lead .5 | - | - |

A lane is one fan on a full stack: four times 150 ticks for 64 pieces (`fanProcessingTime`). The nuggets still have to be pressed into ingots.

What a factory costs against that: cobblestone from a drilled generator, millstones, a fan with water. A millstone needs 250 ticks for a gravel at 16 RPM and works faster in step with its speed: 4.8 a minute at 16 RPM (0.18 ingots), 77 at 256 RPM (2.8 ingots). A full fan lane takes 128 a minute. Crimsite turns 2 gravel, 5 iron nuggets and lava into 8 nuggets, 1.5 more nuggets for each gravel against .33 from washing, but it needs lava, a basin and wheels. Veridium does 4.5. So washing is the simple factory and those two remain the strong ones.

`static_check.py --only loops`: no circle grows, with free stone and without (15,518 recipes).

## 33. Crafting Terminal

Cause: `NetworkResultSlot.onTake` refilled the grid from the network after every craft, and the game repeats a shift-click for as long as the result stays the same. Now a shift-click takes nothing from the network; one click still refills for what it used.

## 34. Blaze Burner and Firebox

| What asks for a Firebox | How | Now |
|---|---|---|
| six melting recipes `convergence:firebox/*` (copper, zinc, iron, gold, silver, bronze) | `BasinRecipeMixin`: recipe without heat whose result is in the fluid tag `firebox:melts` | any block with Create's heat level "smouldering" or more |
| EMI page | text and a picture of what lies below | "Firebox or Blaze Burner", both blocks shown and found through "uses" |
| quests `b.firebox`, `b.burner`, `cw` chapter | text | name both |

Something to know: a lone ingot of these metals in a Basin with a turning mixer now also melts over a burner that got no fuel. Over a fed one it always did. Recipes with more ingredients come first (Create sorts them so), if all of them are there when the mixer starts; a filter on the Basin settles it for good.

No recipe uses the Firebox as an ingredient. It stays: before the Nether it is the only heat for a Basin (V6-QUESTS-006).

## Mods without a quest

Six installed mods with 15 items or more have no item in any task: Alloy Gear (the same tool heads in other metals; the book teaches casting with the iron head, the Handle and the moulds of `create_wt`), Delicate Dyes (colours), Terrain Slabs (blocks), NTGL and Ace's Spell Utils (libraries for other mods) and Yet Another Gravestone Mod (graves come by themselves). None of them is a step of the way, so none got a quest.

`convergence-src/registered_items.txt` is older than the pack: the running game registers 13,489 items, the list has 12,654. It lacks 854 (Throwback, Handcrafted, wildorchard and others) and still has 19 of The Ravenous, which is gone. No task asks for one of those. `quest_audit.py --registries` compares with the running game instead.

## Bear armor and lantern
| Quest | Chapter | Asks for | After |
|---|---|---|---|
| Light on Your Hip | First Steps | Lantern | Irony |
| Bear With Me | Naturalist | a tamed bear or black bear | Best Friends |
| Hide Bear Armor | Naturalist | the armor | Bear With Me |
| Steel Bear Armor | Lead, Silver and Alloys | the armor | Alloy Forge, IE steel, Hide Bear Armor |
| Netherite Bear Armor | Lead, Silver and Alloys | the armor | Steel Bear Armor, Netherite Ingot |

Iron Bear Armor is explained in the quest for Hide. Checked with the generator, `quest_audit`, `quest_paths` and `static_check`; not played in the game.

## Modifiers in the combined guns
| Quest | Chapter | Asks for | After |
|---|---|---|---|
| Made to Measure | Combinations | one modifier in the Fusillade | Fusillade |
| No Vacancy | Combinations | five modifiers in the Horizon | Horizon, Made to Measure |

## Tests

The logs of q6, q7 and q8 were deleted with their run folders after they were read; these are the results that were read from them. The next run of the same parts writes them again.

| Run | Mods | Parts | Result |
|---|---|---|---|
| q6 | 12 named and what they need | void, repaired, terminal, wash, heat | 77 passed, 3 failed: all three were mistakes of the test (a Firebox without a fan, an Ignis Burner without Ignis, ingots of the last case falling into the next basin) |
| q7 | the same | heat with the test repaired, pages | 17 passed, 0 failed |
| q8 | whole pack with the shader pack | wash, pages, repaired, sweep | 12 passed, 0 failed |
| q10 | 11 named and what they need | the older `terminals` test, part terminal: the grid inside Nexus | 45 passed, 0 failed |

- Sweep: all 920 item tasks were reset, then each item was held in the amount the quest names. All 920 counted, and every quest made only of them finished. No reward is a missing item.
- Terminal: planks to tables with 1, 5 and uneven stacks, logs to planks, flint and steel (shapeless), cake (buckets come back), honey blocks (bottles come back), too few planks, a full bag, a click and then a shift-click, two players at one grid (3 tables for one, none for the other, 12 planks gone). Every sum is even.
- Washing, 100,000 rolls of each real recipe: gravel .250 flint, .250 nugget, .0053 ore; sand .251 clay, .100 copper; the five metals within .003 of what they promise.
- Audit against the running game: 1138 quests, 52 chapters, 0 errors.

Not tested: the two new arrows of section 2 in a running game (added after q8, checked in the finished files); a dedicated server; two real computers at one terminal (the second player was made by the test on the same server); the tasks that ask for an advancement, a kill or a dimension were checked by their ids and sources and not played, except the pirate; the way to the Void Seeds research was given by the test and not played.
