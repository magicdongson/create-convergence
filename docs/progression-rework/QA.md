# Quality assurance

Owner: QA Engineer. Written 2026-12-27 against `DESIGN.md` version 2, before any change of the rework was built.

**State, third merged build (`a027099`):** all nine static checks pass. This build has never been started. What ran, on which build and with what result: `TESTING-REPORT.md`.

## 1. How to check a build

Static, about 65 to 80 seconds with the generator, at most about 0.5 GB per job:

```
export PYTHONIOENCODING=utf-8
python docs/progression-rework/tools/static_check.py --progress
```

| Check | What it asks | Passes when |
|---|---|---|
| `ids` | `validate.py`, quests included | every id exists |
| `gates` | 45 gates of `DESIGN.md` sections 2, 10 and 11; purple chalk must be possible without the End | the item cannot be had without what the gate asks for |
| `loops` | the growing circle search with stone, wood, water and lava free | no circle grows |
| `conflicts` | two active recipes with the same machine and the same input, unless they give the same amount of the same thing or stand in `expected.py`, `FINE` | none |
| `chances` | outputs, chances and ticks against `renewables.json` and the approved wolfram and mithril recipes; no such metal without a seed of it; a glance slab pays at most half a block | equal to what was approved |
| `rulings` | 88 lines for the changes of `DESIGN.md` sections 10 and 11 that a file can show: recipes, loot, Pech trades, tags, biomes | all made |
| `route` | `route.tsv` played on paper: every step may only use what an earlier one brought; no closing item before its age | none |
| `quests` | each quest's items in or before its chapter's age; missing links; recipes of ours that nobody can use | none |
| `decisions` | everyone's log in `decisions/`, compared with git history | every log there, numbers rising, fields complete, nothing deleted |

- It finds the mods folder and Prism's data folder by itself, also from a worktree. If it cannot, it names what is missing. `PACK_MODS` and `PRISM_DATA` overrule it.
- Exit 0: all passed. 1: something failed. 2: a check could not run, which is not a pass.
- Every failure is marked OLD (already in `qa/baseline.json`) or NEW. The end lists recipes added, gone or changed and jars changed since the baseline.
- `--build DIR` uses an existing generator output, `--only gates,loops` runs a part, `--model` checks the plan instead of a build.
- `--only decisions` takes a second and needs no build. `tools/decisions.py --own NAME` checks one log on a branch that lacks the others. A log that fails is never excused by the baseline.
- **For the lead, after a merge:** `python docs/progression-rework/tools/decisions.py --index` writes `decisions/INDEX.md`.
- It works on copies. It draws no quest pictures in the repository and compares `git status` before and after.
- `test_static_check.py BUILD_DIR`, with the generator output from before the rework (`c6c2161`), plants a fault for each check and proves that it is found (45 of 45, about 2 minutes). Run it after changing a check.
- Conflicts leave out machines where the player picks the result: stonecutter, saw, End anvil, blueprints, pots, rituals. Sequenced assembly is left out as well. That the End anvil lets the player pick was not checked in its jar.

## 2. Baseline before the changes

**Third merged build** (`a027099`): all nine checks pass, nothing is open. **Second** (`ba01f5b`): only `conflicts` failed, 5 real ones (B21 to B23).

**First merged build** (`63e28fa`): `ids`, `loops`, `chances`, `quests` and `decisions` pass. `gates` 2 open (Abyss Eye, Flame Eye), `rulings` 29 open (changes 24 to 55), `conflicts` 5 real ones (B21 to B23). The rest of this section is the state before the rework.

194 jars with Ultimate Factory 2.2.4, 15,944 active recipes. Stored in `qa/baseline.json`. Saved again from the same old build when the checks for section 11 were added, so the numbers are higher but the build is not worse. Merged work, such as the arena biomes, is not in it.

