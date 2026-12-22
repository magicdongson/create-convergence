# Handoff: cross-mod compat (Create, Ars Nouveau, Thaumaturge, Iron's, Cataclysm)

Branch `claude/crossmod-compat-4ac2af`. Last updated 2026-12-22.

## Current state
- Phase 1 (research) is done. The full report is in `CROSSMOD_AUDIT.md` (commit 833f8c8).
- **The user approved audit items 1, 3, 7 and 9** (2026-12-22).
- **Downloaded into the scratchpad,** sha1 and sha512 checked against Modrinth, jars read:
  - Create: Deployer API 1.3.0
  - Create: Ars Compat 1.0.1
  - Create Ars Nouveau 1.20.6
  - Create: Trading Floor 3.0.16
- **Added to the branch** (`mods.lock.json` + `minecraft/mods/.index/*.pw.toml`): items 1, 3 and 9 only. Restore the jars with `tools/fetch_mods.py`.
- **Item 7 (Create Ars Nouveau) is ON HOLD.** Its jar has real problems (see Known issues), so it waits for the user's decision.
- **Rebased on origin/main (2639453):** Central Kitchen and Farmer's Cutting removed, Kaleidoscope is the only kitchen, Waystones and others added. Re-tested at 15:40 on that pack with the same result: the game loaded, 66 recipe parse errors (the baseline), and no errors from the new mods.
- **The pack's own `minecraft/mods/.index/farmers-cutting-*.pw.toml` files** are still in git after main removed those jars, and Prism deletes them when the game starts. I restored them after the test; main should remove them in git.
- **First test launch (2026-12-22 15:35, before the rebase), items 1, 3 and 9 in "Test World":**
  - The game loaded and the player joined.
  - Recipe parse errors: 66, the same as the run before. All of them come from recipes for mods that aren't installed.
  - No errors or exceptions from deployer, trading_floor or createarscompat.
  - Deployer's bundled compat_manager, constants_manager and mixinextras loaded.
  - Trading Floor logs a harmless `${mod_id}.refmap.json` warning.
  - Create: Thaumaturgy's Essentia Packager and Gauge recipes need feature `essentia_logistics`, mod `deployer` and the item to exist. The Pech Trading Depot needs `pech_trading` and `trading_floor`. All of these are now met. **Not yet seen in EMI or by hand:** the Packager and Gauge recipes, the Mechanical Arm on an Arcane Pedestal, and the Trading Depot.
  - Afterwards the main checkout was restored: the test jars and the three new configs were removed, and the JEI ini line was reverted. The line JEI added (`trading_floor:potential_villager_trade`) is now in this branch's copy of the ini.
  - Default configs are kept in the scratchpad only. `trading_floor-server.toml`: `maxTradePerWork = 4`, villagers gain XP from depot trades, depots make no XP.

## Findings so far (details in CROSSMOD_AUDIT.md)
- **Base mods:** Create 6.0.10, Ars 5.14.0, Iron's 3.16.5 and Cataclysm 3.33 are the latest 1.21.1 NeoForge versions. Thaumaturge 1.1.1's latest version can't be checked: it is not on Modrinth, and cfwidget found no CurseForge slug.
- **Already-installed bridges:** Create: Thaumaturgy 1.0.0, Create: Wizardry 0.5.1-pre1, Ars Creo 5.4.0 and Ars 'n Spells 3.5.1. Cataclysm: Spellbooks stays disabled (combat).
- **Weakest link: Ars ↔ Create.** Only 13 recipes use Ars items in Create machines. Iron's has about 250, Thaumaturge about 55.
- **Create: Thaumaturgy's Essentia Packager and Gauge** need Create: Deployer API (not installed).
- **No KubeJS Thaumaturge exists.** Recommendation: keep the Python generator, no KubeJS.
- **Rejected:** Cataclysm x Create Integration, NeoCreate: Cataclysm, Create: Ars Nouveau Compat, Recipe Integration, Ars Technic, Electrodynamic Thaumaturgy.

## What's next
- **Ask the user about item 7:** leave it out (recommended), or install it with generator overrides that restore the 36 Ars recipes and the novice spell book and disable the Sauce Lib recipes. The 183 textures would still change.
- **Check by hand in game:** in EMI, Arcane Workbench recipes for the Essentia Packager and Gauge; the Mechanical Arm targets an Arcane Pedestal; the Trading Depot trades with a villager.
- **Before merging Trading Floor,** audit villager-trade exploits, in particular the Electrician and other modded trades.
- **To install on main** after the merge: `python3 tools/fetch_mods.py`. It reads `mods.lock.json` and checks sha1.

