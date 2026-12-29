# Report: QA Engineer

**Status:** Done with the night list of 2026-12-29: graphics errors, log, memory, open test areas. Results: `TESTING-REPORT.md`, "Night of 29 December". `load.py`, `Marks` to its end, `perf.py` and the restart test with a client are still not run.
**Branch:** `claude/rework-qa-6e560c`

## What I looked at
The design, the audits, all checking tools, `nexustest`, and the code of our own mods. What I did not read is listed in `QA.md` section 5.

## Plan
0. Done: checks for `DESIGN.md` section 11, the check of all decision logs with its index, my own log `decisions/qa.md`.
1. Done: baseline, one command for static checks, proof that each check can fail.
2. Done: test matrix, bug list, code review by reading.
3. Ages 0 to III ran in the game on the fifth build.
4. Next: run `static_check.py` on every merged build and compare with the baseline.
5. Since LEAD-059 and 060 mine: the faults of our own mods and `TECHNICAL.md`. B13, B15 to B19 are repaired; B12 is repaired, B14 is inside its limit, B11 waits for `load.py` once more.
6. Done: Ages II and III in `route.tsv`, `route_check.py` and `Walk.java`; lines and most of the rules by the Progression Architect (`edbb117`).
7. Next, with the test slot: the order at the end of `TESTING-REPORT.md`.

## Needs from others
- **Lead:** after merging, `python docs/progression-rework/tools/decisions.py --index`; the test slot, and a test server folder with the merged build.
- **World, Visual and Combat Designer:** one test class each, see `nexustest/README.md`.
- **Combat Designer:** tests for `worldtiers` as `COMBAT.md` section 6 plans them. The restart test already asks for the tier.
- **All owners:** check your part of `TECHNICAL.md`.

## Files changed
- `TECHNICAL.md`, `TESTING-REPORT.md`, `QA.md`, `agents/qa.md`, `decisions/qa.md`, `qa/baseline.json`
- `tools/static_check.py`, `tools/expected.py`, `tools/test_static_check.py`, `tools/decisions.py`
- `convergence-src/nexustest/`: `rework.py`, `expect.py`, `Build.java`, `Restart.java`, `Walk.java`, `walk.py`, `Marks.java`, `Load.java`, `load.py`, `Perf.java`, `perf.py`, `--config` and `--world` in `run.py`, two lines in `NexusTest.java`

`expected.py` holds the target of `DESIGN.md` sections 2, 10 and 11. Change it when the design changes.

Night of 2026-12-29: `convergence-src/shaderfixes/` (`GlCopies`, `RecipeKinds`, ten new mixins), one line in `nexus` `en_us.json`, tests `Copies`, `Hot`, `Melee`, `Polished`, `World2`.

## Tests
- `static_check.py` on the fifth merged build: all nine pass. All results: `TESTING-REPORT.md`.
- `route_check.py`: Ages 0 to III work on paper, also against `route.json`.
- `static_check.py` on the first merged build: `ids`, `loops`, `chances`, `quests`, `decisions` pass; `gates` 2, `rulings` 29, `conflicts` 5.
- `test_static_check.py`: 50 of 50.
- `static_check.py --model`: 44 of 44 gates, on the old build and on the merged one.
- `rework.py build`, started by the lead: 37 of 37 on the fourth build.
- The test mod compiles; `rework.py` refuses to start without the slot.
- `PaceTest` (B16): 6 of 6.
- **Not run:** the repaired `Marks` and `load.py`, `perf.py`, the restart test with a client, everything a person has to judge.

## Open points
See `QA.md` section 6.