| Check | Result |
|---|---|
| Generator | 3,371 recipes, identical to the committed `build-data` |
| `ids` | **pass**, all ids resolve |
| `gates` | 17 of 44 open, listed below |
| `loops` | 1: crying obsidian gives 37.5% amethyst (B01) |
| `conflicts` | 66 pairs, 39 of them with the same result |
| `chances` | 16 lines, all approved changes that are not built yet |
| `rulings` | 80 of 87 not made yet |
| `quests` | 187, of which 183 were no fault of the quests (see B05); 3 missing links, 1 item from a later age |
| `dupe_check.py` | pass without free materials |

A failing baseline is expected here: the checks describe the target.

Open gates: brass (alloy kiln), precision mechanism (chests), tesla coil without a precision mechanism, netherite (Sculksaur), apparatus without electrum, levitite, terminite, eyes of ender (cinderpearl), end stone and shulker shells without the End, gyroscopic mechanism without mithril, skyward key without the gyroscopic mechanism; from section 11: apparatus without mithril nuggets, Outer Lands without mithril, dragon breath without the End, abyssal sacrifice without the abyss eye, burning ashes without the flame eye. The End without the Nether is one line; it now counts chests and traders too.

**The plan itself** (`--model`): all 44 gates hold once all rulings are made. Ways left open by ruling are listed by name in `tools/expected.py` and printed by the check.

The model does not see villager trades read from code, drops made in code or players trading. It could not follow 20 quest items, for example buckets and Ars charms.

## 3. Game tests

How to add one: `convergence-src/nexustest/README.md`. A new class is found by its name.

Build the jars once: `tools/build.sh nexus nexustest questitems`. All results go to `testrun/`.

| Command (in `convergence-src/nexustest`) | Covers | Memory free | Time (estimate) |
|---|---|---|---|
| `python rework.py check` | what is missing before a start; starts nothing | - | seconds |
| `python rework.py build --slot` | all our recipes loaded, switched off ones gone; outputs counted | 10 GB | 5 min |
| `python rework.py restart --slot --server FOLDER` | client joins a dedicated server, server restarts, data compared | 15 GB | 12 min |
| `run.py NAME dedicated ...` | existing test: terminal and Nexus over the network | 14 GB | 10 min |
| `python walk.py --slot` | the way through the ages with nothing but its own steps; Ages 0 to III (`PROGRESSION-WALK.md`) | 10 GB | 5 min |
| `python walk.py check` | the same on paper, and what is missing before a start; starts nothing | - | 1 min |
| `python run.py tiers Tiers --all --without voxy --without hdr_mod --heap 7` | Combat: gate, darkness, spawners, deeds, early deeds, advancements | 10 GB | not known |
| `python run.py elites Elites --all --without voxy --without hdr_mod --heap 7` | Combat: both elites, every move once, wind-up in ticks, drops, limits, Peaceful | 10 GB | not known |
| `python arenas.py --slot` | World: pyramid on dunes, prison in tundra, ground under the base; `DIMENSIONS.md` section 9 | 11 GB | not known, stops after 40 min |
| `python scenes.py pictures --slot --old FOLDER` | Visual: the same scenes with the old and the new packs, side by side | 12 GB | 20 min |
| `python perf.py --slot` | tick time, memory, start and `/reload`, the build before the rework against this one on copies of one world | 10 GB | 40 min |
| `python run.py marks Marks --all` | Block XP forgets placed blocks that are gone (B17), the recipe book after `/reload` (B19) | 10 GB | not known |
| `python load.py --slot` | our own menus with 9,720 slots and up to 4,000 kinds of items, old jars against new: B11 to B15 | 10 GB | 15 min |
| `python run.py NAME Gear ...`, options as for `tiers` | Equipment: values in the tooltip and in the fight, two guns, Protection | 10 GB | not known |
| `python run.py NAME Bosses ...`, also `TrialElites`, `Doors` | Combat: health of the eight Cataclysm bosses, the Harbinger's limits; the two elites on trial; doors | 10 GB | not known |
| `python scenes.py frames --slot --old FOLDER` | Visual: frame times with the old and the new shader list | 12 GB | 3 x 15 min |

