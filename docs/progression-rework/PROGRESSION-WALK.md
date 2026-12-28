# Walking the whole progression

Owner: QA Engineer. Written 2026-12-27. **Ages 0 to III are written (`nexustest/walk.py`, `Walk.java`) and work on paper. The run in the game is in `TESTING-REPORT.md`.** Ages II to VII are a plan.

| File | What it is | Owner |
|---|---|---|
| `route.json`, `ROUTE.md` | the milestones of every age, their proofs and deeds | Progression Architect |
| `route.tsv` | every step between them, 244 for Ages 0 to III | QA |
| `tools/route_check.py` | plays the table on paper, also part of `static_check.py` | QA |
| `nexustest/walk.py` | plays it in the game | QA |

What the script really does: it asks the game which recipe it takes for the grid and the oven, breaks blocks with the right tool, sleeps, lights the portal with the crafted flint and steel, catches a Blaze by right click, kills the Dungeon and reads the tier, and finishes 42 quests in the order of the book. What it does not do: build Create's machines (it uses their recipes and dice), walk, fight, burn fuel, or find ore. From section 2 it covers a to d, f and part of e; g is in `Tiers`, h and i are not written.

The aim: every age of `DESIGN.md` section 2 is entered, played and closed once, in order, on one build. A script does all that can be measured. It also leaves one world per age, so that a person judges one age in an evening and does not have to play the other seven first.

## 1. Three passes
1. **Script, whole chain** (`Walk.java`, about eight starts of the game or one long run, 10 GB). Must be free of failures before a person starts.
2. **Person, one age at a time**, in the worlds the script saved. Any order.
3. **Person, one real play-through** from an empty world, without cheats, by the user and friends. The only proof of pacing. It comes last, because each change before it would spoil it.

## 2. What the script checks in every age
| Step | How | Fails when |
|---|---|---|
| a. Start | new world, world tier and items of the age before | the age before did not close |
| b. Gate | the closing item's recipe in the running game, once with the right parts and once without the gate part | it works without, or not with it |
| c. Main line | gives each item task of the age's quest page in order, as the player would hold it | a quest stays open, or finishes before its turn |
| d. Closing | the closing quest | it does not finish, its rewards are not real items, the next age is not shown |
| e. Place | teleports into the age's dimension, stands there, comes back | no safe ground, missing biome or structure, crash |
| f. Deed | the player's own hit kills the boss, set to little health first | tier, title or advancement missing, or the tier rises twice |
| g. Danger | `/worldtiers check` for each gated mob, below and at its tier | a mob is allowed too early or refused too late |
| h. Finds | rolls each loot table of `expected.py` 2,000 times | one forbidden item in any roll |
| i. Save | keeps the world as `walk-age-N` with the kit of a player at that point | - |

- Step h has limits: 2,000 clean rolls prove a chance below 0.15% at 95% certainty, not zero. The static check reads the table itself and closes that gap.
- Steps b, c, d, g and h need no fight and no building. Steps e and f need real terrain and the worlds of the World and Combat Designers' tests, which they should share.
- Not covered by the script: whether a player *finds* the way. Teleporting proves the place, not the path.

## 3. Age by age
| Age | The script proves | A person judges |
|---|---|---|
| 0 First Steps | first page finishes with items from the ground; andesite alloy by hand | Is the start clear? Do thirst, cold and the first nights leave room to play? |
| I Andesite | Blaze Burner needs a blaze, so the Nether; portal quest stands before it; Dungeon and Clogger open tier 1 | Is a short Nether trip fair in this gear? Is washing and pressing fun before brass? Are the Dungeon and the Clogger found without a guide? |
| II Brass | no wolfram, no Precision Mechanism; seeded wolfram line gains 0.5 a run; Paladin and Cloud Golem open tier 2 | Does finding the wolfram ore take a sensible time? Does the heated basin line run ten minutes without a stop? |
| III Electric | Tesla Coil needs the mechanism; no netherite from the Sculksaur; the Withered Abomination opens tier 3 | Does the deep Nether feel like a step up? Is the power line stable? Elites on the surface: seen, readable, avoidable? |
| IV Arcane | apparatus needs electrum and mithril nuggets; Outer Lands need mithril; purple chalk works without the End; three deeds, each alone opens tier 4 | Is magic now part of the path or a detour? Is the maze worth its rewards, without the Nether Star? Is mithril scrap at 5% too slow beside mining? |
| V Skyward | no End without the Nether; gyro needs mithril; key needs gyro and star; Upfall can be entered with the key only | Dragon, Wither and Upfall in this order: too much at once? Does the airship fly with a normal build? |
| VI Gauntlet | eyes of abyss and flame are needed; each Cataclysm boss finishes its quest; the Monstrosity opens tier 6; cake needs all branches | Every boss: signs readable, length right, reward worth it? Are the pyramid and the prison found in the wider biomes? |
| VII Convergence | the four pieces and creative machines need the cake; the last quest closes | Is the armor worth the way? Is there still something to do? |

The person also notes in every age, in one line each: time taken, deaths, what was unclear, what was skipped, what looked foreign.

## 4. Factories
For the renewables a script can build one small line each (wheels, fan, basin), run it with `/tick sprint` for ten minutes of game time, and count input against output. It finds stops, loss and full outputs. Whether a player would build it instead of going out stays a judgement.

## 5. Before the first run
1. The build holds changes 24 to 55, and `static_check.py` has no failure in `gates`, `chances` and `rulings`.
2. The tests of the World and Combat Designers pass by themselves; the walk uses their helpers.
3. The lead gives the slot. Estimated from the first run (two minutes for one start): 20 to 40 minutes for the whole script. This is a guess.
4. For the person: the worlds are copied into **this** instance only, never into the old one.

Two real players, a restart in the middle and an old save with the new quest book are separate tests: see `QA.md` section 4.
