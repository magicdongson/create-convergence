# Handoff: Legendary Monsters integration (branch `legendary-monsters`)

Last updated 2026-12-25. Mod version: 2.2.4 for 1.21.1. Based on `origin/main` 8ce20ef. Not merged; the user decides when.

## State
The integration is complete and no part is half-written. After the move to the current `origin/main` it was regenerated and passed the static checks again, but **that build has not been started yet**. The server test below ran on the older base (442d3cc).

## Next steps
1. In a worktree, set `PACK_MODS` to a folder with all the pack's mods (read only) and put the Ashen Bundle zip in `minecraft/resourcepacks`. It is no longer in git, and without it the quest pictures lose their Ashen look.
2. From `convergence-src`: `python3 gen/run.py "$PACK_MODS" build-data`, `python3 tools/quest_flow.py`, `python3 gen_quests.py ../minecraft/config/ftbquests/quests <refs.json>`, `python3 validate.py build-data <refs.json>`, `python3 package.py "$PWD/build-data" "$PWD/../minecraft/mods/convergence-1.0.0.jar"`. Do not use `-I` with `package.py`: it then cannot find `pack_paths`.
3. Start a dedicated server in a new world with this build. Look for errors that name `legendary_monsters` or `convergence`, then repeat the `/locate` and `/loot` checks below. Lootr is new on main: open a lair chest and check that it still holds the added items.
4. In a game window, go through "Not tested" below.
5. `gen_quests.py` reports one pair of tangled lines in the `immersive` chapter and moves its quests. That output was left out of this branch; whether plain `origin/main` does the same was not checked. The session that owns the quest engine can run `quest_layout.py`.
6. Merge into `main` when the user says so, then regenerate.

## What was connected
Generator code: `convergence-src/gen/modules/92c_legendary_gaps.py` (new) and `92b_boss_links.py`.

| Area | Change |
|---|---|
| Gear | 14 recipes are built in Mechanical Crafters: Axe of Lightning, Monstrous Anchor, Fiery Jaw, Sand Cannon, Chorus Cannon, Atmospheric Boots, Blastproof Helmet, Withered Scythe, Withered Ribcage, Atom Splitter, Tesseract, Buckler of Annihilation, Ender Anchor, Annihilator template |
| Drops used elsewhere | Cloud Rod: Ars Nouveau Ring of Jumping. Bottle of Annihilation: Ars Jar of Voiding and Iron's Artifice Singularity Charge. Eye Crystal: Occultism Staff of True Sight. Enderitium Ingot: Create: Thaumaturgy Mirror Gate and beacons |
| Iron's Spells | Seven schools accept a Legendary Monsters drop as a focus |
| Void Greatsword | Its Void Gem had no source. An Ars Enchanting Apparatus now makes it |
| Broken or missing recipes | Cobbled enderstone smelted into itself. Cloud blocks, cloud bricks and the ancient dripstone pillar had no recipe or block drop |
| Enderitium | Ore drops 1 to 3 gems and accepts Fortune; crushing gives 3 or 4. Common `c:` tags added |
| Loot | Cloud Golem: always a rune and 2 to 4 rods, boots at 20% (they were certain). Eight lair chests also hold some items from the rest of the pack |
| Protection | The 3 bosses and 13 mini-bosses cannot be captured, farmed by a Drygmy or rewound |
| World, new chunks only | End lairs also use Better End biomes; Choruslings and Bombers spawn in Better End and Nature's Spirit biomes; Warped Fungussus nests are rarer (spacing 7/5 to 20/12) and also use Better Nether's old warped woods |
| Climate | Insulation for 11 armor pieces |
| Balance | Soul Great Sword damage x0.85 in `legendary_monsters-common.toml`: it never breaks and an Overworld boss always drops it. Everything else sits within Cataclysm's range |
| Hidden from EMI/JEI | Guide book, the unfinished Sharp Battle Axe, and creative-only lair blocks and traps |
| Texture | Chorus Mask recoloured in the Convergence Fixes pack; the rest of the mod was already in the Ashen bundle |
| Quests (`legends` chapter) | New: Somber Key, Eye Crystal, Void Greatsword. Texts updated for the Cloud Golem, its boots and enderitium. Rewards were not designed here; the three use the engine's defaults |

## Tested
- On the current base: `gen/run.py` (3,272 recipes), `validate.py`, `quest_flow.py`, `dupe_check.py`, `gen_quests.py` and `package.py`.
- On the older base: `gen/run.py`, `validate.py`, `quest_flow.py`, `dupe_check.py`, `gen_quests.py` and `pack_audit.py` (names, clashes, loops, looks). No new dead ends; three old ones are gone.
- On the older base, a dedicated server without a window, with the full pack minus client-only mods, in a new world:
  - Starts and loads 16,589 recipes, with no error naming Legendary Monsters or Convergence files.
  - `/locate` finds the seven structures tried. The nearest of each End lair was in a modded End biome, and the nearest fungus nest in old warped woods.
  - The loot tables of all 16 bosses and mini-bosses, the eight chests and the four changed blocks gave the expected items. 40 extra Cloud Golem rolls included boots only in some of them.
  - Protection tags, focus tags and the lower sword damage are active.

## Not tested
- Nothing was looked at in a game window: quest pages, the Chorus Mask texture, the recipe viewer, the feel of the fights.
- Machines were not run by hand (Mechanical Crafters, Enchanting Apparatus, crushing).
- The Somber Key and Teleport Machine steps come from the mod's code and structure files, not from playing.
- Natural spawning of Choruslings and Bombers, and the armor insulation values.

## Notes
- Thaumaturge also has an item named "Void Sword". This mod's is now called "Void Greatsword".
- The Annihilator Chestplate gives about 4 seconds of invulnerability every 20 seconds below half health. That is fixed in the mod's code, so it stays.
- When merging, regenerate `build-data`, the quests and the convergence jar instead of merging those files by hand.

## Addons (none installed)
| Addon | NeoForge 1.21.1 | Advice |
|---|---|---|
| [Legendary & Nouveau](https://www.curseforge.com/minecraft/mc-mods/legendary-nouveau) | Yes, per its page | Maybe: 30 Ars Nouveau glyphs from boss abilities fit the pack, but it also needs Ars Conflux, and the exact file versions were not checked |
| [Enhanced Boss Bars X Legendary Monsters](https://modrinth.com/resourcepack/enhanced-boss-bars-x-legendary-monsters) | Resource pack | Skip: needs the Enhanced Boss Bars pack, and its look is not Ashen |
| [Legendary No More](https://modrinth.com/mod/legendary-no-more) | 1.0.1 | Skip: made for 2.2.2, not 2.2.4, and turns most boss protections off by default |
| [Legendary Monsters Addons](https://modrinth.com/mod/lm-addons) | 0.2.2 | Skip: only makes the Soul Great Sword stronger, which this branch lowers |
| Legendary Monsters Fix | No, Forge 1.20.1 only | Skip |
