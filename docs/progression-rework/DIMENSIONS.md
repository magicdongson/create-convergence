# Dimensions, worldgen and structures

By the World Designer, 2026-12-27. Sections 1 to 4 describe the pack as it is in the third merged build (`a027099`). Sections 5 to 8 are the audit made before the rework, with a note on what became of each point. Sections 9 and 10 tell what was built. Only the ground under the arenas was tested in the game (section 9).

**How to read this**
- Facts come from the jars in `mods/`, from `minecraft/config/` and from the generator's output. The last column or the line above a table names the file or class.
- "Biomes" counts only biomes that are installed. Four Nature's Spirit biome files could not be read (`blooming_sugi_forest`, `chaparral`, `drylands`, `sugi_forest`), so Overworld counts can be a few too low.
- `a/b` after a structure is spacing and separation in chunks.
- In sections 5 to 8, "now" means the pack before the rework, and "approved" means the rulings of `DESIGN.md` section 10. Those rulings are built today.
- *planned* means that it does not exist yet. All nine elites are switched on.
- W1 to W15 are my own proposals (section 7). The rulings are in `DESIGN.md` section 11, the reasons in `decisions/world.md`.

## 1. Result in short

1. **The pack has five real places to go:** Overworld, Nether, End, Outer Lands, Upfall. Three more dimensions exist only as rooms or helpers.
2. **Nether before End holds.** The audit found three ways around it: a chest, a Pech trade and a ritual mob (5.1). All three are closed.
3. **End before Upfall holds.** The Upfall comes before the gauntlet, because the Creative Blaze Cake asks for a kairite gear.
4. **Outer Lands in Age IV hold, with one exception kept on purpose.** The eye asks for mithril and no Pech sells it. An Eldritch Guardian in the Overworld still drops one in 5% of kills (LEAD-021). The Outer Lands are a choice in Age IV and a must in Age VII (LEAD-051).
5. **The two Age VI arenas that stood in one biome each stand in more now** (W5, section 9). Only new chunks have them.
6. **Modded metals never generate in chert.** Only the eight vanilla ores have a chert form (section 6).

Points 2 to 4 come from the recipe model (`static_check.py`: 45 gates, none wrong), not from play.

## 2. All dimensions

Source of the list: every `data/*/dimension` and `dimension_type` file in the jars, and every class that builds a `LevelStem`.

| Dimension | Way in | Needs | Role |
|---|---|---|---|
| `minecraft:overworld` | start | nothing | Ages 0 to II, arenas of VI |
| `minecraft:the_nether` | obsidian portal | obsidian and flint and steel; `minecraft:chests/ruined_portal` holds both | II shallow, III deep, one arena of VI |
| `minecraft:the_end` | stronghold portal | `minecraft:ender_eye` | V, first half; one arena of VI |
| `thaumaturge:outer_lands` | eldritch altar at an Overworld obelisk, `thaumaturge:eldritch_obelisk` (44 biomes, 20/7), class `BlockEldritchAltar` | four `thaumaturge:eldritch_eye` and a caster with 100 vis | IV |
| `upfall:the_upfall` | ring of `upfall:halo_frame`, lit with `upfall:skyward_key`. Only in the Overworld, at Y 200 or higher (`SkywardKeyItem`) | End metals, elytra, levitite, Nether Star | V, second half |
| `irons_spellbooks:pocket_dimension` | the Pocket Dimension spell (`PocketDimensionSpell`) or its portal frame block | the spell | private room, one per player |
| Ars Nouveau planarium, type `ars_nouveau:jar` | block `ars_nouveau:planarium`; made while playing (`PlanariumTile$DimManager`) | warp scroll, conjuration essence, diamond, mob jar | build room inside a block, no spawns |
| `create_thaumaturgy:mirror_depth` | none | none | empty helper of the Mirror Gate (`MirrorGatePortals`). Not a place |

**World options that are not dimensions:** the presets `simulated:airship_ready`, `simulated:end_sea` and Upfall's own preset replace the Overworld when a world is made. Existing worlds are not touched.

**Not a way in:** BetterEnd's Eternal Portal (`betterend:eternal_portal`, 13 End biomes) stands only in the End and leads only to the Overworld (`config/betterend/portals.json`). Its frame blocks cannot be crafted. It is a way home.

**Shortcuts between dimensions.** Waystones (27 levels, `config/waystones-common.toml`), Iron's Portal spell, the Ars stable warp scroll and the Mirror Gate all cross dimensions. Each needs somebody who was there before. A friend can therefore carry a new player to the End or the Upfall. This is fine for a group; no fix proposed.

## 3. Each dimension in detail

### 3.1 Overworld

**Role**

| Point | Overworld |
|---|---|
| Ages | 0, I and II; the arenas of VI |
| Gear needed | none; from tier 1 on armor for the night |
| Materials | all base metals, zinc, wolfram (Age II), mithril (Age IV) |
| Creatures | vanilla, Naturalist, EC_AD beasts, Undead Revamped, Pech |
| Elites (`COMBAT.md` 3.1) | Slagback, Packleader, Hexbound Cantor, Tide Reaver |
| Bosses | The Dungeon, Clogger, Possessed Paladin, Cloud Golem, Dead King, Wilden Chimera, Ancient Remnant, Maledictus, Scylla, Harbinger, Leviathan |
| Factory opportunity | everything: water, ore veins for the IE excavator, crops |
| Exploration goal | first towers and dungeons, then obelisks, then the arenas |
| Reward | the first boss trophies and the way into each other world |
| Gives to later ages | wolfram to III, mithril to IV, eyes for the Outer Lands |

**Biomes:** 129, from vanilla, Nature's Spirit, Subterrous, Thaumaturge (`thaumaturge:magical_forest`, `thaumaturge:eerie`, `thaumaturge:tainted_lands`) and Ars Nouveau (`ars_nouveau:archwood_forest`).

**Ores** (placed and configured feature files)

| Ore | Where | Use |
|---|---|---|
| Zinc, bauxite, lead, silver, nickel, uranium | whole Overworld | Create and Immersive Engineering |
| `subterrous:deepslate_wolfram_ore` | all 129 biomes | the metal of Age II (`10_wolfram.py`) |
| `irons_spellbooks:deepslate_mithril_ore` | Y -63 to -38, size 3, 7 per chunk | arcane ingots, Age IV |
| `thaumaturge:ore_amber`, `thaumaturge:ore_cinnabar`, `thaumaturge:ore_quartz` | whole Overworld | Thaumaturge |
| `ec_ad:amber_ore` | not an ore vein: it stands only in the crater structures, such as `ec_ad:crater/big_crater_1`, and in the vein `convergence:mineral/fossil_amber` | fossils |
| `undead_revamp2:bostroxore`, `undead_revamp2:bostrokestone` | lush caves | clogger armor |

**Structures that matter for the ages**

