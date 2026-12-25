# Handoff: branch `jam-toast` (2026-12-25)

The user's request: "jam toasts should respect the type of jam used".

## Done
- `wildorchard:jam_toast` is replaced by one toast per jam, 15 in all (`<fruit>_jam_toast`), each with its own recipe (bread + that jam = 2 toasts), name and a spread in the colours of its jam.
- Flavor Buffs reads flavors from the item id, so each toast should get the effect of its own fruit plus the one for bread.
- Golden and enchanted golden apple toasts hold half of their jar's blessing, because one jar covers two toasts. They are on Flavor Buffs' exclude list, like the jams (`Spec.java` and `minecraft/config/flavorbuffs-common.toml`).
- Enchanted golden apple jam can now go on toast. It was left out before so nobody used it by accident; with a toast of its own that no longer applies.
- Old `jam_toast` items turn into cherry jam toast through a registry alias.
- `wildorchard.jar` and `flavorbuffs.jar` in `minecraft/mods` are built from this branch.

## Not tested
Both mods compile. A test game was stopped while it was still loading, so nothing has been seen in game.

## Next steps
Run from `convergence-src`. In a git worktree set `PRISM_DATA` (Prism's data folder) and `PACK_MODS` (a folder with all the pack's mods).
1. `tools/build.sh wildorchard flavorbuffs nexus nexustest questitems`
2. Start the private test game (own folder, does not touch a running game):
   `python3 nexustest/run.py toast script --script nexustest/jam_toast.txt --only wildorchard,flavorbuffs,nexus,emi,ftbquests,create,farmersdelight,kaleidoscope_cookery,legendarysurvivaloverhaul,ars_nouveau,betternether,upfall,subterrous,natures_spirit --without wildorchard --without flavorbuffs --jar "$PWD/wildorchard/wildorchard.jar" --jar "$PWD/flavorbuffs/flavorbuffs.jar" --heap 5`
3. In `testrun/toast`, check: `flavorbuffs_foods.tsv` gives every toast the effect of its fruit; the screenshots show the right recipes and tooltips; the given old `jam_toast` arrives as cherry jam toast; the log has no errors about `wildorchard`.
4. Refresh `tools/recipes/recipes.json` (see "recipe_book.py" in `HANDOFF.md`): the website still lists the single Jam Toast.
5. Merge into `main` once it passes. Update both jars and the config on the server and on every client together.

## Traps
- `art.py` draws some block textures slightly differently on this Linux machine. Only the toast files were committed; restore the other textures after running it.
- `art.py` also writes "Iraqi Chai" where the committed name is "Arabic Chai". The committed name was kept.
- The clone `Convergence Inventory Test` has a stale `main`: the remote history was rewritten, so it shows 98 ahead and 128 behind. Start from `origin/main`, never push that `main`.
- That clone also has old uncommitted work, plus a first try at this change in `convergence-src/wildorchard` that this branch replaces.

## Parallel work, each on its own branch with its own handoff
- `wip-legendary-monsters`: full integration of Legendary Monsters, unfinished snapshot (`HANDOFF-legendary-monsters.md`).
- `wip-quest-rewards`: new quest rewards and quests in any order, unfinished snapshot (`HANDOFF-quest-rewards.md`).
- If `legendary-monsters` or `quest-rewards` exist without `wip-`, they are newer.
