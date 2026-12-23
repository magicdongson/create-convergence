# Handoff: cross-mod compat (Create, Ars Nouveau, Thaumaturge, Iron's, Cataclysm)

> **Merged into main on 2026-12-22, with the generator items (2, 4, 5, 6, 8, 10) and the villager-trade audit done.** See "session 5" in `HANDOFF.md`. The notes below are from before the merge; only "check by hand" is still open.

Branch `claude/crossmod-compat-4ac2af`, rebased on origin/main 2639453. Last updated 2026-12-22.
The full research is in `CROSSMOD_AUDIT.md`. Its §9 gives the status of each item.

## Current state
| Audit item | State |
|---|---|
| 1. Create: Deployer API 1.3.0 | **On the branch, tested** (loads clean) |
| 3. Create: Ars Compat 1.0.1 | **On the branch, tested** (loads clean) |
| 9. Create: Trading Floor 3.0.16 | **On the branch, tested** (loads clean); villager-trade exploit audit still to do |
| 7. Create Ars Nouveau 1.20.6 | **Left out** (the user's decision, 2026-12-22); reasons below |
| 2, 4, 5, 6, 8, 10 (generator work, quests) | Not approved yet, not started |

- **What "on the branch" means:** an entry in `mods.lock.json` plus a Prism index file in `minecraft/mods/.index/` (`deployer.pw.toml`, `create-ars-noua.pw.toml`, `create-trading-floor.pw.toml`). Jars are not in git (`.gitignore`). `python3 tools/fetch_mods.py` downloads them and checks sha1.
- **Also on the branch:** one line in `minecraft/config/jei/client/recipe-category-sort-order.ini` (`trading_floor:potential_villager_trade`), which JEI adds when Trading Floor is present.
- **The live instance (main checkout) has none of these.** After each test the jars and configs were removed and git files restored.

## Tested
Two launches into "Test World" with the three jars copied in temporarily. The second, at 15:40, was on the rebased pack (Kaleidoscope as the only kitchen, Waystones added).
- The game loaded and the player joined the world.
- Recipe parse errors: 66, the same as the pack without the new mods. All come from recipes for mods that aren't installed.
- No errors or exceptions from `deployer`, `trading_floor` or `createarscompat`. Deployer's bundled compat_manager 1.0.10, constants_manager 1.1.0 and mixinextras 0.5.5 load. Trading Floor logs a harmless refmap warning.
- Create: Thaumaturgy's Essentia Packager and Gauge recipes have their conditions met: feature `essentia_logistics`, mod `deployer`, and the item exists. So does the Pech Trading Depot: `pech_trading` and `trading_floor`.
- **Not checked by hand yet:**
  - those recipes in EMI;
  - the Mechanical Arm working an Arcane Pedestal;
  - a villager trading at a Trading Depot.

## Item 7: Create Ars Nouveau 1.20.6 (`createarscompact`), why it is left out
Read from the jar (sha1-checked download from Modrinth):
- **It replaces 36 Ars Nouveau recipes,** mostly gold swapped for brass. That overlaps `71_ars_nouveau`.
- **It breaks the starting spell book:** `novice_spell_book` needs `justdirethings:ferricore_*` tools, and Just Dire Things isn't installed.
- **Some recipes can't work:** its source-gem and essence mixing recipes need the fluid `sauce:source_fluid`, from Sauce Lib, which it doesn't declare and which isn't installed.
- **It has a duplication loop:** 1 essence + Source → 2 essences. Its result also uses `amount` where it should use `count`.
- **It changes Ars's look:** it replaces 183 Ars Nouveau textures with its own art.

**Decision (user, 2026-12-22): left out.** It is not in `mods.lock.json`. If it is ever wanted again, it would need a generator module that restores the 36 Ars recipes and the novice book from `g.orig` and disables the Sauce Lib and essence recipes. The textures would still change.

## Next steps
1. **Check by hand** in one test launch:
   - EMI → Arcane Workbench shows the Essentia Packager and Essentia Gauge;
   - a Mechanical Arm can target an Arcane Pedestal (Create: Ars Compat);
   - a Trading Depot next to a villager trades.
2. **Villager-trade exploit audit** before Trading Floor reaches main. List every villager trade, Electrician and modded ones included, and look for loops once trades are automated. `trading_floor-server.toml` defaults: `maxTradePerWork = 4`; villagers gain XP from depot trades; depots make no XP.
3. **The rest of the audit, if the user approves.** Generator modules in `convergence-src/gen/modules/`, each with `REQUIRES`, `g.need()` and dedupe checks:
   - Ars ↔ Create processing:
     - milling magebloom into fiber;
     - Create crushing for Ars Crush-glyph recipes that Create has no route for;
     - sequenced assembly for blank parchment.
   - Extend `77_aspects` to Ars, Iron's and Cataclysm materials that have no aspects.
   - Cataclysm material pass: building blocks; no combat or boss changes.
   - 3-6 extra infusion and crucible routes. Each keeps the item's native recipe.
   - A Thaumaturge research category "Convergence Arcana" (data `thaumaturge/research_entry`, `research_category`, `scan`; Create: Thaumaturgy's jar shows the format).
   - Quests: a Mod Map row (`qc_web.py`). Run with the game closed.
4. **Merge is the main session's job,** on the user's word. After it, run `python3 tools/fetch_mods.py` on the live instance.

## How to verify
- **Generator, from `convergence-src`,** in this order:
  1. `python3 -I gen/run.py ../minecraft/mods build-data`
  2. `python3 -I validate.py build-data`
  3. `python3 -I tools/pack_audit.py clashes`
  4. `python3 -I tools/pack_audit.py loops`
  5. `python3 -I tools/quest_flow.py`
  6. `python3 -I package.py build-data ../minecraft/mods/convergence-1.0.0.jar`
- **Test launch** (the live instance is shared, one launch at a time):
  1. Check that nothing is running: `pgrep -f 'java.*minecraft'` prints nothing.
  2. Save `git status --porcelain --untracked-files=all` and copy the jars into `minecraft/mods`.
  3. Run `tools/test_launch.sh "Test World"` from the instance root.
  4. Read `minecraft/logs/latest.log`. The baseline is 66 `Parsing error loading recipe` lines.
  5. Run `tools/test_stop.sh`.
  6. Remove the jars and the new configs (`deployer-client.toml`, `deployer-server.toml`, `trading_floor-server.toml`).
  7. `git checkout --` any file the launch changed, then diff against the saved status.

## Open questions for the user
1. Approve the generator items 2, 4, 5, 6, 8 and 10? (Deferred by the user on 2026-12-22: "not now".)
2. Who runs the villager-trade audit for Trading Floor: this branch, or main?

## Known issues
- **Pack issue found during testing:** `minecraft/mods/.index/farmers-cutting-betterend.pw.toml` and `farmers-cutting-betternether.pw.toml` are still in git, though main removed those mods. Prism deletes them when the game starts. I restored them after each test; main should `git rm` them.
- **Create: Wizardry** only allows Iron's up to 3.17.0. Don't update Iron's past 3.16.x until Wizardry updates.
- **Ars 'n Spells** lets spells deal up to 5× damage (`max_damage_multiplier = 5.0`). This combat setting already exists; flagged, not changed.
- **Create: Deployer API** hooks deeply into Create's packager, stock ticker and factory gauge code. It needs NeoForge ≥21.1.265 (the instance has 21.1.268). Watch Brass Terminal and stock networks when testing.
- **Create: Thaumaturgy "cape server":** a third-party listing says the mod contacts one. Grep found no URLs or cape code in the installed 1.0.0 jar. Check again on any update.
- **Thaumaturge's upstream version can't be checked:** it isn't on Modrinth, and cfwidget found no CurseForge slug.