| Structure | Biomes | Loot or boss | Remark |
|---|---|---|---|
| `minecraft:ruined_portal` | many | obsidian, flint and steel | opens the Nether early. Good |
| `irons_spellbooks:pyromancer_tower` | 29, 85/50 | about four blaze rods a chest | skips the Nether (5.1) |
| `irons_spellbooks:evoker_fort`, `irons_spellbooks:mountain_tower`, `irons_spellbooks:catacombs`, `irons_spellbooks:mangrove_hut` | several | scrolls, essences, runes; Dead King in the catacombs | fine |
| `irons_spellbooks:ice_spider_den` | 8 | ice spider | fine |
| `create_thaumaturgy:colossus_foundry` | 22 | Brass Colossus; rare crates and urns | can hold a Nether Star (5.4) |
| `thaumaturge:eldritch_obelisk` | 44, 20/7 | the door to the Outer Lands | easy to find |
| `cataclysm:cursed_pyramid` and three desert sites | `minecraft:desert` and four Nature's Spirit deserts | Ancient Remnant | was too rare, more biomes now (W5) |
| `cataclysm:frosted_prison` and three snow sites | `minecraft:snowy_plains`, tundra and ice spikes (section 9) | Maledictus; `minecraft:chests/end_city_treasure` without elytra | was too rare, more biomes now (W5) |
| `cataclysm:acropolis` | only `minecraft:warm_ocean` | Scylla | rare; Tectonic oceans not checked |
| `cataclysm:ancient_factory` | 3 cave biomes | The Harbinger | fine |
| `cataclysm:sunken_city` | 4 deep oceans | The Leviathan | fine |

### 3.2 Nether

**Role**

| Point | Shallow Nether | Deep Nether |
|---|---|---|
| Age | II | III; Ignis in VI |
| Gear needed | iron armor, food | diamond or steel armor |
| Materials | blaze rods, quartz, sulfur, netherrack | ancient debris, iesnium, nether ruby, cincinnasite, pyrium |
| Creatures | piglins, ghasts, `thaumaturge:firebat`, `betternether:naga` | wither skeletons, `betternether:skull`, `ec_ad:obsidiceratops` |
| Elites | none | Hollow Marshal, Cinder Herald |
| Bosses | none | Withered Abomination, Citadel Keeper, Netherite Monstrosity, Ignis |
| Factory opportunity | lava, blaze burners | IE veins: `convergence:mineral/cincinnasite`, `immersiveengineering:mineral/ancient_debris` |
| Exploration goal | a fortress | the citadel, then `legendary_monsters:soul_fortress_remains` |
| Reward | heat for brass | netherite and the fight that ends Age III |
| Needs from earlier | a portal | Age II weapons |
| Gives to later | eyes of ender | netherite for V and VI, wither skulls for the star |

**Biomes:** 28: five vanilla, 23 from BetterNether.

**Ores**

| Ore | Biomes | Size and count | Use |
|---|---|---|---|
| `betternether:cincinnasite_ore` | 21; not in vanilla biomes or swamplands | 8 × 10 | only BetterNether's own gear. Change 38 puts it in the alternator |
| `betternether:nether_ruby_ore` | 10 rich, 21 poor | 8 × 3 / 12 in half the chunks | own gear, `cataclysm:flame_eye` |
| `occultism:iesnium_ore_natural` | 28 | 3 × 3, Y 0 to 128 | 8 recipes, with the convergent alloy |
| `cgs:sulfur_ore` | 28 | 9 × 16 | gunpowder |
| ancient debris | 28; more in `betternether:gloomwood` ceilings | vanilla | netherite |

**Structures**

| Structure | Biomes | Loot or boss | Worth the trip |
|---|---|---|---|
| Fortress | 28 | blaze rods, wither skeletons | yes, the heart of Age II |
| Bastion | 15, 27/4 | upgrade template, gold | yes |
| `irons_spellbooks:citadel` | 15, 100/80 | Citadel Keeper; only source of `irons_spellbooks:pyrium_ingot`; mithril scrap | yes, but far apart |
| `irons_spellbooks:ancient_battleground` | 15, 35/12 | runes, cinder essence | yes |
| `legendary_monsters:soul_fortress_remains` | 5, 35/26 | Withered Abomination | yes, the deed of tier 3 |
| `cataclysm:soul_black_smith` | 16, 60/50 | Netherite Monstrosity | yes, Age VI |
| `cataclysm:burning_arena` | 7, 80/50 | Ignis | yes, Age VI. Rarest arena here |
| `betternether:nether_city` | 21, 64/32 | cincinnasite, ruby, discs | yes: the towers hold netherite scrap, cinder essence and nether ruby blocks (WORLD-032) |
| `betternether:pyramid` | 20 | bastion and fortress loot | yes |
| `betternether:ghast_hive` | 20, 80/32 | only source of `betternether:black_apple`; diamonds, golden apples, ghast tears, rarely a wither skull | yes, a good chest |

Sources: `worldgen/structure*`, `loot_table/chests/*`, generator files `84_end_nether.py` and `95b_legendary_biomes.py`.

### 3.3 Outer Lands

**Role**

| Point | Outer Lands |
|---|---|
| Age | IV |
| Gear needed | a caster, armor of Age III, fall protection: flight is disrupted there |
| Materials | `thaumaturge:primordial_pearl`, `thaumaturge:curio_eldritch`. No ores |
| Creatures | `thaumaturge:eldritch_guardian`, `thaumaturge:inhabited_zombie` |
| Elite | Unblinking Guardian |
| Bosses | one per maze: Warden 4, Golem 4, Greater Crimson Portal 3, three Giant Taintacles 3, Hierophant 2 (weights of 16) |
| Factory opportunity | none, and none needed: this is the pack's dungeon |
| Exploration goal | key room, then the boss hall; nests, libraries and rare rooms on the way |
| Reward | a pearl for each player who took part, an Upgrade Orb and arcane material (WORLD-040) |
| Needs from earlier | eyes: ender eye, void seed, mithril (`thaumaturge:infusion/eldritch_eye`) |
| Gives to later | the pearl for `convergence:ritual/convergence_core` |

**Facts**
- One biome, `thaumaturge:eldritch`, and an own generator, `OuterLandsChunkGenerator`. Mazes are 11 to 29 cells wide. A beaten maze grows back after 6000 ticks with a new boss. Bosses scale with players. All in `thaumaturge-server.toml`, section `labyrinth`.
- Boss weights and rooms: `data/thaumaturge/thaumaturge/labyrinth/eldritch.json`.
- Pech do not spawn here: the tag `thaumaturge:has_spawn/pech` removes the biome.
- **The Hierophant is 2 of 16, or one maze in eight.** So every maze boss counts for tier 4 (LEAD-041), and the quest asks for a beaten maze, not for him (W10).

### 3.4 End

**Role**

