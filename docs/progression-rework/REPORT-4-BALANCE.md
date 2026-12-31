# Fourth brief: balance tables

Numbers are read from the files named above each table, on the branches of the areas. "Old" is `built/next` (174783c4) with the installed mods.

## 1. Claws

Source: `CLAWS` in `convergence-src/classes/data.py`, written to `classes/res/classes_gear.json`; `A_SECOND` in `Claws.java` (branch v6-blades).

| Claw | Age | Bleeding chance | Lasts | Highest strength | More damage against a bleeding foe |
|---|---|---|---|---|---|
| `ec_ad:theri_claw_gold` | I | 10 % | 4 s | I | 8 % |
| `ec_ad:theri_claw_copper` | I | 12 % | 4 s | I | 8 % |
| `ec_ad:theri_claw_iron` | I | 15 % | 4 s | II | 10 % |
| `ec_ad:theri_claw_diamond` | II | 20 % | 5 s | II | 12 % |
| `ec_ad:theri_claw_netherite` | III | 25 % | 5 s | III | 15 % |
| `cataclysm:tidal_claws` | VI | 30 % | 6 s | IV | 18 % |

- Old: no chance, no bonus. The Bleeding of Legendary Monsters existed and did nothing (BLADES-001).
- Bleeding takes 0.5 health a second for each strength, through armor. Each wound adds one strength up to the claw's limit.
- A weak blow wounds less often, in proportion to its damage. Clicking faster gains nothing.
- Marrowmaw and Worldbreaker give Bleeding I for 6 seconds (`combine/.../Hits.java`). Old: only their own mark.

Measured on a husk without armor, attack key held for about ten seconds (run `swings6`). Chance plays a part in it.

| Claw | Blows a second | Damage a second | Bleeding a second |
|---|---|---|---|
| Gold | 1.30 | 3.05 | 0.37 |
| Copper | 1.45 | 4.52 | 0.19 |
| Iron | 1.45 | 5.78 | 0.43 |
| Diamond | 1.45 | 7.03 | 0.29 |
| Netherite | 1.45 | 8.43 | 0.72 |
| Tidal Claws, with tentacles | 3.00 | 22.20 | 1.26 |

## 2. Combined guns

Source: `convergence-src/combine/res/gun_modifiers.json`, worked out with `tools/gun_table.py` (branch v6-guns). One foe, no armor, every shot hits. "Doomseeker" of the brief is the Doomspeaker.

| Gun | Slots, old | Slots, new | Bare: firing / with cooling | Strongest set | Firing / with cooling |
|---|---|---|---|---|---|
| Fusillade | 0 | 3 | 25.7 / 16.5 | Overcharged Powder, Enchanted Bullet, Spread Barrel | 34.6 / 23.3 |
| Doomspeaker | 0 | 4 | 36.9 / 26.9 | Overcharged Powder, Hair Trigger, Gatling Drum, Gun Oil | 47.0 / 37.5 |
| Horizon | 0 | 5 | 49.3 / 39.5 | Overcharged Powder, Hair Trigger, Gatling Drum, Gun Oil | 62.5 / 53.5 |

The bare guns are as strong as before: `combine_fusions.json` has no change. With cooling, no fitted gun reaches the bare next one.

Limits for a whole gun (`caps`): 30 % faster fire, 30 % more damage, 50 % more shots before the heat, 20 % shorter pause. A gun takes one modifier of each group.

| Modifier | Group | Fits | Effect |
|---|---|---|---|
| `irons_artifice:overcharged_powder_modifier` | powder | all | +15 % damage, +25 % shot speed, +20 % recoil |
| `irons_artifice:seeking_powder_modifier` | powder | Fusillade, Doomspeaker | shots turn after foes |
| `irons_artifice:blackpowder_charge_modifier` | powder | Doomspeaker, Horizon | every 5th shot explodes, +10 % recoil |
| `irons_artifice:steel_core_modifier` | core | all | passes through one more foe |
| `irons_artifice:lead_core_modifier` | core | all | every 4th shot pushes, -10 % shot speed |
| `irons_artifice:voltaic_core_modifier` | core | all | every 5th shot jumps to 2 more foes for half its damage |
| `irons_artifice:singularity_charge_modifier` | core | Doomspeaker, Horizon | every 8th shot pulls foes within 4 blocks together |
| `irons_artifice:incendiary_tip_modifier` | tip | all | every 4th shot burns |
| `irons_artifice:frozen_jacket_modifier` | tip | all | every 6th shot chills |
| `irons_artifice:venom_capsule_modifier` | tip | all | every 6th shot poisons |
| `irons_artifice:trick_bullet_modifier` | tip | Fusillade, Doomspeaker | bounces once |
| `irons_artifice:hair_trigger_modifier` | trigger | all | 20 % faster, +10 % recoil |
| `irons_artifice:mechanical_accelerator_modifier` | trigger | all | up to 30 % faster after 5 seconds |
| `cgs:launcher_auto` | trigger | Doomspeaker | a rocket every 7th shot, not every 10th |
| `irons_artifice:gas_vent_modifier` | feed | all | 20 % more shots before the heat, -25 % recoil |
| `cgs:shotgun_drum` | feed | Fusillade | 40 % more shots, +10 % recoil |
| `cgs:gatling_drum` | feed | Doomspeaker, Horizon | 40 % more shots, +10 % recoil |
| `irons_artifice:gun_oil_modifier` | oil | all | 20 % shorter pause |
| `irons_artifice:enchanted_bullet_modifier` | oil | all | every 8th shot makes no heat |
| `irons_artifice:buffer_spring_modifier` | stock | all | -60 % recoil |
| `cgs:stock` | stock | all | -40 % recoil, half the spread |
| `irons_artifice:scope_attachment_modifier`, `cgs:scope` | sight | all | zoom while sneaking, half the spread |
| `irons_artifice:suppressor_attachment_modifier` | muzzle | all | quiet, no flash |
| `cgs:shotgun_spread_barrel` | muzzle | Fusillade | 2 more pellets, 30 % more spread |

