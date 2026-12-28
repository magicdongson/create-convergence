# Handoff: branch `quest-rewards` (2026-12-25)

Based on `origin/main` 8ce20ef. It replaces the unfinished snapshot `wip-quest-rewards`. Not merged; the user decides when.

The request: "rework all quest rewards - let them be completed out of order as well - rewards can be food, materials used to complete the same quest, look at ATM 10 and raspberry flavored as inspo".

## Rewards
- All rules and picks are in `convergence-src/quest_rewards.py`; its docstring explains them. Each quest gives xp and one to three items: food, materials for the same quest or the next one, more for bigger quests.
- Several hundred quests have a line in `HAND`. Any other quest gets a reward from its chapter's theme and stage (`CHAPTER`, `THEME`, `REFUND`), so a new quest needs nothing. **A new chapter needs a line in `CHAPTER`**, or `gen_quests.py` stops before it writes anything.
- `rw=[...]` on a quest overrides everything and is not checked (the full Convergence armor uses it).
- `gen_quests.py` stops when a reward is on the never-give list (`GATED`: boss, capstone and gate items), comes from a later stage than its quest, or is given twice. `tools/quest_flow.py` prints `REWARD NOBODY CAN GET` for an item without a source.
- Checkmarks can now be ticked on day one, so they give at most 30 xp and a snack or starter items. Six checkmarks that were worth more now ask for something real: the four Immersive Engineering multiblocks, the Occultism crusher and the Cloud Hamlet use advancements. `c.done` asks for the four creative items.
- Reward ids of xp are unchanged and items have new ids, so players can still claim the new items on quests they finished before.

## Any order
- FTB Quests' `flexible` mode stores progress early, but it neither completes nor pays out a quest before its predecessors.
- So there is a hidden chapter `open` with one empty quest that completes itself at login. Every quest with predecessors also depends on that chapter and needs only one of its dependencies. The lines are still drawn as guidance.
- In a world from before this change, the next login finishes every quest whose items were already found. That can show many toasts at once.
- After an admin resets all progress, quests are locked until the player logs in again.
- A reward can no longer finish another quest (2026-12-28, QUESTS-059): `quest_rewards.INSTEAD` swaps whatever a quest asks for, and the generator stops when one is left.

## Checked
- `gen_quests.py`, `validate.py`, `tools/quest_flow.py` are clean apart from three `MISSING LINK` lines and the `DEAD END` lines. The three missing links are on `main` too. The `DEAD END` lines were not read one by one.
- In a running game with 8 mods (`nexustest/run.py order order --mods <list>`, 17 checks): no quest is locked, a quest finishes and pays out before its predecessor, a second claim gives nothing, and an old locked world catches up at login.
- **Not checked:** the full pack in game. With 8 mods, 559 of 1852 item rewards belong to mods that were not loaded; their ids were only checked against the mod jars. Run `nexustest/run.py order order --all --heap 8` when no other game is open. Nobody has played through the balance either.

## Next steps
1. In a worktree, set `PACK_MODS` and `PRISM_DATA`, then run `tools/build.sh nexus questitems nexustest` (the test jars are not in git).
2. With no other game open, run `python3 nexustest/run.py order order --all --heap 8` from `convergence-src`. It must end with `failed=0`, including "item rewards all exist". Look at `testrun/order/screenshots`.
3. Merge into `main` when the user says so. If quests changed on either side, regenerate, run `validate.py` and `tools/quest_flow.py`, and restore the redrawn pictures.
4. Give the merged `minecraft/config/ftbquests` to the server while it is stopped. No mod jar changed. Players get the catch-up at their next login.
5. Ask the user how the rewards feel after some play, and adjust `HAND` or `THEME`.

Nothing in the code is half done.

## Traps
- Set `PACK_MODS` to the mods folder of the instance that is played (`Create Convergence/minecraft/mods`, read only). With older jars `validate.py` and `quest_flow.py` report errors that are not real.
- `gen_quests.py`, and even `quest_flow.py`, redraw the quest pictures and `mod_links.json`. They came out different here, and this branch does not need them, so they were restored with `git checkout -- convergence-src/build-data convergence-src/mod_links.json`.
- When merging with a branch that also changes quests, take either side of the generated `minecraft/config/ftbquests` files and regenerate.
