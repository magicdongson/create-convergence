# Testing report

Deliverable 15 of the brief. Owner: QA Engineer. State of 2026-12-27, fifth merged build (`54cd9ad`), with the night of 2026-12-29 added.

**In short**
- **On paper the pack holds together.** All nine static checks pass on this build.
- **In the game the fourth build loads, and every recipe of ours is there.** Doors and the first two elites passed every check. Most of the other failures were faults of the tests. Two were real and are changed in the fifth build: the Rift Stalker could not be hurt, and the Cursed Pyramid stood badly in the drylands.
- **The play-through of Ages 0 to III works: 342 of 342**, and so do bosses, world tiers, gear and all nine elites in their tests.
- **A large storage does not freeze the game.** `load.py` and `Marks` stopped by a fault of the tests.
- Nobody has played an age, fought a boss, watched an automatic line run for longer, or looked at the new textures.
- The speed of the whole pack, old against new, has not been measured (`perf.py`). Our own menus have, in part.

**How to read this**
- **Files** means that a script read the recipes, loot, tags, quests and code. That finds missing ids, gaps and circles. It does not show whether something works or is fun.
- **Game** counts only runs that took place, with the build they ran on. A result from an older build counts for this one only where it says so.
- How each test works and what it needs: `QA.md` sections 3 and 4.

## The builds
| Build | Commit | Files | Game |
|---|---|---|---|
| First | `63e28fa` | 2 gates and 29 rulings open, planned for the second | started once, 192 mods, without Voxy and HDR |
| Second | `66c99ee`, `ba01f5b` | all passed but 5 recipe conflicts | dedicated server without players, started twice |
| Third | `a027099` | all nine checks pass, run by the lead, the Progression Architect and QA | **never started** |
| Fourth | `a5c6716` | **all nine checks pass**, run by QA | nine tests ran on 2026-12-27, see "Runs of the fourth build"; 192 mods, without Voxy and HDR |
| Fifth | `54cd9ad` | **all nine checks pass**, run by the lead and by QA; world tier data too, run by the lead | see "Runs of the fifth build" |

## The merged build of 29 December
All eight branches together (`6e6482b6`), whole pack of 209 mods, one game at a time.

| Area | Result | Remark |
|---|---|---|
| `Frost`, shaders | 16 of 16 | |
| `Flicker`, shaders | 22 of 23 | a layer of snow settled outside while it measured |
| `KitchenByHand` | 42 of 42 | |
| `QuestsMeals`, shaders | 174 of 174 | |
| `Hands`, shaders | 71 of 71 | |
| `EquipFull` | 105 of 105 | |
| `NightProgression` | 52 of 52 | |
| `World2` | 82 of 82 | with the summoned horse; the knives moved to `KitchenKnives`, because the board opens close up now |
| `KitchenKnives` | 16 of 16 | all 13 kitchen knives, close up; needs the whole pack, the data mod makes the BetterEnd and BetterNether ones count |
| `WorldPacks` | 9 of 9 | |
| `Copies`, shaders | 24 of 24 | |
| `Shelves`, shaders | 6 of 6 | |
| `EdgeLine`, shaders | 176 of 177, twice | another scene at dusk each time: 1.0% of the right edge, then 1.6% of the top edge flickers; up to 36% before the repair |
| `Weapons` | all 381 | in two runs, no crash |
| `Joined` | 24 of 24 | a player on a separate server with the pack's server mods; needs `--without voxy-0`, not `voxy` |

## Night of 29 December
Full pack, one game at a time, on this PC (NVIDIA). `shaderfixes`, `nexus` and the tests from QA's branch, `combine` from Combat's (`bb665739`).

| Area | Result | Remark |
|---|---|---|
| `Copies` | 20 of 20, small game with Iron's Spells 24 of 24 | before: 0 of 921600 depths arrive and an error each frame; now all arrive |
| `Hot` | 25 of 25 | numbers below |
| `Frost`, shaders | 16 of 16 | pictures looked at; the frost arrives pixel for pixel the same as a direct copy, through a framebuffer and with `gpuCopies` off |
| `belt` | 50 of 50 | pictures looked at |
| `Combos` | 278 of 278 | one picture in three looked at |
| `tips` | 9 of 9 | 26701 tooltips |
| `Melee` | 152 of 152 | with the installed `combine.jar` the game **crashes** at the first swing of the Gravewarden; Combat's jar repairs it |
| `Polished` | 33 of 33 | |
| `Polished`, shaders | 30 of 33 | the three are faults of the test, repaired; run again only without shaders |
| `World2` | 95 of 96 | the horse of the Summon Horse spell came back as an ordinary horse after saving. World repaired it (`a928ee79`); not run here with that jar |