| Point | End |
|---|---|
| Age | V, first half; Ender Guardian in VI |
| Gear needed | netherite or arcane armor, a way over the void |
| Materials | thallasium, ender shards, amber, enderitium, chorus, end stone, elytra |
| Creatures | enderman, `ec_ad:chorusoatl`, Chorusling, `betterend:shadow_walker`; mostly peaceful |
| Elite | Rift Stalker |
| Bosses | Ender Dragon, Shulker Mimic, Obliterator, Ender Guardian |
| Factory opportunity | `convergence:mineral/thallasium` for the excavator, levitite from end stone |
| Exploration goal | end city, then the space station |
| Reward | elytra and levitite, so real flight |
| Needs from earlier | blaze powder from the Nether |
| Gives to later | aeternium and purpur for the Upfall frame, elytra for its key |

**Biomes:** 32: five vanilla, 27 from BetterEnd.

**Ores**

| Ore | Biomes | Size × count | Use |
|---|---|---|---|
| `betterend:thallasium_ore` | 27, none of them vanilla | 8 × 24 | own gear, terminite, aeternium |
| `betterend:ender_ore` | same 27 | 4 × 12 | ender dust, eternal crystal |
| `betterend:amber_ore` | only `betterend:amber_land` | 6 × 60 | levitite blend, `cataclysm:desert_eye` |
| `betterend:dragon_bone_block` | only `betterend:dragon_graveyards` | not counted | `convergence:crushing/dragon_bone_block`: bone meal and a chance of ender dust (RECIPES-043) |
| `legendary_monsters:enderitium_ore` | 26 | 5 × 8, Y -64 to 80 | 11 recipes, with `create_thaumaturgy:infusion/mirror_gate` |

**Structures**

| Structure | Biomes | Loot or boss | Worth the trip |
|---|---|---|---|
| `minecraft:end_city` | 11, 20/11 | elytra, shulkers | yes |
| `legendary_monsters:space_station` | 19, 110/75 | Obliterator, levitite, enderitium | yes, the deed of tier 5 |
| `cataclysm:ruined_citadel` | 19, 50/25 | Ender Guardian | yes, Age VI |
| `legendary_monsters:shulker_tower` | 18, 65/35 | Shulker Mimic | yes |
| `betterend:end_village` | 2, 34/8 | elytra, all BetterEnd templates | yes |
| `betterend:crashed_ship` | 30, 24/12 | end city loot | yes |
| BetterEnd houses and ruins | 1 each | flowers, templates, discs | decoration with a chest. Fine |

**The dragon is optional.** No recipe of the Upfall gate needs it. `config/betterend/generator.json` also makes a new island shape. If the outer islands can be reached without the gateway was not checked.

### 3.5 Upfall

**Role**

| Point | Upfall |
|---|---|
| Age | V, second half |
| Gear needed | elytra or an airship |
| Materials | nimbusite, levitite, kairite, cloud pearls, lumen shards, fold shards |
| Creatures | Cragmaw, Duskwing, Skygrazer, Skyray, Mistjelly |
| Elite | Gale Tyrant |
| Boss | Fold Warden, in `upfall:tilted_reliquary` |
| Factory opportunity | levitite ore, which saves the blend; airships |
| Exploration goal | three fold shards from the reliquary's satellites, then the summons |
| Reward | `upfall:fold_heart` for `convergence:ritual/convergence_core` |
| Needs from earlier | End metals, elytra, Wither |
| Gives to later | the core of the final armor |

**Five biomes:** `upfall:mistsea`, `upfall:drifting_archipelago`, `upfall:hanging_roots`, `upfall:gilded_ridge`, `upfall:rustworks`.

**Safe to fall:** whoever drops out lands in the Overworld with slow falling (`UpfallWorldEvents.rescue`).

| Material | Where | Used by | Verdict |
|---|---|---|---|
| `upfall:raw_nimbusite` | all 5 biomes, 7 × 18, Y 90 to 200 | Upfall's own recipes, `convergence:mixing/sky_levitite`, `convergence:mixing/netherite_diamond_ingot` | linked: both lead to the convergent alloy |
| `upfall:levitite_shard`, `upfall:levitite_ingot` | `upfall:gilded_ridge`, 4 × 12 | the levitite armor and tools | good |
| `upfall:kairite_dust`, `upfall:kairite_gear` | `upfall:rustworks`, 5 × 8 | Upfall's own watch, tether and hourglass; now also the Creative Blaze Cake (LEAD-050) and a second way to the Rotation Speed Controller (RECIPES-043) | linked: Age VI needs it |
| `upfall:lumen_shard` | grottoes | `convergence:imbuement/source_gem_from_lumen_shard` | linked |
| `upfall:cloud_pearl`, `upfall:duskwing_plume` | aeries, Duskwings | 4 and 3 recipes | linked |
| `upfall:fold_anchor` | the Warden | none needed | a tool: marks a spot and returns to it within 30 seconds |

| Structure | Biomes | Best find | Worth the trip |
|---|---|---|---|
| `upfall:tilted_reliquary` | 3 | Fold Warden, fold shards | yes |
| `upfall:chronospire` | 2, 80/27 | only source of `upfall:rewinding_hourglass` | yes |
| `upfall:pearl_aerie` | 1, 96/40 | only source of `upfall:gravity_sceptre` | yes |
| `upfall:shifting_vault` | 4 | quantum stone, veil gas | yes |
| `upfall:stalled_engine` | 1 | blueprints, kairite | yes |
| `upfall:crystal_grotto` | 5 | levitite, lumen shards | yes |
| `upfall:cloud_hamlet` | 2 | rope, ziplines | small, fine |
| `upfall:pipe_bridge` | 1 | none found | scenery |

Source: `upfall:chests/*` and the classes under `net/itsthesky/upfall/worldgen`.

### 3.6 Places with no good reason to visit

| Place | Problem | Smallest fix |
|---|---|---|
| `create_thaumaturgy:mirror_depth` | nobody can go there | none; leave it out of quests and guide |
| `betterend:dragon_graveyards` | none any more: dragon bone can be crushed | none |
| `betternether:nether_city` | mostly BetterNether gear and obsidian. The surprise chest has one richer pool: 2% ancient debris, 0.1% netherite block (its flaming ruby chestplate is taken out, LEAD-034). The towers and the library hold more, see section 9 | **done:** `convergence:chests/legendary_lair` in `betternether:chests/city_surprise` (W9) |
| `betternether:ghast_hive` | was good vanilla loot, nothing of the pack | **done:** same table in `betternether:chests/ghast_hive` (W9) |
| Common Upfall islands | none any more: nimbusite leads to the convergent alloy | none |
| `upfall:pipe_bridge`, BetterNether altars and pillars | no loot found | none; scenery is allowed |

## 4. How each world changes with the tier

It fits `COMBAT.md` 3.1. Rules kept: no global health bonus, structures stay open, spawns only at block light 0, worldgen never changes with a tier.