**None of the tests written for the rework has run except `rework.py build`**, once, on the first build. All classes compile together.
- `Tiers` and `Elites` need the generator output and a `worldtiers.jar` of the Combat Designer's commit `c479456` or later. So does `rework.py restart`, which asks `/worldtiers status`.
- `--old` is only read. The packs are copied from there into `testrun`.
- **For a person:** `tiers_title`, `elite_slagback`, `elite_slagback_pour`, `elite_marshal`, the two arenas and all side by side pictures.

`rework.py` refuses to start without `--slot`, without the memory, or with a server folder that is not marked as a test server. **Never point it at the live server.**

**Chance test.** 128,000 runs per recipe. The tolerance is five standard deviations of the binomial distribution, so a correct chance fails about once in 1.7 million outputs. Create rolls each output on its own, so each is judged on its own.

| Stated | Tolerance | What it surely finds |
|---|---|---|
| 1% (wither rose) | ±0.14 points | a chance off by a fifth in 98 of 100 runs; an error of a tenth is mostly missed |
| 4% (ender pearl) | ±0.27 points | a chance off by a tenth in 98.6 of 100 runs |
| 10% and more | ±0.42 to 0.70 points | a chance off by a tenth, practically always |

What it exercises: for crushing, Create's own controller block takes the item, picks the recipe, sets the time and applies the result; the wait between is skipped. For haunting, the fan's own processing step. For amber, wolfram and mithril, **only the recipe's dice**: heat, fluid and basin need a person.

**Performance test (`perf.py`).** The old build comes from git (`c6c2161`): its own jars, its settings, no Ultimate Factory, no `worldtiers`. It makes one world with a fixed seed; then old, new, new, old each play a copy of it.
- Measured on the server, from the first to the last listener of each tick: nothing going on, 60 furnaces and 60 millstones, 100 mobs in a hall, and two minutes of natural spawning at night. Also memory after a full clean-up, start, opening the world and `/reload`.
- "Slower" needs three things: worse by more than 10%, by more than a small fixed amount (0.3 ms for a tick), and by more than two runs of the same build differ. Otherwise it says "same" or "unclear"; then use `--rounds 2`.
- **Not covered:** several players, large networks, a long session, frame rate, Voxy, tiers above 0 and the elites. The world is new, not one that was played for weeks.
- While mobs spawn, the two builds have different ones, because the tiers hold some back. Their number is printed beside it.

**Measurement for large storages (`load.py`).** Six vaults of 81 blocks at one Crafting Terminal. Two starts: `nexus`, `brassterminal` and `supergear` from `a027099`, then the repaired ones.
| Bug | Measured | Repair when more than |
|---|---|---|
| B14 | server time for one look of an open terminal at the whole storage, every 10 ticks | 2.5 ms, a twentieth of a tick for one player |
| B11 | the longest frames while the storage changes once a second | 33 ms, two frames at 60 a second |
| B12 | ticks until the search for what can be made ends, while the storage changes twice a second | 200 ticks, or it never ends |

It also times B13 and B15 with both sets of jars, and checks that a removed backpack and a switched effect still show at once.

**Restart test.** Compares inventory, experience, locked slots, a chest, a vault, a Crafting Terminal, a firebox and, once built, the world tier. Supergear's own saved state is not compared.

### The test server: nothing has to be downloaded
The original instance holds a finished server in `testrun/server`. Read only on 2026-12-27, nothing copied:

| Part | Result |
|---|---|
| Minecraft server 1.21.1 | there, 51,627,615 bytes, SHA-1 `59353fb4...dc05c`, as in Mojang's address |
| Mojang's name tables | there, 7,456,063 bytes; no published checksum to compare with |
| 70 libraries of NeoForge's installer, 30 inside the server jar | all there, all checksums fit |
| Prepared files (NeoForge 21.1.268, `extra`, `slim`, `srg`, `unpacked`) | open without errors; `extra` and `slim` fit their recorded checksums |
| Everything the start file `win_args.txt` names | there |
| Last start | reached "Done" on 2026-12-24 |