Faults of the tests, repaired: tall grass on stone, mining while the window has no mouse, throwing without letting the key go (ItemPhysic), a tag left from the test before, the quest page asked instead of the open quest, branches that turn green in spring.

| Measured in the full pack | Before | After |
|---|---|---|
| Warnings about kinds of recipes at a join | 78 | 0 |
| Memory made with the inventory open | 357 MB/s | 202, later 167 |
| Memory made while joining | 805 MB/s | 485, later 470 |
| Memory made near animals | 254 MB/s | 181 |
| Drawing thread asking for the ring of invisibility | 5.4% | 0% |

Memory made while standing still did not change clearly (195, 201, 172 MB/s). Frames per second and the time to join went up and down with what else the PC did: **no gain proven**.

**The log of the AMD player** (Mesa, 144 minutes of play): 2200 lines a minute. Without the lines whose cause is repaired, about 21 a minute are left. That is counted from this log, **not measured on an AMD card**.

**Not tested:** an AMD card (the report came from one), a dedicated server, a session of hours. Still not run: `Marks` to its end, `load.py`, `perf.py`, the restart test with a client.

## Runs of the fifth build
Started by the lead on 2026-12-27.

The queue ran on while repairs were merged, so later runs have newer jars of our own mods. "At" is the time of the last run.

| Test | At | Passed | Failed | Remark |
|---|---|---|---|---|
| `walk.py`, Ages 0 to III | 22:59 | 342 | 0 | the first run had 339 and 3: Mechanical Crafters need a grid of their own, a fault of the test. All three recipes work |
| `Bosses` | 19:31 | 18 | 0 | |
| `Tiers` | 19:46 | 24 | 0 | |
| `Gear` | 19:50 | 111 | 0 | |
| `Elites` | 22:05 | 30 | 0 | |
| `TrialElites` | 22:11 | 76 | 0 | |
| `EliteLooks` | 22:14 | 30 | 0 | |
| `scenes.py pictures` | 20:20 | 68 | 1 | "old block list is in use, aspen leaves have id 56". For the Visual Designer |
| `Marks` | 20:07 | all of B17 | - | **stopped by the time limit** at the last step, the recipe book after `/reload` (B19): the fault below. B17 is proved: marks of blocks that are gone leave |
| `load.py` | 22:53 | - | - | **did not reach its end**, see below |

`walk.py` gives the player ore, loot and kills. How long an age takes and whether it is fun, it does not show.

**Why `load.py` and `Marks` stopped**
- *Cause:* the test asked the client thread to wait for a task that only the client thread itself could do. That stops the client for ever, in the old jars and the new ones alike. The server went on and saved every five minutes.
- *Not the pack:* it happened in the test's own waiting. Before that the recipe pane was open for more than 40 seconds with 4,000 kinds in storage, also while the storage changed, and the longest frames were 34 ms. The picture `testrun/load-new/screenshots/load.png` shows the finished list.
- *Repair:* such a task now runs at once, in every test. If the game does not answer for two minutes, the log says what it is doing. Compiled, **not run**.
- *Not explained:* the old jars' start ended with exit code 1 after about ten minutes. That was not the runner's time limit, and there is no crash report.

**What `load.py` did measure** (six vaults, 9,720 slots, 4,000 kinds, one start each)

| What | Old jars | New jars | Limit |
|---|---|---|---|
| B14: one look at the whole storage, server | 2.24 ms | 2.36 ms | 2.5 |
| B11: longest frames, storage changes once a second | 31.9 ms | 34.2 ms | 33 |
| EMI's list of what can be made | 13.1 ms | 17.3 ms | - |
| Longest frames, nothing changes | 17.7 ms | 18.7 ms | - |
| B15: describing the slots, each tick | 0.0067 ms | 0.0058 ms | - |
| B13: the list of effects, each frame | 0.2114 ms | 0.0006 ms | - |

B11 is most likely noise: our repairs did not touch what runs there. EMI's list is EMI's own code with the same storage, and it differs by far more. One start each cannot prove it, so the test now measures three rounds in turn.

## Runs of the fourth build
Started by the lead on 2026-12-27, one game each, on a hidden desktop. The logs are in `testrun/fourth` of the main instance. The causes in combat and gear are the owners' findings; their repairs are in the fifth build and have not run again.