| Tier | Overworld | Nether | Outer Lands | End | Upfall |
|---|---|---|---|---|---|
| 0 Quiet Nights | calm nights | as built | as built | as built | as built |
| 1 The Dead Wake | the heavy undead arrive; Slagback, Packleader (*off*) | same | same | same | same |
| 2 Embers | same | larger groups in fortresses and `minecraft:soul_sand_valley`; rare Citadel Keeper; Hollow Marshal, Cinder Herald (*off*) | same | same | same |
| 3 The Watched Hour | rare mage with guards at night; Hexbound Cantor (*planned*) | same | more Eldritch Guardians; Unblinking Guardian | same | same |
| 4 Thin Sky | same | same | same | Chorusling groups; Rift Stalker | more Duskwings and Cragmaws; Gale Tyrant |
| 5 The Gauntlet | Draugr in snow, Koboletons in deserts, Deeplings in deep oceans; Tide Reaver | same | same | same | same |
| 6 Convergence | rematches, pairs of elites (both *planned*) | same | same | same | same |

**What the biome data adds to that plan**
- **Tier 2:** name `betternether:soul_plain` and `betternether:bone_reef` beside the soul sand valley. BetterNether makes the vanilla biome rarer.
- **Tier 2:** the Citadel Keeper drops decrepit scrap, which leads to netherite (`farmers_spell:smelting/netherite_scrap`). As a walker he should not drop it.
- **Tier 3:** more guardians in the Outer Lands also mean more eyes: 5% each, more with looting (`thaumaturge:entities/eldritch_guardian`). Harmless there, since those players are already inside. Do not raise them in the Overworld.
- **Tier 4:** most End biomes have almost no hostile mobs. The Chorusling has weight 3 in 19 biomes. This tier is where a change will be felt most.
- **Tier 4:** Cragmaws live in four of the five Upfall biomes, Duskwings in all five.
- **Tier 5:** use `#c:is_desert` (9 biomes with `natures_spirit:drylands`) and `#c:is_snowy` (13), not only the vanilla biome.
- **Owner:** spawns belong to the `worldtiers` code of Combat, not to worldgen files. So they work in old chunks too.

## 5. Entry order and ways around it

**Method:** the recipe model of `tools/ways.py`, with the approved changes applied, then every route found was closed in turn until none was left. Tag removals had to be added by hand (section 8). The model knows recipes, loot, trades, rituals and structure blocks. Villagers, wandering traders and pickpocketing were not checked.

| Rule | Audit, before W1 to W7 | Today |
|---|---|---|
| Nether before End | **open**, three routes | holds |
| End before Upfall | **holds**: aeternium, purpur and elytra | holds |
| No Upfall without a Nether Star | **holds** | holds |
| No first Nether Star without the Wither | **open**, seven rare tables and a late ritual | the seven tables are closed; the late ritual, `occultism:battlefield/minecraft/wither`, stays |
| Outer Lands in Age IV | **open**, three routes | holds, except the guardian's 5% (O1, kept) |
| Pearl only from the Outer Lands | **open**, eight tables | the eight tables are closed; the greater Crimson Portal outside a maze stays, no natural spawn of it found |
| End goods only from the End | **open**, one Pech trade | the trade is closed; a captured dragon counts as the End (QA-014) |

**Sections 5.1 to 5.4 describe the holes as the audit found them.** W1 to W4, W6 and W7 closed them, except the ones marked as kept.

### 5.1 The End without the Nether

`PROGRESSION.md` B2 names the cinderpearl and scoria. Changes 13 and 14 close those. These three stay:

| # | Route | Id | How big |
|---|---|---|---|
| N1 | Blaze rods in a chest of the Pyromancer Tower, an Overworld structure | `irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies`: weight 8 of 28, 15 rolls | about four rods a chest. **The big one:** it undoes 13 and 14 |
| N2 | A forager Pech trades a blaze rod | `thaumaturge:thaumaturge/pech_trade/forager`, tier 2 | luck, but repeatable |
| N3 | The possessed endermite drops ender eyes | `occultism:entities/possessed_endermite`; its ritual costs dirt, stone and an egg | about 5% a kill, repeatable. Change 10 covers only the end stone |

Looked at and fine: Iron's other magic chests. The tag `irons_spellbooks:lootable_focus` takes the blaze rod out.

`occultism:ritual/possess_blaze` also gives blaze rods, and needs a djinni book and a fire charge. The model does not reach it without the Nether.

### 5.2 End goods without the End

| Route | Id |
|---|---|
| A forager Pech trades dragon breath. Breath in a fan turns cobble into end stone, and that leads to levitite and shulkers | `thaumaturge:thaumaturge/pech_trade/forager`, `create_dragons_plus:ending/end_stone_from_cobblestone` |

This undoes changes 8 to 10. With the trade closed, all of it holds.

### 5.3 The Outer Lands before Age IV

| # | Route | Id | Known |
|---|---|---|---|
| O1 | Overworld guardians drop the eye, 5% | `thaumaturge:entities/eldritch_guardian` | B7, kept |
| O2 | A stalker Pech trades the eye | `thaumaturge:thaumaturge/pech_trade/stalker`, tier 4 | **new** |
| O3 | The infusion asks for an ender eye, a void seed and gold. Nothing of Age III or IV | `thaumaturge:infusion/eldritch_eye` | **new** |

On O1: with three eyes in the altar an obelisk wakes a guardian every 200 ticks (`thaumaturge-server.toml`). So the fourth eye is a matter of time. It is a fight in the open, so I would still keep it.

O3 is the real one. Age IV was only a wish of the quests. One mithril ingot in the infusion makes it a rule (W4, built).

### 5.4 Nether Star and Primordial Pearl

Change 12 and the ruling on the pearl name only `thaumaturge:gameplay/loot_bag_rare`. The same rows stand in more tables:

| Table | Star | Pearl |
|---|---|---|
| `thaumaturge:gameplay/loot_bag_common`, `thaumaturge:gameplay/loot_bag_uncommon` | no | 1 of 2795, 4 of 2676 per roll |
| `thaumaturge:blocks/loot_crate_rare`, `thaumaturge:blocks/loot_urn_rare` | 1 of 2453 per roll | yes |
| `thaumaturge:blocks/loot_crate_common`, `thaumaturge:blocks/loot_crate_uncommon`, `thaumaturge:blocks/loot_urn_common`, `thaumaturge:blocks/loot_urn_uncommon` | no | yes |
| `thaumaturge:labyrinth/reward/warden` and `golem`, `hierophant`, `taint_swarm`, `crimson_portal` beside it | 1 of 2453 per roll | yes, and right there |
| `thaumaturge:entities/cultist_portal_greater`, `thaumaturge:entities/taintacle_giant` | no | outside a maze too. No natural spawn found: the world feature `thaumaturge:crimson_portal` places the lesser portal |
| `occultism:battlefield/minecraft/wither` | yes | no. Needs iesnium and a withered horn: late, keep |

The crates and urns also stand in Overworld structures such as `create_thaumaturgy:colossus_foundry`.

