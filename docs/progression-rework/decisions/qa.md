# Decisions: QA Engineer

Format and rules: `RULES.md`, "Decision log". Entries 001 to 011 and 016 were written afterwards, from commit 77623cf.

| No. | Decision | By |
|---|---|---|
| QA-001 | One command, on copies | this agent |
| QA-002 | A failing baseline is saved, not repaired | this agent |
| QA-003 | What counts as a way around a gate | this agent |
| QA-004 | Two recipes for one input always count | this agent |
| QA-005 | Quests fail only on the main line | this agent |
| QA-006 | Tolerance of the machine test | this agent |
| QA-007 | What the machine test really runs | this agent |
| QA-008 | What is left to a person | this agent |
| QA-009 | No game without the slot | this agent |
| QA-010 | The restart test compares our data only | this agent |
| QA-011 | Slower than before means 10% | this agent |
| QA-012 | Precision Mechanisms that may be found | lead, this agent |
| QA-013 | No find opens the End without the Nether | this agent |
| QA-014 | Ways that stay open by ruling | lead, this agent |
| QA-015 | Approved recipes are typed in by hand | this agent |
| QA-016 | DESIGN wins over the older lists | this agent |
| QA-017 | How the decision logs are checked | this agent |
| QA-018 | The index is written only on request | this agent |
| QA-019 | A fault in packdata.py is mended from outside | this agent |
| QA-020 | Only conflicts a player can meet fail | this agent |
| QA-021 | The Blaze Burner belongs to Age I | this agent |
| QA-022 | A recipe nobody can use is no quest fault | this agent |
| QA-023 | Game tests are found by class name | this agent |
| QA-024 | The checks find the mods folder themselves | this agent |
| QA-025 | The workaround for packdata.py is gone | this agent |
| QA-026 | The server's libraries are copied, not downloaded | this agent |
| QA-027 | The progression is walked by a script first, then by a person per age | this agent |
| QA-028 | The old test server's libraries are enough | this agent |
| QA-029 | The route is a table with every step, played on paper first | this agent |
| QA-030 | Create's machines are not built in the walk | this agent |
| QA-031 | A made by code item is no dead end | this agent |
| QA-032 | One route table, owned by QA | this agent, with the Progression Architect (PROGRESSION-028) |
| QA-033 | How "slower than before" is judged | this agent, asked for by the Progression Architect (T2) |
| QA-034 | The testing report is its own document | this agent, asked for by the Progression Architect (T1) |
| QA-035 | A player may ask for each bulk move ten times a second | this agent, after LEAD-059 |
| QA-036 | Slots are still compared every tick | this agent |
| QA-037 | When B11, B12 and B14 count as slow | this agent |
| QA-038 | Marks are cleared when a chunk loads | this agent, after LEAD-062 |
| QA-039 | Ages II and III are part of the one route table | this agent, with the Progression Architect |
| QA-040 | A failed step of the walk is helped along | this agent, asked by the lead |
| QA-041 | The checks leave out recipes that a setting switches off | this agent |
| QA-042 | The model itself reads the mods' settings | this agent, repair by the Progression Architect |
| QA-043 | A search in the recipe pane goes on to its end | this agent |
| QA-044 | Tests run client tasks at once when they are on the client thread | this agent |
| QA-045 | Frames are measured in three rounds | this agent |
| QA-046 | The server asks often and waits long | user (the wish), this agent (how) |
| QA-047 | 30 frames in the background, 10 minimized | user (the wish), this agent (how) |
| QA-048 | Texture copies that a driver refuses go through a framebuffer | this agent |
| QA-049 | The kinds of recipes without a book are named, not filtered | this agent |
| QA-050 | Three libraries repaired from outside | this agent |
| QA-051 | What stays in the log | this agent |

### QA-001: One command, on copies
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `static_check.py` runs every static check. It works on copies of the sources, draws no quest picture in the repository and compares `git status` before and after.
- Why: `dupe_check.py`, `quest_flow.py` and `gen_quests.py` rewrite tracked files. My first version redrew about 100 pictures.
- Instead of: Running the old tools in place and restoring files by hand: easy to forget.
- Where: `tools/static_check.py`, commit 77623cf
- To change it: The function `sandbox`. The old tools themselves stay as they are.

### QA-002: A failing baseline is saved, not repaired
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `qa/baseline.json` holds every failure of the build before the rework. Later runs mark failures OLD or NEW. Exit 0 needs no failure at all; `--progress` accepts OLD ones. Decision logs are never excused by the baseline.
- Why: The checks describe the target, so most fail before it is built. What matters on the way is what a build makes worse.
- Instead of: Switching checks on one by one: a new hole would stay unseen until then.
- Where: `tools/static_check.py`, `qa/baseline.json`, commit 77623cf
- To change it: Run the unchanged build with `--save`. Do it again when a check is added, or its old failures look new.

