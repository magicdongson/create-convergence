# Handoff: branch `wip-quest-rewards` (2026-12-25)

Unfinished snapshot, taken while the session was still working. Nothing here has been confirmed as tested. The live session may push a later state to the branch `quest-rewards`; if that branch exists, prefer it.

The user's request: "rework all quest rewards - let them be completed out of order as well - rewards can be food, materials used to complete the same quest, look at ATM 10 and raspberry flavored as inspo".

## What is here
- New `convergence-src/quest_rewards.py` and changes to `quest_engine.py`, `quest_art.py` and four `qc_*.py` files. The quest book itself was not regenerated in this snapshot.

## Next steps
1. Move it onto `origin/main` (below). Quests were added there since, so check that every one gets a reward.
2. Regenerate with `gen_quests.py`; run the engine's `check()`, `validate.py` and `tools/quest_flow.py`.
3. Confirm that rewards skip no progression gate and cannot be looped for profit.
4. Confirm in game that a quest can be completed and claimed before the ones it depends on. The game rewrites the quest snbt files, so regenerate before committing.

## Moving to the current main
This snapshot starts from a3ea1e5, which is older than `origin/main`. Run `git rebase origin/main`. For conflicts in generated files (`build-data`, `quest_links.json`, `mod_links.json`), take either side and regenerate.
In a git worktree set `PRISM_DATA` (Prism's data folder) and `PACK_MODS` (a folder with all the pack's mods).
Never push the old local `main` (442d3cc): that history was rewritten on the remote and still holds other people's resource and shader packs.