**The test server is `C:/mc-test-server`**, set up by the lead with the user's approval on 2026-12-27 (`TRACKER.md`): libraries and accepted EULA from there, 102 files compared; mods and config from this instance, without the client-only mods of `HANDOFF.md`, "Leave out". `questitems` is one of them: it only runs on a client, and the restart test does not need it on the server. It has started twice alone, and tier and deeds survived. After each merge: copy the changed jars into its `mods`, remove its `world`, then `rework.py restart --slot --server C:/mc-test-server`, with 15 GB free. **No client has joined it yet.**

**The server folder** needs a file `TEST-SERVER`, an accepted `eula.txt` (the user accepts it), `online-mode=false`, `server-ip=127.0.0.1`, `server-port=25599`, a flat world type, no old `world`, and the merged build without the client-only mods listed in `HANDOFF.md`.

## 4. Test matrix for section 15 of the brief

State: **static** = checked by files, repeat on each merged build. **ready** = test written, not run. **person** = only a player can judge it. **missing** = no test yet.

### Progression
| Point | Tool | Pass when | Memory | Who | State |
|---|---|---|---|---|---|
| Early game achievable | `gates`, `quests`, `route`, `walk.py`; then a new world | Age 0 and I finished without outside items | 10 GB | user | static + person |
| Manufacturing branches work | `ids`, `rework.py build`; then one line per age | each branch's closing item made by machine | 10 GB | lead, user | ready + person |
| Cross-mod dependencies | `gates`, `ids` | 45 of 45 | - | QA | static, passes |
| Advanced recipes obtainable | `what_if.py`, `gates` | nothing lost | - | QA | static, nothing lost |
| No critical path closed | `what_if.py` | every target reachable | - | QA | static, passes |
| No bypasses | `gates`, `loops` | none | - | QA | static, passes |
| Earlier technology stays relevant | `uses.py`; judgement | signature parts used in two later ages | - | Progression Architect | static + person |
| Bosses balanced | `Bosses`; fight in gear of the age | see combat | 10 GB | user | ready + person |
| Enemy tiers unlock | `worldtiers` tests of `COMBAT.md` 6 | tier follows the deeds, survives a restart | 15 GB | Combat Designer, QA | ready |
| Dimensional progression | `gates`; enter each dimension | no entry before its age | 10 GB | user | static + person |
| Quest dependencies | `quests` | no NEW line | - | Quest Designer | static, passes |
| Endgame achievable | `gates`; then a full play-through | four Convergence pieces made | 10 GB | user | static + person |
| Renewables unlock at their stage | `gates`, `chances`, `rulings` | equal to the matrix | - | QA | static |
| Renewables do not replace mining, exploring or bosses | output per hour in `RENEWABLES-MATRIX.md`; play | the trip stays the faster way | 10 GB | Recipe Engineer, user | person |

### Renewable resources
Applies to: crying obsidian, soul sand, wither rose, end stone, amber, glance, wolfram and mithril (each with a seed of the same metal). Aluminium is not approved.

| Point | Tool | Pass when | Memory | Who | State |
|---|---|---|---|---|---|
| Input obtainable | `gates`, matrix | reachable in its age | - | QA | static |
| Processing method | `rework.py build` | the machine picks this recipe and its time | 10 GB | QA | ready; amber, wolfram, mithril: person |
| Quantities | `chances`, `rework.py build` | equal to the matrix | 10 GB | QA | static; 8 measured on the first build, wolfram has to be measured again |
| Distribution | `rework.py build` | inside the tolerance | 10 GB | QA | ready |
| Repeated automation | real wheels, fan and basin for 10 minutes | no stop, no loss | 10 GB | user | person |
| Output routing | same line with a full output | it waits and loses nothing | 10 GB | user | person |
| No loops | `loops` | none | - | QA | static, passes |
| Visible in the recipe viewer | `run.py NAME recipes` writes what EMI shows | recipe and chance in `recipes.json` | 10 GB | QA | existing test, not run; the pack shows EMI, not JEI |
| Fits recipes further on | `ids`, `gates` | output used as intended | - | QA | static |