### QA-003: What counts as a way around a gate
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Each gate says `made` or `found`. `made`: no recipe, mob or block gets around it. `found`: no chest, structure or trader either. Ways left open are listed by name.
- Why: A lucky find is sometimes wanted, and `DESIGN.md` names those. A list by name keeps every other one visible.
- Instead of: Forbidding every find: contradicts rulings. Ignoring finds: hides most of the holes the audits found.
- Where: `tools/expected.py`, `GATES`, commit 77623cf
- To change it: The fourth and fifth value of a line in `GATES`.

### QA-004: Two recipes for one input always count
- Date, status: 2026-12-27, Replaced by QA-020
- Decided by: this agent
- Choice: Two active recipes with the same machine and input fail, also when they give the same result (39 of the first 66). Left out: stonecutter, saw, End anvil, blueprints, pots, rituals, sequenced assembly. Heated and unheated basins are separate.
- Why: `DESIGN.md` allows no duplication, and only one of the two ever runs. In the machines left out the player picks.
- Instead of: Only counting different results: misses dead recipes. That the End anvil lets the player pick is from memory, not checked in its jar.
- Where: `tools/static_check.py`, `PICKS`, commit 77623cf
- To change it: The pattern `PICKS`. `QA.md` counts depend on it.

### QA-005: Quests fail only on the main line
- Date, status: 2026-12-27, Replaced by QA-022
- Decided by: this agent
- Choice: In the eight age chapters an item from a later age fails. A side quest that hangs from an earlier age is only listed (179). Dead ends and missing links from `quest_flow.py` fail.
- Why: A side chapter spans several ages, so its place says little.
- Instead of: Failing all 179: would bury the one real case, `a.wolfram`. Whether every dead end is a fault is the Quest Designer's call.
- Where: `tools/static_check.py`, `quests`; `tools/expected.py`, `CHAPTER_AGE`; commit 77623cf
- To change it: `CHAPTER_AGE`, when the new quest book has other chapter keys.

### QA-006: Tolerance of the machine test
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: 128,000 runs for each recipe. Allowed: five standard deviations of the binomial distribution, for each output on its own.
- Why: A correct chance then fails about once in 1.7 million outputs. 1% may be off by 0.14 points, 10% by 0.42. Worked out exactly, not measured.
- Instead of: A fixed 10%: too strict for 1%, too loose for 80%. Three deviations: a false alarm every 370 outputs.
- Where: `nexustest/.../Build.java`, `RUNS` and `SIGMAS`; `QA.md` section 3; commit 77623cf
- To change it: Four times the runs halve the tolerance. An error of a tenth at 1% is mostly missed today.

### QA-007: What the machine test really runs
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Crushing uses Create's own wheel controller, haunting the fan's own step, both without the waiting. Basin recipes (amber, wolfram, mithril) only roll their dice.
- Why: Real waiting would take hours for 128,000 runs. A basin with heat, fluid and a press is a build of its own.
- Instead of: Real machines at normal speed; counting only from the file, which proves nothing about the game.
- Where: `nexustest/.../Build.java`, commit 77623cf
- To change it: The methods `crush`, `haunt`, `basin`. Until then a person has to watch the three basins.

### QA-008: What is left to a person
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The matrix marks as `person`: balance of fights, whether elites are fair, every look in the game, lines that run for ten minutes, full outputs, whether a renewable beats exploring, the play-through of each age.
- Why: These are judgements, or need a player who builds. The brief also asks not to call a thing done because it compiles.
- Instead of: Calling them tested because a file looks right.
- Where: `QA.md` section 4, commit 77623cf
- To change it: Change the state of the row when a test exists.

### QA-009: No game without the slot
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `rework.py` starts nothing without `--slot`, without 10 GB of free memory (15 GB with a server), or with a server folder that lacks a file `TEST-SERVER`. Static jobs wait while less than 1.75 GB is free.
- Why: The PC runs several agents, and a wrong folder would hit the live server. The memory numbers are estimates from `HANDOFF.md`.
- Instead of: Trusting the caller.
- Where: `nexustest/rework.py`, `static_check.py`, commit 77623cf
- To change it: `NEED` in `rework.py`, `LEAST_FREE` and `PEAK` in `static_check.py`.

### QA-010: The restart test compares our data only
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Inventory, experience, locked slots, chest, vault, Crafting Terminal, firebox, world tier. Not thirst or temperature, and not Supergear's state.
- Why: Thirst and temperature move by themselves and would fail at random. Supergear needs worn armor, which the test does not set up.
- Instead of: Comparing the whole player file.
- Where: `nexustest/.../Restart.java`, commit 77623cf
- To change it: The table `ASK`.

### QA-011: Slower than before means 10%
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: A build fails the speed test when tick time or memory is more than 10% worse than the old build in the same world.
- Why: A guess: small enough to notice, large enough for ordinary noise. No test is written yet.
- Instead of: No number at all, which nobody could fail.
- Where: `QA.md` section 4, commit 77623cf
- To change it: The row in the matrix, after the first measurement.

