# Handoff: branch `wip-legendary-monsters` (2026-12-25)

Unfinished snapshot, taken while the session was still working. Nothing here has been confirmed as tested. The live session may push a later state to the branch `legendary-monsters`; if that branch exists, prefer it.

The user's request: "fully integrate Legendary_monsters".

## What is here
- New `convergence-src/gen/modules/92c_legendary_gaps.py`, changes to `92b_boss_links.py` and `gen/hidden_items.json`, and the `build-data` generated from them: boss and gear recipes, enderitium tags, structure loot, biome lists, temperature data.
- No jar was built from it.

## Next steps
1. Move it onto `origin/main` (below), then regenerate and check from `convergence-src`: `gen/run.py`, `validate.py`, `package.py`, `tools/quest_flow.py`, `tools/pack_audit.py`, with the commands in `HANDOFF.md`.
2. Compare with the areas asked for: a use for every boss drop, gear at a fair stage and balance, spawns and structures in modded biomes, climate, foods, duplicates hidden, Ashen-style textures, quests for every boss. Look for addons too, but ask the user before installing any.
3. Test in game. Structure or biome changes need a new world.

## Moving to the current main
This snapshot starts from a3ea1e5, which is older than `origin/main`. Run `git rebase origin/main`. For conflicts in generated files (`build-data`, `quest_links.json`, `mod_links.json`), take either side and regenerate.
In a git worktree set `PRISM_DATA` (Prism's data folder) and `PACK_MODS` (a folder with all the pack's mods).
Never push the old local `main` (442d3cc): that history was rewritten on the remote and still holds other people's resource and shader packs.
