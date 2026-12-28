# The route, age by age

The shortest way through the pack, one age at a time: what to make, what proves the age is finished, and where it will be slow. The QA Engineer turns `route.json` (the same content) into the test of `PROGRESSION-WALK.md`.

**How it was made.** I chose the steps by hand from the recipes of the third merged build (`a027099`). `tools/route.py` then checked them: every source exists and gives its item, everything a step takes is open in that age, no step takes something made later, and the proof of an age needs the items named beside it. Machines that everybody builds on the way (basin, shafts, fans, drills) are not listed.

**What it does not say.** Nothing here was tested in the game. There are no playing times, because nobody has measured any. A bottleneck marked "counted" comes from recipes and drops; one marked "guess" is my expectation, and the play-through has to confirm it.

**For the test:** the QA Engineer's `route.tsv` adds the small steps between these milestones for Ages 0 to III, every part counted. `tools/route_check.py` plays it on paper and compares it with `route.json`.

Make it again with `python docs/progression-rework/tools/route.py BUILD docs/progression-rework/route.json docs/progression-rework/ROUTE.md`. The text above the tables stays.

## What to watch in the play-through

1. **Order inside an age is free.** Only the proof and the steps it takes are tested. A player who brings something early did nothing wrong.
2. **The proof of Age II must be crafted.** A Precision Mechanism from a chest or a Brass Colossus proves nothing.
3. **Two links are held by quests and world tiers, not by recipes:** the burner before brass (ruled: brass also comes from the crucible), and the Tesla Coil before mithril. Age IV still needs the electrum of III. The Upfall before the bosses is a recipe now: every cake takes a kairite gear.
4. **The last age is four gauntlets, not one.** Every Convergence Core uses up a Creative Blaze Cake, so the full set takes four cakes and four of each trophy. A rematch with five of the bosses costs an eye, which is the second use of those eyes.
5. **One star is easy to forget.** The key and the Harbinger both take one, the four cores four more.
6. **The Outer Lands are optional in Age IV and a must in Age VII** (LEAD-051): each of the four cores takes a Primordial Pearl.

<!-- table -->

### Age 0: Survival (Overworld)

| | Step | Count | From | Note |
|---|---|---|---|---|
| 1 | `minecraft:iron_ingot` | 1 | `minecraft:iron_ingot_from_smelting_raw_iron` | any iron ore |
| 2 | `create:andesite_alloy` | 1 | `create:crafting/materials/andesite_alloy` | 2 andesite and 2 iron nuggets, by hand |

- **Finished when:** `create:andesite_alloy`
- **Bottleneck** (guess): `minecraft:iron_ingot`, 1 iron ingot for 4 alloy. Nothing is scarce here. Iron is the first thing the next age eats.

### Age I: Andesite (Overworld, one trip to the Nether)

| | Step | Count | From | Note |
|---|---|---|---|---|
| 1 | `create:andesite_casing` | 1 | `create:item_application/andesite_casing_from_log` |  |
| 2 | `create:water_wheel` | 1 | `create:crafting/kinetics/water_wheel` | first power |
| 3 | `create:mechanical_press` | 1 | `create:crafting/kinetics/mechanical_press` |  |
| 4 | `create:iron_sheet` | 4 | `create:pressing/iron_ingot` |  |
| 5 | `create:mechanical_mixer` | 1 | `create:crafting/kinetics/mechanical_mixer` |  |
| 6 | `dim:nether` | 1 | `access:dim:nether` | obsidian portal |
| 7 | `create:empty_blaze_burner` | 1 | `create:crafting/kinetics/empty_blaze_burner` | 4 iron sheets around netherrack |
| 8 | `create:blaze_burner` | 1 | `code:create:blaze_burner` | use the empty burner on a blaze |

- **Finished when:** `create:blaze_burner`, which cannot be had without `dim:nether`
- **Deed:** one of `undead_revamp2:thedungeon`, `undead_revamp2:clogger`; opens world tier 1
- **Bottleneck** (guess): `create:blaze_burner`, 1 blaze. The first Nether fortress: finding it and living through it.

### Age II: Brass (Overworld, Nether)