### QA-012: Precision Mechanisms that may be found
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-028); the two station chests by this agent
- Choice: The gate needs wolfram, except for `create_thaumaturgy:entities/brass_colossus` and `convergence:chests/legendary_station`. The latter only appears in `legendary_monsters:chests/space_station_loot_table_basic` and `_luxury`, so both are allowed too.
- Why: The station stands in the End, far behind Age II.
- Instead of: Closing them as well: against the ruling.
- Where: `tools/expected.py`, `PAID`, the commit of this entry
- To change it: The list `PAID`.

### QA-013: No find opens the End without the Nether
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The gate `dim:end` needs `dim:nether` goes from `made` to `found`: chests and traders count now.
- Why: W1 to W3 close the last finds, and LEAD-020 says each hole alone keeps the gate open. The plan passes this stricter gate.
- Instead of: Leaving `made`: W1 and W2 could be undone without a failure.
- Where: `tools/expected.py`, `GATES`, the commit of this entry
- To change it: One word in that line.

### QA-014: Ways that stay open by ruling
- Date, status: 2026-12-27, Active
- Decided by: lead (guardian, LEAD-021); the captured dragon and the ore list by this agent
- Choice: The Outer Lands need mithril, except for the 5% of the eldritch guardian. Dragon breath needs the End, except from a dragon caught in `occultism:battlefield`. Wolfram needs an ore: in the ground, in an excavator vein or from the spirit miner.
- Why: A caught dragon was met in the End first; the recipe model cannot see that. A vein and a miner dig ore.
- Instead of: Failing on them forever.
- Where: `tools/expected.py`, `GATES`, the commit of this entry
- To change it: The fifth value of those lines.

### QA-015: Approved recipes are typed in by hand
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The numbers for `convergence:compacting/wolfram_nugget` and `convergence:mixing/mithril_scrap` stand in `expected.py`, copied from `PROGRESSION.md` 8 and LEAD-027. A crusher, mill, mixer, press or fan that gives wolfram nuggets, mithril nuggets or mithril scrap must take something of that metal. A glance slab may pay half a block.
- Why: If the check read the build, a wrong build would confirm itself.
- Instead of: Waiting for the new `renewables.json`.
- Where: `tools/expected.py`, `APPROVED`, `SEEDED`, `GLANCE`, the commit of this entry
- To change it: Change the numbers there after the ruling changed. Tested against the Recipe Engineer's branch: all chances match.

### QA-016: DESIGN wins over the older lists
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Where documents differ, the check follows `DESIGN.md` and `decisions/lead.md`. Wither rose: 1%, not the 25% of change 46. Vaults: golden sheets and no wolfram.
- Why: `RULES.md` says so, and the matrix is the newer paper.
- Instead of: Asking for each difference.
- Where: `tools/expected.py`, commit 77623cf and the commit of this entry
- To change it: The line of the ruling.

### QA-017: How the decision logs are checked
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Wrong: a missing or empty log, a number twice or falling, an entry in another agent's log, a missing field, an unreadable date or status, "Replaced by" to nothing, an entry that any earlier commit held and no log holds now. Only noted: a title or choice that changed later. A gap in the numbers is fine.
- Why: Fixing a typo is allowed, and a script cannot tell it from a new choice. Gaps come from branches.
- Instead of: Failing on every changed word; trusting the logs without git.
- Where: `tools/decisions.py`, the commit of this entry
- To change it: `FIELDS`, `AGENTS` and `STATUS` there. A new agent needs a line in `AGENTS`.

### QA-018: The index is written only on request
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `--index` writes `decisions/INDEX.md`. A normal run does not. Entries of one day are sorted by the commit that first held them.
- Why: The lead makes the file after a merge and no agent should commit it. The static check promises to leave the repository alone.
- Instead of: Writing it on every run: nine branches would each have one lying around.
- Where: `tools/decisions.py`, `tools/static_check.py`, the commit of this entry
- To change it: The option in `main`.

### QA-019: A fault in packdata.py is mended from outside
- Date, status: 2026-12-27, Replaced by QA-025
- Decided by: this agent
- Choice: `static_check.py` corrects two faults of the old `packdata.py` for its own run: our Pech trades are read, and `irons_spellbooks:lootable_focus` holds no blaze rod. With the Architect's newer file it does nothing.
- Why: The Architect has already fixed both on `claude/rework-progression-345c48`. Without it the plan seemed to leave the End open through Iron's chests, a false alarm that WORLD-022 had settled.
- Instead of: Editing `packdata.py` here: two people in one file.
- Where: `tools/static_check.py`, `mend`, the commit of this entry
- To change it: Delete `mend` once the Architect's branch is merged.

### QA-020: Only conflicts a player can meet fail
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Two recipes for one input pass when they give the same amount of the same thing (37), or when the pair stands in `FINE` with a reason (22). A new pair fails until someone looked at it. Five are left.
- Why: The lead asked which of the 64 are real. A check that always fails gets ignored. The reasons rest on BCLib's order (namespace by alphabet, `minecraft` last), read in its jar by the Recipe Engineer.
- Instead of: Keeping QA-004; or a general rule for all partly hidden recipes, which would let a new one through unseen.
- Where: `tools/static_check.py`, `tools/expected.py` (`FINE`), `QA.md` B06, B21 to B23
- To change it: A line in `FINE`.