### Combat
| Point | Tool | Pass when | Memory | Who | State |
|---|---|---|---|---|---|
| Enemy and boss health, damage | compare values with `COMBAT.md`, then fight | values equal; time to win as planned | 10 GB | Combat Designer, user | ready (`Bosses`, `Elites`) + person |
| Weapons, armor | `equipment_check.py`, `Gear`, then fight | no item of an age beats the next | 10 GB | Equipment Designer, user | static + ready + person |
| Elites | `Elites`, `TrialElites`, then a fight | signs visible, each move can be avoided | 10 GB | Combat Designer, user | ready + person |
| Spawn conditions | `/worldtiers check`, spawn count per tier | nothing below its tier, no spawner broken | 10 GB | Combat Designer | ready, without the count per tier |
| Boss rewards | loot table rolls | each drop from `COMBAT.md` | 10 GB | Combat Designer | missing |
| Difficulty steps | play from one tier into the next | hard, but no wall | 10 GB | user | person |

### Visuals
A person has to look at every row. Pictures can be made with `run.py --packs --shaders`, but "fits" is a judgement.

| Point | Tool | Pass when | Memory | Who | State |
|---|---|---|---|---|---|
| Ashen look, stone background | Ashen beside modded ore | no seam, no foreign stone | 10 GB | user | person |
| SSS, shader | leaves at sunset, Eclipse on | light shines through, no black blocks | 10 GB, graphics card | user | person |
| Models, items, GUI | pictures of the changed ones | same style | 10 GB | Visual Designer, user | person |
| Missing textures | game log and `tools/visual_audit.py` | no missing texture or model of ours | 10 GB | Visual Designer | missing |

### Technical
| Point | Tool | Pass when | Memory | Who | State |
|---|---|---|---|---|---|
| Crashes | every game test | reaches `DONE`, no crash report | 10 GB | QA | ready |
| Recipe errors | server log | about 66 known lines, none of ours | 15 GB | QA | ready |
| Quest errors | `ids`; `run.py NAME quests` | none | 10 GB | QA | static; existing test not run |
| Slower than before | `perf.py`, `scenes.py frames` | not more than 10% worse | 10 GB | QA, lead | ready |
| Multiplayer | `rework.py restart`, `dedicated` | all pass | 15 GB | QA; user for two real players | ready + person |
| Configuration | `rulings`; start with a fresh `config` | settings as decided | 10 GB | QA | static + ready |
| Resource packs load | `run.py --packs`, log | no pack rejected | 10 GB | Visual Designer | missing |
| Changed systems together | `PROGRESSION-WALK.md` | - | 10 GB | user | person |

## 5. Bug list

### What a player can really meet: recipes and dead ends
**None is left in the third merged build.** This is the list from the second. Everything else in these two checks was judged harmless (B05, B06).

| Id | What the player sees | Owner | State |
|---|---|---|---|
| B21 | A gravel slab cannot be crafted, flint comes out instead | Recipe Engineer | fixed in the third build |
| B22 | A straw block cannot be crafted, a rice bale comes out instead | Recipe Engineer | fixed in the third build |
| B23 | Nether gold ore and Thaumaturge's two quartz ores: one of two results in Immersive Engineering's crusher, not known which | Recipe Engineer | fixed in the third build |
| B24 | The quest `ie.armor` asks for a steel chestplate that can no longer be made | Quest Designer | fixed in the third build |
| B25 | The quest `b.empty` says six Iron Sheets for an empty Blaze Burner; the recipe takes four | Quest Designer | fixed in the third build |

**No dead end among recipes is real.** The new one, `convergence:deploying/super_enchanting_template`, is fine: its Block of Super Experience is made by lightning, in the code of Create: Enchantment Industry.

Severity: high = breaks a gate or a decision; medium = players notice; low = small. State: open, planned (already in `DESIGN.md`), to confirm. Paths are under `convergence-src/`. Nothing was fixed: the code belongs to others.