| | Step | Count | From | Note |
|---|---|---|---|---|
| 1 | `create:brass_ingot` | 2 | `create:mixing/brass_ingot` | copper and zinc over the burner |
| 2 | `create:brass_casing` | 1 | `create:item_application/brass_casing_from_log` |  |
| 3 | `create:electron_tube` | 1 | `create:crafting/materials/electron_tube` |  |
| 4 | `create:deployer` | 1 | `create:crafting/kinetics/deployer` |  |
| 5 | `create:golden_sheet` | 1 | `create:pressing/gold_ingot` |  |
| 6 | `subterrous:raw_wolfram` | 1 | `world:subterrous:deepslate_wolfram_ore` | deep down |
| 7 | `subterrous:wolfram_ingot` | 1 | `subterrous:wolfram_ingot_from_smelting_raw_wolfram` |  |
| 8 | `subterrous:wolfram_nugget` | 5 | `subterrous:wolfram_nugget` | 9 from one ingot |
| 9 | `create:precision_mechanism` | 1 | `create:sequenced_assembly/precision_mechanism` | 5 rounds, works 4 times in 5 |

- **Finished when:** `create:precision_mechanism`
- **Only a crafted one proves it:** `create:andesite_alloy`, `subterrous:wolfram_nugget` can be skipped by finding the item in a chest or on a Brass Colossus
- **Deed:** one of `legendary_monsters:posessed_paladin`, `legendary_monsters:cloud_golem`; opens world tier 2
- **Bottleneck** (counted): `subterrous:wolfram_nugget`, 5 a try, 6.25 on average for one mechanism. The first wolfram ore. All four last pieces, their cakes, the coil and the apparatus take about 37 mechanisms: some 231 nuggets or 26 ingots.

### Age III: Electric (Overworld, Nether)

| | Step | Count | From | Note |
|---|---|---|---|---|
| 1 | `create:mechanical_crafter` | 13 | `create:crafting/kinetics/mechanical_crafter` | the alternator fills 13 at once; 3 from one craft |
| 2 | `createaddition:rolling_mill` | 1 | `createaddition:crafting/rolling_mill` |  |
| 3 | `subterrous:wolfram_rod` | 1 | `convergence:rolling/wolfram_rod` | 4 from one ingot |
| 4 | `createaddition:capacitor` | 2 | `createaddition:crafting/capacitor_1` |  |
| 5 | `createaddition:copper_spool` | 3 | `createaddition:crafting/copper_spool` |  |
| 6 | `createaddition:electrum_ingot` | 2 | `createaddition:mixing/electrum` | gold and silver over the burner |
| 7 | `betternether:cincinnasite` | 6 | `world:betternether:cincinnasite_ore` | Nether |
| 8 | `betternether:cincinnasite_ingot` | 6 | `betternether:cincinnasite_ingot_from_shard_smelting` |  |
| 9 | `createaddition:alternator` | 1 | `createaddition:mechanical_crafting/alternator` | first electricity |
| 10 | `subterrous:sparkgel` | 8 | `loot:subterrous:entities/sparkslime` | deep caves; any lightning focus will do |
| 11 | `irons_spellbooks:energized_core` | 1 | `irons_spellbooks:energized_core` | 8 lightning focuses around a copper block |
| 12 | `create:precision_mechanism` | 2 | `create:sequenced_assembly/precision_mechanism` | beyond the first one |
| 13 | `createaddition:tesla_coil` | 1 | `createaddition:mechanical_crafting/tesla_coil` |  |

- **Finished when:** `createaddition:tesla_coil`, which cannot be had without `create:andesite_alloy`, `create:brass_casing`, `create:precision_mechanism`
- **Deed:** one of `legendary_monsters:withered_abomination`; opens world tier 3
- **Bottleneck** (counted): `irons_spellbooks:lightning_focus`, 8 for one core. Sparkgel from Sparkslimes is the plain way. Air essence and a cloud rod count too. An Aer crystal breaks into an essentia crystal, which does not.

### Age IV: Arcane (Nether, Overworld below y -38, Outer Lands)

