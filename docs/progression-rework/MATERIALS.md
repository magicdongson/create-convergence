# Materials: age, sources, uses, and what goes dead

Owner: Progression Architect. The tables are printed by `tools/materials.py` from the third merged build (`a027099`); the text is mine. Not tested in game.

**How to read the tables**
- **Age** is the planned age from `PROGRESSION.md`, not the earliest possible one. Early routes are listed there, section 7.
- **Sources** shows the ore's dimension and up to two recipes. Mobs and chests appear only when recipes are few.
- **Direct uses** counts different results, looking through blocks, nuggets, sheets, dust and molten metal. Recipes that accept more than 12 different items in a slot are left out.
- **Used in later ages** names two examples per later age. "Nothing" means no recipe of a later age takes the item directly. Armor and tools made from it may still be handed in later; those cases are named below.

## What goes dead after its age
| Item | Ends in | Note | Advice |
|---|---|---|---|
| Bronze `alloyed:bronze_ingot` | I | Gear of Age I and decoration (EQUIPMENT-018) | Fine |
| Bostrox `undead_revamp2:bostroxingot` | II | Armor ends there; the Convergence frame takes clogger armor, not bostrox | Leave |
| Thaumium `thaumaturge:ingot_thaumium` | II | Tools and plating | Leave |
| Cincinnasite `betternether:cincinnasite_ingot` | III | Six go into the alternator (38), the first machine of its own age. Nothing above | Fine |
| Nether Ruby `betternether:nether_ruby` | III | Lives on through flaming ruby armor in the Convergence frame | Fine |
| Netherite-iron, -gold and -emerald `advancednetherite:*_ingot` | III, IV | Iron leads to gold in IV, emerald to diamond in V | Fine, they are steps toward diamond armor |
| Nimbusite `upfall:nimbusite_ingot` | V | Lives on in levitite armor and in the Netherite-diamond alloy | Fine |
| Pyrium `irons_spellbooks:pyrium_ingot` | VI | Its only source is the citadel vault chest | Fine as an exploration prize |
| Molten Metal `legendary_monsters:molten_metal_ingot` | V | Two uses | Leave |
| Electrum Wire, Spool `createaddition:electrum_wire` | III | The spool is placed as a cable, so no recipe takes it | Fine |
| Magebloom Fiber `ars_nouveau:magebloom_fiber` | IV | Lives on: battlemage armor is a pedestal item of Convergence Armor | Fine |
| Shulker Shell `minecraft:shulker_shell` | V | Boxes and the void eye | Leave |
| Citrine `subterrous:citrine_shard` | 0 | Six uses | Leave |

**Had no later use before the rework, has one now**

| Item | Age | Later use |
|---|---|---|
| Mithril `irons_spellbooks:mithril_ingot` | IV | V: the gyro (3) |
| Mithril Nugget `create_wizardry:mithril_nugget` | IV | the apparatus of its own age; V: `irons_spellbooks:teleportation_amulet` |
| Void Metal `thaumaturge:ingot_void` | IV | V: `cataclysm:void_eye` (30) |
| Advanced Electronic Component `immersiveengineering:component_electronic_adv` | III | VI: `cataclysm:laser_gatling` (29) |
| Arcane Casing `create_wizardry:arcane_casing` | IV | V: `simulated:gimbal_sensor`, `aeronautics:smart_propeller`, `aeronautics:gyroscopic_propeller_bearing` |
| Terminite `betterend:terminite_ingot` | V, was II | aeternium of its own age |
| Kairite Gear `upfall:kairite_gear` | V | VI: `create:creative_blaze_cake` (LEAD-050); also `create:rotation_speed_controller` |

The Arcane Ingot goes into the Cursed Eye (35), the mana parts of its own age, and then only into the alloy of VII. The plain Electronic Component goes into the `create:factory_gauge` of II and stays in III otherwise.

**Signature parts against the Zenith rule (used in at least two later ages)**

| Part | Age | Later ages that take it | Verdict |
|---|---|---|---|
| Andesite Casing `create:andesite_casing` | I | II | Fails: one later age |
| Precision Mechanism `create:precision_mechanism` | II | III, IV, VI, VII | **Passes, the best part in the pack** |
| Electrum `createaddition:electrum_ingot` | III | IV (the apparatus), VI (one axe), VII | **Passes** |
| Energized Core `irons_spellbooks:energized_core` | III | VII | Fails |
| Tesla Coil `createaddition:tesla_coil` | III | VII (creative motor) | Fails |
| Arcane Ingot `irons_spellbooks:arcane_ingot` | IV | VII | Fails |
| Gyroscopic Mechanism `simulated:gyroscopic_mechanism` | V | VII | One later age, but two of them open the Upfall |
| Mithril `irons_spellbooks:mithril_ingot` | IV | V, and through the gyro VII | Passes through the gyro |
| Levitite `aeronautics:levitite` | V | VI (one pair of boots), VII | Passes on paper |

## One of each metal: checked
These duplicates have no source left, as intended: `alloyed:steel_ingot`, `cgs:steel_ingot`, `cgs:lead_ingot`, `oreganized:silver_ingot`, `oreganized:electrum_ingot`, `oreganized:lead_ingot`, `occultism:silver_ingot`. `cataclysm:enderite_ingot` has no source either and is not used.

One conflict remains by name only: `aeronautics:levitite` (a crystal, Age V) and `upfall:levitite_ingot` (a metal). They convert one way with `convergence:mixing/levitite_from_sky_shard`.

**End metal before the End:** closed. Terminite takes thallasium from the End (`convergence:mixing/terminite_from_thallasium`), and aeternium takes terminite.

## Tables


### Metals and alloys

