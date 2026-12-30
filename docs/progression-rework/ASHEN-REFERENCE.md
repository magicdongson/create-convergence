# Ashen reference

Owner: Visual Designer. Measured on 2026-12-27 from the built `Ashen Bundle` and the vanilla 1.21.1 jar with `convergence-src/tools/visual_audit.py reference`.
"Lightness" and "colour" run from 0 to 1. Colour is the largest channel minus the smallest. "Distance" is Oklab distance: 0.02 is just visible, 0.05 plain, 0.10 another colour.

## 1. The rules in short
1. 16 pixels per block, always. Items are 16x16.
2. Few tones: a stone has 4 or 5, a plank 5, a metal block 5 to 7, an ingot 6 or 7.
3. Darker, flatter and greyer than vanilla. Greys are warm (red about 4 of 255 above blue), never neutral or blue.
4. Colours come from one master palette that every texture shares. Pick from it, do not mix new ones.
5. Items have an outline in the darkest shade of their own material. It is not black.
6. No half transparent pixels in items and solid blocks, no smooth gradients, no dithering.
7. The same material has the same shades as block, item and machine part.

## 2. Limits
Between the outer columns lie 95% of Ashen's own textures (1001 blocks, 602 items).

| | Block low | median | high | Item low | median | high |
|---|--:|--:|--:|--:|--:|--:|
| tones | 3 | 6 | 19 | 1 | 10 | 18 |
| lightness | 0.15 | 0.36 | 0.81 | 0.16 | 0.36 | 0.69 |
| contrast (95th minus 5th percentile) | 0.06 | 0.24 | 0.75 | 0 | 0.48 | 0.89 |
| colour | 0 | 0.14 | 0.45 | 0.02 | 0.15 | 0.40 |

Vanilla's medians: block lightness 0.43, colour 0.24, 8 tones; item lightness 0.38, colour 0.23, 10 tones.

**Distance from the master palette** (548 colours that 10 or more textures use): Ashen's blocks 0.005 in the middle and 0.023 at the 90th percentile, its items 0.004 and 0.017. Mods as shipped 0.019 and 0.041, mods as served now 0.015 and 0.034. The recolour brings mods closer, but only about a quarter of the way.

## 3. Shades per material (dark to light)
| Material | Shades |
|---|---|
| stone | 595756 615f5e 696765 706e6c |
| deepslate | 363131 403a39 474442 4f4d4a 595857 |
| cobblestone | 363232 403b3a 4d4948 575453 666462 73716e 807f7d |
| netherrack | 330f16 401616 4d201e 572c27 |
| end stone | 9c9181 b5ad9c ccc6b8 d9d7ce |
| andesite / tuff | 615f5e 696765 706e6c 787878 / 3f4241 4a4d49 595957 666565 |
| granite / diorite | 613c32 69453b 735045 805d4f 8c6a5b / a6a3a2 b3b2b1 bfbfbd d1d1cb |
| blackstone / basalt | 131219 1b1823 27242b 332f36 413b41 / 2e2f33 35363a 424347 4e5054 |
| obsidian (blue, not purple) | 0a0a15 0d0e1c 121529 171d38 |
| dirt | 47342b 4d3b31 524237 594b40 |
| oak / spruce planks | 4f382c 614a3a 6e5845 7d6955 85735e / 2e1f19 3b2b23 4a392d 524236 5c4c3e |
| birch / dark oak planks | 826d55 8c785e 978465 a39271 ad9d79 / 1f130f 261b14 30221a 382821 402f26 |
| crimson / warped planks | 300f18 3b151d 421b24 4c2128 52292e / 172930 1b3237 203b3f 264447 2b4d4f |
| iron | 303738 4b4f4f 646464 858281 999491 b5b1ac |
| gold | 783d13 8f5724 b88440 cfa85b e6d687 f5f2d0 |
| copper | 682a19 793621 8e4929 a25c36 ae6a3d bc7f4c ca965b |
| netherite | 0d0d14 1f1d29 2d2836 3c3340 4d414c 665d62 |
| diamond | 263b4d 456673 6897a1 93bcbf b8d9d5 e4f0ec |
| emerald | 0e3321 145725 1f731f 3f8a30 6ca64c 8cb362 d8e6be |
| lapis | 041e5e 0e398d 0f4999 2477b3 268abd a1d8e5 |
| redstone | 47020e 59040a 730a0a 851911 a32e1c b84725 |
| amethyst | 1d2759 2e2e80 4d3d99 7252b3 ad82d9 cea3e3 eacef0 |
| quartz item / coal item | 6e5a5f 877273 b39592 d4c1ba e3dbd5 f7f5f2 / 030301 100e09 181511 201a18 2b2423 363030 |
| wooden handle | 261f1c 332722 45352a 486028 (one green leaf shade) 664e38 805f41 |