## Remaining audit items (not approved yet)
Recommended picks are items 1-6, 8 and 10 of audit §6.
1. **Downloads into the scratchpad:** Create: Deployer API 1.3.0 (Modrinth `deployer`) and Create: Ars Compat 1.0.1 (Modrinth `create-ars-noua`). Optional: Create Ars Nouveau 1.20.6 (`create-ars-nouveau`).
   - Read each jar's `neoforge.mods.toml` and contents first.
   - Then copy into `minecraft/mods` and add to `mods.lock.json` (url, sha1, size).
2. **Generator modules** in `convergence-src/gen/modules/`, each with `REQUIRES`, `g.need()` and dedupe checks:
   - Ars ↔ Create processing:
     - milling magebloom into fiber;
     - Create crushing for Ars Crush-glyph recipes that Create has no route for;
     - sequenced assembly for blank parchment.
   - Extend `77_aspects` to Ars, Iron's and Cataclysm materials that have no aspects.
   - Cataclysm material pass: building blocks; no combat or boss changes.
   - 3-6 extra infusion and crucible routes. Each keeps the item's native recipe.
   - A Thaumaturge research category ("Convergence Arcana", data `thaumaturge/research_entry`, `research_category`, `scan`). See Create: Thaumaturgy's jar for the format.
3. **Quests:** Mod Map row (`qc_web.py`). Run with the game closed.

## How to verify
- From `convergence-src`, in this order:
  1. `python3 -I gen/run.py ../minecraft/mods build-data`
  2. `python3 -I validate.py build-data`
  3. `python3 -I tools/pack_audit.py clashes`
  4. `python3 -I tools/pack_audit.py loops`
  5. `python3 -I tools/quest_flow.py`
  6. `package.py`
- **One test launch:**
  1. Check that no game is running: `pgrep -f 'java.*minecraft'`.
  2. Start it with `tools/test_launch.sh "Test World"`.
  3. Check:
     - `latest.log` has no recipe errors;
     - EMI shows the Essentia Packager and Gauge recipes;
     - the Mechanical Arm targets an Arcane Pedestal;
     - the research category opens.
  4. Stop it with `tools/test_stop.sh`.
- **The live instance is shared.** Install there only temporarily, then restore the main checkout's files from git.

## Open questions for the user
1. Which audit items to implement (recommended: 1-6, 8, 10)?
2. Install the optional Create Ars Nouveau (an Ars Source-fuelled burner)?
3. Install Create: Trading Floor later? It needs a villager-trade exploit audit first.

## Known issues
- **Create Ars Nouveau 1.20.6 (`createarscompact`), read from the jar:**
  - It replaces 36 Ars Nouveau recipes, mostly gold to brass. That overlaps `71_ars_nouveau`.
  - Its `novice_spell_book` needs `justdirethings:ferricore_*` tools. Just Dire Things is not installed, so the starting spell book becomes **uncraftable**.
  - Its source-gem and essence mixing recipes use the fluid `sauce:source_fluid`, from Sauce Lib, which is undeclared and not installed. Those recipes can't work.
  - Its essence recipe (1 essence + Source → 2 essences) would multiply essences, and its result uses `amount` where it should use `count`.
  - It replaces 183 Ars Nouveau textures with its own art.
  - Fixable only by overriding it from the generator, or by not installing it.
- **Create: Trading Floor** mixes into Villager, WorkAtPoi and the vanilla trade listings. The villager-voices branch was dropped, so only trade exploits remain to watch.
- **Create: Deployer API** mixes heavily into Create's packager, stock ticker and factory gauge code, and bundles compat_manager 1.0.10, constants_manager 1.1.0 and mixinextras 0.5.5. It needs NeoForge ≥21.1.265; the instance has 21.1.268.
- **Create: Wizardry** only allows Iron's up to 3.17.0. Don't update Iron's past 3.16.x until Wizardry updates.
- **Ars 'n Spells** lets spells deal up to 5× damage (`max_damage_multiplier = 5.0`). This is a combat effect that already exists; flagged, not changed.
- **Create: Thaumaturgy "cape server":** a third-party listing says the mod contacts one. Grep found no URLs or cape code in the installed 1.0.0 jar. Check again on any update.
