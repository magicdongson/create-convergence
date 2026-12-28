# Progression: the ages, checked against the live recipes

Owner: Progression Architect. Branch `claude/rework-progression-345c48`. It describes the merged build of 2026-12-27 (changes 1 to 56 as ruled). Section 8 keeps the "Now" of the pack before the rework, so that a change can be undone.

**How this was checked.** `tools/packdata.py` reads the 15,924 recipes that are live after our jar has replaced the mods' own, plus loot tables, tags, world generation and structures. `tools/ways.py` turns them into routes. `tools/gate_check.py` takes an item away and looks whether the thing behind it can still be had. The way through the ages, step by step, is in `ROUTE.md`. Nothing was tested in game. What code decides and no file shows (vanilla villager and wandering trader offers, spell effects, spawn rates) is marked "not checked".

**Words used here**
- **Holds**: no route around it exists in recipes, mob drops, world blocks, chests or structures.
- **Chests**: crafting needs it, but a chest, structure or the Brass Colossus can hand it over.
- **Bypassed**: another recipe, mob or natural block gives it.

## 1. The result in short
1. **Every age now needs something from an age before it,** and the last four closing items each pull in most of what came before. Before the rework the middle ages barely depended on each other.
2. **Nothing is impossible and nothing goes in a circle.** Everything that could be made before can still be made or found, apart from the nine Immersive steel pieces that left by ruling.
3. **No new shortcut past an age** came in with the new loot, trades and tags.
4. **Two links are held by the quest book and the world tiers, not by recipes:** the burner before brass, and the Tesla Coil before mithril. In both cases the next age still needs another part of the age before it (section 4). The third one, the Upfall before the bosses, is a recipe since the third build: the cake takes a kairite gear (LEAD-050).
5. **The real gate of Age II is wolfram, not the Blaze Burner.** The Thaumaturge crucible makes brass without it, by ruling.
6. **Two of the eight eyes gate a first fight, five pay for a rematch.** The Cursed Eye only points the way.
7. **The Convergence set takes four cakes.** Each core uses one up, so most trophies are needed four times (`ROUTE.md`).

## 2. The ages
Ruled by the lead in `DESIGN.md` version 2, section 10. "Closer" is the item that ends the age. A number in brackets is the change (section 8) that made the closer a true exam. All of them are built.

| Age | Ability | Real entry | Dimension | Closer | Branches in it | Last fight |
|---|---|---|---|---|---|---|
| 0 First Steps | survive, smelt, cook | none | Overworld | `create:andesite_alloy` | one, on purpose | - |
| I Andesite | rotation, press, mixer, washing, bronze, first magic | andesite alloy | Overworld, upper caves | `create:blaze_burner` | Create, Nether trip | The Dungeon or the Clogger |
| II Brass | brass, deploying, mechanical crafting, crushing, steel | brass (any of four routes) | Nether shallows, deep caves | `create:precision_mechanism` | Create, caving (wolfram) | Possessed Paladin or Cloud Golem |
| III Electric | motors, electrum, heavy industry, netherite | wolfram rod; electrum for IE | Deep Nether | `createaddition:tesla_coil` (2) | Create, electricity, Iron's | Withered Abomination |
| IV Arcane | apparatus, infusion, rituals, mithril | mithril, behind the netherite pickaxe | Outer Lands | `ars_nouveau:enchanting_apparatus` with electrum and four mithril nuggets (4, quest ruling) | Create, Ars, electricity | Hierophant, Wilden Chimera or Dead King |
| V Skyward | flight, levitite, End metals, the Wither | eyes of ender; amber and end stone | End, then the Upfall | `upfall:skyward_key` with the gyro (3, 5), then the Upfall itself | Create, End, Wither, magic (mithril) | Wither for the key; Obliterator or Fold Warden for the world tier |
| VI Gauntlet | boss alloys, superheated casting | Nether Star (wakes the Harbinger) | all | `create:creative_blaze_cake` | every branch | Cataclysm bosses in order |
| VII Convergence | Convergence Armor, creative machines | Creative Blaze Cake | all | the four Convergence pieces | every branch | rematches |

### Corrections to the draft in DESIGN.md
| Draft | Finding | Correction |
|---|---|---|
| II opens with the Blaze Burner | Brass has two routes without heat | The burner closes Age I as a story step; brass opens II. Since change 1 only the crucible and the late arc furnace work without a burner, and it stays by ruling: a magic player may skip the burner |
| III opens with the Energized Core | It is a hand craft from Overworld crystals (`irons_spellbooks:energized_core`) | III opens with the wolfram rod |
| IV opens with arcane essence | Essence drops from common casters and is crafted in Age I (`convergence:crucible/arcane_essence`) | Ruled: IV opens with mithril, and the apparatus closes it |
| V opens with the Gyroscopic Mechanism | It needs iron sheet, cogwheels, shafts and arcane essence only | It was an Age II item by recipe. Change 3 gave it a mithril ingot, and it is used from Age V on |
| VI opens with the eight eyes | They opened nothing; two are keys now (48, 49, 53, 55) | VI opens with the Nether Star |
| Nether Star in VI | Needed by `upfall:skyward_key` | The Wither is the last fight of V |

### Quest book
Seven age pages, each closed by one quest: `b.burner`, `b.precision`, `e.tesla`, `ar.apparatus`, `uf.enter`, `c.cake` and the four pieces. The order follows the recipes: Wither, key, Upfall, then the bosses. Dead King and Hierophant stand in Age IV. See `QUESTBOOK.md`.

## 3. Each age in detail
Ids without a namespace are `create:`.