All vanilla planks share one drawing with five tones; only the shades change. A new wood should be built the same way.

**Create's materials as served.** They are good and are the pack's machine look:
| Material | Shades |
|---|---|
| andesite casing, metal | 353b39 494c4a 505351 60635f 707570 828784 9aa49d a8b3ab |
| andesite casing, wood | 553a1f 5a4424 614b2e 70522e 7a5a34 886539 |
| andesite alloy | 2e3534 373e3e 474d4b 575d5a 636d67 758279 92968d ababa1 c2c2bb |
| brass ingot | 51322b 624435 7c5543 926d4f ab8c5d cbae70 d2c590 |
| zinc ingot | 28383b 364b48 4e6059 6b7168 808579 91a28e a3c1a8 bad3be |
| electrum ingot | 6a483c 936846 b48f5b be9f5e ccb871 d1cd7d d5d4c2 |
| mithril ingot | 374a53 4a5f6e 637279 749193 8bacb3 a8caca bfd4d4 |
| steel (`ie_style.py`) | 17171a 212024 29282c 313033 3b3a3d 444343 4d4d4d 575555 625f5f 6f6d6d 7d7b79 8b8885 9a9691 aaa59f bdb8b1 d4cfc7 |
| treated wood (`ie_style.py`) | 17100d 221711 2e1e17 3b271d 482f23 54382a 614232 6e4d3a 7d5a44 8d6950 a07d61 b69679 |
| aluminium (`ie_style.py`) | 1d2223 2b3233 3c4446 4a5557 596567 6a7776 7b8786 8b9795 9ba7a4 abb5b1 bac3be cbd2cc dbe1da |

## 4. Light, edges, outline
- **Terrain blocks** have no direction of light. The correlation of lightness with left/right and up/down is close to zero in the median (-0.02 and -0.05), like vanilla. Do not shade a stone from a corner.
- **Metal blocks, casings and machines** may have a rim: lighter at the top and left, darker at the bottom and right.
- **Items**: edge pixels have 63% of the lightness of the inside (0.26 against 0.41). Top left edges are lighter (0.28) than bottom right ones (0.24).
- **Alpha** is on or off. Glass and liquids are the exceptions.

## 5. Variants, blending, animation
- Ashen picks among several textures by position: stone 4, deepslate 3, netherrack 5, end stone 4, cobblestone 4, andesite and diorite 2, granite and blackstone 3, tuff 4, planks 3. A stone with a single texture looks like tiles beside them.
- Neighbouring terrain blends through connected textures (`optifine/ctm/overlays`, drawn by Continuity). Those files name vanilla blocks only, so modded stones and ores get hard edges.
- Animation is slow and interpolated: glowstone 8 frames of 20 ticks, magma 7 of 30, lava 32 of 10, a lit furnace 7 of 3. Fire and torches are quick (1 to 3 ticks) and not interpolated.