### 5.5 Smaller ones, no change proposed

| What | Why it can stay |
|---|---|
| Mithril scrap in the citadel vault (B6) | behind a hard fight |
| Netherite from a master spirit miner, `occultism:miner/master/ancient_debris` | late |
| Wither skulls from the wild hunt (R9) | ruled on already |
| Elytra | only in End chests |

## 6. Which stone does each ore replace?

Answer for the Visual Designer. Source: `configured_feature` files and the two block tags named here.

**The two common groups**
- `#minecraft:stone_ore_replaceables`: stone, granite, diorite, andesite and **`natures_spirit:travertine`**.
- `#minecraft:deepslate_ore_replaceables`: deepslate, tuff.

An ore in granite, diorite, andesite, tuff or travertine still shows its stone or deepslate texture. This is how vanilla works.

| Ore | Replaces | Own texture needed on |
|---|---|---|
| Zinc, bauxite, lead, silver, nickel, uranium, wolfram, mithril, Thaumaturge's three | the two groups | stone, deepslate |
| `natures_spirit:chert_coal_ore` and copper, iron, gold, redstone, lapis, diamond, emerald | `#natures_spirit:chert_ore_replaceables`: chert and all kaolin colours | **chert** |
| `undead_revamp2:bostroxore` | stone | stone |
| `undead_revamp2:bostrokestone` | deepslate, cobbled deepslate, **blackstone**, tuff | deepslate |
| `betternether:cincinnasite_ore`, `betternether:nether_lapis_ore`, `betternether:nether_redstone_ore`, `cgs:sulfur_ore` | netherrack | netherrack |
| `betternether:nether_ruby_ore` | netherrack; its soul form in **soul soil** (`betternether:soul_plain`) | netherrack, soul soil |
| `occultism:iesnium_ore_natural` | netherrack, **basalt, blackstone** | netherrack |
| ancient debris | netherrack; **sculk** in `betternether:gloomwood` | own look |
| `betterend:thallasium_ore`, `betterend:ender_ore`, `betterend:amber_ore`, `legendary_monsters:enderitium_ore` | end stone | end stone |
| `upfall:pearlstone_coal_ore`, `upfall:pearlstone_iron_ore`, `upfall:pearlstone_diamond_ore`, `upfall:nimbusite_ore` | **pearlstone** | pearlstone |
| `upfall:rustslate_coal_ore`, `upfall:rustslate_iron_ore`, `upfall:rustslate_diamond_ore`, `upfall:kairite_ore` | **rustslate** | rustslate |
| `upfall:levitite_ore`, `upfall:duskslate_nimbusite_ore`, `upfall:gilded_duskslate` | **duskslate** | duskslate |
| `upfall:pearled_cloud` | **dense cloud** | dense cloud |

**Chert** covers 13 Nature's Spirit biomes, among them `natures_spirit:arid_highlands`, `natures_spirit:red_peaks`, `natures_spirit:scorched_dunes` and `natures_spirit:stratified_desert`. Modded metals have no chert form, so they simply do not appear inside chert. Players there must dig below it. New chert ores would mean new blocks; I do not propose them.

**Never generated**, so no texture work is needed for the world: `cgs:lead_ore`, `oreganized:lead_ore`, `oreganized:silver_ore`, `occultism:silver_ore`, and the features `betternether:nether_ruby_large_ore`, `subterrous:ametrine_geode`, `subterrous:citrine_geode`.

Subterrous' stones (dacite, gabbro, marl, shale) only replace base stone, and no ore has a form for them.

## 7. Recommended changes, ranked

All are built except W13 to W15; section 10 has the state of each. The file column is the one I proposed, not always the one used.

Proposals only. Loot, trade and recipe rows take effect everywhere at once; chests that were already opened keep their items. Biome rows only touch new chunks. No row removes a block, an item, a biome or a dimension, so existing worlds stay safe.

"New file" means the generator writes a changed copy of that data file with `g.file`. The loot and recipe rows belong to the Recipe Engineer, so I ask for them in the report.

| # | Change | Ids | Generator file |
|---|---|---|---|
| **W1** | Pyromancer Tower: blaze rod becomes `create:cinder_flour`, same weight and count. The tower still helps with brass | `irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies` | `30_irons.py` |
| **W2** | Pech: the forager trades cinder flour instead of the blaze rod and `thaumaturge:quicksilver` instead of dragon breath; the stalker trades `minecraft:ender_pearl` instead of the eye | `thaumaturge:thaumaturge/pech_trade/forager`, `thaumaturge:thaumaturge/pech_trade/stalker` | `70_thaumaturge.py` |
| **W3** | Extend change 10: the endermite loses the ender eye as well | `occultism:entities/possessed_endermite` | `88_occultism.py` |
| **W4** | The eldritch eye takes `irons_spellbooks:mithril_ingot` in place of gold (LEAD-021; I had proposed an arcane ingot, which is no gate) | `thaumaturge:infusion/eldritch_eye` | `70_thaumaturge.py` |
| **W5** | Two Age VI arenas in more biomes. The drylands were in it and are out again (LEAD-063). Pyramid: add `natures_spirit:blooming_dunes`, `natures_spirit:lively_dunes`, `natures_spirit:scorched_dunes`, `natures_spirit:stratified_desert` (not the tag `#c:is_desert`, which also holds sandy rivers). Prison: add `natures_spirit:tundra`, `minecraft:ice_spikes` | `cataclysm:has_structure/cursed_pyramid_biomes`, `cataclysm:has_structure/frosted_prison_biomes` | **built**: `95c_cataclysm_biomes.py` |
| **W6** | Extend change 12: no star in the rare crate and urn and in the five maze rewards | section 5.4 | `70_thaumaturge.py` |
| **W7** | Extend the pearl ruling: no pearl in the common and uncommon bags, nor in the six crates and urns | section 5.4 | `70_thaumaturge.py` |
| W8 | Give loose Upfall and End materials one use each: nimbusite in the netherite diamond alloy, kairite gear in the Creative Blaze Cake and the Rotation Speed Controller, dragon bone crushed. The Fold Anchor is a tool and needs none | RECIPES-043, EQUIPMENT-012, LEAD-050 | **built** by the Recipe Engineer: `99c_later_ages.py`, `90_capstone.py` |
| W9 | Better reason for two Nether structures: add the pack's lair table to their chests | `betternether:chests/city_surprise`, `betternether:chests/ghast_hive`, `convergence:chests/legendary_lair` | **built**: `84_end_nether.py` |
| W10 | Quests: ask for "a maze of the Outer Lands beaten", not for the Hierophant alone. If he must be likelier, raise his weight from 2 to 4 | `data/thaumaturge/thaumaturge/labyrinth/eldritch.json` | quests; `70_thaumaturge.py` |
| W11 | Tier 2 also covers `betternether:soul_plain`, `betternether:bone_reef`; tier 5 uses `#c:is_desert`, `#c:is_snowy` | section 4 | `worldtiers` (Combat) |
| W12 | Tier 2: a Citadel Keeper who walks drops no decrepit scrap | section 4 | `worldtiers` (Combat) |
| W13 | Burning Arena: add the woods it lacks, as `cataclysm:soul_black_smith` has them. Only if Ignis proves too hard to find | `cataclysm:has_structure/burning_arena_biomes` | `84_end_nether.py` |
| W14 | Leave thallasium out of vanilla End biomes, and cincinnasite out of vanilla Nether ones. 27 of 32 and 21 of 28 biomes are enough | none | none |
| W15 | Leave the dragon optional. The Wither and the elytra are gate enough | none | none |

