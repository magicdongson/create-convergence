# Handoff: branch `jam-toast` (2026-12-25)

The user's request: "jam toasts should respect the type of jam used".

## Done
- `wildorchard:jam_toast` is replaced by one toast per jam, 15 in all (`<fruit>_jam_toast`), each with its own recipe (bread + that jam = 2 toasts), name and a spread in the colours of its jam.
- Flavor Buffs reads flavors from the item id, so each toast should get the effect of its own fruit plus the one for bread.
- Golden and enchanted golden apple toasts hold half of their jar's blessing, because one jar covers two toasts. They are on Flavor Buffs' exclude list, like the jams (`Spec.java` and `minecraft/config/flavorbuffs-common.toml`).
- Enchanted golden apple jam can now go on toast. It was left out before so nobody used it by accident; with a toast of its own that no longer applies.
- Old `jam_toast` items turn into cherry jam toast through a registry alias.
- `wildorchard.jar` and `flavorbuffs.jar` in `minecraft/mods` are built from this branch.

## Tested in game (2026-12-25, full pack, private test game)
Every toast has the effect of its fruit plus the one for bread, the golden ones keep half of the apple's blessing, an old `jam_toast` arrives as cherry jam toast, and no recipe failed to load.

## Next steps
1. Refresh `tools/recipes/recipes.json` (see "recipe_book.py" in `HANDOFF.md`): the website still lists the single Jam Toast.
2. Merge into `main`. Update both jars and the config on the server and on every client together.

## Traps
- `art.py` draws some block textures slightly differently on this Linux machine. Only the toast files were committed; restore the other textures after running it.
- `art.py` also writes "Iraqi Chai" where the committed name is "Arabic Chai". The committed name was kept.
- The clone `Convergence Inventory Test` has a stale `main`: the remote history was rewritten, so it shows 98 ahead and 128 behind. Start from `origin/main`, never push that `main`.
- That clone also has old uncommitted work, plus a first try at this change in `convergence-src/wildorchard` that this branch replaces.

## Parallel work, each on its own branch with its own handoff
- `wip-legendary-monsters`: full integration of Legendary Monsters, unfinished snapshot (`HANDOFF-legendary-monsters.md`).
- `wip-quest-rewards`: new quest rewards and quests in any order, unfinished snapshot (`HANDOFF-quest-rewards.md`).
- If `legendary-monsters` or `quest-rewards` exist without `wip-`, they are newer.