### QA-021: The Blaze Burner belongs to Age I
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `create:blaze_burner` counts as Age I for quests. The quest `b.burner` is right, the check was wrong.
- Why: `DESIGN.md` 2: the burner closes Age I. `PROGRESSION.md` names a Nether trip for it. The age table in `ages.py` says 2, because the Nether opens with Age II.
- Instead of: Changing `ages.py`: it belongs to the Progression Architect, and what is built with the burner should stay in Age II.
- Where: `tools/static_check.py`, `tools/expected.py` (`CLOSES`)
- To change it: The list `CLOSES`. If the Architect changes `ages.py`, the line can go.

### QA-022: A recipe nobody can use is no quest fault
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The 183 "dead ends" are our own recipes under `convergence:qol/` and `convergence:merge/`. They are counted, not failed. Any other one still fails. The rest of QA-005 stays: only the main line fails for a later age.
- Why: I had read the word as quests without a follower and reported it so in B05. That was wrong. Such a recipe costs a player nothing, and 99 of the 183 inputs can be had by my model.
- Instead of: Deleting the recipes: many belong to trees and stones that do exist in the world.
- Where: `tools/static_check.py`, `ids`; `QA.md` B05
- To change it: The pattern `convergence:(qol|merge)/`.

### QA-023: Game tests are found by class name
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `run.py NAME Tiers` runs `Tiers.main()`. No list to extend. Jars that World and Combat need are already in `deps`.
- Why: Three agents add a test at the same time. The lead suggested one line each; three lines in one place would collide in the merge.
- Instead of: One `case` line per test; one test mod per agent.
- Where: `nexustest/README.md`, `NexusTest.java`, `area`
- To change it: Older tests keep their `case` lines, both ways work.

### QA-024: The checks find the mods folder themselves
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `find_pack` looks from the repository upwards for a mods folder with Create in it, and for Prism's libraries. A set variable wins; a wrong one stops with exit 2 and its name.
- Why: The first merged run stopped with a path error inside a temporary folder.
- Instead of: Changing `pack_paths.py`: every tool uses it, and it is not mine.
- Where: `tools/static_check.py`, `find_pack`; `rework.py` uses it too
- To change it: `find_pack`.

### QA-025: The workaround for packdata.py is gone
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `mend` was deleted.
- Why: The Architect's corrected file is merged, as QA-019 foresaw.
- Instead of: Keeping dead code.
- Where: `tools/static_check.py`
- To change it: -

### QA-026: The server's libraries are copied, not downloaded
- Date, status: 2026-12-27, Replaced by QA-028
- Decided by: this agent
- Choice: Copy the 70 libraries from Prism first; the installer then fetches about 60 MB instead of 87 MB. The user decides on the download and accepts the EULA.
- Why: All 70 checksums fit. Read in the installer's code: a file with the right checksum is skipped. Sizes come from header requests only, because nothing may be downloaded; one file is therefore only known as a range.
- Instead of: Running the installer alone: simpler, 27 MB more.
- Where: `QA.md` section 3
- To change it: Nothing depends on it yet.

### QA-027: The progression is walked by a script first, then by a person per age
- Date, status: 2026-12-27, Proposed
- Decided by: this agent
- Choice: A script closes each age once and saves a world at its start. A person then judges single ages in any order, and plays the whole way once at the very end.
- Why: A person's time is the scarcest thing. Playing eight ages again after each change is not realistic.
- Instead of: Only a play-through: finds pacing, but every technical fault costs an evening. Only a script: says nothing about fun.
- Where: `PROGRESSION-WALK.md`
- To change it: The plan. `Walk.java` is not written.

### QA-028: The old test server's libraries are enough
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Copy `libraries` (177 MB) of the original instance's `testrun/server` into a new folder and download nothing. The EULA file is asked about separately.
- Why: Every checksum that exists fits, and it started on 2026-12-24. The lead pointed to it.
- Instead of: The 60 MB download of QA-026; using the old folder itself, which has to stay untouched.
- Where: `QA.md` section 3
- To change it: Built by the lead as `C:/mc-test-server` after the user's approval, see `TRACKER.md`.

### QA-029: The route is a table with every step, played on paper first
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `route.tsv` lists every step. `route_check.py` refuses a step whose inputs or machine did not come from an earlier one. The Architect's `route.json` is the measure for milestones, proofs and deeds. The check is part of `static_check.py`.
- Why: A fault in the route shows in a second instead of after a game start. `route.json` alone leaves out basins, tools and planks, so it cannot be played as it is.
- Instead of: Reading `route.json` only and giving the player everything in between: proves little.
- Where: `route.tsv`, `tools/route_check.py`
- To change it: Add lines to the table; the kinds are explained in the tool.