**Order:** W1 to W4 and W6, W7 go in one build with the approved changes 8 to 14, because each hole alone keeps the gate open. In the model, W1 to W3 close Nether before End, and W2 closes the End goods.

**After W1 to W4, checked in the model:** closing N1 to N3 closes the End; closing O2 leaves the infusion and the kept guardian drop for the Outer Lands. The new infusion itself was not run.

**W5:** built, but still to be seen in a new test world (section 9).

## 8. Not checked

- Anything in a running game: rarity, looks, travel time, spawn numbers.
- If the outer End islands can be reached without killing the dragon.
- How much warm ocean and snowy plain Tectonic makes, so how rare the Acropolis and the prison really are.
- Villager and wandering trader offers, pickpocketing.
- Structures that a mod builds in code outside Upfall and Thaumaturge.

**A flaw in `tools/packdata.py`.** It takes an entry out of a tag only if the entry stands there directly, not if it comes from an included tag. So it believes that `irons_spellbooks:lootable_focus` still holds the blaze rod. I corrected this by hand for my run. A second look at the other `remove` lists showed only Iron's focus tag and a few biome tags with this case; the biome counts above include the fix.

## 9. W5 and W9 as built

### How the arenas sit on the ground
Read from `data/cataclysm/worldgen/structure`, the building files and the class `Cursed_Pyramid_Structure`.

| | Cursed Pyramid | Frosted Prison |
|---|---|---|
| Built by | own class | jigsaw, `cataclysm:cataclysm_jigsaw`, up to 25 steps |
| Size | main part about 94 × 89 blocks, two obelisks in front | pieces of up to 48 blocks, at most 128 from the middle |
| Height comes from | **one point, at a corner** of the main part | one point, at the start piece |
| Under the ground | lower half starts 39 blocks below that point | not checked |
| Fits the land to itself | no | no |
| Refuses a place | if there is water at that one point | no rule for land found |
| Spacing | 80/50 | 80/50 |

So the ground at one spot decides for the whole building. On a slope one side is buried and the other stands free. This is the same in the vanilla desert and snowy plains; hilly dunes only make it show more.

The six small sites use the same two tags and come along. They do smooth the land (`beard_thin`), and they keep 8 chunks from villages and from their arena.

### To look at in a new test world
A new world is needed, because old chunks do not change. `/locate structure` finds the nearest one; `/locate biome` leads to a certain biome first.

1. `cataclysm:cursed_pyramid` in each of the four Nature's Spirit deserts, `natures_spirit:stratified_desert` first, since it also counts as badlands for some structures and may be steep:
   - is the entrance free, or buried on the uphill side?
   - do the obelisks or the front float?
   - does a river or lake cut into it?
2. The Ancient Remnant can be called there, and the arena is whole.
3. `cataclysm:frosted_prison` in `natures_spirit:tundra` and `minecraft:ice_spikes`: is the entrance free, do outer pieces hang in the air, do ice spikes stand inside?
4. Maledictus can be called there.
5. A small site beside a Nature's Spirit adobe village: do they keep their distance?
6. How far are both arenas from spawn, in three seeds? If more than about 5000 blocks, talk to the lead. The number is my guess of what is still fun.
7. `betternether:nether_city` and `betternether:ghast_hive`: open the chests and see items of the lair table.

If one biome looks bad, take it out of the list in `95c_cataclysm_biomes.py`.

### The ground under the arenas, measured
The class `Arenas` ran once, on the fourth merged build with seed 20261227: 28 checks passed, 2 failed, ten pictures. It took about ten minutes. "Off" means more than 8 blocks above or below the ground the building was set on.

| Building | Biome | Sites | Ground off, average | Median site | Sites above 25% | Columns that hang, nearest site only |
|---|---|---|---|---|---|---|
| Pyramid | `minecraft:desert` (own) | 12 | 15% | 6% | 4 | 83 of 542 (15%), up to 6 blocks |
| Pyramid | `natures_spirit:lively_dunes` | 11 | 18% | 10% | 4 | 199 of 564 (35%), up to 21 blocks |
| Pyramid | `natures_spirit:drylands` | 12 | **27%** | 20% | 5 | 0 of 564 |
| Prison | `minecraft:snowy_plains` (own) | 12 | 24% | 9% | 4 | 196 of 1540 (13%), up to 20 blocks |
| Prison | `natures_spirit:tundra` | 12 | 25% | 21% | 5 | 6 of 1540 (0%), up to 4 blocks |

- **Drylands are out** of the pyramid's biomes (LEAD-063). The lively dunes and the tundra stay.
- **How sure is this?** Not very. Sites differ a lot, from 0% to 81%, so with 12 sites each average can be wrong by 5 to 9 points. The drylands are probably worse than the desert; the lively dunes and the tundra cannot be told from the mod's own biomes.
- **Never measured:** `natures_spirit:blooming_dunes`, `natures_spirit:scorched_dunes`, `natures_spirit:stratified_desert` and `minecraft:ice_spikes`.

**The ten pictures**

| Biome | What they show |
|---|---|
| desert | sits well; a low step free on one side |
| lively dunes | one side on the hill, the opposite edge over a river canyon. The obelisks stand at the canyon's edge. Odd, but it looks like a pyramid on a cliff, not like a mistake. On foot the entrance cannot be reached, see below |
| drylands | one side deep in the slope, the obelisks half behind the hill |
| snowy plains | the worst of all ten: a flat grey wall of the prison's base hangs over a valley. It is the mod's own biome, so our change did not cause it |
| tundra | the best of all ten: flat land, the base meets the ground all around |

### Can the pyramid on the lively dunes be entered on foot?
**No, not at this site.** Read from a copy of the saved world, with a search for every place that can be reached by walking, swimming, one-block jumps and drops of up to three blocks.
- The gate is seven blocks wide, stands on the canyon side, and its floor is at y 85. Below it is nothing until the water at y 62.
- The nearest place at about that height that can be reached on foot is a ledge of the pyramid itself, 13 blocks beside the gate.
- Inside, the hall and the rooms behind it are connected and end in the open air at the gate.
- So a player needs about 13 blocks for a bridge, a 23-block climb, or flight. In Age VI they have an elytra or an airship. I would leave it.
- It is one site of eleven. The gate always faces away from the main part, so a gate over a slope can happen in the desert too; that was not checked.