| Test | Passed | Failed | What the failures are |
|---|---|---|---|
| `rework.py build` | 37 | 0 | all 2,685 recipes of ours are loaded, nothing switched off is left |
| `Elites` | 28 | 0 | |
| `Doors` | 25 | 0 | |
| `Tiers` | 22 | 1 | the test: it raised the tier by command first, which already gives the advancement. That the first deed gives it is not proved yet |
| `Bosses` | 16 | 3 | the test: one check, run three times, used a Harbinger that was awake. All healths are right, the Harbinger falls in 52.1 s |
| `TrialElites` | 63 | 10 | one fault in an elite: the Rift Stalker could not be hurt (COMBAT-051), repaired. The undertow pulled nobody; a likely cause is repaired, not proved. The rest was the test |
| `Gear` | 51 | 60 | the test: 58 tooltips were right but written as a sum, two checks read the health lost instead of the damage. The damage itself was right (EQUIPMENT-032) |
| `Arenas` | 28 | 2 | real findings, see below |
| `walk.py`, Ages 0 and I | 61 | 66 | three causes, see below |

An older queue ran `Tiers` and `Elites` a second time while `walk.py` and `rework.py build` were running. Each has its own folder and the results agree, but **times from those minutes do not count**.

**What `Arenas` found**
- *Cursed Pyramid in the drylands:* over 12 sites, 27% of the ground was more than 8 blocks off, against 15% in its own desert. The drylands are taken out in the fifth build (LEAD-063). Only new chunks change.
- *Cursed Pyramid in the lively dunes:* at one site 199 of 564 columns had air under the building, 21 blocks at most. Over 11 sites the ground is fine, with 18% off. It stays (LEAD-063): the prison has gaps of 20 blocks in its own snowy plains. **`Arenas` will fail there again** unless its limit changes.
- *Frosted Prison in the tundra:* passed.
- Blooming dunes, scorched dunes, the stratified desert and the ice spikes were not measured.

**The three causes in `walk.py`**
1. *Test:* it asked for all 42 quests with a wrong id. The quests are there. The route check now compares each id with the quest files.
2. *Test:* Create's recipes for use by hand leave out the block they make when they are asked for results. So the Andesite Casings never arrived, and most later steps failed. The route has enough casings, and so have the quest texts.
3. *Route:* it made the iron pickaxe at the crafting table the vanilla way. Create Weaponry switches that recipe off, and the static checks did not know this setting. The quest "Pressed for Time" tells the right way: four Iron Sheets in a Basin, then a Handle. The route follows it now. The same setting switches off 15 recipes, all iron, golden and diamond tools; no other is used in Ages 0 to III. The model reads the settings since the fifth build, which takes out two more recipes, for the Classic Blaze Enchanter.

**What it did show:** all steps of Age 0 but the quests work, sleeping, the way to the Nether and back, and the first deed, which raises the world tier to 1.

## 1. Progression
| What | How | Build | Result |
|---|---|---|---|
| 45 gates: nothing closing an age can be had without its part | files | fifth | pass |
| 88 rulings of the design are built | files | fifth | pass |
| Every id exists | files | fifth | pass: 20,379 items, 904 entities |
| No machine recipe hides another | files | fifth | pass; 59 harmless pairs, 22 of them judged one by one, 37 give the same thing |
| Ages 0 to III step by step, 244 steps, 67 quests | files | fifth | pass. Ages II and III were written by the Progression Architect |
| Quests: item in or before its age, links | files | fifth | pass: 876 items in 958 quests. 20 items the model cannot follow; `quest_flow.py` covers their source |
| All recipes load | game | fourth | **2,685 of 2,685**, 16,985 with those of other mods |
| Ages 0 to III in the game | game, `walk.py` | fifth and later | **pass, 342 of 342** |
| Recipes load on a server, and again after `/reload` | game | second | 16,832, then 16,836. That none of ours is missing was not compared |
| Switched off recipes are gone | game | fourth | pass. In the first build `mechanism_complex` was still there |

**Never run:** Ages IV to VII in any form step by step, the quest book in the game, an old save with the new quest book.

## 2. Renewable production
Each recipe was run 128,000 times in the game, on the first build and again on the fourth. The numbers are from the first; the fourth passed for all eight.

| Recipe | Result | Recipe unchanged since the first build |
|---|---|---|
| End stone powder | 0.4989 end stone (0.5), 4.02% pearl (4%) | yes, recipe unchanged |
| Crying obsidian | 1.5016 powder (1.5), 10.12% amethyst (10%) | yes |
| Soul sand | 12.68% glowstone (12.5%) | yes |
| Wither rose | 0.97% (1%) | yes |
| Glance | 79.9% lead, 80.0% lead nugget, 30.1% silver nugget (80, 80, 30%) | yes |
| Amber from bark | 30.08% (30%) | yes, dice only |
| Mithril scrap | 4.92% (5%) | yes, dice only |
| Wolfram nugget | fourth build: **1.5004** (1.5) | no, it moved from the press to the mixer (LEAD-048) |

The machine chose the right recipe each time, and the time was right for the four recipes that were crushed. "Dice only": heat, fluid and basin were not part of it.

