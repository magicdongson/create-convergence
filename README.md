# Create: Convergence (Minecraft 1.21.1 · NeoForge 21.1.268 · Prism Launcher instance)

Create-centred modpack: cross-mod progression, custom mods (Brass Terminal, Block XP, Flavor Buffs, Convergence Armor), FTB Quests book,
Ashen-styled resource bundle. Full technical notes: **HANDOFF.md**. Player overview: **CONVERGENCE-README.md**.

**See everything in the pack:** [read it on GitHub](https://github.com/magicdongson/create-convergence/tree/showcase#readme), or
[download the interactive page](https://github.com/magicdongson/create-convergence/releases/download/showcase-page/create-convergence.html) and open it in a browser.
Both rebuild themselves after every push to `main`.

## Set up (friend / new machine)
1. Clone this repo **into Prism's instances folder** (Prism → Folders → Instances), e.g.
   `git clone <repo-url> "Create Convergence"`
2. In that folder: `cp instance.portable.cfg instance.cfg` (Windows: `copy instance.portable.cfg instance.cfg`)
3. Download the third-party mods: `python3 tools/fetch_mods.py` (needs Python 3; verifies every file's SHA-1).
   Then run `sh tools/fetch_external.sh` (Windows: from Git Bash) for The Ravenous, which may only come from CurseForge.
4. Restart Prism if the instance does not show up (it only rescans when that folder changes). Pick your Java 21 in instance settings if Prism asks. Memory is set to 10 GB.

Worlds (`minecraft/saves`) are not in the repo. Share a world separately or play on a server.

## Working on it together
- `git pull` before starting, then rerun `python3 tools/fetch_mods.py` if `mods.lock.json` changed.
- Added or updated a mod? Put the jar in `minecraft/mods`, run `python3 tools/lock_mods.py`, and commit
  `mods.lock.json`. Jars it reports as "not on Modrinth" get committed directly (add a `!minecraft/mods/<file>` line to `.gitignore`).
- Recipes/compat: edit `convergence-src/gen/modules/*.py`, then (in `convergence-src`)
  `python3 gen/run.py ../minecraft/mods build-data && python3 validate.py build-data && python3 package.py build-data ../minecraft/mods/convergence-1.0.0.jar`.
- Quests: `convergence-src/gen_quests.py` (+ `qc_*.py`). Don't edit quests in-game and in the generator at the same time.
- Custom Java mods: `convergence-src/tools/build.sh <mod>` (JDK 21 or newer; on Windows run it from Git Bash). The jar lands in
  `convergence-src/<mod>/<mod>.jar`; copy it to `minecraft/mods` with the game closed.
- All tools find the instance and Prism's libraries by themselves (`convergence-src/pack_paths.py`). Launch the instance once
  first so Prism has downloaded them. If the repo is not inside Prism's instances folder, set `PRISM_DATA`.
- On Windows use `python` instead of `python3`. The quest generator needs Pillow; if it is a per-user install, leave out `-I`.
- Resource bundle: `build_ashen_bundle.py` needs the source packs from the original machine (point `ASHEN_SOURCES` at their folder);
  the built zip is committed, so you only need this to change the bundle.

Keep this repository **private**: it contains some third-party mod jars that are not on Modrinth.
