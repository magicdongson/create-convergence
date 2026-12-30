# How the agents work together

## Places
- Instance: `Create Convergence Progression Rework`, branch `convergence-progression-rework`. Only the lead commits to it.
- Every specialist works in its own git worktree and branch. The lead merges.
- **Never touch** the instance `Create Convergence` (the user plays it), its saves, or its `testrun` folder. Do not touch the live server.
- Do not push, open pull requests or write to GitHub. The repository is public and shared, and the user decides about that.

## Setup in a worktree (Git Bash)
```bash
export PRISM_DATA="$(cygpath -m "$APPDATA")/PrismLauncher"
export PACK_MODS="$PRISM_DATA/instances/Create Convergence Progression Rework/minecraft/mods"   # read only
cd convergence-src
python -I gen/run.py "$PACK_MODS" <folder in your scratchpad>      # 20 s, never into build-data
```
Read `HANDOFF.md` with a search for your area; it is long. `README.md` lists the build commands.

## Who owns what
| Agent | Documents (`docs/progression-rework/`) | Code |
|---|---|---|
| Lead | `DESIGN.md`, `RULES.md`, `TRACKER.md` | merges, all generated output, `mods.lock.json` |
| Progression Architect | `PROGRESSION.md` (stages, dependency graph), `MATERIALS.md`, `MOD-AUDIT.md` | none |
| Recipe Engineer | `RENEWABLES-MATRIX.md`, `RENEWABLES-AUDIT.md`, `RECIPE-EXPORT.md`, `ULTIMATE-FACTORY.md` | `gen/modules/` except files named below |
| Quest Designer | `QUESTBOOK.md` | `qc_*.py`, `quest_*.py`, `gen_quests.py` |
| Combat Designer | `COMBAT.md` | new mod `convergence-src/worldtiers/`, `gen/modules/96_spawns.py`, mob and boss configs |
| World Designer | `DIMENSIONS.md` | `gen/modules/84_*`, `95*`, worldgen data |
| Equipment Designer | `EQUIPMENT.md` | `convergence-src/alloygear/`, `gen/modules/85c_*`, `85d_*`, `85i_*`, `89_*`, equipment configs |
| Visual Designer | `ASHEN-REFERENCE.md`, `VISUAL-AUDIT.md` | `build_ashen_bundle.py`, `extend_ashen.py`, `tools/packs/`, art tools, `Convergence Fixes` |
| QA Engineer | `QA.md` (tests, bug list) | `nexustest/`, `validate.py`, checking tools |

To change something you do not own, write the wish in your report under "Needs from others". The lead passes it on. Specialists may message each other for facts, not for changes.

**Generated files are never committed by a specialist:** `convergence-src/build-data/`, `minecraft/config/ftbquests/`, `quest_links.json`, `mod_links.json`, any jar. The lead builds them after merging, so branches do not collide.

## Order
1. Research and audits (no change to the game).
2. The lead freezes `DESIGN.md` version 2 from the audits.
3. Implementation by area, in small commits.
4. Merge, generate, static checks, then a game test.

Work of step 3 starts when the lead says so in your chat.

## Computer load
The PC has 32 GB, and the user works and plays on it.
- **Do not start Minecraft or a test server on this PC.** Test games run on the user's server box through `srv.sh`, one at a time, with at most 14 GB of memory and 8 threads (both set by the user).
- One heavy script at a time. No more than one subagent at once. Stop only what you started.

## Facts
- Take every number and item id from a recipe file, loot table, config or class file of the installed version, and say which one. If you did not look it up, write "not checked".
- "It compiles" and "the JSON is valid" are not "it works". Say which was tested.
- New downloads need the user's approval: name the file, source and size in your report, and go on without it.
- Nothing of another author's jar, texture or text goes into the repository.

## Decision log
Asked for by the user on 2026-12-27, so that any choice can be found and changed later. **Log on your own, without being told**, in `decisions/<your-name>.md`, in the same commit as the work it belongs to.

Log a choice when another sensible option existed and it changes what a player meets, what another agent builds, or how hard it is to undo: numbers, gates, things kept or removed, a rejected idea, a way of building. Skip typos and routine steps.

```
### WORLD-003: Short title of what was decided
- Date, status: 2026-12-27, Active | Proposed | Replaced by WORLD-009 | Undone
- Decided by: user (quote the words) | lead | this agent
- Choice: what, with exact ids and numbers
- Why: the reason and its evidence
- Instead of: the other options, and why not
- Where: files, commit, document section
- To change it: what to edit, and what else depends on it
```

- Numbers go up and are never reused. **Never delete or rewrite an entry.** When a choice changes, add a new entry and set the old one's status.
- "Decided by" must be true. A recommendation nobody has answered is `Proposed`. A choice of your own is yours, not the user's or the lead's.
- What is a guess says so.
- The lead's log is `decisions/lead.md`. `DESIGN.md` says what holds now; the logs say why.

## Report
Keep `agents/<your-name>.md` current: status, what you looked at, what you plan, needs from others, files changed, tests, open points. Status is one of: Not started, Researching, Planning, Implementing, Testing, Awaiting integration, Completed, Blocked.
Finish a turn with your decision log up to date, everything committed on your branch and a short summary of the result, the open questions and the branch name.

Commits: a clear title and no attribution or co-author lines. Do not use Frontdoor for this project.

## Questions
- Send a question to the lead by message **the moment it comes up**, one question per message, with your recommendation. Do not keep it for the final report.
- Do not wait for the answer. Work on with everything that does not depend on it.
- If your recommendation is easy to undo, build it, log it as Proposed and tell the lead. Do not do this for anything that removes players' items, needs a download, leaves this computer, or breaks a rule of this file.
- Run the checks that cover your change before you hand it over.
