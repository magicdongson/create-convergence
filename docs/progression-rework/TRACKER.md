# Tracker

Owner: Lead Coordinator. Updated 2026-12-27, after the sixth merged build. Decisions: `decisions/INDEX.md`. Final deliverables: `DELIVERABLES.md`.

| Agent | Status | Now |
|---|---|---|
| Lead Coordinator | Testing | game test queue, merges |
| Progression Architect | Awaiting results | waits for the play-through |
| Recipe Engineer | Awaiting results | waits for the game tests |
| Combat Designer | Awaiting results | waits for the game tests |
| Visual Designer | Awaiting results | waits for the pictures |
| QA Engineer | Implementing | bugs in our mods, testing report, TECHNICAL.md |
| World Designer | Awaiting results | waits for the arena pictures |
| Equipment Designer | Awaiting results | waits for the game tests |
| Quest Designer | Awaiting results | waits for the game tests |

## Milestones
- [x] Separate instance and branch, base check passed
- [x] Audits merged, renewables matrix approved
- [x] First merged build: changes 1 to 23, renewables, world tiers, new textures
- [x] Second merged build: changes 24 to 55, equipment, bosses, first elites
- [x] Third merged build: maze rewards, kairite, terminite, quest steps 7 to 12. All static checks pass
- [x] Fourth merged build: nine elites, seven of them off; repairs in our own mods. All static checks pass
- [x] Fifth merged build: repairs after the first game tests
- [x] Sixth merged build: a hurt chest no longer doubles damage, nine elites switched on and tested
- [ ] Dimensions, combat and looks checked in the game
- [ ] Whole progression played through in a test world

## What was tested
| Test | Build | Result |
|---|---|---|
| Static checks | sixth | all nine pass |
| World tier data | sixth | passes |
| Game, single world, 192 mods, without Voxy, HDR, shader | first | starts, 2,668 of 2,668 recipes load, 8 machine recipes give the planned chances |
| Dedicated server alone | second | starts twice, 12 of 12 world tier checks pass, tier kept after the restart |
| Elites: natural spawns, moves, drops, looks | sixth | `EliteSpawns` 24, `Elites` 30, `TrialElites` 76, `EliteLooks` 30, no failure |
| Play-through of Ages 0 to III | fifth | 339 of 342; the other three are likely the test's own grid, repaired, not run again |
| Tiers, bosses, gear, Block XP and Nexus marks | fifth | 24, 18 and 111 pass, no failure; marks ran into the time limit after its last check |
| Pictures old against new | fifth | 68 of 69; the other one is about the old pack's block list |
| Client joining a server and coming back | - | **not run**, 15 GB of free memory needed |
| Speed old against new (`perf.py`, `load.py`, `scenes.py frames`), old save with the new quest book | - | **not run** |

## Open for the user
- Pushing the branch to GitHub (public, shared).

## Before pushing
- `convergence-src/build-data/packdata.pickle` (19 MB, a cache of recipe data read from all mods) was committed by mistake with the first merged build. It is untracked now but still in the local history, and has to be taken out of it before the branch is pushed.

## Test server
`C:/mc-test-server`, set up with the user's approval on 2026-12-27: libraries and accepted EULA from the old test server, mods and config from this instance. After each merge copy the changed jars and config into it and remove its `world` before `rework.py restart`.
