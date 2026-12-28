# The 16 deliverables: how far we are

Owner: Progression Architect. Checked on 2026-12-27 against the third merged build (`a027099`) and brought up to date for the fourth (`a5c6716`), by the files and not by the reports. The list is part VI of `BRIEF.md`.

**Checked again for the fourth build:** all nine static checks, the 55 equipment changes, the boss drops, the sources in the matrix, and that `convergence-1.0.0.jar` equals the generator's output. The last documents of the QA Engineer (14, 15 and the route for Ages II and III) are on their branch and not merged yet.

**In short**
- **Built:** the content of 1 to 13 is in the pack. All nine elites are switched on and passed their tests.
- **Documents:** all exist. The technical documentation (14) waits for each owner's check, the completion report (16) for the lead's summary.
- **Tested in the game: almost nothing.** The game started once with the first build, a server without players twice with the second. The third was never started. **The first test of the fourth (world tiers) was started on 2026-12-27 at 18:14**; no result was there when this was written. Nobody has played an age, fought a boss or looked at the new textures.
- All nine static checks pass on this build, my own run included. They prove that the files fit together, not that the pack is fun or runs well.

**Words:** "Built" means it is in the merged files. "Current" means the document describes this build. "In the game" counts only runs that took place.

## The list
| # | Deliverable | Where | Built | Current | In the game | Missing, owner |
|---|---|---|---|---|---|---|
| 1 | Progression redesign | `PROGRESSION.md`, `ROUTE.md`, `DESIGN.md` 2 | yes | yes, updated with this check | no | play-through: user, QA |
| 2 | Dependency graph | `dependency-graph.json`, `PROGRESSION.md` 6, `MATERIALS.md` | yes | yes, made again from this build | - | nothing |
| 3 | Updated recipes | `convergence-src/gen/modules/`, `convergence-1.0.0.jar` | yes: 110 recipes and 31 loot tables differ from the old pack; the jar equals the generator's output | yes | recipes of the first two builds loaded; 8 machine recipes measured, 7 still count | result of the first start of the fourth build: lead |
| 4 | Renewable expansion | `99b_renewables.py`, `99a_gates.py`, `ULTIMATE-FACTORY.md` | yes | yes | 7 of the 8 measured recipes. Wolfram moved to the mixer after its test (LEAD-048) and has to run again | long runs of the wolfram, mithril and amber lines: user |
| 5 | Renewable audit | `RENEWABLES-AUDIT.md` | yes: existing routes, gaps, problems; rejections are in the matrix | it describes the pack before the change, as an audit does | - | nothing |
| 6 | Decision matrix | `RENEWABLES-MATRIX.md` | yes: 112 rows, every field and all six scores filled | yes, 0 wrong sources | - | nothing |
| 7 | Recipe export | `RECIPE-EXPORT.md` | yes: all 110 changed recipes, old and new form; Ultimate Factory's 37 sorted into changed, off and unchanged | all but the loot tables of the five new elites (R5). Nothing else in recipes or loot changed since the third build | - | R5: Recipe Engineer |
| 8 | Quest book | `qc_*.py`, `minecraft/config/ftbquests/`, `QUESTBOOK.md` | yes: steps 1 to 12 of 13, chapter for the tiers, five new factory quests | yes | no | step 13, the book in the game with an old save: QA, user |
| 9 | Combat | `worldtiers`, `96b_world_tiers.py`, `cataclysm-common.toml`, `COMBAT.md` | yes: seven tiers, 35 gated mobs, eight bosses' values, nine elites, all on. Bosses keep their own moves (LEAD-061) | yes | tiers and restart on a server without players (second build); no spawn, no fight | tests of tiers, elites and bosses in the slot, then seven elites to switch on: lead |
| 10 | Dimensions | `DIMENSIONS.md`, `95c`, `95d`, `84`, `99e` | yes: order, goal, gear, enemies, bosses and rewards for all five | yes | no | arenas on the ground, new chunks: test slot |
| 11 | Equipment | `EQUIPMENT.md`, `equipment/*.tsv`, `alloygear`, `89b`, `89c` | yes: 55 of 55 changes, checked with `equipment_check.py` | yes | no | feel of the fights: user |
| 12 | Ashen pack | `tools/packs/ashen.patch`, `ashen_rules.py`, `Convergence Fixes`, `eclipse.patch` | yes; the bundle on this PC is newer than the last art change | yes, `VISUAL-AUDIT.md` | no | pictures and frame rate: test slot |
| 13 | Own mods and scripts | `convergence-src/`, 17 mods | yes; every jar holds the classes and files of its source | yes | `worldtiers` as in row 9; `alloygear`'s new values no | nothing |
| 14 | Technical documentation | `TECHNICAL.md`, the READMEs | yes, on QA's branch (`74553c7`) | yes for the fourth build | - | merge; then seven owners check their part |
| 15 | Testing report | `TESTING-REPORT.md`, `QA.md` | yes | for the fourth build on QA's branch | - | merge; new results after each run in the slot: QA |
| 16 | Agent completion report | `agents/*.md` | all nine exist | mostly | - | the summary at the end: lead. Each agent brings their own up to date |