### Age 0: First Steps
- **Goal:** food, water, warmth, iron, and the first andesite alloy.
- **Materials:** iron, copper, coal, andesite, amber from fossils.
- **Processes:** furnace, chopping board, hand crafting.
- **Gear:** stone, copper, iron. **Enemies:** vanilla mobs, Undead Revamped commons.
- **Unlocks:** Create. **Forward:** the alloy is in every Create machine.

### Age I: Andesite
- **Goal:** a rotating workshop, and a safe first trip to the Nether.
- **Materials:** zinc, gold and nickel, mined with the iron pickaxe. Its head is pressed over a basin; the plain recipe is switched off (`enableVanillaRecipeOverwrite`).
- **Alloys:** `andesite_alloy`, also ten at a time in the kiln (`convergence:alloy_smelter/andesite_alloy_from_iron`); `alloyed:bronze_ingot`, planned for this age (EQUIPMENT-018). It needs no heat, only cinder flour, from the Nether or from a flower.
- **Machines:** `mechanical_press`, `mechanical_mixer`, `millstone`, `encased_fan`, `mechanical_saw`, `thaumaturge:crucible`, IE coke oven and alloy kiln.
- **Components:** `andesite_casing`, `iron_sheet`, `golden_sheet`, `createaddition:capacitor`.
- **Gear:** steel is already open here through the Alloyed forge (`alloyed:forging/steel_ingot`: iron, coal, fire charge); bronze gear. **Enemies:** Undead Revamped commons and The Heavy.
- **Dimension:** Overworld, upper caves. **Unlocks:** heat.
- **Back:** iron, copper. **Forward:** zinc for brass; `andesite_casing` makes `deployer`, `mechanical_roller`; nothing from Age III on takes it directly.

### Age II: Brass
- **Goal:** automation that decides for itself, ending in the Precision Mechanism.
- **Materials:** brass, wolfram (iron pickaxe), steel, `ars_nouveau:source_gem`.
- **Processes:** heated mixing, deploying, 5x5 mechanical crafting, crushing, sequenced assembly.
- **Machines:** `mechanical_crafter`, `deployer`, `crushing_wheel`, `steam_engine` (steel plate, `create:crafting/kinetics/steam_engine`), `ars_nouveau:imbuement_chamber`.
- **Components:** `brass_casing`, `electron_tube`, `precision_mechanism`, `subterrous:wolfram_rod`.
- **Gear:** wolfram armor (`subterrous:wolfram_chestplate`, takes Precision Mechanisms), fossil armor on top of it, bostrox (`undead_revamp2:bostroxchest`).
- **Enemies:** fossil dinosaurs (`ec_ad`), Brass Colossus, Overworld lairs of Legendary Monsters.
- **Dimension:** Nether shallows, deep caves.
- **Unlocks:** motors, Ars apparatus, Occultism mineshaft, Protection Pixel armor.

### Age III: Electric
- **Goal:** power from a wire, and industry in bulk.
- **Materials:** `createaddition:electrum_ingot`, lead, silver, nickel, aluminum, uranium (IE), netherite, nether ruby.
- **Processes:** rolling, charging, arc furnace, metal press, blueprint table.
- **Machines:** `createaddition:alternator`, `createaddition:electric_motor`, `createaddition:modular_accumulator`, `createaddition:tesla_coil`, `immersiveengineering:heavy_engineering` (electrum, holds).
- **Gear:** netherite, flaming ruby, clogger, Protection Pixel. The pack's best example of the Zenith rule is `protection_pixel:heatoverlockmechanismloot`: sturdy sheet, Precision Mechanism and IE advanced electronics.
- **Enemies:** Nether citadel and Burning Arena guards. **Dimension:** Deep Nether.
- **Unlocks:** the netherite pickaxe, and with it mithril.
- **Back:** the coil takes two Precision Mechanisms (2), the alternator takes cincinnasite from the Nether (38). **Forward:** electrum goes into the apparatus (4) and the Desert Eye (36), advanced electronics into the laser gatling (29).
- **Weak spot:** most of the Tesla Coil's own machine work is still cleaning copper. It also charges a lightning bottle now (`convergence:charging/lightning_bottle`).

### Age IV: Arcane
- **Goal:** three magics feeding the factory.
- **Materials:** `irons_spellbooks:mithril_ingot`, `irons_spellbooks:arcane_ingot`, `thaumaturge:ingot_void`, `occultism:iesnium_ingot`, `thaumaturge:primordial_pearl`.
- **Processes:** enchanting apparatus, infusion, rituals, spirit miners.
- **Machines:** `ars_nouveau:enchanting_apparatus` (Precision Mechanism, electrum, four mithril nuggets), `thaumaturge:infusion_matrix`, `occultism:dimensional_mineshaft` (Precision Mechanism and iesnium).
- **Gear:** Netherite-gold and -emerald armor, battlemage robes, school orbs, void metal, thaumium, iesnium pickaxe.
- **Enemies:** Dead King, Wilden Chimera, cultists, Eldritch Warden, Golem and Hierophant. **Dimension:** Outer Lands, opened with `thaumaturge:eldritch_eye`.
- **Forward:** mithril goes into the gyro (3) and the eye that opens the Outer Lands, void metal into the Void Eye (30), the arcane ingot into the Cursed Eye (35), the arcane casing into three flying machines of V. All of them and iesnium meet again in `convergence:supergear/convergent_alloy`.

### Age V: Skyward
- **Goal:** fly, settle the End, win the Nether Star, open the Upfall.
- **Materials:** `aeronautics:levitite`, `betterend:terminite_ingot` (only from thallasium of the End since change 7), `betterend:aeternium_ingot`, `legendary_monsters:enderitium_ingot`, shulker shells, elytra.
- **Components:** `simulated:gyroscopic_mechanism`, used in three things here (`aeronautics:gyroscopic_propeller_bearing`, `aeronautics:smart_propeller`, `simulated:gimbal_sensor`) and two in Age VII.
- **Enemies:** Ender Dragon, Wither, End elites of Legendary Monsters, Fold Warden in the Upfall. **Dimension:** End, then the Upfall.
- **Unlocks:** nimbusite and Upfall levitite gear, Netherite-diamond (its alloy takes nimbusite), and the Harbinger.