| Item | Id | Age | Sources | Direct uses | Used in later ages, for example |
|---|---|---|---|---|---|
| Aluminium Ingot | `immersiveengineering:ingot_aluminum` | 0 | ore or block: Overworld; `convergence:arc_furnace/crushed_aluminum`; `immersiveengineering:arcfurnace/ore_aluminum` | 13 | 1: `immersiveengineering:wire_aluminum`, `immersiveengineering:plate_aluminum`; 2: `immersiveengineering:capacitor_hv` |
| Lead Ingot | `immersiveengineering:ingot_lead` | 0 | ore or block: Overworld; `convergence:arc_furnace/crushed_lead`; `immersiveengineering:arcfurnace/ore_lead` | 32 | 1: `immersiveengineering:wire_lead`, `immersiveengineering:plate_lead`; 2: `oreganized:lead_bulb` |
| Silver Ingot | `immersiveengineering:ingot_silver` | 0 | ore or block: Overworld; `convergence:arc_furnace/crushed_silver`; `immersiveengineering:arcfurnace/ore_silver` | 30 | 1: `alloygear:silver_axe_head`, `alloygear:silver_hoe_head`; 3: `createaddition:electrum_ingot`; 4: `occultism:soul_gem`, `occultism:ender_satchel` |
| Copper Ingot | `minecraft:copper_ingot` | 0 | ore or block: Overworld; `convergence:arc_furnace/crushed_copper`; `minecraft:copper_ingot` | 137 | 1: `cgs:tank_empty`, `create:fluid_pipe`; 2: `cgs:frag_grenade`, `cgs:launcher_auto`; 3: `create_wizardry:channeler`, `irons_spellbooks:energized_core`; 4: `create_wizardry:arcane_sheet`, `irons_spellbooks:arcane_ingot`; 5: `upfall:rusty_plate`, `upfall:pneumatic_pipe` |
| Gold Ingot | `minecraft:gold_ingot` | 0 | ore or block: Nether, Overworld; `convergence:arc_furnace/crushed_gold`; `create_wt:filling/ingots/gold` | 191 | 1: `create:shaft`, `create:wrench`; 2: `ars_nouveau:relay`, `ars_nouveau:sconce`; 3: `minecraft:netherite_ingot`, `cataclysm:netherite_effigy`; 4: `ars_nouveau:wand`, `occultism:soul_gem`; 5: `upfall:hour_dial`, `upfall:sky_cache`; 6: `legendary_monsters:withered_scythe`, `occultism:storage_stabilizer_tier3` |
| Iron Ingot | `minecraft:iron_ingot` | 0 | ore or block: Overworld, Upfall; `convergence:arc_furnace/crushed_iron`; `create:sequenced_assembly/precision_mechanism` | 325 | 1: `create:track`, `create:whisk`; 2: `cgs:bayonet`, `cgs:nailgun`; 3: `ec_ad:amber_chain`, `create_wizardry:channeler`; 4: `thaumaturge:mirror_essentia`, `create_wizardry:arcane_sheet`; 5: `thaumaturge:golem_fetter`, `betterend:terminite_ingot`; 6: `cataclysm:laser_gatling`, `cataclysm:meat_shredder` |
| Thaumium Ingot | `thaumaturge:ingot_thaumium` | 0 | `thaumaturge:crucible/ingot_thaumium`; mob `create_thaumaturgy:entities/brass_colossus` | 36 | 1: `thaumaturge:arcane_door`, `thaumaturge:arcane_grindstone`; 2: `thaumaturge:thaumium_axe`, `thaumaturge:thaumium_hoe` |
| Bronze Ingot | `alloyed:bronze_ingot` | 1 | `alloyed:mixing/bronze_ingot`; `alloyed:mixing/bronze_ingot_x3` | 15 | **nothing** |
| Zinc Ingot | `create:zinc_ingot` | 1 | ore or block: Overworld; `convergence:arc_furnace/crushed_zinc`; `create_wt:filling/ingots/zinc` | 22 | 2: `create:brass_ingot`; 3: `createaddition:electrum_amulet` |
| Constantan Ingot | `immersiveengineering:ingot_constantan` | 1 | `immersiveengineering:alloysmelter/constantan`; `immersiveengineering:arcfurnace/alloy_constantan` | 8 | **nothing** |
| Nickel Ingot | `immersiveengineering:ingot_nickel` | 1 | ore or block: Overworld; `convergence:arc_furnace/crushed_nickel`; `immersiveengineering:arcfurnace/ore_nickel` | 4 | **nothing** |
| Uranium Ingot | `immersiveengineering:ingot_uranium` | 1 | ore or block: Overworld; `convergence:arc_furnace/crushed_uranium`; `immersiveengineering:arcfurnace/ore_uranium` | 5 | 3: `immersiveengineering:robot_wolf`; 6: `cataclysm:mechanical_fusion_anvil` |
| Bostrox Ingot | `undead_revamp2:bostroxingot` | 1 | `undead_revamp2:tobostr`; mob `undead_revamp2:entities/slaveman`; mob `undead_revamp2:entities/thebeartamer` | 10 | 2: `undead_revamp2:bostroxset_boots`, `undead_revamp2:bostroxset_helmet` |
| Ancient Metal Ingot | `cataclysm:ancient_metal_ingot` | 2 | `cataclysm:ancient_metal_ingot`; mob `cataclysm:entities/kobolediator`; mob `cataclysm:entities/koboleton` | 7 | 4: `ars_nouveau:enchanters_shield`, `irons_spellbooks:protection_upgrade_orb`; 7: `create:creative_blaze_cake` |
| Black Steel Ingot | `cataclysm:black_steel_ingot` | 2 | mob `cataclysm:entities/aptrgangr`; mob `cataclysm:entities/draugr` | 20 | 4: `cataclysm:cursed_eye`, `irons_spellbooks:ice_upgrade_orb`; 6: `cataclysm:cursed_bow`, `cataclysm:soul_render`; 7: `create:creative_blaze_cake` |
| Brass Ingot | `create:brass_ingot` | 2 | `thaumaturge:crucible/ingot_brass`; `create:mixing/brass_ingot` | 162 | 3: `cgs:gatling`, `cgs:blazegun`; 4: `thaumaturge:smelter_void`, `thaumaturge:charm_undying`; 5: `thaumaturge:void_siphon`, `create_thaumaturgy:mirror_gate`; 6: `legendary_monsters:wand_of_clouds` |
| Steel Ingot | `immersiveengineering:ingot_steel` | 2 | `alloyed:forging/steel_ingot`; `immersiveengineering:arcfurnace/steel` | 53 | 3: `immersiveengineering:railgun`, `irons_artifice:clockwork_rifle`; 5: `legendary_monsters:monstrous_anchor` |
| Wolfram Ingot | `subterrous:wolfram_ingot` | 2 | ore or block: Overworld; `immersiveengineering:arcfurnace/ore_tungsten` | 46 | 3: `createaddition:alternator`, `createaddition:electric_motor`; 7: `create:creative_blaze_cake` |
| Netherite-Iron Ingot | `advancednetherite:netherite_iron_ingot` | 3 | `convergence:mixing/netherite_iron_ingot`; `convergence:arc_furnace/netherite_iron_ingot` | 16 | 4: `advancednetherite:netherite_gold_ingot` |
| Cincinnasite Ingot | `betternether:cincinnasite_ingot` | 3 | ore or block: Nether; `betternether:cincinnasite_ingot` | 35 | **nothing** |
| Electrum Ingot | `createaddition:electrum_ingot` | 3 | `createaddition:mixing/electrum`; `immersiveengineering:alloysmelter/electrum` | 35 | 4: `ars_nouveau:enchanting_apparatus`; 6: `legendary_monsters:axe_of_lightning`; 7: `create:creative_blaze_cake` |
| Pyrium Ingot | `irons_spellbooks:pyrium_ingot` | 3 | chest `irons_spellbooks:chests/citadel/citadel_vault` | 7 | 4: `irons_spellbooks:legionnaire_flamberge`; 6: `irons_spellbooks:hellrazor`, `irons_spellbooks:infernal_sorcerer_chestplate` |
| Netherite Ingot | `minecraft:netherite_ingot` | 3 | `minecraft:netherite_ingot`; `create_wt:filling/ingots/netherite` | 62 | 4: `occultism:iesnium_butcher_knife`; 5: `betterend:aeternium_ingot`, `betterend:netherite_hammer`; 6: `irons_spellbooks:betrayer_signet`, `occultism:storage_stabilizer_tier5` |
| Netherite-Emerald Ingot | `advancednetherite:netherite_emerald_ingot` | 4 | `convergence:mixing/netherite_emerald_ingot`; `convergence:arc_furnace/netherite_emerald_ingot` | 16 | 5: `advancednetherite:netherite_diamond_ingot` |
| Netherite-Gold Ingot | `advancednetherite:netherite_gold_ingot` | 4 | `convergence:mixing/netherite_gold_ingot`; `convergence:arc_furnace/netherite_gold_ingot` | 16 | **nothing** |
| Arcane Ingot | `irons_spellbooks:arcane_ingot` | 4 | `irons_spellbooks:filling/arcane_ingot`; `irons_spellbooks:arcane_ingot` | 23 | 7: `supergear:convergent_alloy` |
| Mithril Ingot | `irons_spellbooks:mithril_ingot` | 4 | ore or block: Overworld; `irons_spellbooks:mithril_ingot_from_scrap` | 15 | 5: `simulated:gyroscopic_mechanism` |
| Iesnium Ingot | `occultism:iesnium_ingot` | 4 | ore or block: Nether | 25 | 5: `occultism:trinity_gem`, `occultism:eldritch_chalice`; 6: `occultism:storage_stabilizer_tier4`, `occultism:storage_stabilizer_tier5`; 7: `supergear:convergent_alloy` |
| Void Metal Ingot | `thaumaturge:ingot_void` | 4 | `thaumaturge:crucible/void_ingot` | 29 | 5: `cataclysm:void_eye`; 7: `supergear:convergent_alloy` |
| Netherite-Diamond Ingot | `advancednetherite:netherite_diamond_ingot` | 5 | `convergence:mixing/netherite_diamond_ingot`; `convergence:arc_furnace/netherite_diamond_ingot` | 16 | 7: `supergear:convergent_alloy` |
| Aeternium Ingot | `betterend:aeternium_ingot` | 5 | `convergence:mixing/aeternium`; `betterend:aeternium_ingot` | 16 | 7: `create:creative_crate`, `supergear:convergent_alloy` |
| Terminite Ingot | `betterend:terminite_ingot` | 5 | `convergence:mixing/terminite_from_thallasium`; `betterend:terminite_ingot` | 24 | **nothing** |
| Thallasium Ingot | `betterend:thallasium_ingot` | 5 | ore or block: End | 23 | **nothing** |
| Enderitium Ingot | `legendary_monsters:enderitium_ingot` | 5 | ore or block: End; `legendary_monsters:enderitium_ingot`; `legendary_monsters:gem_enderitium_ingot` | 11 | 6: `legendary_monsters:atom_splitter`, `legendary_monsters:the_tesseract` |
| Molten Metal Ingot | `legendary_monsters:molten_metal_ingot` | 5 | `legendary_monsters:molten_metal_ingot` | 2 | **nothing** |
| Kairite Dust | `upfall:kairite_dust` | 5 | ore or block: Upfall | 12 | **nothing** |
| Kairite Gear | `upfall:kairite_gear` | 5 | ore or block: Upfall | 9 | 7: `create:creative_blaze_cake` |
| Levitite Ingot | `upfall:levitite_ingot` | 5 | ore or block: Upfall; `convergence:mixing/sky_levitite`; `upfall:levitite_ingot_from_shards` | 15 | 7: `supergear:convergent_alloy` |
| Nimbusite Ingot | `upfall:nimbusite_ingot` | 5 | ore or block: Upfall | 22 | **nothing** |
| Cursium Ingot | `cataclysm:cursium_ingot` | 6 | `cataclysm:cursium_ingot`; mob `cataclysm:entities/maledictus` | 11 | 7: `create:creative_blaze_cake`, `supergear:convergent_alloy` |
| Ignitium Ingot | `cataclysm:ignitium_ingot` | 6 | `cataclysm:ignitium_ingot`; mob `cataclysm:entities/ignis` | 19 | 7: `create:creative_blaze_cake`, `supergear:convergent_alloy` |
| Witherite Ingot | `cataclysm:witherite_ingot` | 6 | `cataclysm:witherite_ingot` | 10 | 7: `create:creative_blaze_cake`, `supergear:convergent_alloy` |