### QA-030: Create's machines are not built in the walk
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The walk takes a Create recipe's inputs and rolls its results, and only asks that the machine was made before. Crafting and smelting go through the game's own choice of recipe.
- Why: Building each machine is slow and fragile, and `rework.py build` already runs real ones. Which recipe wins matters most in the grid, and there the game itself is asked.
- Instead of: Real machines for every step.
- Where: `nexustest/Walk.java`
- To change it: `make` in `Walk.java`.

### QA-031: A made by code item is no dead end
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `expected.CODED` names items only a mod's code makes. First entry: the Block of Super Experience.
- Why: `ExperienceLightningCharger` in Create: Enchantment Industry turns a Block of Experience into it by lightning. No file says so, and the check called our new template recipe a dead end.
- Instead of: Counting every dead end as harmless.
- Where: `tools/expected.py`, `tools/static_check.py`
- To change it: Add a line only with the class that makes it.

### QA-032: One route table, owned by QA
- Date, status: 2026-12-27, Active
- Decided by: this agent, with the Progression Architect (PROGRESSION-028)
- Choice: `route.tsv` belongs to QA. The Architect's own table is gone; `route.json` stays theirs. From their table the check took over: the number of items a quest asks for, the quests before it, and that a quest line stands right behind the step that completes it.
- Why: Both of us had made a file at the same path. Their form had no tools, stripping or catching, which the game test does for real.
- Instead of: Two tables; theirs as the only one.
- Where: `tools/route_check.py`, `route.tsv`
- To change it: -

### QA-033: How "slower than before" is judged
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked for by the Progression Architect (T2)
- Choice: The old build is made from git, commit `c6c2161`. Both builds play copies of one world in the order old, new, new, old. "Slower" means worse by more than 10%, by more than a small fixed amount, and by more than two runs of one build differ.
- Why: The old instance stays untouched. The order evens out a computer that gets warmer or busier. Without the last two conditions, noise would count as a fault.
- Instead of: The old instance's mods folder; a dedicated server without a player, where the spawn rules have nothing to do; one run of each.
- Where: `nexustest/perf.py`, `Perf.java`, `--config` and `--world` in `run.py`
- To change it: `--limit`, `--rounds`, `--base`; the fixed amounts in `JUDGED`.

### QA-034: The testing report is its own document
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked for by the Progression Architect (T1)
- Choice: `TESTING-REPORT.md` says what ran, on which build, with what result, and what never ran. `QA.md` keeps how to test and the bug list. A result from an older build counts only while its subject is unchanged.
- Why: The brief asks for one report. The wolfram recipe shows the danger: it was measured, then moved to another machine.
- Instead of: One more section in `QA.md`.
- Where: `TESTING-REPORT.md`
- To change it: -

### QA-035: A player may ask for each bulk move ten times a second
- Date, status: 2026-12-27, Active
- Decided by: this agent, after LEAD-059
- Choice: Ten requests in 20 ticks for one player, counted for each kind by itself. What is over that is dropped without a message.
- Why: Nobody presses one button ten times a second. RESYNC has its own count, because the client asks for it only once and would stay wrong if it were lost.
- Instead of: One limit for all kinds; a waiting time after each request, which quick clicks would feel.
- Where: `brassterminal`, `Pace`, `Payloads.PACE`
- To change it: The two numbers in `Payloads.PACE`.

### QA-036: Slots are still compared every tick
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: B15 is repaired by using the last description again while nothing it was made from is different. The check itself stays every tick.
- Why: Looking less often would let a player click on slots that no longer exist for some ticks. This way nothing changes for the player.
- Instead of: Describing only every few ticks; events of the other mods, which do not cover every case.
- Where: `nexus`, `Kept`, `CuriosModule`, `BackpackedModule`
- To change it: -

### QA-037: When B11, B12 and B14 count as slow
- Date, status: 2026-12-27, Proposed
- Decided by: this agent
- Choice: B14 over 2.5 ms for one look, B11 over 33 ms for the longest frames, B12 when the search takes more than 200 ticks or never ends; with 9,720 slots.
- Why: A tick has 50 ms for everything, and several players can have a terminal open. Two lost frames can be seen.
- Instead of: Repairing them without a measurement, against LEAD-059.
- Where: `nexustest/load.py`, `LIMIT`
- To change it: The numbers in `LIMIT`.

### QA-038: Marks are cleared when a chunk loads
- Date, status: 2026-12-27, Active
- Decided by: this agent, after LEAD-062
- Choice: When a chunk loads, Block XP drops the marks of places that hold air or a liquid now. Marks of blocks that stand stay.
- Why: A block can go in many ways that send no event: explosions, falling sand, commands, machines. One look per chunk load covers all of them, also in old worlds.
- Instead of: A listener for each way, which would miss some; no marks at all, which would allow placing and mining for experience. The price: a block that is away with a moving Create machine while its chunk loads loses its mark, as it already does when the machine sets it down elsewhere.
- Where: `blockxp`, `BlockXp.onLoad`
- To change it: Remove the listener.