Recoil for one shot, in degrees (`kick`). At most 4 degrees in all.

| Gun | Up | Aside | Roll | Volume of a shot, old | New |
|---|---|---|---|---|---|
| Fusillade | 0.60 | 0.42 | 0.35 | 0.6 | 1.15 |
| Doomspeaker | 0.95 | 0.22 | 0.80 | 0.6 | 1.40 |
| Horizon | 0.45 | 0.05 | 0.10 | 0.6 | 1.65 |

## 3. Create washing

Source: `convergence-src/gen/modules/99b_washing.py` (branch v6-quests). Old: the recipes in `create-1.21.1-6.0.10.jar`; `built/next` did not change them.

| Input | Old | New |
|---|---|---|
| Gravel | flint 25 %, iron nugget 12.5 % | flint 25 %, iron nugget 25 %, `minecraft:iron_ore` 0.5 % |
| Sand | clay 25 % | clay 25 %, copper nugget 10 % |
| Crushed lead | 9 lead nuggets | and a silver nugget 25 % |
| Crushed silver | 9 silver nuggets | and a lead nugget 50 % |
| Crushed nickel | 9 nickel nuggets | and a copper nugget 50 % |
| Crushed aluminium | 9 aluminium nuggets | and an iron nugget 50 % |
| Crushed uranium | 9 uranium nuggets | and a lead nugget 50 % |

Expected iron from gravel, with the ore crushed and washed (crushing gives 1.75 crushed iron, each 9 nuggets):

| | Old | New |
|---|---|---|
| Iron nuggets for one gravel | 0.125 | 0.329 |
| Gravel for one ingot | 72 | 27 |
| One full fan lane, ingots a minute | not given | 4.7 |

- For comparison, unchanged: red sand needs 24 for a gold ingot. Crimsite brings 1.5 more nuggets for each gravel.
- Rolled 100,000 times in a game (run q8, notes): gravel .250 flint, .250 nugget, .0053 ore.
- `static_check.py --only loops` finds no circle that grows (15,518 recipes, notes).

## 4. Bear armor

Source: `convergence-src/beararmor/.../BearArmor.java` and `res/data/beararmor/recipe` (branch v6-mobs). Old: nothing of the kind.

| Tier | Armor | Toughness | Knockback resistance | Durability | Made from | Mended with |
|---|---|---|---|---|---|---|
| Hide | 4 | 0 | 0 | 160 | 2 bear fur, 4 leather | tag `beararmor:repairs_hide` |
| Iron | 7 | 0 | 0 | 320 | 5 iron plates around Hide | iron plate |
| Steel | 10 | 1 | 0 | 560 | 4 steel ingots around Iron, Alloyed forging | steel plate |
| Netherite | 13 | 3 | 0.1 | 900 | smithing: upgrade template, Steel, netherite ingot | netherite ingot |

A blow wears it by a quarter of its damage, at least 1. Material held to the bear mends a quarter. Horse armor has 3, 5, 7, steel 9 and 11 by the note in the code and does not wear out.

## 5. Other changes to weapons

| What | Old | New | Source |
|---|---|---|---|
| Blood Gold Spear | only stabs | also flies, 13 damage, wears by 1 | `THROWN` in `classes/data.py` |
| Musket in Bastion chests | weight 1 | Clockwork Rifle, weight 1 | `bastion_additions.json` |
| Scattergun in jungle chests | weight 1 | Blunderbuss, weight 1 | `jungle_chest.json` |
| Big Iron, wandering trader | 48 emeralds | Six Shooter, 48 emeralds, once | `Retired.java` |
| Musket Balls, Diamond Bullets, AP Rounds | recipes by hand and press | none | `85j_throwback.py` |