### Recipes, loot and quests
| Id | Severity | Finding and evidence | Owner | State |
|---|---|---|---|---|
| B01 | high | Growing circle: fire essence, magma block, obsidian, crying obsidian, 0.375 amethyst, source gem, fire essence. Check `loops`. | Recipe Engineer | fixed in the merged build |
| B02 | high | Finished precision mechanisms also lie in `create_thaumaturgy:chests/foundry_hall` (2 of 17, 4 to 6 rolls), `create_thaumaturgy:chests/silent_engine` (1 of 16), our own `convergence:chests/legendary_station` (2 of 15) and `create_thaumaturgy:entities/brass_colossus`. Ruling 17 names only `engineers_vault` and `foundry_vault`. | Recipe Engineer | decided by LEAD-028: the two chests lose them, the station and the Colossus keep theirs |
| B03 | medium | Quest `a.wolfram` in the Andesite chapter asks for a wolfram ingot, planned for Age II. | Quest Designer | fixed in the merged build |
| B04 | medium | Missing quest links `a.saw`, `a.chute` to `a.sheet`, and `b.arm` to `b.sheet`. | Quest Designer | fixed in the merged build |
| B05 | - | **My mistake, corrected.** The 183 "dead ends" are not quests. They are our own comfort recipes, 180 for woods and slabs and 3 that turn an old copy of a metal into the kept one, whose input has no source the quest tool knows. 99 of the 183 inputs can be had by my model. The rest are trees grown by code, aging copper, coloured chalk and world slabs, which no file shows. None of it costs a player anything, so nothing is left to do. | - | closed |
| B21 | medium | `terrain_slabs:gravel_slab` can never be crafted: our `convergence:qol/crafting/flint` takes the same three gravel in a row and wins. Suggestion: four gravel in a square for the flint, if that is free. | Recipe Engineer | fixed in the third build |
| B22 | medium | `kaleidoscope_cookery:straw_block` can never be crafted: our `farmersdelight:rice_bale` takes the same nine panicles and wins. It is only left in village chests, and `kaleidoscope_chinesefood:straw_bed` needs it. | Recipe Engineer | fixed in the third build |
| B23 | low | Two recipes for one ore in Immersive Engineering's crusher, and no file shows which one runs. `minecraft:nether_gold_ore`: 2 gold dust or 3 crushed raw gold. `thaumaturge:ore_quartz`: our 2 quartz or its own 3 with sulfur. `thaumaturge:deepslate_ore_quartz`: 3 quartz or 3 with sulfur. Suggestion: take the ore out of the general recipe. | Recipe Engineer | fixed in the third build |
| B24 | medium | Quest `ie.armor` (`qc_immersive.py:130`, side quest) asks for `immersiveengineering:armor_steel_chestplate`. EQUIPMENT-017 removed its recipe, and nothing else gives it. Its text also says every Protection Pixel suit starts from it; they now start from Create Alloyed's set. Suggestion: ask for `alloyed:steel_chestplate` and change the two sentences. | Quest Designer | fixed in the third build |
| B25 | low | `qc_main.py`, quest `b.empty`: "Six Iron Sheets around netherrack". `create:crafting/kinetics/empty_blaze_burner` takes four. Found by the Progression Architect. | Quest Designer | fixed in the third build |
| B06 | medium | **Sorted: 64 pairs, 59 harmless, 5 real.** 37 give the same thing in the same amount. 22 were judged one by one, with the reason in `tools/expected.py`, `FINE`. The five real ones are B21 to B23. | - | sorted |
| B07 | low | Aeronautics' and Ultimate Factory's end stone crushing share an input. | Recipe Engineer | fixed in the merged build |
| B08 | low | Wither rose chance: `PROGRESSION.md` says 25%, the matrix and ruling 46 say 1%. The check uses 1% (QA-016). | Progression Architect | only the text of `PROGRESSION.md` is left |

### Our own mods, found by reading
Sizes are estimates. No unguarded packet, wrong menu id or client class on a dedicated server was found.