### QA-039: Ages II and III are part of the one route table
- Date, status: 2026-12-27, Active
- Decided by: this agent, with the Progression Architect
- Choice: Their lines are in `route.tsv`, and `route_check.py` knows sequenced assembly, Mechanical Crafters, the Rolling Mill, quests for several items and drops.
- Why: One table and one checker, and `static_check.py` covers four ages now.
- Instead of: Two tables and `route_next.py` beside it.
- Where: `route.tsv`, `tools/route_check.py`, `nexustest/Walk.java`
- To change it: -

### QA-040: A failed step of the walk is helped along
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked by the lead
- Choice: When a step fails, the test gives the player what the step should have given, and goes on. The same fault again is only noted, not counted as another failure.
- Why: One cause made most of 66 failures. This way each FAIL is a cause of its own, and one run shows all of them.
- Instead of: Stopping at the first failure: each run would show one fault. Hiding every later failure: that could hide a second cause.
- Where: `nexustest/Walk.java`, `tools/route_check.py`
- To change it: -

### QA-041: The checks leave out recipes that a setting switches off
- Date, status: 2026-12-27, Replaced by QA-042
- Decided by: this agent
- Choice: `static_check.load` removes recipes with a condition that asks for a setting to be off. `rework.py build` lists every recipe the checks count with and the game does not have.
- Why: The checks believed in 15 vanilla tool recipes the game does not have.
- Instead of: Changing `packdata.py`, which belongs to the Progression Architect.
- Where: `tools/static_check.py`, `nexustest/expect.py`, `Build.java`
- To change it: Remove `load` when `packdata.py` does it.

### QA-042: The model itself reads the mods' settings
- Date, status: 2026-12-27, Active; replaces QA-041
- Decided by: this agent; repair by the Progression Architect
- Choice: `static_check.load` is gone. Every tool calls `packdata.load`, which reads the settings in `minecraft/config`. `rework.py build` still lists every recipe the checks count with and the game does not have.
- Why: `packdata.py` was repaired in commit 73cccea. One rule in one place also covers the Progression Architect's own tools, and it found two more recipes that are switched off.
- Instead of: Keeping the filter as a second safety: it would hide a fault in `packdata.py`.
- Where: `tools/static_check.py`, `route_check.py`, `test_static_check.py`, `nexustest/expect.py`
- To change it: Bring `load` back from commit 91a376a.

### QA-043: A search in the recipe pane goes on to its end
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: A search for what can be made is no longer thrown away when the storage changes. It ends, then starts again.
- Why: With 3 ms a tick and a change every half second, a large network might never get a finished list. The code shows it; it was not measured.
- Instead of: Waiting until the storage is quiet: a factory never is. More time for each tick: costs frames.
- Where: `nexus/.../client/RecipeBook.java`
- To change it: The old line `if (sig != signature || at < 0 && !scanned)`. The list can now be one search behind.

### QA-044: Tests run client tasks at once when they are on the client thread
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `client` and `run` in the test mod no longer queue a task from the client thread itself. After two minutes without an answer they write what the game is doing.
- Why: `load.py` and `Marks` stopped the client for ever with their own waiting, and the log did not say so.
- Instead of: Repairing only the two places: the next test could do it again.
- Where: `nexustest/NexusTest.java`
- To change it: -

### QA-045: Frames are measured in three rounds
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `Load` measures calm and changing storage three times in turn and takes the middle value.
- Why: One round per start gave 31.9 and 34.2 ms at a limit of 33, with code that our repairs did not touch.
- Instead of: Raising the limit.
- Where: `nexustest/Load.java`
- To change it: -

### QA-046: The server asks often and waits long
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), this agent (how)
- Choice: The server asks every 15 s whether a player is there and waits 60 s for the answer. A connection may be silent for 60 s, before it was 30 s. The client answers at once from its network thread, even while its window hangs.
- Why: Packet Fixer (`timeout=120`) makes the server ask only every 120 s, but by a mistake it never raises the 30 s after which the server closes a silent connection. A game that hangs sends nothing, so it was dropped after 30 s, before it was asked. A test with a dedicated server shows it: dropped after about 30 s without this mod, still there after 150 s with it. Minecraft's client also holds its answer back while Windows keeps the window's message queue.
- Instead of: `timeout=15` in Packet Fixer, which makes slow joins fail; replacing Packet Fixer.
- Where: new mod `steadyconnection`, on server and clients; test `Steady` with a dedicated server
- To change it: `askEverySeconds`, `timeoutSeconds` in `config/steadyconnection-common.toml`. Keep `timeout=120` in `packetfixer.properties`.