### Gems and crystals

| Item | Id | Age | Sources | Direct uses | Used in later ages, for example |
|---|---|---|---|---|---|
| Amethyst Shard | `minecraft:amethyst_shard` | 0 | ore or block: Overworld; `convergence:mineral/crystal_seam`; `create_ultimate_factory:crushing_cryingobsidian` | 40 | 1: `thaumaturge:vis_relay`, `simulated:laser_sensor`; 2: `create:pulse_timer`, `ars_nouveau:source_gem`; 4: `irons_spellbooks:cast_time_ring`, `irons_spellbooks:amethyst_rapier` |
| Diamond | `minecraft:diamond` | 0 | ore or block: Overworld, Upfall; `minecraft:diamond`; `occultism:spirit_trade/gambler_diamond` | 108 | 1: `thaumaturge:matrix_cost`, `thaumaturge:matrix_speed`; 2: `ars_nouveau:amplify_arrow`, `cataclysm:abyssal_sacrifice`; 3: `undead_revamp2:cloggerarmor_boots`, `undead_revamp2:cloggerarmor_helmet`; 4: `occultism:soul_gem`, `thaumaturge:focus_2`; 5: `ars_nouveau:glyph_glide`, `ars_nouveau:glyph_linger` |
| Emerald | `minecraft:emerald` | 0 | ore or block: Overworld; `minecraft:emerald`; `ec_ad:archie_trade/sell_rib` | 36 | 1: `undead_revamp2:luckysack`; 2: `ars_nouveau:glyph_exchange`, `cataclysm:abyssal_sacrifice`; 4: `ars_nouveau:wixie_charm`, `thaumaturge:fortress_helm`; 5: `ars_nouveau:archmage_spell_book` |
| Lapis Lazuli | `minecraft:lapis_lazuli` | 0 | ore or block: Overworld; `minecraft:lapis_lazuli`; `betternether:lapis_pile_to_lapis` | 17 | 1: `create_enchantment_industry:experience_cake_base`; 2: `ars_nouveau:source_gem`, `alloygear:arcane_handle`; 4: `ars_nouveau:warp_scroll`, `ars_nouveau:relay_splitter` |
| Prismarine Crystals | `minecraft:prismarine_crystals` | 0 | `create:haunting/lapis_recycling`; `occultism:spirit_trade/gambler_prismarine` | 6 | 2: `occultism:marid_essence`; 3: `cataclysm:storm_eye`; 4: `occultism:spirit_grindstone` |
| Nether Quartz | `minecraft:quartz` | 0 | ore or block: Nether, Overworld; `minecraft:quartz`; `create:splashing/soul_sand` | 32 | 1: `thaumaturge:spa`, `thaumaturge:resonator`; 2: `ars_nouveau:apprentice_spell_book`, `aeronauticswinds:infrared_grow_light`; 4: `ars_nouveau:relay_splitter`, `occultism:dimensional_matrix`; 5: `betterend:quartz_lantern` |
| Citrine Shard | `subterrous:citrine_shard` | 0 | ore or block: Overworld | 6 | **nothing** |
| Amber | `thaumaturge:amber` | 0 | ore or block: Overworld; `thaumaturge:amber_from_ore` | 4 | 1: `thaumaturge:brain_box`, `thaumaturge:lamp_arcane`; 3: `cataclysm:desert_eye` |
| Quicksilver | `thaumaturge:quicksilver` | 0 | `convergence:mixing/quicksilver`; `thaumaturge:quicksilver_from_ore` | 7 | 1: `thaumaturge:mirrored_glass`, `create_thaumaturgy:arcane_formula`; 2: `create_thaumaturgy:dense_tube`; 4: `thaumaturge:focus_2`, `create_thaumaturgy:flux_syringe_blade`; 5: `thaumaturge:focus_3` |
| Source Gem | `ars_nouveau:source_gem` | 2 | `convergence:crucible/source_gem`; `convergence:imbuement/source_gem_from_lumen_shard` | 82 | 4: `ars_nouveau:wand`, `ars_nouveau:spell_bow`; 5: `waystones:end_stone_waystone`; 7: `supergear:convergence_boots`, `supergear:convergence_helmet` |
| Enderitium Gem | `legendary_monsters:enderitium_gem` | 2 | ore or block: End; `legendary_monsters:enderitium_gem` | 5 | 5: `legendary_monsters:void_gem`, `legendary_monsters:enderitium_ingot`; 6: `legendary_monsters:buckler_of_annihilation` |
| Nether Ruby | `betternether:nether_ruby` | 3 | ore or block: Nether | 13 | **nothing** |
| Amber | `ec_ad:amber` | 3 | `ec_ad:amber_from_amber_block` | 14 | **nothing** |
| Amber Gem | `betterend:amber_gem` | 4 | ore or block: End; `betterend:amber_gem` | 9 | 5: `betterend:respawn_obelisk`, `betterend:crystalite_boots` |

