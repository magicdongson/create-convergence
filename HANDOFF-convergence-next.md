# Handoff: branch `convergence-next` (2026-12-25)

Everything from this round in one branch, on top of `origin/main` 8ce20ef. **Continue here.** Not merged into `main`. Open tasks and the full checklist: `HANDOFF-CHECK-EVERYTHING.md`.

## What is in it
| Work | State | Details |
|---|---|---|
| One toast per jam | done, checked in game | `HANDOFF-jam-toast.md` |
| Stockpots, jams and juices make three | done; recipes load in game, cooking a pot not tried | below |
| Legendary Monsters | done; loads in game with the full pack, its content not played | `HANDOFF-legendary-monsters.md` |
| Quest rewards, any order | done; checked in game with 8 mods | `HANDOFF-quest-rewards.md` |
| Essences: stronger, six per craft, one per potion effect (43) | done, checked in game (128 of 128) | below |

The combined tree was regenerated and passes `validate.py`, `gen_quests.py` and `tools/quest_flow.py` (same three `MISSING LINK` lines as `main`). The whole merged pack starts, makes a world and passes `teas` (2026-12-25). The `order` quest test and Legendary Monsters' own content were not run on it.

## Three portions
- `gen/modules/99b_three_portions.py` raises 105 stockpot recipes and 11 hand-made juices; the mixer juices are in `72_lso.py`, Wild Orchard's in `wildorchard/data.py`.
- Juices take three bottles of clean water, so no bottle comes from nothing. The stockpot asks for a bowl or bottle per portion.
- Still one: golden and enchanted golden apple jam and juice (three would copy the apple's blessing), boss dishes, the dragon stew block, hot cream, one-ingredient recipes, and recipes that already come in steps (`rice_1`). `KEEP` lists them with reasons.
- Kaleidoscope's loose versions of its soups (`flex_stockpot`, one of each ingredient) also stay at one.

## Essences
- One table: `convergence-src/tools/essences.py` (item, sources, effects, colour, quest text, 7x7 badge). Then `python3 tools/infusions.py`, build `flavorbuffs`, `python3 gen_quests.py`. The mod registers the items from its own `flavorbuffs_infusions.json`.
- Six per craft instead of two. One level above the strongest potion for as long as the long one; without levels twice as long. The food's own effects: two levels up, twice the time.
- `tools/potions.tsv` lists all 92 potions of the pack. Write it again with the test word `potions` after a mod with potions is added.
- Kept lower on purpose, because more would kill at full health: Harming (level II), Blasting (level II), Freezing (90 s), Mysterious Poison (90 s).
- Not brewable here, so made of an item: Luck (Gildfruit Jam), heat and cold (fern teas), Hydration (clean water), Thirst (Dried Kelp Block), Sleepwalking, Stinky Honey and Minos (drops of The Undead Revamped).
- `validate.py` needs the new `flavorbuffs.jar` and `wildorchard.jar` in `PACK_MODS`; with the played jars it reports missing essences. Use a folder of links with this branch's jars on top.
- Test: `run.py NAME teas --all` checks every recipe and eats bread with every essence.
- Quest rewards gave the old `jam_toast`; they now give apple, plum, pear, cherry, orange and lemon ones.

## Before merging into `main`
1. Run the `order` test of the quest branch on the full pack, with this branch's jars through `--without NAME.jar --jar PATH` (write `.jar`: `--without nexus` also drops nexuslib).
2. Go through "Not tested" in `HANDOFF-legendary-monsters.md`.
3. Update the changed jars (`convergence-1.0.0.jar`, `wildorchard.jar`, `flavorbuffs.jar`), `minecraft/config/flavorbuffs-common.toml` and `minecraft/config/ftbquests` on the server and all clients together, with the server stopped.

## Traps
- `gen_quests.py` redraws many quest pictures and moves the `immersive` chapter on this machine. Both were restored.
- Commit from this machine with magicdongson's identity through the environment; git has none configured.
- Never push the local `main` of `Convergence Inventory Test` (442d3cc): it still holds the old history with other people's packs.
