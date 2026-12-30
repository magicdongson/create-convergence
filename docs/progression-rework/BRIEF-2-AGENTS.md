# Second brief: who does what

The user's full request is `BRIEF-2.md`; the lead's findings and first decisions are `ADDITIONS.md`. Read both, then your own part below. The user, to the lead: "you choose all choices bruh". So decide yourself and write it down; ask the lead only when two areas collide.

## Rules for everybody
The rules 1 to 10 of `NIGHT-AGENTS.md` hold, with these changes:
- **Start** in your own worktree `C:/ccn/wt/<area>`, branch `claude/add-<area>`; the lead has made it. Work only there.
- **Mods to test with:** `C:/ccn/next/mods`: the pack as published plus Fight Club, Offgrid and Villages Unbound. Always `export PACK_MODS=C:/ccn/next/mods`. Read only, its jars are hard links. Configs: `C:/ccn/stage/config`; a config of your own goes in a copy, given as `PACK_CONFIG`.
- **Approved downloads:** those three and Throwback, nothing else. Throwback's author allows no download outside CurseForge, so nobody fetches it; the user may bring the file. Do not plan around its contents before that.
- **Decompiling:** `javap -c -p` from `C:/Program Files/Eclipse Adoptium/jdk-25.0.5.10002-hotspot/bin`. Offgrid's own source jar is unpacked in `C:/ccn/new4/ogs`, for reading only.
- All three mods are "all rights reserved": data, tags and mixins of ours only, never a copy of their files, textures, models or buildings.
- The repository is public: no names of players, no paths of this computer in what you commit beyond what is there already.
- One big test game at a time for everybody, two small ones. Look at the memory before you start one. Split long tests into parts of a few minutes.
- Write your part of `ADDITIONS.md` as a file of your own: `docs/progression-rework/additions/<area>.md`. The lead joins them.

## combat: Fight Club and Create Weaponry (`BRIEF-2.md` section 3)
Every melee weapon of the pack, about 380, gets a sensible place: which ones become Fight Club daggers, longswords, spears or maces by `weapon_items` data, and which stay as they are. The glaive, katana, mace and hammer of Create Weaponry (`create_wt`) each get a move of their own with a strength and a weakness, in a mod of ours. Better Combat, Punchy (with our `handfit`) and Fight Club must not fight over the same swing. Decide each of Fight Club's changes to vanilla (sword blocking, two weapons, anvil limit, potion stacks and cooldown, zombies and skeletons with new weapons) against our tiers and elites. Its own new weapons: only the materials that fill a gap, through the pack's metals and machines, at the right age; hide the rest properly (recipes, EMI, loot). Combined gear (`combine`, `alloygear`) must follow. Test with `Weapons`, `Hands`, `Melee`, `Swings` and tests of your own: damage, reach, area, speed, and that server and client agree.

## world: Villages Unbound (section 2)
Do the changes `ADDITIONS.md` lists as a data pack inside one of our mods or the generated data: missing pools, rich blocks, loot by age, no villages in the lava sea, none on top of other structures. Biomes of Tectonic, Nature's Spirit, BetterNether. Villagers must work and trade; no trade may skip an age. Check the look with Ashen in pictures of all five villages. Measure how much longer new land takes. End with the written recommendation the brief asks for. Also: new villages only appear in land nobody has visited; say what that means for the running server.

## loot: boss loot bags for every boss (section 4.6)
A new mod of ours after the design in `ADDITIONS.md`; improve the design where the code of the bosses says so. First a list of every boss and mini-boss of the pack and how each really gives its reward (loot table, code at death, chest, block, spawner, altar), as a table in your file. Then the mod: detection by data, record of who damaged the boss, one bag for each of them, only the owner can take and open it, safe from fire, lava, explosions, the void and time, kept through death, logging off and a restart, nothing doubled and nothing lost. Watch what listens to boss drops already: `worldtiers`, the quests and deeds, Curios and backpacks, machines that kill. Own textures in the Ashen style, one look per kind of boss with its name. Test with at least two players (fake players, or the way `Joined` joins a separate local server), and a restart in the middle.

## qa: Offgrid (section 1), and does everything still hold
Offgrid with our pack: Terrain Slabs, FramedBlocks, Copycats, Create contraptions, Sable ships, glass panes and `builderlinks`, `wrenchmore`, Shelves, snow, the shader, Diorama maps, Voxy, light. All its features in survival, with a hunt for doubled blocks and items (break, piston, contraption, explosion, slab halves, chunk border, restart). Frame rate, tick time, chunk building and memory with and without it. Then the shared tests again with all three mods (`Weapons` in two parts, `Hands`, `Shelves`, `Copies`, `Frost`, `WrenchAll`, `KitchenByHand`, `ToolBody`). Give a clear verdict: add as it is, add with settings or fixes, or leave out.

## Throwback, for both agents below
File: `C:/ccn/new4/jars/throwback-beta1-neoforge-1.21.1.jar`, unpacked for reading in `C:/ccn/new4/tb`, all its code as text in `C:/ccn/new4/tbp/all.txt` (190000 lines: search it, do not read it whole). Test mods: `export PACK_MODS=C:/ccn/next-tb/mods`. The lead's decisions are in `ADDITIONS.md`; change one only with a reason and say so. Changes to it are mixins and data of ours, never a changed copy of its jar.

## tbworld: Throwback's things and places (sections 4.1, 4.4, 4.5, 4.9)
Decisions 5, 6, 7, 9 and 10: the table of materials and what follows from it (ores, recipes, tags, loot, EMI, looks), its recipes through Create at the right age, its three cave biomes together with Tectonic and the pack's ores, life crystals and their look, chests, mobs that spawn, frame and tick cost of its events, and the installer for a file that is brought by hand (`tools/fetch_mods.py`, `mods.lock.json`, both install scripts, Windows and Linux).

## tbclass: Throwback's classes, weapons and bosses (sections 4.2, 4.3, 4.7)
Decisions 1, 2, 3, 4 and the reward side of 8: portals open, classes over the whole pack, one mana, accessory slots, every weapon of it with Better Combat, Punchy and Fight Club, the netherite, critical-hit and hurt-time changes judged against our tiers, and the three bosses in the ages with health, damage and rewards. Two other agents touch your area: **combat** decides the format for Fight Club data and owns `create_wt`; **loot** owns the bags. Write data for theirs only after reading their branches `claude/add-combat` and `claude/add-loot`.

## Later
Quests, looks and the last whole-pack tests start when these parts are merged.
