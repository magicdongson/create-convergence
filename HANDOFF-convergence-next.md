# Handoff: branch `convergence-next` (2026-12-25)

Everything from this round in one branch, on top of `origin/main` 8ce20ef. **Continue here.** Not merged into `main`.

## What is in it
| Work | State | Details |
|---|---|---|
| One toast per jam | done, checked in game | `HANDOFF-jam-toast.md` |
| Stockpots, jams and juices make three | done; recipes load in game, cooking a pot not tried | below |
| Legendary Monsters | done; static checks only, never started on this base | `HANDOFF-legendary-monsters.md` |
| Quest rewards, any order | done; checked in game with 8 mods | `HANDOFF-quest-rewards.md` |
| Essences: stronger, more per craft, one per potion effect | **not started** | below |

The combined tree was regenerated and passes `validate.py`, `gen_quests.py` and `tools/quest_flow.py` (same three `MISSING LINK` lines as `main`). **The combination itself has not been started in game.**

## Three portions
- `gen/modules/99b_three_portions.py` raises 105 stockpot recipes and 11 hand-made juices; the mixer juices are in `72_lso.py`, Wild Orchard's in `wildorchard/data.py`.
- Juices take three bottles of clean water, so no bottle comes from nothing. The stockpot asks for a bowl or bottle per portion.
- Still one: golden and enchanted golden apple jam and juice (three would copy the apple's blessing), boss dishes, the dragon stew block, hot cream, one-ingredient recipes, and recipes that already come in steps (`rice_1`). `KEEP` lists them with reasons.
- Kaleidoscope's loose versions of its soups (`flex_stockpot`, one of each ingredient) also stay at one.

## Next: essences
The user's request: "make essences more potent and provide more per craft because they use netherite, and make one for each potion effect in the mod pack".
- `convergence-src/tools/potions.tsv` lists all 92 potions of the full pack with effects, colours and whether they can be brewed. It comes from the new test word `potions` (`run.py NAME script --script FILE --all`).
- Everything is made by `tools/infusions.py` (`ESSENCES`); the items are registered by name in `Infusions.java` (`ESSENCES`), which should read them from `flavorbuffs_infusions.json` instead.
- Plan, not yet agreed in numbers: six per craft instead of two; one level above the strong potion for the time of the long one; effects without levels twice as long as the long potion; the food's own effects two levels up.
- Group potions by effect (strip `long_`, `strong_`, `_long`, `_strong`). Keep the five ids and names that exist (`mighty`, `swift`, `renewing`, `fireproof`, `nocturnal`): items and quests use them.
- **Trap:** instant effects (healing, harming, instant mana, antivenom) must be given for one tick. `Infusion.effects` multiplies seconds by 20, which would heal or hurt every tick.
- Resistance must stay below level V, or nothing can hurt. Turtle Master and Forest Dasher have two effects each.
- Potions that cannot be brewed need a decision: luck, Legendary Survival's heat and cold (their brewing is off on purpose, ferns make tea), and three of The Undead Revamped.
- Recipes with another mod's potion need a `mod_loaded` condition.
- Update the texts in `qc_brew.py` (`cb.essence` says "two Essences") and the expected values in `nexustest` `Teas.java`.

## Before merging into `main`
1. Start the full pack in a new world: `run.py NAME script --script nexustest/jam_toast.txt --all --without voxy --without hdr_mod` with the jars of this branch through `--jar`, and the `order` test of the quest branch.
2. Go through "Not tested" in `HANDOFF-legendary-monsters.md`.
3. Update the changed jars (`convergence-1.0.0.jar`, `wildorchard.jar`, `flavorbuffs.jar`), `minecraft/config/flavorbuffs-common.toml` and `minecraft/config/ftbquests` on the server and all clients together, with the server stopped.

## Traps
- `gen_quests.py` redraws many quest pictures and moves the `immersive` chapter on this machine. Both were restored.
- Commit from this machine with magicdongson's identity through the environment; git has none configured.
- Never push the local `main` of `Convergence Inventory Test` (442d3cc): it still holds the old history with other people's packs.
