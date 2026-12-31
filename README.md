# Create: Convergence

A Minecraft 1.21.1 modpack (NeoForge 21.1.268, Prism Launcher) where every mod feeds the same machine: Create, magic, monsters,
cooking and flight share recipes, and it all leads to one very expensive cake.

**[Explore the pack](https://magicdongson.github.io/create-convergence/)**: every mod, how they connect, what to do first, and what is new.
You can also [read it on GitHub](https://github.com/magicdongson/create-convergence/tree/showcase#readme) or
[download it as one file](https://github.com/magicdongson/create-convergence/releases/download/showcase-page/create-convergence.html).

## What is in it
- About 180 mods, joined by more than 3,000 recipes of our own.
- A quest book with about 1,000 quests, from the first shaft to the last boss.
- Mods made for this pack, among them:
  - **Nexus:** one screen for your inventory, backpacks, trinkets, armor, crafting, and the animals and chests you open.
  - **Convergence Armor:** the last armor set, nearly unkillable, in any colors you like.
  - **Wild Orchard, Flavor Buffs:** fruit trees, coffee, tea, and food that does what it tastes like.
  - **Brass Terminal, Block XP, Alloy Gear:** storage for Create, experience for digging, and gear from every metal.
- Keys that stay yours through updates: [the list](KEYBINDS.md).
- One look for all of it: the Ashen textures, extended to the mods, and a tuned Eclipse shader.

## Install the Progression Rework (this branch)
Install [Prism Launcher](https://prismlauncher.org) first, open it once and sign in. Then run one command. It makes its own instance,
**Create Convergence Progression Rework**, next to the normal pack. Run the same command again to update.

**Windows** (PowerShell):
```powershell
irm https://raw.githubusercontent.com/magicdongson/create-convergence/convergence-progression-rework/install.ps1 | iex
```
**Linux and Mac** (needs Git and Python 3.11 or newer):
```bash
curl -fsSL https://raw.githubusercontent.com/magicdongson/create-convergence/convergence-progression-rework/install.sh | bash
```
**One file you download yourself.** The author of [Throwback](https://www.curseforge.com/minecraft/mc-mods/throwback/files/all) allows
downloads only on CurseForge. The command opens that page and waits: download the named file, leave it in your downloads folder, and
the command finds it, checks it and puts it in its place. Closed it too early? Run the same command again. Without the file the game
stops at the start and says what is missing.

**Server owners** do the same once: `python3 tools/fetch_mods.py --manual-into SERVER/mods [FILE]`. Do not pass Throwback's file on
to others, also not inside a server zip.

**[Explore the rework](https://magicdongson.github.io/create-convergence/rework/)**: its quests, recipes, mods and what is new.

Start a new world: worlds of the normal pack do not fit.

## Install the normal pack by hand
You need [Prism Launcher](https://prismlauncher.org), [Python 3.11 or newer](https://www.python.org/downloads/), Git, and memory to give the game 10 GB.

1. Clone this repo **into Prism's instances folder** (in Prism: Folders > Instances):
   `git clone https://github.com/magicdongson/create-convergence.git "Create Convergence"`
2. Go into that folder and run `python tools/setup.py` (Linux and Mac: `python3`). It downloads the mods, resource packs and shader from
   their authors' pages, checks every file, and applies our changes. If a file has to be downloaded by hand, it says which one and where to put it.
   Then run it again: it only does what is missing.
3. Restart Prism if the pack does not show up, and play. If Prism asks for Java, pick version 21.

Run the setup **before the first start**, because Minecraft forgets resource packs that are not there yet.

**To update:** close the game, `git pull`, and run `python tools/setup.py` again.

Worlds are not in the repo. Share a world separately, or play on a server.

## Work on it
- **Read first:** [HANDOFF.md](HANDOFF.md) has the technical notes, [CONVERGENCE-README.md](CONVERGENCE-README.md) the pack's rules.
- **Never commit other people's mods, resource packs or shaders.** Put a new mod's jar in `minecraft/mods`, run `python tools/lock_mods.py`, and commit
  `mods.lock.json`. If it is not on Modrinth, the tool tells you what to do.
- **Recipes:** edit `convergence-src/gen/modules/*.py`. Then, in `convergence-src`:
  `python gen/run.py ../minecraft/mods build-data && python validate.py build-data && python package.py build-data ../minecraft/mods/convergence-1.0.0.jar`
- **Quests:** edit `convergence-src/qc_*.py` and run `gen_quests.py` (needs Pillow). Do not edit quests in the game as well.
- **Our own mods:** `convergence-src/tools/build.sh <mod>` (JDK 21; on Windows from Git Bash). Copy the jar to `minecraft/mods` with the game closed.
- **Resource bundle:** change it with `build_ashen_bundle.py` and `convergence-src/extend_ashen.py`, then run `python tools/make_pack_patch.py "Ashen Bundle"`
  and commit `tools/packs`. The patch holds only our changes.
- **Paths:** the tools find the instance and Prism's libraries themselves once the pack has been started. If the repo is not in Prism's instances folder, set `PRISM_DATA`.
- Every push to `main` rebuilds the website. Commit titles show up there as news, so write them for players.

## Credits
All mods, resource packs and shaders belong to their authors, and their licences apply. This repo holds our own mods, recipes, quests and settings,
plus patches that change the originals on your own PC. The website links to every mod's page. The look of the pack builds on:

- [Ashen 16x](https://modrinth.com/resourcepack/ashen/version/xiwrkYeI)
- [Bushy Leaves](https://modrinth.com/resourcepack/bushy-leaves/version/Nx48HzUJ)
- [Ashen Autumn Forest](https://modrinth.com/resourcepack/ashen-autumn-forest/version/ZzkNMsP3)
- [Ashen + Nature's Spirit](https://modrinth.com/resourcepack/ashen-plus-natures-spirit/version/j5hEVfUl)
- [Ashen Curios Compat](https://modrinth.com/resourcepack/ashen-curios-compat/version/aU3DcFSF)
- [Farmer's Delight Refabricated Ashen Compat](https://modrinth.com/resourcepack/farmers-delight-refabricated-ashen-compat/version/6AYL7JGD)
- [Fresh Animations](https://modrinth.com/resourcepack/fresh-animations/version/HC1XRKGD)
- [Fresh Animations: Extensions](https://modrinth.com/resourcepack/fresh-animations-extensions/version/zphVu6Oe)
- [Ashen Custom Mobs](https://modrinth.com/resourcepack/ashen-custom-mobs/version/ac8YfeEi)
- [Ashen Custom Mobs x Fresh Animations](https://modrinth.com/resourcepack/ashen-custom-mobs-x-fresh-animations/version/iuyrtcku)
- [Torrezx-Blaze rework](https://modrinth.com/resourcepack/torrezx-blaze-rework/version/Kruyzpll)
- [Effect Icons Recrafted](https://modrinth.com/resourcepack/effect-icons-recrafted/version/JOiXulBp)
- [Eclipse shader](https://github.com/Merlin1809/Eclipse-Shader/tree/e89e6c6eda248ae946480bd131db1b2a0a0f5c9e)
- [Complementary Shaders - Unbound](https://modrinth.com/shader/complementary-unbound/version/r5.10.1) and [Reimagined](https://modrinth.com/shader/complementary-reimagined/version/r5.10.1), two other shaders to choose from, unchanged

Are you an author and something here is not right? Please open an issue, and we will fix or remove it.