### QA-047: 30 frames in the background, 10 minimized
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), this agent (how)
- Choice: In a world, a window without the focus draws at most 30 frames per second and a minimized one 10. The game still ticks 20 times a second. A standstill of 8 s or more is written to the log with what the render thread was doing.
- Why: Minecraft 1.21.1 draws at full speed in the background, with shaders on a wide screen. What makes the game hang there is not known: no log shows it. The note in the log will name it next time.
- Instead of: Changing `pauseOnLostFocus`, which has no effect on a server. Blaming a mod without proof.
- Where: `steadyconnection/.../Client.java`
- To change it: `config/steadyconnection-client.toml`, or Mods > Steady Connection. 0 switches a limit off.

### QA-048: Texture copies that a driver refuses go through a framebuffer
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Weather Glass makes its texture in the format of the block atlas. Every direct copy between textures that the pack makes (Iris, Weather Glass, Veil) is checked once; what the driver refuses is copied through a framebuffer from then on. Two different kinds of depth never go the direct way. Voxel Sprout's copy of the depth takes the stencil along, and is left out when the shader pack draws smaller than the screen, because `LateDepth` has already put the depth there.
- Why: The formats were read in the game. Block atlas: plain RGBA (0x1908). Weather Glass: RGBA8 (0x8058); AMD calls that "internalFormat mismatch", NVIDIA accepts it. The flood in the log was Voxel Sprout: it attached only the depth of a texture that also has a stencil, so nothing was ever copied (0 of 921600 depths before, all of them now) and each frame with an outline wrote an error, 3333 lines in one session. NVIDIA copies 24 bit depth to 32 bit without an error, but the values are wrong (48 of 64 pixels). Not tried on an AMD card.
- Instead of: Hiding the message in the log: the copy would still not arrive.
- Where: `shaderfixes`: `GlCopies`, `Copy*Mixin`; test `Copies`
- To change it: The mixins are listed one by one in `shaderfixes.mixins.json`.

### QA-049: The kinds of recipes without a book are named, not filtered
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Every kind of recipe a mod adds is given the category "unknown", which is what Minecraft uses for it anyway. A mod's own category wins.
- Why: 78 warnings at each join, now none. The recipe book shows the same as before.
- Instead of: A log filter.
- Where: `shaderfixes`: `RecipeKinds`
- To change it: Remove the listener in `ShaderFixes`.

### QA-050: Three libraries repaired from outside
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Nexus Lib keeps an item once it has found it. ntgl lists a folder once for each load, not once for each gun, and takes the server's projectiles on a player's side too. Iron's Spells' question whether the ring of invisibility is worn is answered once a tick while drawing.
- Why: Measured in the full pack, before and after: memory made with the inventory open 357 to 202 MB/s, while joining 805 to 485 MB/s. ntgl's list lost the server's projectiles with an error at each join. The ring was asked for each creature drawn and for each dot on the map, 5.4% of the drawing thread near animals.
- Instead of: Changing their settings: there are none for this. Removing the mods.
- Where: `shaderfixes`: `NexusLibNamesMixin`, `NtglListOnceMixin`, `NtglProjectilesMixin`, `IronsCurioOnceMixin`; tests `Copies`, `Hot`
- To change it: The mixins are listed one by one in `shaderfixes.mixins.json`.

### QA-051: What stays in the log
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: These lines stay: Ars Nouveau's "Overwriting non-null config" at a join (it takes the server's settings), Flywheel "fell back to off" (a shader pack is on), missing models, sprites and sounds inside other authors' jars, five animations GeckoLib cannot read, file names it finds improper.
- Why: They come once at a start or a join, not while playing, and name faults in files we may not ship changed. None of them stops anything we could find.
- Instead of: A log filter, or changed copies of their files.
- Where: -
- To change it: -

### QA-052: What the open test areas ask for, and the Momentum enchantment
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: A gearbox counts as a full block like a casing, so panes do not have to join it. The two sickles of Legendary Monsters are not asked for. The Momentum enchantment of Better Horses says what it does: the horse builds up its charge 25% faster per level.
- Why: The gearbox is missing from `builderlinks:panes_ignore`, and it looks like a casing. The installed Legendary Monsters has names and models for its sickles, but no such items. Momentum was the only one of 26701 tooltips that failed; the number is read from `HorseCombat` in the installed jar.
- Instead of: Changing the pack so that a wrong test passes.
- Where: `nexustest`: `World2`; `nexus/res/assets/nexus/lang/en_us.json`
- To change it: The line `nexus.describe.enchantment.icys-better-horses.momentum`.

### QA-053: After an AMD player's log: the copy of the frost stays the fast one, Wayland is not asked to move the pointer
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Weather Glass keeps its copy on the graphics card, with its texture in the atlas's own format (QA-048). `gpuCopies` stays on. On Wayland Minecraft no longer asks for the pointer to be moved. Nothing is done for AstemirLib's `blitDepth` line or for Sable's UDP line.
- Why: The log (Radeon RX 7900 XT, Mesa) has 308634 lines of the frost's copy and 3126 of Voxel Sprout's, 98% of it. Mesa's source compares the formats the program asked for: the same one passes, RGBA8 against plain RGBA does not. QA-048 blamed Voxel Sprout for the AMD flood; there it was the frost, on NVIDIA it was Voxel Sprout. Wayland never moves the pointer for a program, so the call only wrote three lines each time. AstemirLib reads an error another copy left behind: the driver names each failing call and no blit is among them. Sable goes on over TCP by itself.
- Instead of: `gpuCopies` off, which also works. A log filter.
- Where: `shaderfixes`: `CopyWeatherGlassStagingMixin`, `WaylandCursorMixin`; test `Frost`
- To change it: The mixins are listed one by one in `shaderfixes.mixins.json`.