| | Step | Count | From | Note |
|---|---|---|---|---|
| 1 | `minecraft:ancient_debris` | 4 | `world:minecraft:ancient_debris` | Nether |
| 2 | `minecraft:netherite_scrap` | 4 | `minecraft:netherite_scrap` |  |
| 3 | `minecraft:netherite_ingot` | 1 | `minecraft:netherite_ingot` | 4 scrap and 4 gold |
| 4 | `minecraft:netherite_upgrade_smithing_template` | 1 | `loot:minecraft:chests/bastion_treasure` | bastion |
| 5 | `minecraft:netherite_pickaxe` | 1 | `minecraft:netherite_pickaxe_smithing` | opens mithril |
| 6 | `irons_spellbooks:raw_mithril` | 1 | `world:irons_spellbooks:deepslate_mithril_ore` | y -63 to -38, veins of up to 3 |
| 7 | `create:mechanical_crafter` | 21 | `create:crafting/kinetics/mechanical_crafter` | the wheels fill 21 at once |
| 8 | `create:crushing_wheel` | 2 | `create:mechanical_crafting/crushing_wheel` | one craft gives the pair |
| 9 | `create_wizardry:crushed_mithril` | 1 | `irons_spellbooks:crushing/raw_mithril` |  |
| 10 | `create_wizardry:mithril_nugget` | 4 | `create_wizardry:splashing/crushed_mithril` | 9 from one ore |
| 11 | `ars_nouveau:source_gem` | 1 | `ars_nouveau:imbuement_amethyst` |  |
| 12 | `ars_nouveau:sourcestone` | 2 | `ars_nouveau:sourcestone` |  |
| 13 | `createaddition:electrum_ingot` | 2 | `createaddition:mixing/electrum` |  |
| 14 | `ars_nouveau:enchanting_apparatus` | 1 | `ars_nouveau:enchanting_apparatus` |  |

- **Finished when:** `ars_nouveau:enchanting_apparatus`, which cannot be had without `create:andesite_alloy`, `create:precision_mechanism`, `createaddition:electrum_ingot`, `create_wizardry:mithril_nugget`
- **Deed:** one of `thaumaturge:eldritch_hierophant`, `thaumaturge:eldritch_warden`, `thaumaturge:eldritch_golem`, `thaumaturge:cultist_portal_greater`, `thaumaturge:taintacle_giant`, `ars_nouveau:wilden_boss`, `irons_spellbooks:dead_king`; opens world tier 4
- **Bottleneck** (counted): `irons_spellbooks:raw_mithril`, 1 for the apparatus, 8 for the two gyros of the key. Rare and deep: 7 tries a chunk, veins of up to 3, thrown away wherever they touch air. One raw ore is 9 nuggets, a quarter of an ingot.

### Age V: Skyward (End, Nether, Overworld above y 200, the Upfall)

| | Step | Count | From | Note |
|---|---|---|---|---|
| 1 | `minecraft:ender_eye` | 12 | `minecraft:ender_eye` | ender pearl and blaze powder; the portal takes up to 12 |
| 2 | `dim:end` | 1 | `access:dim:end` | stronghold, then the dragon |
| 3 | `aeronautics:end_stone_powder` | 8 | `aeronautics:crushing/end_stone_powder` |  |
| 4 | `thaumaturge:amber` | 2 | `thaumaturge:amber_from_ore` | any amber will do |
| 5 | `aeronautics:levitite` | 1 | `convergence:compacting/levitite` | 1000 mB of blend, two mixes |
| 6 | `minecraft:elytra` | 1 | `loot:lootr:chests/elytra` | End ship |
| 7 | `irons_spellbooks:mithril_scrap` | 8 | `irons_spellbooks:mithril_scrap` | 9 nuggets each |
| 8 | `irons_spellbooks:mithril_ingot` | 2 | `irons_spellbooks:mithril_ingot_from_scrap` | 4 scrap each |
| 9 | `simulated:gyroscopic_mechanism` | 2 | `simulated:sequenced_assembly/gyroscopic_mechanism` | 5 rounds, works 9 times in 10 |
| 10 | `minecraft:wither_skeleton_skull` | 3 | `loot:minecraft:entities/wither_skeleton` | Nether fortress |
| 11 | `minecraft:nether_star` | 1 | `code:minecraft:nether_star` | the Wither |
| 12 | `upfall:skyward_key` | 1 | `upfall:skyward_key` |  |
| 13 | `betterend:thallasium_ingot` | 1 | `betterend:thallasium_ingot_furnace_raw_smelting` | End |
| 14 | `betterend:terminite_ingot` | 1 | `convergence:mixing/terminite_from_thallasium` |  |
| 15 | `create:blaze_cake` | 1 | `create:filling/blaze_cake` | for the superheat |
| 16 | `betterend:aeternium_ingot` | 1 | `convergence:mixing/aeternium` | terminite and netherite, superheated |
| 17 | `upfall:halo_frame` | 8 | `upfall:halo_frame` | one craft; how many the smallest ring takes: not checked |
| 18 | `dim:upfall` | 1 | `access:dim:upfall` | ring above y 200 in the Overworld, key on the ring |