### How far away they are
Same run, one seed, distance from 0 0:

| Building | Nearest site found | In |
|---|---|---|
| Frosted Prison | about 6400 blocks | tundra; 8700 in snowy plains |
| Cursed Pyramid | about 15400 blocks | desert; 34600 in lively dunes |

The biomes that were not measured may hold nearer ones. Both are above the 5000 blocks of point 6 above. The mod places one try for every 80 × 80 chunks (`cataclysm:cursed_pyramid` and `cataclysm:frosted_prison`, 80/50), and deserts are rare here. The eyes `cataclysm:desert_eye` and `cataclysm:cursed_eye` point the way.

**The rule (WORLD-042, lead):** the nearest site over all allowed biomes in three seeds. If the middle one is farther than 6000 blocks, that building gets 40/25; if not, it stays at 80/50. Pyramid and prison are judged separately. `arenas.py find` measures it and prints the answer.

**What 40/25 would touch**

| Reader of the spacing | Effect |
|---|---|
| Cataclysm's eyes, `DungeonEyeItem` | search 100 cells of the grid in each direction: 128000 blocks now, 64000 then. Enough |
| Small desert and snow sites (`desert_structures`, `abandoned_structures`) | keep their own spacing 30/20. They stay 8 chunks away from every place of the big building's grid, also where no building stands. That forbids about 4.5% of their places now and 18% then, so about one in seven of the small sites goes |
| Quest texts, `expected.py`, configs | none names the spacing or a distance |
| Worlds that exist | only new chunks get more. The eyes follow the new grid and no longer lead to a pyramid or prison that stands already |
| The buildings among themselves | at least 25 chunks between two of a kind, 400 blocks. The prison reaches at most 128 from its middle, so they do not touch |

### The test, second version
In `convergence-src/nexustest`, with `PRISM_DATA` and `PACK_MODS` set and the jars built (`tools/build.sh nexus questitems nexustest`):

| Command | Does |
|---|---|
| `python arenas.py check` | says what is missing; starts nothing |
| `python arenas.py find --slot` | only the distances, for the seeds 20261227, 20261228 and 20261229 one after the other, and the answer of the rule. Makes no land |
| `python arenas.py --slot` | the test of the ground, in a new normal world on the hidden desktop. Asks for 11 GB of free memory |
| `--seed N` | another world; for `find` several, `--seed 1,2,3` |
| `--minutes N` | time for the buildings of one biome, 5.5 if not given |

It covers the pyramid in `minecraft:desert` and `natures_spirit:lively_dunes`, and the prison in `minecraft:snowy_plains` and `natures_spirit:tundra`. New since the first run:
- **Hanging columns are counted at every site**, up to 12 for each biome, and averaged. The check fails only above 25% and above the mod's own biome, as the one for the slope does. One building over a canyon no longer decides. The limit is the same as before.
- `built` lines give the numbers and a `/tp` for every building.
- **Time:** at most 12 sites for each biome, and after 5.5 minutes no new one is started, but at least 5 are done. Reckoned from the first log, a pyramid takes about 15 seconds and a prison 25, so all 48 should fit into 20 to 30 minutes. If the land takes longer to make, the time limit ends the test near 30 minutes with fewer sites.
- **How exact:** the slope average is good to 5 to 9 points with 12 sites, as in the first run. For hanging columns only five single buildings are known, 0% to 35%; from their spread I expect about 6 points with 5 or 6 sites and 4 with 12. The test prints the real figure. It can find a biome that is clearly worse, by 15 points or so, not a difference of 5.

**The search for the nearest** goes through the grid ring by ring and gives each place to the structure's own code, the call the game makes itself. It stops when nothing further out can be nearer. It covers every allowed biome, with `natures_spirit:blooming_dunes`, `natures_spirit:scorched_dunes`, `natures_spirit:stratified_desert` and `minecraft:ice_spikes`, and prints the first site in each. It does this for 80/50 and for 40/25. Expected: 3 to 5 minutes for each seed, most of it the start. Without the game it cannot be done reliably: the biomes come from several mods that change the map while the world loads.
In seed 20261227 it must find a pyramid at 15400 blocks or nearer and a prison at 6400 or nearer, or the search is wrong.

It does not judge whether the entrance is free: look at the pictures. **Both compile and were never run.** The part that reads the output and applies the rule was tried with made-up numbers.

### What the lair table brings
`convergence:chests/legendary_lair`, 1 to 3 rolls:

| Item | Weight | Count | Age |
|---|---|---|---|
| `create:brass_ingot` | 6 | 1 to 4 | II |
| `create:electron_tube` | 3 | 1 to 2 | II |
| `ars_nouveau:source_gem` | 6 | 2 to 5 | I |
| `irons_spellbooks:arcane_essence` | 6 | 2 to 5 | I |
| `occultism:otherworld_essence` | 2 | 1 | made in spirit fire, no Nether needed |
| `immersiveengineering:ingot_steel` | 4 | 1 to 3 | II |

**It skips no age.** The Nether is the place of Age II, and each item can already be had without the Nether and without this table (recipe model). It holds no wolfram, mithril, netherite or Precision Mechanism.

### Finished gear in the chests of BetterNether and BetterEnd
All chest tables of both mods were read against the pack's recipes. The first three rows are built (LEAD-034, LEAD-042); the rest stays as it is.

| Chest | Finds | What the pack asks | Verdict |
|---|---|---|---|
| `betternether:chests/city_surprise` | flaming ruby chestplate, 2.9% | nether ruby piece + template + netherite ingot | **taken out** (LEAD-034) |
| `betternether:chests/wither_tower_bonus` | flaming ruby sword, 30%; one flaming ruby armor piece, 40% (an earlier version said "always": wrong) | the same, for each | **replaced** (WORLD-032): 2 to 4 cinder essence; 1 nether ruby block |
| `betternether:chests/library` | flaming ruby pickaxe 4.7%, `minecraft:netherite_pickaxe` 2.3% | netherite ingot (pickaxe: change 20) | **replaced** (WORLD-032): 1 to 3 cinder essence; 1 netherite scrap |
| `betternether:chests/wither_tower`, `betternether:chests/wither_tower_bonus` | nether ruby and cincinnasite gear | own gems or ingots | fine |
| same two | netherite scrap, debris, templates | the mine | fine, same dimension and age |
| BetterEnd's seven biome chests | thallasium tools | thallasium | fine |
| same seven | aeternium ingot, 0.4 a chest | terminite + netherite ingot, super heat | a material, no gear. Fine, but it shortens the way to `upfall:halo_frame` |
| `betterend:chests/end_village_bonus_loot` | aeternium ingots, about 2 a chest; elytra | the same | fine: End loot |