### QA-054: Offgrid goes in as it is
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Offgrid 2.0.0 on both sides with its own settings, once the shader pictures of the whole pack are looked at. No recipe, gate or quest condition.
- Why: Every feature works for a survival player. No block or item was doubled or lost by breaking, pistons, explosions, drills, deployers, water, bearings, ships, a chunk border or a reopened world. One speed run each way shows no large cost.
- Instead of: Leaving it out, or turning features off.
- Where: `additions/offgrid.md`; tests `Offgrid`, `OgPerf`
- To change it: `config/offgrid/common.toml`; the block tag `offgrid:never_offgrid` takes single blocks out.

### QA-055: What Offgrid leaves imperfect stays so
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Two kinds of slab in one block stay grey on Diorama's map. The wrench cuts a pane in a slab on its own side only.
- Why: Both are small. Both need changes against the inside of a mod that may not be shipped changed. A stand-in model for far land was written and taken out again: the map does not need it, and Voxy could not be tested.
- Instead of: Mixins into Offgrid.
- Where: -
- To change it: `builderlinks`, `Panes.set`

### QA-056: Two blocks on the grid never crowd each other
- Date, status: 2027-01-01, Active. Replaces "no mixins into Offgrid" of QA-055 for this one case
- Decided by: this agent, after a player reported that funnels could not be placed
- Choice: Offgrid's check `Overlays.crowds` no longer counts ordinary blocks that sit on the grid. What sits off the grid is still in the way.
- Why: It refused every block whose outline runs into its neighbour. Create's funnels reach two pixels into the block they hang on, so they only went on tops with a hollow (chest, hopper, basin, depot, belt). Table cloths, chain conveyors, cuckoo clocks, graves, chairs, lecterns and more were refused on some sides too: 69 block items in all. The game itself never makes this comparison. Redstone Link and Funnel Mirror are refused for another reason; for these two the tag `offgrid:never_offgrid` helps, so they are in it.
- Instead of: The tag for the funnels as well (tried: the check still runs for them). Taking Offgrid out.
- Where: `worldrules`: `OffgridCrowdsMixin`; `gen/modules/99zz_offgrid.py`; test `B7Funnels`, parts `steps`, `links` and `every` (all block items of the pack on a stone), and `B7Online` on a separate server
- To change it: Take the mixin out of `worldrules.mixins.json` when Offgrid does this itself.

### QA-057: The Golem Press asks for Create's sheets, and for the right metal
- Date, status: 2027-01-01, Active
- Decided by: this agent, after a player could not make a brass golem
- Choice: Where Thaumaturge's parts list of a golem says its own brass or iron plate, it now says Create's Brass or Iron Sheet. An item counts as a plate only if it shares the tag of that metal (`c:plates/brass`), not the tag of all plates.
- Why: The pack has one brass and one iron and no recipe for the two old plates, but the parts list is written in code. Brass and iron golems could not be made. The press also takes any item with a shared tag, so cardboard made a void metal golem and would have made a brass one.
- Instead of: Giving the old plates a recipe back (two brass sheets again). Putting them back into the tag (every recipe would show both).
- Where: `worldrules`: `GolemPlatesMixin`, `GolemPlateMatchMixin`; test `B8Golems` in the whole pack
- To change it: Take the mixins out of `worldrules.mixins.json`.

### QA-058: Dropped items burn in lava and fire as in the plain game
- Date, status: 2027-01-01, Active
- Decided by: the user; the list of exceptions: this agent
- Choice: ItemPhysic's `burningItems` is turned around (`isWhitelist` false): everything burns but what is on the list. On it are the item tag `convergence:fireproof` (the 604 items of the pack with the game's own fireproof mark), and the four that ItemPhysic never destroys (Nether Star, obsidian, bedrock, barrier)
- Why: the user asked for it. Fireproof items survive without the list too, but ItemPhysic would hiss and smoke a hundred times a tick for each one lying in lava
- Instead of: the 604 items in the config itself (released like that for some minutes: CreativeCore sends the config as one text, over 32,767 characters nobody can join); an empty list; a mixin; letting Nether Stars and obsidian burn, which is another setting (`undestroyableItems`) and was not asked for
- Where: `minecraft/config/itemphysic.json`; `gen/fireproof.json` and `gen/modules/99zy_fireproof.py`; tests `B10Lava` in the whole pack (part `old`: the settings before) and `B10Online` on a separate server
- To change it: after adding a mod with fireproof items run `B10Lava`: it logs the list (FIREPROOF) and fails if one is missing