| Id | Severity | Finding | State |
|---|---|---|---|
| B10 | medium | `alloygear/.../AlloyBonuses.java:271, 283`: the bronze mining bonus counts blocks in saved data that only the server writes, while mining speed is also worked out on the client. The client never sees the bonus, so it probably does nothing. | repaired by the Equipment Designer in `a85d965` |
| B11 | medium | `brassterminal/.../client/TerminalEmi.java:47` and `nexus/.../compat/EmiCompat.java:59` give EMI the whole storage as inventory. EMI then tests every matching recipe in one frame when an amount changes. | measured on the fifth build with 4,000 kinds: about 34 ms for the frame of a change, limit 33. No repair touched it; `load.py` measures three rounds now, then decide |
| B12 | medium | `nexus/.../client/RecipeBook.java:129-148` starts its search again at each change of the inventory. On a busy network it may never finish. | repaired, **not run**: a search that runs goes on to its end, then starts again. Before, each change threw it away. It never stopped the game: at most about 3 ms of each tick |
| B13 | medium | `nexus/.../client/NexusScreen.java:755, 769` with `supergear/.../Buffs.java:67` builds the list of all effects every frame. | repaired in `3adfd19`: built again only when a switch, the config or the language changes |
| B14 | medium | `brassterminal/.../TerminalMenu.java:137-154`: each open terminal scans the network and reads every slot again every 10 ticks, also when nothing changed. Several players at one large network each pay for it. | measured on the fifth build: 2.36 ms every 10 ticks for 9,720 slots, limit 2.5. No change |
| B15 | low | `nexus/.../NexusMenu.java:170, 204, 264`: describes all modules anew every tick for each open menu. | repaired in `2a44c4f`: Curios and Backpacked are described again only when something is different; still compared every tick |
| B16 | low | `brassterminal/.../Payloads.java:130-157`: no limit on how often a client may ask to store or restock. Each request sends the full contents of all storages nearby. | repaired in `dbe2b48`: each kind at most ten times a second for one player |
| B17 | low | `blockxp/.../BlockXp.java:72, 102`: marks for placed blocks can stay and grow, for example when a block goes without being mined. `:236-254`: the rule cache survives a tag reload. | **confirmed**: an explosion takes a block without the event that clears its mark. Repaired in `eda7ab8`: marks on air and liquids go when the chunk loads, and a tag reload clears the rules. Marks of blocks that stand stay |
| B18 | low | `worldrules/.../LostGraves.java:51`: `/graves` copies all saved graves of the player with every item in them, with no waiting time. They are in memory, not in files, so it was less costly than I first thought. | repaired in `efe13a4`: the backups are copied at most every ten seconds, and again after a death |
| B19 | low | `craftingtree/.../TreeScreen.java:130` builds names for each comparison; `nexus/.../NexusScreen.java:394` and `RecipeBook.java:155` build full tooltips while searching (setting is off by default); `RecipeBook.java:103` keeps old recipes after `/reload`; `nexus/.../SortedCompat.java:157-187` uses reflection every frame. | repaired in `e555aaa`: the recipe book after `/reload`, Sorted's buttons are looked up once. Names and tooltips stay as they are (LEAD-062) |
| B20 | low | `nexus/.../StorageModule.java:127-137` swaps the open menu of every viewer for a moment and relies on being undone. Looks right; watch it in the two-player test. | no change (LEAD-062); watch it in the two-player test |

Not read: `Dishes`, part of `Depth` and the second half of `Infusions` (flavorbuffs), part of `Powers` (supergear), `AssemblyRecipe` and `Casting` (alloygear), the rest of `MountModule` (nexus). `QuestsAdapter` and the render types in shaderfixes were not judged.

## 6. Open questions
My own choices, such as tolerances, are in `decisions/qa.md`. No data file shows W10, W11 and W12, so the static check cannot cover them.

1. **Lead:** a test slot for `walk.py --slot` once more, for the three recipes of the Mechanical Crafter (10 GB).
2. **Lead:** `perf.py --slot`, 10 GB, on a computer that does nothing else for about 40 minutes.
3. **Lead:** `rework.py restart` with a client on `C:/mc-test-server` needs 15 GB of free memory.