- **Finished when:** `dim:upfall`, which cannot be had without `create:andesite_alloy`, `dim:nether`, `dim:end`, `irons_spellbooks:mithril_ingot`, `simulated:gyroscopic_mechanism`, `minecraft:nether_star`, `upfall:skyward_key`
- **Deed:** one of `legendary_monsters:the_obliterator`, `upfall:fold_warden`; opens world tier 5
- **Bottleneck** (counted): `irons_spellbooks:mithril_ingot`, 2 ingots, 8 raw ore. Two gyros. The Wither and the elytra are one fight and one search; mithril is the only part that has to be dug in numbers.

### Age VI: Boss Gauntlet (every dimension)

| | Step | Count | From | Note |
|---|---|---|---|---|
| 1 | `minecraft:nether_star` | 1 | `code:minecraft:nether_star` | a second Wither |
| 2 | `boss:the_harbinger` | 1 | `access:boss:the_harbinger` | the star wakes it |
| 3 | `cataclysm:witherite_ingot` | 1 | `cataclysm:witherite_ingot` | one kill gives a block, 9 ingots |
| 4 | `cataclysm:abyss_eye` | 1 | `cataclysm:abyss_eye` |  |
| 5 | `cataclysm:abyssal_sacrifice` | 1 | `cataclysm:abyssal_sacrifice` | takes the Abyss Eye |
| 6 | `cataclysm:abyssal_egg` | 1 | `loot:cataclysm:entities/the_leviathan` | 1 a kill |
| 7 | `cataclysm:flame_eye` | 1 | `cataclysm:flame_eye` |  |
| 8 | `cataclysm:dying_ember` | 3 | `loot:cataclysm:entities/ignited_revenant` |  |
| 9 | `cataclysm:burning_ashes` | 1 | `cataclysm:burning_ashes` | takes the Flame Eye |
| 10 | `cataclysm:ignitium_ingot` | 1 | `loot:cataclysm:entities/ignis` | 3 a kill |
| 11 | `cataclysm:cursium_ingot` | 1 | `loot:cataclysm:entities/maledictus` | 3 or 4 a kill |
| 12 | `cataclysm:essence_of_the_storm` | 1 | `loot:cataclysm:entities/scylla` | 3 or 4 a kill |
| 13 | `cataclysm:gauntlet_of_guard` | 1 | `loot:cataclysm:entities/ender_guardian` | 1 a kill |
| 14 | `cataclysm:void_core` | 1 | `loot:cataclysm:entities/ender_golem` | 1 a kill |
| 15 | `cataclysm:ancient_metal_ingot` | 1 | `loot:cataclysm:entities/koboleton` | or the Ancient Remnant's block |
| 16 | `cataclysm:monstrous_horn` | 1 | `loot:cataclysm:entities/netherite_monstrosity` | 1 a kill |
| 17 | `irons_spellbooks:divine_soulshard` | 1 | `loot:irons_spellbooks:entities/fire_boss` | 1 a kill |
| 18 | `upfall:kairite_gear` | 1 | `upfall:kairite_gear_from_dust` | one in every cake; ore or dust from the Upfall |
| 19 | `create:mechanical_crafter` | 25 | `create:crafting/kinetics/mechanical_crafter` | five by five |
| 20 | `create:creative_blaze_cake` | 1 | `convergence:mechanical_crafting/creative_blaze_cake` |  |

- **Finished when:** `create:creative_blaze_cake`, which cannot be had without `create:andesite_alloy`, `dim:nether`, `create:brass_casing`, `create:precision_mechanism`, `createaddition:electrum_ingot`, `irons_spellbooks:mithril_ingot`, `dim:end`, `upfall:skyward_key`, `dim:upfall`, `upfall:kairite_gear`, `simulated:gyroscopic_mechanism`, `minecraft:nether_star`
- **Deed:** one of `cataclysm:netherite_monstrosity`; opens world tier 6
- **Bottleneck** (counted): `cataclysm:abyssal_egg`, nine fights for one cake. Harbinger, Leviathan, Ignis, Maledictus, Scylla, Ender Guardian, Ender Golem, Netherite Monstrosity and the Fire Boss, one kill each.

### Age VII: Convergence (every dimension)