## Gaps an agent can close without the game
"Done" means that I found the change in the owner's commit. All of these commits are in the fourth build. None of it was tested in the game so far.

| Id | Gap | Owner | State |
|---|---|---|---|
| R1 | Eight loot tables missing in `RECIPE-EXPORT.md` | Recipe Engineer | done, `b71fc2b`: all eight are there |
| R2 | `CONVERGENCE-README.md`: electrum, Tesla Coil, gyro, number of quests | Recipe Engineer | done, `b71fc2b` |
| R3 | Matrix: loot tables named that no longer give the item | Recipe Engineer | done, `b71fc2b`: 33 corrected, and a check against the build |
| R4 | Hide `ars_nouveau:planarium_projector` in the recipe viewer: it has no name and no source | Recipe Engineer | done, `ed7947c` |
| R5 | `RECIPE-EXPORT.md` lacks the loot tables of the five new elites: `gale_tyrant`, `hexbound_cantor`, `rift_stalker`, `tide_reaver`, `unblinking_guardian` | Recipe Engineer | **open**, new with the fourth build |
| Q1 | `QUESTBOOK.md` line 3 | Quest Designer | done, `22de4a2` |
| Q2 | How to call a boss again, and four cakes for the set | Quest Designer | done, `22de4a2` |
| C1 | `COMBAT.md`: rematches | Combat Designer | done, `64f87e2`. They are open from the first win |
| C2 | Does each boss drop what the cake and the armor need? | Combat Designer | done, `64f87e2`: `boss_loot.py`, 19 bosses, every drop certain. It found an error in my route: eight Portal Shards, not four. Corrected |
| C3 | README for `worldtiers` | Combat Designer | done, `64f87e2` |
| W1 | `DIMENSIONS.md`, section 1 and the elites | World Designer | done, `9a3a3c0` |
| V1 | Missing models and textures | Visual Designer | done, `4d3c70c`: one fixed, the others explained |
| T1 | Testing report; `QA.md` brought to this build | QA Engineer | done, `b6c6331` |
| T2 | Test for tick time and memory, old build against new | QA Engineer | written, `b6c6331`: `perf.py`, about 40 minutes by QA's estimate. **Never run**, waits for the slot |
| L1 | Owner for the technical documentation | Lead | done: QA (LEAD-060) |
| L2 | `TRACKER.md` | Lead | done, `a081736` |

## Demands of the brief that had no owner
| # | Demand | Now |
|---|---|---|
| 1 | Elites for every stage (9) | **done** in the sixth build: all nine are on, tested in the game (`EliteSpawns`, `Elites`, `TrialElites`, `EliteLooks`) |
| 2 | Abilities, phases and encounters of bosses (9) | **left for a later version** (LEAD-061). Only health, damage and limits were changed; to be named in the final report |
| 3 | Bosses for groups | stays "later" by ruling; to be named in the final report |
| 4 | "Optimize expensive inventory operations and synchronization" (Agent 8) | B10, B13, B15, B16 and B18 are repaired in the fourth build. B17 and part of B19 are repaired on QA's branch (LEAD-062). B11, B12 and B14 wait for a measurement in the slot (`load.py`): QA |
| 5 | Technical documentation (14) | written by QA (LEAD-060), see the list |
| 6 | Matrix updated with every new source (8.3) | done with R3 for loot tables |
| 7 | "New high-quality creatures when necessary" (9) | none, all elites are built on mobs of the pack. Fine by the brief, which prefers existing assets |
| 8 | JEI shows the recipes (14) | the pack has EMI; the test exists and waits for the slot. QA |

## Only the game can answer
In this order, because each step needs the one before:
1. The fourth build loads: game, then server with a client (15 GB free memory).
2. Ages 0 and I by script, then II and III. The lines for II and III are in QA's `route.tsv`, and their game test knows the new machines (`5a866b4`, not merged). It compiles and has not run.
3. Tiers, elites, bosses, gear, arenas.
4. Pictures, shader, frame rate, tick time against the old pack.
5. The old save with the new quest book.
6. A person plays it. Whether an age is fun, a boss fair and a trip worth it, no script can say.

## Before the branch is pushed
`packdata.pickle` (19 MB) is still in the local history of the branch (`TRACKER.md`). Pushing needs the user's yes.
