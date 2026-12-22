# Handoff: Villager News voice system (branch `claude/villager-voices-6c2373`)

Last updated 2026-12-22.

## Current state
**Blocked on a decision. No code, audio or jar exists yet.**
- Villager News assets can't go in the repo.
- The link-only route is gone too, because the port has been taken down; see "Update 2026-12-22" below.
- Waiting on the user to approve route (a), the original-only voice mod.

## What was checked
Source: https://github.com/Luporion/villager-news-addon-neoforge-port. It is a fork of AKIRA-MEDIA's NeoForge port, which comes from MarcYohannTheScripter's Fabric port of the Bedrock add-on.

| Part | Licence | Can it go in this repo? |
|---|---|---|
| Fabric template code it inherited | CC0 (`LICENSE`) | Yes |
| AKIRA-MEDIA's port code and changes | MIT (`LICENSE-PORT`) | Yes, with the MIT notice kept |
| MarcYohannTheScripter's upstream Java port code (most of the logic) | No licence ("subject to their author's rights") | No |
| Models, textures, animations, dialogue, names, and the **2,212 voice clips** | Copyright of Oreville Studios Ltd and Element Animation; the port claims no rights | No |

The original add-on is a paid Bedrock Marketplace product (1,170 Minecoins). Nothing found grants permission to redistribute its audio. Committing the jar or its sounds would hand paid, copyrighted assets to everyone who has this repo.

Nothing was downloaded. The verdict comes from the repo's `LICENSE`, `LICENSE-PORT` and `README.md`, read through the GitHub API.

## Update 2026-12-22: the port has been taken down
- The user chose a link-only approach: list the port in `mods.lock.json`, never commit its files. It **was not carried out**.
- The main port repo, `AKIRA-MEDIA/villager-news-addon-neoforge-port`, now returns HTTP 451. GitHub blocked it after a DMCA notice from Oreville Studios Ltd, dated 2026-10-21: https://github.com/github/dmca/blob/master/2026/10/2026-10-21-oreville-studios-2.md
  - The notice calls the port "Unauthorised Distribution of Our Commercial Product" and says "The entire repository is infringing".
  - Oreville filed 18 notices that month (`github/dmca` 2026/10/*oreville-studios*).
- The Luporion fork has no releases, and its source still carries the same assets.
- Linking or fetching the port would mean pulling in material its owner has formally taken down. Nothing was downloaded, and nothing was added to `mods.lock.json`.
- **EMF 3.3.17 and ETF 7.2.11 are already installed. ESF is not.**
- The only workable route left is **(a)**, the original-only voice mod. It does not need the port, ESF, or any Villager News assets.

## What works and is verified
- Nothing in game yet. The licence finding above is verified.

## Open questions (for the user)
1. **Which way forward?**
   - **(a) Original-only voice mod (recommended).** Our own mod in `convergence-src/villagervoices/`, written from scratch with no Villager News assets or upstream code. Voices are procedural synthesis: formant-shaped mumbles, grunts and "hrm"s. Creatures get layered, pitched and filtered versions of their own existing sounds.
   - **(b) Each player downloads the port themselves**, kept out of git and `mods.lock.json`. It is still an unlicensed copy of paid assets.
   - **(c) Drop the task.**
2. If (a): can the original clips be used as a listening reference for pacing and pitch? That means each person who has them listens to them; they are never copied into the repo.

## Next steps if (a) is chosen
1. **Audit entities.** Scan `minecraft/mods/*.jar` for entity registrations and sort them into villager, humanoid NPC, tameable, passive and dinosaur (Archie's Dinosaurs first). Write the list to `convergence-src/villagervoices/res/entities.json`.
2. **Scaffold the mod.** Copy the layout of `convergence-src/packview` and `convergence-src/flavorbuffs`: `src/dev/convergence/villagervoices/`, `res/META-INF/neoforge.mods.toml`, `deps`.
   - Core classes: `VoiceRegistry` (entity → profile), `Profile`/`Line` definitions, trigger handlers, per-mod `compat/` modules, and `VoiceConfig` (server-synced).
3. **Make the audio.**
   - Speech: a synthesis script (`convergence-src/villagervoices/tools/synth.py`, numpy and wave) writes `.ogg` files to `res/assets/villagervoices/sounds/`.
   - Creatures: layer, pitch and filter each species' own sounds from its mod jar.
   - Generate `sounds.json` from the same script.
4. **Write the triggers.** Use NeoForge events, not polling: `EntityInteract`, `LivingDamage`, `EntityJoinLevel`, `EntityLeaveLevel`, villager trade events, and a coarse per-entity idle timer driven by `EntityTickEvent` with cooldowns. The server picks each line, and the sound plays at the entity's position through `level.playSound`.
5. **Build the config UI.** Make it consistent with the pack's other screens: a registry by mod and type, a line browser with preview, and settings. Settings persist in `config/villagervoices-*.toml` and sync to clients with a payload.
6. **Test** per the brief: each entity in game, persistence after a restart, logs.
7. **Write** `convergence-src/villagervoices/COMPATIBILITY.md` and a HANDOFF.md section.

## How to build and test
- Build: `bash convergence-src/tools/build.sh villagervoices` produces `convergence-src/villagervoices/villagervoices.jar`.
- Install for a test, atomically, into the **main** instance: `cp villagervoices.jar <main>/minecraft/mods/villagervoices.jar.tmp && mv …tmp …jar`.
- Run the test:
  1. Check that no game is running: `pgrep -f 'java.*minecraft'`.
  2. Run the main checkout's `tools/test_launch.sh "Test World"`, then `tools/test_stop.sh`.
  3. Read `minecraft/logs/latest.log`.
- Remove the jar from the main `mods/` afterwards. Other sessions share that instance.

## Known issues
- None yet; nothing has been built.