### Components, magic materials and trophies

| Item | Id | Age | Sources | Direct uses | Used in later ages, for example |
|---|---|---|---|---|---|
| Copper Casing | `create:copper_casing` | 0 | `create:item_application/copper_casing_from_log`; `create:item_application/copper_casing_from_wood` | 11 | 1: `create:hose_pulley`, `aeronauticswinds:copper_keel`; 2: `aeronauticswinds:steam_flap_valve` |
| Electron Tube | `create:electron_tube` | 0 | `convergence:blueprint/electron_tube`; `create:crafting/materials/electron_tube` | 51 | 1: `create:golden_sheet`, `create:display_board`; 2: `create:deployer`, `create:smart_chute`; 3: `createaddition:servo_motor`, `irons_artifice:clockwork_rifle`; 4: `create_wizardry:smart_arcane_pipe` |
| Polished Rose Quartz | `create:polished_rose_quartz` | 0 | `create:sandpaper_polishing/rose_quartz` | 6 | 1: `create:rose_quartz_lamp`, `immersiveengineering:electron_tube`; 2: `simulated:redstone_accumulator` |
| Rose Quartz | `create:rose_quartz` | 0 | `create:crafting/materials/rose_quartz` | 1 | **nothing** |
| Chorus Fossil | `ec_ad:chorus_fossil` | 0 | `ec_ad:archie_trade/egg_to_fossil`; `ec_ad:archie_trade/buy_chorus` | 11 | 2: `ec_ad:chorusoatl_boots`, `ec_ad:chorusoatl_helmet`; 3: `ec_ad:soaring_totem`; 5: `cataclysm:void_eye`, `ec_ad:chorus_scythe`; 7: `create:creative_blaze_cake` |
| Coral Rib | `ec_ad:coral_rib` | 0 | `ec_ad:archie_trade/buy_rib`; mob `ec_ad:entities/coralosaur` | 19 | 2: `cataclysm:abyss_eye`, `ec_ad:coralosaur_boots`; 3: `ec_ad:tidal_totem`, `cataclysm:storm_eye`; 7: `create:creative_blaze_cake` |
| Lush Core | `ec_ad:lush_core` | 0 | `ec_ad:archie_trade/buy_core`; `ec_ad:archie_trade/egg_to_core` | 11 | 2: `ec_ad:lushsaur_boots`, `ec_ad:lushsaur_helmet`; 3: `ec_ad:lush_totem`; 4: `irons_spellbooks:nature_upgrade_orb`; 7: `create:creative_blaze_cake` |
| Obsidian Horn | `ec_ad:obsidian_horn` | 0 | `ec_ad:archie_trade/egg_to_horn`; `ec_ad:archie_trade/buy_horn` | 12 | 2: `ec_ad:sculk_bow`, `ec_ad:obsidiceratops_boots`; 3: `cataclysm:flame_eye`, `ec_ad:burning_totem`; 6: `cataclysm:monstrous_eye`; 7: `create:creative_blaze_cake` |
| Raptor Talon | `ec_ad:raptor_talon` | 0 | `ec_ad:archie_trade/buy_talon`; `ec_ad:archie_trade/egg_to_talon` | 7 | 3: `ec_ad:echo_totem`; 4: `cataclysm:cursed_eye`; 7: `create:creative_blaze_cake` |
| Arcane Essence | `irons_spellbooks:arcane_essence` | 0 | `farmers_spell:cutting/wheat_book`; `convergence:crucible/arcane_essence` | 80 | 1: `create:andesite_alloy`, `farmers_spell:pumpkin_juice`; 2: `ars_nouveau:source_gem`, `farmers_spell:butter_beer`; 3: `farmers_spell:evasion_milk`, `irons_spellbooks:cinder_essence`; 4: `occultism:soul_gem`, `ars_n_spells:mana_well`; 5: `waystones:end_stone_waystone`, `simulated:gyroscopic_mechanism` |
| Dragonskin | `irons_spellbooks:dragonskin` | 0 | `irons_spellbooks:sequenced_assembly/dragonskin`; mob `irons_spellbooks:entities/additional_dragon_loot` | 4 | 3: `irons_spellbooks:dragonskin_spell_book`; 5: `farmers_spell:dragon_pizza`; 7: `supergear:convergence_core` |
| Arcane Cloth | `irons_spellbooks:magic_cloth` | 0 | `convergence:infusion/magic_cloth`; `irons_spellbooks:magic_cloth` | 17 | 2: `irons_spellbooks:lesser_spell_slot_upgrade`; 3: `irons_spellbooks:pyrium_staff`, `irons_spellbooks:diamond_spell_book`; 4: `farmers_spell:iris_fork`, `irons_spellbooks:ice_spell_book` |
| Echo Shard | `minecraft:echo_shard` | 0 | `ec_ad:archie_trade/talon_to_shard`; `occultism:crafting/gray_paste/echo_shard` | 7 | 3: `irons_spellbooks:cinderous_soulcaller`, `immersiveengineering:resonanz_engineering`; 4: `occultism:miner_afrit_deeps`, `irons_spellbooks:eldritch_manuscript` |
| Heart of the Sea | `minecraft:heart_of_the_sea` | 0 | `create_ultimate_factory:crushing_coral`; mob `occultism:entities/possessed_elder_guardian` | 5 | 2: `ars_nouveau:glyph_lightning`, `cataclysm:abyssal_sacrifice`; 3: `protection_pixel:floatshield_chestplate` |
| Spirit Attuned Gem | `occultism:spirit_attuned_gem` | 0 | `convergence:imbuement/spirit_attuned_gem`; `occultism:spirit_trade/gambler_spirit` | 15 | 2: `occultism:storage_stabilizer_tier1`, `occultism:storage_stabilizer_tier1_dark`; 4: `occultism:storage_remote_inert`, `occultism:storage_stabilizer_tier2`; 6: `legendary_monsters:guard_summoner`, `legendary_monsters:knight_summoner` |
| Simple Arcane Mechanism | `thaumaturge:mechanism_simple` | 0 | `thaumaturge:arcane_workbench/mechanism_simple`; mob `thaumaturge:entities/arcane_bore`; mob `thaumaturge:entities/turret_crossbow` | 11 | 1: `thaumaturge:spa`, `thaumaturge:levitator`; 2: `thaumaturge:arcane_ear`, `thaumaturge:centrifuge` |
| Andesite Alloy | `create:andesite_alloy` | 1 | `create:sequenced_assembly/precision_mechanism`; `simulated:sequenced_assembly/gyroscopic_mechanism` | 121 | 2: `cgs:hammer`, `cgs:revolver`; 3: `cgs:gatling`, `cgs:launcher`; 5: `protection_pixel:maneuveringwing` |
| Andesite Casing | `create:andesite_casing` | 1 | `create:item_application/andesite_casing_from_log`; `create:item_application/andesite_casing_from_wood` | 57 | 2: `create:deployer`, `create:mechanical_roller` |
| Blaze Cake | `create:blaze_cake` | 1 | `create:filling/blaze_cake` | 10 | 3: `irons_spellbooks:cinder_essence`, `advancednetherite:netherite_iron_ingot`; 4: `advancednetherite:netherite_gold_ingot`, `advancednetherite:netherite_emerald_ingot`; 5: `upfall:levitite_ingot`, `betterend:aeternium_ingot`; 7: `create:creative_blaze_cake`, `supergear:convergent_alloy` |
| Sturdy Sheet | `create:sturdy_sheet` | 1 | `protection_pixel:heatoverlockmechanismloot`; `create:sequenced_assembly/sturdy_sheet` | 28 | 2: `create:railway_casing`, `create:precision_mechanism`; 3: `protection_pixel:closedas_helmet`, `protection_pixel:hammeras_helmet`; 4: `create_wizardry:arcane_sheet` |
| Capacitor | `createaddition:capacitor` | 1 | `createaddition:crafting/capacitor_1`; `createaddition:crafting/capacitor_2` | 5 | 2: `cataclysm:mech_eye`, `createaddition:electric_pump`; 3: `createaddition:tesla_coil`, `createaddition:electric_motor` |
| Copper Spool | `createaddition:copper_spool` | 1 | `createaddition:crafting/copper_spool` | 6 | 2: `createaddition:electric_pump`, `createaddition:festive_spool`; 3: `createaddition:alternator`, `createaddition:tesla_coil` |
| Coal Coke | `immersiveengineering:coal_coke` | 1 | `immersiveengineering:cokeoven/coke`; `immersiveengineering:crafting/coke_to_coal_coke` | 13 | 2: `protection_pixel:flarerod`, `framedblocks:framed_soul_torch` |
| Iron Mechanical Component | `immersiveengineering:component_iron` | 1 | `immersiveengineering:crafting/component_iron`; `immersiveengineering:blueprint/component_iron` | 10 | 2: `cgs:nailgun`, `immersiveengineering:siren`; 3: `immersiveengineering:speedloader` |
| Light Engineering Block | `immersiveengineering:light_engineering` | 1 | `immersiveengineering:crafting/light_engineering` | 174 | 2: `minecraft:blaze_powder`, `subterrous:raw_wolfram`; 3: `ec_ad:amber`, `betternether:nether_ruby`; 5: `betterend:raw_amber`, `minecraft:end_stone` |
| Enchanted Fabric | `thaumaturge:fabric` | 1 | `thaumaturge:arcane_workbench/fabric` | 8 | 4: `thaumaturge:void_robe_helm`, `thaumaturge:void_robe_legs` |
| Salis Mundus | `thaumaturge:salis_mundus` | 1 | chest `minecraft:chests/abandoned_mineshaft`; chest `minecraft:chests/desert_pyramid` | 42 | 2: `waystones:purpur_waystone`, `waystones:blackstone_waystone`; 4: `thaumaturge:crystal_aqua`, `thaumaturge:crystal_ordo`; 5: `waystones:end_stone_waystone` |
| Acid Sack | `undead_revamp2:acidsack` | 1 | mob `undead_revamp2:entities/thespitter` | 7 | 2: `protection_pixel:plague_helmet`, `irons_artifice:venom_capsule_modifier` |
| Heavy Tooth | `undead_revamp2:heavytooth` | 1 | mob `undead_revamp2:entities/theheavy` | 7 | 2: `protection_pixel:nightdemon_helmet` |
| Hunter's Eye Ball | `undead_revamp2:huntereye` | 1 | mob `undead_revamp2:entities/thehunter` | 9 | 2: `protection_pixel:hunter_helmet`, `immersiveengineering:bullet_homing` |
| Arcane Core | `ars_nouveau:arcane_core` | 2 | `ars_nouveau:arcane_core` | 94 | 4: `ars_nouveau:wand`, `ars_nouveau:void_jar`; 5: `ars_nouveau:thread_gliding`, `legendary_monsters:void_gem`; 7: `supergear:convergence_boots`, `supergear:convergence_helmet` |
| Manipulation Essence | `ars_nouveau:manipulation_essence` | 2 | `ars_nouveau:imbuement_manipulation_essence` | 44 | 4: `ars_nouveau:wand`, `ars_nouveau:sky_block`; 5: `ars_nouveau:glyph_linger`, `legendary_monsters:void_gem` |
| Wilden Tribute | `ars_nouveau:wilden_tribute` | 2 | `code:ars_nouveau:wilden_tribute` | 3 | 4: `ars_nouveau:summon_focus`; 5: `ars_nouveau:archmage_spell_book`; 7: `supergear:convergence_core` |
| Abyssal Egg | `cataclysm:abyssal_egg` | 2 | mob `cataclysm:entities/the_baby_leviathan`; mob `cataclysm:entities/the_leviathan` | 42 | 5: `ends_delight:shulker_omelette_mixture`; 7: `create:creative_blaze_cake` |
| Lacrima | `cataclysm:lacrima` | 2 | mob `cataclysm:entities/cindaria`; mob `cataclysm:entities/clawdian` | 7 | 4: `irons_spellbooks:holy_upgrade_orb`; 6: `cataclysm:astrape`, `cataclysm:ceraunus` |
| Brass Casing | `create:brass_casing` | 2 | `create:item_application/brass_casing_from_log`; `create:item_application/brass_casing_from_wood` | 33 | 3: `createaddition:tesla_coil`, `createaddition:modular_accumulator`; 4: `create_wizardry:arcane_casing` |
| Precision Mechanism | `create:precision_mechanism` | 2 | `convergence:blueprint/precision_mechanism`; `protection_pixel:heatoverlockmechanismloot` | 80 | 3: `cgs:gatling`, `cgs:launcher`; 4: `occultism:dimensional_mineshaft`, `ars_nouveau:enchanting_apparatus`; 6: `legendary_monsters:chorus_cannon`; 7: `create:creative_blaze_cake`, `supergear:convergence_boots_frame` |
| Train Casing | `create:railway_casing` | 2 | `create:item_application/railway_casing` | 8 | 5: `create_thaumaturgy:mirror_gate` |
| Thaumic Mechanism | `create_thaumaturgy:thaumic_mechanism` | 2 | mob `create_thaumaturgy:entities/brass_colossus` | 16 | 4: `create_thaumaturgy:ignis_burner`, `create_thaumaturgy:siphon_bearing` |
| Sculk Toxin | `ec_ad:sculk_toxin` | 2 | mob `ec_ad:entities/sculksaur` | 7 | 3: `ec_ad:fearful_totem` |
| Blaze Rod | `minecraft:blaze_rod` | 2 | `immersiveengineering:metalpress/blaze_rod`; mob `minecraft:entities/blaze`; mob `occultism:entities/possessed_blaze` | 47 | 3: `betterend:crystalline_sulphur`, `betternether:nether_brewing_stand`; 4: `ars_nouveau:spell_turret`, `ars_nouveau:thread_wixie`; 5: `ars_nouveau:glyph_linger`; 6: `cataclysm:the_incinerator`, `cataclysm:bulwark_of_the_flame` |
| Ghast Tear | `minecraft:ghast_tear` | 2 | mob `minecraft:entities/ghast`; mob `occultism:entities/possessed_ghast` | 11 | 5: `ends_delight:chorus_flower_tea` |
| Marid Essence | `occultism:marid_essence` | 2 | `occultism:ritual/summon_unbound_marid`; mob `occultism:entities/marid_unbound` | 8 | 4: `occultism:iesnium_anvil`; 5: `occultism:trinity_gem`, `occultism:miner_marid_master`; 6: `occultism:true_sight_staff`, `occultism:storage_stabilizer_tier4`; 7: `supergear:convergence_core` |
| Armor Plate Kit | `protection_pixel:armorplatekit` | 2 | `protection_pixel:armorkit` | 0 | **nothing** |
| Wolfram Rod | `subterrous:wolfram_rod` | 2 | `subterrous:wolfram_rod`; `convergence:rolling/wolfram_rod` | 2 | 3: `createaddition:alternator`, `createaddition:electric_motor` |
| Complex Arcane Mechanism | `thaumaturge:mechanism_complex` | 2 | `create_thaumaturgy:arcane_workbench/mechanism_complex_from_precision_mechanism` | 4 | 5: `thaumaturge:void_siphon` |
| Electrum Spool | `createaddition:electrum_spool` | 3 | `createaddition:crafting/electrum_spool` | 0 | **nothing** |
| Electrum Wire | `createaddition:electrum_wire` | 3 | `createaddition:rolling/electrum_plate`; `immersiveengineering:metalpress/wire_electrum` | 5 | **nothing** |
| Electronic Component | `immersiveengineering:component_electronic` | 3 | `immersiveengineering:blueprint/component_electronic` | 12 | **nothing** |
| Advanced Electronic Component | `immersiveengineering:component_electronic_adv` | 3 | `immersiveengineering:blueprint/component_electronic_adv` | 10 | 6: `cataclysm:laser_gatling` |
| Steel Mechanical Component | `immersiveengineering:component_steel` | 3 | `immersiveengineering:crafting/component_steel`; `immersiveengineering:blueprint/component_steel` | 8 | 5: `immersiveengineering:toolupgrade_skyhook_mace` |
| Heavy Engineering Block | `immersiveengineering:heavy_engineering` | 3 | `immersiveengineering:crafting/heavy_engineering` | 148 | 4: `thaumaturge:plate_void`, `create_wizardry:arcane_sheet`; 5: `betterend:amber_ore`, `betterend:ender_ore` |
| Cinder Essence | `irons_spellbooks:cinder_essence` | 3 | `irons_spellbooks:mixing/cinder_essence`; `irons_spellbooks:mixing/cinder_essence_mana_recipe` | 10 | 4: `irons_spellbooks:armor_pile`, `irons_spellbooks:upgrade_orb` |
| Energized Core | `irons_spellbooks:energized_core` | 3 | `irons_spellbooks:energized_core`; `irons_spellbooks:filling/energized_core` | 6 | 7: `create:creative_blaze_cake` |
| Netherite Scrap | `minecraft:netherite_scrap` | 3 | `minecraft:netherite_scrap`; `create_ultimate_factory:crushing_netherite` | 52 | 4: `irons_spellbooks:armor_pile`; 5: `flavorbuffs:minos_essence`, `flavorbuffs:oozing_essence`; 6: `cataclysm:monstrous_eye` |
| Alloy Armor Plate | `protection_pixel:alloyarmorplate` | 3 | `protection_pixel:alloyplate` | 4 | 7: `supergear:convergence_boots_frame`, `supergear:convergence_helmet_frame` |
| Heat Overlock Mechanism | `protection_pixel:heatoverlockingmechanism` | 3 | `protection_pixel:heatoverlockmechanismloot` | 22 | 7: `supergear:convergence_boots_frame`, `supergear:convergence_helmet_frame` |
| Magebloom Fiber | `ars_nouveau:magebloom_fiber` | 4 | `convergence:milling/magebloom`; `ars_nouveau:magebloom_fiber` | 21 | **nothing** |
| Arcane Casing | `create_wizardry:arcane_casing` | 4 | `create_wizardry:arcane_casing`; `create_wizardry:deploying/arcane_casing` | 5 | 5: `simulated:gimbal_sensor`, `aeronautics:smart_propeller` |
| Mithril Weave | `irons_spellbooks:mithril_weave` | 4 | `irons_spellbooks:mithril_weave`; `irons_spellbooks:sequenced_assembly/mithril_weave` | 3 | 6: `irons_spellbooks:speed_boots`, `irons_spellbooks:paladin_chestplate` |
| Empty Upgrade Orb | `irons_spellbooks:upgrade_orb` | 4 | `irons_spellbooks:upgrade_orb`; `irons_spellbooks:sequenced_assembly/upgrade_orb` | 13 | 7: `create:creative_blaze_cake` |
| Afrit Essence | `occultism:afrit_essence` | 4 | `occultism:ritual/summon_unbound_afrit`; mob `occultism:entities/afrit_wild` | 11 | 5: `occultism:trinity_gem`; 6: `occultism:storage_stabilizer_tier3`, `occultism:storage_stabilizer_tier3_dark` |
| thaumaturge:primordial_pearl | `thaumaturge:primordial_pearl` | 4 | mob `thaumaturge:entities/cultist_portal_greater`; mob `thaumaturge:entities/eldritch_golem` | 5 | 5: `thaumaturge:focus_3`; 7: `supergear:convergence_core` |
| Void Seed | `thaumaturge:void_seed` | 4 | chest `thaumaturge:labyrinth/reward/crimson_portal`; chest `thaumaturge:labyrinth/reward/golem` | 4 | **nothing** |
| End Stone Powder | `aeronautics:end_stone_powder` | 5 | `aeronautics:crushing/end_stone_powder` | 1 | **nothing** |
| Levitite | `aeronautics:levitite` | 5 | `convergence:mixing/levitite_from_sky_shard` | 7 | 6: `legendary_monsters:atmospheric_boots`; 7: `create:creative_blaze_cake` |
| Void Core | `cataclysm:void_core` | 5 | mob `cataclysm:entities/ender_golem` | 4 | 6: `cataclysm:void_forge`, `cataclysm:void_assault_shoulder_weapon`; 7: `create:creative_blaze_cake` |
| Nether Star | `minecraft:nether_star` | 5 | chest `occultism:battlefield/minecraft/wither` | 12 | 6: `cataclysm_weaponery:ignitium_sword`; 7: `supergear:convergence_core` |
| Shulker Shell | `minecraft:shulker_shell` | 5 | `convergence:cutting/large_shulker_shell`; mob `minecraft:entities/shulker`; mob `legendary_monsters:entities/shulker_mimic` | 3 | **nothing** |
| Gyroscopic Mechanism | `simulated:gyroscopic_mechanism` | 5 | `simulated:sequenced_assembly/gyroscopic_mechanism` | 6 | 7: `create:creative_blaze_cake`, `supergear:convergence_leggings_frame` |
| Essence of the Storm | `cataclysm:essence_of_the_storm` | 6 | mob `cataclysm:entities/scylla` | 4 | 7: `create:creative_blaze_cake` |
| Gauntlet of Guard | `cataclysm:gauntlet_of_guard` | 6 | mob `cataclysm:entities/ender_guardian` | 3 | 7: `create:creative_blaze_cake` |
| Monstrous Horn | `cataclysm:monstrous_horn` | 6 | mob `cataclysm:entities/netherite_monstrosity` | 3 | 7: `create:creative_blaze_cake` |
| Divine Soulshard | `irons_spellbooks:divine_soulshard` | 6 | mob `irons_spellbooks:entities/fire_boss` | 5 | 7: `create:creative_blaze_cake` |
| Corrupted Soul | `legendary_monsters:corrupted_soul` | 6 | mob `legendary_monsters:entities/posessed_paladin` | 5 | 7: `supergear:convergence_core` |
| Portal Shard | `legendary_monsters:portal_shard` | 6 | mob `legendary_monsters:entities/the_obliterator` | 8 | 7: `supergear:convergence_core` |
| Withered Bone | `legendary_monsters:withered_bone` | 6 | mob `legendary_monsters:entities/withered_abomination` | 5 | 7: `supergear:convergence_core` |
| Fold Heart | `upfall:fold_heart` | 6 | mob `upfall:entities/fold_warden` | 1 | 7: `supergear:convergence_core` |
| Convergence Core | `supergear:convergence_core` | 7 | `convergence:ritual/convergence_core` | 4 | top of the pack |
| Convergent Alloy | `supergear:convergent_alloy` | 7 | `convergence:supergear/convergent_alloy` | 9 | top of the pack |