## 6. Which stone belongs behind which ore or machine
Ashen draws an ore's rock from the pixels of `stone.png` (second variant from `stone1.png`). In nearly all of its own ores 25 to 74% of the pixels equal the host, and most others are the ore or its shadow.

| Found in | Background |
|---|---|
| stone | `minecraft:block/stone`; second variant on `stone1` |
| deepslate | `deepslate`; second variant on `deepslate1` |
| Nether | `netherrack`; second variant on `netherrack1` |
| End | `end_stone`; Ashen has no ore of its own here |
| a mod's own stone | that mod's stone **as served**, not Ashen's grey |
| machine or furnace in stone, brick or plank | Ashen's texture of the same block, pixel for pixel where the mod copied vanilla |
| Create style machine | andesite, brass or copper casing shades from section 3 |

The plain recolour cannot do this by itself, because it only shifts colours. `tools/ashen_rules.py` does it since 2026-12-27. Mean colour (red, green, blue):

| Host | Recolour gives | Ashen has |
|---|---|---|
| stone | 109 109 109 | 101 99 97 |
| deepslate | 74 74 76 | 73 70 68 |
| netherrack | 85 44 44 | 74 31 30 |
| end stone | 181 184 139 (yellow green) | 188 180 166 (beige) |
| stone bricks | 107 107 107 | 97 95 93 |
| copper block | 157 97 78 (pink) | 168 102 60 (orange) |

## 7. What the build does to a mod's texture
Order of loading: vanilla, mods, `Ashen Bundle`, then `Convergence Fixes`. The last one wins.

| Kind | Rule | Tones |
|---|---|---|
| `textures/block` | average lightness m becomes 0.77 m + 0.05, differences from the average x 0.90, colour x 0.70, red against blue another 15% less | cut to 8 per texture, more for animations |
| `textures/item`, `chopping_board`, `stockpot` | lightness 0.80 L + 0.04, colour x 0.62 (food keeps more) | 12, metals 8 |
| `textures/entity`, `models/armor`, and the folders in `OTHER` (`entities`, `weapons`, `backpack`, ...) | lightness 0.89 L + 0.03, colour x 0.89 | not reduced |
| Immersive Engineering | each pixel moves to the nearest shade of steel, treated wood, copper, brass, aluminium or cloth; metal items are drawn (`ie_metals.py`) | the ramp's |
| `textures/gui` | only menus drawn in vanilla's grey | unchanged |
| any other folder | **nothing happens** (overlays, dyed backpacks, ...). `particle`: only too strong colours come down, to 0.56 | |

After that, `convergence-src/tools/ashen_rules.py`:
- Rock copied from vanilla becomes Ashen's rock, pixel for pixel. Vanilla's shades elsewhere in the picture become Ashen's shades.
- Vanilla's and Create's copper becomes Ashen's orange; weathered stages follow Ashen's.
- Neutral greys take Ashen's warm tint. The machine mods keep their greys.
- BetterEnd and BetterNether: colour no stronger than Ashen's limit. Their barrels, shelves and crafting tables are Ashen's drawing in their own wood's colours.

Left alone on purpose: tinted masks, leaves, grass, vines, glow layers, dyes and the namespaces in `EXCLUDE` (our own mods).
Block textures wider than 64 pixels take a plainer rule without the tone cut.

**To predict a result:** shapes stay, a grey stays neutral, a strong colour keeps about two thirds of its strength, and an item loses its smooth gradients.