### Age VI: Gauntlet
- **Goal:** beat the bosses whose trophies make the cake.
- **Alloys:** ignitium, cursium, witherite, ancient metal, black steel.
- **Process:** superheated casting (`convergence:casting/melting/*`), Mechanical Fusion Anvil.
- **Gear:** ignitium (on netherite armor), cursium, annihilator.

| Boss | Where | What really wakes it | Trophy in the cake |
|---|---|---|---|
| Harbinger | Overworld, Ancient Factory | `minecraft:nether_star` | `cataclysm:witherite_ingot` |
| Leviathan | Overworld, Sunken City | `cataclysm:abyssal_sacrifice` | `cataclysm:abyssal_egg` |
| Ignis | Nether, Burning Arena | `cataclysm:burning_ashes` | `cataclysm:ignitium_ingot` |
| Maledictus | Overworld, Frosted Prison | stands there | `cataclysm:cursium_ingot` |
| Scylla | Overworld, Acropolis | stands there | `cataclysm:essence_of_the_storm` |
| Ender Guardian | End, Ruined Citadel | stands there | `cataclysm:gauntlet_of_guard` |
| Ancient Remnant | Overworld, Cursed Pyramid | `cataclysm:necklace_of_the_desert` | `cataclysm:ancient_metal_ingot`, already dropped by its koboletons |
| Netherite Monstrosity | Nether, Soul Black Smith | stands there | `cataclysm:monstrous_horn` |
| Fire Boss (Iron's) | Nether, Citadel | not checked | `irons_spellbooks:divine_soulshard` |

**Two eyes are keys.** The Abyss Eye goes into the Abyssal Sacrifice (Leviathan) and the Flame Eye into the Burning Ashes (Ignis).

**Five eyes pay for a rematch.** After the fight a Boss Respawner stays behind and uses up one eye: Mech Eye (Harbinger), Desert Eye (Ancient Remnant), Storm Eye (Scylla), Void Eye (Ender Guardian), Monstrous Eye (Netherite Monstrosity). `respawner = true` for all five in `minecraft/config/cataclysm-common.toml`. Maledictus comes back from the Cursed Tombstone after a cooldown, without an eye.

Wake items were read from Cataclysm's class files. Not tested in game.

### Age VII: Convergence
- **Goal:** `supergear:convergence_helmet`, `_chestplate`, `_leggings`, `_boots`, and the creative machines.
- **Chain:** `convergence:supergear/convergent_alloy` (nine metals, superheated) → `convergence:supergear/chestplate_frame` (twelve armors, Precision Mechanism, Heat Overlock) → `convergence:ritual/convergence_core` (the cake and boss trophies in a marid ritual) → `convergence:apparatus/convergence_chestplate`.
- This is the model for the whole pack: every age hands in a finished part.

## 4. Which closing item needs which
Read a row as "without this item...". **H** the column cannot be had, **c** only with chest luck or by finding it, **-** it does not matter. Made by `tools/chain.py` from the merged build.

| Without | brass casing | precision | motor | tesla | arcane ingot | apparatus | gyro | levitite | skyward key | cake | armor |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Andesite Alloy | - | c | H | H | - | H | H | c | H | H | H |
| Brass Casing | . | - | H | H | - | c | - | c | c | H | H |
| Blaze Burner | - | - | - | - | - | - | - | c | c | c | c |
| Precision Mechanism | - | . | - | H | - | H | - | - | c | H | H |
| Electric Motor | - | - | . | - | - | - | - | - | c | c | c |
| Tesla Coil | - | - | - | . | - | - | - | - | c | c | c |
| Arcane Ingot | - | - | - | - | . | - | - | - | c | c | H |
| Enchanting Apparatus | - | - | - | - | - | . | - | - | c | c | H |
| Gyroscopic Mechanism | - | - | - | - | - | - | . | - | H | H | H |
| Levitite | - | - | - | - | - | - | - | . | H | H | H |
| Nether Star | - | - | - | - | - | - | - | - | H | H | H |
| Skyward Key | - | - | - | - | - | - | - | - | . | H | H |
| Creative Blaze Cake | - | - | - | - | - | - | - | - | c | . | H |

The key column shows at least "c" everywhere because its elytra is always a structure find.

**From one age to the next**

| Link | Held by | How firm |
|---|---|---|
| 0 to I | andesite alloy in every Create machine | recipe |
| I to II | the burner heats the brass mix; every machine of II takes andesite alloy | loose by ruling: the crucible makes brass without the burner. A crafted Precision Mechanism needs the alloy, a found one does not |
| II to III | two Precision Mechanisms in the Tesla Coil | recipe |
| III to IV | electrum in the apparatus | recipe. The coil itself is not needed: quest order |
| IV to V | a mithril ingot in each gyro, two gyros in the key | recipe. The apparatus itself is not needed: quest order |
| V to VI | the star wakes the Harbinger; End, gyro, levitite and an `upfall:kairite_gear` go into the cake | recipe, chests included: without the key there is no cake (LEAD-050). The gear needs no boss of the gauntlet. World tier 5 and the quest order say the same |
| VI to VII | one cake in every Convergence Core | recipe |

## 5. The gates claimed
From the section "Progression gates" of `CONVERGENCE-README.md`.

| Claim | Verdict | Evidence |
|---|---|---|
| Precision Mechanism needs a wolfram nugget | **Real** for crafting, chests give finished ones | `create:sequenced_assembly/precision_mechanism`, `convergence:blueprint/precision_mechanism`; chests `create_thaumaturgy:chests/engineers_vault`, `foundry_vault`, `foundry_hall`, `silent_engine`; `convergence:chests/legendary_station`; the Brass Colossus always drops 4 to 8 |
| Motor and alternator need wolfram rods | **Real** | `createaddition:mechanical_crafting/electric_motor`, `createaddition:mechanical_crafting/alternator` |
| Tesla Coil needs an Energized Core | **Real**, but the core is an early hand craft | `createaddition:mechanical_crafting/tesla_coil`, `irons_spellbooks:energized_core` |
| Electrum = gold + crushed mithril, with heat | **Bypassed** four ways | `createaddition:mixing/electrum` and `immersiveengineering:alloysmelter/electrum` (gold and silver, the second without heat), `immersiveengineering:arcfurnace/alloy_electrum`, `immersiveengineering:crafting/electrum_mix`. The mithril recipe left with change 50, but line 19 of the README still claims it |
| Iron's recipes work both ways | **Optional by choice of the user** | `convergence:irons_original/*`; skips Precision Mechanism, brass casing and Fluid Tank for Arcane Anvil, Scroll Forge and Alchemist Cauldron. Left as it is |
| Gyroscopic Mechanism needs arcane essence | **Real**, and since change 3 it needs a mithril ingot too | `simulated:sequenced_assembly/gyroscopic_mechanism`, `convergence:crucible/arcane_essence` |
| Levitite needs amber | **Real** for crafting, chests give some | `aeronautics:mixing/levitite_blend`; `legendary_monsters:chests/space_station_loot_table_basic` |
| Fossil armor is made from wolfram armor | **Real** | `ec_ad:*_chestplate` and its set |
| Wolfram and bostrox gear need Precision Mechanisms | **Real** for armor and tool heads | `subterrous:wolfram_chestplate`, `undead_revamp2:bostroxchest` |
| Clogger armor upgrades netherite armor | **Real** | `undead_revamp2:cloggerarmor_chestplate` |
| Flaming ruby gear takes netherite | **Real** for the whole set | `betternether:flaming_ruby_pickaxe`, `betternether:flaming_ruby_shovel`, `betternether:flaming_ruby_hoe`; finished pieces also lie in `betternether:chests/city_surprise` |
| The eight eyes are made in a Mechanical Crafter | **Real.** Two are keys to a first fight, five pay for a rematch, all point the way | `cataclysm:desert_eye` and the other seven |
| The quest book orders the bosses | **Optional**: nothing else does | section 3, Age VI |
| School orb: eight runes, seven or four with a trophy | not checked again; read in `convergence-src/gen/modules/31_school_orbs.py` | |
| Creative Blaze Cake leads to the creative machines | **Real** | `convergence:mechanical_crafting/creative_blaze_cake`, `convergence:creative_motor` |
| Convergence Armor needs every big mod's best set and the cake | **Real** | `convergence:supergear/chestplate_frame`, `convergence:ritual/convergence_core`, `convergence:apparatus/convergence_chestplate` |

Gates that exist and nobody wrote down:

| Gate | Verdict | Evidence |
|---|---|---|
| Enchanting Apparatus and Dimensional Mineshaft need a Precision Mechanism | **Real** | `ars_nouveau:enchanting_apparatus`, `occultism:ritual/craft_dimensional_mineshaft` |
| Heavy Engineering Block needs electrum | **Real** | `immersiveengineering:crafting/heavy_engineering` |
| Steam Engine needs steel | **Real** | `create:crafting/kinetics/steam_engine` |
| Upfall needs Nether Star, elytra, levitite and two gyros | **Real** | `upfall:skyward_key`, `upfall:halo_frame` |
| Mithril ore needs a netherite-tier pickaxe | **Bypassed** by the excavator and the citadel vault | `convergence:mineral/deep_mithril`, `irons_spellbooks:chests/citadel/citadel_vault` |
| The End needs the Nether | **Real**, chests and trades included | `minecraft:ender_eye`, changes 13, 14 and 56 |
| Leviathan needs the Abyss Eye, Ignis the Flame Eye | **Real** | `cataclysm:abyssal_sacrifice`, `cataclysm:burning_ashes` |
| Ignitium armor needs netherite armor | **Real** | `cataclysm:smithing/ignitium_chestplate` |

## 6. Dependency graph
Arrows mean "is needed for". The dashed arrow is held by the quest book only. The full graph is `dependency-graph.json` (made by `tools/dependency_graph.py` from the live recipes; every edge names its recipe).

```mermaid
flowchart TD
  subgraph A1["I Andesite"]
    alloy[Andesite Alloy] --> casing[Andesite Casing]
    casing --> press[Press, Mixer]
    burner[Blaze Burner]
  end
  subgraph A2["II Brass"]
    brass[Brass Casing] --> crafter[Mechanical Crafter]
    wolfram[Wolfram] --> pm[Precision Mechanism]
  end
  subgraph A3["III Electric"]
    motor[Electric Motor]
    core[Energized Core] --> tesla[Tesla Coil]
    neth[Netherite]
    elec[Electrum]
  end
  subgraph A4["IV Arcane"]
    app[Enchanting Apparatus]
    arc[Arcane Ingot]
    mith[Mithril]
    mine[Dimensional Mineshaft]
  end
  subgraph A5["V Skyward"]
    gyro[Gyroscopic Mechanism]
    lev[Levitite] --> key[Skyward Key]
    star[Nether Star] --> key
  end
  subgraph A6["VI Gauntlet"]
    eyes[Abyss Eye, Flame Eye]
    boss[Boss trophies] --> cake[Creative Blaze Cake]
  end
  armor[["VII Convergence Armor"]]
  press --> brass
  crafter --> motor
  wolfram --> motor
  brass --> tesla
  pm --> app
  pm --> mine
  neth --> mith
  neth --> boss
  burner --> lev
  star --> boss
  pm --> cake
  gyro --> cake
  lev --> cake
  core --> cake
  app --> armor
  arc --> armor
  key --> armor
  cake --> armor
  pm --> tesla
  elec --> app
  mith --> gyro
  gyro --> key
  key --> upf[Upfall: kairite gear]
  upf --> cake
  eyes --> boss
  tesla -.->|quest order| mith
```

## 7. Bypasses and exploits
Found in the pack before the rework. Every row marked "close" is closed in the merged build, checked in the model. Proven by the ids named, in the files and not in play. **Close** means a change in section 8 (number in brackets), **keep** means it is fine, **ask** means the lead decides.

### Routes around an age
| # | What | Ids | Verdict |
|---|---|---|---|
| B1 | Brass without heat or Nether | `immersiveengineering:alloysmelter/brass`, `thaumaturge:crucible/ingot_brass` | close the kiln (1); the crucible stays, ruled |
| B2 | The End without the Nether: a flower gives blaze powder, and eyes are a hand craft | `thaumaturge:blaze_powder_from_cinderpearl`, `create_thaumaturgy:milling/cinderpearl`, `create_ultimate_factory:crushing_scoria`, `minecraft:ender_eye` | close (13, 14), ruled |
| B3 | Tesla Coil's core by hand in Age I | `irons_spellbooks:energized_core` | keep the core, gate the coil (2) |
| B4 | Gyroscopic Mechanism in Age II | `simulated:sequenced_assembly/gyroscopic_mechanism` | close (3) |
| B5 | Electrum from gold and silver, no mithril | `createaddition:mixing/electrum`, `immersiveengineering:alloysmelter/electrum` | keep, correct the README (50) |
| B6 | Mithril without a netherite pickaxe | `convergence:mineral/deep_mithril` | keep: the excavator is Age III work of its own |
| B7 | Outer Lands without infusion: an Overworld guardian drops the eye | `thaumaturge:entities/eldritch_guardian` | keep: it is a fight |
| B8 | Bosses without their eye | section 3, Age VI | close for two (48, 49, 53, 55), ruled |
| B9 | Terminite and Aeternium without the End | `convergence:mixing/terminite_from_iron`, `convergence:mixing/aeternium` | close (7) |
| B10 | End stone without the End | `ars_nouveau:conjuration_essence_to_end_stone`, `occultism:miner/basic_resources/end_stone`, `occultism:entities/possessed_endermite` | close (8, 9, 10) |
| B11 | Levitite, shulker shells and the Void Eye without the End, all through that end stone | `aeronautics:mixing/levitite_blend`, `occultism:ritual/possess_weak_shulker`, `cataclysm:void_eye` | closed by 8, 9 and 10 together |
| B12 | Iesnium without the Nether | `occultism:spirit_trade/gambler_iesnium`: weight 1 of 55 per gem, nine nuggets an ingot | keep: about 500 gems each |
| B13 | Netherite without debris | `ec_ad:entities/sculksaur`: 2 in 15 per roll | close (15) |
| B14 | Flight before Age V | `simulated:physics_assembler`, `aeronautics:propeller_bearing`, `ars_nouveau:ritual_flight` | keep: Age V's gift is levitite and the elytra |
| B15 | Chorus fruit without the End, from Archie | `ec_ad:archie_trade/chorus_fruit` (needs the Chorusoatl spotted) | keep: food for its price in emeralds |

### Rare finds that skip an age
| # | What | Ids | Verdict |
|---|---|---|---|
| L1 | Finished Precision Mechanisms in Overworld chests | `create_thaumaturgy:chests/engineers_vault`, `create_thaumaturgy:chests/foundry_vault` | close (17) |
| L2 | The Brass Colossus drops Precision Mechanisms | `create_thaumaturgy:entities/brass_colossus` | keep: it is a boss |
| L3 | Crushing Wheels stand as blocks in the Engineer's Workshop | structures `create_thaumaturgy:engineers_workshop/oak_vault` and its three siblings | keep: a reward for exploring |
| L4 | Nether Star in a loot bag | `thaumaturge:gameplay/loot_bag_rare`: 1 in 2453 per roll, 8 to 12 rolls, so about 1 bag in 245 | close (12) |
| L5 | Primordial Pearl in a loot bag | same table: 13 in 2453, about 1 bag in 19 | ruled: leaves the rare bag. The other bags, urns and crates still hold it (54) |
| L6 | Levitite in chests | `legendary_monsters:chests/space_station_loot_table_basic`, `convergence:chests/legendary_station` | keep: End structures |
| L7 | Ignis' summoning item in Overworld magic chests | `irons_spellbooks:chests/generic_magic_treasure` can hold `cataclysm:burning_ashes` | close (55): the Flame Eye would be no key |

### Renewables: my rulings for the Recipe Engineer
| # | What | Ids | Ruling |
|---|---|---|---|
| R1 | Wither skulls from blackstone, which is made from cobble | `create_ultimate_factory:crushing_blackstone`, `create:haunting/blackstone` | close (11) |
| R2 | Wither roses from poppies | `create_ultimate_factory:haunting_witherrose` | keep at 1%, ruled |
| R3 | End stone multiplies: 1 stone gives 1.5 powder, each powder and a cobble give a stone | `create_ultimate_factory:compat/aeronautics_crushing_endstone`, `create_ultimate_factory:compat/aeronautics_mixing_endstonepowder` | ruled: mixer recipe off. The ending fan makes end stone, and its dragon breath must then be the dragon's (52) |
| R4 | Two crushing recipes for end stone with different results. Which one wins was not tested | `aeronautics:crushing/end_stone_powder`, `create_ultimate_factory:compat/aeronautics_crushing_endstone` | close (18) |
| R5 | Chorus fruit from apples by plain haunting | `create_ultimate_factory:haunting_apple` | close (19). `create_dragons_plus:ending/chorus_fruit_from_apple` does it with dragon breath |
| R6 | Netherite scrap from nether bricks, 0.5% | `create_ultimate_factory:crushing_netherite` | allow: slow, and the bricks are of the Nether. It does stay a way around the trip (16) |
| R7 | Heart of the Sea from coral, nautilus shell from red sandstone, 1% each | `create_ultimate_factory:crushing_coral`, `create_ultimate_factory:crushing_redsandstone` | allow: `cataclysm:abyssal_sacrifice` also takes an athame |
| R8 | Diamond from nine coal blocks, 30% | `create_ultimate_factory:compacting_coalblock` | allow |
| R9 | A wither skull for each wild hunt skeleton killed | `occultism:entities/wild_hunt_wither_skeleton` | keep: a fight, and a dear ritual |

**The rule behind them.** A renewable may repeat what the player has already earned. It may not hand over the first one. So the seed comes from the place itself (end stone from the End), or the machine needs something from there (dragon breath in the fan).

Not checked: villager and wandering trader offers, pickpocketing, Block XP on contraptions, spells that mine. `AUDIT.md` lists the last three as open.

## 8. The changes, ranked
Ruled in `DESIGN.md` section 10; the "Ruling" list below wins over a row. **All ruled changes are built** (`convergence-src/gen/modules/`); this section stays as the record of what they replaced. "Now" was read from the live recipe. No new item is needed. Swaps keep the grid unless noted.

### A. Join the ages (first)
| # | Recipe | Now | Proposed | Why |
|---|---|---|---|---|
| 1 | `immersiveengineering:alloysmelter/brass` | copper + zinc in the brick kiln | remove | Brass then needs the mixer with heat, the arc furnace, or the crucible |
| 2 | `createaddition:mechanical_crafting/tesla_coil` | two brass sheets beside the core | two Precision Mechanisms | II feeds III. Iron's core recipe stays |
| 3 | `simulated:sequenced_assembly/gyroscopic_mechanism` | starts from an iron sheet | starts from a mithril ingot | IV feeds V, and mithril gets the job it lacks |
| 4 | `ars_nouveau:enchanting_apparatus` | gold ingots | electrum ingots | III feeds IV |
| 5 | `upfall:skyward_key` | four feathers | two feathers, two Gyroscopic Mechanisms | The gyro opens a dimension |
| 6 | `createaddition:crafting/modular_accumulator` | two capacitors | two `immersiveengineering:component_electronic` | Joins Create power and IE industry |
| 7 | `convergence:mixing/terminite_from_iron` | iron + ender pearl dust | remove; `convergence:mixing/terminite_from_thallasium` stays | End metal comes from the End |
| 8 | `ars_nouveau:conjuration_essence_to_end_stone` | essence makes end stone | remove | 8, 9 and 10 only work together |
| 9 | `occultism:miner/basic_resources/end_stone` | spirit miner digs end stone | remove, or move to the master miner | Same |
| 10 | `occultism:entities/possessed_endermite` (loot) | end stone, 99 in 100 | ender pearl | Same. The ritual keeps a purpose |

### B. Close the holes
| # | Recipe | Now | Proposed | Why |
|---|---|---|---|---|
| 11 | `create_ultimate_factory:crushing_blackstone` | wither skull 1% | gold nugget instead of the skull | The Wither is Age V's exam |
| 12 | `thaumaturge:gameplay/loot_bag_rare` (loot) | Nether Star 1 in 2453 | remove the star | A first star is won, not found |
| 13 | `thaumaturge:blaze_powder_from_cinderpearl`, `create_thaumaturgy:milling/cinderpearl` | blaze powder | `create:cinder_flour` | The End waits for the Nether. **Ask first:** a Thaumcraft classic |
| 14 | `create_ultimate_factory:crushing_scoria` | blaze powder 12.5% | cinder flour | Only useful together with 13 |
| 15 | `ec_ad:entities/sculksaur` (loot) | netherite scrap | echo shard | Netherite starts in the Nether |
| 16 | `create_ultimate_factory:crushing_netherite` | scrap 0.5% from nether bricks | keep, or take blackstone bricks of the Nether | Lowest need in this group |
| 17 | `create_thaumaturgy:chests/engineers_vault`, `create_thaumaturgy:chests/foundry_vault` (loot) | finished Precision Mechanisms | electron tubes and golden sheets, **no wolfram** (amended) | A find that helps, not one that skips. No chest, mob or trader gives wolfram today, and it must stay so |
| 18 | `aeronautics:crushing/end_stone_powder` | second recipe for one input | remove | One stone, one result |
| 19 | `create_ultimate_factory:haunting_apple` | apple to chorus, 30% | remove | The dragon breath recipe does the same |
| 20 | `betternether:flaming_ruby_pickaxe` | sculk catalyst | netherite ingot | Same rule as armor, axe and sword |
| 21 | `betternether:flaming_ruby_shovel` | sculk catalyst | netherite ingot | Same |
| 22 | `betternether:flaming_ruby_hoe` | sculk catalyst | netherite ingot | Same |
| 23 | `convergence:mixing/electrum_from_mithril` | two gold + crushed mithril | remove | An Age IV ore for an Age III metal |

### C. Give each signature part a second life
| # | Recipe | Now | Proposed | Why |
|---|---|---|---|---|
| 24 | `create_wizardry:arcane_casing`, `create_wizardry:deploying/arcane_casing`, `create_wizardry:item_application/arcane_casing` | lapis block + arcane ingot | brass casing + arcane ingot | Andesite, brass, arcane: the casing grows with the player |
| 25 | `aeronautics:gyroscopic_propeller_bearing` | brass casing | arcane casing | The arcane ingot reaches Age V |
| 26 | `aeronautics:smart_propeller` | brass casing | arcane casing | Same |
| 27 | `simulated:gimbal_sensor` | brass casing | arcane casing | Same |
| 28 | `cataclysm:mechanical_fusion_anvil` | plain anvil | `irons_spellbooks:arcane_anvil` | A finished magic machine in a boss machine |
| 29 | `cataclysm:laser_gatling` | two capacitors | two `immersiveengineering:component_electronic_adv` | III feeds VI |
| 30 | `cataclysm:void_eye` | two terminite ingots | two `thaumaturge:ingot_void` | Void metal gets a use in V |
| 31 | `legendary_monsters:annihilator_upgrade` | four end stone | four levitite | V feeds VI |
| 32 | `undead_revamp2:clogup` | gold block | `undead_revamp2:bostroxingot` | Bostrox leads into clogger armor |
| 33 | `cgs:mechanical_crafting/launcher` | andesite alloy, four times | Precision Mechanism for two of them | The gatling has one, the launcher none |
| 34 | `irons_artifice:clockwork_rifle` | redstone repeater | `create:electron_tube` | One part for "logic" in the whole pack |
| 35 | `cataclysm:cursed_eye` | arcane essence | arcane ingot | An eye of VI takes a part of IV |
| 36 | `cataclysm:desert_eye` | gold ingots | electrum ingots | A late use for electrum |
| 37 | `irons_spellbooks:scroll_forge` | brass casing | arcane casing | Pack recipe only; Iron's original stays beside it |
| 38 | `createaddition:mechanical_crafting/alternator` | iron sheets | `betternether:cincinnasite_ingot` | The Deep Nether's own metal gets a use |
| 39 | `upfall:updraft_compass` | vanilla compass | `simulated:gimbal_sensor` | Age V's instrument, reused |

### D. The top of the pack
| # | Recipe | Now | Proposed | Why |
|---|---|---|---|---|
| 40 | `convergence:creative_fluid_tank` | tanks, spouts, cake | spouts become `create_wizardry:mana_siphon` | An Age II parts list around the cake |
| 41 | `convergence:creative_energy` | accumulators, alternators, cake | alternators become Tesla Coils | A second late use for the coil |

### E. Machine work
| # | Recipe | Now | Proposed | Why |
|---|---|---|---|---|
| 42 | new, type `createaddition:charging` | the coil cleans copper and makes one book | glass bottle to `irons_spellbooks:lightning_bottle` | Today the first bottle is a chest find, and `create_wizardry:channeler` needs it |
| 43 | `irons_spellbooks:filling/arcane_ingot` | any ingot + mana | only iron, copper and gold (`#irons_spellbooks:arcane_ingot_base`) + mana | Stops ignitium and the like from being eaten by a pipe |
| 44 | `create_wizardry:filling/arcane_sheet` | a tag that also lists filled buckets | sheets only | The tag serves two purposes |
| 45 | `thaumaturge:arcane_workbench/mechanism_complex` | beside the recipe with a Precision Mechanism | remove; `create_thaumaturgy:arcane_workbench/mechanism_complex_from_precision_mechanism` stays | The pack's own part is the way. **Ask first** |
| 46 | `create_ultimate_factory:haunting_witherrose` | poppy to rose, always | 1% chance (my first proposal was 25%) | A rose is a boss trophy; keep it a little rare |
| 47 | `occultism:spirit_trade/gambler_iesnium` | weight 1 | keep the weight, take only `#c:gems/diamond` | Any gem, even quartz, pays today |

### F. Eyes as keys (only if the lead wants it)
| # | Recipe | Now | Proposed | Why |
|---|---|---|---|---|
| 48 | `cataclysm:abyssal_sacrifice` | iron block among nine parts | `cataclysm:abyss_eye` | The eye becomes the key without code |
| 49 | `cataclysm:burning_ashes` and the drop `cataclysm:entities/ignited_revenant` | four embers; the revenant always drops finished ashes | three embers and `cataclysm:flame_eye`; the revenant drops an ember | Same for Ignis |

### Texts to correct
| # | Where | Now | Should say |
|---|---|---|---|
| 50 | `CONVERGENCE-README.md`, gates | electrum from gold and crushed mithril | gold and silver |
| 51 | same | flaming ruby gear takes netherite | true for tools only after 20 to 22 |

**Good as they are, and worth copying:** `protection_pixel:heatoverlockmechanismloot`, `occultism:ritual/craft_dimensional_mineshaft`, `immersiveengineering:crafting/railgun`, `cataclysm:storm_eye`, `cataclysm:mech_eye`, `create_thaumaturgy:infusion/mirror_gate`, `convergence:mechanical_crafting/creative_blaze_cake`, `convergence:supergear/convergent_alloy`.

### Rulings that differ from a row above
- **9:** the row is removed, not moved. **11:** recipe off, no gold nugget. **16:** Ultimate Factory's recipe stays.
- **18:** one recipe at `aeronautics:crushing/end_stone_powder`, with a pearl at 4%; Ultimate Factory's twin goes off.
- **46:** 1%, not 25%. All others: yes as written.

### G. Gaps found while checking the rulings (all ruled yes)
| # | Where | Now | Proposed | Why |
|---|---|---|---|---|
| 52 | trade `thaumaturge:thaumaturge/pech_trade/forager` | sells `minecraft:dragon_breath` in the Overworld | take it out | Dragon breath is the key of the ending fan. With the trade, end stone, chorus and levitite come before the dragon |
| 53 | `cataclysm:abyssal_sacrifice2` | second recipe, with a coral chunk | same Abyss Eye as 48 | Otherwise 48 is no key |
| 54 | `thaumaturge:blocks/loot_urn_rare`, `thaumaturge:blocks/loot_crate_rare` (star and pearl); pearl also in the uncommon and common bags, urns and crates | 1 star in 2453 per roll | remove both items there too | Finishes 12 and the pearl ruling |
| 55 | tag `irons_spellbooks:fire_focus` | lists `cataclysm:burning_ashes`, so Iron's chests hand it out through `irons_spellbooks:magic_items/all_focuses` | take the ashes out of the tag (`convergence-src/gen/modules/30_irons.py`, line 5); the ember stays | Finishes 49. The ashes then stop working as a fire focus |
| 56 | trade `thaumaturge:thaumaturge/pech_trade/forager` | sells `minecraft:blaze_rod` in the Overworld (tier 2) | cinder flour | Part of ruling W2. With it a player can trade for eyes and skip the Nether |

### The ruled set in the model
`tools/what_if.py` applied every ruling of `DESIGN.md` sections 10 and 11 to the old build. The merged build gives the same answers, with one harmless difference: the Void Eye can also come through a captured dragon, because it takes void metal instead of terminite (30). Model only, nothing in game. "Finds" means only a chest, a structure, a loot bag or a trader leads around the gate.

| Gate | Before the rework | Merged build |
|---|---|---|
| The End needs the Nether | open | **holds**, chests and trades included |
| Tesla Coil needs a Precision Mechanism | open | **holds** |
| Apparatus needs electrum, and mithril nuggets | open | **holds** |
| Outer Lands need a mithril ingot | open | **holds**, apart from the Overworld guardian's 5% drop |
| Gyro needs mithril | open | **holds** |
| Upfall needs the gyro, the Nether Star and the End | finds (gyro); the others hold | **holds** |
| Alternator needs the Nether (38) | open | **holds** |
| Terminite, Aeternium, Void Eye need the End | open | **holds** |
| End stone, levitite, shulker shells need the End | open | only through a captured dragon, so in effect it holds |
| Leviathan needs the Abyss Eye, Ignis the Flame Eye | open | **holds** |
| Precision Mechanism needs wolfram | finds | finds: the Brass Colossus, a boss, by ruling |
| Mithril nugget needs a netherite-tier pickaxe | open | only through the excavator vein, by ruling |
| Brass needs the Nether | open | open: crucible, by ruling |
| Netherite needs the Nether | open | open: nether bricks at 0.5%, by ruling |
| Nether Star needs the Nether | open | open: wild hunt skulls, a fight |
| Chorus fruit needs the End | open | open: Archie's trade |
| Primordial Pearl needs the Outer Lands | open | open: `thaumaturge:entities/cultist_portal_greater`, a fight |

**Nothing becomes impossible.** Every item that could be had before can still be had, except the nine steel armor and tool items of Immersive Engineering, which left by ruling. The Netherite-diamond set needs nimbusite now, so it hangs on the Upfall and with it on a found elytra.

**Heat, a side effect.** Cinder flour can be made by hand from a flower, so a Blaze Cake no longer needs Crushing Wheels. Superheating still needs the burner, and nothing opens early through it.

**No circle around mithril.** Without an apparatus a player still gets the netherite-tier pickaxe, the first nugget, ingots, electrum, sourcestone and mana. Purple chalk needs neither the End nor the Nether. The apparatus takes 130 items behind mithril with it: Ars Nouveau and its addons, the four Convergence pieces, `legendary_monsters:void_gem` and `legendary_monsters:void_sword`.

### Renewables that need a gate of their own
**Wolfram.** Deepslate alone would hand over the first nugget. A form is approved when:
1. the recipe itself takes something only wolfram makes;
2. it pays back more wolfram than it wears out, slowly, and the loop check settles;
3. it needs no Precision Mechanism, or says why.

**Approved 2026-12-27:** `convergence:compacting/wolfram_nugget`, heated: 1 wolfram nugget, 4 deepslate and 100 mB lava give 1 nugget back and 1 more at 50%. Without a nugget it does nothing, and the first one can only come from ore, because no chest, mob or trader gives wolfram. That is why change 17 may not put any into the vaults.

**Mithril: allowed by the user, slowly.** Mithril ore needs a netherite-tier pickaxe, and nothing else in the pack does. So only an item made of mithril proves that the player got there, and the recipe takes a **mithril seed**. **Approved by the lead and me on 2026-12-27:** `convergence:mixing/mithril_scrap`, heated, 400 ticks: 1 `create_wizardry:mithril_nugget`, 8 sourcestone and 250 mB `create_wizardry:mana` give the nugget back and 1 `irons_spellbooks:mithril_scrap` at 5%.
- Rate: 0.625% of a scrap per sourcestone (limit 1%), so 160 sourcestone, 20 source gems and 5,000 mB mana per scrap.
- The nugget comes only from washing crushed mithril. In the model, with every chest and trade allowed, there is no nugget without raw mithril or its ore.
- The vein `convergence:mineral/deep_mithril` can give the first nugget without the pickaxe. That is a big machine's work and stays.

**Order of work.** 1 to 10 change how the pack plays: build and test them together. 11 to 23 are data work. 24 to 47 follow once those pass. 52 to 55 belong with the change they complete.

**Existing worlds.** These changes touch how things are made next. No item is removed, so nobody loses a machine.

## 9. Questions
Answered in `DESIGN.md` section 10: the Upfall comes before the gauntlet, the Nether before the End, the crucible keeps brass, two eyes become keys.

Open:
1. **Lead, low:** Occultism's Dimensional Battlefield has a loot table for the Wither (`occultism:battlefield/minecraft/wither`) and so could farm Nether Stars. Ordinary soul gems refuse bosses; whether `occultism:trinity_gem` takes one was not checked. The World Designer calls it late and would keep it.