| What | How | Build | Result |
|---|---|---|---|
| No circle makes more than it takes | files | fifth | pass |
| Chances and amounts equal the approved matrix | files | fifth | pass, 16 rows |

**Never run:** a real line for ten minutes, a full output, the recipes as EMI shows them. **Not checked by a tool:** that a renewable source stays slower than the trip for the same item.

## 3. Combat
| What | How | Build | Result |
|---|---|---|---|
| Rules of the world tiers | 47 checks outside the game | third | pass |
| Tier data: mobs, biomes, loot against the installed mods | files | third | pass: 7 tiers, 15 deeds, 35 mobs held to a rule, 4 elites, 2 of them switched off |
| Tiers on a server: commands, order of deeds, light, spawn rule, unknown mob | game | second | 11 checks, pass |
| Tier and deeds survive a restart | game | second | pass |
| Weapon and armor values, 55 changes | files, `equipment_check.py`, run again by QA | fifth | pass, 55 of 55 |
| What each boss drops, against what the Creative Blaze Cake and the Convergence Armor take | files, `worldtiers/test/boss_loot.py` by the Combat Designer, run again by QA | fourth | pass, every drop is certain |

`Tiers`, `Elites`, `Doors`, `Bosses`, `TrialElites`, `Gear` and `Arenas` ran, see both lists of runs above; `EliteLooks` too. What a boss drops was only read, never seen in the game. **For a person:** whether fights are fair and fun.

All nine elites exist since the fourth build. `TrialElites` passes, and all nine are switched on (`538b815`).

**Left for a later version (LEAD-061):** new moves and phases for bosses. Bosses keep their own moves; only health, damage and limits changed.

## 4. Visuals
| What | How | Build | Result |
|---|---|---|---|
| Textures and models read by script, contact sheets | files, by the Visual Designer | before the fourth | `VISUAL-AUDIT.md`: 26 missing models and textures are left, each with its reason; no player meets them |
| Resource packs can be built | files | third | built, 33,800 files |

`scenes.py pictures` ran: 68 passed, 1 failed, see above. **Written, never run:** `scenes.py frames`. **For a person:** everything about looks: Ashen, stone, leaves in the sun, the shader, the elites.

## 5. Compatibility
| What | How | Build | Result |
|---|---|---|---|
| The pack starts and makes a world | game | fourth | pass, 192 mods. Voxy and HDR were left out, because they do not run in a hidden window |
| A server starts | game | second | twice, ends cleanly |
| Errors in the server log | game | second | first start: 64 lines, 57 of them recipes for mods that are not installed (known, about 66 before). Second start: 4. Nobody has gone through the rest one by one |
| Our own mods for faults with players and servers | reading the code | second | no unguarded packet, no client class on a server. B10, B13, B15 to B19 are repaired, B13, B15 and B17 tried in the game; B12 repaired, not run; B20 is for the two-player test |

**Never run:** a client joining the server, two players (watch B20 there), Voxy and HDR with this pack.

## 6. Performance
| What | How | Build | Result |
|---|---|---|---|
| Tick time, memory, start, `/reload`, old against new | `perf.py`, written today | - | **never run** |
| Frame time, old and new shader list | `scenes.py frames` | - | **never run** |
| Slow places in our own mods | reading the code | second | B13, B15, B16 and B18 are repaired in the fourth build, B19 in the fifth. B13 and B15 are faster in the game, see above. B16, B18 and B19 were not tried there |
| Block XP's marks grew with every world (B17) | reading the code, Minecraft's explosion too | fourth | confirmed, and repaired in the fifth build. **Pass** in the game, `Marks` |
| The limit for store requests (B16) | 6 checks outside the game | after the third | pass |
| Our menus with a large storage, old jars against new (B11, B12, B14) | `load.py` | fifth | B14 inside its limit, B11 at its limit, B12 not measured. B12 is repaired after it, **not run** |

The only times known are from the second build: the server was ready 12 seconds after loading its world the first time and 5 the second time. There is no old number to compare with, so they say nothing about "slower than before".

## What to run next
1. `Marks` (B19) and `load.py` (B11, B12) again with the repaired tests. `load.py` takes about 80 seconds longer for each start than before.
2. `run.py main main --all` and `Terminals`: the existing tests of Nexus and the terminals, because Nexus was repaired.
3. `perf.py`: about 40 minutes by estimate, on a computer that does nothing else. `scenes.py frames` for the frame time.
4. An old save with the new quest book.
5. A person plays Ages 0 and I.

Before the rework goes to players I would not accept less than `walk.py`, `Tiers`, `Gear`, `Marks`, the server restart, `perf.py` and point 5.