**Furniture** (Handcrafted) has rules of its own in `convergence-src/tools/furniture.py`: every part names the vanilla block it is made of, and its shades become the ones Ashen gave that block, in order of lightness. A chair is therefore exactly as warm as the planks beside it, a cushion as the wool, a handle as an anvil. The fire in the oven stays as it is, and paintings only lose a little color. Closest pairs in Oklab: spruce and acacia 0.024 (Ashen's own planks: 0.025).

## 8. Subsurface scattering
### Where it comes from
- **Ashen has no material maps.** The bundle has no `_n` file. Its only 14 `_s` files belong to BetterEnd and are there by mistake (see below).
- **Eclipse decides by block id.** `shaders/block.properties` gives blocks a number, and `all_solid.fsh` (`voxy_solid.glsl` for far terrain) turns the number into an amount. `tools/patch_shader_ids.py` adds our ids when it builds `Eclipse Convergence.zip`.
- The setting `SSS_TYPE_SETTING` is 4, automatic. No pack declares LabPBR, so the shader uses type 1: **only ids count, and the blue channel of `_s` maps is ignored**.
- `MISC_BLOCK_SSS` and `MOB_SSS` are on in the pack's shader options.

| Amount | Ids | Blocks |
|---|---|---|
| 1.0 | 56 | leaves; they also wave |
| 1.0 | 79 | packed ice, blue ice |
| 1.0 | 80, 87 | petals, attached stems, cobweb, sugar cane, mushrooms, fungi |
| 0.5 | 12 to 14, 54, 55, 11, 15, 21, 282 | grass, crops, ferns, bamboo, saplings, vines; 54 to 56 wave |
| 0.5 | 81, 82, 89 | corals, wool, snow, moss block, melon, hay, honeycomb, amethyst, sails, cactus |
| 0.5 | 84, 85 | sand, grass block (`MISC_BLOCK_SSS`) |
| 0.4 | 83 | banners |
| 0.75 / 0.4 | entity 1801 / 1802 | ghast, sniffer, butterflies / most animals, villagers, players |

**Never:** stone, ore, metal, brick, planks, logs, machines. A block has one id. If it already has one for light (lanterns, glowing plants), leave it there.

### What is missing
Of 6,950 block files in the mods, 149 have an id that scatters light. By name, about 311 more should. The full list: `python tools/visual_audit.py sss`. It goes by names, so look at each group before adding it.

| Group | Id to use | Missing | Mostly |
|---|---|--:|---|
| leaves | 56 | 35 | Nature's Spirit 29, Wild Orchard 6 |
| saplings | 15 | 54 | Nature's Spirit 21, BetterEnd 9, BetterNether 9, Wild Orchard 6 |
| plants | 54 if they stand on the ground, 81 if they hang or are stiff | 118 | BetterNether 36, BetterEnd 31, The Upfall 14, Nature's Spirit 10 |
| moss, sails, caps, straw | 82 | 44 | BetterEnd 19, Simulated's sails 16 (Create's own sails have it) |
| ice | 79 | 7 | BetterEnd 3, Oreganized 3, Ancient Beasts 1 |
| crystals | 82 | 34 | The Upfall 8, Create: Thaumaturgy 6, BetterEnd 5, Subterrous 5 |
| jelly, wax, cake, flesh | 82 | 19 | Ars Delight 8 |

### Three faults found
All three are fixed since 2026-12-27. The numbers above are from before.
1. **Nature's Spirit leaves lose their id.** `block.properties` lists them under 56, but a comment line stands in the middle of that list. Iris turns the comment into an empty line, which ends the list there. The rest becomes a setting named `conquest`. Checked by running Iris 1.8.14's own `PropertiesPreprocessor` on the file: `natures_spirit:aspen_leaves` is in no `block.N`, `upfall:ironbark_leaves` is in `block.56`. `patch_shader_ids.py` skips these leaves because it finds their names in the text. The same happens in `block.84`, which only hits another mod. Fix: remove comment lines inside a continued list before patching.
2. **14 of BetterEnd's `_s` maps were graded like pictures** (`*_brick_s`, `*_shelf_s`, `*_wall_top_s`), so their gloss values are wrong. Fix: both build scripts must skip `_s` and `_n` also when the base texture has a slightly different name.
3. **Only vanilla's ores and Create's zinc glow.** The pack turns on glowing ores (id 502), but 58 of 60 modded ore blocks have no such id.