| | Step | Count | From | Note |
|---|---|---|---|---|
| 1 | `create:creative_blaze_cake` | 4 | `convergence:mechanical_crafting/creative_blaze_cake` | one a core, used up; the one from Age VI counts |
| 2 | `advancednetherite:netherite_diamond_ingot` | 4 | `convergence:mixing/netherite_diamond_ingot` | 4 for the alloy only; the netherite diamond armor takes its own |
| 3 | `supergear:convergent_alloy` | 32 | `convergence:supergear/convergent_alloy` | nine metals give 8, one batch a piece |
| 4 | `supergear:convergence_core` | 4 | `convergence:ritual/convergence_core` | ten trophies and a cake each |
| 5 | `supergear:convergence_helmet_frame` | 1 | `convergence:supergear/helmet_frame` |  |
| 6 | `supergear:convergence_chestplate_frame` | 1 | `convergence:supergear/chestplate_frame` |  |
| 7 | `supergear:convergence_leggings_frame` | 1 | `convergence:supergear/leggings_frame` | takes a gyro |
| 8 | `supergear:convergence_boots_frame` | 1 | `convergence:supergear/boots_frame` |  |
| 9 | `supergear:convergence_helmet` | 1 | `convergence:apparatus/convergence_helmet` | 10,000 source |
| 10 | `supergear:convergence_chestplate` | 1 | `convergence:apparatus/convergence_chestplate` | 10,000 source |
| 11 | `supergear:convergence_leggings` | 1 | `convergence:apparatus/convergence_leggings` | 10,000 source |
| 12 | `supergear:convergence_boots` | 1 | `convergence:apparatus/convergence_boots` | 10,000 source |

- **Finished when:** `supergear:convergence_chestplate`, which cannot be had without `ars_nouveau:enchanting_apparatus`, `upfall:skyward_key`, `create:creative_blaze_cake`, `create_wizardry:mithril_nugget`
- **Bottleneck** (counted): `create:creative_blaze_cake`, 4 cakes. Every trophy that drops once a kill is needed four times: see the table of kills.

### Kills for all four pieces

| Boss | Drop | Least per kill | Needed | Kills | To fight it again |
|---|---|---|---|---|---|
| Ignis | `cataclysm:ignitium_ingot` | 3 | 12 | 4 | `cataclysm:burning_ashes` with a Flame Eye |
| Maledictus | `cataclysm:cursium_ingot` | 3 | 12 | 4 | nothing: the Cursed Tombstone has a cooldown |
| The Leviathan | `cataclysm:abyssal_egg` | 1 | 4 | 4 | `cataclysm:abyssal_sacrifice` with an Abyss Eye |
| Ender Guardian | `cataclysm:gauntlet_of_guard` | 1 | 4 | 4 | `cataclysm:void_eye` |
| Netherite Monstrosity | `cataclysm:monstrous_horn` | 1 | 4 | 4 | `cataclysm:monstrous_eye` |
| Ancient Remnant | `cataclysm:sandstorm_in_a_bottle` | 1 | 4 | 4 | `cataclysm:desert_eye` |
| Scylla | `cataclysm:essence_of_the_storm` | 3 | 4 | 2 | `cataclysm:storm_eye` |
| The Harbinger | `cataclysm:witherite_ingot` | 9 | 8 | 1 | `cataclysm:mech_eye` |
| Ender Golem | `cataclysm:void_core` | 1 | 4 | 4 | not checked |
| Fire Boss | `irons_spellbooks:divine_soulshard` | 1 | 4 | 4 | not checked |
| The Obliterator | `legendary_monsters:portal_shard` | 2 | 8 | 4 | another Eye Crystal; four of the shards go into the Annihilator Armor |
| Possessed Paladin | `legendary_monsters:corrupted_soul` | 1 | 4 | 4 | one stands in each Collapsed Kingdom, so four of them |
| Withered Abomination | `legendary_monsters:withered_bone` | 2 | 4 | 2 | one stands in each Soul Fortress Remains, so two of them |
| Fold Warden | `upfall:fold_heart` | 1 | 4 | 4 | four Fold Shards; he drops 1 to 3 himself |
| Ender Dragon | `irons_spellbooks:dragonskin` | 6 | 4 | 1 | four end crystals, as in the plain game |
| The boss of a maze | `thaumaturge:primordial_pearl` | 1 | 4 | 4 | not checked |
| Unbound Marid | `occultism:marid_essence` | 1 | 4 | 4 | the ritual that summons it |
| Wilden Chimera | `ars_nouveau:wilden_tribute` | 1 | 4 | 4 | not checked |
| The Wither | `minecraft:nether_star` | 1 | 6 | 6 | three skulls; one star is for the key, one for the Harbinger |