- The bonus chests stand in all four towers of the Nether City (`city/city_tower_01` to `city/city_tower_04`), one or two in each, with a spawner. Each library has one chest.
- No finished terminite, aeternium or crystalite gear is in any chest.
- The towers also show cincinnasite armor and a sword in the building files. If they can be taken was not checked; it is cheap gear.
- Not checked: whether a flaming ruby pickaxe can mine mithril. A netherite pickaxe can, so the library could skip that gate; both are gone now.

### Tests
- The generator ran before and after the change: 3371 recipes both times. Four files are new: two biome tags, two loot modifiers. One differs: the list of loot modifiers, by two lines. Nothing else.
- `validate.py`: all ids resolve. The seven biomes were looked up in the jars by hand.
- The second round (drylands, chestplate) changed two files: one biome more in the pyramid's tag, and `betternether:chests/city_surprise` without one entry. Nothing else, still 3371 recipes, all ids resolve.
- The change merges cleanly with `refs/heads/claude/rework-recipes-bd03b7`.
- The third round (WORLD-032) changed two files: the chest tables `library` and `wither_tower_bonus`. 3391 recipes before and after, all ids resolve. `static_check.py` (ids, gates, loops, conflicts, chances, rulings) gives 95 wrong with and without it, none new; the two open gates are the Abyssal Sacrifice and the Burning Ashes and have nothing to do with these chests.
- The arena test compiles and refuses to start without `--slot`.
- **Not tested:** the game.

## 10. Second look at the merged build (2026-12-27)

### Which changes are in
Read from the generator output, not only from the logs.

| Change | State |
|---|---|
| W1 to W4, W6, W7 | in the build (Recipe Engineer) |
| W5, W9 | in the build; W5 without the drylands after the arena test (LEAD-063) |
| W8 | built by the Recipe Engineer (RECIPES-043) |
| W10 | quest asks for a beaten maze (QUESTS log); every maze boss counts (LEAD-041) |
| W11, W12 | in `96b_world_tiers.py` |
| W13 | waits: only if Ignis is too hard to find |
| W14, W15 | nothing to build |

### Each dimension from entry to exit
Method: the recipe model with one dimension banned at a time. What can no longer be had needs that dimension.

| Dimension | Way in asks for | What the next age needs from it | Verdict |
|---|---|---|---|
| Nether, shallow (II) | obsidian, flint and steel | the blaze for `create:blaze_burner`, so heat for brass | holds |
| Nether, deep (III) | nothing more; it is the same place | cincinnasite for `createaddition:alternator`; netherite for the pickaxe that mines mithril | holds. Netherite can also come from nether bricks (ruling 16) |
| Outer Lands (IV) | eldritch eyes with mithril | nothing in Age V, on purpose (LEAD-051). The pearl is a must in VII | a choice in Age IV; the reward was too thin and is now better, see below |
| End (V) | eyes of ender, so the Nether | elytra, terminite, aeternium and purpur for the Upfall | holds |
| Upfall (V) | key with gyro, star, elytra, levitite; frame with aeternium | a kairite gear for the Creative Blaze Cake, so the Upfall comes before the gauntlet (LEAD-050); the fold heart, nimbusite and levitite in VII | holds |

### Finds that come too early
Every chest table and every building block was compared with the age its content has by recipe. A second run did not count the chests of the End and the Upfall as fair either: they give nothing of a later age, only things of their own place. The same run looked at all mob drops. Three come one age early, all known: the Brass Colossus' Precision Mechanism (LEAD-028), and debris or scrap from two Occultism spirits, the possessed blaze and the possessed hoglin.

| Place | Find | Verdict |
|---|---|---|
| `irons_spellbooks:chests/battleground/burial_loot` | finished netherite sword, 4.8% | **now one scrap** (WORLD-035) |
| Engineer's Workshop, vault form | two Crushing Wheels in the wall, free to take | **now millstones** (WORLD-036) |
| Colossus Foundry | two Crushing Wheels, a mixer, a press, eight saws | stays: the Colossus' home |
| all forms of the workshop | a press; saws in one form | stays: Age I machines, a good first find |
| `minecraft:chests/bastion_treasure` | netherite ingot, 0.45 a chest | stays, vanilla. One or two chests make an early netherite pickaxe, and that mines mithril. The Enchanting Apparatus still needs the Precision Mechanism and electrum |
| `irons_spellbooks:chests/citadel/citadel_vault` | mithril scrap 0.54, netherite | stays (B6) |
| Iron's part of the ominous trial vault | upgrade orb 13%, two rings 4% each | stays: gear behind a hard fight, no gate |
| `create_thaumaturgy:chests/silent_engine`, the lair table | brass ingots | stays: a handful, and brass stays findable by ruling |

### Tests
- Generator before and after: 3416 recipes both times. Three new files: one chest table, one processor list, one block tag. Nothing else differs.
- `validate.py`: all ids resolve. `static_check.py` without the quest check: all 44 gates pass; 5 old recipe conflicts, none new.
- **Not tested:** the game. The processor list is read when a world is opened, so a mistake there would show at once.

### Is a maze worth the trip in Age IV?
Nothing forces a player in (LEAD-051), so the reward has to. **Before: no. Now: yes on paper.**

| Point | Finding |
|---|---|
| Cost of the door | up to four eldritch eyes, each with one mithril ingot and one void seed. A beaten maze grows back after 6000 ticks behind the same portal, so the price is paid once |
| Tier 4 deed | any maze boss opens it; so do the Dead King and the Wilden Chimera. It gives the player nothing by itself: it adds Chorusling groups, Cragmaw packs and Duskwings to the End and the Upfall. A reason for the story, not for the trip |
| The pearl | sure, one for each player who took part. In Age IV only extras use it: Greater Focus (also asks for a Nether Star), Primal Crusher, Voidseer Charm, two Create: Thaumaturgy machines |
| Boss reliquary before | one or two rare bags and 4 to 6 draws, each about 82% gold nuggets; four draws of the rare treasure table, 73% empty: about one item of thaumium level |
| Key room | an uncommon bag, 2 to 4 draws of mostly nuggets, two uncommon treasure draws, 60% empty. Unchanged: it is on the way |
| **Boss reliquary now** | the same, plus one `irons_spellbooks:upgrade_orb` and two draws of the table below (WORLD-040) |

| Draw | Chance | Amount |
|---|---|---|
| `irons_spellbooks:arcane_ingot` | 4 of 12 | 2 to 4 |
| `irons_spellbooks:ancient_knowledge_fragment` | 3 of 12 | 1 to 2 |
| `irons_spellbooks:mithril_scrap` | 3 of 12 | 2 to 4 |
| `thaumaturge:void_seed` | 2 of 12 | 1 to 2 |

An orb costs four arcane ingots, four cinder essence and mithril in the mechanical crafter. Every find can be made in Age IV, so a maze saves work and opens no gate. All 44 gates still pass.

**Not tested:** the fight, the time a maze takes, and the reliquary in the game. If a maze turns out quick to repeat, lower the orb first.
