# Visual audit

Owner: Visual Designer. Measured on 2026-12-27 from the built packs, without starting the game. Limits and method: `ASHEN-REFERENCE.md`.
Every flagged texture is listed in `visual-audit.tsv` (mod, texture, state, problem, distance, how often seen). Make it again with `python tools/visual_audit.py audit OUT.tsv` (15 s).

## After the build (2026-12-27)
Same measurement on the rebuilt packs, which `visual-audit.tsv` now holds. Flagged textures: **1,628 before, 1,054 after**. The rest of this file describes the state before.

| Problem | Before | After | What is left |
|---|--:|--:|---|
| too many tones | 565 | 169 | plants and vines of the End and Nether, Immersive Engineering's blocks |
| copied vanilla background | 217 | 66 | 33 pieces of furniture (Ashen's drawing in another colour, by design) and 33 others that were looked at and stay (VISUALS-034) |
| never recoloured | 209 | 139 | dyes, spell icons, glow layers: on purpose |
| too colourful | 184 | 133 | gems, flowers, our fruit trees, glowing things |
| off palette | 231 | 211 | purple and turquoise that Ashen does not have; hue is kept on purpose |
| too dark | 302 | 311 | nether brick blocks now share Ashen's dark brick |
| too much contrast, too bright | 140 | 148 | glass, glow, quartz as white as Ashen's own |
| missing model or texture | 31 | 26 | no player meets them, each row is explained below |

Shader ids: blocks through which light passes 149 to 453, glowing ores 2 to 54 of 62.
Done: rows 1 to 10, 13 and 14 of the work list, and the coffin bread of row 12. Cataclysm's stairs (row 12) turned out to have no fault. Open: a second variant per ore (part of row 2), row 11.
None of it has been seen in the game.

## Result
85 namespaces with 11,056 block and item textures in use: 10,109 recoloured by the build, 630 untouched, 317 hand made or ours. 1,628 have at least one flag.
The colours are mostly right. What still gives a mod away is **the rock behind its ore, the shape of copied vanilla blocks, smooth gradients on items, and folders the build never opens**.

"Seen" is an estimate: 5 points if world generation names the block, up to 4 for its use in recipes, 2 for a place in the quest book. Blocks placed only by structure files and mobs get no points, so I ranked those by judgement.

## The ten most visible problems
1. **Modded ores stand out as squares.** 37 ore textures are painted on vanilla's stone, deepslate, netherrack or end stone. The recolour shifts that rock but keeps vanilla's pattern. Beside Ashen's rock zinc, mithril, wolfram, lead, silver, nickel, cinnabar and the rest show a lighter or bluer frame. In the End it is yellow green on beige.
2. **Undead Revamped's mobs were never touched.** Their textures lie in `textures/entities`, a folder the build does not open: 67 skins and 15 glow layers or empty files. They stand in full green, turquoise and yellow.
3. **35 kinds of leaves have no light passing through them** and do not wave: all 29 of Nature's Spirit and our 6 fruit trees. Nature's Spirit is in the shader's list, but a fault in that list drops it. Our trees were never added.
4. **End and Nether ground does not match.** 34 textures carry vanilla's end stone, netherrack or their bricks: 13 of BetterEnd and 9 of BetterNether, mostly the sides of moss and nylium, 7 of Cataclysm, 5 of the two Delight stove and cabinet sets. They are 0.05 to 0.13 away from the ground beside them.
5. **Waystones, graves and loot chests are plain vanilla style.** Waystones (32 textures) and YAGM's graves (31) came after the last build run. Lootr's chests lie outside the folders the build opens. All three have bright yellow, purple or pale stone.
6. **Two coppers.** Create's copper is pink (`915e51`), Ashen's is orange (`ae6a3d`). Tanks, pipes, roofs and casings stand next to vanilla copper all through the early game.
7. **Neon plants.** 184 textures are too colourful by Ashen's limit. BetterEnd has 63 and BetterNether 18, mostly plants. Then come our Wild Orchard (10), Thaumaturge and Naturalist (8 each).
8. **Metal and rune items have smooth gradients.** 408 item textures have more than 27 tones, for example Immersive Engineering's ingots with 47 to 60, where Ashen's have 6 or 7. The item rule never reduces tones.
9. **Wood furniture copied from vanilla.** 21 crafting tables, 21 barrel sides and 12 bookshelves of BetterEnd and BetterNether keep vanilla's drawing. Ashen's crafting table has a pale work sheet on top, so the difference is large (0.28).
10. **Food changes colour while you cook it.** Kaleidoscope's chopping board (133 textures) and stockpot (88) keep vanilla brightness, while the same food as an item is muted.

Smaller ones:
- Ice of Oreganized and Ancient Beasts is vanilla blue (0.11 to 0.19 off). Farmer's Delight, Nether's and End's Delight stoves are on vanilla bricks.
- Iron's arcane anvil copies vanilla's amethyst block (0.19 off).
- Light grey menus left: BetterEnd's smelter and infusion pages, Waystones' modifier page, Backpacked's customise page. Create's own brass and blueprint menus are a style of their own; leave them.
- Particles: 1,700 modded pictures measured against Ashen's own 304, one picture of every coloured animation looked at. Greys, smoke, leaves and most magic fit. 65 animations (267 pictures) were more colourful than Ashen's: Undead Revamped's flat magenta and cyan squares, Legendary Monsters' lime, Iron's fire, Cataclysm's blasts, gem sparkles, parrot feathers. They are calmed (VISUALS-035). Size and movement were not judged, that needs the game.
- Pixel size, judged by the size of the file. (Cataclysm's obsidian stairs were named here by mistake: their 48 pixel file is a 16 pixel drawing enlarged. The ones below were not checked for that.) Aeronautics Winds' masts show 25 to 39, Ars Nouveau's scribe's table 32. The six fruits hanging on our trees show 32 to 40, on purpose, because they are tiny.
- Subterrous' built-in pack lies above Ashen in `options.txt` and replaces Ashen's redstone torch.

## Missing models and textures
Every row was traced through the mods' files on 2026-12-27; no game was started. "Hidden" means listed in `c:hidden_from_recipe_viewers`; such an item can still be taken in creative mode.

| What | Decision |
|---|---|
| Undead Revamped `coffinbreadstage_2` to `_4` | fixed in Convergence Fixes: was purple and black when the coffin bread is eaten |
| Ars Nouveau `planarium_projector` | fixed in Convergence Fixes. In the world nobody sees it: it lies under the Planarium's floor, inside the plate of the drawn jar. But the mod's creative tab lists its item, and it is not hidden, so the recipe viewer would show a purple cube. It now looks like the Planarium. It has no name and no source, so it should be hidden as well (asked for) |
| Ars Nouveau `source_gem` | no fault. The gem is only an item, and its model and picture exist. The mod left a block file behind that nothing uses. The audit skips it now |
| NTGL: 16 models, 3 textures | stay. Parts of the gun library: all 52 of its items are hidden, no recipe, loot table or trade in the pack's files gives one, and its only recipe is switched off (`94_gunsmithing.py`) |
| Aces Spell Utils `example_armor_*` (4) | stay. Examples for mod authors, hidden, no source |
| Legendary Monsters `falling_cloud` projectiles (2) | stay. The flying clouds draw themselves with `textures/entity/falling_cloud.png`, which exists. Only the items lack a picture; they are hidden, no source |
| Occultism `jei_dummy/none` | stays. Placeholder for rituals without a result: both recipe viewers leave it out, and it is hidden. It is also the icon of 158 advancements, but those are hidden and their root has no display, so the game makes no tab for them |

Not missing, although a plain search says so: the 1,110 spell icons of Ars 'n Spells, the zinc cluster and the framed saw blade. Their mods build these sprites while loading.

## All mods
Weight is the sum of "seen" over the flagged textures, and the table is sorted by it. Verdicts: "fits" under 8% flagged, "mostly fits" under 20%, "clashes in part" above.

| Mod | Used | Untouched | Recoloured | Hand made or own | Flagged | Weight | Verdict |
|---|--:|--:|--:|--:|--:|--:|---|
| betterend | 1176 | 133 | 1043 | 0 | 276 | 711 | recoloured, clashes in part |
| betternether | 912 | 86 | 826 | 0 | 266 | 673 | recoloured, clashes in part |
| immersiveengineering | 599 | 10 | 581 | 8 | 93 | 211 | recoloured, mostly fits |
| thaumaturge | 527 | 10 | 508 | 9 | 82 | 191 | recoloured, mostly fits |
| irons_spellbooks | 243 | 10 | 233 | 0 | 44 | 139 | recoloured, mostly fits |
| protection_pixel | 98 | 0 | 98 | 0 | 62 | 118 | recoloured, clashes in part |
| waystones | 32 | 32 | 0 | 0 | 32 | 90 | untouched |
| occultism | 218 | 19 | 199 | 0 | 53 | 85 | recoloured, clashes in part |
| ars_nouveau | 390 | 17 | 373 | 0 | 34 | 84 | recoloured, mostly fits |
| subterrous | 425 | 2 | 423 | 0 | 28 | 84 | recoloured, fits |
| create | 809 | 5 | 804 | 0 | 43 | 80 | recoloured, fits |
| legendarysurvivaloverhaul | 90 | 29 | 61 | 0 | 34 | 70 | recoloured, clashes in part |
| create_thaumaturgy | 328 | 10 | 318 | 0 | 51 | 65 | recoloured, mostly fits |
| oreganized | 327 | 3 | 324 | 0 | 24 | 62 | recoloured, fits |
| natures_spirit | 633 | 55 | 558 | 20 | 17 | 58 | recoloured, fits |
| kaleidoscope_nether | 146 | 8 | 138 | 0 | 14 | 45 | recoloured, mostly fits |
| farmers_spell | 127 | 2 | 125 | 0 | 18 | 44 | recoloured, mostly fits |
| undead_revamp2 | 102 | 4 | 98 | 0 | 20 | 44 | recoloured, mostly fits |
| farmersdelight | 347 | 0 | 347 | 0 | 26 | 43 | recoloured, fits |
| mynethersdelight | 186 | 12 | 174 | 0 | 30 | 38 | recoloured, mostly fits |
| naturalist | 121 | 4 | 117 | 0 | 13 | 36 | recoloured, mostly fits |
| cataclysm | 200 | 0 | 200 | 0 | 33 | 36 | recoloured, mostly fits |
| cgs | 74 | 1 | 73 | 0 | 7 | 30 | recoloured, mostly fits |
| ends_delight | 81 | 0 | 81 | 0 | 16 | 29 | recoloured, mostly fits |
| kaleidoscope_cookery | 339 | 5 | 334 | 0 | 10 | 26 | recoloured, fits |
| wan_ancient_beasts | 184 | 0 | 184 | 0 | 16 | 18 | recoloured, mostly fits |
| create_enchantment_industry | 33 | 4 | 29 | 0 | 7 | 17 | recoloured, clashes in part |
| ec_ad | 79 | 0 | 78 | 1 | 7 | 16 | recoloured, mostly fits |
| lendersdelight | 75 | 0 | 75 | 0 | 9 | 16 | recoloured, mostly fits |
| legendary_monsters | 131 | 0 | 130 | 1 | 7 | 16 | recoloured, fits |
| firebox | 7 | 0 | 0 | 7 | 4 | 14 | own art, check the flagged ones |
| ars_n_spells | 28 | 18 | 10 | 0 | 19 | 14 | recoloured, clashes in part |
| create_wizardry | 30 | 0 | 30 | 0 | 7 | 13 | recoloured, clashes in part |
| kaleidoscope_chinesefood | 117 | 0 | 117 | 0 | 9 | 13 | recoloured, fits |
| wildorchard | 73 | 0 | 0 | 73 | 12 | 13 | own art, fits |
| framedblocks | 31 | 1 | 30 | 0 | 6 | 12 | recoloured, mostly fits |
| oceansdelight | 26 | 1 | 25 | 0 | 4 | 12 | recoloured, mostly fits |
| aeronautics | 39 | 1 | 38 | 0 | 6 | 10 | recoloured, mostly fits |
| alloygear | 109 | 0 | 0 | 109 | 6 | 10 | own art, fits |
| aeronauticswinds | 81 | 4 | 77 | 0 | 9 | 9 | recoloured, mostly fits |
| cataclysm_weaponery | 6 | 0 | 6 | 0 | 3 | 9 | recoloured, clashes in part |
| create_dragons_plus | 15 | 4 | 11 | 0 | 6 | 9 | recoloured, clashes in part |
| supergear | 14 | 0 | 0 | 14 | 3 | 9 | own art, check the flagged ones |
| upfall | 337 | 16 | 321 | 0 | 5 | 9 | recoloured, fits |
| ftbquests | 15 | 15 | 0 | 0 | 15 | 8 | untouched |
| createaddition | 74 | 2 | 72 | 0 | 5 | 7 | recoloured, fits |
| livingwind | 13 | 2 | 11 | 0 | 5 | 7 | recoloured, clashes in part |
| advancednetherite | 44 | 0 | 44 | 0 | 4 | 6 | recoloured, mostly fits |
| simulated | 138 | 0 | 138 | 0 | 8 | 6 | recoloured, fits |
| flavorbuffs | 70 | 0 | 0 | 70 | 2 | 6 | own art, fits |
| legendaryshrines | 2 | 2 | 0 | 0 | 2 | 4 | untouched |
| yagm | 31 | 31 | 0 | 0 | 31 | 4 | untouched |
| trading_floor | 1 | 1 | 0 | 0 | 1 | 4 | untouched |
| bioscanner | 1 | 1 | 0 | 0 | 1 | 2 | untouched |
| comforts | 1 | 1 | 0 | 0 | 1 | 2 | untouched |
| irons_artifice | 39 | 0 | 39 | 0 | 1 | 2 | recoloured, fits |
| arsdelight | 113 | 0 | 113 | 0 | 3 | 1 | recoloured, fits |
| ntgl | 13 | 0 | 13 | 0 | 1 | 1 | recoloured, fits |
| aces_spell_utils | 6 | 0 | 6 | 0 | 3 | 0 | recoloured, clashes in part |
| alloyed | 78 | 0 | 78 | 0 | 0 | 0 | recoloured, fits |
| ancient_remnants | 2 | 0 | 2 | 0 | 0 | 0 | recoloured, fits |
| ars_creo | 1 | 0 | 1 | 0 | 0 | 0 | recoloured, fits |
| backpacked | 2 | 0 | 2 | 0 | 0 | 0 | recoloured, fits |
| bclib | 1 | 0 | 1 | 0 | 0 | 0 | recoloured, fits |
| bountifulfares | 6 | 0 | 6 | 0 | 0 | 0 | recoloured, fits |
| brassterminal | 5 | 0 | 0 | 5 | 0 | 0 | own art, fits |
| caverns_and_chasms | 5 | 0 | 5 | 0 | 0 | 0 | recoloured, fits |
| create_connected | 65 | 0 | 65 | 0 | 0 | 0 | recoloured, fits |
| create_integrated_farming | 9 | 0 | 9 | 0 | 0 | 0 | recoloured, fits |
| create_wt | 234 | 0 | 234 | 0 | 2 | 0 | recoloured, fits |
| delicate_dyes | 60 | 60 | 0 | 0 | 60 | 0 | left alone on purpose |
| deployer | 2 | 2 | 0 | 0 | 2 | 0 | untouched |
| dummmmmmy | 1 | 0 | 1 | 0 | 0 | 0 | recoloured, fits |
| ftblibrary | 1 | 0 | 1 | 0 | 0 | 0 | recoloured, fits |
| icys-better-horses | 22 | 0 | 22 | 0 | 0 | 0 | recoloured, fits |
| irons_lib | 3 | 0 | 3 | 0 | 0 | 0 | recoloured, fits |
| kaleidoscope_twilight | 1 | 0 | 1 | 0 | 0 | 0 | recoloured, fits |
| lootr | 4 | 4 | 0 | 0 | 4 | 0 | untouched |
| modonomicon | 5 | 1 | 4 | 0 | 4 | 0 | recoloured, clashes in part |
| moonlight | 2 | 2 | 0 | 0 | 2 | 0 | untouched |
| nomansland | 14 | 0 | 14 | 0 | 0 | 0 | recoloured, fits |
| offroad | 11 | 0 | 11 | 0 | 0 | 0 | recoloured, fits |
| sereneseasons | 6 | 0 | 6 | 0 | 0 | 0 | recoloured, fits |
| sliceanddice | 7 | 0 | 7 | 0 | 0 | 0 | recoloured, fits |
| windchimes | 3 | 0 | 3 | 0 | 0 | 0 | recoloured, fits |

Without textures of their own in this table: `terrain_slabs` (uses Ashen's), `the_ravenous` (a mob).

## Work list for the build phase
Sizes: S is under 20 textures or one rule, M up to 100, L more.

| # | Group | Method | Size | Order |
|---|---|---|---|---|
| 1 | Shader ids: comment fault, Wild Orchard leaves, then saplings, plants, moss, sails, ice, crystals, jelly | `patch_shader_ids.py`: clean the lists, add a table of groups | M (about 311 ids, one script) | first |
| 2 | Ores and everything on copied rock, brick or planks | **new background rule** in the build: where the mod's pixel equals vanilla's at the same place, take Ashen's pixel; second variant on `stone1`, `deepslate1`. Hosts: see "Ores in other stones" | 217 textures, one rule | first |
| 3 | Folders the build does not open: `entities`, `chopping_board`, `stockpot`, `weapons`, `backpack`, Lootr's chests | add the folders to `extend_ashen.py`, entity or food rule, skip glow layers | M to L, one rule | first |
| 4 | Waystones, YAGM, Legendary Shrines, Bioscanner | run the build again with today's mods | S | with 3 |
| 5 | Warm greys and end stone tone | recolour rule: pull near-grey pixels to Ashen's stone shades, yellow green end stone to beige | one rule, checked on contact sheets | after 2 |
| 6 | Items with gradients | cut items to 12 tones, metals to the material's shades as `ie_style.py` does | 408 textures, one rule | after 5 |
| 7 | Create's copper | move its ramp to Ashen's copper (reference, section 3), also in `ie_style.py`; oxidised stages checked separately | M | **decided 2026-12-27: Ashen's orange**; after 5 |
| 8 | Neon plants of the End and Nether | lower colour to the 97.5% limit, keep the hue | about 80 textures, one rule | decided (`LEAD-013`); after 5 |
| 9 | Crafting tables, barrels, bookshelves of modded woods | background rule plus the wood's five shades on Ashen's drawing, made on the player's PC | 54 textures, one rule | after 2 |
| 10 | BetterEnd's 14 gloss maps | skip `_s` and `_n` in both scripts | S | first |
| 11 | Variants and soft edges for the most common modded stones | more blockstate variants, own Continuity files that name modded stones | L, costs memory | last, test speed first |
| 12 | Cataclysm obsidian stairs, Undead Revamped coffin bread | model or blockstate fix in `Convergence Fixes` | S | any time |
| 13 | Grey menus | widen the grey rule for four menus | S | any time |
| 14 | Glow on all modded ores | id 502 in `patch_shader_ids.py`, for the 58 ore blocks without it | 58 ids, same script as 1 | decided (`LEAD-013`); with 1 |

### Ores in other stones
The hosts come from `DIMENSIONS.md` section 6. I compared the pixels an ore shares with its stone, as the packs serve them now.

| Stone | Ores | Distance of the shared rock now | Work |
|---|---|---|---|
| chert | 8 of Nature's Spirit | 0.002 to 0.015 | none |
| pearlstone, rustslate | 8 of The Upfall | 0.006 to 0.019 | none |
| duskslate | nimbusite, gilded | 0.006 to 0.019 | none |
| duskslate | levitite | shares only 2% of its pixels | look at it on a sheet |
| dense cloud | pearled cloud | shares no pixels | look at it on a sheet |
| stone | `undead_revamp2:block/bostroxstone` | 0.047 | rule 2 |
| end stone, netherrack | `betterend:block/ender_ore`, `occultism:block/iesnium_ore` | share no pixels with the stone | rule 2 cannot help: look at them on a sheet, then a colour rule |
| soul soil | `betternether:nether_ruby_ore` | its texture is netherrack | leave: one block, one texture |

Ores that never generate (`cgs:lead_ore`, lead and silver of Oreganized, silver of Occultism) get rule 2 anyway, because it costs nothing, but no work by hand.

Rules 2, 6, 8 and 9 use other authors' pixels, so their results stay in the player's bundle and the repository gets only the script and the patch.

### Already fits, leave alone
- All of Ashen, its compat packs, and the 8 Immersive Engineering blocks in `Convergence Fixes`.
- Create's andesite and brass machines, Create Connected, Alloyed, Simulated, Offroad, Slice and Dice.
- The Upfall (5 flags in 337), `create_wt` (2 in 234), Kaleidoscope Cookery's blocks, Ars Delight, Wild Orchard, Flavor Buffs, Alloy Gear, Brass Terminal.
- Delicate Dyes, chalk glyphs, spell icons, glow layers and tinted masks: their exact colours carry meaning.
- Thaumaturge's obsidian, crystals and altar in `Convergence Fixes`.
- Too dark is usually no fault: void metal, shadow grass and eldritch stone are meant to be dark.

## Guide for the other agents: a new item, block, mob or quest icon
**It is accepted if** `python tools/visual_audit.py check FILE.png` says `ok` (it knows a block or item by its folder) and it looks at home on a sheet beside its nearest Ashen neighbour. A flag needs a reason, for example a glowing gem.

1. **Ask first whether it must be new.** `DESIGN.md` allows few new items. Put the wish in your report with id, name, purpose, material and where it is found.
2. **Name the nearest Ashen thing** and keep its silhouette and shades: ingot to ingot, ore to ore, machine to Create casing.
3. **Draw it with own pixels**, 16x16, with shades from section 3 of the reference.
   - Item: 5 to 14 tones, darkest shade of its own material as the outline, light from the top left, no black frame, no half transparent pixels.
   - Block: 4 to 8 tones, tiles without a seam, no light from one side unless it is metal or a machine.
   - Ore: Ashen's rock of the place where it is found, never vanilla's. Rock pixels of Ashen are not stored in the repository: store only the ore's pixels and let the build paint them on (`paint` in `tools/packs/packs.json`, example amber ore).
   - Machine: casing shades of Create, one accent colour that says what it does, working state as a second texture.
   - Mob: one skin pixel per model pixel, lightness about 0.9 of what you would choose for vanilla, colour below 0.45, glowing parts in a separate glow layer.
   - Quest icon: use the item itself. Pictures are drawn by `quest_art.py` from the packs, so redraw them after an art change.
4. **Put it in the right place.** Our mods: `convergence-src/<mod>/res/assets/...`, drawn by a script beside the other art tools. A new namespace of ours goes into `EXCLUDE` in `extend_ashen.py`, or it is graded a second time and turns grey. Changes to other mods go through the Visual Designer's build, never as a file in git.
5. **Run the check** and make a sheet outside the repository.
6. **Tell the Visual Designer** if light should pass through the block (plant, ice, crystal, cloth, jelly) or if it glows, so it gets its shader id.
7. **Last, the game test** in day, night and cave light with Eclipse on. Nothing in this audit has been seen in the game yet.
